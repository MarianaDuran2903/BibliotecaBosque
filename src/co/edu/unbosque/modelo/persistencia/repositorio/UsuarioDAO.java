package co.edu.unbosque.modelo.persistencia.repositorio;

import co.edu.unbosque.modelo.persistencia.UsuarioArchivoCSV;
import co.edu.unbosque.modelo.persistencia.UsuarioDTO;

import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO implements InterfaceDAO<UsuarioDTO> {

    private ArrayList<UsuarioDTO> datos;
    private final UsuarioArchivoCSV archivo;

    public UsuarioDAO() {
        archivo = new UsuarioArchivoCSV();
        datos = archivo.leer();
    }

    private void recargar() {
        datos = archivo.leer();
    }

    private void guardar() {
        archivo.escribir(datos);
    }

    @Override
    public List<UsuarioDTO> getAll() {
        recargar();
        return new ArrayList<>(datos);
    }

    @Override
    public UsuarioDTO findById(int id) {
        recargar();
        for (UsuarioDTO u : datos) {
            if (u.getId() == id) return u;
        }
        return null;
    }

    public UsuarioDTO findByCorreo(String correo) {
        recargar();
        if (correo == null) return null;
        String c = correo.trim().toLowerCase();
        for (UsuarioDTO u : datos) {
            if (u.getCorreo() != null && u.getCorreo().trim().toLowerCase().equals(c)) return u;
        }
        return null;
    }

    @Override
    public boolean add(UsuarioDTO x) {
        if (x == null) return false;
        recargar();

        if (findById(x.getId()) != null) return false;
        if (findByCorreo(x.getCorreo()) != null) return false;

        datos.add(x);
        guardar();
        return true;
    }

    @Override
    public boolean update(UsuarioDTO nuevo) {
        if (nuevo == null) return false;
        recargar();

        int idx = indexOfId(nuevo.getId());
        if (idx == -1) return false;

        UsuarioDTO otro = findByCorreo(nuevo.getCorreo());
        if (otro != null && otro.getId() != nuevo.getId()) return false;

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