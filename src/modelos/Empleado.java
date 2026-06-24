package modelos;

import java.io.Serializable;

public class Empleado implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int empl_ID;
    private String primer_nombre;
    private String email;
    private double sueldo;
    private int dpto_ID;
    private String dpto_nombre;
    private int cargo_ID;       // NUEVO
    private String cargo_nombre; // NUEVO

    public Empleado() {}

    // Constructor completo para Consultas (con nombres de dpto y cargo)
    public Empleado(int empl_ID, String primer_nombre, String email, double sueldo, int dpto_ID, String dpto_nombre, int cargo_ID, String cargo_nombre) {
        this.empl_ID = empl_ID;
        this.primer_nombre = primer_nombre;
        this.email = email;
        this.sueldo = sueldo;
        this.dpto_ID = dpto_ID;
        this.dpto_nombre = dpto_nombre;
        this.cargo_ID = cargo_ID;
        this.cargo_nombre = cargo_nombre;
    }

    // Constructor para Insertar/Actualizar desde el formulario
    public Empleado(int empl_ID, String primer_nombre, String email, double sueldo, int dpto_ID, int cargo_ID) {
        this.empl_ID = empl_ID;
        this.primer_nombre = primer_nombre;
        this.email = email;
        this.sueldo = sueldo;
        this.dpto_ID = dpto_ID;
        this.cargo_ID = cargo_ID;
        this.dpto_nombre = "";
        this.cargo_nombre = "";
    }

    // --- GETTERS Y SETTERS ---
    public int getEmpl_ID() { return empl_ID; }
    public void setEmpl_ID(int empl_ID) { this.empl_ID = empl_ID; }
    public String getPrimer_nombre() { return primer_nombre; }
    public void setPrimer_nombre(String primer_nombre) { this.primer_nombre = primer_nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public double getSueldo() { return sueldo; }
    public void setSueldo(double sueldo) { this.sueldo = sueldo; }
    public int getDpto_ID() { return dpto_ID; }
    public void setDpto_ID(int dpto_ID) { this.dpto_ID = dpto_ID; }
    public String getDpto_nombre() { return dpto_nombre; }
    public void setDpto_nombre(String dpto_nombre) { this.dpto_nombre = dpto_nombre; }
    public int getCargo_ID() { return cargo_ID; }
    public void setCargo_ID(int cargo_ID) { this.cargo_ID = cargo_ID; }
    public String getCargo_nombre() { return cargo_nombre; }
    public void setCargo_nombre(String cargo_nombre) { this.cargo_nombre = cargo_nombre; }
}