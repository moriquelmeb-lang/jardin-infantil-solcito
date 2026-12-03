package DAO;

import Conexion.ConexionBD;
import Modelo.Apoderado;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ApoderadoDAOImp implements ApoderadoDAO {

    @Override
    public List<Apoderado> obtenerTodos() throws PersistenciaException {

        List<Apoderado> apoderados = new ArrayList<>();

        String sql = "SELECT * FROM apoderado";

        try (Connection conn = ConexionBD.getConnection();
             Statement sentencia = conn.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {

                int id = resultado.getInt("id_apoderado");
                String nombre = resultado.getString("nombre");

                Apoderado ap = new Apoderado(id, nombre);
                apoderados.add(ap);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        }

        return apoderados;
    }

    @Override
    public void insertar(Apoderado apoderado) throws PersistenciaException {

        String sql = "INSERT INTO apoderado (nombre) VALUES (?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement sentencia = conn.prepareStatement(sql)) {

            sentencia.setString(1, apoderado.getNombre());

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void actualizar(Apoderado apoderado) throws PersistenciaException {

        String sql = "UPDATE apoderado SET nombre = ? WHERE id_apoderado = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement sentencia = conn.prepareStatement(sql)) {

            sentencia.setString(1, apoderado.getNombre());
            sentencia.setInt(2, apoderado.getId());

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {

        String sql = "DELETE FROM apoderado WHERE id_apoderado = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement sentencia = conn.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        }
    }
}