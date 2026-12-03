package DAO;

import Modelo.Apoderado;

import java.util.List;

public interface ApoderadoDAO {

    List<Apoderado> obtenerTodos() throws PersistenciaException;

    void insertar(Apoderado apoderado) throws PersistenciaException;

    void actualizar(Apoderado apoderado) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}