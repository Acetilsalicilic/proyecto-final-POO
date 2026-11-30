package entidades.membresias;

import servicios.Persistencia;

import java.io.Serial;
import java.io.Serializable;

public class MembresiaCliente implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Membresia membresia;
    private PlazoPago plazoPago;

    public MembresiaCliente(Membresia membresia, PlazoPago plazoPago) {
        this.membresia = membresia;
        this.plazoPago = plazoPago;
    }

    public MembresiaCliente(Membresia membresia) {
        this.membresia = membresia;
    }

    public double calcularCostoTotal() {
        throw new UnsupportedOperationException("No implementado");
    }

    public Membresia getMembresia() { return membresia; }
    public void setMembresia(Membresia m) { this.membresia = m; Persistencia.salvarTodo(); }
}
