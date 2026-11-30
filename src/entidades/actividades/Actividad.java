package entidades.actividades;

import servicios.Persistencia;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public abstract class Actividad implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    protected String nombre;
    protected LocalTime horaInicio;
    protected LocalTime horaFin;
    /** Null en actividades antiguas que no guardaban fecha ("Sin fecha"). */
    protected LocalDate fecha;

    protected Actividad() {

    }

    protected Actividad(String nombre) {
        this.nombre = nombre;
    }

    public Actividad(String nombre, LocalTime horaInicio, LocalTime horaFin) {
        this(nombre, horaInicio, horaFin, null);
    }

    public Actividad(String nombre, LocalTime horaInicio, LocalTime horaFin, LocalDate fecha) {
        this.nombre = nombre;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.fecha = fecha;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
        Persistencia.salvarTodo();
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
        Persistencia.salvarTodo();
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraInicio(LocalTime nuevaHora) {
        this.horaInicio = nuevaHora;
        Persistencia.salvarTodo();
    }

    public void setHoraFin(LocalTime nuevaHora) {
        this.horaFin = nuevaHora;
        Persistencia.salvarTodo();
    }

    public boolean seEmpalmaCon(Actividad otraActividad) {
        if (horaInicio == null || horaFin == null
                || otraActividad.getHoraInicio() == null || otraActividad.getHoraFin() == null)
            return false;

        // Actividades en fechas distintas nunca se empalman. Las antiguas sin
        // fecha se comparan por hora para mantener el comportamiento previo.
        if (fecha != null && otraActividad.getFecha() != null && !fecha.equals(otraActividad.getFecha()))
            return false;

        boolean estaEmpiezaAntesDeQueTermineLaOtra = getHoraInicio().isBefore(otraActividad.getHoraFin());
        boolean laOtraEmpiezaAntesDeQueTermineEsta = otraActividad.getHoraInicio().isBefore(getHoraFin());

        return estaEmpiezaAntesDeQueTermineLaOtra && laOtraEmpiezaAntesDeQueTermineEsta;
    }

    public boolean estaEnCurso(LocalTime horaActual) {
        if (horaInicio == null || horaFin == null)
            return false;

        boolean yaEmpezo = !horaActual.isBefore(getHoraInicio());
        boolean noHaTerminado = horaActual.isBefore(getHoraFin());

        return yaEmpezo && noHaTerminado;
    }

    public void reprogramar(LocalTime nuevaInicio, LocalTime nuevaFin) {
        setHoraInicio(nuevaInicio);
        setHoraFin(nuevaFin);
    }
}
