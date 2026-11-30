package entidades.membresias;

import entidades.actividades.TipoClase;
import servicios.Persistencia;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Membresia implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String nombre;
    protected double costoBase;
    protected boolean incluyeCoach;
    protected double descuentoTemporada;
    // TODO añadir espacios y tiempo límite

    Set<TipoClase> clasesDisponibles;

    public Membresia(String nombre, double costoBase, boolean incluyeCoach) {
        this.nombre = nombre;
        this.costoBase = costoBase;
        this.incluyeCoach = incluyeCoach;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
        Persistencia.salvarTodo();
    }

    public double getDescuentoTemporada() {
        return descuentoTemporada;
    }

    public boolean isIncluyeCoach() {
        return incluyeCoach;
    }

    public void setIncluyeCoach(boolean incluyeCoach) {
        this.incluyeCoach = incluyeCoach;
        Persistencia.salvarTodo();
    }

    public double getCostoBase() {
        return costoBase;
    }

    public void setCostoBase(double costoBase) {
        this.costoBase = costoBase;
        Persistencia.salvarTodo();
    }

    public void setDescuentoTemporada(double descuentoTemporada) {
        this.descuentoTemporada = descuentoTemporada;
        Persistencia.salvarTodo();
    }
}
