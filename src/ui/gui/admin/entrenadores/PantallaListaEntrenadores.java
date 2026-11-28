package ui.gui.admin.entrenadores;

import entidades.personas.empleados.Entrenador;
import servicios.ServicioEntrenador;
import ui.gui.componentes.ModeloTabla;
import ui.gui.componentes.PantallaLista;

import javax.swing.*;

public class PantallaListaEntrenadores extends PantallaLista {
    private static final String[] nombres = {"Nombre", "Tipo de clase"};

    public PantallaListaEntrenadores() {
        ModeloTabla<Entrenador> modelo = new ModeloTabla<>(
                ServicioEntrenador.instancia(),
                (e, col) -> switch (col) {
                    case 0 -> e.getNombre();
                    case 1 -> e.getTipoClase() != null ? e.getTipoClase().name() : "Sin tipo";
                    default -> null;
                },
                nombres
        );
        super(new JTable(modelo), false);
    }
}
