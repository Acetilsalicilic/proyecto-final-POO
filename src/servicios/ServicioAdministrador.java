package servicios;

import entidades.personas.empleados.Administrador;

import java.util.ArrayList;
import java.util.List;

public class ServicioAdministrador implements IServicio<Administrador> {
    private List<Administrador> lista = new ArrayList<>();

    private static ServicioAdministrador instancia = new ServicioAdministrador();
    public static ServicioAdministrador getInstance() { return instancia; }

    private ServicioAdministrador() {
    }

    @Override
    public List<Administrador> getTodos() {
        return lista;
    }

    @Override
    public void agregar(Administrador e) {
        lista.add(e);
    }

    @Override
    public void suscribir(ISuscriptor s) {

    }

    @Override
    public void desuscribir(ISuscriptor s) {

    }

    @Override
    public void notificarTodos() {

    }
}
