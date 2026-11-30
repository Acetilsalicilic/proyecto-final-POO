package ui.gui.entrenador.inscripciones;

import entidades.actividades.Clase;
import entidades.personas.Cliente;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioClase;
import servicios.ServicioClientes;
import ui.gui.componentes.PantallaCampos;
import ui.gui.componentes.Selector;

import javax.swing.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class PantallaInscribirCliente extends PantallaCampos {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final Selector<Cliente> selectorCliente;
    private final Selector<Clase> selectorClase;

    public PantallaInscribirCliente(Entrenador entrenador) {
        super(15);

        selectorCliente = new Selector<>(ServicioClientes.instancia(), Cliente::getNombre);
        selectorClase = new Selector<>(
                ServicioClase.instancia(),
                c -> "Clase de " + (c.getTipoClase() != null ? c.getTipoClase().name() : "sin tipo")
                        + " [" + (c.getFecha() != null ? c.getFecha() : "Sin fecha") + "]"
                        + " " + formatoHora(c.getHoraInicio()) + "-" + formatoHora(c.getHoraFin())
                        + " (" + c.getPersonasInscritas().size() + "/" + c.getCupoMaximo() + ")",
                c -> c.getEntrenador() == entrenador
        );

        addFila("Cliente", selectorCliente);
        addFila("Clase", selectorClase);

        addBoton("Inscribir cliente", () -> {
            var optCliente = selectorCliente.getSeleccionado();
            var optClase = selectorClase.getSeleccionado();

            if (optCliente.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: No se ha seleccionado ningún cliente");
                return;
            }

            if (optClase.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: No se ha seleccionado ninguna clase");
                return;
            }

            Clase clase = optClase.get();
            if (!clase.inscribirPersona(optCliente.get())) {
                JOptionPane.showMessageDialog(this,
                        "Error: No se pudo inscribir al cliente (clase llena o cliente ya inscrito)");
                return;
            }

            ServicioClase.instancia().notificarTodos();
            ServicioClientes.instancia().notificarTodos();

            JOptionPane.showMessageDialog(this, "Cliente inscrito exitosamente");
        });
    }

    private static String formatoHora(LocalTime hora) {
        return hora != null ? hora.format(FORMATO_HORA) : "Sin horario";
    }
}
