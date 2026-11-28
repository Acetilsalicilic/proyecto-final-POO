package ui.gui.entrenador;

import entidades.actividades.TipoClase;
import entidades.personas.empleados.Entrenador;
import servicios.ISuscriptor;
import servicios.ServicioClase;
import servicios.ServicioEntrenador;
import ui.gui.GUI;
import ui.gui.componentes.Pantalla;

import javax.swing.*;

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
        TipoClase tipo = entrenador.getTipoClase();

        nombre.setText("Entrenador: " + entrenador.getNombre());
        tipoClase.setText("Tipo de clase: " + (tipo != null ? tipo.name() : "Sin tipo"));
        cantidadClases.setText("Clases creadas: " + ServicioClase.instancia().getClasesDe(entrenador).size());
    }

    @Override
    public void notificar() {
        actualizar();
    }
}
