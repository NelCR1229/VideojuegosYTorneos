package com.mycompany.proyectoavance1;

public class ProyectoAvance1 {

    public static void main(String[] args) {
        ConexionSQL.USAR_BD = true;
        DatosSistema datos = new DatosSistema();
        java.awt.EventQueue.invokeLater(() -> {new Login(datos).setVisible(true);});
    }
}
