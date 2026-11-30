package ui.gui.entrenador.clases;

import entidades.actividades.Clase;
import entidades.actividades.TipoClase;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioClase;
import ui.gui.componentes.PantallaCampos;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashSet;

/** Formulario para modificar nombre, tipo, fecha, horario y cupo de una clase. */
public class PantallaEditarClase extends PantallaCampos {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private static final String NOMBRE = "Nombre";
    private static final String FECHA = "Fecha (AAAA-MM-DD, opcional)";
    private static final String INICIO = "Hora de inicio";
    private static final String FIN = "Hora de fin";
    private static final String CUPO = "Cupo máximo";

    private final JComboBox<TipoClase> selectorTipo = new JComboBox<>();
    private final Runnable afterGuardar;
    private Clase clase;

    public PantallaEditarClase(Runnable afterGuardar) {
        super(15);
        this.afterGuardar = afterGuardar;

        addCampoTexto(NOMBRE);
        addFila("Tipo de clase", selectorTipo);
        addCampoTexto(FECHA);
        addFila(new JLabel("Formato de horas: HH:mm (ej. 09:30) · fecha: AAAA-MM-DD"));
        addCampoTexto(INICIO);
        addCampoTexto(FIN);
        addCampoTexto(CUPO);

        addBoton("Guardar cambios", this::guardar);
    }

    /** Prepara el formulario con los tipos que imparte el entrenador de la clase. */
    public void editarClase(Clase clase) {
        this.clase = clase;
        if (clase == null)
            return;

        var tipos = new LinkedHashSet<TipoClase>();
        if (clase.getEntrenador() != null)
            tipos.addAll(clase.getEntrenador().getTiposClase());
        if (clase.getTipoClase() != null)
            tipos.add(clase.getTipoClase()); // las clases antiguas pueden tener un tipo ya no asignado

        selectorTipo.removeAllItems();
        tipos.forEach(selectorTipo::addItem);
        selectorTipo.setSelectedItem(clase.getTipoClase());

        setTextoCampo(NOMBRE, clase.getNombre());
        setTextoCampo(FECHA, clase.getFecha() != null ? clase.getFecha().toString() : "");
        setTextoCampo(INICIO, clase.getHoraInicio() != null ? clase.getHoraInicio().format(FORMATO_HORA) : "");
        setTextoCampo(FIN, clase.getHoraFin() != null ? clase.getHoraFin().format(FORMATO_HORA) : "");
        setTextoCampo(CUPO, clase.getCupoMaximo());
        revalidate();
        repaint();
    }

    private void guardar() {
        if (clase == null)
            return;

        String nombre = getCampoTexto(NOMBRE).getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Error: El nombre no puede estar vacío");
            return;
        }

        TipoClase tipo = (TipoClase) selectorTipo.getSelectedItem();
        if (tipo == null) {
            JOptionPane.showMessageDialog(this, "Error: Selecciona un tipo de clase");
            return;
        }

        int cupo;
        try {
            cupo = Integer.parseInt(getCampoTexto(CUPO).getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Error: El cupo máximo debe ser un número entero");
            return;
        }
        if (cupo < clase.getPersonasInscritas().size()) {
            JOptionPane.showMessageDialog(this, "Error: El cupo no puede ser menor que las personas inscritas ("
                    + clase.getPersonasInscritas().size() + ")");
            return;
        }

        LocalDate fecha;
        LocalTime inicio;
        LocalTime fin;
        try {
            String textoFecha = getCampoTexto(FECHA).getText().trim();
            fecha = textoFecha.isEmpty() ? null : LocalDate.parse(textoFecha);
            inicio = LocalTime.parse(getCampoTexto(INICIO).getText().trim());
            fin = LocalTime.parse(getCampoTexto(FIN).getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Error: Revisa el formato de horas (HH:mm) y fecha (AAAA-MM-DD)");
            return;
        }
        if (!fin.isAfter(inicio)) {
            JOptionPane.showMessageDialog(this, "Error: La hora de fin debe ser posterior a la de inicio");
            return;
        }

        Entrenador entrenador = clase.getEntrenador();
        Clase propuesta = new Clase(tipo, cupo, entrenador, inicio, fin, fecha);
        if (ServicioClase.instancia().existeEmpalme(propuesta, entrenador, clase)) {
            JOptionPane.showMessageDialog(this,
                    "Error: La clase se empalma con otra clase del entrenador en esa fecha");
            return;
        }

        // Si el nombre sigue siendo el generado automáticamente, se actualiza con el tipo nuevo.
        TipoClase tipoAnterior = clase.getTipoClase();
        String nombreGenerado = "Clase de " + (tipoAnterior != null ? tipoAnterior.name() : "sin tipo");
        clase.setNombre(nombre.equals(nombreGenerado) ? "Clase de " + tipo.name() : nombre);
        clase.setTipoClase(tipo);
        clase.setFecha(fecha);
        clase.setHoraInicio(inicio);
        clase.setHoraFin(fin);
        clase.setCupoMaximo(cupo);
        ServicioClase.instancia().notificarTodos();

        JOptionPane.showMessageDialog(this, "Clase actualizada exitosamente");
        afterGuardar.run();
    }
}
