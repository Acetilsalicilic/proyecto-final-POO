package ui.gui.admin.espacios;

import ui.gui.componentes.Submenu;

public class SubmenuEspacios extends Submenu {
    private final PantallaListaEspacios listaEspacios = new PantallaListaEspacios();

    public SubmenuEspacios() {
        tabs.addTab("Lista espacios", listaEspacios);
        tabs.addTab("Registrar sauna individual", new PantallaCrearSaunaIndividual(15));
    }

    /** Atajo para el menú principal: abre el editor del espacio seleccionado. */
    public void abrirEditor() {
        seleccionarPestana(0);
        listaEspacios.abrirEditor();
    }
}
