package DAO;

import Conexion.ConexionBD;
import Modelo.Alumno;
import Modelo.Apoderado;
import Modelo.EstadoMatricula;
import Modelo.NivelMedio;
import Modelo.NivelTransicion;
import Modelo.SalaCuna;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlumnoDAOImp implements AlumnoDAO {

    @Override
    public List<Alumno> obtenerTodos() throws PersistenciaException {
        List<Alumno> alumnos = new ArrayList<>();
        ApoderadoDAO apoderadoDAO = new ApoderadoDAOImp();
        List<Apoderado> apoderados = apoderadoDAO.obtenerTodos();

        String sql = "SELECT * FROM alumno";

        try (Connection conn = ConexionBD.getConnection();
             Statement sentencia = conn.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                String codigo = resultado.getString("codigo");
                int idNivel = resultado.getInt("id_nivel");
                int idApoderado = resultado.getInt("id_apoderado");
                String nombre = resultado.getString("nombre");
                String apellido = resultado.getString("apellido");
                int edad = resultado.getInt("edad");
                String genero = resultado.getString("genero");
                EstadoMatricula estado = EstadoMatricula.valueOf(resultado.getString("estado"));

                Apoderado apoderado = null;
                for (Apoderado ap : apoderados) {
                    if (ap.getId() == idApoderado) {
                        apoderado = ap;
                        break;
                    }
                }

                if (idNivel == 1){
                    boolean lactancia = resultado.getBoolean("lactancia");
                    boolean comidaSolida = resultado.getBoolean("comida_solida");

                    SalaCuna sc = new SalaCuna(codigo, nombre, apellido, edad, genero, lactancia, comidaSolida, apoderado);
                    sc.setEstado(estado);
                    alumnos.add(sc);

                }else if (idNivel == 2){
                    boolean panial = resultado.getBoolean("panial");
                    boolean siesta = resultado.getBoolean("siesta");

                    NivelMedio nm = new NivelMedio(codigo, nombre, apellido, edad, genero, panial, siesta, apoderado);
                    nm.setEstado(estado);
                    alumnos.add(nm);

                }else if (idNivel == 3){
                    boolean controlEsfinter = resultado.getBoolean("control_esfinter");
                    int cantidadReflejo = resultado.getInt("cantidad_reflejo");

                    NivelTransicion nt = new NivelTransicion(codigo, nombre, apellido, edad, genero, controlEsfinter, cantidadReflejo, apoderado);
                    nt.setEstado(estado);
                    alumnos.add(nt);
                }
            }

        } catch (SQLException e){
            throw new PersistenciaException(e.getMessage());
        }
        return alumnos;
    }

    @Override
    public void insertar(Alumno alumno) throws PersistenciaException {

        String sql = "INSERT INTO alumno " +
                "(codigo, id_nivel, id_apoderado, nombre, apellido, edad, genero, estado, " +
                "lactancia, comida_solida, panial, siesta, control_esfinter, cantidad_reflejo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement sentencia = conn.prepareStatement(sql)){

            sentencia.setString(1, alumno.getCodigo());
            sentencia.setInt(3, alumno.getApoderado().getId());
            sentencia.setString(4, alumno.getNombre());
            sentencia.setString(5, alumno.getApellido());
            sentencia.setInt(6, alumno.getEdad());
            sentencia.setString(7, alumno.getGenero());
            sentencia.setString(8, alumno.getEstado().name());

            if (alumno instanceof SalaCuna){
                SalaCuna sc = (SalaCuna) alumno;

                sentencia.setInt(2, 1);
                sentencia.setBoolean(9, sc.isLactancia());
                sentencia.setBoolean(10, sc.isComidaSolida());
                sentencia.setBoolean(11, false);
                sentencia.setBoolean(12, false);
                sentencia.setBoolean(13, false);
                sentencia.setInt(14, 0);

            }else if (alumno instanceof NivelMedio){
                NivelMedio nm = (NivelMedio) alumno;

                sentencia.setInt(2, 2);
                sentencia.setBoolean(9, false);
                sentencia.setBoolean(10, false);
                sentencia.setBoolean(11, nm.isPanial());
                sentencia.setBoolean(12, nm.isSiesta());
                sentencia.setBoolean(13, false);
                sentencia.setInt(14, 0);

            }else if (alumno instanceof NivelTransicion){
                NivelTransicion nt = (NivelTransicion) alumno;

                sentencia.setInt(2, 3);
                sentencia.setBoolean(9, false);
                sentencia.setBoolean(10, false);
                sentencia.setBoolean(11, false);
                sentencia.setBoolean(12, false);
                sentencia.setBoolean(13, nt.isControlEsfinter());
                sentencia.setInt(14, nt.getCantidadReflejo());

            }else {
                throw new PersistenciaException("Tipo de alumno ingresado es no válido.");
            }
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void actualizar(Alumno alumno) throws PersistenciaException {

        String sql = "UPDATE alumno SET " +
                "id_apoderado = ?, nombre = ?, apellido = ?, edad = ?, genero = ?, estado = ?, " +
                "lactancia = ?, comida_solida = ?, panial = ?, siesta = ?, " +
                "control_esfinter = ?, cantidad_reflejo = ? " +
                "WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement sentencia = conn.prepareStatement(sql)){

            sentencia.setInt(1, alumno.getApoderado().getId());
            sentencia.setString(2, alumno.getNombre());
            sentencia.setString(3, alumno.getApellido());
            sentencia.setInt(4, alumno.getEdad());
            sentencia.setString(5, alumno.getGenero());
            sentencia.setString(6, alumno.getEstado().name());

            if (alumno instanceof SalaCuna){
                SalaCuna sc = (SalaCuna) alumno;

                sentencia.setBoolean(7, sc.isLactancia());
                sentencia.setBoolean(8, sc.isComidaSolida());
                sentencia.setBoolean(9, false);
                sentencia.setBoolean(10, false);
                sentencia.setBoolean(11, false);
                sentencia.setInt(12, 0);

            }else if (alumno instanceof NivelMedio){
                NivelMedio nm = (NivelMedio) alumno;

                sentencia.setBoolean(7, false);
                sentencia.setBoolean(8, false);
                sentencia.setBoolean(9, nm.isPanial());
                sentencia.setBoolean(10, nm.isSiesta());
                sentencia.setBoolean(11, false);
                sentencia.setInt(12, 0);

            }else if (alumno instanceof NivelTransicion){
                NivelTransicion nt = (NivelTransicion) alumno;

                sentencia.setBoolean(7, false);
                sentencia.setBoolean(8, false);
                sentencia.setBoolean(9, false);
                sentencia.setBoolean(10, false);
                sentencia.setBoolean(11, nt.isControlEsfinter());
                sentencia.setInt(12, nt.getCantidadReflejo());

            }else{
                throw new PersistenciaException("Tipo de alumno ingresado no es válido.");
            }

            sentencia.setString(13, alumno.getCodigo());
            sentencia.executeUpdate();

        }catch (SQLException e){
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM alumno WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement sentencia = conn.prepareStatement(sql)){

            sentencia.setString(1, codigo);
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        }
    }
}