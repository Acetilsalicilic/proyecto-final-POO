package ui.gui.entrenador;

import entidades.personas.empleados.Entrenador;
import ui.gui.componentes.Vista;
import ui.gui.entrenador.clases.SubmenuClases;
import ui.gui.entrenador.inscripciones.SubmenuInscripciones;

public class VistaEntrenador extends Vista {
    private final Entrenador entrenador;

    public VistaEntrenador(Entrenador entrenador) {
        super("Entrenador", entrenador);
        this.entrenador = entrenador;

        tabs.addTab("Mi información", new PantallaInfoEntrenador(entrenador));
        tabs.addTab("Clases", new SubmenuClases(entrenador));
        tabs.addTab("Inscripciones", new SubmenuInscripciones(entrenador));
    }
}
