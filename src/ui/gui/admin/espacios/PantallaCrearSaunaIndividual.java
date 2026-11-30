package ui.gui.admin.espacios;

import Calendario.Horario;
import Espacios.Sauna;
import Espacios.SaunaIndividual;
import servicios.ServicioEspacios;
import ui.gui.componentes.PantallaCampos;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** Alta de saunas individuales (cupo fijo de una persona). */
public class PantallaCrearSaunaIndividual extends PantallaCampos {
    private static final String[] ETIQUETAS = {
            "Nombre", "Hora apertura", "Hora cierre", "Fecha (AAAA-MM-DD)", "Temperatura (°C, opcional)"
    };

    public PantallaCrearSaunaIndividual(int ancho) {
        super(ancho);

        for (String etiqueta : ETIQUETAS)
            addCampoTexto(etiqueta);

        addBoton("Registrar sauna individual", () -> {
            String nombre = getCampoTexto(ETIQUETAS[0]).getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: El nombre no puede estar vacío");
                return;
            }

            LocalTime apertura;
            LocalTime cierre;
            LocalDate fecha;
            try {
                apertura = LocalTime.parse(getCampoTexto(ETIQUETAS[1]).getText().trim());
                cierre = LocalTime.parse(getCampoTexto(ETIQUETAS[2]).getText().trim());
                fecha = LocalDate.parse(getCampoTexto(ETIQUETAS[3]).getText().trim());
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this,
                        "Error: Revisa el formato de horas (HH:mm) y fecha (AAAA-MM-DD)");
                return;
            }
            if (!cierre.isAfter(apertura)) {
                JOptionPane.showMessageDialog(this, "Error: La hora de cierre debe ser posterior a la de apertura");
                return;
            }

            var sauna = new SaunaIndividual(nombre, new Horario(apertura, cierre, fecha));

            String temperaturaTexto = getCampoTexto(ETIQUETAS[4]).getText().trim();
            if (!temperaturaTexto.isEmpty()) {
                try {
                    double temperatura = Double.parseDouble(temperaturaTexto);
                    if (temperatura > Sauna.getTemperaturaMaxima()) {
                        JOptionPane.showMessageDialog(this, "Error: La temperatura no puede superar "
                                + Sauna.getTemperaturaMaxima() + " °C");
                        return;
                    }
                    sauna.setTemperaturaActual(temperatura);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Error: La temperatura debe ser un número");
                    return;
                }
            }

            ServicioEspacios.instancia().agregar(sauna);
            JOptionPane.showMessageDialog(this, "Sauna individual registrado con el ID " + sauna.getId());
        });
    }
}
