package Modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Apoderado {
    // # Atributos
    private int id;
    private String nombre;
    private final List<Alumno> alumnos;

    // # Constructores
    public Apoderado(int id, String nombre) {
        setId(id);
        setNombre(nombre);
        this.alumnos = new ArrayList<>();
    }

    // # Getters
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Alumno> getAlumnos() {
        return Collections.unmodifiableList(alumnos);
    }

    // # Setters
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El ID del apoderado no puede ser negativo.");
        }
        this.id = id;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del apoderado es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    // # Métodos
    public void agregarAlumno(Alumno alumno) {
        if (alumno == null) {
            throw new IllegalArgumentException("El alumno no puede ser nulo.");
        } else {
            alumnos.add(alumno); // esto lo agregue yo
        }
    }

    void quitarAlumno(Alumno alumno) {
        alumnos.remove(alumno);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
