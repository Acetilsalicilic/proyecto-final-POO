package entidades.personas.empleados;

import entidades.actividades.Clase;
import entidades.actividades.TipoClase;
import servicios.Persistencia;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

public class Entrenador extends Empleado {
    @Serial
    private static final long serialVersionUID = 1L;
    TipoClase tipoClase;
    List<Clase> clases;

    public Entrenador(String nombre) {
        this(nombre, null);
    }

    public Entrenador(String nombre, TipoClase tipoClase) {
        super(nombre);
        this.tipoClase = tipoClase;
        this.clases = new ArrayList<>();
    }

    public TipoClase getTipoClase() { return tipoClase; }

    public void setTipoClase(TipoClase tipoClase) { this.tipoClase = tipoClase; Persistencia.salvarTodo(); }

    public List<Clase> getClases() { return clases; }

    public void agregarClase(Clase clase) {
        if (clase != null && !clases.contains(clase)) {
            clases.add(clase);
            Persistencia.salvarTodo();
        }
    }
}
