package servicios;

import entidades.personas.empleados.Entrenador;

import java.util.ArrayList;
import java.util.List;

public class ServicioEntrenador implements IServicio<Entrenador> {
    private final List<Entrenador> lista = new ArrayList<>();
    private final List<ISuscriptor> subs = new ArrayList<>();

    private static final ServicioEntrenador instancia = new ServicioEntrenador();
    public static ServicioEntrenador instancia() { return instancia; }

    private ServicioEntrenador() {

    }

    @Override
    public List<Entrenador> getTodos() {
        return new ArrayList<>(lista);
    }

    @Override
    public void agregar(Entrenador e) {
        lista.add(e);
        notificarTodos();
        Persistencia.salvarTodo();
    }

    /** Inicialización (p. ej. al recargar de disco): reemplaza contenido sin disparar guardado. */
    public void inicializar(List<Entrenador> elementos) {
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
