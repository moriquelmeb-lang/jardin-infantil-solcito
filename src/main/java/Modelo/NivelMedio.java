package Modelo;

public class NivelMedio extends Alumno {
    // # Atributos
    public static final int ID_NIVEL = 2;
    private static final double MENSUALIDAD = 60000;
    private static final double RECARGO_PANIAL = 25000;
    private static final double RECARGO_SIESTA = 15000;

    private boolean panial;
    private boolean siesta;

    // # Constructores
    public NivelMedio(String codigo, String nombre, String apellido, int edad, String genero,
                      boolean panial, boolean siesta, Apoderado apoderado) {
        super(codigo, "NM", ID_NIVEL, nombre, apellido, validarDatosIniciales(edad), genero, apoderado);
        this.panial = panial;
        this.siesta = siesta;
    }

    // # Getters
    public boolean isPanial() {
        return panial;
    }

    public boolean isSiesta() {
        return siesta;
    }

    // # Setters
    public void setPanial(boolean panial) {
        this.panial = panial;
    }

    public void setSiesta(boolean siesta) {
        this.siesta = siesta;
    }

    // # Métodos
    private static int validarDatosIniciales(int edad) {
        if (edad < 0 || edad > 6) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 6 años.");
        }
        if (edad < 2 || edad > 4) {
            throw new IllegalArgumentException("Nivel Medio corresponde entre 2 y 4 años.");
        }
        return edad;
    }

    @Override
    public double calcularArancel() {
        double total = MENSUALIDAD;
        if (panial) {
            total += RECARGO_PANIAL;
        }
        if (siesta) {
            total += RECARGO_SIESTA;
        }
        return total;
    }

    @Override
    public boolean requiereAtencionAdicional() {
        return panial || siesta;
    }
}
