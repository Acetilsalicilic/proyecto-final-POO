package servicios;

import Espacios.Espacio;
import Espacios.SaunaComun;
import Espacios.SaunaIndividual;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Persistencia basada en archivo: serialización nativa de Java en un único
 * snapshot ({@link EstadoPersistido}). Se guarda en CADA edición
 * ({@link #salvarTodo()}), con escritura atómica (tmp + rename) y copia de
 * respaldo (.bak). No usa base de datos ni librerías externas.
 *
 * Nunca rompe la lógica de negocio: los errores de E/S se registran y se
 * ignoran. No guarda nada mientras se está restaurando ({@link #cargando}).
 */
public final class Persistencia {
    public static final Path DIR = Path.of(System.getProperty("poo.data.dir", "data"));
    public static final Path FILE = DIR.resolve("estado.ser");
    public static final Path TMP = DIR.resolve("estado.ser.tmp");
    public static final Path BAK = DIR.resolve("estado.ser.bak");

    private static final Object LOCK = new Object();
    private static volatile boolean cargando = false;
    private static volatile boolean suspendido = false;

    /** Filtro de seguridad: solo clases propias + colecciones + java.time + java.lang + java.math. */
    private static final ObjectInputFilter FILTRO = ObjectInputFilter.Config.createFilter(
            "entidades.**;Espacios.**;Calendario.**;servicios.EstadoPersistido;"
                    + "java.util.**;java.time.**;java.lang.**;java.math.**;"
                    + "maxdepth=100;maxrefs=1000000;maxbytes=100000000");

    private Persistencia() {
    }

    // ------------------------------------------------------------------ SAVE

    /** Guarda TODO el estado. Llamado tras cada edición. Seguro reentrante. */
    public static void salvarTodo() {
        synchronized (LOCK) {
            if (cargando || suspendido)
                return;
            try {
                escribirAtomico(snapshot());
            } catch (Exception e) {
                System.err.println("Persistencia: no se pudo guardar el estado: " + e);
            }
        }
    }

    /** Alias legible para marcar que algo cambió. */
    public static void marcarModificado() {
        salvarTodo();
    }

    /** Suspende guardado (para agrupar varias ediciones en una sola escritura). */
    public static void suspender() {
        suspendido = true;
    }

    public static void reanudar() {
        suspendido = false;
    }

    public static void reanudarYGuardar() {
        suspendido = false;
        salvarTodo();
    }

    // ------------------------------------------------------------------ LOAD

    /**
     * Carga el snapshot y puebla los singletons existentes vía
     * {@code inicializar(...)} (nunca los reemplaza). Devuelve true si había
     * datos persistidos. Reconstruye el estado derivado y resincroniza
     * contadores {@code static}.
     */
    public static boolean cargarTodo() {
        synchronized (LOCK) {
            EstadoPersistido s = leer(FILE);
            if (s == null)
                s = leer(BAK);
            if (s == null)
                return false;

            cargando = true;
            try {
                ServicioAdministrador.getInstance().inicializar(s.administradores);
                ServicioCoach.instancia().inicializar(s.coachs);
                ServicioEntrenador.instancia().inicializar(s.entrenadores);
                ServicioPersonal.instancia().inicializar(s.personalMantenimiento);
                ServicioClientes.instancia().inicializar(s.clientes);
                ServicioClase.instancia().inicializar(s.clases);
                ServicioEspacios.instancia().inicializar(s.espacios);
                ServicioMembresias.instancia().inicializar(s.membresias);
                ServicioUsuarios.instancia().inicializar(s.usuarios, s.mapeoUsuarios);
                ServicioHistorialLogins.instancia().inicializar(s.historialLogins);
            } finally {
                cargando = false;
            }

            // No persistido / derivado:
            ServicioPersona.getInstance().notificar();   // reconstruye lista derivada
            ServicioEmpleados.getInstance().notificar(); // idem, incluye mantenimiento
            resyncSaunaContadores(s.espacios);           // static contador no se serializa
            return true;
        }
    }

    // ------------------------------------------------------------- INTERNALS

    private static EstadoPersistido snapshot() {
        EstadoPersistido s = new EstadoPersistido();
        s.administradores = new ArrayList<>(ServicioAdministrador.getInstance().getTodos());
        s.clientes = new ArrayList<>(ServicioClientes.instancia().getTodos());
        s.coachs = new ArrayList<>(ServicioCoach.instancia().getTodos());
        s.entrenadores = new ArrayList<>(ServicioEntrenador.instancia().getTodos());
        s.personalMantenimiento = new ArrayList<>(ServicioPersonal.instancia().getTodos());
        s.clases = new ArrayList<>(ServicioClase.instancia().getTodos());
        s.espacios = new ArrayList<>(ServicioEspacios.instancia().getTodos());
        s.membresias = new ArrayList<>(ServicioMembresias.instancia().getTodos());
        s.usuarios = new ArrayList<>(ServicioUsuarios.instancia().getTodos());
        s.mapeoUsuarios = new HashMap<>(ServicioUsuarios.instancia().getMappings());
        s.historialLogins = new ArrayList<>(ServicioHistorialLogins.instancia().getTodos());
        return s;
    }

    private static void escribirAtomico(EstadoPersistido snap) throws IOException {
        Files.createDirectories(DIR);

        // respaldo del último archivo bueno
        if (Files.exists(FILE)) {
            try {
                Files.copy(FILE, BAK, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignore) {
                // el respaldo es best-effort
            }
        }

        try (FileChannel ch = FileChannel.open(TMP,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
             ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(Channels.newOutputStream(ch)))) {
            oos.writeObject(snap);
            oos.flush();
            ch.force(true); // fsync
        }

        try {
            Files.move(TMP, FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(TMP, FILE, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static EstadoPersistido leer(Path p) {
        if (!Files.isRegularFile(p))
            return null;
        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(p)))) {
            ois.setObjectInputFilter(FILTRO);
            Object o = ois.readObject();
            return (o instanceof EstadoPersistido e) ? e : null;
        } catch (Exception e) {
            System.err.println("Persistencia: no se pudo leer " + p + ": " + e);
            return null;
        }
    }

    private static void resyncSaunaContadores(List<Espacio> espacios) {
        int maxComun = 0;
        int maxIndividual = 0;
        if (espacios != null) {
            for (Espacio e : espacios) {
                if (e instanceof SaunaComun sc)
                    maxComun = Math.max(maxComun, sc.getId());
                else if (e instanceof SaunaIndividual si)
                    maxIndividual = Math.max(maxIndividual, si.getId());
            }
        }
        SaunaComun.resincronizarContador(maxComun);
        SaunaIndividual.resincronizarContador(maxIndividual);
    }
}
