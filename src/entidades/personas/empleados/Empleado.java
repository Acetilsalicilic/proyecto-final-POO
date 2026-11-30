package entidades.personas.empleados;

import entidades.sistema.Usuario;
import entidades.personas.Persona;

import java.io.Serial;
import java.time.LocalTime;

public class Empleado extends Persona {
    @Serial
    private static final long serialVersionUID = 1L;
    static double salarioBase;

    protected String puesto;
    protected double salario;
    LocalTime horaEntrada;
    LocalTime horaSalida;

    public Empleado(String nombre) {
        super(nombre);
    }
}
