package ui.gui.entrenador.clases;

import entidades.actividades.Clase;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioClase;
import ui.gui.componentes.ModeloTabla;
import ui.gui.componentes.PantallaLista;

import javax.swing.*;

public class PantallaListaClases extends PantallaLista {
    private static final String[] nombres = {"Tipo de clase", "Cupo", "Inscritos"};

    public PantallaListaClases(Entrenador entrenador) {
        ModeloTabla<Clase> modelo = new ModeloTabla<>(
                ServicioClase.instancia(),
                (c, col) -> switch (col) {
                    case 0 -> c.getTipoClase() != null ? c.getTipoClase().name() : "Sin tipo";
                    case 1 -> c.getCupoMaximo();
                    case 2 -> c.getPersonasInscritas().size();
                    default -> null;
                },
                c -> c.getEntrenador() == entrenador,
                nombres
        );
        super(new JTable(modelo), false);
    }
}
