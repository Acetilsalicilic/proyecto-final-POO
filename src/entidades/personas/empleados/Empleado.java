package entidades.personas.empleados;

import entidades.personas.Persona;
import servicios.Persistencia;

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

    public String getPuesto() {
        return puesto;
    }

    public void setPuesto(String puesto) {
        this.puesto = puesto;
        Persistencia.salvarTodo();
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        this.salario = salario;
        Persistencia.salvarTodo();
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
        Persistencia.salvarTodo();
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
        Persistencia.salvarTodo();
    }
}
