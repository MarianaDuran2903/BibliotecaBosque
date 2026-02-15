package co.edu.unbosque.modelo.persistencia.repositorio;

import co.edu.unbosque.modelo.persistencia.LibroArchivoCSV;
import co.edu.unbosque.modelo.persistencia.LibroDTO;

import java.util.ArrayList;
import java.util.List;

public class LibroDAO implements InterfaceDAO<LibroDTO> {

    private ArrayList<LibroDTO> datos;
    private final LibroArchivoCSV archivo;

    public LibroDAO() {
        archivo = new LibroArchivoCSV();
        datos = archivo.leer();
    }

    private void recargar() {
        datos = archivo.leer();
    }

    private void guardar() {
        archivo.escribir(datos);
    }

    @Override
    public List<LibroDTO> getAll() {
        recargar();
        return new ArrayList<>(datos);
    }

    @Override
    public LibroDTO findById(int id) {
        recargar();
        for (LibroDTO l : datos) {
            if (l.getId() == id) return l;
        }
        return null;
    }

    public List<LibroDTO> findByTitulo(String texto) {
        recargar();
        ArrayList<LibroDTO> res = new ArrayList<>();
        if (texto == null) return res;

        String t = texto.trim().toLowerCase();
        for (LibroDTO l : datos) {
            String titulo = (l.getTitulo() == null) ? "" : l.getTitulo().toLowerCase();
            if (titulo.contains(t)) res.add(l);
        }
        return res;
    }

    public LibroDTO findByIsbn(String isbn) {
        recargar();
        if (isbn == null) return null;
        String x = isbn.trim();
        for (LibroDTO l : datos) {
            if (l.getIsbn() != null && l.getIsbn().trim().equals(x)) return l;
        }
        return null;
    }

    @Override
    public boolean add(LibroDTO x) {
        if (x == null) return false;
        recargar();

        if (findById(x.getId()) != null) return false;
        if (x.getIsbn() != null && !x.getIsbn().trim().isEmpty()) {
            if (findByIsbn(x.getIsbn()) != null) return false;
        }

        datos.add(x);
        guardar();
        return true;
    }

    @Override
    public boolean update(LibroDTO nuevo) {
        if (nuevo == null) return false;
        recargar();

        int idx = indexOfId(nuevo.getId());
        if (idx == -1) return false;

        if (nuevo.getIsbn() != null && !nuevo.getIsbn().trim().isEmpty()) {
            LibroDTO otro = findByIsbn(nuevo.getIsbn());
            if (otro != null && otro.getId() != nuevo.getId()) return false;
        }

        datos.set(idx, nuevo);
        guardar();
        return true;
    }

    @Override
    public boolean deleteById(int id) {
        recargar();
        int idx = indexOfId(id);
        if (idx == -1) return false;
        datos.remove(idx);
        guardar();
        return true;
    }

    private int indexOfId(int id) {
        for (int i = 0; i < datos.size(); i++) {
            if (datos.get(i).getId() == id) return i;
        }
        return -1;
    }
}