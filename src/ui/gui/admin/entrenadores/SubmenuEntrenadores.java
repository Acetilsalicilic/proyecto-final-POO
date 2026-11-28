package ui.gui.admin.entrenadores;

import ui.gui.componentes.Submenu;

public class SubmenuEntrenadores extends Submenu {
    public SubmenuEntrenadores() {
        tabs.addTab("Lista entrenadores", new PantallaListaEntrenadores());
        tabs.addTab("Registrar entrenador", new PantallaCrearEntrenador(15));
    }
}
