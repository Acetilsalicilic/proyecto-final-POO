package ui.gui.admin.empleados;

import entidades.actividades.TipoClase;
import entidades.personas.empleados.Administrador;
import entidades.personas.empleados.Coach;
import entidades.personas.empleados.Empleado;
import entidades.personas.empleados.Entrenador;
import entidades.personas.empleados.Servicio;
import entidades.sistema.Usuario;
import servicios.ServicioEmpleados;
import servicios.ServicioUsuarios;
import ui.gui.componentes.PantallaCampos;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Alta de empleados de los cuatro tipos, con creación opcional de usuario. */
public class PantallaRegistrarEmpleado extends PantallaCampos {
    private static final String NOMBRE = "Nombre";
    private static final String PUESTO = "Puesto";
    private static final String SALARIO = "Salario";
    private static final String ENTRADA = "Hora de entrada (opcional)";
    private static final String SALIDA = "Hora de salida (opcional)";
    private static final String TIPO_SERVICIO = "Tipo de servicio";
    private static final String USUARIO = "Usuario (opcional)";
    private static final String CONTRASENA = "Contraseña (opcional)";

    private static final String[] TIPOS = {"Administrador", "Coach", "Entrenador", "Servicio"};

    private final JComboBox<String> selectorTipo = new JComboBox<>(TIPOS);
    private final JPanel filaTiposClase = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JPanel filaTipoServicio = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final List<JCheckBox> tiposClase = new ArrayList<>();

    public PantallaRegistrarEmpleado(int ancho) {
        this(ancho, null);
    }

    /** Permite abrir el formulario con un tipo ya elegido (fusión con Coach/Entrenadores). */
    public PantallaRegistrarEmpleado(int ancho, String tipoPreseleccionado) {
        super(ancho);

        addCampoTexto(NOMBRE);
        addFila("Tipo de empleado", selectorTipo);

        filaTiposClase.add(new JLabel("Tipos de clase que imparte:"));
        for (TipoClase tipo : TipoClase.values()) {
            JCheckBox check = new JCheckBox(tipo.name());
            check.putClientProperty("tipoClase", tipo);
            tiposClase.add(check);
            camposCheck.put("TipoClase." + tipo.name(), check);
            filaTiposClase.add(check);
        }
        addFila(filaTiposClase);

        filaTipoServicio.add(new JLabel(TIPO_SERVICIO));
        JTextField campoTipoServicio = new JTextField(ancho);
        campoTipoServicio.putClientProperty("campoTipoServicio", true);
        camposTexto.put(TIPO_SERVICIO, campoTipoServicio);
        filaTipoServicio.add(campoTipoServicio);
        addFila(filaTipoServicio);

        addCampoTexto(PUESTO);
        addCampoTexto(SALARIO);
        addFila(new JLabel("Formato de horas: HH:mm (ej. 08:30)"));
        addCampoTexto(ENTRADA);
        addCampoTexto(SALIDA);
        addCampoTexto(USUARIO);
        addCampoTexto(CONTRASENA);

        addBoton("Registrar empleado", this::registrar);

        if (tipoPreseleccionado != null)
            preseleccionarTipo(tipoPreseleccionado);
        else
            actualizarCamposPorTipo();

        selectorTipo.addActionListener(_ -> actualizarCamposPorTipo());
    }

    /** Selecciona el tipo de empleado y muestra sus campos específicos. */
    public void preseleccionarTipo(String tipo) {
        if (tipo == null)
            return;
        selectorTipo.setSelectedItem(tipo);
        actualizarCamposPorTipo();
    }

    private void actualizarCamposPorTipo() {
        String tipo = (String) selectorTipo.getSelectedItem();
        filaTiposClase.setVisible("Entrenador".equals(tipo));
        filaTipoServicio.setVisible("Servicio".equals(tipo));
        revalidate();
        repaint();
    }

    private void registrar() {
        String nombre = getCampoTexto(NOMBRE).getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Error: El nombre no puede estar vacío");
            return;
        }

        double salario;
        try {
            String texto = getCampoTexto(SALARIO).getText().trim();
            salario = texto.isEmpty() ? 0 : Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Error: El salario debe ser un número");
            return;
        }
        if (salario < 0) {
            JOptionPane.showMessageDialog(this, "Error: El salario no puede ser negativo");
            return;
        }

        LocalTime entrada;
        LocalTime salida;
        try {
            entrada = horaOpcional(ENTRADA);
            salida = horaOpcional(SALIDA);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Error: Las horas deben tener el formato HH:mm (ej. 08:30)");
            return;
        }

        String tipo = (String) selectorTipo.getSelectedItem();
        Empleado empleado;
        switch (tipo) {
            case "Administrador" -> empleado = new Administrador(nombre);
            case "Coach" -> empleado = new Coach(nombre);
            case "Entrenador" -> {
                List<TipoClase> seleccionados = new ArrayList<>();
                for (JCheckBox check : tiposClase) {
                    if (check.isSelected())
                        seleccionados.add((TipoClase) check.getClientProperty("tipoClase"));
                }
                if (seleccionados.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Error: Selecciona al menos un tipo de clase para el entrenador");
                    return;
                }
                empleado = new Entrenador(nombre, seleccionados);
            }
            case "Servicio" -> empleado = new Servicio(nombre, getCampoTexto(TIPO_SERVICIO).getText().trim());
            default -> throw new IllegalStateException("Tipo de empleado desconocido: " + tipo);
        }

        empleado.setPuesto(getCampoTexto(PUESTO).getText().trim());
        empleado.setSalario(salario);
        empleado.setHoraEntrada(entrada);
        empleado.setHoraSalida(salida);

        String usuario = getCampoTexto(USUARIO).getText().trim();
        String contrasena = getCampoTexto(CONTRASENA).getText();
        boolean conUsuario = !usuario.isEmpty() || !contrasena.isEmpty();
        if (conUsuario && (usuario.isEmpty() || contrasena.isEmpty())) {
            JOptionPane.showMessageDialog(this, "Error: Indica usuario y contraseña, o deja ambos vacíos");
            return;
        }
        if (conUsuario && ServicioUsuarios.instancia().existeUsuario(usuario)) {
            JOptionPane.showMessageDialog(this, "Error: El nombre de usuario ya está en uso");
            return;
        }

        ServicioEmpleados.getInstance().agregar(empleado);
        if (conUsuario)
            ServicioUsuarios.instancia().agregar(new Usuario(usuario, contrasena), empleado);

        JOptionPane.showMessageDialog(this, "Empleado registrado exitosamente");
    }

    private LocalTime horaOpcional(String etiqueta) {
        String texto = getCampoTexto(etiqueta).getText().trim();
        return texto.isEmpty() ? null : LocalTime.parse(texto);
    }
}
