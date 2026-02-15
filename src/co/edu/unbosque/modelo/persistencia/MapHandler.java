package co.edu.unbosque.modelo.persistencia;

import co.edu.unbosque.modelo.Libro;
import co.edu.unbosque.modelo.Prestamo;
import co.edu.unbosque.modelo.Usuario;

public class MapHandler {

    public UsuarioDTO usuarioAModeloDTO(Usuario u) {
        return new UsuarioDTO(u.getId(), u.getNombre(), u.getCorreo());
    }

    public Usuario usuarioDTOAModelo(UsuarioDTO dto) {
        return new Usuario(dto.getId(), dto.getNombre(), dto.getCorreo());
    }

    public LibroDTO libroAModeloDTO(Libro l) {
        return new LibroDTO(l.getId(), l.getTitulo(), l.getAutor(), l.getIsbn(), l.isDisponible());
    }

    public Libro libroDTOAModelo(LibroDTO dto) {
        return new Libro(dto.getId(), dto.getTitulo(), dto.getAutor(), dto.getIsbn(), dto.isDisponible());
    }

    public PrestamoDTO prestamoAModeloDTO(Prestamo p) {
        return new PrestamoDTO(p.getId(), p.getIdUsuario(), p.getIdLibro(), p.getFechaPrestamo(), p.getFechaDevolucion());
    }

    public Prestamo prestamoDTOAModelo(PrestamoDTO dto) {
        return new Prestamo(dto.getId(), dto.getIdUsuario(), dto.getIdLibro(), dto.getFechaPrestamo(), dto.getFechaDevolucion());
    }
}