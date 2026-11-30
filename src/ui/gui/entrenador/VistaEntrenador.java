package ui.gui.entrenador;

import entidades.personas.empleados.Entrenador;
import ui.gui.componentes.Submenu;
import ui.gui.componentes.Vista;
import ui.gui.entrenador.clases.SubmenuClases;
import ui.gui.entrenador.inscripciones.SubmenuInscripciones;

public class VistaEntrenador extends Vista {
    private final Entrenador entrenador;
    private final SubmenuClases submenuClases;
    private final SubmenuInscripciones submenuInscripciones;

    public VistaEntrenador(Entrenador entrenador) {
        this(entrenador, () -> {});
    }

    public VistaEntrenador(Entrenador entrenador, Runnable enCerrarSesion) {
        super("Entrenador", entrenador, enCerrarSesion);
        this.entrenador = entrenador;

        submenuClases = new SubmenuClases(entrenador);
        submenuInscripciones = new SubmenuInscripciones(entrenador);

        var acciones = new PantallaInicioEntrenador.Acciones(
                () -> abrir("Clases", submenuClases, 0),
                () -> abrir("Clases", submenuClases, 1),
                () -> {
                    tabs.setSelectedIndex(indice("Clases"));
                    submenuClases.editarClase();
                },
                () -> abrir("Inscripciones", submenuInscripciones, 0)
        );

        tabs.addTab("Menú principal", new PantallaInicioEntrenador(entrenador, acciones));
        tabs.addTab("Clases", submenuClases);
        tabs.addTab("Inscripciones", submenuInscripciones);
    }

    private void abrir(String pestana, Submenu submenu, int subIndice) {
        tabs.setSelectedIndex(indice(pestana));
        if (submenu != null)
            submenu.seleccionarPestana(subIndice);
    }

    private int indice(String titulo) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            if (titulo.equals(tabs.getTitleAt(i)))
                return i;
        }
        return 0;
    }
}
