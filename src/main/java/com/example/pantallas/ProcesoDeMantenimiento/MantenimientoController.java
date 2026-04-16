package com.example.pantallas.ProcesoDeMantenimiento;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

public class MantenimientoController {

    @FXML private VBox paneEquipos, panePlanificacion, paneHistorial;

    // Campos para Máquinas
    @FXML private TextField txtNombreEquipo, txtUtilidad, txtMarca, txtModelo, txtUbicacion;
    @FXML private ComboBox<String> cbEstadoEquipo;
    @FXML private DatePicker dpFechaCompra;

    // Campos para Mantenimiento
    @FXML private ComboBox<Maquina> cbEquipos;
    @FXML private DatePicker dpFechaManto, dpProximoManto;
    @FXML private TextField txtTipoManto, txtDescripcion, txtPrecioTotal;
    @FXML private TextField txtCambioRealizado, txtEstadoManto;
    @FXML private ComboBox<String> cbEstadoManto;

    @FXML private RadioButton rbPreventivo, rbCorrectivo;
    private ToggleGroup groupTipo;

    // Tablas
    @FXML private TableView<Maquina> tablaMaquinaria;
    @FXML private TableColumn<Maquina, Integer> colId;
    @FXML private TableColumn<Maquina, String> colNombre, colUtilidad, colMarca, colModelo, colEstado, colUbicacion;
    @FXML private TableColumn<Maquina, Date> colFechaCompra;

    @FXML private TableView<MantenimientoProgramado> tablaHistorial;
    @FXML private TableColumn<MantenimientoProgramado, Integer> colIdManto;
    @FXML private TableColumn<MantenimientoProgramado, Date> colFechaManto, colProximoManto;
    @FXML private TableColumn<MantenimientoProgramado, String> colTipoManto, colDescripcion;
    @FXML private TableColumn<MantenimientoProgramado, Double> colPrecioTotal;

    @FXML private TableView<DetalleMantenimiento> tablaDetalles;
    @FXML private TableColumn<DetalleMantenimiento, Date> colFechaDetalle;
    @FXML private TableColumn<DetalleMantenimiento, String> colCambioRealizado, colEstadoDetalle, colEstadoMaquina, colNombreMaquina;

    private final String URL = "jdbc:sqlserver://localhost:1433;databaseName=Reposteria;encrypt=true;trustServerCertificate=true;";
    private final String USER = "AnelizCx";
    private final String PASS = "12345678";

    private int idMaquinaSeleccionada = -1;
    private int idMantenimientoSeleccionado = -1;

    @FXML
    public void initialize() {
        // Inicializar ComboBoxes
        if (cbEstadoEquipo != null) {
            cbEstadoEquipo.getItems().addAll("Operativo", "En Mantenimiento", "Fuera de Servicio", "En Reparación");
        }

        if (cbEstadoManto != null) {
            cbEstadoManto.getItems().addAll("Pendiente", "En Progreso", "Completado", "Cancelado");
        }

        groupTipo = new ToggleGroup();
        if (rbPreventivo != null) {
            rbPreventivo.setToggleGroup(groupTipo);
            rbCorrectivo.setToggleGroup(groupTipo);
            rbPreventivo.setSelected(true);
        }

        configurarTablas();
        cargarTodo();

        // Escuchar clics en tabla de máquinas
        tablaMaquinaria.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                idMaquinaSeleccionada = newSelection.getIdMaquina();
                txtNombreEquipo.setText(newSelection.getNombre());
                txtUtilidad.setText(newSelection.getUtilidad());
                txtMarca.setText(newSelection.getMarca());
                txtModelo.setText(newSelection.getModelo());
                txtUbicacion.setText(newSelection.getUbicacion());
                cbEstadoEquipo.setValue(newSelection.getEstado());
                dpFechaCompra.setValue(newSelection.getFechaCompra() != null ? newSelection.getFechaCompra().toLocalDate() : null);
            }
        });

        // Escuchar clics en tabla de mantenimientos
        tablaHistorial.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                idMantenimientoSeleccionado = newSelection.getIdMantenimiento();
                dpFechaManto.setValue(newSelection.getFechaMantenimiento() != null ? newSelection.getFechaMantenimiento().toLocalDate() : null);
                txtTipoManto.setText(newSelection.getTipo());
                txtDescripcion.setText(newSelection.getDescripcion());
                dpProximoManto.setValue(newSelection.getProximoMantenimiento() != null ? newSelection.getProximoMantenimiento().toLocalDate() : null);
                txtPrecioTotal.setText(String.valueOf(newSelection.getPrecioTotal()));
                cargarDetallesMantenimiento(idMantenimientoSeleccionado);
            }
        });
    }

    private void configurarTablas() {
        // Configurar tabla de máquinas
        colId.setCellValueFactory(new PropertyValueFactory<>("idMaquina"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colUtilidad.setCellValueFactory(new PropertyValueFactory<>("utilidad"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colFechaCompra.setCellValueFactory(new PropertyValueFactory<>("fechaCompra"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colUbicacion.setCellValueFactory(new PropertyValueFactory<>("ubicacion"));

        // Configurar tabla de mantenimientos
        colIdManto.setCellValueFactory(new PropertyValueFactory<>("idMantenimiento"));
        colFechaManto.setCellValueFactory(new PropertyValueFactory<>("fechaMantenimiento"));
        colTipoManto.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colProximoManto.setCellValueFactory(new PropertyValueFactory<>("proximoMantenimiento"));
        colPrecioTotal.setCellValueFactory(new PropertyValueFactory<>("precioTotal"));

        // Configurar tabla de detalles
        colFechaDetalle.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colCambioRealizado.setCellValueFactory(new PropertyValueFactory<>("cambioRealizado"));
        colEstadoDetalle.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colEstadoMaquina.setCellValueFactory(new PropertyValueFactory<>("estadoMaquina"));
        colNombreMaquina.setCellValueFactory(new PropertyValueFactory<>("nombreMaquina"));
    }

    // --- NAVEGACIÓN ---
    @FXML private void irAEquipos() { alternar(paneEquipos); cargarMaquinas(); }
    @FXML private void irAPlanificacion() { alternar(panePlanificacion); cargarEquiposCombo(); }
    @FXML private void irAHistorial() { alternar(paneHistorial); cargarMantenimientos(); }

    private void alternar(VBox visible) {
        paneEquipos.setVisible(false); paneEquipos.setManaged(false);
        panePlanificacion.setVisible(false); panePlanificacion.setManaged(false);
        paneHistorial.setVisible(false); paneHistorial.setManaged(false);
        visible.setVisible(true); visible.setManaged(true);
    }

    @FXML
    private void volverMenu(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/example/pantallas/MenuPrincipal/MenuPrincipal.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            System.err.println("Error al navegar: " + e.getMessage());
            mostrarAlerta("Error", "No se pudo cargar el menú principal");
        }
    }

    // --- CRUD MÁQUINAS ---
    @FXML
    private void guardarEquipo() {
        String sql = "INSERT INTO Maquinas (nombre, utilidad, marca, modelo, fecha_compra, estado, ubicacion) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtNombreEquipo.getText());
            ps.setString(2, txtUtilidad.getText());
            ps.setString(3, txtMarca.getText());
            ps.setString(4, txtModelo.getText());
            ps.setDate(5, dpFechaCompra.getValue() != null ? Date.valueOf(dpFechaCompra.getValue()) : null);
            ps.setString(6, cbEstadoEquipo.getValue());
            ps.setString(7, txtUbicacion.getText());
            ps.executeUpdate();
            cargarMaquinas();
            limpiarCamposMaquina();
            mostrarAlerta("Éxito", "Máquina guardada correctamente");
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarEquipo() {
        if (idMaquinaSeleccionada == -1) {
            mostrarAlerta("Advertencia", "Seleccione una máquina para actualizar");
            return;
        }
        String sql = "UPDATE Maquinas SET nombre=?, utilidad=?, marca=?, modelo=?, fecha_compra=?, estado=?, ubicacion=? WHERE id_maquina=?";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtNombreEquipo.getText());
            ps.setString(2, txtUtilidad.getText());
            ps.setString(3, txtMarca.getText());
            ps.setString(4, txtModelo.getText());
            ps.setDate(5, dpFechaCompra.getValue() != null ? Date.valueOf(dpFechaCompra.getValue()) : null);
            ps.setString(6, cbEstadoEquipo.getValue());
            ps.setString(7, txtUbicacion.getText());
            ps.setInt(8, idMaquinaSeleccionada);
            ps.executeUpdate();
            cargarMaquinas();
            limpiarCamposMaquina();
            mostrarAlerta("Éxito", "Máquina actualizada correctamente");
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void borrarEquipo() {
        if (idMaquinaSeleccionada == -1) {
            mostrarAlerta("Advertencia", "Seleccione una máquina para eliminar");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar esta máquina? Se eliminarán también sus mantenimientos asociados.", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
                    // Primero eliminar registros relacionados en Mantenimiento_maquinas
                    String deleteDetalles = "DELETE FROM Mantenimiento_maquinas WHERE fk_id_maquina=?";
                    try (PreparedStatement psDetalles = con.prepareStatement(deleteDetalles)) {
                        psDetalles.setInt(1, idMaquinaSeleccionada);
                        psDetalles.executeUpdate();
                    }

                    // Eliminar la máquina
                    String deleteMaquina = "DELETE FROM Maquinas WHERE id_maquina=?";
                    try (PreparedStatement psMaquina = con.prepareStatement(deleteMaquina)) {
                        psMaquina.setInt(1, idMaquinaSeleccionada);
                        psMaquina.executeUpdate();
                    }

                    cargarMaquinas();
                    limpiarCamposMaquina();
                    mostrarAlerta("Éxito", "Máquina eliminada correctamente");
                } catch (SQLException e) {
                    e.printStackTrace();
                    mostrarAlerta("Error", "Error al eliminar: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void limpiarCamposMaquina() {
        txtNombreEquipo.clear();
        txtUtilidad.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtUbicacion.clear();
        cbEstadoEquipo.getSelectionModel().clearSelection();
        dpFechaCompra.setValue(null);
        idMaquinaSeleccionada = -1;
        tablaMaquinaria.getSelectionModel().clearSelection();
    }

    // --- CRUD MANTENIMIENTO ---
    @FXML
    private void programarTarea() {
        if (cbEquipos.getValue() == null) {
            mostrarAlerta("Advertencia", "Seleccione una máquina");
            return;
        }

        String tipoSeleccionado = ((RadioButton) groupTipo.getSelectedToggle()).getText();

        String sql = "INSERT INTO Mantenimiento (fecha_mantenimiento, tipo, descripcion, proximo_mantenimiento, precio_total) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, Date.valueOf(dpFechaManto.getValue()));
            ps.setString(2, tipoSeleccionado);
            ps.setString(3, txtDescripcion.getText());
            ps.setDate(4, dpProximoManto.getValue() != null ? Date.valueOf(dpProximoManto.getValue()) : null);
            ps.setDouble(5, Double.parseDouble(txtPrecioTotal.getText()));
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int idMantenimiento = rs.getInt(1);
                registrarDetalleMantenimiento(idMantenimiento, cbEquipos.getValue().getIdMaquina());
            }

            limpiarCamposMantenimiento();
            cargarMantenimientos();
            irAHistorial();
            mostrarAlerta("Éxito", "Mantenimiento programado correctamente");
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al programar: " + e.getMessage());
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Precio total inválido");
        }
    }

    private void registrarDetalleMantenimiento(int idMantenimiento, int idMaquina) {
        String sql = "INSERT INTO Mantenimiento_maquinas (fecha, cambio_realizado, estado, fk_id_maquina, fk_estado, fk_id_mantenimiento) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dpFechaManto.getValue()));
            ps.setString(2, txtCambioRealizado.getText() != null ? txtCambioRealizado.getText() : "Sin cambios registrados");
            ps.setString(3, cbEstadoManto.getValue() != null ? cbEstadoManto.getValue() : "Pendiente");
            ps.setInt(4, idMaquina);
            ps.setString(5, cbEstadoEquipo.getValue() != null ? cbEstadoEquipo.getValue() : "Operativo");
            ps.setInt(6, idMantenimiento);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void actualizarMantenimiento() {
        if (idMantenimientoSeleccionado == -1) {
            mostrarAlerta("Advertencia", "Seleccione un mantenimiento para actualizar");
            return;
        }

        String sql = "UPDATE Mantenimiento SET fecha_mantenimiento=?, tipo=?, descripcion=?, proximo_mantenimiento=?, precio_total=? WHERE id_mantenimiento=?";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dpFechaManto.getValue()));
            ps.setString(2, txtTipoManto.getText());
            ps.setString(3, txtDescripcion.getText());
            ps.setDate(4, dpProximoManto.getValue() != null ? Date.valueOf(dpProximoManto.getValue()) : null);
            ps.setDouble(5, Double.parseDouble(txtPrecioTotal.getText()));
            ps.setInt(6, idMantenimientoSeleccionado);
            ps.executeUpdate();

            cargarMantenimientos();
            mostrarAlerta("Éxito", "Mantenimiento actualizado correctamente");
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al actualizar: " + e.getMessage());
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Precio total inválido");
        }
    }

    @FXML
    private void borrarMantenimiento() {
        if (idMantenimientoSeleccionado == -1) {
            mostrarAlerta("Advertencia", "Seleccione un mantenimiento para eliminar");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar este mantenimiento?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
                    // Eliminar detalles relacionados
                    String deleteDetalles = "DELETE FROM Mantenimiento_maquinas WHERE fk_id_mantenimiento=?";
                    try (PreparedStatement psDetalles = con.prepareStatement(deleteDetalles)) {
                        psDetalles.setInt(1, idMantenimientoSeleccionado);
                        psDetalles.executeUpdate();
                    }

                    // Eliminar mantenimiento
                    String deleteManto = "DELETE FROM Mantenimiento WHERE id_mantenimiento=?";
                    try (PreparedStatement psManto = con.prepareStatement(deleteManto)) {
                        psManto.setInt(1, idMantenimientoSeleccionado);
                        psManto.executeUpdate();
                    }

                    cargarMantenimientos();
                    limpiarCamposMantenimiento();
                    mostrarAlerta("Éxito", "Mantenimiento eliminado correctamente");
                } catch (SQLException e) {
                    e.printStackTrace();
                    mostrarAlerta("Error", "Error al eliminar: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void limpiarCamposMantenimiento() {
        dpFechaManto.setValue(null);
        txtTipoManto.clear();
        txtDescripcion.clear();
        dpProximoManto.setValue(null);
        txtPrecioTotal.clear();
        txtCambioRealizado.clear();
        cbEstadoManto.getSelectionModel().clearSelection();
        cbEquipos.getSelectionModel().clearSelection();
        idMantenimientoSeleccionado = -1;
        tablaHistorial.getSelectionModel().clearSelection();
        tablaDetalles.setItems(FXCollections.observableArrayList());
    }

    // --- CARGA DE DATOS ---
    private void cargarTodo() {
        cargarMaquinas();
        cargarMantenimientos();
        cargarEquiposCombo();
    }

    private void cargarMaquinas() {
        ObservableList<Maquina> maquinas = FXCollections.observableArrayList();
        String sql = "SELECT * FROM Maquinas";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                maquinas.add(new Maquina(
                        rs.getInt("id_maquina"),
                        rs.getString("nombre"),
                        rs.getString("utilidad"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getDate("fecha_compra"),
                        rs.getString("estado"),
                        rs.getString("ubicacion")
                ));
            }
            tablaMaquinaria.setItems(maquinas);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarMantenimientos() {
        ObservableList<MantenimientoProgramado> mantenimientos = FXCollections.observableArrayList();
        String sql = "SELECT * FROM Mantenimiento ORDER BY fecha_mantenimiento DESC";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                mantenimientos.add(new MantenimientoProgramado(
                        rs.getInt("id_mantenimiento"),
                        rs.getDate("fecha_mantenimiento"),
                        rs.getString("tipo"),
                        rs.getString("descripcion"),
                        rs.getDate("proximo_mantenimiento"),
                        rs.getDouble("precio_total")
                ));
            }
            tablaHistorial.setItems(mantenimientos);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarEquiposCombo() {
        ObservableList<Maquina> maquinas = FXCollections.observableArrayList();
        String sql = "SELECT id_maquina, nombre FROM Maquinas";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                maquinas.add(new Maquina(rs.getInt("id_maquina"), rs.getString("nombre")));
            }
            cbEquipos.setItems(maquinas);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarDetallesMantenimiento(int idMantenimiento) {
        ObservableList<DetalleMantenimiento> detalles = FXCollections.observableArrayList();
        String sql = "SELECT mm.fecha, mm.cambio_realizado, mm.estado, mm.fk_estado as estado_maquina, m.nombre as nombre_maquina " +
                "FROM Mantenimiento_maquinas mm " +
                "JOIN Maquinas m ON mm.fk_id_maquina = m.id_maquina " +
                "WHERE mm.fk_id_mantenimiento = ?";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMantenimiento);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                detalles.add(new DetalleMantenimiento(
                        rs.getDate("fecha"),
                        rs.getString("cambio_realizado"),
                        rs.getString("estado"),
                        rs.getString("estado_maquina"),
                        rs.getString("nombre_maquina")
                ));
            }
            tablaDetalles.setItems(detalles);
        } catch (SQLException e) {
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

    // --- CLASES MODELO ---
    public static class Maquina {
        private int idMaquina;
        private String nombre;
        private String utilidad;
        private String marca;
        private String modelo;
        private Date fechaCompra;
        private String estado;
        private String ubicacion;

        // Constructor completo
        public Maquina(int idMaquina, String nombre, String utilidad, String marca, String modelo, Date fechaCompra, String estado, String ubicacion) {
            this.idMaquina = idMaquina;
            this.nombre = nombre;
            this.utilidad = utilidad;
            this.marca = marca;
            this.modelo = modelo;
            this.fechaCompra = fechaCompra;
            this.estado = estado;
            this.ubicacion = ubicacion;
        }

        // Constructor simplificado para ComboBox
        public Maquina(int idMaquina, String nombre) {
            this.idMaquina = idMaquina;
            this.nombre = nombre;
        }

        // Getters
        public int getIdMaquina() { return idMaquina; }
        public String getNombre() { return nombre; }
        public String getUtilidad() { return utilidad; }
        public String getMarca() { return marca; }
        public String getModelo() { return modelo; }
        public Date getFechaCompra() { return fechaCompra; }
        public String getEstado() { return estado; }
        public String getUbicacion() { return ubicacion; }

        @Override
        public String toString() { return nombre; }
    }

    public static class MantenimientoProgramado {
        private int idMantenimiento;
        private Date fechaMantenimiento;
        private String tipo;
        private String descripcion;
        private Date proximoMantenimiento;
        private double precioTotal;

        public MantenimientoProgramado(int idMantenimiento, Date fechaMantenimiento, String tipo, String descripcion, Date proximoMantenimiento, double precioTotal) {
            this.idMantenimiento = idMantenimiento;
            this.fechaMantenimiento = fechaMantenimiento;
            this.tipo = tipo;
            this.descripcion = descripcion;
            this.proximoMantenimiento = proximoMantenimiento;
            this.precioTotal = precioTotal;
        }

        // Getters
        public int getIdMantenimiento() { return idMantenimiento; }
        public Date getFechaMantenimiento() { return fechaMantenimiento; }
        public String getTipo() { return tipo; }
        public String getDescripcion() { return descripcion; }
        public Date getProximoMantenimiento() { return proximoMantenimiento; }
        public double getPrecioTotal() { return precioTotal; }
    }

    public static class DetalleMantenimiento {
        private Date fecha;
        private String cambioRealizado;
        private String estado;
        private String estadoMaquina;
        private String nombreMaquina;

        public DetalleMantenimiento(Date fecha, String cambioRealizado, String estado, String estadoMaquina, String nombreMaquina) {
            this.fecha = fecha;
            this.cambioRealizado = cambioRealizado;
            this.estado = estado;
            this.estadoMaquina = estadoMaquina;
            this.nombreMaquina = nombreMaquina;
        }

        // Getters
        public Date getFecha() { return fecha; }
        public String getCambioRealizado() { return cambioRealizado; }
        public String getEstado() { return estado; }
        public String getEstadoMaquina() { return estadoMaquina; }
        public String getNombreMaquina() { return nombreMaquina; }
    }
}