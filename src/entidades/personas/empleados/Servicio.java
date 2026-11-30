package entidades.personas.empleados;

import java.io.Serial;

public class Servicio extends Empleado {
    @Serial
    private static final long serialVersionUID = 1L;
    private String tipoServicio;

    public Servicio(String nombre) {
        super(nombre);
    }
}
