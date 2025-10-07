package modelo;

import java.io.Serializable;

public class CRegistro implements Serializable {
    private String referencia;
    private double precio;

    public CRegistro(String referencia, double precio) {
        this.referencia = referencia;
        this.precio = precio;
    }

    public String getReferencia() {
        return referencia;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    @Override
    public String toString() {
        return "Referencia: " + referencia + ", Precio: " + precio;
    }
}
