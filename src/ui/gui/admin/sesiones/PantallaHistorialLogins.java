package ui.gui.admin.sesiones;

import entidades.sistema.RegistroLogin;
import servicios.ServicioHistorialLogins;
import ui.gui.componentes.ModeloTabla;
import ui.gui.componentes.PantallaLista;

import javax.swing.*;
import java.time.format.DateTimeFormatter;

/** Historial persistente de intentos de inicio de sesión, correctos y fallidos. */
public class PantallaHistorialLogins extends PantallaLista {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String[] nombres = {
            "Fecha y hora", "Usuario", "Resultado", "Persona", "Tipo", "Detalle"
    };

    public PantallaHistorialLogins() {
        ModeloTabla<RegistroLogin> modelo = new ModeloTabla<>(
                ServicioHistorialLogins.instancia(),
                (r, col) -> switch (col) {
                    case 0 -> r.getFechaHora().format(FORMATO_FECHA);
                    case 1 -> r.getNombreUsuario();
                    case 2 -> r.isExitoso() ? "Correcto" : "Fallido";
                    case 3 -> r.getNombrePersona();
                    case 4 -> r.getTipoPersona();
                    case 5 -> r.getDetalle();
                    default -> null;
                },
                nombres
        );
        super(new JTable(modelo), false);
    }
}
