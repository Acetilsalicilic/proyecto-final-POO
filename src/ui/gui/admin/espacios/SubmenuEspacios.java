package ui.gui.admin.espacios;

import ui.gui.componentes.Submenu;

public class SubmenuEspacios extends Submenu {
    public SubmenuEspacios() {
        tabs.addTab("Lista espacios", new PantallaListaEspacios());
    }
}
