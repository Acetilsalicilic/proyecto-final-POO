package servicios;

import entidades.personas.Cliente;

import java.util.ArrayList;
import java.util.List;

public class ServicioClientes implements IServicio<Cliente> {
    private static final ServicioClientes instancia = new ServicioClientes();
    public static ServicioClientes instancia() { return instancia; }

    private final List<Cliente> lista = new ArrayList<>();
    private List<ISuscriptor> subs = new ArrayList<>();

    private ServicioClientes() {
    }

    @Override
    public List<Cliente> getTodos() {
        return new ArrayList<>(lista);
    }

    @Override
    public void agregar(Cliente e) {
        lista.add(e);
        notificarTodos();
        Persistencia.salvarTodo();
    }

    /** Inicialización (p. ej. al recargar de disco): reemplaza contenido sin disparar guardado. */
    public void inicializar(List<Cliente> elementos) {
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

    }

    @Override
    public void notificarTodos() {
        subs.forEach(ISuscriptor::notificar);
        Persistencia.salvarTodo();
    }
}
