package modelo;

/**
 *
 * @author USER
 */
public class ValidacionVeterinario {

    public static boolean validarNumero(String texto) {
        return texto != null && texto.matches("\\d+");
    }

    public static boolean validarNombre(String texto) {
        boolean match = texto.matches("([A-Z][a-z]+\\s?)+");
        return match;
    }

}
