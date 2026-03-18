package modelo;

/**
 *
 * @author USER
 */
public class Veterinario {

    private int codigo;
    private String nombre;
    private String apellido;
    private String fechaNacimiento;

    public Veterinario() {
    }

    public Veterinario(int codigo, String nombre, String apellido, String fechaNacimiento) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

}
