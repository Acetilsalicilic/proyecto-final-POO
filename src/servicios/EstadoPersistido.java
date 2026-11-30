package servicios;

import Espacios.Espacio;
import entidades.actividades.Clase;
import entidades.membresias.Membresia;
import entidades.personas.Cliente;
import entidades.personas.Persona;
import entidades.personas.empleados.Administrador;
import entidades.personas.empleados.Coach;
import entidades.personas.empleados.Entrenador;
import entidades.personas.empleados.Servicio;
import entidades.sistema.RegistroLogin;
import entidades.sistema.Usuario;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Raíz del snapshot persistido en disco. Una única sesión de serialización
 * escribe este objeto completo, de modo que todas las referencias compartidas
 * entre servicios (ej. {@code Clase.entrenador}, {@code Persona.coach},
 * {@code MembresiaCliente.membresia}, {@code ServicioUsuarios.mappings})
 * se restauran apuntando a la MISMA instancia.
 *
 * No contiene: suscriptores ({@code subs}), estado derivado
 * ({@code ServicioPersona.lista}), ni campos {@code static}.
 */
public class EstadoPersistido implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public List<Administrador> administradores = new ArrayList<>();
    public List<Cliente> clientes = new ArrayList<>();
    public List<Coach> coachs = new ArrayList<>();
    public List<Entrenador> entrenadores = new ArrayList<>();
    public List<Servicio> personalMantenimiento = new ArrayList<>();
    public List<Clase> clases = new ArrayList<>();
    public List<Espacio> espacios = new ArrayList<>();
    public List<Membresia> membresias = new ArrayList<>();
    public List<Usuario> usuarios = new ArrayList<>();
    public Map<Usuario, Persona> mapeoUsuarios = new HashMap<>();
    public List<RegistroLogin> historialLogins = new ArrayList<>();
}
