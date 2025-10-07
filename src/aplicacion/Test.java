package aplicacion;

import modelo.CRegistro;
import servicio.CBaseDeDatos;

import java.util.Scanner;

public class Test {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        CBaseDeDatos bd = new CBaseDeDatos();

        System.out.print("Nombre del fichero: ");
        String nombre = sc.nextLine();

        int opcion;
        do {
            System.out.println("\n1. Fichero nuevo");
            System.out.println("2. Abrir fichero");
            System.out.println("3. Añadir registro");
            System.out.println("4. Modificar registro");
            System.out.println("5. Eliminar registro");
            System.out.println("6. Visualizar registros");
            System.out.println("7. Salir");
            System.out.print("Opción: ");
            opcion = sc.nextInt();
            sc.nextLine(); // limpiar buffer

            try {
                switch (opcion) {
                    case 1:
                        if (bd.crearFichero(nombre)) {
                            System.out.println("Fichero creado.");
                        } else {
                            System.out.println("El fichero ya existe.");
                        }
                        break;
                    case 2:
                        if (bd.abrirFichero(nombre)) {
                            System.out.println("Fichero abierto.");
                        } else {
                            System.out.println("El fichero no existe.");
                            System.out.println("Contenido del directorio actual:");
                            CBaseDeDatos.listarDirectorioActual();
                        }
                        break;
                    case 3:
                        System.out.print("Referencia: ");
                        String ref = sc.nextLine();
                        System.out.print("Precio: ");
                        double precio = sc.nextDouble();
                        sc.nextLine();
                        bd.añadirRegistro(new CRegistro(ref, precio));
                        bd.guardar();
                        System.out.println("Registro añadido.");
                        break;
                    case 4:
                        System.out.print("Referencia a modificar: ");
                        String refMod = sc.nextLine();
                        System.out.print("Nuevo precio: ");
                        double nuevoPrecio = sc.nextDouble();
                        sc.nextLine();
                        if (bd.modificarRegistro(refMod, nuevoPrecio)) {
                            bd.guardar();
                            System.out.println("Registro modificado.");
                        } else {
                            System.out.println("Referencia no encontrada.");
                        }
                        break;
                    case 5:
                        System.out.print("Referencia a eliminar: ");
                        String refDel = sc.nextLine();
                        if (bd.eliminarRegistro(refDel)) {
                            bd.guardar();
                            System.out.println("Registro eliminado.");
                        } else {
                            System.out.println("Referencia no encontrada.");
                        }
                        break;
                    case 6:
                        System.out.print("Buscar por referencia o subcadena (vacío para ver todo): ");
                        String filtro = sc.nextLine();
                        if (filtro.isEmpty()) {
                            bd.visualizarTodos();
                        } else {
                            for (CRegistro r : bd.buscar(filtro)) {
                                System.out.println(r);
                            }
                        }
                        break;
                    case 7:
                        System.out.println("Saliendo...");
                        break;
                    default:
                        System.out.println("Opción inválida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 7);
    }
}
