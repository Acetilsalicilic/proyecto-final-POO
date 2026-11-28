package ui.gui.entrenador.inscripciones;

import entidades.personas.empleados.Entrenador;
import ui.gui.componentes.Submenu;

public class SubmenuInscripciones extends Submenu {
    public SubmenuInscripciones(Entrenador entrenador) {
        tabs.addTab("Inscribir cliente", new PantallaInscribirCliente(entrenador));
    }
}
