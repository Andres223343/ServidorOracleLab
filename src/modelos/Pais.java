package modelos;

import java.io.Serializable;

public class Pais implements Serializable {
    
    // Este ID garantiza que la clase sea compatible entre el cliente y el servidor
    private static final long serialVersionUID = 1L;
    
    private int paisID;
    private String paisNombre;

    // Constructor vacío (necesario para serialización)
    public Pais() {
    }

    // Constructor con parámetros
    public Pais(int paisID, String paisNombre) {
        this.paisID = paisID;
        this.paisNombre = paisNombre;
    }

    // Getters y Setters
    public int getPaisID() {
        return paisID;
    }

    public void setPaisID(int paisID) {
        this.paisID = paisID;
    }

    public String getPaisNombre() {
        return paisNombre;
    }

    public void setPaisNombre(String paisNombre) {
        this.paisNombre = paisNombre;
    }

    @Override
    public String toString() {
        return paisID + " - " + paisNombre;
    }
}