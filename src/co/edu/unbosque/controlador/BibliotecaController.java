package co.edu.unbosque.controlador;

import co.edu.unbosque.modelo.Libro;
import co.edu.unbosque.modelo.Prestamo;
import co.edu.unbosque.modelo.Usuario;
import co.edu.unbosque.modelo.excepciones.BibliotecaException;
import co.edu.unbosque.modelo.Biblioteca;
import co.edu.unbosque.vista.VistaConsola;
import java.util.List;

public class BibliotecaController {

    private final VistaConsola vista;
    private final Biblioteca servicio;

    public BibliotecaController() {
        this.vista = new VistaConsola();
        this.servicio = new Biblioteca();
    }

    public void run() {
        int op;
        do {
            vista.mostrar(menuPrincipal());
            op = vista.leerEntero("Opción: ");

            switch (op) {
                case 1 -> registrarUsuario();
                case 2 -> actualizarUsuario();
                case 3 -> eliminarUsuario();
                case 4 -> listarUsuarios();

                case 5 -> registrarLibro();
                case 6 -> actualizarLibro();
                case 7 -> eliminarLibro();
                case 8 -> listarLibros();
                case 9 -> buscarLibroPorTitulo();

                case 10 -> crearPrestamo();
                case 11 -> devolverPrestamo();
                case 12 -> eliminarPrestamo();
                case 13 -> listarPrestamos();
                case 14 -> listarPrestamosActivos();
                case 15 -> buscarPrestamosPorUsuario();

                case 0 -> vista.mostrar("Saliendo...");
                default -> vista.mostrar("Opción inválida.");
            }

            if (op != 0) vista.pausa();

        } while (op != 0);
    }


    private void registrarUsuario() {
        try {
            int id = vista.leerEntero("ID usuario: ");
            String nombre = vista.leerTexto("Nombre: ");
            String correo = vista.leerTexto("Correo: ");

            servicio.registrarUsuario(id, nombre, correo);
            vista.mostrar("Usuario registrado.");
        } catch (BibliotecaException e) {
            vista.mostrar(e.getMessage());
        }
    }

    private void actualizarUsuario() {
        try {
            int id = vista.leerEntero("ID usuario a actualizar: ");
            String nombre = vista.leerTexto("Nuevo nombre: ");
            String correo = vista.leerTexto("Nuevo correo: ");

            servicio.actualizarUsuario(id, nombre, correo);
            vista.mostrar("Usuario actualizado.");
        } catch (BibliotecaException e) {
            vista.mostrar(e.getMessage());
        }
    }

    private void eliminarUsuario() {
        try {
            int id = vista.leerEntero("ID usuario a eliminar: ");
            servicio.eliminarUsuario(id);
            vista.mostrar("Usuario eliminado.");
        } catch (BibliotecaException e) {
            vista.mostrar(e.getMessage());
        }
    }

    private void listarUsuarios() {
        List<Usuario> usuarios = servicio.listarUsuarios();
        if (usuarios.isEmpty()) {
            vista.mostrar("No hay usuarios registrados.");
            return;
        }
        vista.mostrar("=== USUARIOS ===");
        for (Usuario u : usuarios) {
            vista.mostrar(u.toString());
        }
    }


    private void registrarLibro() {
        try {
            int id = vista.leerEntero("ID libro: ");
            String titulo = vista.leerTexto("Título: ");
            String autor = vista.leerTexto("Autor: ");
            String isbn = vista.leerTexto("ISBN: ");

            servicio.registrarLibro(id, titulo, autor, isbn);
            vista.mostrar("Libro registrado.");
        } catch (BibliotecaException e) {
            vista.mostrar( e.getMessage());
        }
    }

    private void actualizarLibro() {
        try {
            int id = vista.leerEntero("ID libro a actualizar: ");
            String titulo = vista.leerTexto("Nuevo título: ");
            String autor = vista.leerTexto("Nuevo autor: ");
            String isbn = vista.leerTexto("Nuevo ISBN: ");
            boolean disponible = vista.leerBoolean("¿Disponible?");

            servicio.actualizarLibro(id, titulo, autor, isbn, disponible);
            vista.mostrar("Libro actualizado.");
        } catch (BibliotecaException e) {
            vista.mostrar(e.getMessage());
        }
    }

    private void eliminarLibro() {
        try {
            int id = vista.leerEntero("ID libro a eliminar: ");
            servicio.eliminarLibro(id);
            vista.mostrar("Libro eliminado.");
        } catch (BibliotecaException e) {
            vista.mostrar(e.getMessage());
        }
    }

    private void listarLibros() {
        List<Libro> libros = servicio.listarLibros();
        if (libros.isEmpty()) {
            vista.mostrar("No hay libros registrados.");
            return;
        }
        vista.mostrar("=== LIBROS ===");
        for (Libro l : libros) {
            vista.mostrar(l.toString());
        }
    }

    private void buscarLibroPorTitulo() {
        try {
            String texto = vista.leerTexto("Buscar título (contiene): ");
            List<Libro> libros = servicio.buscarLibrosPorTitulo(texto);

            if (libros.isEmpty()) {
                vista.mostrar("No se encontraron libros con ese título.");
                return;
            }

            vista.mostrar("=== RESULTADOS ===");
            for (Libro l : libros) {
                vista.mostrar(l.toString());
            }
        } catch (BibliotecaException e) {
            vista.mostrar(e.getMessage());
        }
    }

    private void crearPrestamo() {
        try {
            int idPrestamo = vista.leerEntero("ID préstamo: ");
            int idUsuario = vista.leerEntero("ID usuario: ");
            int idLibro = vista.leerEntero("ID libro: ");

            servicio.crearPrestamo(idPrestamo, idUsuario, idLibro);
            vista.mostrar("Préstamo creado.");
        } catch (BibliotecaException e) {
            vista.mostrar(e.getMessage());
        }
    }

    private void devolverPrestamo() {
        try {
            int idPrestamo = vista.leerEntero("ID préstamo a devolver: ");
            servicio.devolverPrestamo(idPrestamo);
            vista.mostrar("Préstamo devuelto.");
        } catch (BibliotecaException e) {
            vista.mostrar(e.getMessage());
        }
    }

    private void eliminarPrestamo() {
        try {
            int idPrestamo = vista.leerEntero("ID préstamo a eliminar: ");
            servicio.eliminarPrestamo(idPrestamo);
            vista.mostrar("Préstamo eliminado.");

        } catch (BibliotecaException e) {
            throw new RuntimeException(e);
        }
    }

    private void listarPrestamos() {
        List<Prestamo> prestamos = servicio.listarPrestamos();
        if (prestamos.isEmpty()) {
            vista.mostrar("No hay préstamos registrados.");
            return;
        }
        vista.mostrar("=== PRÉSTAMOS (TODOS) ===");
        for (Prestamo p : prestamos) {
            vista.mostrar(p.toString());
        }
    }

    private void listarPrestamosActivos() {
        List<Prestamo> activos = servicio.listarPrestamosActivos();
        if (activos.isEmpty()) {
            vista.mostrar("No hay préstamos activos.");
            return;
        }
        vista.mostrar("=== PRÉSTAMOS ACTIVOS ===");
        for (Prestamo p : activos) {
            vista.mostrar(p.toString());
        }
    }

    private void buscarPrestamosPorUsuario() {
        try {
            int idUsuario = vista.leerEntero("ID usuario: ");
            List<Prestamo> lista = servicio.buscarPrestamosPorUsuario(idUsuario);

            if (lista.isEmpty()) {
                vista.mostrar("Ese usuario no tiene préstamos.");
                return;
            }

            vista.mostrar("=== PRÉSTAMOS DEL USUARIO " + idUsuario + " ===");
            for (Prestamo p : lista) {
                vista.mostrar(p.toString());
            }
        } catch (BibliotecaException e) {
            vista.mostrar(e.getMessage());
        }
    }

    private String menuPrincipal() {
        return """
        ==============================
               SISTEMA BIBLIOTECA
        ==============================
        USUARIOS
          1. Registrar usuario
          2. Actualizar usuario
          3. Eliminar usuario
          4. Listar usuarios

        LIBROS
          5. Registrar libro
          6. Actualizar libro
          7. Eliminar libro
          8. Listar libros
          9. Buscar libro por título

        PRÉSTAMOS
          10. Crear préstamo
          11. Devolver préstamo
          12. Eliminar préstamo (si aplica)
          13. Listar todos los préstamos
          14. Listar préstamos activos
          15. Buscar préstamos por usuario

          0. Salir
        """;
    }
}