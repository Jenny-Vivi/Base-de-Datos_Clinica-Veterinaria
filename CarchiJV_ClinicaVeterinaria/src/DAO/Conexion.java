package DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author USER
 */
public class Conexion {

    private static Connection con;
    private static Statement sentencia;

    public static Connection conectar() {
        try {
            if (con != null && con.isValid(0)) {
                System.out.println("no voy a crear otra conexion");
            } else {
                con = DriverManager.getConnection("jdbc:mysql://localhost:3306/ClinicVeterinario", "root", "vivi");
                System.out.println("Conexion existosa");

            }
        } catch (SQLException ex) {
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, null, ex);
        }
        return con;
    }

    public static Statement obtenerSentencia(Connection con) {

        try {
            if (sentencia == null) {
                Statement sentencia = con.createStatement();
                return sentencia;
            }
        } catch (SQLException ex) {
            Logger.getLogger(Conexion.class.getName()).log(Level.SEVERE, null, ex);
        }
        return sentencia;
    }
}
