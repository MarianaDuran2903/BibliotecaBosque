package co.edu.unbosque.modelo.persistencia;

import java.util.Objects;

public class UsuarioDTO {

    private int id;
    private String nombre;
    private String correo;

    public UsuarioDTO(int id, String nombre, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public void setId(int id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setCorreo(String correo) { this.correo = correo; }

}