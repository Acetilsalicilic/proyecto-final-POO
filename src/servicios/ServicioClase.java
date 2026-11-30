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
        return new ArrayList<>(lista);
    }

    public List<Clase> getClasesDe(Entrenador entrenador) {
        return lista.stream()
                .filter(c -> c.getEntrenador() == entrenador)
                .toList();
    }

    public boolean existeEmpalme(Clase nueva, Entrenador entrenador) {
        return existeEmpalme(nueva, entrenador, null);
    }

    /** Comprueba empalmes ignorando {@code excluida} (útil al editar esa clase). */
    public boolean existeEmpalme(Clase nueva, Entrenador entrenador, Clase excluida) {
        if (nueva == null || nueva.getEntrenador() != entrenador)
            return false;

        return getClasesDe(entrenador).stream()
                .filter(c -> c != excluida)
                .anyMatch(c -> c.seEmpalmaCon(nueva));
    }

    @Override
    public void agregar(Clase e) {
        lista.add(e);
        notificarTodos();
        Persistencia.salvarTodo();
    }

    /** Inicialización (p. ej. al recargar de disco): reemplaza contenido sin disparar guardado. */
    public void inicializar(List<Clase> elementos) {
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
