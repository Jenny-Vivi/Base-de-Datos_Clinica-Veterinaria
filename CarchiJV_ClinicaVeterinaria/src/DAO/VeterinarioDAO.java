package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.sql.ResultSet;
import java.util.ArrayList;

import modelo.Veterinario;

/**
 *
 * @author USER
 */
public class VeterinarioDAO {

    Connection con;
    Statement sentencia;

    public boolean agregarVeterinario(Veterinario j) {
        con = Conexion.conectar();

        try {
            PreparedStatement sentencia = con.prepareStatement(
                    "INSERT INTO Veterinario (codVeterinario, nombresVeterinario, apellidosVeterinario, fechaNacimientoVeterinario) "
                    + "VALUES (?, ?, ?, ?)"
            );
            sentencia.setInt(1, j.getCodigo());
            sentencia.setString(2, j.getNombre());
            sentencia.setString(3, j.getApellido());
            sentencia.setString(4, j.getFechaNacimiento());
            sentencia.executeUpdate();
            return true;

        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    public boolean existeVeterinario(int codVeterinario) {
        con = Conexion.conectar();
        try {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM Veterinario WHERE codVeterinario = ?");
            ps.setInt(1, codVeterinario);
            ResultSet rs = ps.executeQuery();
            return rs.next(); // true si ya existe
        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    public Veterinario obtenerVeterinarioPorCodigo(int codVeterinario) {
        Veterinario v = null;
        Connection con = Conexion.conectar();
        try {
            String sql = "SELECT nombresVeterinario, apellidosVeterinario FROM Veterinario WHERE codVeterinario = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, codVeterinario);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String nombre = rs.getString("nombresVeterinario");
                String apellido = rs.getString("apellidosVeterinario");
                v = new Veterinario(); //constructor vacío
                v.setNombre(nombre);
                v.setApellido(apellido);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return v;
    }

    public void agregarVeterinarioEspecialidad(int codVeterinario, int codEspecialidad) {
        Connection con = Conexion.conectar();
        try {
            String sql = "INSERT INTO VeterinarioEspecialidad (codVeterinario, codEspecialidad ) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, codVeterinario);
            ps.setInt(2, codEspecialidad);
            ps.executeUpdate();
            ps.close();
            con.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ResultSet listarVeterinariosSimples() {
        try {
            con = Conexion.conectar();
            sentencia = Conexion.obtenerSentencia(con);
            String sql = "SELECT v.codVeterinario, v.nombresVeterinario, v.apellidosVeterinario, v.fechaNacimientoVeterinario "
                    + "FROM Veterinario v";
            return sentencia.executeQuery(sql);
        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    public ArrayList<String> obtenerEspecialidadesPorVeterinario(int codVeterinario) {
        ArrayList<String> especialidades = new ArrayList<>();
        try {
            con = Conexion.conectar();
            String sql = "SELECT e.nombreEspecialidad FROM VeterinarioEspecialidad ve "
                    + "INNER JOIN Especialidad e ON ve.codEspecialidad = e.codEspecialidad "
                    + "WHERE ve.codVeterinario = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, codVeterinario);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                especialidades.add(rs.getString("nombreEspecialidad"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return especialidades;
    }

    public ArrayList<String> buscarVeterinario(int codVeterinario) {
        ArrayList<String> datos = new ArrayList<>();
        try {
            con = Conexion.conectar();
            String sql = "SELECT v.nombresVeterinario, v.apellidosVeterinario, v.fechaNacimientoVeterinario, e.nombreEspecialidad "
                    + "FROM Veterinario v "
                    + "INNER JOIN VeterinarioEspecialidad ve ON v.codVeterinario = ve.codVeterinario "
                    + "INNER JOIN Especialidad e ON ve.codEspecialidad = e.codEspecialidad "
                    + "WHERE v.codVeterinario = ?";
            PreparedStatement sentencia = con.prepareStatement(sql);
            sentencia.setInt(1, codVeterinario);
            ResultSet rs = sentencia.executeQuery();

            boolean first = true;
            while (rs.next()) {
                if (first) {
                    datos.add(rs.getString(1)); // nombre
                    datos.add(rs.getString(2)); // apellido
                    datos.add(rs.getString(3)); // fecha
                    first = false;
                }
                datos.add(rs.getString(4)); // especialidad
            }
        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return datos;
    }

    public boolean actualizarVeterinario(Veterinario v) {
        try {
            con = Conexion.conectar();
            String sql = "UPDATE Veterinario SET nombresVeterinario = ?, apellidosVeterinario = ?, fechaNacimientoVeterinario = ? WHERE codVeterinario = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, v.getNombre());
            ps.setString(2, v.getApellido());
            ps.setString(3, v.getFechaNacimiento());
            ps.setInt(4, v.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    public void eliminarVeterinarioEspecialidades(int codVeterinario) {
        try {
            con = Conexion.conectar();
            String sql = "DELETE FROM VeterinarioEspecialidad WHERE codVeterinario = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, codVeterinario);
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public boolean eliminarVeterinario(int codVeterinario) {
        con = Conexion.conectar();
        try {
            // Primero eliminar las relaciones en la tabla intermedia
            PreparedStatement ps1 = con.prepareStatement("DELETE FROM VeterinarioEspecialidad WHERE codVeterinario = ?");
            ps1.setInt(1, codVeterinario);
            ps1.executeUpdate();

            // Luego eliminar el veterinario
            PreparedStatement ps2 = con.prepareStatement("DELETE FROM Veterinario WHERE codVeterinario = ?");
            ps2.setInt(1, codVeterinario);
            int filas = ps2.executeUpdate();

            return filas > 0;
        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    public boolean existeCodigo(int codVeterinario) {
        con = Conexion.conectar();
        try {
            PreparedStatement ps = con.prepareStatement("SELECT 1 FROM Veterinario WHERE codVeterinario = ?");
            ps.setInt(1, codVeterinario);
            ResultSet rs = ps.executeQuery();
            return rs.next(); // true si encontro algo
        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

}
