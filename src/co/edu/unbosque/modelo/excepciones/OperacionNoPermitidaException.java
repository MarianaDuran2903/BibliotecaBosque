package co.edu.unbosque.modelo.excepciones;

public class OperacionNoPermitidaException extends BibliotecaException {
    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}