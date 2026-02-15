package co.edu.unbosque.modelo.persistencia;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class PrestamoArchivoCSV {
    String base = System.getProperty("user.home") + "/OneDrive/data/";
    File archivo = new File(base + "prestamos.csv");

    //private final File archivo = new File("data/prestamos.csv");

    public PrestamoArchivoCSV() {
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

    public ArrayList<PrestamoDTO> leer() {
        ArrayList<PrestamoDTO> lista = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;

                String[] p = linea.split(";", -1);

                int id = Integer.parseInt(p[0]);
                int idUsuario = Integer.parseInt(p[1]);
                int idLibro = Integer.parseInt(p[2]);

                LocalDate fechaPrestamo = LocalDate.parse(p[3]);

                LocalDate fechaDevolucion = null;
                if (p.length > 4 && !p[4].trim().isEmpty()) {
                    fechaDevolucion = LocalDate.parse(p[4]);
                }

                lista.add(new PrestamoDTO(
                        id, idUsuario, idLibro,
                        fechaPrestamo, fechaDevolucion
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public void escribir(ArrayList<PrestamoDTO> lista) {
        try (BufferedWriter bw =
                     new BufferedWriter(new FileWriter(archivo, false))) {

            for (PrestamoDTO pr : lista) {
                String dev = (pr.getFechaDevolucion() == null)
                        ? ""
                        : pr.getFechaDevolucion().toString();

                bw.write(pr.getId() + ";" +
                        pr.getIdUsuario() + ";" +
                        pr.getIdLibro() + ";" +
                        pr.getFechaPrestamo() + ";" +
                        dev);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}