package ui.gui.entrenador.clases;

import entidades.actividades.Clase;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioClase;
import ui.gui.componentes.ModeloTabla;
import ui.gui.componentes.PantallaLista;

import javax.swing.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class PantallaListaClases extends PantallaLista {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final String[] nombres = {"Tipo de clase", "Inicio", "Fin", "Cupo", "Inscritos"};

    public PantallaListaClases(Entrenador entrenador) {
        ModeloTabla<Clase> modelo = new ModeloTabla<>(
                ServicioClase.instancia(),
                (c, col) -> switch (col) {
                    case 0 -> c.getTipoClase() != null ? c.getTipoClase().name() : "Sin tipo";
                    case 1 -> formatoHora(c.getHoraInicio());
                    case 2 -> formatoHora(c.getHoraFin());
                    case 3 -> c.getCupoMaximo();
                    case 4 -> c.getPersonasInscritas().size();
                    default -> null;
                },
                c -> c.getEntrenador() == entrenador,
                nombres
        );
        super(new JTable(modelo), false);
    }

    private static String formatoHora(LocalTime hora) {
        return hora != null ? hora.format(FORMATO_HORA) : "Sin horario";
    }
}
