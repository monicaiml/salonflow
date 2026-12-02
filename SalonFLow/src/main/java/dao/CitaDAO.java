
package dao;

import conexion.ConexionBD;
import modelo.Cita;
import modelo.Servicio;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import modelo.FaseServicio;
import java.time.LocalDate;

public class CitaDAO {

    // Insertar cita y devolver su ID
    public int insertar(Cita cita, int idCliente, int idPeluquero) {

        String sql = "INSERT INTO cita (fecha_hora, estado, id_cliente, id_peluquero) " +
                     "VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar()) {

            if (con == null) {
                return -1;
            }

            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setTimestamp(1, Timestamp.valueOf(cita.getFecha_hora()));
            ps.setString(2, cita.getEstado());
            ps.setInt(3, idCliente);
            ps.setInt(4, idPeluquero);

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al insertar cita: " + e.getMessage());
        }

        return -1;
    }

    // Listar citas
    public ResultSet listar() {

        String sql = "SELECT c.*, cl.nombre AS nombre_cliente, " +
                     "p.nombre AS nombre_peluquero " +
                     "FROM cita c " +
                     "INNER JOIN cliente cl ON c.id_cliente = cl.id_cliente " +
                     "INNER JOIN peluquero p ON c.id_peluquero = p.id_peluquero " +
                     "ORDER BY c.fecha_hora";

        try {
            Connection con = ConexionBD.conectar();

            if (con == null) {
                return null;
            }

            PreparedStatement ps = con.prepareStatement(sql);

            return ps.executeQuery();

        } catch (SQLException e) {
            System.out.println("Error al listar citas: " + e.getMessage());
            return null;
        }
    }

    // Buscar cita por ID
    public ResultSet buscarPorId(int id) {

        String sql = "SELECT * FROM cita WHERE id_cita = ?";

        try {
            Connection con = ConexionBD.conectar();

            if (con == null) {
                return null;
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            return ps.executeQuery();

        } catch (SQLException e) {
            System.out.println("Error al buscar cita: " + e.getMessage());
            return null;
        }
    }

    // Modificar estado de la cita
    public boolean modificarEstado(int id, String estado) {

        String sql = "UPDATE cita SET estado = ? WHERE id_cita = ?";

        try (Connection con = ConexionBD.conectar()) {

            if (con == null) {
                return false;
            }

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, estado);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al modificar cita: " + e.getMessage());
            return false;
        }
    }

    // Eliminar cita y sus servicios
    public boolean eliminar(int id) {

        String sqlServicios = "DELETE FROM cita_servicio WHERE id_cita = ?";
        String sqlCita = "DELETE FROM cita WHERE id_cita = ?";

        try (Connection con = ConexionBD.conectar()) {

            if (con == null) {
                return false;
            }

            con.setAutoCommit(false);

            try {
                PreparedStatement ps1 = con.prepareStatement(sqlServicios);
                ps1.setInt(1, id);
                ps1.executeUpdate();
                ps1.close();

                PreparedStatement ps2 = con.prepareStatement(sqlCita);
                ps2.setInt(1, id);

                int filas = ps2.executeUpdate();
                ps2.close();

                con.commit();

                return filas > 0;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar cita: " + e.getMessage());
            return false;
        }
    }

    // Añadir servicio a una cita
    public boolean agregarServicio(int idCita, Servicio servicio) {

        String sql = "INSERT INTO cita_servicio (id_cita, id_servicio, precio) VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.conectar()) {

            if (con == null) {
                return false;
            }

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, idCita);
            ps.setInt(2, servicio.getId_servicio());
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(servicio.getPrecio()));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al añadir servicio: " + e.getMessage());
            return false;
        }
    }

    // Consultar servicios de una cita
    public ResultSet listarServicios(int idCita) {

        String sql = "SELECT s.*, cs.precio AS precio_cita " +
                     "FROM cita_servicio cs " +
                     "INNER JOIN servicio s ON cs.id_servicio = s.id_servicio " +
                     "WHERE cs.id_cita = ?";

        try {
            Connection con = ConexionBD.conectar();

            if (con == null) {
                return null;
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idCita);

            return ps.executeQuery();

        } catch (SQLException e) {
            System.out.println("Error al listar servicios de la cita: " + e.getMessage());
            return null;
        }
    }


    // Comprobar si un peluquero ya tiene una cita a esa hora
    public boolean existeCita(int idPeluquero, LocalDateTime fechaHora) {

        String sql = "SELECT COUNT(*) FROM cita " +
                    "WHERE id_peluquero = ? AND fecha_hora = ? " +
                    "AND estado != 'cancelada'";

        try (Connection con = ConexionBD.conectar()) {

            if (con == null) {
                return true;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, idPeluquero);
                ps.setTimestamp(2, Timestamp.valueOf(fechaHora));

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al comprobar disponibilidad: " + e.getMessage());
            return true;
        }

        return true;
    }


public int insertarCompleta(Cita cita, List<Integer> servicios) {

    if (servicios == null || servicios.isEmpty()) {
        return -1;
    }

    Set<Integer> serviciosUnicos = new HashSet<>(servicios);

    if (serviciosUnicos.size() != servicios.size()) {
        return -1;
    }

    String sqlBloquear =
        "SELECT id_peluquero FROM peluquero " +
        "WHERE id_peluquero = ? FOR UPDATE";

    String sqlCita =
        "INSERT INTO cita (fecha_hora, estado, id_cliente, id_peluquero) " +
        "VALUES (?, ?, ?, ?)";

    try (Connection con = ConexionBD.conectar()) {

        if (con == null) {
            return -1;
        }

        con.setAutoCommit(false);

        try {

            // Bloquear al peluquero durante la reserva
            try (PreparedStatement ps = con.prepareStatement(sqlBloquear)) {

                ps.setInt(1, cita.getId_peluquero());

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("El peluquero no existe");
                    }
                }
            }

            // Insertar la cita
            int idCita;

            try (PreparedStatement ps = con.prepareStatement(
                    sqlCita, Statement.RETURN_GENERATED_KEYS)) {

                ps.setTimestamp(1, Timestamp.valueOf(cita.getFecha_hora()));
                ps.setString(2, cita.getEstado());
                ps.setInt(3, cita.getId_cliente());
                ps.setInt(4, cita.getId_peluquero());

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (!rs.next()) {
                        throw new SQLException("No se pudo crear la cita");
                    }

                    idCita = rs.getInt(1);
                }
            }

            LocalDateTime inicioFase = cita.getFecha_hora();

            // Procesar los servicios seleccionados en su orden
            for (Integer idServicio : servicios) {

                // Obtener el precio actual del servicio
                String sqlPrecio =
                    "SELECT precio FROM servicio WHERE id_servicio = ?";

                java.math.BigDecimal precio;

                try (PreparedStatement ps = con.prepareStatement(sqlPrecio)) {

                    ps.setInt(1, idServicio);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Servicio inexistente");
                        }

                        precio = rs.getBigDecimal("precio");
                    }
                }

                // Guardar el servicio asociado a la cita
                String sqlServicio =
                    "INSERT INTO cita_servicio " +
                    "(id_cita, id_servicio, precio) VALUES (?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(sqlServicio)) {

                    ps.setInt(1, idCita);
                    ps.setInt(2, idServicio);
                    ps.setBigDecimal(3, precio);

                    ps.executeUpdate();
                }

                // Consultar las fases del servicio
                String sqlFases =
                    "SELECT * FROM fase_servicio " +
                    "WHERE id_servicio = ? ORDER BY orden";

                boolean tieneFases = false;

                try (PreparedStatement ps = con.prepareStatement(sqlFases)) {

                    ps.setInt(1, idServicio);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            tieneFases = true;

                            int idFase = rs.getInt("id_fase");
                            String nombre = rs.getString("nombre");
                            int duracion = rs.getInt("duracion_minutos");
                            boolean requiere =
                                rs.getBoolean("requiere_peluquero");

                            LocalDateTime finFase =
                                inicioFase.plusMinutes(duracion);

                            // Comprobar que la fase cabe en el horario
                            if (!dentroHorario(inicioFase, finFase)) {
                                throw new SQLException(
                                    "El servicio supera el horario de apertura"
                                );
                            }

                            // Comprobar si el peluquero está ocupado
                            if (requiere &&
                                existeSolapamiento(
                                    con,
                                    cita.getId_peluquero(),
                                    inicioFase,
                                    finFase
                                )) {

                                throw new SQLException(
                                    "El peluquero ya está ocupado"
                                );
                            }

                            // Guardar la fase de la cita
                            String sqlFase =
                                "INSERT INTO cita_fase " +
                                "(id_cita, id_fase, fecha_inicio, " +
                                "fecha_fin, requiere_peluquero) " +
                                "VALUES (?, ?, ?, ?, ?)";

                            try (PreparedStatement psFase =
                                    con.prepareStatement(sqlFase)) {

                                psFase.setInt(1, idCita);
                                psFase.setInt(2, idFase);
                                psFase.setTimestamp(
                                    3, Timestamp.valueOf(inicioFase)
                                );
                                psFase.setTimestamp(
                                    4, Timestamp.valueOf(finFase)
                                );
                                psFase.setBoolean(5, requiere);

                                psFase.executeUpdate();
                            }

                            // La siguiente fase empieza al acabar esta
                            inicioFase = finFase;
                        }
                    }
                }

                if (!tieneFases) {
                    throw new SQLException(
                        "El servicio no tiene fases configuradas"
                    );
                }
            }

            con.commit();

            return idCita;

        } catch (SQLException e) {

            con.rollback();

            System.out.println(
                "Error al crear cita completa: " + e.getMessage()
            );

            return -1;
        }

    } catch (SQLException e) {

        System.out.println(
            "Error de conexión al crear cita: " + e.getMessage()
        );

        return -1;
    }
}


// Comprobar si un intervalo está dentro del horario del salón
private boolean dentroHorario(
    LocalDateTime inicio,
    LocalDateTime fin) {

    if (!inicio.toLocalDate().equals(fin.toLocalDate())) {
        return false;
    }

    java.time.LocalTime horaInicio = inicio.toLocalTime();
    java.time.LocalTime horaFin = fin.toLocalTime();

    boolean manana =
        !horaInicio.isBefore(java.time.LocalTime.of(9, 0)) &&
        !horaFin.isAfter(java.time.LocalTime.of(14, 0));

    boolean tarde =
        !horaInicio.isBefore(java.time.LocalTime.of(17, 0)) &&
        !horaFin.isAfter(java.time.LocalTime.of(20, 0));

    return manana || tarde;
}


// Comprobar solapamientos con otras citas del mismo peluquero
private boolean existeSolapamiento(
    Connection con,
    int idPeluquero,
    LocalDateTime inicio,
    LocalDateTime fin) throws SQLException {

    String sql =
        "SELECT COUNT(*) " +
        "FROM cita_fase cf " +
        "INNER JOIN cita c ON cf.id_cita = c.id_cita " +
        "WHERE c.id_peluquero = ? " +
        "AND c.estado <> 'cancelada' " +
        "AND cf.requiere_peluquero = TRUE " +
        "AND ? < cf.fecha_fin " +
        "AND ? > cf.fecha_inicio";

    try (PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, idPeluquero);
        ps.setTimestamp(2, Timestamp.valueOf(fin));
        ps.setTimestamp(3, Timestamp.valueOf(inicio));

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
    }

    return false;
}


    // Consultar las fases de las citas para la agenda diaria
    public ResultSet listarAgenda(LocalDate fecha) {

        String sql =
            "SELECT " +
            "cf.id_cita, " +
            "cf.id_fase, " +
            "c.id_peluquero, " +
            "cl.nombre AS nombre_cliente, " +
            "p.nombre AS nombre_peluquero, " +
            "fs.nombre AS nombre_fase, " +
            "cf.fecha_inicio, " +
            "cf.fecha_fin, " +
            "cf.requiere_peluquero, " +
            "c.estado " +
            "FROM cita_fase cf " +
            "INNER JOIN cita c ON cf.id_cita = c.id_cita " +
            "INNER JOIN cliente cl ON c.id_cliente = cl.id_cliente " +
            "INNER JOIN peluquero p ON c.id_peluquero = p.id_peluquero " +
            "INNER JOIN fase_servicio fs ON cf.id_fase = fs.id_fase " +
            "WHERE CAST(cf.fecha_inicio AS DATE) = ? " +
            "AND c.estado <> 'cancelada' " +
            "ORDER BY c.id_peluquero, cf.fecha_inicio";

        try {
            Connection con = ConexionBD.conectar();

            if (con == null) {
                return null;
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, java.sql.Date.valueOf(fecha));

            return ps.executeQuery();

        } catch (SQLException e) {
            System.out.println("Error al consultar agenda: " + e.getMessage());
            return null;
        }
    }


}
