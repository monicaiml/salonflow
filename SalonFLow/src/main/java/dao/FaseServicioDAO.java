
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import conexion.ConexionBD;
import modelo.FaseServicio;

public class FaseServicioDAO {

    public List<FaseServicio> listarPorServicio(int idServicio) {

        List<FaseServicio> fases = new ArrayList<>();

        String sql = "SELECT * FROM fase_servicio " +
                     "WHERE id_servicio = ? ORDER BY orden";

        try (Connection con = ConexionBD.conectar()) {

            if (con == null) {
                return fases;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, idServicio);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        FaseServicio fase = new FaseServicio();

                        fase.setId_fase(rs.getInt("id_fase"));
                        fase.setId_servicio(rs.getInt("id_servicio"));
                        fase.setNombre(rs.getString("nombre"));
                        fase.setOrden(rs.getInt("orden"));
                        fase.setDuracion_minutos(
                            rs.getInt("duracion_minutos")
                        );
                        fase.setRequiere_peluquero(
                            rs.getBoolean("requiere_peluquero")
                        );

                        fases.add(fase);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al listar fases: " + e.getMessage());
        }

        return fases;
    }
}
