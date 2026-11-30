package servicios;

import entidades.personas.Persona;
import entidades.personas.empleados.Administrador;
import entidades.personas.empleados.Coach;
import entidades.sistema.Usuario;

import java.util.*;

public class ServicioUsuarios implements IServicio<Usuario> {
    private static final ServicioUsuarios instancia = new ServicioUsuarios();
    public static ServicioUsuarios instancia() { return instancia; }

    private final Map<Usuario, Persona> mappings = new HashMap<>();
    private final List<Usuario> lista = new ArrayList<>();
    private final List<ISuscriptor> subs = new ArrayList<>();

    private ServicioUsuarios() {
    }

    public boolean existeUsuario(String usuario) {
        for (var u : lista) {
            if (u.getNombreUsuario().equals(usuario))
                return true;
        }
        return false;
    }

    public boolean existePersona(Persona persona) {
        return mappings.containsValue(persona);
    }

    public Optional<Persona> verificar(Usuario usuario) {
        if (!lista.contains(usuario))
            return Optional.empty();

        return Optional.of(getMapping(usuario));
    }

    public Persona getMapping(Usuario usuario) {
        return mappings.get(usuario);
    }

    @Override
    public List<Usuario> getTodos() {
        return new ArrayList<>(lista); // copia, no la lista viva
    }

    /** Copia del mapa Usuario->Persona (no la referencia interna). */
    public Map<Usuario, Persona> getMappings() {
        return new HashMap<>(mappings);
    }

    @Override
    public void agregar(Usuario e) {
        throw new UnsupportedOperationException("No es posible usar este método");
    }

    public void agregar(Usuario e, Persona p) {
        lista.add(e);
        mappings.put(e, p);
        notificarTodos();
        Persistencia.salvarTodo();
    }

    /** Inicialización (p. ej. al recargar de disco): reemplaza contenido sin disparar guardado. */
    public void inicializar(List<Usuario> usuarios, Map<Usuario, Persona> mapeo) {
        lista.clear();
        if (usuarios != null) lista.addAll(usuarios);
        mappings.clear();
        if (mapeo != null) mappings.putAll(mapeo);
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
