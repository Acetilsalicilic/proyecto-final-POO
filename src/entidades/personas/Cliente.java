package entidades.personas;

import entidades.membresias.MembresiaCliente;
import entidades.personas.empleados.Coach;

import java.io.Serial;

public class Cliente extends Persona {
    @Serial
    private static final long serialVersionUID = 1L;
    public Cliente(String nombre, MembresiaCliente membresia, Coach coach) {
        super(nombre, membresia, coach);
    }
}
