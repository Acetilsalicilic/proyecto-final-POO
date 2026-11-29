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
        return lista;
    }

    @Override
    public void agregar(Espacio e) {
        lista.add(e);
        notificarTodos();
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
    }
}
