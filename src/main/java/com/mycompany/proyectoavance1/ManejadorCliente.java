package com.mycompany.proyectoavance1;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ManejadorCliente extends Thread {

    private Socket socket;
    private int numeroCliente;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;
    private Usuario usuarioAutenticado;

    private static int numeroSiguiente = 1;

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
        this.numeroCliente = numeroSiguiente++;
    }

    @Override
    public void run() {
        try {
            salida = new ObjectOutputStream(socket.getOutputStream());
            entrada = new ObjectInputStream(socket.getInputStream());
            System.out.println("Cliente #" + numeroCliente+ " conectado al servidor.");
            enviar(numeroCliente);
            while (true) {
                String accion = (String) entrada.readObject();
                if (accion.equals("PRUEBA")) {
                    enviar("CONEXION_EXITOSA");
                } else if (accion.equals("LOGIN")) {
                    iniciarSesion();
                } else if (accion.equals("REGISTRAR")) {
                    registrarUsuario();
                } else if (accion.equals("CARGAR_DATOS")) {
                    cargarDatos();
                } else if (accion.equals("INSCRIBIR")) {
                    registrarInscripcion();
                } else if (accion.equals("REGISTRAR_PARTIDA")) {
                    registrarPartida();
                } else if (accion.equals("REGISTRAR_GANADOR")) {
                    registrarGanador();
                } else if (accion.equals("CERRAR_SESION")) {
                    cerrarSesion();

                } else {
                    enviar("ERROR_ACCION");
                }
            }

        } catch (Exception ex) {
            System.out.println("Cliente desconectado #" + numeroCliente);
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Error cerrando socket");
            }
        }
    }
    // ==== METODOS ====
    private void enviar(Object obj) {
        try {
            salida.writeObject(obj);
            salida.flush();
        } catch (IOException ex) {
            System.out.println("Error enviando datos al cliente #"
                    + numeroCliente);
        }
    }
    private void iniciarSesion() {
        try {
            String nombreUsuario = (String) entrada.readObject();
            String clave = (String) entrada.readObject();
            UsuarioDAO dao = new UsuarioDAO();
            usuarioAutenticado = null;
            usuarioAutenticado = dao.iniciarSesion(nombreUsuario, clave);
            enviar(usuarioAutenticado);
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("Error en Login: " + ex.getMessage());
            enviar("ERROR_DATOS");
        } catch (Exception ex) {
            System.out.println("Error en base de datos: " + ex.getMessage());
            enviar("ERROR_SQL");
        }
    }
    private void registrarUsuario() {
        try {
            Usuario usuario = (Usuario) entrada.readObject();
            if (usuario == null
                    || usuario.getCodigo().trim().equals("")
                    || usuario.getNombre().trim().equals("")
                    || usuario.getUsuario().trim().equals("")
                    || usuario.getClave().trim().equals("")) {

                enviar("ERROR_DATOS");
                return;
            }
            String respuesta = UsuarioDAO.registrarUsuario(usuario);
            enviar(respuesta);
        } catch (Exception ex) {
            System.out.println("Error en Registro: " + ex.getMessage());
            enviar("ERROR_DATOS");

        }
    }
    private void cargarDatos() {
        try {
            if (usuarioAutenticado == null) {
                enviar("ERROR_SESION");
                return;
            }
            DatosSistema datos = ControladorCompetencia.cargarDatos();
            enviar(datos);
        } catch (Exception ex) {
            System.out.println("Error al cargar datos: " + ex.getMessage());
            enviar("ERROR_SQL");
        }
    }
    private void registrarInscripcion() {
    try {
        String codigoTorneo = (String) entrada.readObject();
        String codigoUsuario = (String) entrada.readObject();
        if (usuarioAutenticado == null) {
            enviar("Debe iniciar sesion nuevamente.");
            return;
        }
        if (!ControladorCompetencia.puedeInscribir(usuarioAutenticado.getCodigo(), codigoUsuario)) {
            enviar("Su rol no permite realizar esta inscripcion.");
            return;
        }
        String respuesta = ControladorCompetencia.registrarInscripcion(codigoTorneo,codigoUsuario);
        enviar(respuesta);
    } catch (Exception ex) {
        System.out.println("Error en inscripcion: "+ ex.getMessage());
        enviar("ERROR_SQL");
    }
}
    private void registrarPartida() {
        try {
            String codigoPartida = (String) entrada.readObject();
            String codigoTorneo = (String) entrada.readObject();
            String codigoJugador1 = (String) entrada.readObject();
            String codigoJugador2 = (String) entrada.readObject();
            if (usuarioAutenticado == null) {
                enviar("Debe iniciar sesion nuevamente.");
                return;
            }
            if (!ControladorCompetencia.puedeGestionar(usuarioAutenticado.getCodigo())) {
                enviar("Su rol no permite registrar partidas.");
                return;
            }
            String respuesta = ControladorCompetencia.registrarPartida(
                    codigoPartida,
                    codigoTorneo,
                    codigoJugador1,
                    codigoJugador2
            );
            enviar(respuesta);
        } catch (Exception ex) {
            System.out.println("Error al registrar partida: "+ ex.getMessage());
            enviar("ERROR_SQL");
        }
    }
    private void registrarGanador() {
        try {
            String codigoPartida = (String) entrada.readObject();
            String codigoGanador = (String) entrada.readObject();
            if (usuarioAutenticado == null) {
                enviar("Debe iniciar sesion nuevamente.");
                return;
            }
            if (!ControladorCompetencia.puedeGestionar(usuarioAutenticado.getCodigo())) {
                enviar("Su rol no permite registrar ganadores.");
                return;
            }
            String respuesta = ControladorCompetencia.registrarGanador(codigoPartida,codigoGanador);
            enviar(respuesta);
        } catch (Exception ex) {
            System.out.println("Error al registrar ganador: "+ ex.getMessage());
            enviar("ERROR_SQL");
        }
    }
    private void cerrarSesion() {
        usuarioAutenticado = null;
        enviar("OK_SESION_CERRADA");
    }
}
