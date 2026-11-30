package servicios;

import entidades.personas.empleados.Administrador;

import java.util.ArrayList;
import java.util.List;

public class ServicioAdministrador implements IServicio<Administrador> {
    private List<Administrador> lista = new ArrayList<>();
    private List<ISuscriptor> subs = new ArrayList<>();

    private static ServicioAdministrador instancia = new ServicioAdministrador();
    public static ServicioAdministrador getInstance() { return instancia; }

    private ServicioAdministrador() {
    }

    @Override
    public List<Administrador> getTodos() {
        return new ArrayList<>(lista);
    }

    @Override
    public void agregar(Administrador e) {
        lista.add(e);
        notificarTodos();
        Persistencia.salvarTodo();
    }

    /** Inicialización (p. ej. al recargar de disco): reemplaza contenido sin disparar guardado. */
    public void inicializar(List<Administrador> elementos) {
        lista.clear();
        if (elementos != null) lista.addAll(elementos);
    }

    public void salvar() {
        Persistencia.salvarTodo();
    }

    @Override
    public void suscribir(ISuscriptor s) {
        subs.add(s);
    }

    @Override
    public void desuscribir(ISuscriptor s) {
        subs.remove(s);
    }

    @Override
    public void notificarTodos() {
        subs.forEach(ISuscriptor::notificar);
        Persistencia.salvarTodo();
    }
}
