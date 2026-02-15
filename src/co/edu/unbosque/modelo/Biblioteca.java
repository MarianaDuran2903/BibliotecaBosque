package co.edu.unbosque.modelo;

import co.edu.unbosque.modelo.excepciones.*;
import co.edu.unbosque.modelo.persistencia.LibroDTO;
import co.edu.unbosque.modelo.persistencia.MapHandler;
import co.edu.unbosque.modelo.persistencia.PrestamoDTO;
import co.edu.unbosque.modelo.persistencia.UsuarioDTO;
import co.edu.unbosque.modelo.persistencia.repositorio.LibroDAO;
import co.edu.unbosque.modelo.persistencia.repositorio.PrestamoDAO;
import co.edu.unbosque.modelo.persistencia.repositorio.UsuarioDAO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Biblioteca {


    private final UsuarioDAO usuarioDAO;
    private final LibroDAO libroDAO;
    private final PrestamoDAO prestamoDAO;
    private final MapHandler mapper;

    public Biblioteca() {
        this.usuarioDAO = new UsuarioDAO();
        this.libroDAO = new LibroDAO();
        this.prestamoDAO = new PrestamoDAO();
        this.mapper = new MapHandler();
    }

    public void registrarUsuario(int id, String nombre, String correo) throws BibliotecaException {
        validarIdPositivo(id);
        validarTexto(nombre, "nombre");
        validarCorreo(correo);

        if (usuarioDAO.findById(id) != null) {
            throw new OperacionNoPermitidaException("Ya existe un usuario con id " + id);
        }
        if (usuarioDAO.findByCorreo(correo) != null) {
            throw new OperacionNoPermitidaException("Ya existe un usuario con correo " + correo);
        }

        Usuario modelo = new Usuario(id, nombre.trim(), correo.trim());
        UsuarioDTO dto = mapper.usuarioAModeloDTO(modelo);

        if (!usuarioDAO.add(dto)) {
            throw new OperacionNoPermitidaException("No fue posible registrar el usuario.");
        }
    }

    public void actualizarUsuario(int id, String nuevoNombre, String nuevoCorreo) throws BibliotecaException {
        validarIdPositivo(id);
        validarTexto(nuevoNombre, "nombre");
        validarCorreo(nuevoCorreo);

        UsuarioDTO existente = usuarioDAO.findById(id);
        if (existente == null) {
            throw new NoEncontradoException("No existe usuario con id " + id);
        }

        UsuarioDTO otro = usuarioDAO.findByCorreo(nuevoCorreo);
        if (otro != null && otro.getId() != id) {
            throw new OperacionNoPermitidaException("Ese correo ya está registrado por otro usuario.");
        }

        Usuario actualizado = new Usuario(id, nuevoNombre.trim(), nuevoCorreo.trim());
        if (!usuarioDAO.update(mapper.usuarioAModeloDTO(actualizado))) {
            throw new OperacionNoPermitidaException("No fue posible actualizar el usuario.");
        }
    }

    public void eliminarUsuario(int id) throws BibliotecaException {
        validarIdPositivo(id);

        if (usuarioDAO.findById(id) == null) {
            throw new NoEncontradoException("No existe usuario con id " + id);
        }

        List<PrestamoDTO> prestamosUsuario = prestamoDAO.findByUsuario(id);
        for (PrestamoDTO p : prestamosUsuario) {
            if (p.isActivo()) {
                throw new OperacionNoPermitidaException("No se puede eliminar: el usuario tiene préstamos activos.");
            }
        }

        if (!usuarioDAO.deleteById(id)) {
            throw new OperacionNoPermitidaException("No fue posible eliminar el usuario.");
        }
    }

    public Usuario buscarUsuarioPorId(int id) throws BibliotecaException {
        validarIdPositivo(id);
        UsuarioDTO dto = usuarioDAO.findById(id);
        if (dto == null) throw new NoEncontradoException("No existe usuario con id " + id);
        return mapper.usuarioDTOAModelo(dto);
    }

    public List<Usuario> listarUsuarios() {
        List<Usuario> res = new ArrayList<>();
        for (UsuarioDTO dto : usuarioDAO.getAll()) {
            res.add(mapper.usuarioDTOAModelo(dto));
        }
        return res;
    }


    public void registrarLibro(int id, String titulo, String autor, String isbn) throws BibliotecaException {
        validarIdPositivo(id);
        validarTexto(titulo, "título");
        validarTexto(autor, "autor");
        validarTexto(isbn, "isbn");

        if (libroDAO.findById(id) != null) {
            throw new OperacionNoPermitidaException("Ya existe un libro con id " + id);
        }
        if (libroDAO.findByIsbn(isbn) != null) {
            throw new OperacionNoPermitidaException("Ya existe un libro con ISBN " + isbn);
        }

        Libro modelo = new Libro(id, titulo.trim(), autor.trim(), isbn.trim(), true);
        if (!libroDAO.add(mapper.libroAModeloDTO(modelo))) {
            throw new OperacionNoPermitidaException("No fue posible registrar el libro.");
        }
    }

    public void actualizarLibro(int id, String titulo, String autor, String isbn, boolean disponible) throws BibliotecaException {
        validarIdPositivo(id);
        validarTexto(titulo, "título");
        validarTexto(autor, "autor");
        validarTexto(isbn, "isbn");

        LibroDTO existente = libroDAO.findById(id);
        if (existente == null) throw new NoEncontradoException("No existe libro con id " + id);

        if (disponible) {
            PrestamoDTO activo = prestamoDAO.findActivoByLibro(id);
            if (activo != null) {
                throw new OperacionNoPermitidaException("No se puede marcar disponible: el libro tiene un préstamo activo.");
            }
        }

        LibroDTO otro = libroDAO.findByIsbn(isbn);
        if (otro != null && otro.getId() != id) {
            throw new OperacionNoPermitidaException("Ese ISBN ya está registrado por otro libro.");
        }

        Libro actualizado = new Libro(id, titulo.trim(), autor.trim(), isbn.trim(), disponible);
        if (!libroDAO.update(mapper.libroAModeloDTO(actualizado))) {
            throw new OperacionNoPermitidaException("No fue posible actualizar el libro.");
        }
    }

    public void eliminarLibro(int id) throws BibliotecaException {
        validarIdPositivo(id);

        if (libroDAO.findById(id) == null) {
            throw new NoEncontradoException("No existe libro con id " + id);
        }

        PrestamoDTO activo = prestamoDAO.findActivoByLibro(id);
        if (activo != null) {
            throw new OperacionNoPermitidaException("No se puede eliminar: el libro está en préstamo activo.");
        }

        if (!libroDAO.deleteById(id)) {
            throw new OperacionNoPermitidaException("No fue posible eliminar el libro.");
        }
    }

    public Libro buscarLibroPorId(int id) throws BibliotecaException {
        validarIdPositivo(id);
        LibroDTO dto = libroDAO.findById(id);
        if (dto == null) throw new NoEncontradoException("No existe libro con id " + id);
        return mapper.libroDTOAModelo(dto);
    }

    public List<Libro> buscarLibrosPorTitulo(String texto) throws BibliotecaException {
        validarTexto(texto, "texto de búsqueda");
        List<Libro> res = new ArrayList<>();
        for (LibroDTO dto : libroDAO.findByTitulo(texto)) {
            res.add(mapper.libroDTOAModelo(dto));
        }
        return res;
    }

    public List<Libro> listarLibros() {
        List<Libro> res = new ArrayList<>();
        for (LibroDTO dto : libroDAO.getAll()) {
            res.add(mapper.libroDTOAModelo(dto));
        }
        return res;
    }

    public void crearPrestamo(int idPrestamo, int idUsuario, int idLibro) throws BibliotecaException {
        validarIdPositivo(idPrestamo);
        validarIdPositivo(idUsuario);
        validarIdPositivo(idLibro);

        if (prestamoDAO.findById(idPrestamo) != null) {
            throw new OperacionNoPermitidaException("Ya existe un préstamo con id " + idPrestamo);
        }

        UsuarioDTO u = usuarioDAO.findById(idUsuario);
        if (u == null) throw new NoEncontradoException("No existe usuario con id " + idUsuario);

        LibroDTO l = libroDAO.findById(idLibro);
        if (l == null) throw new NoEncontradoException("No existe libro con id " + idLibro);

        if (!l.isDisponible()) {
            throw new OperacionNoPermitidaException("El libro no está disponible.");
        }

        if (prestamoDAO.findActivoByLibro(idLibro) != null) {
            throw new OperacionNoPermitidaException("El libro ya tiene un préstamo activo.");
        }

        Prestamo prestamo = new Prestamo(idPrestamo, idUsuario, idLibro, LocalDate.now(), null);
        if (!prestamoDAO.add(mapper.prestamoAModeloDTO(prestamo))) {
            throw new OperacionNoPermitidaException("No fue posible crear el préstamo.");
        }

        Libro actualizado = new Libro(l.getId(), l.getTitulo(), l.getAutor(), l.getIsbn(), false);
        libroDAO.update(mapper.libroAModeloDTO(actualizado));
    }

    public void eliminarPrestamo(int idPrestamo) throws BibliotecaException {
        validarIdPositivo(idPrestamo);

        PrestamoDTO p = prestamoDAO.findById(idPrestamo);
        if (p == null) throw new NoEncontradoException("No existe préstamo con id " + idPrestamo);
        if (p.isActivo()) throw new OperacionNoPermitidaException("No se puede eliminar un préstamo activo. Devuélvelo primero.");

        if (!prestamoDAO.deleteById(idPrestamo)) {
            throw new OperacionNoPermitidaException("No fue posible eliminar el préstamo.");
        }
    }

    public void devolverPrestamo(int idPrestamo) throws BibliotecaException {
        validarIdPositivo(idPrestamo);

        PrestamoDTO p = prestamoDAO.findById(idPrestamo);
        if (p == null) throw new NoEncontradoException("No existe préstamo con id " + idPrestamo);

        if (!p.isActivo()) {
            throw new OperacionNoPermitidaException("Ese préstamo ya fue devuelto.");
        }

        boolean ok = prestamoDAO.marcarDevolucion(idPrestamo, LocalDate.now());
        if (!ok) throw new OperacionNoPermitidaException("No fue posible marcar la devolución.");

        LibroDTO l = libroDAO.findById(p.getIdLibro());
        if (l != null) {
            Libro actualizado = new Libro(l.getId(), l.getTitulo(), l.getAutor(), l.getIsbn(), true);
            libroDAO.update(mapper.libroAModeloDTO(actualizado));
        }
    }

    public List<Prestamo> listarPrestamosActivos() {
        List<Prestamo> res = new ArrayList<>();
        for (PrestamoDTO dto : prestamoDAO.getActivos()) {
            res.add(mapper.prestamoDTOAModelo(dto));
        }
        return res;
    }

    public List<Prestamo> listarPrestamos() {
        List<Prestamo> res = new ArrayList<>();
        for (PrestamoDTO dto : prestamoDAO.getAll()) {
            res.add(mapper.prestamoDTOAModelo(dto));
        }
        return res;
    }

    public List<Prestamo> buscarPrestamosPorUsuario(int idUsuario) throws BibliotecaException {
        validarIdPositivo(idUsuario);
        if (usuarioDAO.findById(idUsuario) == null) {
            throw new NoEncontradoException("No existe usuario con id " + idUsuario);
        }

        List<Prestamo> res = new ArrayList<>();
        for (PrestamoDTO dto : prestamoDAO.findByUsuario(idUsuario)) {
            res.add(mapper.prestamoDTOAModelo(dto));
        }
        return res;
    }

    private void validarIdPositivo(int id) throws ValidacionException {
        if (id <= 0) throw new ValidacionException("El id debe ser mayor que 0.");
    }

    private void validarTexto(String s, String campo) throws ValidacionException {
        if (s == null || s.trim().isEmpty()) {
            throw new ValidacionException("El campo " + campo + " no puede estar vacío.");
        }
    }

    private void validarCorreo(String correo) throws ValidacionException {
        validarTexto(correo, "correo");
        String c = correo.trim();
        if (!c.contains("@") || c.startsWith("@") || c.endsWith("@")) {
            throw new ValidacionException("Correo inválido: " + correo);
        }
    }
}