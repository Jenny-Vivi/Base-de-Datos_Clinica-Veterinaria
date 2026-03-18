package vista;

import DAO.Conexion;
import controlador.VeterinarioControlador;

/**
 *
 * @author USER
 */
public class Inicio {

    public static void main(String[] args) {

        Conexion.conectar();

        VentanaPrincipal ventana = new VentanaPrincipal();
        ventana.setVisible(true);

        new VeterinarioControlador(ventana);

    }

}
