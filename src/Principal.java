import Calendario.Horario;
import Espacios.*;
import entidades.actividades.Clase;
import entidades.actividades.TipoClase;
import entidades.personas.empleados.Administrador;
import entidades.personas.empleados.Entrenador;
import entidades.sistema.Usuario;
import servicios.Persistencia;
import servicios.ServicioAdministrador;
import servicios.ServicioClase;
import servicios.ServicioPersona;
import servicios.ServicioEntrenador;
import servicios.ServicioEspacios;
import servicios.ServicioUsuarios;
import ui.gui.GUI;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class Principal {
	public static void main(String... args) {
		// *******************
		// Cargar estado persistido (archivo único serializado), si existe
		// *******************
		boolean hayDatos = Persistencia.cargarTodo();

		// Red de seguridad: guardar al salir
		Runtime.getRuntime().addShutdownHook(new Thread(Persistencia::salvarTodo));

		// Configurar los servicios (semilla inicial SOLO si no había datos guardados)
		if (!hayDatos) {
		Administrador admin = new Administrador("default");
		ServicioAdministrador.getInstance().agregar(admin);
		ServicioUsuarios.instancia().agregar(
				new Usuario("admin", "admin"),
				admin
		);

		Entrenador entrenador = new Entrenador("entrenador",
				List.of(TipoClase.Spinning, TipoClase.Box));
		ServicioEntrenador.instancia().agregar(entrenador);
		ServicioUsuarios.instancia().agregar(
				new Usuario("entrenador", "entrenador"),
				entrenador
		);

		Clase claseSemilla = new Clase(TipoClase.Spinning, 10, entrenador,
				LocalTime.of(9, 0), LocalTime.of(10, 0), LocalDate.now());
		ServicioClase.instancia().agregar(claseSemilla);
		entrenador.agregarClase(claseSemilla);

		// Espacio dummy para la pestaña de administrador "Espacios"
		ServicioEspacios.instancia().agregar(
				new SaunaComun("Sauna común", 4,
						new Horario(LocalTime.of(8, 0), LocalTime.of(22, 0), LocalDate.now()))
		);
		ServicioEspacios.instancia().agregar(
				new SaunaIndividual("Sauna individual",
						new Horario(LocalTime.of(8, 0), LocalTime.of(22, 0), LocalDate.now()))
		);
		ServicioEspacios.instancia().agregar(
				new Gimnasio("Gimnasio", 100,
						new Horario(LocalTime.of(8, 0), LocalTime.of(23, 0), LocalDate.now()))
		);
		ServicioEspacios.instancia().agregar(
				new Alberca("Alberca",
						new Horario(LocalTime.of(0, 0), LocalTime.of(23, 0), LocalDate.now()))
		);
		ServicioEspacios.instancia().agregar(
				new EspacioBox("Espacio de box", 30,
						new Horario(LocalTime.of(4, 0), LocalTime.of(23, 30), LocalDate.now()))
		);
		ServicioEspacios.instancia().agregar(
				new EspacioSpinning("Espacio de Spinning", 50,
						new Horario(LocalTime.of(3, 0), LocalTime.of(20, 0), LocalDate.now()))
		);
		} // fin semilla inicial

		// Reconstruir lista derivada de personas
		ServicioPersona.getInstance().notificar();

		// *******************
		// Iniciar la interfaz
		// *******************
		var gui = new GUI();
		gui.show();
	}
}
