package com.mycompany.proyectoavance1;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UsuarioDAO {

    public Usuario buscarUsuarioPorCodigo(String codigo) throws Exception {
        ConexionSQL conexionSQL = new ConexionSQL();
        try {
            String sql = "SELECT codigo, nombre, usuario, rol FROM usuarios WHERE codigo = ?";
            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(sql);
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("usuario"),
                        "",
                        Rol.valueOf(rs.getString("rol"))
                );
                return usuario;
            }

        } finally {
            conexionSQL.desconectarSQL();
        }

        return null;
    }
    public synchronized static String registrarUsuario(Usuario usuario) {
        ConexionSQL conexionSQL = new ConexionSQL();
        try {
            String consulta = "SELECT * FROM usuarios WHERE codigo = ? OR usuario = ?";
            PreparedStatement psConsulta = conexionSQL.conectarSQL().prepareStatement(consulta);
            psConsulta.setString(1, usuario.getCodigo());
            psConsulta.setString(2, usuario.getUsuario());
            ResultSet rs = psConsulta.executeQuery();
            if (rs.next()) {
                return "ERROR_DUPLICADO";
            }
            String sql = "INSERT INTO usuarios (codigo, nombre, usuario, clave, rol) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = psConsulta.getConnection().prepareStatement(sql);
            ps.setString(1, usuario.getCodigo());
            ps.setString(2, usuario.getNombre());
            ps.setString(3, usuario.getUsuario());
            ps.setString(4, usuario.getClave());
            ps.setString(5, Rol.Participante.toString());
            ps.executeUpdate();

            return "OK_REGISTRADO";
        } catch (Exception ex) {
            System.out.println("Exception Registrar Usuario: " + ex.getMessage());
            return "ERROR_SQL";

        } finally {
            conexionSQL.desconectarSQL();
        }
    }
    public Usuario iniciarSesion(String nombreUsuario, String clave) throws Exception {
        ConexionSQL conexionSQL = new ConexionSQL();
        try {

            String sql = "SELECT * FROM usuarios WHERE usuario = ? AND clave = ?";
            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(sql);
            ps.setString(1, nombreUsuario);
            ps.setString(2, clave);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("usuario"),
                        "",
                        Rol.valueOf(rs.getString("rol"))
                );
                return usuario;
            }
        } catch (Exception ex) {
            System.out.println("Exception Iniciar Sesion: " + ex.getMessage());
            throw ex;

        } finally {
            conexionSQL.desconectarSQL();
        }
        return null;
    }

}