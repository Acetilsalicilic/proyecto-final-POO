package entidades.actividades;

import entidades.personas.Persona;
import entidades.personas.empleados.Entrenador;
import servicios.Persistencia;

import java.io.Serial;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

public class Clase extends Actividad {
    @Serial
    private static final long serialVersionUID = 1L;
    private final Set<Persona> personasInscritas = new HashSet<>();
    private TipoClase tipoClase;
    private int cupoMaximo;
    private Entrenador entrenador;

    public Clase(TipoClase tipoClase, int cupoMaximo, Entrenador entrenador) {
        super("Clase de " + nombreTipo(tipoClase));
        this.tipoClase = tipoClase;
        this.cupoMaximo = cupoMaximo;
        this.entrenador = entrenador;
    }

    public Clase(TipoClase tipoClase, int cupoMaximo, Entrenador entrenador,
                 LocalTime horaInicio, LocalTime horaFin) {
        this(tipoClase, cupoMaximo, entrenador, horaInicio, horaFin, null);
    }

    public Clase(TipoClase tipoClase, int cupoMaximo, Entrenador entrenador,
                 LocalTime horaInicio, LocalTime horaFin, LocalDate fecha) {
        super("Clase de " + nombreTipo(tipoClase), horaInicio, horaFin, fecha);
        this.tipoClase = tipoClase;
        this.cupoMaximo = cupoMaximo;
        this.entrenador = entrenador;
    }

    private static String nombreTipo(TipoClase tipoClase) {
        return tipoClase != null ? tipoClase.name() : "sin tipo";
    }

    public TipoClase getTipoClase() {
        return tipoClase;
    }

    public void setTipoClase(TipoClase tipoClase) {
        this.tipoClase = tipoClase;
        Persistencia.salvarTodo();
    }

    public int getCupoMaximo() {
        return cupoMaximo;
    }

    /** El cupo nunca puede bajar del número de personas ya inscritas. */
    public void setCupoMaximo(int cupoMaximo) {
        if (cupoMaximo < personasInscritas.size())
            throw new IllegalArgumentException("El cupo no puede ser menor que las personas inscritas");
        this.cupoMaximo = cupoMaximo;
        Persistencia.salvarTodo();
    }

    public Entrenador getEntrenador() {
        return entrenador;
    }

    public Set<Persona> getPersonasInscritas() {
        return personasInscritas;
    }

    public int getCupoDisponible() {
        return getCupoMaximo() - getPersonasInscritas().size();
    }

    public boolean inscribirPersona(Persona persona) {
        if (persona == null)
            return false;

        if (getCupoDisponible() <= 0) {
            System.out.println("No hay cupo disponible para la clase de " + getTipoClase());
            return false;
        }

        if (getPersonasInscritas().contains(persona)) {
            System.out.println(persona.getNombre() + " ya se encuentra inscrito/a en esta clase.");
            return false;
        }

        agregarPersonaInscrita(persona);
        System.out.println(persona.getNombre() + " se ha inscrito exitosamente a la clase de " + getTipoClase());
        return true;
    }

    public boolean cancelarInscripcion(Persona persona) {
        if (persona != null && getPersonasInscritas().remove(persona)) {
            persona.getClasesInscritas().remove(this);
            System.out.println("Inscripción cancelada para " + persona.getNombre());
            Persistencia.salvarTodo();
            return true;
        }
        return false;
    }

    public void agregarPersonaInscrita(Persona persona) {
        if (persona == null)
            return;

        personasInscritas.add(persona);
        persona.getClasesInscritas().add(this);
        Persistencia.salvarTodo();
    }
}
