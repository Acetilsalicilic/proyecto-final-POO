package entidades.personas.empleados;

import java.io.Serial;

public class Administrador extends Empleado {
    @Serial
    private static final long serialVersionUID = 1L;
    public Administrador(String nombre) {
        super(nombre);
    }
}
