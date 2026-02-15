package co.edu.unbosque.modelo.persistencia.repositorio;

import co.edu.unbosque.modelo.persistencia.PrestamoArchivoCSV;
import co.edu.unbosque.modelo.persistencia.PrestamoDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO  implements InterfaceDAO<PrestamoDTO> {

    private ArrayList<PrestamoDTO> datos;
    private final PrestamoArchivoCSV archivo;

    public PrestamoDAO() {
        archivo = new PrestamoArchivoCSV();
        datos = archivo.leer();
    }

    private void recargar() {
        datos = archivo.leer();
    }

    private void guardar() {
        archivo.escribir(datos);
    }

    @Override
    public List<PrestamoDTO> getAll() {
        recargar();
        return new ArrayList<>(datos);
    }

    @Override
    public PrestamoDTO findById(int id) {
        recargar();
        for (PrestamoDTO p : datos) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    public List<PrestamoDTO> getActivos() {
        recargar();
        ArrayList<PrestamoDTO> res = new ArrayList<>();
        for (PrestamoDTO p : datos) {
            if (p.isActivo()) res.add(p);
        }
        return res;
    }

    public List<PrestamoDTO> findByUsuario(int idUsuario) {
        recargar();
        ArrayList<PrestamoDTO> res = new ArrayList<>();
        for (PrestamoDTO p : datos) {
            if (p.getIdUsuario() == idUsuario) res.add(p);
        }
        return res;
    }

    public PrestamoDTO findActivoByLibro(int idLibro) {
        recargar();
        for (PrestamoDTO p : datos) {
            if (p.getIdLibro() == idLibro && p.isActivo()) return p;
        }
        return null;
    }

    @Override
    public boolean add(PrestamoDTO x) {
        if (x == null) return false;
        recargar();

        if (findById(x.getId()) != null) return false;
        datos.add(x);
        guardar();
        return true;
    }

    @Override
    public boolean update(PrestamoDTO nuevo) {
        if (nuevo == null) return false;
        recargar();

        int idx = indexOfId(nuevo.getId());
        if (idx == -1) return false;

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

    public boolean marcarDevolucion(int idPrestamo, LocalDate fechaDevolucion) {
        if (fechaDevolucion == null) return false;
        recargar();

        int idx = indexOfId(idPrestamo);
        if (idx == -1) return false;

        PrestamoDTO p = datos.get(idx);
        if (!p.isActivo()) return false;

        PrestamoDTO actualizado = new PrestamoDTO(
                p.getId(),
                p.getIdUsuario(),
                p.getIdLibro(),
                p.getFechaPrestamo(),
                fechaDevolucion
        );

        datos.set(idx, actualizado);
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