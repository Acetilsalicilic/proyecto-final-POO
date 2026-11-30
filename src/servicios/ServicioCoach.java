package servicios;

import entidades.personas.empleados.Coach;

import java.util.ArrayList;
import java.util.List;

public class ServicioCoach implements IServicio<Coach> {
    private final List<Coach> lista = new ArrayList<>();
    private final List<ISuscriptor> subs = new ArrayList<>();

    private static final ServicioCoach instancia = new ServicioCoach();
    public static ServicioCoach instancia() { return instancia; }

    private ServicioCoach() {

    }
    @Override
    public List<Coach> getTodos() {
        return new ArrayList<>(lista);
    }

    @Override
    public void agregar(Coach e) {
        lista.add(e);
        notificarTodos();
        Persistencia.salvarTodo();
    }

    /** Inicialización (p. ej. al recargar de disco): reemplaza contenido sin disparar guardado. */
    public void inicializar(List<Coach> elementos) {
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
