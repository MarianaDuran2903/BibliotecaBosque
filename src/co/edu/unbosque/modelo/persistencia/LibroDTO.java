package co.edu.unbosque.modelo.persistencia;

import java.util.Objects;

public class LibroDTO {
    private int id;
    private String titulo;
    private String autor;
    private String isbn;
    private boolean disponible;

    public LibroDTO(int id, String titulo, String autor, String isbn, boolean disponible) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.disponible = disponible;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getIsbn() { return isbn; }
    public boolean isDisponible() { return disponible; }
    public void setId(int id) { this.id = id; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setAutor(String autor) { this.autor = autor; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

}