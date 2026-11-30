package entidades.personas.empleados;

import servicios.Persistencia;

import java.io.Serial;

/** Personal de mantenimiento; antes no tenía datos propios ni podía registrarse. */
public class Servicio extends Empleado {
    @Serial
    private static final long serialVersionUID = 1L;
    private String tipoServicio;

    public Servicio(String nombre) {
        this(nombre, null);
    }

    public Servicio(String nombre, String tipoServicio) {
        super(nombre);
        this.tipoServicio = tipoServicio;
    }

    public String getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(String tipoServicio) {
        this.tipoServicio = tipoServicio;
        Persistencia.salvarTodo();
    }
}
