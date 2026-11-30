package servicios;

import entidades.personas.empleados.Servicio;

import java.util.ArrayList;
import java.util.List;

/** Repositorio del personal de mantenimiento (entidad {@link Servicio}). */
public class ServicioPersonal implements IServicio<Servicio> {
    private static final ServicioPersonal instancia = new ServicioPersonal();
    public static ServicioPersonal instancia() { return instancia; }

    private final List<Servicio> lista = new ArrayList<>();
    private final List<ISuscriptor> subs = new ArrayList<>();

    private ServicioPersonal() {
    }

    @Override
    public List<Servicio> getTodos() {
        return new ArrayList<>(lista);
    }

    @Override
    public void agregar(Servicio e) {
        lista.add(e);
        notificarTodos();
        Persistencia.salvarTodo();
    }

    /** Inicialización al cargar el snapshot: no dispara guardado. */
    public void inicializar(List<Servicio> elementos) {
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
