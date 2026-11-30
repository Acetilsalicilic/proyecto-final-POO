package servicios;

import entidades.membresias.Membresia;

import java.util.ArrayList;
import java.util.List;

public class ServicioMembresias implements IServicio<Membresia> {
    private List<Membresia> membresias = new ArrayList<>();
    private List<ISuscriptor> subs = new ArrayList<>();

    private static ServicioMembresias instancia = new ServicioMembresias();
    public static ServicioMembresias instancia() { return instancia; }

    private ServicioMembresias() {
    }

    @Override
    public List<Membresia> getTodos() {
        return new ArrayList<>(membresias);
    }

    // Observer
    @Override
    public void agregar(Membresia e) {
        membresias.add(e);
        notificarTodos();
        Persistencia.salvarTodo();
    }

    /** Inicialización (p. ej. al recargar de disco): reemplaza contenido sin disparar guardado. */
    public void inicializar(List<Membresia> elementos) {
        membresias.clear();
        if (elementos != null) membresias.addAll(elementos);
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
        System.err.println("Notificando a todos los subs");
        subs.forEach(ISuscriptor::notificar);
        Persistencia.salvarTodo();
    }
}
