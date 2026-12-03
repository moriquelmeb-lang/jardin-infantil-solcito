package DAO;

import Modelo.Alumno;

import java.util.List;

public interface AlumnoDAO {

    List<Alumno> obtenerTodos() throws PersistenciaException;

    void insertar(Alumno alumno) throws PersistenciaException;

    void actualizar(Alumno alumno) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}