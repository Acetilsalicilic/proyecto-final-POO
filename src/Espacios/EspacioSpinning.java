package Espacios;
import Calendario.*;
import entidades.personas.*;
import servicios.Persistencia;

import java.io.Serial;

public class EspacioSpinning extends SalasEspeciales {
    @Serial
    private static final long serialVersionUID = 1L;
    private int numeroBicicletas;
    private int bicicletasOcupadas;

    public EspacioSpinning(String nombre, int capacidad, Horario horario) {
        super(nombre, 30, horario);
        this.numeroBicicletas = capacidad+1;
        this.bicicletasOcupadas = 0;
    }

    public int getBicicletasDisponibles() {
        return getNumeroBicicletas() -getBicicletasOcupadas();
    }

    public int getBicicletasOcupadas(){
        return bicicletasOcupadas;
    }

    public int getNumeroBicicletas(){
        return numeroBicicletas;
    }

    /** El número de bicicletas nunca puede bajar de las que están ocupadas. */
    public void setNumeroBicicletas(int numeroBicicletas){
        if (numeroBicicletas < bicicletasOcupadas)
            throw new IllegalArgumentException("Las bicicletas no pueden bajar de las ocupadas");
        this.numeroBicicletas = numeroBicicletas;
        Persistencia.salvarTodo();
    }

    
    @Override
    public boolean puedeIngresar(Persona persona) {
        if (persona.getMembresia() == null) {
            System.out.println("Acceso denegado: Se requiere membresía activa.");
            return false;
        }

        if (getEstado() != Disponibilidad.DISPONIBLE) {
            System.out.println("La sala de Spinning no esta diponible por el momento");
            return false;
        }

        if (!hayEspacio()){
            System.out.println("La sala de spinning se encuentra llena");
            return false;
        }

        return true;
    }

    public boolean ocuparBicicleta() {
        if (getBicicletasOcupadas() < getNumeroBicicletas()-1) {
            bicicletasOcupadas++;
            Persistencia.salvarTodo();
            return true;
        }

        return false;
    }

    public void liberarBicicletas() {
        this.bicicletasOcupadas = 0;
        Persistencia.salvarTodo();
    }

    
}

