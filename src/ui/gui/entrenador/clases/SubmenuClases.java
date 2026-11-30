package ui.gui.entrenador.clases;

import entidades.personas.empleados.Entrenador;
import ui.gui.componentes.Submenu;

public class SubmenuClases extends Submenu {
    private final PantallaListaClases listaClases;

    public SubmenuClases(Entrenador entrenador) {
        listaClases = new PantallaListaClases(entrenador);
        tabs.addTab("Lista de clases", listaClases);
        tabs.addTab("Crear clase", new PantallaCrearClase(entrenador));
    }

    /** Atajo para el menú principal: abre el editor de la primera clase. */
    public void editarClase() {
        seleccionarPestana(0);
        listaClases.abrirEditor();
    }
}
