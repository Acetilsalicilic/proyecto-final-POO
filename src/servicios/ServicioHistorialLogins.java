package servicios;

import entidades.sistema.RegistroLogin;

import java.util.ArrayList;
import java.util.List;

/** Registro persistente de todos los intentos de inicio de sesión. */
public class ServicioHistorialLogins implements IServicio<RegistroLogin> {
    private static final ServicioHistorialLogins instancia = new ServicioHistorialLogins();
    public static ServicioHistorialLogins instancia() { return instancia; }

    private final List<RegistroLogin> lista = new ArrayList<>();
    private final List<ISuscriptor> subs = new ArrayList<>();

    private ServicioHistorialLogins() {
    }

    @Override
    public List<RegistroLogin> getTodos() {
        return new ArrayList<>(lista);
    }

    @Override
    public void agregar(RegistroLogin e) {
        lista.add(e);
        notificarTodos();
    }

    /** Inicialización al cargar el snapshot: no dispara guardado. */
    public void inicializar(List<RegistroLogin> elementos) {
        lista.clear();
        if (elementos != null) lista.addAll(elementos);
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
