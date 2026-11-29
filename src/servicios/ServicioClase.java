package servicios;

import entidades.actividades.Clase;
import entidades.personas.empleados.Entrenador;

import java.util.ArrayList;
import java.util.List;

public class ServicioClase implements IServicio<Clase> {
    private final List<Clase> lista = new ArrayList<>();
    private final List<ISuscriptor> subs = new ArrayList<>();

    private static final ServicioClase instancia = new ServicioClase();
    public static ServicioClase instancia() { return instancia; }

    private ServicioClase() {

    }

    @Override
    public List<Clase> getTodos() {
        return lista;
    }

    public List<Clase> getClasesDe(Entrenador entrenador) {
        return lista.stream()
                .filter(c -> c.getEntrenador() == entrenador)
                .toList();
    }

    public boolean existeEmpalme(Clase nueva, Entrenador entrenador) {
        if (nueva == null || nueva.getEntrenador() != entrenador)
            return false;

        return getClasesDe(entrenador).stream()
                .anyMatch(c -> c.seEmpalmaCon(nueva));
    }

    @Override
    public void agregar(Clase e) {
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
