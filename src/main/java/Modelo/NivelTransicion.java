package Modelo;

public class NivelTransicion extends Alumno {
    // # Atributos
    public static final int ID_NIVEL = 3;
    private static final double MENSUALIDAD = 55000;
    private static final double RECARGO_SIN_CONTROL_ESFINTER = 20000;
    private static final double RECARGO_POR_REFLEJO = 10000;

    private boolean controlEsfinter;
    private int cantidadReflejo;

    // # Constructores
    public NivelTransicion(String codigo, String nombre, String apellido, int edad, String genero,
                           boolean controlEsfinter, int cantidadReflejo, Apoderado apoderado) {
        super(codigo, "NT", ID_NIVEL, nombre, apellido, validarDatosIniciales(edad, cantidadReflejo), genero, apoderado);
        this.controlEsfinter = controlEsfinter;
        setCantidadReflejo(cantidadReflejo);
    }

    // # Getters
    public boolean isControlEsfinter() {
        return controlEsfinter;
    }

    public int getCantidadReflejo() {
        return cantidadReflejo;
    }

    // # Setters
    public void setControlEsfinter(boolean controlEsfinter) {
        this.controlEsfinter = controlEsfinter;
    }

    public void setCantidadReflejo(int cantidadReflejo) {
        validarCantidadReflejo(cantidadReflejo);
        this.cantidadReflejo = cantidadReflejo;
    }

    // # Métodos
    private static int validarDatosIniciales(int edad, int cantidadReflejo) {
        if (edad < 0 || edad > 6) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 6 años.");
        }
        if (edad < 4 || edad > 6) {
            throw new IllegalArgumentException("Nivel Transición corresponde entre 4 y 6 años.");
        }
        validarCantidadReflejo(cantidadReflejo);
        return edad;
    }

    private static void validarCantidadReflejo(int cantidadReflejo) {
        if (cantidadReflejo < 0 || cantidadReflejo > 20) {
            throw new IllegalArgumentException("La cantidad de reflejos debe estar entre 0 y 20.");
        }
    }

    @Override
    public double calcularArancel() {
        double total = MENSUALIDAD;
        if (!controlEsfinter) {
            total += RECARGO_SIN_CONTROL_ESFINTER;
        }
        total += cantidadReflejo * RECARGO_POR_REFLEJO;
        return total;
    }

    @Override
    public boolean requiereAtencionAdicional() {
        return !controlEsfinter || cantidadReflejo > 0;
    }
}
