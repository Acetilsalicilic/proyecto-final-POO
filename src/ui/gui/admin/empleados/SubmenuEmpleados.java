package ui.gui.admin.empleados;

import ui.gui.componentes.Submenu;

public class SubmenuEmpleados extends Submenu {
    private final PantallaRegistrarEmpleado registrar = new PantallaRegistrarEmpleado(15);

    public SubmenuEmpleados() {
        tabs.addTab("Lista empleados", new PantallaListaEmpleados());
        tabs.addTab("Registrar empleado", registrar);
    }

    /** Abre el formulario común con el tipo ya elegido desde Coach o Entrenadores. */
    public void abrirRegistro(String tipo) {
        registrar.preseleccionarTipo(tipo);
        seleccionarPestana(1);
    }
}
