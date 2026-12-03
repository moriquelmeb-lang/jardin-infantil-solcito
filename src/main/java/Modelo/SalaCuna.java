package Modelo;

public class SalaCuna extends Alumno {
    // # Atributos
    public static final int ID_NIVEL = 1;
    private static final double MENSUALIDAD = 65000;
    private static final double RECARGO_LACTANCIA = 30000;
    private static final double RECARGO_COMIDA_SOLIDA = 20000;

    private boolean lactancia;
    private boolean comidaSolida;

    // # Constructores
    public SalaCuna(String codigo, String nombre, String apellido, int edad, String genero,
                    boolean lactancia, boolean comidaSolida, Apoderado apoderado) {
        super(codigo, "SC", ID_NIVEL, nombre, apellido, validarDatosIniciales(edad), genero, apoderado);
        this.lactancia = lactancia;
        this.comidaSolida = comidaSolida;
    }

    // # Getters
    public boolean isLactancia() {
        return lactancia;
    }

    public boolean isComidaSolida() {
        return comidaSolida;
    }

    // # Setters
    public void setLactancia(boolean lactancia) {
        this.lactancia = lactancia;
    }

    public void setComidaSolida(boolean comidaSolida) {
        this.comidaSolida = comidaSolida;
    }

    // # Métodos
    private static int validarDatosIniciales(int edad) {
        if (edad < 0 || edad > 6) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 6 años.");
        }
        if (edad > 2) {
            throw new IllegalArgumentException("Sala Cuna corresponde hasta los 2 años.");
        }
        return edad;
    }

    @Override
    public double calcularArancel() {
        double total = MENSUALIDAD;
        if (lactancia) {
            total += RECARGO_LACTANCIA;
        }
        if (comidaSolida) {
            total += RECARGO_COMIDA_SOLIDA;
        }
        return total;
    }

    @Override
    public boolean requiereAtencionAdicional() {
        return lactancia || !comidaSolida;
    }
}
