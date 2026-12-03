package Modelo;

public abstract class Alumno implements AtencionEspecial {
    // # Atributos
    private String codigo;
    private final int idNivel;
    private String nombre;
    private String apellido;
    private int edad;
    private String genero;
    private EstadoMatricula estado;
    private Apoderado apoderado;

    // # Constructores
    protected Alumno(String codigo, String prefijo, int idNivel, String nombre, String apellido, int edad, String genero, Apoderado apoderado) {
        this.idNivel = idNivel;
        setCodigo(codigo, prefijo);
        setNombre(nombre);
        setApellido(apellido);
        setEdad(edad);
        setGenero(genero);
        this.estado = EstadoMatricula.PREINSCRITO;
        setApoderado(apoderado);
    }

    // # Getters
    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public int getEdad() {
        return edad;
    }

    public String getGenero() {
        return genero;
    }

    public EstadoMatricula getEstado() {
        return estado;
    }

    public Apoderado getApoderado() {
        return apoderado;
    }

    public int getIdNivel() {
        return idNivel;
    }

    // # Setters
    private void setCodigo(String codigo, String prefijo) {
        if (this.codigo != null) {
            throw new IllegalStateException("El código del alumno no se puede modificar.");
        }
        if (codigo == null || !codigo.matches(prefijo + "-[0-9]{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato " + prefijo + "-0001.");
        }
        this.codigo = codigo;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public void setApellido(String apellido) {
        if (apellido == null || apellido.isBlank()) {
            throw new IllegalArgumentException("El apellido es obligatorio.");
        }
        this.apellido = apellido.trim();
    }

    public void setEdad(int edad) {
        if (edad < 0 || edad > 6) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 6 años.");
        }
        this.edad = edad;
    }

    public void setGenero(String genero) {
        if (genero == null || !(genero.equalsIgnoreCase("Femenino") || genero.equalsIgnoreCase("Masculino"))) {
            throw new IllegalArgumentException("El género debe ser Masculino o Femenino.");
        }
        this.genero = genero;
    }

    public void setEstado(EstadoMatricula estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe seleccionar un estado de matrícula.");
        }
        this.estado = estado;
    }

    public final void setApoderado(Apoderado apoderado) {
        if (apoderado == null) {
            throw new IllegalArgumentException("El alumno debe tener un apoderado.");
        }
        if (this.apoderado == apoderado) {
            return;
        }
        Apoderado anterior = this.apoderado;
        this.apoderado = apoderado;
        if (anterior != null) {
            anterior.quitarAlumno(this);
        }
        apoderado.agregarAlumno(this);
    }

    // # Métodos
    public abstract double calcularArancel();
}
