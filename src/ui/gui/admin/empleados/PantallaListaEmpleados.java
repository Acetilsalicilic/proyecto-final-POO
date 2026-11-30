package ui.gui.admin.empleados;

import entidades.personas.empleados.Empleado;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioEmpleados;
import servicios.ServicioUsuarios;
import ui.gui.componentes.ModeloTabla;
import ui.gui.componentes.PantallaLista;

import javax.swing.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Lista de empleados; admite un filtro para las vistas de Coach y Entrenadores. */
public class PantallaListaEmpleados extends PantallaLista {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final String[] nombres = {
            "Nombre", "Tipo", "Puesto", "Salario", "Entrada", "Salida", "Usuario"
    };

    public PantallaListaEmpleados() {
        this(e -> true);
    }

    public PantallaListaEmpleados(Predicate<Empleado> filtro) {
        ModeloTabla<Empleado> modelo = new ModeloTabla<>(
                ServicioEmpleados.getInstance(),
                (e, col) -> switch (col) {
                    case 0 -> e.getNombre();
                    case 1 -> tipo(e);
                    case 2 -> e.getPuesto() != null ? e.getPuesto() : "";
                    case 3 -> e.getSalario();
                    case 4 -> hora(e.getHoraEntrada());
                    case 5 -> hora(e.getHoraSalida());
                    case 6 -> ServicioUsuarios.instancia().getMappings().entrySet().stream()
                            .filter(entry -> entry.getValue() == e)
                            .map(entry -> entry.getKey().getNombreUsuario())
                            .findFirst().orElse("Sin usuario");
                    default -> null;
                },
                filtro,
                nombres
        );
        super(new JTable(modelo), false);

        // El usuario puede crearse después desde la pestaña "Usuarios": refrescar la columna.
        ServicioUsuarios.instancia().suscribir(modelo::fireTableDataChanged);
    }

    private static String tipo(Empleado e) {
        if (e instanceof Entrenador entrenador) {
            String tipos = entrenador.getTiposClase().stream()
                    .map(Enum::name).collect(Collectors.joining(", "));
            return tipos.isEmpty() ? "Entrenador (sin tipos)" : "Entrenador: " + tipos;
        }
        return e.getClass().getSimpleName();
    }

    private static String hora(LocalTime hora) {
        return hora != null ? hora.format(FORMATO_HORA) : "";
    }
}
