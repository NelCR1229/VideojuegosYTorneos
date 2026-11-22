package com.mycompany.proyectoavance1;

import javax.swing.JOptionPane;

public class ProyectoAvance1 {
    public static void main(String[] args) {
        ConexionSQL.USAR_BD = true;
        DatosSistema datos = new DatosSistema();
        try {
            datos.cargarUsuariosDesdeBD();
            datos.cargarVideojuegosDesdeBD();
            String mensaje = Torneo.cargarEn(datos);
            if (!mensaje.equals("Torneos cargados con exito.")) {
                JOptionPane.showMessageDialog(null, mensaje);
                return;
            }
            String mensajeInscripciones = Inscripcion.cargarEn(datos);
            if (!mensajeInscripciones.equals("Inscripciones cargadas con éxito.")) {
                JOptionPane.showMessageDialog(null, mensajeInscripciones);
                return;
            }
            String mensajePartidas = Partida.cargarEn(datos);
            if (!mensajePartidas.equals("Partidas cargadas con éxito.")) {
                JOptionPane.showMessageDialog(null, mensajePartidas);
                return;
            }
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            JOptionPane.showMessageDialog(null,
                    "No se pudieron cargar los datos de MySQL.");
            return;
        }

        java.awt.EventQueue.invokeLater(() -> {
            new Login(datos).setVisible(true);
        });
    }
}
