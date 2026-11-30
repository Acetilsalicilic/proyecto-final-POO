package ui.gui.admin;

import entidades.personas.empleados.Administrador;
import ui.gui.admin.clientes.SubmenuClientes;
import ui.gui.admin.coaches.SubmenuCoach;
import ui.gui.admin.empleados.SubmenuEmpleados;
import ui.gui.admin.entrenadores.SubmenuEntrenadores;
import ui.gui.admin.espacios.SubmenuEspacios;
import ui.gui.admin.membresias.SubmenuMembresias;
import ui.gui.admin.sesiones.PantallaHistorialLogins;
import ui.gui.admin.usuarios.SubmenuUsuarios;
import ui.gui.componentes.Submenu;
import ui.gui.componentes.Vista;

public class VistaAdmin extends Vista {
    private final SubmenuClientes submenuClientes = new SubmenuClientes();
    private final SubmenuEmpleados submenuEmpleados = new SubmenuEmpleados();
    private final SubmenuUsuarios submenuUsuarios = new SubmenuUsuarios();
    private final SubmenuEspacios submenuEspacios = new SubmenuEspacios();
    private final SubmenuCoach submenuCoach = new SubmenuCoach(
            () -> abrirRegistroEmpleado("Coach"));
    private final SubmenuEntrenadores submenuEntrenadores = new SubmenuEntrenadores(
            () -> abrirRegistroEmpleado("Entrenador"));

    public VistaAdmin(Administrador admin) {
        this(admin, () -> {});
    }

    public VistaAdmin(Administrador admin, Runnable enCerrarSesion) {
        super("Administrador", admin, enCerrarSesion);

        var acciones = new PantallaInicioAdmin.Acciones(
                () -> abrir("Clientes", submenuClientes, 0),
                () -> abrir("Clientes", submenuClientes, 1),
                () -> abrir("Empleados", submenuEmpleados, 0),
                () -> abrir("Empleados", submenuEmpleados, 1),
                () -> abrir("Usuarios", submenuUsuarios, 1),
                () -> abrir("Espacios", submenuEspacios, 1),
                () -> {
                    tabs.setSelectedIndex(indice("Espacios"));
                    submenuEspacios.abrirEditor();
                },
                () -> abrir("Historial de sesiones", null, -1)
        );

        tabs.addTab("Menú principal", new PantallaInicioAdmin(persona.getNombre(), acciones));
        tabs.addTab("Membresías", new SubmenuMembresias());
        tabs.addTab("Clientes", submenuClientes);
        tabs.addTab("Coach", submenuCoach);
        tabs.addTab("Entrenadores", submenuEntrenadores);
        tabs.addTab("Usuarios", submenuUsuarios);
        tabs.addTab("Empleados", submenuEmpleados);
        tabs.addTab("Historial de sesiones", new PantallaHistorialLogins());
        tabs.addTab("Espacios", submenuEspacios);
    }

    private void abrir(String pestana, Submenu submenu, int subIndice) {
        tabs.setSelectedIndex(indice(pestana));
        if (submenu != null)
            submenu.seleccionarPestana(subIndice);
    }

    /** Los botones de Coach/Entrenadores abren el alta común ya preseleccionada. */
    private void abrirRegistroEmpleado(String tipo) {
        abrir("Empleados", submenuEmpleados, 1);
        submenuEmpleados.abrirRegistro(tipo);
    }

    private int indice(String titulo) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            if (titulo.equals(tabs.getTitleAt(i)))
                return i;
        }
        return 0;
    }
}
