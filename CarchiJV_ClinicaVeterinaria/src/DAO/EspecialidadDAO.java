package DAO;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.sql.PreparedStatement;

/**
 *
 * @author USER
 */
public class EspecialidadDAO {

    public ResultSet listarEspecialidad() {
        Connection con = Conexion.conectar();
        ResultSet listado = null;
        try {
            Statement sentencia = con.createStatement();
            listado = sentencia.executeQuery("SELECT * from Especialidad");

        } catch (SQLException ex) {
            Logger.getLogger(EspecialidadDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return listado;

    }

    public int obtenerIdPorDescripcion(String descripcion) {
        int id = -1;
        Connection con = Conexion.conectar();
        try {
            String sql = "SELECT codEspecialidad FROM Especialidad WHERE nombreEspecialidad = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, descripcion);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                id = rs.getInt("codEspecialidad");
            }
            rs.close();
            ps.close();
            con.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return id;
    }

}
