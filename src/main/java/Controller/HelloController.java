package Controller;

import DAO.AlumnoDAO;
import DAO.AlumnoDAOImp;
import DAO.ApoderadoDAO;
import DAO.ApoderadoDAOImp;
import DAO.PersistenciaException;
import Modelo.Alumno;
import Modelo.Apoderado;
import Modelo.EstadoMatricula;
import Modelo.NivelMedio;
import Modelo.NivelTransicion;
import Modelo.SalaCuna;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import java.util.List;


public class HelloController {

    private final AlumnoDAO alumnoDAO = new AlumnoDAOImp();
    private final ApoderadoDAO apoderadoDAO = new ApoderadoDAOImp();

    @FXML private ComboBox<String> cbNivel;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtEdad;
    @FXML private ComboBox<String> cmbGenero;
    @FXML private ComboBox<EstadoMatricula> cmbEstado;
    @FXML private ComboBox<Apoderado> cmbApoderado;
    @FXML private CheckBox chkLactancia;
    @FXML private CheckBox chkComidaSolida;
    @FXML private CheckBox chkPanial;
    @FXML private CheckBox chkSiesta;
    @FXML private CheckBox chkControlEsfinter;
    @FXML private TextField txtCantidadReflejo;
    @FXML private Button btnRegistrarAlumno;
    @FXML private Button btnCancelarAlumno;
    @FXML private TableView<Alumno> tablaAlumnos;
    @FXML private TableColumn<Alumno, String> colCodigo;
    @FXML private TableColumn<Alumno, String> colNivel;
    @FXML private TableColumn<Alumno, String> colNombreCompleto;
    @FXML private TableColumn<Alumno, Integer> colEdad;
    @FXML private TableColumn<Alumno, String> colGenero;
    @FXML private TableColumn<Alumno, String> colEstado;
    @FXML private TableColumn<Alumno, String> colApoderado;
    @FXML private TableColumn<Alumno, String> colDetalle;
    @FXML private TextField txtNombreApoderado;
    @FXML private Button btnRegistrarApoderado;
    @FXML private Button btnCancelarApoderado;
    @FXML private TableView<Apoderado> tablaApoderados;
    @FXML private TableColumn<Apoderado, Integer> colIdApoderado;
    @FXML private TableColumn<Apoderado, String> colNombreApoderado;
    @FXML private Label lblMensaje;

    private Alumno alumnoEnEdicion;
    private Apoderado apoderadoEnEdicion;

    @FXML
    private void initialize() {
        cbNivel.setItems(FXCollections.observableArrayList("Sala Cuna", "Nivel Medio", "Nivel Transición"));
        cbNivel.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorNivel());
        cmbGenero.setItems(FXCollections.observableArrayList("Femenino", "Masculino"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoMatricula.values()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNivel.setCellValueFactory(c -> new SimpleStringProperty(obtenerNombreNivel(c.getValue())));
        colNombreCompleto.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNombre() + " " + c.getValue().getApellido()));
        colEdad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEdad()));
        colGenero.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGenero()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().name()));
        colApoderado.setCellValueFactory(c -> {
            if (c.getValue().getApoderado() != null) {
                return new SimpleStringProperty(c.getValue().getApoderado().getNombre());
            }
            return new SimpleStringProperty("");
        });
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(describir(c.getValue())));
        tablaAlumnos.setPlaceholder(new Label("No hay alumnos para mostrar."));
        colIdApoderado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colNombreApoderado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        tablaApoderados.setPlaceholder(new Label("No hay apoderados para mostrar."));

        limpiarFormularioAlumno();
        limpiarFormularioApoderado();
        cargarApoderados();
        cargarTablaAlumnos();
    }

    @FXML
    private void onRegistrarAlumno() {
        Alumno alumno;
        try {
            alumno = crearAlumnoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (alumnoEnEdicion == null) {
                alumnoDAO.insertar(alumno);
                cargarTablaAlumnos();
                limpiarFormularioAlumno();
                mostrarExito("Alumno " + alumno.getCodigo() + " registrado correctamente.");
            } else {
                alumnoDAO.actualizar(alumno);
                cargarTablaAlumnos();
                limpiarFormularioAlumno();
                mostrarExito("Alumno " + alumno.getCodigo() + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarAlumno() {
        Alumno seleccionado = tablaAlumnos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un alumno de la tabla para editar.");
            return;
        }

        alumnoEnEdicion = seleccionado;
        cbNivel.setValue(obtenerNombreNivel(seleccionado));
        cbNivel.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(seleccionado.getNombre());
        txtApellido.setText(seleccionado.getApellido());
        txtEdad.setText(String.valueOf(seleccionado.getEdad()));
        cmbGenero.setValue(seleccionado.getGenero());
        cmbEstado.setValue(seleccionado.getEstado());

        if (seleccionado.getApoderado() != null) {
            for (Apoderado ap : cmbApoderado.getItems()) {
                if (ap.getId() == seleccionado.getApoderado().getId()) {
                    cmbApoderado.setValue(ap);
                    break;
                }
            }
        }

        chkLactancia.setSelected(false);
        chkComidaSolida.setSelected(false);
        chkPanial.setSelected(false);
        chkSiesta.setSelected(false);
        chkControlEsfinter.setSelected(false);
        txtCantidadReflejo.clear();

        if (seleccionado instanceof SalaCuna) {
            SalaCuna sc = (SalaCuna) seleccionado;
            chkLactancia.setSelected(sc.isLactancia());
            chkComidaSolida.setSelected(sc.isComidaSolida());
        } else if (seleccionado instanceof NivelMedio) {
            NivelMedio nm = (NivelMedio) seleccionado;
            chkPanial.setSelected(nm.isPanial());
            chkSiesta.setSelected(nm.isSiesta());
        } else if (seleccionado instanceof NivelTransicion) {
            NivelTransicion nt = (NivelTransicion) seleccionado;
            chkControlEsfinter.setSelected(nt.isControlEsfinter());
            txtCantidadReflejo.setText(String.valueOf(nt.getCantidadReflejo()));
        }
        btnRegistrarAlumno.setText("Guardar cambios");
        btnCancelarAlumno.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando alumno " +seleccionado.getCodigo()+ ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelarAlumno() {
        limpiarFormularioAlumno();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminarAlumno() {
        Alumno seleccionado = tablaAlumnos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un alumno de la tabla para eliminar.");
            return;
        }

        try {
            alumnoDAO.eliminar(seleccionado.getCodigo());
            if (alumnoEnEdicion != null && alumnoEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormularioAlumno();
            }
            cargarTablaAlumnos();
            mostrarExito("Alumno " +seleccionado.getCodigo()+ " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onRegistrarApoderado() {
        String nombreApo = "";
        if (txtNombreApoderado.getText() != null) {
            nombreApo = txtNombreApoderado.getText().trim();
        }

        if (nombreApo.isEmpty()) {
            mostrarError("El nombre del apoderado es obligatorio.");
            return;
        }
        if (nombreApo.length() > 100) {
            mostrarError("El nombre del apoderado no puede superar los 100 caracteres.");
            return;
        }

        try {
            if (apoderadoEnEdicion == null) {
                Apoderado nuevo = new Apoderado(0, nombreApo);
                apoderadoDAO.insertar(nuevo);
                cargarApoderados();
                limpiarFormularioApoderado();
                mostrarExito("Apoderado registrado correctamente.");
            } else {
                Apoderado actualizado = new Apoderado(apoderadoEnEdicion.getId(), nombreApo);
                apoderadoDAO.actualizar(actualizado);
                cargarApoderados();
                cargarTablaAlumnos();
                limpiarFormularioApoderado();
                mostrarExito("Apoderado actualizado correctamente.");
            }
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarApoderado() {
        Apoderado seleccionado = tablaApoderados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un apoderado de la tabla para editar.");
            return;
        }

        apoderadoEnEdicion = seleccionado;
        txtNombreApoderado.setText(seleccionado.getNombre());
        btnRegistrarApoderado.setText("Guardar cambios");
        btnCancelarApoderado.setDisable(false);
        txtNombreApoderado.requestFocus();
        mostrarInfo("Editando apoderado " + seleccionado.getNombre() + ".");
    }

    @FXML
    private void onCancelarApoderado() {
        limpiarFormularioApoderado();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminarApoderado() {
        Apoderado seleccionado = tablaApoderados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un apoderado de la tabla para eliminar.");
            return;
        }
        try {
            apoderadoDAO.eliminar(seleccionado.getId());
            if (apoderadoEnEdicion != null && apoderadoEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormularioApoderado();
            }
            cargarApoderados();
            mostrarExito("Apoderado eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    public void cargarTablaAlumnos() {
        try {
            tablaAlumnos.setItems(FXCollections.observableArrayList(alumnoDAO.obtenerTodos()));
        } catch (PersistenciaException e) {
            tablaAlumnos.getItems().clear();
            mostrarError("Error al leer los alumnos: " + e.getMessage());
        }
    }

    private void cargarApoderados() {
        try {
            List<Apoderado> listaApo = apoderadoDAO.obtenerTodos();
            tablaApoderados.setItems(FXCollections.observableArrayList(listaApo));
            cmbApoderado.setItems(FXCollections.observableArrayList(listaApo));
        } catch (PersistenciaException e) {
            tablaApoderados.getItems().clear();
            cmbApoderado.getItems().clear();
            mostrarError("Error al leer los apoderados: " +e.getMessage());
        }
    }

    private Alumno crearAlumnoDesdeFormulario() {
        String nivel = cbNivel.getValue();
        if (nivel == null) {
            throw new IllegalArgumentException("Selecciona el nivel del alumno.");
        }

        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }

        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        String apellido = txtApellido.getText().trim();
        if (apellido.isEmpty()) {
            throw new IllegalArgumentException("El apellido es obligatorio.");
        }

        int edad = leerEntero(txtEdad.getText(), "Edad: debe ser un número entero.");
        if (edad < 0 || edad > 6) {
            throw new IllegalArgumentException("Edad: debe estar entre 0 y 6 años.");
        }

        String genero = cmbGenero.getValue();
        if (genero == null) {
            throw new IllegalArgumentException("Selecciona el género.");
        }

        EstadoMatricula estado = cmbEstado.getValue();
        if (estado == null) {
            throw new IllegalArgumentException("Selecciona el estado de matrícula.");
        }

        Apoderado apoderado = cmbApoderado.getValue();
        if (apoderado == null) {
            throw new IllegalArgumentException("Selecciona un apoderado.");
        }

        Alumno alumno;
        if ("Sala Cuna".equals(nivel)) {
            alumno = new SalaCuna(codigo, nombre, apellido, edad, genero,
                    chkLactancia.isSelected(), chkComidaSolida.isSelected(), apoderado);
        }else if ("Nivel Medio".equals(nivel)) {
            alumno = new NivelMedio(codigo, nombre, apellido, edad, genero,
                    chkPanial.isSelected(), chkSiesta.isSelected(), apoderado);
        } else if ("Nivel Transición".equals(nivel)) {
            int reflejos = leerEntero(txtCantidadReflejo.getText(),
                    "Cantidad de reflejos: debe ser un número entero.");
            if (reflejos < 0 || reflejos > 20) {
                throw new IllegalArgumentException("Cantidad de reflejos: debe estar entre 0 y 20.");
            }
            alumno = new NivelTransicion(codigo, nombre, apellido, edad, genero,
                    chkControlEsfinter.isSelected(), reflejos, apoderado);
        }else {
            throw new IllegalArgumentException("Nivel no válido.");
        }

        alumno.setEstado(estado);
        return alumno;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    public void actualizarCamposPorNivel() {
        String nivel = cbNivel.getValue();
        boolean esSalaCuna = "Sala Cuna".equals(nivel);
        boolean esNivelMedio = "Nivel Medio".equals(nivel);
        boolean esTransicion = "Nivel Transición".equals(nivel);

        chkLactancia.setDisable(!esSalaCuna);
        chkComidaSolida.setDisable(!esSalaCuna);
        chkPanial.setDisable(!esNivelMedio);
        chkSiesta.setDisable(!esNivelMedio);
        chkControlEsfinter.setDisable(!esTransicion);
        txtCantidadReflejo.setDisable(!esTransicion);
    }

    public void limpiarFormularioAlumno() {
        alumnoEnEdicion = null;
        cbNivel.setDisable(false);
        cbNivel.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtEdad.clear();
        cmbGenero.setValue(null);
        cmbEstado.setValue(EstadoMatricula.PREINSCRITO);
        cmbApoderado.setValue(null);
        chkLactancia.setSelected(false);
        chkComidaSolida.setSelected(false);
        chkPanial.setSelected(false);
        chkSiesta.setSelected(false);
        chkControlEsfinter.setSelected(false);
        txtCantidadReflejo.clear();
        btnRegistrarAlumno.setText("Registrar");
        btnCancelarAlumno.setDisable(true);
        actualizarCamposPorNivel();
        tablaAlumnos.getSelectionModel().clearSelection();
    }

    private void limpiarFormularioApoderado() {
        apoderadoEnEdicion = null;
        txtNombreApoderado.clear();
        btnRegistrarApoderado.setText("Registrar");
        btnCancelarApoderado.setDisable(true);
        tablaApoderados.getSelectionModel().clearSelection();
    }

    private String obtenerNombreNivel(Alumno alumno) {
        if (alumno instanceof SalaCuna) {
            return "Sala Cuna";
        }
        if (alumno instanceof NivelMedio) {
            return "Nivel Medio";
        }
        if (alumno instanceof NivelTransicion) {
            return "Nivel Transición";
        }
        return "Desconocido";
    }

    private String describir(Alumno alumno) {
        if (alumno instanceof SalaCuna) {
            SalaCuna sc = (SalaCuna) alumno;
            String lechita = sc.isLactancia() ? "Sí" : "No";
            String comidita = sc.isComidaSolida() ? "Sí" : "No";
            return "Lactancia: " + lechita + " | Comida sólida: " + comidita;
        }
        if (alumno instanceof NivelMedio) {
            NivelMedio nm = (NivelMedio) alumno;
            String panial = nm.isPanial() ? "Sí" : "No";
            String siesta = nm.isSiesta() ? "Sí" : "No";
            return "Pañal: " + panial + " | Siesta: " + siesta;
        }
        if (alumno instanceof NivelTransicion) {
            NivelTransicion nt = (NivelTransicion) alumno;
            String esfin = nt.isControlEsfinter() ? "Sí" : "No";
            return "Control esfínter: " + esfin + " | Reflejos: " + nt.getCantidadReflejo();
        }
        return "";
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}