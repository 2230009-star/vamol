package com.example.pantallas.ProcesoDeProduccion;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ProduccionController {

    // --- PANELES PRINCIPALES ---
    @FXML private VBox paneRecepcion, paneProduccion, paneCalidad, paneInventario, paneProveedores, paneSeguimiento;
    @FXML private HBox hbBotonesRecepcion;

    // --- CAMPOS RECEPCIÓN (PRODUCCIÓN) ---
    @FXML private ComboBox<Receta> cbReceta;
    @FXML private ComboBox<Diseno> cbDiseno;
    @FXML private ComboBox<Empleado> cbResponsable;
    @FXML private TextField txtObservaciones, txtCantidadProducida, txtCantidadDisenos;
    @FXML private DatePicker dpFechaInicio, dpFechaFin;

    // --- CAMPOS PROVEEDORES ---
    @FXML private TextField txtNombreProv, txtContactoProv, txtTelefonoProv, txtDireccionProv;

    // --- CAMPOS CALIDAD ---
    @FXML private ComboBox<String> cbResultadoCalidad, cbLoteSeleccionado;
    @FXML private TextArea txtComentariosCalidad;

    // --- CAMPOS SEGUIMIENTO ---
    @FXML private ComboBox<String> cbCambiarEstado, cbProduccionSeleccionada;
    @FXML private Label lblEstadoActual;

    // --- CAMPOS INVENTARIO ---
    @FXML private TextField txtBuscarProducto;

    // --- TABLAS ---
    @FXML private TableView<Produccion> tablaProduccion;
    @FXML private TableView<ProductoProduccion> tablaProductosProduccion;
    @FXML private TableView<Receta> tablaRecetas;
    @FXML private TableView<Diseno> tablaDisenos;
    @FXML private TableView<Empleado> tablaEmpleados;
    @FXML private TableView<Proveedor> tablaProveedores;
    @FXML private TableView<LoteProduccion> tablaSeguimiento;
    @FXML private TableView<InventarioProducto> tablaInventario;
    @FXML private TableView<DetallePlanificacion> tablaPlanificacion;
    @FXML private TableView<DisenoColaborador> tablaDisenoColaborador;

    // --- COLUMNAS TABLA PRODUCCIÓN ---
    @FXML private TableColumn<Produccion, Integer> colIdProduccion;
    @FXML private TableColumn<Produccion, LocalDateTime> colFechaInicio, colFechaFin;
    @FXML private TableColumn<Produccion, String> colEstadoProd, colObservaciones;

    // --- COLUMNAS PRODUCTOS PRODUCCIÓN ---
    @FXML private TableColumn<ProductoProduccion, Integer> colCantidadProducida;
    @FXML private TableColumn<ProductoProduccion, String> colNombreProducto;

    // --- COLUMNAS RECETAS ---
    @FXML private TableColumn<Receta, Integer> colIdReceta;
    @FXML private TableColumn<Receta, String> colNombreReceta, colInstrucciones, colDigitalizada, colActiva;
    @FXML private TableColumn<Receta, Integer> colTiempoPrep, colTiempoHorneado, colTemperatura;

    // --- COLUMNAS DISEÑOS ---
    @FXML private TableColumn<Diseno, Integer> colIdDiseno;
    @FXML private TableColumn<Diseno, String> colTipoDecoracion, colDescripcionDiseno;
    @FXML private TableColumn<Diseno, Integer> colTiempoAdicional;
    @FXML private TableColumn<Diseno, Double> colCostoAdicional;

    // --- COLUMNAS EMPLEADOS ---
    @FXML private TableColumn<Empleado, Integer> colIdEmpleado;
    @FXML private TableColumn<Empleado, String> colNombreEmpleado, colCedula, colTelefono, colExperiencia, colDisponibilidad, colEstadoEmp, colAreaTrabajo;
    @FXML private TableColumn<Empleado, Date> colFechaContratacion;
    @FXML private TableColumn<Empleado, Double> colSalario;

    // --- COLUMNAS PROVEEDORES ---
    @FXML private TableColumn<Proveedor, Integer> colIdProv;
    @FXML private TableColumn<Proveedor, String> colNombreProv, colContactoProv, colTelefonoProv, colDireccionProv;

    // --- COLUMNAS SEGUIMIENTO ---
    @FXML private TableColumn<LoteProduccion, Integer> colSegId;
    @FXML private TableColumn<LoteProduccion, String> colSegEstado, colSegProducto;

    // --- COLUMNAS INVENTARIO ---
    @FXML private TableColumn<InventarioProducto, String> colInvProducto, colInvCantidad, colInvUbicacion;

    private int idSeleccionado = -1;
    private int idProduccionSeleccionada = -1;
    private int idProveedorSeleccionado = -1;

    private final String URL = "jdbc:sqlserver://localhost:1433;databaseName=Reposteria;encrypt=true;trustServerCertificate=true;";
    private final String USER = "AnelizCx";
    private final String PASS = "12345678";

    @FXML
    public void initialize() {
        configurarTablas();
        cargarDatosGlobales();
        configurarListeners();
    }

    private void configurarTablas() {
        // Tabla Producción
        if (colIdProduccion != null) colIdProduccion.setCellValueFactory(new PropertyValueFactory<>("idProduccion"));
        if (colFechaInicio != null) colFechaInicio.setCellValueFactory(new PropertyValueFactory<>("fechaInicio"));
        if (colFechaFin != null) colFechaFin.setCellValueFactory(new PropertyValueFactory<>("fechaFin"));
        if (colEstadoProd != null) colEstadoProd.setCellValueFactory(new PropertyValueFactory<>("estado"));
        if (colObservaciones != null) colObservaciones.setCellValueFactory(new PropertyValueFactory<>("observaciones"));

        // Tabla Productos Producción
        if (colCantidadProducida != null) colCantidadProducida.setCellValueFactory(new PropertyValueFactory<>("cantidadProducida"));
        if (colNombreProducto != null) colNombreProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));

        // Tabla Recetas
        if (colIdReceta != null) colIdReceta.setCellValueFactory(new PropertyValueFactory<>("idReceta"));
        if (colNombreReceta != null) colNombreReceta.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        if (colTiempoPrep != null) colTiempoPrep.setCellValueFactory(new PropertyValueFactory<>("tiempoPreparacion"));
        if (colTiempoHorneado != null) colTiempoHorneado.setCellValueFactory(new PropertyValueFactory<>("tiempoHorneado"));
        if (colTemperatura != null) colTemperatura.setCellValueFactory(new PropertyValueFactory<>("temperatura"));
        if (colInstrucciones != null) colInstrucciones.setCellValueFactory(new PropertyValueFactory<>("instrucciones"));
        if (colDigitalizada != null) colDigitalizada.setCellValueFactory(new PropertyValueFactory<>("digitalizada"));
        if (colActiva != null) colActiva.setCellValueFactory(new PropertyValueFactory<>("activa"));

        // Tabla Diseños
        if (colIdDiseno != null) colIdDiseno.setCellValueFactory(new PropertyValueFactory<>("idDiseno"));
        if (colTipoDecoracion != null) colTipoDecoracion.setCellValueFactory(new PropertyValueFactory<>("tipoDecoracion"));
        if (colDescripcionDiseno != null) colDescripcionDiseno.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        if (colTiempoAdicional != null) colTiempoAdicional.setCellValueFactory(new PropertyValueFactory<>("tiempoAdicional"));
        if (colCostoAdicional != null) colCostoAdicional.setCellValueFactory(new PropertyValueFactory<>("costoAdicional"));

        // Tabla Empleados
        if (colIdEmpleado != null) colIdEmpleado.setCellValueFactory(new PropertyValueFactory<>("idEmpleado"));
        if (colNombreEmpleado != null) colNombreEmpleado.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        if (colCedula != null) colCedula.setCellValueFactory(new PropertyValueFactory<>("cedula"));
        if (colTelefono != null) colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        if (colExperiencia != null) colExperiencia.setCellValueFactory(new PropertyValueFactory<>("experienciaReposteria"));
        if (colDisponibilidad != null) colDisponibilidad.setCellValueFactory(new PropertyValueFactory<>("disponibilidad"));
        if (colFechaContratacion != null) colFechaContratacion.setCellValueFactory(new PropertyValueFactory<>("fechaContratacion"));
        if (colEstadoEmp != null) colEstadoEmp.setCellValueFactory(new PropertyValueFactory<>("estado"));
        if (colSalario != null) colSalario.setCellValueFactory(new PropertyValueFactory<>("salario"));
        if (colAreaTrabajo != null) colAreaTrabajo.setCellValueFactory(new PropertyValueFactory<>("areaTrabajo"));

        // Tabla Proveedores
        if (colIdProv != null) colIdProv.setCellValueFactory(new PropertyValueFactory<>("idProveedor"));
        if (colNombreProv != null) colNombreProv.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        if (colContactoProv != null) colContactoProv.setCellValueFactory(new PropertyValueFactory<>("contacto"));
        if (colTelefonoProv != null) colTelefonoProv.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        if (colDireccionProv != null) colDireccionProv.setCellValueFactory(new PropertyValueFactory<>("direccion"));

        // Tabla Seguimiento
        if (colSegId != null) colSegId.setCellValueFactory(new PropertyValueFactory<>("idProduccion"));
        if (colSegEstado != null) colSegEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        if (colSegProducto != null) colSegProducto.setCellValueFactory(new PropertyValueFactory<>("producto"));

        // Tabla Inventario
        if (colInvProducto != null) colInvProducto.setCellValueFactory(new PropertyValueFactory<>("producto"));
        if (colInvCantidad != null) colInvCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        if (colInvUbicacion != null) colInvUbicacion.setCellValueFactory(new PropertyValueFactory<>("ubicacion"));
    }

    private void configurarListeners() {
        // Listener para selección en tabla Producción
        if (tablaProduccion != null) {
            tablaProduccion.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    idProduccionSeleccionada = newVal.getIdProduccion();
                    dpFechaInicio.setValue(newVal.getFechaInicio() != null ? newVal.getFechaInicio().toLocalDate() : null);
                    dpFechaFin.setValue(newVal.getFechaFin() != null ? newVal.getFechaFin().toLocalDate() : null);
                    txtObservaciones.setText(newVal.getObservaciones());
                    if (cbCambiarEstado != null) cbCambiarEstado.setValue(newVal.getEstado());
                    if (lblEstadoActual != null) lblEstadoActual.setText("Estado actual: " + newVal.getEstado());
                    cargarProductosPorProduccion(idProduccionSeleccionada);
                    cargarDisenosPorProduccion(idProduccionSeleccionada);
                    cargarEmpleadosPorProduccion(idProduccionSeleccionada);
                }
            });
        }

        // Listener para selección en tabla Recetas
        if (tablaRecetas != null) {
            tablaRecetas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && cbReceta != null) {
                    cbReceta.setValue(newVal);
                }
            });
        }

        // Listener para selección en tabla Diseños
        if (tablaDisenos != null) {
            tablaDisenos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && cbDiseno != null) {
                    cbDiseno.setValue(newVal);
                }
            });
        }

        // Listener para selección en tabla Empleados
        if (tablaEmpleados != null) {
            tablaEmpleados.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && cbResponsable != null) {
                    cbResponsable.setValue(newVal);
                }
            });
        }

        // Listener para selección en tabla Proveedores
        if (tablaProveedores != null) {
            tablaProveedores.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    idProveedorSeleccionado = newVal.getIdProveedor();
                    txtNombreProv.setText(newVal.getNombre());
                    txtContactoProv.setText(newVal.getContacto());
                    txtTelefonoProv.setText(newVal.getTelefono());
                    txtDireccionProv.setText(newVal.getDireccion());
                }
            });
        }
    }

    // --- CARGA DE DATOS ---
    private void cargarDatosGlobales() {
        cargarProducciones();
        cargarRecetas();
        cargarDisenos();
        cargarEmpleados();
        cargarProveedores();
        cargarInventario();
        cargarPlanificacion();
        cargarDisenosColaborador();
    }

    private void cargarProducciones() {
        if (tablaProduccion == null) return;
        ObservableList<Produccion> lista = FXCollections.observableArrayList();
        String sql = "SELECT * FROM Produccion ORDER BY id_produccion DESC";
        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Produccion(
                        rs.getInt("id_produccion"),
                        rs.getTimestamp("fecha_inicio") != null ? rs.getTimestamp("fecha_inicio").toLocalDateTime() : null,
                        rs.getTimestamp("fecha_fin") != null ? rs.getTimestamp("fecha_fin").toLocalDateTime() : null,
                        rs.getString("estado"),
                        rs.getString("observaciones")
                ));
            }
            tablaProduccion.setItems(lista);

            if (cbProduccionSeleccionada != null) {
                cbProduccionSeleccionada.getItems().clear();
                for (Produccion p : lista) {
                    cbProduccionSeleccionada.getItems().add("ID: " + p.getIdProduccion() + " - " + p.getEstado());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarProductosPorProduccion(int idProduccion) {
        if (tablaProductosProduccion == null) return;
        ObservableList<ProductoProduccion> lista = FXCollections.observableArrayList();
        String sql = "SELECT pp.cantidad_producida, r.nombre as nombre_producto " +
                "FROM Productos_produccion pp " +
                "JOIN Receta r ON pp.fk_id_producto = r.id_receta " +
                "WHERE pp.fk_id_produccion = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProduccion);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new ProductoProduccion(
                        rs.getInt("cantidad_producida"),
                        rs.getString("nombre_producto")
                ));
            }
            tablaProductosProduccion.setItems(lista);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarDisenosPorProduccion(int idProduccion) {
        if (tablaDisenoColaborador == null) return;
        ObservableList<DisenoColaborador> lista = FXCollections.observableArrayList();
        String sql = "SELECT dp.cantidad_disenos, d.tipo_decoracion, d.descripcion " +
                "FROM Diseno_produccion dp " +
                "JOIN Diseno d ON dp.fk_id_diseno = d.id_diseno " +
                "WHERE dp.fk_id_produccion = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProduccion);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new DisenoColaborador(
                        rs.getInt("cantidad_disenos"),
                        rs.getString("tipo_decoracion"),
                        rs.getString("descripcion")
                ));
            }
            tablaDisenoColaborador.setItems(lista);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarEmpleadosPorProduccion(int idProduccion) {
        String sql = "SELECT e.id_empleado, e.nombre_completo, e.area_trabajo, ep.responsables " +
                "FROM Empleados_produccion ep " +
                "JOIN Empleado e ON ep.fk_id_empleado = e.id_empleado " +
                "WHERE ep.fk_id_produccion = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProduccion);
            ResultSet rs = ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarRecetas() {
        if (tablaRecetas == null) return;
        ObservableList<Receta> lista = FXCollections.observableArrayList();
        String sql = "SELECT * FROM Receta";
        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Receta(
                        rs.getInt("id_receta"),
                        rs.getString("nombre"),
                        rs.getInt("tiempo_preparacion"),
                        rs.getInt("tiempo_horneado"),
                        rs.getInt("temperatura"),
                        rs.getString("instrucciones"),
                        rs.getString("digitalizada"),
                        rs.getString("activa")
                ));
            }
            tablaRecetas.setItems(lista);
            if (cbReceta != null) cbReceta.setItems(lista);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarDisenos() {
        if (tablaDisenos == null) return;
        ObservableList<Diseno> lista = FXCollections.observableArrayList();
        String sql = "SELECT * FROM Diseno";
        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Diseno(
                        rs.getInt("id_diseno"),
                        rs.getString("tipo_decoracion"),
                        rs.getString("descripcion"),
                        rs.getInt("tiempo_adicional"),
                        rs.getDouble("costo_adicional")
                ));
            }
            tablaDisenos.setItems(lista);
            if (cbDiseno != null) cbDiseno.setItems(lista);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarEmpleados() {
        if (tablaEmpleados == null) return;
        ObservableList<Empleado> lista = FXCollections.observableArrayList();
        String sql = "SELECT * FROM Empleado";
        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Empleado(
                        rs.getInt("id_empleado"),
                        rs.getString("nombre_completo"),
                        rs.getString("cedula"),
                        rs.getString("telefono"),
                        rs.getString("experiencia_reposteria"),
                        rs.getString("disponibilidad"),
                        rs.getDate("fecha_contratacion"),
                        rs.getString("estado"),
                        rs.getDouble("salario"),
                        rs.getString("area_trabajo")
                ));
            }
            tablaEmpleados.setItems(lista);
            if (cbResponsable != null) cbResponsable.setItems(lista);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarProveedores() {
        if (tablaProveedores == null) return;
        ObservableList<Proveedor> lista = FXCollections.observableArrayList();
        String sql = "SELECT * FROM Proveedor";
        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Proveedor(
                        rs.getInt("id_proveedor"),
                        rs.getString("nombre"),
                        rs.getString("contacto"),
                        rs.getString("telefono"),
                        rs.getString("direccion")
                ));
            }
            tablaProveedores.setItems(lista);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarInventario() {
        if (tablaInventario == null) return;
        ObservableList<InventarioProducto> lista = FXCollections.observableArrayList();
        String sql = "SELECT 'Producto Terminado' as producto, SUM(pp.cantidad_producida) as cantidad, 'Almacén Central' as ubicacion " +
                "FROM Productos_produccion pp";
        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new InventarioProducto(
                        rs.getString("producto"),
                        rs.getString("cantidad"),
                        rs.getString("ubicacion")
                ));
            }
            tablaInventario.setItems(lista);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarPlanificacion() {
        if (tablaPlanificacion == null) return;
        ObservableList<DetallePlanificacion> lista = FXCollections.observableArrayList();
        String sql = "SELECT dp.cantidad_pedido, r.nombre as receta_nombre " +
                "FROM Detalle_planificacion dp " +
                "JOIN Receta r ON dp.fk_id_receta = r.id_receta";
        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new DetallePlanificacion(
                        rs.getInt("cantidad_pedido"),
                        rs.getString("receta_nombre")
                ));
            }
            tablaPlanificacion.setItems(lista);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarDisenosColaborador() {
        // Para cargar diseños con colaboradores si es necesario
    }

    // --- CRUD PROVEEDORES ---
    @FXML
    private void guardarProveedor() {
        if (txtNombreProv.getText().isEmpty()) {
            mostrarAlerta("Advertencia", "Ingrese el nombre del proveedor");
            return;
        }

        String sql = "INSERT INTO Proveedor (nombre, contacto, telefono, direccion) VALUES (?, ?, ?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtNombreProv.getText());
            ps.setString(2, txtContactoProv.getText());
            ps.setString(3, txtTelefonoProv.getText());
            ps.setString(4, txtDireccionProv.getText());
            ps.executeUpdate();

            mostrarAlerta("Éxito", "Proveedor guardado correctamente");
            limpiarCamposProveedor();
            cargarProveedores();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarProveedor() {
        if (idProveedorSeleccionado == -1) {
            mostrarAlerta("Advertencia", "Seleccione un proveedor para actualizar");
            return;
        }

        String sql = "UPDATE Proveedor SET nombre=?, contacto=?, telefono=?, direccion=? WHERE id_proveedor=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtNombreProv.getText());
            ps.setString(2, txtContactoProv.getText());
            ps.setString(3, txtTelefonoProv.getText());
            ps.setString(4, txtDireccionProv.getText());
            ps.setInt(5, idProveedorSeleccionado);
            ps.executeUpdate();

            mostrarAlerta("Éxito", "Proveedor actualizado correctamente");
            limpiarCamposProveedor();
            cargarProveedores();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void borrarProveedor() {
        if (idProveedorSeleccionado == -1) {
            mostrarAlerta("Advertencia", "Seleccione un proveedor para eliminar");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar este proveedor?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        String sql = "DELETE FROM Proveedor WHERE id_proveedor=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProveedorSeleccionado);
            ps.executeUpdate();

            mostrarAlerta("Éxito", "Proveedor eliminado correctamente");
            limpiarCamposProveedor();
            cargarProveedores();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void limpiarCamposProveedor() {
        txtNombreProv.clear();
        txtContactoProv.clear();
        txtTelefonoProv.clear();
        txtDireccionProv.clear();
        idProveedorSeleccionado = -1;
        if (tablaProveedores != null) tablaProveedores.getSelectionModel().clearSelection();
    }

    // --- ACCIONES DE PRODUCCIÓN ---
    @FXML
    private void registrarProduccion() {
        if (cbReceta.getValue() == null) {
            mostrarAlerta("Error", "Debe seleccionar una receta");
            return;
        }

        String sql = "INSERT INTO Produccion (fecha_inicio, fecha_fin, estado, observaciones) VALUES (?, ?, ?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, dpFechaInicio.getValue() != null ? Timestamp.valueOf(dpFechaInicio.getValue().atStartOfDay()) : null);
            ps.setTimestamp(2, dpFechaFin.getValue() != null ? Timestamp.valueOf(dpFechaFin.getValue().atStartOfDay()) : null);
            ps.setString(3, "Planificada");
            ps.setString(4, txtObservaciones.getText());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int idProduccion = rs.getInt(1);
                registrarProductoProduccion(idProduccion);
                registrarDisenoProduccion(idProduccion);
                registrarEmpleadoProduccion(idProduccion);
            }

            cargarProducciones();
            limpiarCamposProduccion();
            mostrarAlerta("Éxito", "Producción registrada correctamente");
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al registrar: " + e.getMessage());
        }
    }

    private void registrarProductoProduccion(int idProduccion) {
        String sql = "INSERT INTO Productos_produccion (cantidad_producida, fk_id_produccion, fk_id_producto) VALUES (?, ?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtCantidadProducida.getText()));
            ps.setInt(2, idProduccion);
            ps.setInt(3, cbReceta.getValue().getIdReceta());
            ps.executeUpdate();
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    private void registrarDisenoProduccion(int idProduccion) {
        if (cbDiseno.getValue() != null && txtCantidadDisenos != null && !txtCantidadDisenos.getText().isEmpty()) {
            String sql = "INSERT INTO Diseno_produccion (cantidad_disenos, fk_id_produccion, fk_id_diseno) VALUES (?, ?, ?)";
            try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, Integer.parseInt(txtCantidadDisenos.getText()));
                ps.setInt(2, idProduccion);
                ps.setInt(3, cbDiseno.getValue().getIdDiseno());
                ps.executeUpdate();
            } catch (SQLException | NumberFormatException e) {
                e.printStackTrace();
            }
        }
    }

    private void registrarEmpleadoProduccion(int idProduccion) {
        if (cbResponsable.getValue() != null) {
            String sql = "INSERT INTO Empleados_produccion (responsables, fk_id_produccion, fk_id_empleado) VALUES (?, ?, ?)";
            try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, "Responsable principal");
                ps.setInt(2, idProduccion);
                ps.setInt(3, cbResponsable.getValue().getIdEmpleado());
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void actualizarEstadoProduccion() {
        if (idProduccionSeleccionada == -1 || cbCambiarEstado.getValue() == null) {
            mostrarAlerta("Advertencia", "Seleccione una producción y un estado");
            return;
        }

        String sql = "UPDATE Produccion SET estado = ?, fecha_fin = ? WHERE id_produccion = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cbCambiarEstado.getValue());
            ps.setTimestamp(2, cbCambiarEstado.getValue().equals("Completado") ? Timestamp.valueOf(LocalDateTime.now()) : null);
            ps.setInt(3, idProduccionSeleccionada);
            ps.executeUpdate();

            cargarProducciones();
            mostrarAlerta("Éxito", "Estado actualizado correctamente");
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarProduccion() {
        if (idProduccionSeleccionada == -1) {
            mostrarAlerta("Advertencia", "Seleccione una producción para actualizar");
            return;
        }

        String sql = "UPDATE Produccion SET fecha_inicio=?, fecha_fin=?, observaciones=? WHERE id_produccion=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, dpFechaInicio.getValue() != null ? Timestamp.valueOf(dpFechaInicio.getValue().atStartOfDay()) : null);
            ps.setTimestamp(2, dpFechaFin.getValue() != null ? Timestamp.valueOf(dpFechaFin.getValue().atStartOfDay()) : null);
            ps.setString(3, txtObservaciones.getText());
            ps.setInt(4, idProduccionSeleccionada);
            ps.executeUpdate();

            cargarProducciones();
            mostrarAlerta("Éxito", "Producción actualizada correctamente");
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void borrarProduccion() {
        if (idProduccionSeleccionada == -1) {
            mostrarAlerta("Advertencia", "Seleccione una producción para eliminar");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar esta producción? Se eliminarán también sus detalles asociados.", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try (Connection con = getConnection()) {
                    String deleteProductos = "DELETE FROM Productos_produccion WHERE fk_id_produccion=?";
                    try (PreparedStatement ps = con.prepareStatement(deleteProductos)) {
                        ps.setInt(1, idProduccionSeleccionada);
                        ps.executeUpdate();
                    }

                    String deleteDisenos = "DELETE FROM Diseno_produccion WHERE fk_id_produccion=?";
                    try (PreparedStatement ps = con.prepareStatement(deleteDisenos)) {
                        ps.setInt(1, idProduccionSeleccionada);
                        ps.executeUpdate();
                    }

                    String deleteEmpleados = "DELETE FROM Empleados_produccion WHERE fk_id_produccion=?";
                    try (PreparedStatement ps = con.prepareStatement(deleteEmpleados)) {
                        ps.setInt(1, idProduccionSeleccionada);
                        ps.executeUpdate();
                    }

                    String deleteProd = "DELETE FROM Produccion WHERE id_produccion=?";
                    try (PreparedStatement ps = con.prepareStatement(deleteProd)) {
                        ps.setInt(1, idProduccionSeleccionada);
                        ps.executeUpdate();
                    }

                    cargarProducciones();
                    limpiarCamposProduccion();
                    mostrarAlerta("Éxito", "Producción eliminada correctamente");
                } catch (SQLException e) {
                    e.printStackTrace();
                    mostrarAlerta("Error", "Error al eliminar: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void limpiarCamposProduccion() {
        dpFechaInicio.setValue(null);
        dpFechaFin.setValue(null);
        txtObservaciones.clear();
        txtCantidadProducida.clear();
        txtCantidadDisenos.clear();
        if (cbReceta != null) cbReceta.getSelectionModel().clearSelection();
        if (cbDiseno != null) cbDiseno.getSelectionModel().clearSelection();
        if (cbResponsable != null) cbResponsable.getSelectionModel().clearSelection();
        idProduccionSeleccionada = -1;
        if (tablaProduccion != null) tablaProduccion.getSelectionModel().clearSelection();
    }

    // --- ACCIONES DE RECETAS ---
    @FXML
    private void guardarReceta() {
        mostrarAlerta("Info", "Función de guardar receta - Implementar según necesidades");
    }

    // --- ACCIONES DE DISEÑOS ---
    @FXML
    private void guardarDiseno() {
        mostrarAlerta("Info", "Función de guardar diseño - Implementar según necesidades");
    }

    // --- ACCIONES DE EMPLEADOS ---
    @FXML
    private void guardarEmpleado() {
        mostrarAlerta("Info", "Función de guardar empleado - Implementar según necesidades");
    }

    // --- CONTROL DE CALIDAD ---
    @FXML
    private void aprobarLote() {
        if (cbLoteSeleccionado == null || cbLoteSeleccionado.getValue() == null) {
            mostrarAlerta("Advertencia", "Seleccione un lote para aprobar");
            return;
        }
        mostrarAlerta("Éxito", "Lote aprobado correctamente");
    }

    @FXML
    private void rechazarLote() {
        if (cbLoteSeleccionado == null || cbLoteSeleccionado.getValue() == null) {
            mostrarAlerta("Advertencia", "Seleccione un lote para rechazar");
            return;
        }
        mostrarAlerta("Info", "Lote rechazado");
    }

    // --- NAVEGACIÓN ---
    private void resetVistas() {
        VBox[] panes = {paneRecepcion, paneProduccion, paneCalidad, paneInventario, paneProveedores, paneSeguimiento};
        for (VBox p : panes) {
            if(p != null) {
                p.setVisible(false);
                p.setManaged(false);
            }
        }
    }

    @FXML private void mostrarRecepcion() { resetVistas(); if(paneRecepcion != null) { paneRecepcion.setVisible(true); paneRecepcion.setManaged(true); cargarProducciones(); } }
    @FXML private void mostrarProveedores() { resetVistas(); if(paneProveedores != null) { paneProveedores.setVisible(true); paneProveedores.setManaged(true); cargarProveedores(); } }
    @FXML private void mostrarProduccion() { resetVistas(); if(paneProduccion != null) { paneProduccion.setVisible(true); paneProduccion.setManaged(true); cargarRecetas(); cargarDisenos(); cargarEmpleados(); } }
    @FXML private void mostrarSeguimiento() { resetVistas(); if(paneSeguimiento != null) { paneSeguimiento.setVisible(true); paneSeguimiento.setManaged(true); cargarProducciones(); } }
    @FXML private void mostrarCalidad() { resetVistas(); if(paneCalidad != null) { paneCalidad.setVisible(true); paneCalidad.setManaged(true); } }
    @FXML private void mostrarInventario() { resetVistas(); if(paneInventario != null) { paneInventario.setVisible(true); paneInventario.setManaged(true); cargarInventario(); } }

    @FXML
    private void irAMenuPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/pantallas/MenuPrincipal/MenuPrincipal.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) (paneRecepcion != null ? paneRecepcion.getScene().getWindow() : null);
            if (stage != null) {
                stage.setScene(new Scene(root));
                stage.show();
            }
        } catch (Exception e) {
            System.err.println("Error al volver al menú: " + e.getMessage());
        }
    }

    // --- UTILIDADES ---
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // --- CLASES MODELO ---
    public static class Produccion {
        private int idProduccion;
        private LocalDateTime fechaInicio, fechaFin;
        private String estado, observaciones;

        public Produccion(int id, LocalDateTime fi, LocalDateTime ff, String e, String o) {
            this.idProduccion = id;
            this.fechaInicio = fi;
            this.fechaFin = ff;
            this.estado = e;
            this.observaciones = o;
        }

        public int getIdProduccion() { return idProduccion; }
        public LocalDateTime getFechaInicio() { return fechaInicio; }
        public LocalDateTime getFechaFin() { return fechaFin; }
        public String getEstado() { return estado; }
        public String getObservaciones() { return observaciones; }
    }

    public static class ProductoProduccion {
        private int cantidadProducida;
        private String nombreProducto;

        public ProductoProduccion(int cp, String np) {
            this.cantidadProducida = cp;
            this.nombreProducto = np;
        }

        public int getCantidadProducida() { return cantidadProducida; }
        public String getNombreProducto() { return nombreProducto; }
    }

    public static class Receta {
        private int idReceta;
        private String nombre, instrucciones, digitalizada, activa;
        private int tiempoPreparacion, tiempoHorneado, temperatura;

        public Receta(int id, String n, int tp, int th, int temp, String i, String d, String a) {
            this.idReceta = id;
            this.nombre = n;
            this.tiempoPreparacion = tp;
            this.tiempoHorneado = th;
            this.temperatura = temp;
            this.instrucciones = i;
            this.digitalizada = d;
            this.activa = a;
        }

        public int getIdReceta() { return idReceta; }
        public String getNombre() { return nombre; }
        public int getTiempoPreparacion() { return tiempoPreparacion; }
        public int getTiempoHorneado() { return tiempoHorneado; }
        public int getTemperatura() { return temperatura; }
        public String getInstrucciones() { return instrucciones; }
        public String getDigitalizada() { return digitalizada; }
        public String getActiva() { return activa; }
        @Override public String toString() { return nombre; }
    }

    public static class Diseno {
        private int idDiseno;
        private String tipoDecoracion, descripcion;
        private int tiempoAdicional;
        private double costoAdicional;

        public Diseno(int id, String td, String d, int ta, double ca) {
            this.idDiseno = id;
            this.tipoDecoracion = td;
            this.descripcion = d;
            this.tiempoAdicional = ta;
            this.costoAdicional = ca;
        }

        public int getIdDiseno() { return idDiseno; }
        public String getTipoDecoracion() { return tipoDecoracion; }
        public String getDescripcion() { return descripcion; }
        public int getTiempoAdicional() { return tiempoAdicional; }
        public double getCostoAdicional() { return costoAdicional; }
        @Override public String toString() { return tipoDecoracion + " (+" + costoAdicional + ")"; }
    }

    public static class Empleado {
        private int idEmpleado;
        private String nombreCompleto, cedula, telefono, experienciaReposteria, disponibilidad, estado, areaTrabajo;
        private Date fechaContratacion;
        private double salario;

        public Empleado(int id, String nc, String c, String t, String er, String d, Date fc, String e, double s, String at) {
            this.idEmpleado = id;
            this.nombreCompleto = nc;
            this.cedula = c;
            this.telefono = t;
            this.experienciaReposteria = er;
            this.disponibilidad = d;
            this.fechaContratacion = fc;
            this.estado = e;
            this.salario = s;
            this.areaTrabajo = at;
        }

        public int getIdEmpleado() { return idEmpleado; }
        public String getNombreCompleto() { return nombreCompleto; }
        public String getCedula() { return cedula; }
        public String getTelefono() { return telefono; }
        public String getExperienciaReposteria() { return experienciaReposteria; }
        public String getDisponibilidad() { return disponibilidad; }
        public Date getFechaContratacion() { return fechaContratacion; }
        public String getEstado() { return estado; }
        public double getSalario() { return salario; }
        public String getAreaTrabajo() { return areaTrabajo; }
        @Override public String toString() { return nombreCompleto + " - " + areaTrabajo; }
    }

    public static class Proveedor {
        private int idProveedor;
        private String nombre, contacto, telefono, direccion;

        public Proveedor(int id, String n, String c, String t, String d) {
            this.idProveedor = id;
            this.nombre = n;
            this.contacto = c;
            this.telefono = t;
            this.direccion = d;
        }

        public int getIdProveedor() { return idProveedor; }
        public String getNombre() { return nombre; }
        public String getContacto() { return contacto; }
        public String getTelefono() { return telefono; }
        public String getDireccion() { return direccion; }
        @Override public String toString() { return nombre; }
    }

    public static class LoteProduccion {
        private int idProduccion;
        private String estado, producto;

        public LoteProduccion(int id, String e, String p) {
            this.idProduccion = id;
            this.estado = e;
            this.producto = p;
        }

        public int getIdProduccion() { return idProduccion; }
        public String getEstado() { return estado; }
        public String getProducto() { return producto; }
    }

    public static class InventarioProducto {
        private String producto, cantidad, ubicacion;

        public InventarioProducto(String p, String c, String u) {
            this.producto = p;
            this.cantidad = c;
            this.ubicacion = u;
        }

        public String getProducto() { return producto; }
        public String getCantidad() { return cantidad; }
        public String getUbicacion() { return ubicacion; }
    }

    public static class DetallePlanificacion {
        private int cantidadPedido;
        private String recetaNombre;

        public DetallePlanificacion(int cp, String rn) {
            this.cantidadPedido = cp;
            this.recetaNombre = rn;
        }

        public int getCantidadPedido() { return cantidadPedido; }
        public String getRecetaNombre() { return recetaNombre; }
    }

    public static class DisenoColaborador {
        private int cantidadDisenos;
        private String tipoDecoracion, descripcion;

        public DisenoColaborador(int cd, String td, String d) {
            this.cantidadDisenos = cd;
            this.tipoDecoracion = td;
            this.descripcion = d;
        }

        public int getCantidadDisenos() { return cantidadDisenos; }
        public String getTipoDecoracion() { return tipoDecoracion; }
        public String getDescripcion() { return descripcion; }
    }
}