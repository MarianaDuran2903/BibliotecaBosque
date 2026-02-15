package co.edu.unbosque.modelo.persistencia;

import java.io.*;
import java.util.ArrayList;

public class UsuarioArchivoCSV {
    String base = System.getProperty("user.home") + "/OneDrive/data/";
    File archivo = new File(base + "usuarios.csv");

    //private final File archivo = new File("data/usuarios.csv");

    public UsuarioArchivoCSV() {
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

    public void escribir(ArrayList<UsuarioDTO> usuarios) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, false))) {
            for (UsuarioDTO u : usuarios) {
                bw.write(
                        u.getId() + ";" +
                                limpiar(u.getNombre()) + ";" +
                                limpiar(u.getCorreo())
                );
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<UsuarioDTO> leer() {
        ArrayList<UsuarioDTO> usuarios = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;

                String[] p = linea.split(";", -1);
                int id = Integer.parseInt(p[0]);
                String nombre = p[1];
                String correo = p[2];

                usuarios.add(new UsuarioDTO(id, nombre, correo));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return usuarios;
    }

    private String limpiar(String s) {
        return (s == null) ? "" : s.replace(";", ",").trim();
    }
}