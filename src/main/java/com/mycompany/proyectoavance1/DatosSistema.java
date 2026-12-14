package com.mycompany.proyectoavance1;

import java.io.Serializable;
import java.util.ArrayList;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DatosSistema implements Serializable {

    private ArrayList<Usuario> usuarios;
    private ArrayList<Videojuego> videojuegos;
    private ArrayList<Inscripcion> inscripciones;
    private ArrayList<Torneo> torneos;
    private ArrayList<Partida> partidas;

    public DatosSistema() {
        usuarios = new ArrayList<>();
        torneos = new ArrayList<>();
        inscripciones = new ArrayList<>();
        partidas = new ArrayList<>();
        videojuegos = new ArrayList<>();
    }

    public ArrayList<Usuario> getUsuarios() {
        return usuarios;
    }
    public ArrayList<Videojuego> getVideojuegos() {
        return videojuegos;
    }
    public ArrayList<Torneo> getTorneos() {
        return torneos;
    }
    public ArrayList<Inscripcion> getInscripciones() {
        return inscripciones;
    }
    public ArrayList<Partida> getPartidas() {
        return partidas;
    }
    public Usuario buscarUsuarioPorCodigo(String codigo) {
        Usuario encontrado = null;
        for (Usuario usuario : usuarios) {
            if (usuario.getCodigo().equals(codigo)) {
                encontrado = usuario;
                break;
            }
        }
        return encontrado;
    }
    public void cargarUsuariosDesdeBD() throws Exception {
        ConexionSQL conexion = new ConexionSQL();
        ArrayList<Usuario> usuariosBD = new ArrayList<>();
        try {
            String sql = "SELECT codigo, nombre, usuario, rol FROM usuarios";
            PreparedStatement ps = conexion.conectarSQL()                    .prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Usuario usuarioBD = new Usuario(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("usuario"),
                        "",
                        Rol.valueOf(rs.getString("rol"))
                );
                usuariosBD.add(usuarioBD);
            }
            usuarios = usuariosBD;
        } finally {
            conexion.desconectarSQL();
        }
    }

    public void cargarVideojuegosDesdeBD() throws Exception {
        ConexionSQL conexion = new ConexionSQL();
        ArrayList<Videojuego> videojuegosBD = new ArrayList<>();
        try {
            String sql = "SELECT codigo, nombre, genero, plataforma "+ "FROM videojuegos";
            PreparedStatement ps = conexion.conectarSQL().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Videojuego videojuegoBD = new Videojuego(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("genero"),
                        rs.getString("plataforma")
                );
                videojuegosBD.add(videojuegoBD);
            }
            videojuegos = videojuegosBD;
        } finally {
            conexion.desconectarSQL();
        }
    }

    public void actualizarDatos(DatosSistema nuevosDatos) {
        this.usuarios = nuevosDatos.getUsuarios();
        this.videojuegos = nuevosDatos.getVideojuegos();
        this.torneos = nuevosDatos.getTorneos();
        this.inscripciones = nuevosDatos.getInscripciones();
        this.partidas = nuevosDatos.getPartidas();
    }
}