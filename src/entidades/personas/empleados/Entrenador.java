package entidades.personas.empleados;

import entidades.actividades.Clase;
import entidades.actividades.TipoClase;
import servicios.Persistencia;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serial;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Entrenador extends Empleado {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Campo histórico: se conserva para poder migrar snapshots antiguos. */
    TipoClase tipoClase;
    private Set<TipoClase> tiposClase;
    List<Clase> clases;

    public Entrenador(String nombre) {
        this(nombre, List.of());
    }

    public Entrenador(String nombre, TipoClase tipoClase) {
        this(nombre, tipoClase == null ? List.of() : List.of(tipoClase));
    }

    public Entrenador(String nombre, Collection<TipoClase> tiposClase) {
        super(nombre);
        this.clases = new ArrayList<>();
        this.tiposClase = new LinkedHashSet<>();
        if (tiposClase != null)
            tiposClase.stream().filter(Objects::nonNull).forEach(this.tiposClase::add);
        sincronizarTipoPrincipal();
    }

    /** Copia de los tipos que imparte (para no exponer la colección interna). */
    public Set<TipoClase> getTiposClase() {
        return new LinkedHashSet<>(tiposMutables());
    }

    public void setTiposClase(Collection<TipoClase> tipos) {
        this.tiposClase = new LinkedHashSet<>();
        if (tipos != null)
            tipos.stream().filter(Objects::nonNull).forEach(this.tiposClase::add);
        sincronizarTipoPrincipal();
        Persistencia.salvarTodo();
    }

    public void agregarTipoClase(TipoClase tipo) {
        if (tipo != null && tiposMutables().add(tipo)) {
            sincronizarTipoPrincipal();
            Persistencia.salvarTodo();
        }
    }

    public boolean tieneTipoClase(TipoClase tipo) {
        return tipo != null && tiposMutables().contains(tipo);
    }

    /** Compatibilidad con el código que esperaba un único tipo. */
    public TipoClase getTipoClase() {
        return tipoClase;
    }

    public void setTipoClase(TipoClase tipo) {
        setTiposClase(tipo == null ? List.of() : List.of(tipo));
    }

    public List<Clase> getClases() {
        return clases;
    }

    public void agregarClase(Clase clase) {
        if (clase != null && !clases.contains(clase)) {
            clases.add(clase);
            Persistencia.salvarTodo();
        }
    }

    private Set<TipoClase> tiposMutables() {
        if (tiposClase == null)
            tiposClase = new LinkedHashSet<>();
        return tiposClase;
    }

    private void sincronizarTipoPrincipal() {
        this.tipoClase = tiposMutables().stream().findFirst().orElse(null);
    }

    /** Migra los snapshots que guardaban un solo tipo en {@link #tipoClase}. */
    @Serial
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        if (tiposClase == null)
            tiposClase = new LinkedHashSet<>();
        if (tipoClase != null)
            tiposClase.add(tipoClase);
        sincronizarTipoPrincipal();
    }
}
