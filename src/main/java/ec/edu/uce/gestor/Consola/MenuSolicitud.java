package ec.edu.uce.gestor.Consola;

import ec.edu.uce.gestor.Enum.EstadoSolicitud;
import ec.edu.uce.gestor.Enum.TipoContenido;

import ec.edu.uce.gestor.Util.Validaciones;

import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.SolicitudConsumo;

import java.util.Date;
import java.util.Scanner;

public class MenuSolicitud {

    private static int contadorIdSolicitud = 1;

    public static void mostrarMenu() {

        Scanner sc = new Scanner(System.in);
        int opcion = -1;

        do {
            System.out.println("\n===(H3). GESTIONAR SOLICITUD DE CONSUMO ===");
            System.out.println("1. Crear Solicitud");
            System.out.println("2. Consultar Solicitud (por Tipo de Contenido)");
            System.out.println("3. Eliminar Solicitud");
            System.out.println("4. Actualizar Solicitud");
            System.out.println("0. Regresar");
            System.out.print("Seleccione una opción: ");

            String entrada = sc.nextLine();
            if (!Validaciones.validarNumeros(entrada)) {
                System.out.println("[ERROR]: Ingrese solo números.");
                continue;
            }
            opcion = Integer.parseInt(entrada);

            switch (opcion) {
                case 1:
                    crearSolicitud(sc);
                    break;
                case 2:
                    consultarSolicitud(sc);
                    break;
                case 3:
                    eliminarSolicitud(sc);
                    break;
                case 4:
                    actualizarSolicitud(sc);
                    break;
                case 0:
                    System.out.println("Regresando al menú principal...");
                    break;
                default:
                    System.out.println("[ERROR]: Opción inválida.");
                    break;
            }

        } while (opcion != 0);
    }

    private static void crearSolicitud(Scanner sc) {
        System.out.println("\n--- CREAR SOLICITUD ---");

        TipoContenido tipo = solicitarTipoContenido(sc);
        EstadoSolicitud estado = solicitarEstadoSolicitud(sc, "Seleccione estado inicial de la solicitud:");

        SolicitudConsumo nueva = new SolicitudConsumo(contadorIdSolicitud, estado, new Date(), tipo);
        int cantidadAdjuntos = 0;

        // Elegir entre contenido existente o un título nuevo que aún no está en el catálogo
        System.out.println("¿Cómo desea especificar el contenido?");
        System.out.println(" 1. Seleccionar un contenido existente del catálogo");
        System.out.println(" 2. Ingresar el título de un contenido que aún no existe en el sistema");
        int modo = MenuPrincipal.leerNumero(sc, "Opción: ");

        if (modo == 1 && MenuContenido.mostrarResumenContenidos(tipo.getEtiqueta())) {
            boolean terminarSeleccion = false;
            do {
                System.out.print("Ingrese el ID del contenido para adjuntar (o 0 para omitir): ");
                String idContTxt = sc.nextLine().trim();
                if (!Validaciones.validarNumeros(idContTxt)) {
                    System.out.println("[ERROR]: Ingrese un ID numérico.");
                } else {
                    int idContenido = Integer.parseInt(idContTxt);
                    if (idContenido == 0) {
                        terminarSeleccion = true;
                    } else {
                        Contenido contenido = MenuContenido.obtenerContenidoPorId(idContenido);
                        if (MenuContenido.coincideTipo(contenido, tipo.getEtiqueta())) {
                            if (nueva.agregarContenido(contenido)) {
                                nueva.setTituloSolicitado(contenido.getTitulo());
                                cantidadAdjuntos++;
                                terminarSeleccion = true;
                            } else {
                                System.out.println("[ERROR]: Ese contenido ya está adjunto.");
                            }
                        } else {
                            System.out.println("[ERROR]: El ID debe corresponder a un contenido de tipo " + tipo + ".");
                        }
                    }
                }
            } while (!terminarSeleccion);
        } else if (modo == 2) {
            String tituloNuevo;
            boolean valido;
            do {
                System.out.print("Ingrese el título que desea solicitar (ej. Harry Potter): ");
                tituloNuevo = sc.nextLine().trim();
                valido = nueva.setTituloSolicitado(tituloNuevo);
                if (!valido) {
                    System.out.println("[ERROR]: El título debe contener al menos una letra.");
                }
            } while (!valido);
        } else {
            System.out.println("[AVISO]: No hay contenidos de ese tipo. Ingrese el título manualmente.");
            String tituloNuevo;
            boolean valido;
            do {
                System.out.print("Ingrese el título que desea solicitar (ej. Harry Potter): ");
                tituloNuevo = sc.nextLine().trim();
                valido = nueva.setTituloSolicitado(tituloNuevo);
                if (!valido) {
                    System.out.println("[ERROR]: El título debe contener al menos una letra.");
                }
            } while (!valido);
        }

        if (MenuPrincipal.usuarioActivo.agregarSolicitud(nueva)) {
            contadorIdSolicitud++;
            System.out.println("\n[SOLICITUD CREADA]:");
            System.out.println(" -> " + nueva + " | Contenidos adjuntos: " + cantidadAdjuntos);
        } else {
            System.out.println("\n[ERROR]: Ya tienes una solicitud registrada para '"
                    + nueva.getTituloSolicitado() + "' de tipo " + nueva.getTipoContenido() + ".");
        }
    }


    private static void consultarSolicitud(Scanner sc) {
        SolicitudConsumo[] lista = MenuPrincipal.usuarioActivo.getSolicitudes();
        if (lista.length == 0) {
            System.out.println("\n[RESTRICCIÓN]: No existen solicitudes registradas todavía.");
            return;
        }

        TipoContenido tipoBuscado = solicitarTipoContenido(sc);
        SolicitudConsumo temp = new SolicitudConsumo(0, EstadoSolicitud.PENDIENTE, new Date(), tipoBuscado);

        boolean encontrada = false;
        System.out.println("\n--- SOLICITUDES ENCONTRADAS ---");
        for (SolicitudConsumo s : lista) {
            if (s.tieneMismoTipoContenido(temp)) {
                System.out.println(" -> ID: " + s.getIdSolicitud()
                        + " | Título: " + s.getTituloSolicitado()
                        + " | Tipo: " + s.getTipoContenido()
                        + " | Estado: " + s.getEstado()
                        + " | Fecha: " + s.getFechaSolicitud());

                int i = 0;
                Contenido adjunto = s.consultarContenido(i);
                while (adjunto != null) {
                    System.out.println("    * Contenido adjunto: " + adjunto.getTitulo());
                    i++;
                    adjunto = s.consultarContenido(i);
                }
                encontrada = true;
            }
        }
        if (!encontrada) {
            System.out.println("[INFO]: No se encontró ninguna solicitud para '" + tipoBuscado + "'.");
        }
    }

    private static void actualizarSolicitud(Scanner sc) {
        SolicitudConsumo[] lista = MenuPrincipal.usuarioActivo.getSolicitudes();
        if (lista.length == 0) {
            System.out.println("\n[RESTRICCIÓN]: No existen solicitudes registradas para actualizar.");
            return;
        }

        System.out.println("\n--- MIS SOLICITUDES ---");
        for (SolicitudConsumo s : lista) {
            System.out.println(" [ID: " + s.getIdSolicitud() + "] Tipo: "
                    + s.getTipoContenido() + " | Estado actual: " + s.getEstado());
        }

        int idBuscar = solicitarIdSolicitud(sc, "Ingrese el ID de la solicitud a modificar: ");
        SolicitudConsumo encontrada = buscarSolicitudPorId(lista, idBuscar);

        if (encontrada == null) {
            System.out.println("[ERROR]: El ID ingresado no coincide con ninguna de tus solicitudes.");
            return;
        }

        EstadoSolicitud nuevoEstado = solicitarEstadoSolicitud(sc, "Seleccione el nuevo estado:");
        if (MenuPrincipal.usuarioActivo.actualizarEstadoSolicitud(encontrada, nuevoEstado)) {
            System.out.println("\n[ACTUALIZACIÓN EXITOSA]: Nuevo estado -> " + encontrada.getEstado());
        } else {
            System.out.println("[ERROR]: No se pudo actualizar el estado de la solicitud.");
        }
    }

    private static void eliminarSolicitud(Scanner sc) {
        SolicitudConsumo[] lista = MenuPrincipal.usuarioActivo.getSolicitudes();
        if (lista.length == 0) {
            System.out.println("\n[RESTRICCIÓN]: No existen solicitudes registradas para eliminar.");
            return;
        }

        System.out.println("\n--- MIS SOLICITUDES ---");
        for (SolicitudConsumo s : lista) {
            System.out.println(" [ID: " + s.getIdSolicitud() + "] Tipo: "
                    + s.getTipoContenido() + " | Estado: " + s.getEstado());
        }

        int idBuscar = solicitarIdSolicitud(sc, "Ingrese el ID de la solicitud a eliminar: ");
        SolicitudConsumo encontrada = buscarSolicitudPorId(lista, idBuscar);

        if (encontrada != null && MenuPrincipal.usuarioActivo.eliminarSolicitud(encontrada)) {
            System.out.println("[SISTEMA]: Solicitud eliminada correctamente.");
        } else {
            System.out.println("[ERROR]: El ID ingresado no coincide con ninguna de tus solicitudes.");
        }
    }

    // --- MÉTODOS AUXILIARES ---

    private static SolicitudConsumo buscarSolicitudPorId(SolicitudConsumo[] lista, int id) {
        for (SolicitudConsumo s : lista) {
            if (s != null && s.getIdSolicitud() == id) {
                return s;
            }
        }
        return null;
    }

    private static int solicitarIdSolicitud(Scanner sc, String mensaje) {
        int idBuscar = 0;
        boolean valido = false;

        do {
            System.out.print(mensaje);
            String idTxt = sc.nextLine();
            if (Validaciones.validarNumeros(idTxt) && Integer.parseInt(idTxt) > 0) {
                idBuscar = Integer.parseInt(idTxt);
                valido = true;
            } else {
                System.out.println("[ERROR]: ID inválido.");
            }
        } while (!valido);

        return idBuscar;
    }

    private static TipoContenido solicitarTipoContenido(Scanner sc) {
        TipoContenido[] valores = TipoContenido.values();
        // Excluye SIN_ASIGNAR (último elemento) en las opciones de menú
        int totalOpciones = valores.length - 1;
        TipoContenido seleccionado = TipoContenido.SIN_ASIGNAR;
        boolean valido = false;

        do {
            System.out.println("Seleccione tipo de contenido:");
            for (int i = 0; i < totalOpciones; i++) {
                System.out.println(" " + (i + 1) + ". " + valores[i]);
            }
            System.out.print("Opción: ");
            String opTxt = sc.nextLine();
            if (Validaciones.validarNumeros(opTxt)) {
                int op = Integer.parseInt(opTxt);
                if (op >= 1 && op <= totalOpciones) {
                    seleccionado = valores[op - 1];
                    valido = true;
                } else {
                    System.out.println("[ERROR]: Opción fuera de rango.");
                }
            } else {
                System.out.println("[ERROR]: Ingrese solo números.");
            }
        } while (!valido);

        return seleccionado;
    }

    private static EstadoSolicitud solicitarEstadoSolicitud(Scanner sc, String titulo) {
        EstadoSolicitud[] valores = EstadoSolicitud.values();
        EstadoSolicitud seleccionado = EstadoSolicitud.PENDIENTE;
        boolean valido = false;

        do {
            System.out.println(titulo);
            for (int i = 0; i < valores.length; i++) {
                System.out.println(" " + (i + 1) + ". " + valores[i]);
            }
            System.out.print("Opción: ");
            String opTxt = sc.nextLine();
            if (Validaciones.validarNumeros(opTxt)) {
                int op = Integer.parseInt(opTxt);
                if (op >= 1 && op <= valores.length) {
                    seleccionado = valores[op - 1];
                    valido = true;
                } else {
                    System.out.println("[ERROR]: Opción fuera de rango.");
                }
            } else {
                System.out.println("[ERROR]: Ingrese solo números.");
            }
        } while (!valido);

        return seleccionado;
    }
}