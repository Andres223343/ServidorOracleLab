package modelos;

import java.io.Serializable;

public class Historico implements Serializable {
    private static final long serialVersionUID = 1L;

    private int emphist_ID;
    private String fecha_retiro;
    private int empl_ID;
    private int dpto_ID;
    private String dpto_nombre; // NUEVO ATRIBUTO

    public Historico() {}

    // Constructor actualizado
    public Historico(int emphist_ID, String fecha_retiro, int empl_ID, int dpto_ID, String dpto_nombre) {
        this.emphist_ID = emphist_ID;
        this.fecha_retiro = fecha_retiro;
        this.empl_ID = empl_ID;
        this.dpto_ID = dpto_ID;
        this.dpto_nombre = dpto_nombre;
    }

    // Getters y Setters
    public int getEmphist_ID() { return emphist_ID; }
    public void setEmphist_ID(int emphist_ID) { this.emphist_ID = emphist_ID; }
    public String getFecha_retiro() { return fecha_retiro; }
    public void setFecha_retiro(String fecha_retiro) { this.fecha_retiro = fecha_retiro; }
    public int getEmpl_ID() { return empl_ID; }
    public void setEmpl_ID(int empl_ID) { this.empl_ID = empl_ID; }
    public int getDpto_ID() { return dpto_ID; }
    public void setDpto_ID(int dpto_ID) { this.dpto_ID = dpto_ID; }
    public String getDpto_nombre() { return dpto_nombre; }
    public void setDpto_nombre(String dpto_nombre) { this.dpto_nombre = dpto_nombre; }
}