package Espacios;

import Calendario.Horario;
import entidades.personas.Persona;

import java.io.Serial;

public class SaunaComun extends Sauna {
    @Serial
    private static final long serialVersionUID = 1L;
    private static int contador=0;
    private int idSauna;

    public SaunaComun (String nombre, int capacidad, Horario horario){
        contador++;
        super(nombre, capacidad, horario);
        this.idSauna=contador;
    }
    
    public int getId(){
        return idSauna;
    }

    /** Re-sincroniza el contador estático (no se serializa) tras recargar de disco. */
    public static void resincronizarContador(int maxId){
        if (maxId > contador) contador = maxId;
    }

    
    @Override 
    public boolean puedeIngresar(Persona persona){ 
        if (persona.getMembresia() == null){ 
            System.out.println("Acceso denegado: La persona no cuenta con una membresía activa"); 
            return false; 
        } 
        
        if (getEstado()!= Disponibilidad.DISPONIBLE){
            System.out.println("El sauna no esta disponible");
            return false; 
        } 

        if (!hayEspacio()){ 
            return false; 
        }

        return true;
    }
}
