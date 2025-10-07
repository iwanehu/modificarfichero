// Archivo: Main.java
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    private static RandomAccessFile raf;
    private static Scanner scanner = new Scanner(System.in);
    private static String nombreFichero;

    public static void main(String[] args) {
        int opcion;
        do {
            mostrarMenu();
            try {
                opcion = scanner.nextInt();
                scanner.nextLine(); // Consumir el salto de línea
                manejarOpcion(opcion);
            } catch (InputMismatchException e) {
                System.err.println("Por favor, introduce un número válido.");
                opcion = 0; // Para que el bucle continúe
                scanner.nextLine(); // Limpiar el buffer del scanner
            }
        } while (opcion != 7);

        try {
            if (raf != null) {
                raf.close();
            }
        } catch (IOException e) {
            System.err.println("Error al cerrar el archivo: " + e.getMessage());
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n--- Menú ---");
        if (nombreFichero != null) {
            System.out.println("Nombre del fichero: " + nombreFichero);
        } else {
            System.out.println("No hay un fichero abierto.");
        }
        System.out.println("1. Fichero nuevo");
        System.out.println("2. Abrir fichero");
        System.out.println("3. Añadir registro");
        System.out.println("4. Modificar registro");
        System.out.println("5. Eliminar registro");
        System.out.println("6. Visualizar registros");
        System.out.println("7. Salir");
        System.out.print("Elige una opción: ");
    }

    private static void manejarOpcion(int opcion) {
        switch (opcion) {
            case 1:
                crearFicheroNuevo();
                break;
            case 2:
                abrirFicheroExistente();
                break;
            case 3:
                anadirRegistro();
                break;
            case 4:
                modificarRegistro();
                break;
            case 5:
                eliminarRegistro();
                break;
            case 6:
                visualizarRegistros();
                break;
            case 7:
                System.out.println("Saliendo del programa. ¡Hasta luego!");
                break;
            default:
                System.out.println("Opción no válida. Inténtalo de nuevo.");
                break;
        }
    }

    private static void crearFicheroNuevo() {
        System.out.print("Introduce el nombre del nuevo fichero: ");
        nombreFichero = scanner.nextLine();
        File file = new File(nombreFichero);

        if (file.exists()) {
            System.out.println("El fichero ya existe. Si continúas, se borrará su contenido.");
            System.out.print("¿Estás seguro? (s/n): ");
            if (!scanner.nextLine().equalsIgnoreCase("s")) {
                System.out.println("Operación cancelada.");
                return;
            }
        }

        try {
            if (raf != null) {
                raf.close();
            }
            raf = new RandomAccessFile(file, "rw");
            raf.setLength(0); // Borra el contenido si ya existía
            System.out.println("Fichero '" + nombreFichero + "' creado exitosamente.");
        } catch (IOException e) {
            System.err.println("Error al crear el fichero: " + e.getMessage());
        }
    }

    private static void abrirFicheroExistente() {
        System.out.print("Introduce el nombre del fichero a abrir: ");
        nombreFichero = scanner.nextLine();
        File file = new File(nombreFichero);

        if (!file.exists()) {
            System.err.println("El fichero '" + nombreFichero + "' no existe.");
            return;
        }

        try {
            if (raf != null) {
                raf.close();
            }
            raf = new RandomAccessFile(file, "rw");
            System.out.println("Fichero '" + nombreFichero + "' abierto exitosamente.");
        } catch (IOException e) {
            System.err.println("Error al abrir el fichero: " + e.getMessage());
        }
    }

    private static void anadirRegistro() {
        if (raf == null) {
            System.err.println("Primero debes crear o abrir un fichero.");
            return;
        }
        try {
            System.out.print("Introduce la referencia del producto (entero): ");
            int referencia = scanner.nextInt();
            System.out.print("Introduce el precio del producto (double): ");
            double precio = scanner.nextDouble();
            scanner.nextLine(); // Consumir el salto de línea

            raf.seek(raf.length()); // Posicionarse al final del archivo
            raf.writeInt(referencia);
            raf.writeDouble(precio);
            System.out.println("Registro añadido exitosamente.");
        } catch (IOException | InputMismatchException e) {
            System.err.println("Error al añadir el registro. Datos inválidos.");
            scanner.nextLine(); // Limpiar el buffer
        }
    }

    private static void modificarRegistro() {
        if (raf == null) {
            System.err.println("Primero debes crear o abrir un fichero.");
            return;
        }
        try {
            System.out.print("Introduce el número de registro a modificar: ");
            int numRegistro = scanner.nextInt();
            scanner.nextLine();

            long posicion = (long) (numRegistro - 1) * (Integer.BYTES + Double.BYTES);
            if (posicion >= raf.length() || posicion < 0) {
                System.err.println("El número de registro no existe.");
                return;
            }

            raf.seek(posicion); // Posicionarse en el registro
            System.out.print("Introduce la nueva referencia: ");
            int nuevaReferencia = scanner.nextInt();
            System.out.print("Introduce el nuevo precio: ");
            double nuevoPrecio = scanner.nextDouble();
            scanner.nextLine();

            raf.seek(posicion); // Volver a posicionarse para escribir
            raf.writeInt(nuevaReferencia);
            raf.writeDouble(nuevoPrecio);
            System.out.println("Registro modificado exitosamente.");
        } catch (IOException | InputMismatchException e) {
            System.err.println("Error al modificar el registro. Datos inválidos o archivo no abierto.");
            scanner.nextLine();
        }
    }

    private static void eliminarRegistro() {
        if (raf == null) {
            System.err.println("Primero debes crear o abrir un fichero.");
            return;
        }
        try {
            System.out.print("Introduce el número de registro a eliminar: ");
            int numRegistro = scanner.nextInt();
            scanner.nextLine();

            long size = raf.length();
            int tamanoRegistro = Integer.BYTES + Double.BYTES;
            long posicion = (long) (numRegistro - 1) * tamanoRegistro;

            if (posicion >= size || posicion < 0) {
                System.err.println("El número de registro no existe.");
                return;
            }

            // Mover el último registro a la posición del registro a eliminar
            long ultimaPosicion = size - tamanoRegistro;
            if (posicion != ultimaPosicion) {
                raf.seek(ultimaPosicion);
                int refUltimo = raf.readInt();
                double precioUltimo = raf.readDouble();

                raf.seek(posicion);
                raf.writeInt(refUltimo);
                raf.writeDouble(precioUltimo);
            }

            // Recortar el archivo para eliminar el último registro duplicado
            raf.setLength(size - tamanoRegistro);
            System.out.println("Registro eliminado exitosamente.");
        } catch (IOException | InputMismatchException e) {
            System.err.println("Error al eliminar el registro. Datos inválidos o archivo no abierto.");
            scanner.nextLine();
        }
    }

    private static void visualizarRegistros() {
        if (raf == null) {
            System.err.println("Primero debes crear o abrir un fichero.");
            return;
        }
        try {
            if (raf.length() == 0) {
                System.out.println("El fichero está vacío.");
                return;
            }

            raf.seek(0); // Posicionarse al inicio del archivo
            System.out.println("\n--- Contenido del fichero ---");
            int i = 1;
            int tamanoRegistro = Integer.BYTES + Double.BYTES;
            while (raf.getFilePointer() < raf.length()) {
                int referencia = raf.readInt();
                double precio = raf.readDouble();
                System.out.printf("Registro %d -> Referencia: %d, Precio: %.2f%n", i++, referencia, precio);
            }
        } catch (IOException e) {
            System.err.println("Error al leer el fichero: " + e.getMessage());
        }
    }
}