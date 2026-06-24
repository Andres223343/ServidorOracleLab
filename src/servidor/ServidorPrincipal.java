package servidor;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

import modelos.Empleado;
import modelos.Peticion;

public class ServidorPrincipal {
    
    // Credenciales de Oracle 21c XE
    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    private static final String USUARIO = "Poli01";
    private static final String CONTRASENA = "1083";
    private static final int PUERTO = 5000;

    public static void main(String[] args) {
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("✅ Servidor CRUD de Empleados iniciado.");
            System.out.println("🎧 Escuchando en el puerto " + PUERTO + "...");

            while (true) {
                Socket cliente = servidor.accept();
                
                try (ObjectOutputStream salida = new ObjectOutputStream(cliente.getOutputStream());
                     ObjectInputStream entrada = new ObjectInputStream(cliente.getInputStream())) {
                    
                    Peticion peticion = (Peticion) entrada.readObject();
                    String accion = peticion.getAccion();
                    System.out.println("Acción solicitada: " + accion);

                    // --- ENRUTADOR DE COMANDOS ---
                    if (accion.equals("LEER_EMPLEADOS")) {
                        salida.writeObject(obtenerEmpleados());
                        
                    } else if (accion.equals("INSERTAR_EMPLEADO")) {
                        Empleado emp = (Empleado) peticion.getDatos();
                        salida.writeObject(insertarEmpleado(emp));
                        
                    } else if (accion.equals("ACTUALIZAR_EMPLEADO")) {
                        Empleado emp = (Empleado) peticion.getDatos();
                        salida.writeObject(actualizarEmpleado(emp));
                        
                    } else if (accion.equals("ELIMINAR_EMPLEADO")) {
                        Empleado emp = (Empleado) peticion.getDatos();
                        salida.writeObject(eliminarConHistorico(emp.getEmpl_ID()));
                        
                    }else if (accion.equals("LEER_HISTORICO")) {
                        salida.writeObject(obtenerHistorico());
                        System.out.println("Historial de auditoría enviado al cliente.");
                    }   
                        else {
                        salida.writeObject("Acción no reconocida por el servidor.");
                    }
                } catch (Exception e) {
                    System.err.println("Error procesando la petición del cliente.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

// --- 1. READ (Consultar con Doble JOIN) ---
    private static ArrayList<Empleado> obtenerEmpleados() {
        ArrayList<Empleado> lista = new ArrayList<>();
        // SQL con JOIN a DEPARTAMENTOS y CARGOS
        String sql = "SELECT e.empl_ID, e.empl_primer_nombre, e.empl_email, e.empl_sueldo, " +
                     "e.empl_dpto_ID, d.dpto_nombre, e.empl_cargo_ID, c.cargo_nombre " +
                     "FROM EMPLEADOS e " +
                     "LEFT JOIN DEPARTAMENTOS d ON e.empl_dpto_ID = d.dpto_ID " +
                     "LEFT JOIN CARGOS c ON e.empl_cargo_ID = c.cargo_ID";
        
        try (Connection conn = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String dptoTxt = rs.getString("dpto_nombre");
                if (dptoTxt == null) dptoTxt = "Sin Asignar";
                
                String cargoTxt = rs.getString("cargo_nombre");
                if (cargoTxt == null) cargoTxt = "Sin Cargo";

                Empleado emp = new Empleado(
                    rs.getInt("empl_ID"),
                    rs.getString("empl_primer_nombre"),
                    rs.getString("empl_email"),
                    rs.getDouble("empl_sueldo"),
                    rs.getInt("empl_dpto_ID"),
                    dptoTxt,
                    rs.getInt("empl_cargo_ID"),
                    cargoTxt
                );
                lista.add(emp);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // --- 2. CREATE (Insertar incluyendo Cargo) ---
    private static String insertarEmpleado(Empleado emp) {
        String sql = "INSERT INTO EMPLEADOS (empl_primer_nombre, empl_email, empl_sueldo, empl_dpto_ID, empl_cargo_ID) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, emp.getPrimer_nombre());
            pstmt.setString(2, emp.getEmail());
            pstmt.setDouble(3, emp.getSueldo());
            pstmt.setInt(4, emp.getDpto_ID());
            pstmt.setInt(5, emp.getCargo_ID()); // Nuevo
            
            int filas = pstmt.executeUpdate();
            return filas > 0 ? "Empleado registrado exitosamente." : "No se pudo registrar el empleado.";
        } catch (Exception e) {
            return "Error SQL al insertar: " + e.getMessage();
        }
    }

    // --- 3. UPDATE (Actualizar incluyendo Cargo) ---
    private static String actualizarEmpleado(Empleado emp) {
        String sql = "UPDATE EMPLEADOS SET empl_primer_nombre = ?, empl_email = ?, empl_sueldo = ?, empl_dpto_ID = ?, empl_cargo_ID = ? WHERE empl_ID = ?";
        
        try (Connection conn = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, emp.getPrimer_nombre());
            pstmt.setString(2, emp.getEmail());
            pstmt.setDouble(3, emp.getSueldo());
            pstmt.setInt(4, emp.getDpto_ID());
            pstmt.setInt(5, emp.getCargo_ID()); // Nuevo
            pstmt.setInt(6, emp.getEmpl_ID());
            
            int filas = pstmt.executeUpdate();
            return filas > 0 ? "Datos del empleado actualizados." : "No se encontró el ID del empleado.";
        } catch (Exception e) {
            return "Error SQL al actualizar: " + e.getMessage();
        }
    }

    // --- 4. DELETE (Eliminar con Transacción ACID a Histórico) ---
    private static String eliminarConHistorico(int idEmpleado) {
        String insertHistorico = "INSERT INTO HISTORICO (emphist_fecha_retiro, emphist_empl_ID, emphist_dpto_ID) " +
                                 "SELECT SYSDATE, empl_ID, empl_dpto_ID FROM EMPLEADOS WHERE empl_ID = ?";
        String deleteEmpleado = "DELETE FROM EMPLEADOS WHERE empl_ID = ?";
        
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
            
            // 🛑 INICIO DE LA TRANSACCIÓN (Atomicidad)
            conn.setAutoCommit(false); 
            
            // Paso 1: Copiar a Histórico
            try (PreparedStatement pstmtInsert = conn.prepareStatement(insertHistorico)) {
                pstmtInsert.setInt(1, idEmpleado);
                int copiados = pstmtInsert.executeUpdate();
                if (copiados == 0) {
                    conn.rollback(); // Deshacer todo si no existía el empleado
                    return "No se pudo pasar al histórico. ¿Seguro que el ID existe?";
                }
            }
            
            // Paso 2: Borrar de Empleados
            try (PreparedStatement pstmtDelete = conn.prepareStatement(deleteEmpleado)) {
                pstmtDelete.setInt(1, idEmpleado);
                pstmtDelete.executeUpdate();
            }
            
            // ✅ CONFIRMAR TRANSACCIÓN
            conn.commit(); 
            return "Empleado eliminado y respaldado en la tabla Histórico exitosamente.";
            
        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback(); // 🔙 REVERTIR EN CASO DE ERROR
            } catch (Exception ex) {}
            return "Error en la transacción ACID: " + e.getMessage();
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true); // Restaurar el comportamiento por defecto
                    conn.close();
                }
            } catch (Exception e) {}
        }
    }
    
    private static ArrayList<modelos.Historico> obtenerHistorico() {
        ArrayList<modelos.Historico> lista = new ArrayList<>();
        // NUEVO SQL: JOIN con DEPARTAMENTOS
        String sql = "SELECT h.emphist_ID, TO_CHAR(h.emphist_fecha_retiro, 'YYYY-MM-DD HH24:MI:SS') as fecha, " +
                     "h.emphist_empl_ID, h.emphist_dpto_ID, d.dpto_nombre " +
                     "FROM HISTORICO h " +
                     "LEFT JOIN DEPARTAMENTOS d ON h.emphist_dpto_ID = d.dpto_ID " +
                     "ORDER BY h.emphist_fecha_retiro DESC";
        
        try (Connection conn = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String nombreDpto = rs.getString("dpto_nombre");
                if (nombreDpto == null) nombreDpto = "Área Desconocida"; 

                modelos.Historico hist = new modelos.Historico(
                    rs.getInt("emphist_ID"),
                    rs.getString("fecha"),
                    rs.getInt("emphist_empl_ID"),
                    rs.getInt("emphist_dpto_ID"),
                    nombreDpto // Agregamos el nombre extraído
                );
                lista.add(hist);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }
}