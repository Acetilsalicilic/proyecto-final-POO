package Espacios;
import Calendario.*;
import entidades.personas.*;

import java.io.Serial;

public class SaunaIndividual extends Sauna {
    @Serial
    private static final long serialVersionUID = 1L;
    private static int contador=0;
    private int idSauna;

    public SaunaIndividual(String nombre, Horario horario){
        contador++;
        super(nombre, 1, horario);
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
            System.out.println("Acceso denegado: la persona no cuenta con una membresia activa");
            return false;
        }

        if (getEstado()!=Disponibilidad.DISPONIBLE){
            System.out.println("Acceso denegado: el sauna no esta disponible");
            return false;
        }

        if (!getPersonasPresentes().isEmpty()){ 
            System.out.println("Acceso denegado: El sauna individual ya se encuentra ocupada.");
            return false; 
        } 
    
        return true;
    }
} 