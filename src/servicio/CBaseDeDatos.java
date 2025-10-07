package servicio;

import modelo.CRegistro;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CBaseDeDatos {
    private File fichero;
    private List<CRegistro> registros = new ArrayList<>();

    public boolean crearFichero(String nombre) throws IOException {
        fichero = new File(nombre + ".dat");
        if (fichero.exists()) return false;
        fichero.createNewFile();
        registros.clear();
        guardar();
        return true;
    }

    public boolean abrirFichero(String nombre) throws IOException, ClassNotFoundException {
        fichero = new File(nombre + ".dat");
        if (!fichero.exists()) return false;
        cargar();
        return true;
    }

    public void añadirRegistro(CRegistro registro) {
        registros.add(registro);
    }

    public boolean modificarRegistro(String referencia, double nuevoPrecio) {
        for (CRegistro r : registros) {
            if (r.getReferencia().equalsIgnoreCase(referencia)) {
                r.setPrecio(nuevoPrecio);
                return true;
            }
        }
        return false;
    }

    public boolean eliminarRegistro(String referencia) {
        return registros.removeIf(r -> r.getReferencia().equalsIgnoreCase(referencia));
    }

    public List<CRegistro> buscar(String subcadena) {
        List<CRegistro> resultado = new ArrayList<>();
        for (CRegistro r : registros) {
            if (r.getReferencia().toLowerCase().contains(subcadena.toLowerCase())) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public void visualizarTodos() {
        for (CRegistro r : registros) {
            System.out.println(r);
        }
    }

    public void guardar() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero))) {
            oos.writeObject(registros);
        }
    }

    @SuppressWarnings("unchecked")
    public void cargar() throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
            registros = (List<CRegistro>) ois.readObject();
        }
    }

    public static void listarDirectorioActual() {
        File dir = new File(".");
        for (File f : dir.listFiles()) {
            System.out.println(f.getName());
        }
    }
}
