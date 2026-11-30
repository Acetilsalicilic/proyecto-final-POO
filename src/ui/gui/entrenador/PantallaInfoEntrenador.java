package ui.gui.entrenador;

import entidades.actividades.TipoClase;
import entidades.personas.empleados.Entrenador;
import servicios.ISuscriptor;
import servicios.ServicioClase;
import servicios.ServicioEntrenador;
import ui.gui.GUI;
import ui.gui.componentes.Pantalla;

import javax.swing.*;
import java.util.stream.Collectors;

public class PantallaInfoEntrenador extends Pantalla implements ISuscriptor {
    private final Entrenador entrenador;
    private final JLabel nombre;
    private final JLabel tipoClase;
    private final JLabel cantidadClases;

    public PantallaInfoEntrenador(Entrenador entrenador) {
        this.entrenador = entrenador;

        nombre = new JLabel();
        tipoClase = new JLabel();
        cantidadClases = new JLabel();

        nombre.setFont(GUI.FUENTE_TITULO);

        addComponente(nombre);
        addComponente(tipoClase);
        addComponente(cantidadClases);

        actualizar();

        ServicioEntrenador.instancia().suscribir(this);
        ServicioClase.instancia().suscribir(this);
    }

    private void actualizar() {
        String tipos = entrenador.getTiposClase().stream()
                .map(TipoClase::name).collect(Collectors.joining(", "));

        nombre.setText("Entrenador: " + entrenador.getNombre());
        tipoClase.setText("Tipos de clase: " + (tipos.isEmpty() ? "Sin tipos asignados" : tipos));
        cantidadClases.setText("Clases creadas: " + ServicioClase.instancia().getClasesDe(entrenador).size());
    }

    @Override
    public void notificar() {
        actualizar();
    }
}
