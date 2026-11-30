package servicios;

import entidades.personas.empleados.Administrador;
import entidades.personas.empleados.Coach;
import entidades.personas.empleados.Empleado;
import entidades.personas.empleados.Entrenador;
import entidades.personas.empleados.Servicio;

import java.util.ArrayList;
import java.util.List;

/** Agregado de los cuatro repositorios de empleados, derivado y siempre actualizado. */
public class ServicioEmpleados implements IServicio<Empleado>, ISuscriptor {
    private static final ServicioEmpleados instancia = new ServicioEmpleados();
    public static ServicioEmpleados getInstance() { return instancia; }

    private final List<IServicio<? extends Empleado>> servicios;
    private final List<Empleado> lista = new ArrayList<>();
    private final List<ISuscriptor> subs = new ArrayList<>();

    private ServicioEmpleados() {
        servicios = List.of(
                ServicioAdministrador.getInstance(),
                ServicioCoach.instancia(),
                ServicioEntrenador.instancia(),
                ServicioPersonal.instancia()
        );
        servicios.forEach(s -> s.suscribir(this));
        notificar();
    }

    @Override
    public List<Empleado> getTodos() {
        return new ArrayList<>(lista);
    }

    /** Da de alta al empleado en el repositorio que corresponda a su tipo. */
    @Override
    public void agregar(Empleado e) {
        switch (e) {
            case Administrador a -> ServicioAdministrador.getInstance().agregar(a);
            case Coach c -> ServicioCoach.instancia().agregar(c);
            case Entrenador t -> ServicioEntrenador.instancia().agregar(t);
            case Servicio s -> ServicioPersonal.instancia().agregar(s);
            default -> throw new IllegalArgumentException("Tipo de empleado no soportado: " + e.getClass());
        }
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

    @Override
    public void notificar() {
        lista.clear();
        for (var s : servicios)
            lista.addAll(s.getTodos());
        notificarTodos();
    }
}
