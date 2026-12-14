package com.mycompany.proyectoavance1;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Cliente {

    private static Socket socket;
    private static ObjectOutputStream salida;
    private static ObjectInputStream entrada;
  
    public void conectarServidor() throws Exception {
    socket = new Socket("localhost", 5000);
    salida = new ObjectOutputStream(socket.getOutputStream());
    entrada = new ObjectInputStream(socket.getInputStream());
    Object mensaje = entrada.readObject();
    System.out.println("Cliente #" + mensaje);
}
    
    public Usuario iniciarSesion(String nombreUsuario, String clave)throws Exception {
        try {
            conectarServidor();
            salida.writeObject("LOGIN");
            salida.writeObject(nombreUsuario);
            salida.writeObject(clave);
            salida.flush();
            Object respuesta = entrada.readObject();
            if ("ERROR_SQL".equals(respuesta)) {
                throw new Exception("ERROR_SQL");
            }
            if ("ERROR_DATOS".equals(respuesta)) {
                throw new Exception("ERROR_DATOS");
            }
            Usuario usuario = (Usuario) respuesta;
            if (usuario == null) {
                socket.close();
            }
            return usuario;
        } catch (Exception ex) {
            if (socket != null) {
                socket.close();
            }
            throw ex;
        }
    }

    public String registrarUsuario(Usuario usuario) {
        try {
            Socket socketRegistro = new Socket("localhost", 5000);
            try {
                ObjectOutputStream salidaRegistro = new ObjectOutputStream(socketRegistro.getOutputStream());
                ObjectInputStream entradaRegistro = new ObjectInputStream(socketRegistro.getInputStream());
                Object mensaje = entradaRegistro.readObject();
                System.out.println("Cliente #" + mensaje);
                salidaRegistro.writeObject("REGISTRAR");
                salidaRegistro.writeObject(usuario);
                salidaRegistro.flush();
                String respuesta = (String) entradaRegistro.readObject();
                return respuesta;
            } finally {
                socketRegistro.close();
            }
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("Error: " + ex.getMessage());
            return "ERROR_CONEXION";
        }
    }
    public DatosSistema cargarDatos() throws Exception {
        salida.writeObject("CARGAR_DATOS");
        salida.flush();
        Object respuesta = entrada.readObject();
        if ("ERROR_SESION".equals(respuesta)) {
            throw new Exception("Debe iniciar sesion nuevamente.");
        }
        if ("ERROR_SQL".equals(respuesta)) {
            throw new Exception("ERROR_SQL");
        }
        return (DatosSistema) respuesta;
    }
    public String registrarInscripcion(String codigoTorneo, String codigoUsuario) throws Exception {
        salida.writeObject("INSCRIBIR");
        salida.writeObject(codigoTorneo);
        salida.writeObject(codigoUsuario);
        salida.flush();
        String respuesta = (String) entrada.readObject();
        return respuesta;
    }
    public String registrarPartida(String codigoPartida, String codigoTorneo,String codigoJugador1, String codigoJugador2) throws Exception {
        salida.writeObject("REGISTRAR_PARTIDA");
        salida.writeObject(codigoPartida);
        salida.writeObject(codigoTorneo);
        salida.writeObject(codigoJugador1);
        salida.writeObject(codigoJugador2);
        salida.flush();
        String respuesta = (String) entrada.readObject();
        return respuesta;
    }
    public String registrarGanador(String codigoPartida, String codigoGanador) throws Exception {
        salida.writeObject("REGISTRAR_GANADOR");
        salida.writeObject(codigoPartida);
        salida.writeObject(codigoGanador);
        salida.flush();
        String respuesta = (String) entrada.readObject();
        return respuesta;
    }
    public void cerrarSesion() {
        try {
            if (socket == null || socket.isClosed()) {
                return;
            }
            salida.writeObject("CERRAR_SESION");
            salida.flush();
            String respuesta = (String) entrada.readObject();
            System.out.println(respuesta);
        } catch (Exception ex) {
            System.out.println("Error al cerrar sesion: "+ ex.getMessage());
        } finally {
            try {
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException ex) {
                System.out.println("Error cerrando socket.");
            }
            socket = null;
            salida = null;
            entrada = null;
        }
    }
}
