package servicios;

import Espacios.Espacio;

import java.util.ArrayList;
import java.util.List;

public class ServicioEspacios implements IServicio<Espacio> {
    private final List<Espacio> lista = new ArrayList<>();
    private final List<ISuscriptor> subs = new ArrayList<>();

    private static final ServicioEspacios instancia = new ServicioEspacios();
    public static ServicioEspacios instancia() { return instancia; }

    private ServicioEspacios() {
    }

    @Override
    public List<Espacio> getTodos() {
        return new ArrayList<>(lista);
    }

    @Override
    public void agregar(Espacio e) {
        lista.add(e);
        notificarTodos();
        Persistencia.salvarTodo();
    }

    /** Inicialización (p. ej. al recargar de disco): reemplaza contenido sin disparar guardado. */
    public void inicializar(List<Espacio> elementos) {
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
