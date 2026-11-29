import Calendario.Horario;
import Espacios.*;
import entidades.actividades.TipoClase;
import entidades.personas.empleados.Administrador;
import entidades.personas.empleados.Entrenador;
import entidades.sistema.Usuario;
import servicios.ServicioAdministrador;
import servicios.ServicioEntrenador;
import servicios.ServicioEspacios;
import servicios.ServicioUsuarios;
import ui.gui.GUI;

import java.time.LocalDate;
import java.time.LocalTime;

public class Principal {
	public static void main(String... args) {
		// Configurar los servicios
		Administrador admin = new Administrador("default");
		ServicioAdministrador.getInstance().agregar(admin);
		ServicioUsuarios.instancia().agregar(
				new Usuario("admin", "admin"),
				admin
		);

		Entrenador entrenador = new Entrenador("entrenador", TipoClase.Spinning);
		ServicioEntrenador.instancia().agregar(entrenador);
		ServicioUsuarios.instancia().agregar(
				new Usuario("entrenador", "entrenador"),
				entrenador
		);

		// Espacio dummy para la pestaña de administrador "Espacios"
		ServicioEspacios.instancia().agregar(
				new SaunaComun("Sauna común", 4,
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

		// *******************
		// Iniciar la interfaz
		// *******************
		var gui = new GUI();
		gui.show();
	}
}
