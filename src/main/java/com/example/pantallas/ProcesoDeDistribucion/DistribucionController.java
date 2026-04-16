package com.example.pantallas.ProcesoDeDistribucion;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;

public class DistribucionController {

    @FXML private VBox paneEntregas, paneEmpleados, paneAsignacion;
    @FXML private Button btnNavEntregas, btnNavEmpleados, btnNavAsignacion;

    // ==================== PANEL ENTREGAS ====================
    @FXML private TableView<Entrega> tablaEntregas;
    @FXML private TableColumn<Entrega, Integer> colIdEntrega;
    @FXML private TableColumn<Entrega, Integer> colPedidoEntrega;
    @FXML private TableColumn<Entrega, String> colTipoEntrega;
    @FXML private TableColumn<Entrega, LocalDate> colFechaEntrega;
    @FXML private TableColumn<Entrega, String> colDireccion;
    @FXML private TableColumn<Entrega, Double> colCosto;

    @FXML private TextField txtPedidoId, txtDireccion, txtCosto;
    @FXML private ComboBox<String> cbTipoEntrega;
    @FXML private DatePicker dpFechaEntrega;
    @FXML private TextArea txtObservaciones;

    private int idEntregaSeleccionada = -1;

    // ==================== PANEL EMPLEADOS ====================
    @FXML private TableView<Empleado> tablaEmpleados;
    @FXML private TableColumn<Empleado, Integer> colIdEmpleado;
    @FXML private TableColumn<Empleado, String> colNombreCompleto;
    @FXML private TableColumn<Empleado, String> colCedula;
    @FXML private TableColumn<Empleado, String> colTelefono;
    @FXML private TableColumn<Empleado, String> colExperiencia;
    @FXML private TableColumn<Empleado, String> colDisponibilidad;
    @FXML private TableColumn<Empleado, LocalDate> colFechaContratacion;
    @FXML private TableColumn<Empleado, String> colEstadoEmpleado;
    @FXML private TableColumn<Empleado, Double> colSalario;
    @FXML private TableColumn<Empleado, String> colAreaTrabajo;

    @FXML private TextField txtNombreCompleto, txtCedula, txtTelefono, txtExperiencia;
    @FXML private TextField txtDisponibilidad, txtSalario, txtAreaTrabajo;
    @FXML private ComboBox<String> cbEstadoEmpleado;
    @FXML private DatePicker dpFechaContratacion;

    private int idEmpleadoSeleccionado = -1;

    // ==================== PANEL ASIGNACIÓN (Empleado_entrega) ====================
    @FXML private ComboBox<String> cbEntregaAsignar;
    @FXML private ComboBox<String> cbEmpleadoAsignar;
    @FXML private TextField txtDistanciaRecorrida;
    @FXML private TextField txtEntregadoPor;
    @FXML private TableView<EmpleadoEntrega> tablaAsignaciones;
    @FXML private TableColumn<EmpleadoEntrega, String> colEntregadoPor;
    @FXML private TableColumn<EmpleadoEntrega, Double> colDistancia;
    @FXML private TableColumn<EmpleadoEntrega, LocalTime> colHoraInicio;
    @FXML private TableColumn<EmpleadoEntrega, LocalTime> colHoraFin;
    @FXML private TableColumn<EmpleadoEntrega, Integer> colEntregaId;
    @FXML private TableColumn<EmpleadoEntrega, String> colEmpleadoNombre;

    // Configuración DB
    private final String URL = "jdbc:sqlserver://localhost:1433;databaseName=Reposteria;encrypt=true;trustServerCertificate=true;";
    private final String USER = "AnelizCx";
    private final String PASS = "12345678";

    @FXML
    public void initialize() {
        configurarTablas();
        cargarTodosLosDatos();
        cargarCombos();

        // Listeners para selección
        tablaEntregas.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                idEntregaSeleccionada = newV.getIdEntrega();
                txtPedidoId.setText(String.valueOf(newV.getFkIdPedido()));
                cbTipoEntrega.setValue(newV.getTipoEntrega());
                dpFechaEntrega.setValue(newV.getFechaEntrega());
                txtDireccion.setText(newV.getDireccionEntrega());
                txtCosto.setText(String.valueOf(newV.getCostoDomicilio()));
                txtObservaciones.setText(newV.getObservaciones());
            }
        });

        tablaEmpleados.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                idEmpleadoSeleccionado = newV.getIdEmpleado();
                txtNombreCompleto.setText(newV.getNombreCompleto());
                txtCedula.setText(newV.getCedula());
                txtTelefono.setText(newV.getTelefono());
                txtExperiencia.setText(newV.getExperienciaReposteria());
                txtDisponibilidad.setText(newV.getDisponibilidad());
                dpFechaContratacion.setValue(newV.getFechaContratacion());
                cbEstadoEmpleado.setValue(newV.getEstado());
                txtSalario.setText(String.valueOf(newV.getSalario()));
                txtAreaTrabajo.setText(newV.getAreaTrabajo());
            }
        });
    }

    // ==================== CONFIGURACIÓN DE TABLAS ====================
    private void configurarTablas() {
        // Tabla Entregas
        colIdEntrega.setCellValueFactory(new PropertyValueFactory<>("idEntrega"));
        colPedidoEntrega.setCellValueFactory(new PropertyValueFactory<>("fkIdPedido"));
        colTipoEntrega.setCellValueFactory(new PropertyValueFactory<>("tipoEntrega"));
        colFechaEntrega.setCellValueFactory(new PropertyValueFactory<>("fechaEntrega"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccionEntrega"));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoDomicilio"));

        // Tabla Empleados
        colIdEmpleado.setCellValueFactory(new PropertyValueFactory<>("idEmpleado"));
        colNombreCompleto.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colCedula.setCellValueFactory(new PropertyValueFactory<>("cedula"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colExperiencia.setCellValueFactory(new PropertyValueFactory<>("experienciaReposteria"));
        colDisponibilidad.setCellValueFactory(new PropertyValueFactory<>("disponibilidad"));
        colFechaContratacion.setCellValueFactory(new PropertyValueFactory<>("fechaContratacion"));
        colEstadoEmpleado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colSalario.setCellValueFactory(new PropertyValueFactory<>("salario"));
        colAreaTrabajo.setCellValueFactory(new PropertyValueFactory<>("areaTrabajo"));

        // Tabla Asignaciones
        colEntregadoPor.setCellValueFactory(new PropertyValueFactory<>("entregadoPor"));
        colDistancia.setCellValueFactory(new PropertyValueFactory<>("distanciaRecorrida"));
        colHoraInicio.setCellValueFactory(new PropertyValueFactory<>("horaInicio"));
        colHoraFin.setCellValueFactory(new PropertyValueFactory<>("horaFin"));
        colEntregaId.setCellValueFactory(new PropertyValueFactory<>("fkIdEntrega"));
        colEmpleadoNombre.setCellValueFactory(new PropertyValueFactory<>("empleadoNombre"));
    }

    // ==================== CRUD ENTREGAS ====================
    @FXML
    private void registrarEntrega() {
        if (txtPedidoId.getText().isEmpty() || cbTipoEntrega.getValue() == null) {
            mostrarAlerta("Campos requeridos", "Complete los campos obligatorios.");
            return;
        }

        String sql = "INSERT INTO dbo.Entrega (fk_id_pedido, tipo_entrega, fecha_entrega, direccion_entrega, costo_domicilio, observaciones) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtPedidoId.getText()));
            ps.setString(2, cbTipoEntrega.getValue());
            ps.setDate(3, Date.valueOf(dpFechaEntrega.getValue() != null ? dpFechaEntrega.getValue() : LocalDate.now()));
            ps.setString(4, txtDireccion.getText());
            ps.setDouble(5, txtCosto.getText().isEmpty() ? 0 : Double.parseDouble(txtCosto.getText()));
            ps.setString(6, txtObservaciones.getText());
            ps.executeUpdate();

            mostrarAlerta("Éxito", "Entrega registrada correctamente.");
            limpiarEntrega();
            cargarTodosLosDatos();
            cargarCombos();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo registrar: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarEntrega() {
        if (idEntregaSeleccionada == -1) {
            mostrarAlerta("Selección requerida", "Seleccione una entrega de la tabla.");
            return;
        }

        String sql = "UPDATE dbo.Entrega SET fk_id_pedido = ?, tipo_entrega = ?, fecha_entrega = ?, " +
                "direccion_entrega = ?, costo_domicilio = ?, observaciones = ? WHERE id_entrega = ?";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtPedidoId.getText()));
            ps.setString(2, cbTipoEntrega.getValue());
            ps.setDate(3, Date.valueOf(dpFechaEntrega.getValue()));
            ps.setString(4, txtDireccion.getText());
            ps.setDouble(5, Double.parseDouble(txtCosto.getText()));
            ps.setString(6, txtObservaciones.getText());
            ps.setInt(7, idEntregaSeleccionada);
            ps.executeUpdate();

            mostrarAlerta("Éxito", "Entrega actualizada correctamente.");
            limpiarEntrega();
            cargarTodosLosDatos();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void borrarEntrega() {
        if (idEntregaSeleccionada == -1) {
            mostrarAlerta("Selección requerida", "Seleccione una entrega de la tabla.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar esta entrega? También se eliminarán las asignaciones relacionadas.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        // Primero eliminar asignaciones
        String sqlDeleteAsignaciones = "DELETE FROM dbo.Empleado_entrega WHERE fk_id_entrega = ?";
        // Luego eliminar entrega
        String sqlDeleteEntrega = "DELETE FROM dbo.Entrega WHERE id_entrega = ?";

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement psAsig = con.prepareStatement(sqlDeleteAsignaciones);
             PreparedStatement psEnt = con.prepareStatement(sqlDeleteEntrega)) {

            psAsig.setInt(1, idEntregaSeleccionada);
            psAsig.executeUpdate();

            psEnt.setInt(1, idEntregaSeleccionada);
            psEnt.executeUpdate();

            mostrarAlerta("Éxito", "Entrega eliminada correctamente.");
            limpiarEntrega();
            cargarTodosLosDatos();
            cargarCombos();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void limpiarEntrega() {
        txtPedidoId.clear();
        cbTipoEntrega.setValue(null);
        dpFechaEntrega.setValue(LocalDate.now());
        txtDireccion.clear();
        txtCosto.clear();
        txtObservaciones.clear();
        idEntregaSeleccionada = -1;
    }

    // ==================== CRUD EMPLEADOS ====================
    @FXML
    private void registrarEmpleado() {
        if (txtNombreCompleto.getText().isEmpty() || txtCedula.getText().isEmpty()) {
            mostrarAlerta("Campos requeridos", "Complete nombre y cédula.");
            return;
        }

        String sql = "INSERT INTO dbo.Empleado (nombre_completo, cedula, telefono, experiencia_reposteria, " +
                "disponibilidad, fecha_contratacion, estado, salario, area_trabajo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtNombreCompleto.getText());
            ps.setString(2, txtCedula.getText());
            ps.setString(3, txtTelefono.getText());
            ps.setString(4, txtExperiencia.getText());
            ps.setString(5, txtDisponibilidad.getText());
            ps.setDate(6, Date.valueOf(dpFechaContratacion.getValue() != null ? dpFechaContratacion.getValue() : LocalDate.now()));
            ps.setString(7, cbEstadoEmpleado.getValue() != null ? cbEstadoEmpleado.getValue() : "Activo");
            ps.setDouble(8, txtSalario.getText().isEmpty() ? 0 : Double.parseDouble(txtSalario.getText()));
            ps.setString(9, txtAreaTrabajo.getText());
            ps.executeUpdate();

            mostrarAlerta("Éxito", "Empleado registrado correctamente.");
            limpiarEmpleado();
            cargarTodosLosDatos();
            cargarCombos();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo registrar: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarEmpleado() {
        if (idEmpleadoSeleccionado == -1) {
            mostrarAlerta("Selección requerida", "Seleccione un empleado de la tabla.");
            return;
        }

        String sql = "UPDATE dbo.Empleado SET nombre_completo = ?, cedula = ?, telefono = ?, experiencia_reposteria = ?, " +
                "disponibilidad = ?, fecha_contratacion = ?, estado = ?, salario = ?, area_trabajo = ? WHERE id_empleado = ?";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtNombreCompleto.getText());
            ps.setString(2, txtCedula.getText());
            ps.setString(3, txtTelefono.getText());
            ps.setString(4, txtExperiencia.getText());
            ps.setString(5, txtDisponibilidad.getText());
            ps.setDate(6, Date.valueOf(dpFechaContratacion.getValue()));
            ps.setString(7, cbEstadoEmpleado.getValue());
            ps.setDouble(8, Double.parseDouble(txtSalario.getText()));
            ps.setString(9, txtAreaTrabajo.getText());
            ps.setInt(10, idEmpleadoSeleccionado);
            ps.executeUpdate();

            mostrarAlerta("Éxito", "Empleado actualizado correctamente.");
            limpiarEmpleado();
            cargarTodosLosDatos();
            cargarCombos();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void borrarEmpleado() {
        if (idEmpleadoSeleccionado == -1) {
            mostrarAlerta("Selección requerida", "Seleccione un empleado de la tabla.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar este empleado? También se eliminarán sus asignaciones.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        String sqlDeleteAsig = "DELETE FROM dbo.Empleado_entrega WHERE fk_id_empleado = ?";
        String sqlDeleteEmp = "DELETE FROM dbo.Empleado WHERE id_empleado = ?";

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement psAsig = con.prepareStatement(sqlDeleteAsig);
             PreparedStatement psEmp = con.prepareStatement(sqlDeleteEmp)) {

            psAsig.setInt(1, idEmpleadoSeleccionado);
            psAsig.executeUpdate();

            psEmp.setInt(1, idEmpleadoSeleccionado);
            psEmp.executeUpdate();

            mostrarAlerta("Éxito", "Empleado eliminado correctamente.");
            limpiarEmpleado();
            cargarTodosLosDatos();
            cargarCombos();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void limpiarEmpleado() {
        txtNombreCompleto.clear();
        txtCedula.clear();
        txtTelefono.clear();
        txtExperiencia.clear();
        txtDisponibilidad.clear();
        dpFechaContratacion.setValue(LocalDate.now());
        cbEstadoEmpleado.setValue("Activo");
        txtSalario.clear();
        txtAreaTrabajo.clear();
        idEmpleadoSeleccionado = -1;
    }

    // ==================== ASIGNACIÓN (Empleado_entrega) ====================
    @FXML
    private void asignarEmpleadoEntrega() {
        if (cbEntregaAsignar.getValue() == null || cbEmpleadoAsignar.getValue() == null) {
            mostrarAlerta("Selección requerida", "Seleccione una entrega y un empleado.");
            return;
        }

        // Obtener IDs
        int idEntrega = Integer.parseInt(cbEntregaAsignar.getValue().split(" - ")[0]);
        int idEmpleado = Integer.parseInt(cbEmpleadoAsignar.getValue().split(" - ")[0]);

        String sql = "INSERT INTO dbo.Empleado_entrega (entregado_por, distancia_recorrida, hora_inicio, hora_fin, fk_id_entrega, fk_id_empleado) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtEntregadoPor.getText());
            ps.setDouble(2, txtDistanciaRecorrida.getText().isEmpty() ? 0 : Double.parseDouble(txtDistanciaRecorrida.getText()));
            ps.setTime(3, Time.valueOf(LocalTime.now()));
            ps.setTime(4, null); // hora_fin puede ser null inicialmente
            ps.setInt(5, idEntrega);
            ps.setInt(6, idEmpleado);
            ps.executeUpdate();

            mostrarAlerta("Éxito", "Empleado asignado a la entrega correctamente.");
            limpiarAsignacion();
            cargarAsignaciones();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo asignar: " + e.getMessage());
        }
    }

    @FXML
    private void finalizarAsignacion() {
        EmpleadoEntrega seleccion = tablaAsignaciones.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            mostrarAlerta("Selección requerida", "Seleccione una asignación para finalizar.");
            return;
        }

        String sql = "UPDATE dbo.Empleado_entrega SET hora_fin = ? WHERE entregado_por = ? AND fk_id_entrega = ?";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTime(1, Time.valueOf(LocalTime.now()));
            ps.setString(2, seleccion.getEntregadoPor());
            ps.setInt(3, seleccion.getFkIdEntrega());
            ps.executeUpdate();

            mostrarAlerta("Éxito", "Entrega finalizada correctamente.");
            cargarAsignaciones();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo finalizar: " + e.getMessage());
        }
    }

    private void limpiarAsignacion() {
        cbEntregaAsignar.setValue(null);
        cbEmpleadoAsignar.setValue(null);
        txtDistanciaRecorrida.clear();
        txtEntregadoPor.clear();
    }

    // ==================== CARGA DE DATOS ====================
    private void cargarTodosLosDatos() {
        cargarEntregas();
        cargarEmpleados();
        cargarAsignaciones();
    }

    private void cargarEntregas() {
        ObservableList<Entrega> listaEntregas = FXCollections.observableArrayList();
        String sql = "SELECT * FROM dbo.Entrega ORDER BY id_entrega DESC";

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Entrega e = new Entrega(
                        rs.getInt("id_entrega"),
                        rs.getInt("fk_id_pedido"),
                        rs.getString("tipo_entrega"),
                        rs.getDate("fecha_entrega") != null ? rs.getDate("fecha_entrega").toLocalDate() : null,
                        rs.getString("direccion_entrega"),
                        rs.getDouble("costo_domicilio"),
                        rs.getString("observaciones")
                );
                listaEntregas.add(e);
            }
            tablaEntregas.setItems(listaEntregas);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarEmpleados() {
        ObservableList<Empleado> listaEmpleados = FXCollections.observableArrayList();
        String sql = "SELECT * FROM dbo.Empleado ORDER BY id_empleado DESC";

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Empleado emp = new Empleado(
                        rs.getInt("id_empleado"),
                        rs.getString("nombre_completo"),
                        rs.getString("cedula"),
                        rs.getString("telefono"),
                        rs.getString("experiencia_reposteria"),
                        rs.getString("disponibilidad"),
                        rs.getDate("fecha_contratacion") != null ? rs.getDate("fecha_contratacion").toLocalDate() : null,
                        rs.getString("estado"),
                        rs.getDouble("salario"),
                        rs.getString("area_trabajo")
                );
                listaEmpleados.add(emp);
            }
            tablaEmpleados.setItems(listaEmpleados);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarAsignaciones() {
        ObservableList<EmpleadoEntrega> listaAsignaciones = FXCollections.observableArrayList();
        String sql = "SELECT ee.*, e.nombre_completo as empleado_nombre " +
                "FROM dbo.Empleado_entrega ee " +
                "LEFT JOIN dbo.Empleado e ON ee.fk_id_empleado = e.id_empleado " +
                "ORDER BY ee.fk_id_entrega DESC";

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                EmpleadoEntrega asig = new EmpleadoEntrega(
                        rs.getString("entregado_por"),
                        rs.getDouble("distancia_recorrida"),
                        rs.getTime("hora_inicio") != null ? rs.getTime("hora_inicio").toLocalTime() : null,
                        rs.getTime("hora_fin") != null ? rs.getTime("hora_fin").toLocalTime() : null,
                        rs.getInt("fk_id_entrega"),
                        rs.getInt("fk_id_empleado"),
                        rs.getString("empleado_nombre")
                );
                listaAsignaciones.add(asig);
            }
            tablaAsignaciones.setItems(listaAsignaciones);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarCombos() {
        // Cargar entregas para combo
        ObservableList<String> entregas = FXCollections.observableArrayList();
        String sqlEntregas = "SELECT id_entrega, tipo_entrega FROM dbo.Entrega ORDER BY id_entrega DESC";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sqlEntregas)) {
            while (rs.next()) {
                entregas.add(rs.getInt("id_entrega") + " - " + rs.getString("tipo_entrega"));
            }
            cbEntregaAsignar.setItems(entregas);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Cargar empleados activos para combo
        ObservableList<String> empleados = FXCollections.observableArrayList();
        String sqlEmpleados = "SELECT id_empleado, nombre_completo FROM dbo.Empleado WHERE estado = 'Activo' ORDER BY nombre_completo";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sqlEmpleados)) {
            while (rs.next()) {
                empleados.add(rs.getInt("id_empleado") + " - " + rs.getString("nombre_completo"));
            }
            cbEmpleadoAsignar.setItems(empleados);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Tipos de entrega
        cbTipoEntrega.setItems(FXCollections.observableArrayList(
                "Domicilio", "Recogida en tienda", "Envío especial"
        ));

        // Estados de empleado
        cbEstadoEmpleado.setItems(FXCollections.observableArrayList(
                "Activo", "Inactivo", "Vacaciones", "Licencia"
        ));
    }

    // ==================== NAVEGACIÓN ====================
    private void ocultarTodo() {
        VBox[] panes = {paneEntregas, paneEmpleados, paneAsignacion};
        for (VBox p : panes) {
            if (p != null) {
                p.setVisible(false);
                p.setManaged(false);
            }
        }
        if (btnNavEntregas != null) btnNavEntregas.getStyleClass().remove("nav-button-active");
        if (btnNavEmpleados != null) btnNavEmpleados.getStyleClass().remove("nav-button-active");
        if (btnNavAsignacion != null) btnNavAsignacion.getStyleClass().remove("nav-button-active");
    }

    @FXML private void mostrarEntregas() {
        ocultarTodo();
        paneEntregas.setVisible(true);
        paneEntregas.setManaged(true);
        btnNavEntregas.getStyleClass().add("nav-button-active");
    }

    @FXML private void mostrarEmpleados() {
        ocultarTodo();
        paneEmpleados.setVisible(true);
        paneEmpleados.setManaged(true);
        btnNavEmpleados.getStyleClass().add("nav-button-active");
    }

    @FXML private void mostrarAsignacion() {
        ocultarTodo();
        paneAsignacion.setVisible(true);
        paneAsignacion.setManaged(true);
        btnNavAsignacion.getStyleClass().add("nav-button-active");
        cargarAsignaciones();
        cargarCombos();
    }

    @FXML
    private void irAMenuPrincipal(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/pantallas/MenuPrincipal/MenuPrincipal.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo cargar el Menú Principal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // ==================== CLASES MODELO ====================

    public static class Entrega {
        private int idEntrega;
        private int fkIdPedido;
        private String tipoEntrega;
        private LocalDate fechaEntrega;
        private String direccionEntrega;
        private double costoDomicilio;
        private String observaciones;

        public Entrega(int idEntrega, int fkIdPedido, String tipoEntrega, LocalDate fechaEntrega,
                       String direccionEntrega, double costoDomicilio, String observaciones) {
            this.idEntrega = idEntrega;
            this.fkIdPedido = fkIdPedido;
            this.tipoEntrega = tipoEntrega;
            this.fechaEntrega = fechaEntrega;
            this.direccionEntrega = direccionEntrega;
            this.costoDomicilio = costoDomicilio;
            this.observaciones = observaciones;
        }

        public int getIdEntrega() { return idEntrega; }
        public int getFkIdPedido() { return fkIdPedido; }
        public String getTipoEntrega() { return tipoEntrega; }
        public LocalDate getFechaEntrega() { return fechaEntrega; }
        public String getDireccionEntrega() { return direccionEntrega; }
        public double getCostoDomicilio() { return costoDomicilio; }
        public String getObservaciones() { return observaciones; }
    }

    public static class Empleado {
        private int idEmpleado;
        private String nombreCompleto;
        private String cedula;
        private String telefono;
        private String experienciaReposteria;
        private String disponibilidad;
        private LocalDate fechaContratacion;
        private String estado;
        private double salario;
        private String areaTrabajo;

        public Empleado(int idEmpleado, String nombreCompleto, String cedula, String telefono,
                        String experienciaReposteria, String disponibilidad, LocalDate fechaContratacion,
                        String estado, double salario, String areaTrabajo) {
            this.idEmpleado = idEmpleado;
            this.nombreCompleto = nombreCompleto;
            this.cedula = cedula;
            this.telefono = telefono;
            this.experienciaReposteria = experienciaReposteria;
            this.disponibilidad = disponibilidad;
            this.fechaContratacion = fechaContratacion;
            this.estado = estado;
            this.salario = salario;
            this.areaTrabajo = areaTrabajo;
        }

        public int getIdEmpleado() { return idEmpleado; }
        public String getNombreCompleto() { return nombreCompleto; }
        public String getCedula() { return cedula; }
        public String getTelefono() { return telefono; }
        public String getExperienciaReposteria() { return experienciaReposteria; }
        public String getDisponibilidad() { return disponibilidad; }
        public LocalDate getFechaContratacion() { return fechaContratacion; }
        public String getEstado() { return estado; }
        public double getSalario() { return salario; }
        public String getAreaTrabajo() { return areaTrabajo; }
    }

    public static class EmpleadoEntrega {
        private String entregadoPor;
        private double distanciaRecorrida;
        private LocalTime horaInicio;
        private LocalTime horaFin;
        private int fkIdEntrega;
        private int fkIdEmpleado;
        private String empleadoNombre;

        public EmpleadoEntrega(String entregadoPor, double distanciaRecorrida, LocalTime horaInicio,
                               LocalTime horaFin, int fkIdEntrega, int fkIdEmpleado, String empleadoNombre) {
            this.entregadoPor = entregadoPor;
            this.distanciaRecorrida = distanciaRecorrida;
            this.horaInicio = horaInicio;
            this.horaFin = horaFin;
            this.fkIdEntrega = fkIdEntrega;
            this.fkIdEmpleado = fkIdEmpleado;
            this.empleadoNombre = empleadoNombre;
        }

        public String getEntregadoPor() { return entregadoPor; }
        public double getDistanciaRecorrida() { return distanciaRecorrida; }
        public LocalTime getHoraInicio() { return horaInicio; }
        public LocalTime getHoraFin() { return horaFin; }
        public int getFkIdEntrega() { return fkIdEntrega; }
        public int getFkIdEmpleado() { return fkIdEmpleado; }
        public String getEmpleadoNombre() { return empleadoNombre; }
    }
}