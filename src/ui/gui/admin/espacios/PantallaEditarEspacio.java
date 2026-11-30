package ui.gui.admin.espacios;

import Calendario.Horario;
import Espacios.Alberca;
import Espacios.Espacio;
import Espacios.EspacioBox;
import Espacios.EspacioSpinning;
import Espacios.Sauna;
import Espacios.SaunaIndividual;
import Espacios.SalasEspeciales;
import entidades.personas.empleados.Coach;
import servicios.ServicioCoach;
import servicios.ServicioEspacios;
import ui.gui.componentes.PantallaCampos;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Formulario de edición de un espacio. Comparte los campos de {@link Espacio}
 * y añade sólo los específicos del tipo concreto (temperatura, coach, etc.).
 */
public class PantallaEditarEspacio extends PantallaCampos {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final String SIN_COACH = "Sin coach asignado";

    private static final String NOMBRE = "Nombre";
    private static final String CAPACIDAD = "Capacidad";
    private static final String APERTURA = "Hora apertura";
    private static final String CIERRE = "Hora cierre";
    private static final String FECHA = "Fecha (AAAA-MM-DD)";
    private static final String TEMPERATURA = "Temperatura (°C)";
    private static final String TEMP_AGUA = "Temperatura del agua (°C)";
    private static final String COACH = "Coach asignado";
    private static final String BICICLETAS = "Número de bicicletas";
    private static final String RING = "Ring disponible";

    private final Runnable afterGuardar;
    private final JComboBox<String> selectorCoach = new JComboBox<>();
    private Espacio espacio;

    public PantallaEditarEspacio(Runnable afterGuardar) {
        super(15);
        this.afterGuardar = afterGuardar;
    }

    /** Prepara el formulario para el espacio indicado, mostrando sólo sus campos. */
    public void editarEspacio(Espacio espacio) {
        this.espacio = espacio;

        filas.removeAll();
        camposTexto.clear();
        camposCheck.clear();

        addCampoTexto(NOMBRE);
        if (!(espacio instanceof SaunaIndividual))
            addCampoTexto(CAPACIDAD);
        addFila(new JLabel("Formato de horas: HH:mm · fecha: AAAA-MM-DD"));
        addCampoTexto(APERTURA);
        addCampoTexto(CIERRE);
        addCampoTexto(FECHA);

        if (espacio instanceof Sauna)
            addCampoTexto(TEMPERATURA);
        if (espacio instanceof Alberca)
            addCampoTexto(TEMP_AGUA);
        if (espacio instanceof SalasEspeciales) {
            selectorCoach.removeAllItems();
            selectorCoach.addItem(SIN_COACH);
            for (Coach coach : ServicioCoach.instancia().getTodos())
                selectorCoach.addItem(coach.getNombre());
            addFila(COACH, selectorCoach);
        }
        if (espacio instanceof EspacioBox)
            addCheck(RING);
        if (espacio instanceof EspacioSpinning)
            addCampoTexto(BICICLETAS);

        addBoton("Guardar cambios", this::guardar);
        asignarValores();
        revalidate();
        repaint();
    }

    private void asignarValores() {
        setTextoCampo(NOMBRE, espacio.getNombreEspacio());
        if (camposTexto.containsKey(CAPACIDAD))
            setTextoCampo(CAPACIDAD, espacio.getCapacidad());

        Horario horario = espacio.getHorario();
        setTextoCampo(APERTURA, horario != null && horario.getHoraApertura() != null
                ? horario.getHoraApertura().format(FORMATO_HORA) : "");
        setTextoCampo(CIERRE, horario != null && horario.getHoraCierre() != null
                ? horario.getHoraCierre().format(FORMATO_HORA) : "");
        setTextoCampo(FECHA, horario != null && horario.getFecha() != null
                ? horario.getFecha().toString() : "");

        if (espacio instanceof Sauna s)
            setTextoCampo(TEMPERATURA, s.getTemperaturaActual());
        if (espacio instanceof Alberca a)
            setTextoCampo(TEMP_AGUA, a.getTemperaturaAgua());
        if (espacio instanceof SalasEspeciales s) {
            var asignado = s.getCoachAsignado();
            selectorCoach.setSelectedItem(asignado != null ? asignado.getNombre() : SIN_COACH);
        }
        if (espacio instanceof EspacioBox b)
            setCheck(RING, b.getRingDisponible());
        if (espacio instanceof EspacioSpinning s)
            setTextoCampo(BICICLETAS, s.getNumeroBicicletas());
    }

    private void guardar() {
        if (espacio == null)
            return;

        String nombre = getCampoTexto(NOMBRE).getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Error: El nombre no puede estar vacío");
            return;
        }

        LocalTime apertura;
        LocalTime cierre;
        LocalDate fecha;
        try {
            apertura = LocalTime.parse(getCampoTexto(APERTURA).getText().trim());
            cierre = LocalTime.parse(getCampoTexto(CIERRE).getText().trim());
            fecha = LocalDate.parse(getCampoTexto(FECHA).getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Error: Revisa el formato de horas (HH:mm) y fecha (AAAA-MM-DD)");
            return;
        }
        if (!cierre.isAfter(apertura)) {
            JOptionPane.showMessageDialog(this, "Error: La hora de cierre debe ser posterior a la de apertura");
            return;
        }

        if (camposTexto.containsKey(CAPACIDAD)) {
            int capacidad;
            try {
                capacidad = Integer.parseInt(getCampoTexto(CAPACIDAD).getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Error: La capacidad debe ser un número entero");
                return;
            }
            if (capacidad < espacio.getPersonasPresentes().size()) {
                JOptionPane.showMessageDialog(this, "Error: La capacidad no puede ser menor que las personas presentes");
                return;
            }
            espacio.setCapacidad(capacidad);
        }

        if (espacio instanceof Sauna s) {
            double temperatura = leerDouble(TEMPERATURA);
            if (Double.isNaN(temperatura))
                return;
            if (temperatura > Sauna.getTemperaturaMaxima()) {
                JOptionPane.showMessageDialog(this, "Error: La temperatura no puede superar "
                        + Sauna.getTemperaturaMaxima() + " °C");
                return;
            }
            s.setTemperaturaActual(temperatura);
        }
        if (espacio instanceof Alberca a) {
            double temperatura = leerDouble(TEMP_AGUA);
            if (Double.isNaN(temperatura))
                return;
            a.setTemperaturaAgua(temperatura);
        }
        if (espacio instanceof SalasEspeciales s) {
            String seleccion = (String) selectorCoach.getSelectedItem();
            Coach coach = ServicioCoach.instancia().getTodos().stream()
                    .filter(c -> c.getNombre().equals(seleccion))
                    .findFirst().orElse(null);
            s.setCoachAsignado(coach);
        }
        if (espacio instanceof EspacioBox b)
            b.setRingDisponible(getCheckBox(RING).isSelected());
        if (espacio instanceof EspacioSpinning s) {
            int numero;
            try {
                numero = Integer.parseInt(getCampoTexto(BICICLETAS).getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Error: El número de bicicletas debe ser entero");
                return;
            }
            if (numero < s.getBicicletasOcupadas()) {
                JOptionPane.showMessageDialog(this, "Error: Hay bicicletas ocupadas; no se puede reducir tanto el número");
                return;
            }
            s.setNumeroBicicletas(numero);
        }

        Horario horario = espacio.getHorario();
        if (horario == null) {
            espacio.setHorario(new Horario(apertura, cierre, fecha));
        } else {
            horario.setHoraApertura(apertura);
            horario.setHoraCierre(cierre);
            horario.setFecha(fecha);
        }
        espacio.setNombreEspacio(nombre);

        ServicioEspacios.instancia().notificarTodos();
        JOptionPane.showMessageDialog(this, "Espacio actualizado exitosamente");
        afterGuardar.run();
    }

    private double leerDouble(String etiqueta) {
        try {
            return Double.parseDouble(getCampoTexto(etiqueta).getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Error: " + etiqueta + " debe ser un número");
            return Double.NaN;
        }
    }
}
