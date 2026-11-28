package ui.gui.entrenador.clases;

import entidades.personas.empleados.Entrenador;
import ui.gui.componentes.Submenu;

public class SubmenuClases extends Submenu {
    public SubmenuClases(Entrenador entrenador) {
        tabs.addTab("Lista de clases", new PantallaListaClases(entrenador));
        tabs.addTab("Crear clase", new PantallaCrearClase(entrenador));
    }
}
