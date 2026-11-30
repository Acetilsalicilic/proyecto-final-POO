package Espacios;
import Calendario.*;
import entidades.personas.empleados.*;
import servicios.Persistencia;

import java.io.Serial;

public abstract class SalasEspeciales extends Espacio{
    @Serial
    private static final long serialVersionUID = 1L;
    private Coach coachAsignado;
    
    public SalasEspeciales(String nombre, int capacidad, Horario horario){
        super(nombre, capacidad, horario);
    }

    public Coach getCoachAsignado(){
        return coachAsignado;
    }

    public void setCoachAsignado(Coach coach){
        this.coachAsignado=coach;
        Persistencia.salvarTodo();
    }

    public void iniciarClase(Coach coach){
        setCoachAsignado(coach);
        System.out.println("La clase ha iniciado");
        setEstado(Disponibilidad.HAYCLASE);
    }

    public void finalizarClase(){
        System.out.println("La clase ha finalizado");
        setEstado(Disponibilidad.DISPONIBLE);
    }
}