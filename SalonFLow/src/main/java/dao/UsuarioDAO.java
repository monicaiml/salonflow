package dao;

import conexion.ConexionBD;
import modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    // Buscar usuario por nombre de usuario
    public Usuario buscarPorNombre(String nombreUsuario) {

        String sql = "SELECT * FROM usuario WHERE nombre_usuario = ?";

        try (Connection con = ConexionBD.conectar()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, nombreUsuario);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        return new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre_usuario"),
                            rs.getString("password"),
                            rs.getString("rol")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar usuario: " + e.getMessage());
        }

        return null;
    }
}