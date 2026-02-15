package co.edu.unbosque.modelo.persistencia;

import java.io.*;
import java.util.ArrayList;

public class LibroArchivoCSV {

    String base = System.getProperty("user.home") + "/OneDrive/data/";
    File archivo = new File(base + "libros.csv");

    //private final File archivo = new File("data/libros.csv");

    public LibroArchivoCSV() {
        File carpeta = new File(base);
        if (!carpeta.exists()) carpeta.mkdirs();

        if (!archivo.exists()) {
            try {
                archivo.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void escribir(ArrayList<LibroDTO> libros) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, false))) {
            for (LibroDTO l : libros) {
                bw.write(
                        l.getId() + ";" +
                                limpiar(l.getTitulo()) + ";" +
                                limpiar(l.getAutor()) + ";" +
                                limpiar(l.getIsbn()) + ";" +
                                l.isDisponible()
                );
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<LibroDTO> leer() {
        ArrayList<LibroDTO> libros = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;

                String[] p = linea.split(";", -1);
                int id = Integer.parseInt(p[0]);
                String titulo = p[1];
                String autor = p[2];
                String isbn = p[3];
                boolean disponible = Boolean.parseBoolean(p[4]);

                libros.add(new LibroDTO(id, titulo, autor, isbn, disponible));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return libros;
    }

    private String limpiar(String s) {
        return (s == null) ? "" : s.replace(";", ",").trim();
    }
}