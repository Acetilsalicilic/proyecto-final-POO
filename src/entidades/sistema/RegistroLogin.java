package entidades.sistema;

import entidades.personas.Persona;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/** Intento de acceso al sistema (correcto o fallido), con fecha y resultado. */
public class RegistroLogin implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final LocalDateTime fechaHora;
    private final String nombreUsuario;
    private final boolean exitoso;
    private final String nombrePersona;
    private final String tipoPersona;
    private final String detalle;

    public RegistroLogin(String nombreUsuario, boolean exitoso, Persona persona, String detalle) {
        this.fechaHora = LocalDateTime.now();
        this.nombreUsuario = nombreUsuario;
        this.exitoso = exitoso;
        this.nombrePersona = persona != null ? persona.getNombre() : "";
        this.tipoPersona = persona != null ? persona.getClass().getSimpleName() : "";
        this.detalle = detalle != null ? detalle : "";
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public boolean isExitoso() {
        return exitoso;
    }

    public String getNombrePersona() {
        return nombrePersona;
    }

    public String getTipoPersona() {
        return tipoPersona;
    }

    public String getDetalle() {
        return detalle;
    }
}
