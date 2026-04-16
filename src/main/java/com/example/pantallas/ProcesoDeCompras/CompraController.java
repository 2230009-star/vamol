package com.example.pantallas.ProcesoDeCompras;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

public class CompraController {

    @FXML private VBox paneNuevaOrden, paneRecepcion, paneHistorial;
    @FXML private ComboBox<String> cbSuplidor, cbInsumo, cbOrdenesPendientes, cbNuevoEstado, cbMetodoPago;
    @FXML private TextField txtCantidad, txtPrecio, txtNoDocumento, txtCantidadRecibida, txtMontoFactura, txtDescuento;
    @FXML private DatePicker dpFechaEntrega, dpFechaCompra;
    @FXML private TextArea txtNotasRecepcion;
    @FXML private TableView<Compra> tablaOrdenesPendientes, tablaHistorial;
    @FXML private TableView<DetalleCompra> tablaDetalleCompra;

    private int idCompraSeleccionada = -1;

    // Configuración DB
    private final String URL = "jdbc:sqlserver://localhost:1433;databaseName=Reposteria;encrypt=true;trustServerCertificate=true;";
    private final String USER = "AnelizCx";
    private final String PASS = "12345678";

    @FXML
    public void initialize() {
        configurarTablas();
        cargarCombos();
        cargarDatosDesdeSQL();
    }

    private void resetVistas() {
        paneNuevaOrden.setVisible(false);
        paneNuevaOrden.setManaged(false);
        paneRecepcion.setVisible(false);
        paneRecepcion.setManaged(false);
        paneHistorial.setVisible(false);
        paneHistorial.setManaged(false);
    }

    @FXML private void mostrarNuevaOrden() {
        resetVistas();
        paneNuevaOrden.setVisible(true);
        paneNuevaOrden.setManaged(true);
        limpiarDatosOrden();
    }

    @FXML private void mostrarRecepcion() {
        resetVistas();
        paneRecepcion.setVisible(true);
        paneRecepcion.setManaged(true);
        cargarOrdenesPendientes();
    }

    @FXML private void mostrarHistorial() {
        resetVistas();
        paneHistorial.setVisible(true);
        paneHistorial.setManaged(true);
        cargarHistorialCompleto();
    }

    // --- NAVEGACIÓN ---
    @FXML
    private void irAMenuPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/pantallas/MenuPrincipal/MenuPrincipal.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) paneNuevaOrden.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error de Navegación", "No se pudo cargar el Menú Principal.");
        }
    }

    // ==================== GENERAR NUEVA COMPRA ====================
    @FXML
    private void generarOrden() {
        // Validaciones
        if (cbSuplidor.getValue() == null) {
            mostrarAlerta("Campo requerido", "Seleccione un proveedor/suplidor.");
            return;
        }
        if (cbInsumo.getValue() == null) {
            mostrarAlerta("Campo requerido", "Seleccione un insumo/producto.");
            return;
        }
        if (txtCantidad.getText().isEmpty()) {
            mostrarAlerta("Campo requerido", "Ingrese la cantidad.");
            return;
        }
        if (txtMontoFactura.getText().isEmpty()) {
            mostrarAlerta("Campo requerido", "Ingrese el monto de la factura.");
            return;
        }

        Connection con = null;
        PreparedStatement psCompra = null;
        PreparedStatement psDetalle = null;
        ResultSet generatedKeys = null;

        try {
            con = DriverManager.getConnection(URL, USER, PASS);
            con.setAutoCommit(false); // Iniciar transacción

            // 1. Insertar en tabla Compra
            String sqlCompra = "INSERT INTO dbo.Compra (fecha_compra, total, estado, metodo_pago, monto_factura) " +
                    "VALUES (?, ?, ?, ?, ?)";
            psCompra = con.prepareStatement(sqlCompra, Statement.RETURN_GENERATED_KEYS);

            LocalDate fechaCompra = dpFechaCompra.getValue() != null ? dpFechaCompra.getValue() : LocalDate.now();
            double totalCompra = Double.parseDouble(txtMontoFactura.getText());
            String metodoPago = cbMetodoPago.getValue() != null ? cbMetodoPago.getValue() : "Efectivo";

            psCompra.setDate(1, Date.valueOf(fechaCompra));
            psCompra.setDouble(2, totalCompra);
            psCompra.setString(3, "Pendiente");  // Estado inicial
            psCompra.setString(4, metodoPago);
            psCompra.setDouble(5, totalCompra);

            psCompra.executeUpdate();

            // Obtener el ID de la compra generada
            generatedKeys = psCompra.getGeneratedKeys();
            int idCompra = -1;
            if (generatedKeys.next()) {
                idCompra = generatedKeys.getInt(1);
            }

            if (idCompra == -1) {
                throw new SQLException("No se pudo obtener el ID de la compra");
            }

            // 2. Insertar en Detalle_compra
            // Obtener ID del proveedor seleccionado (por ahora lo obtenemos del nombre)
            int idProveedor = obtenerIdProveedorPorNombre(cbSuplidor.getValue());

            double cantidad = Double.parseDouble(txtCantidad.getText());
            int descuento = txtDescuento.getText().isEmpty() ? 0 : Integer.parseInt(txtDescuento.getText());

            String sqlDetalle = "INSERT INTO dbo.Detalle_compra (producto_solicitado, cantidad, descuento, fk_id_proveedor, fk_id_compra) " +
                    "VALUES (?, ?, ?, ?, ?)";
            psDetalle = con.prepareStatement(sqlDetalle);
            psDetalle.setString(1, cbInsumo.getValue());
            psDetalle.setDouble(2, cantidad);
            psDetalle.setInt(3, descuento);
            psDetalle.setInt(4, idProveedor);
            psDetalle.setInt(5, idCompra);
            psDetalle.executeUpdate();

            con.commit(); // Confirmar transacción

            cargarDatosDesdeSQL();
            limpiarDatosOrden();
            mostrarAlerta("Éxito", "Orden de compra generada correctamente. ID: " + idCompra);

        } catch (Exception e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo generar la orden: " + e.getMessage());
        } finally {
            try {
                if (generatedKeys != null) generatedKeys.close();
                if (psDetalle != null) psDetalle.close();
                if (psCompra != null) psCompra.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ==================== RECEPCIÓN DE MERCANCÍA ====================
    @FXML
    private void confirmarRecepcion() {
        String seleccion = cbOrdenesPendientes.getValue();
        if (seleccion == null) {
            mostrarAlerta("Selección requerida", "Debe seleccionar una orden pendiente.");
            return;
        }

        int idCompra = Integer.parseInt(seleccion.split(" - ")[0]);

        if (txtCantidadRecibida.getText().isEmpty()) {
            mostrarAlerta("Campo requerido", "Ingrese la cantidad real recibida.");
            return;
        }

        Connection con = null;
        try {
            con = DriverManager.getConnection(URL, USER, PASS);
            con.setAutoCommit(false);

            // 1. Actualizar estado de la compra
            String sqlUpdateCompra = "UPDATE dbo.Compra SET estado = 'Recibido' WHERE id_compra = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlUpdateCompra)) {
                ps.setInt(1, idCompra);
                ps.executeUpdate();
            }

            // 2. Obtener el producto y cantidad del detalle
            String sqlGetDetalle = "SELECT producto_solicitado, cantidad FROM dbo.Detalle_compra WHERE fk_id_compra = ?";
            String producto = "";
            double cantidadRecibida = Double.parseDouble(txtCantidadRecibida.getText());

            try (PreparedStatement ps = con.prepareStatement(sqlGetDetalle)) {
                ps.setInt(1, idCompra);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    producto = rs.getString("producto_solicitado");
                }
            }

            // 3. Actualizar stock en Ingrediente
            String sqlUpdateStock = "UPDATE dbo.Ingrediente SET cantidad_actual = cantidad_actual + ? WHERE nombre = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlUpdateStock)) {
                ps.setDouble(1, cantidadRecibida);
                ps.setString(2, producto);
                ps.executeUpdate();
            }

            con.commit();
            cargarDatosDesdeSQL();
            limpiarCamposRecepcion();
            mostrarAlerta("Almacén", "Mercancía ingresada al sistema correctamente.");

        } catch (Exception e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo registrar la recepción: " + e.getMessage());
        } finally {
            try {
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ==================== ACTUALIZAR ESTADO ====================
    @FXML
    private void actualizarEstadoMasivo() {
        Compra seleccionada = tablaHistorial.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selección requerida", "Seleccione una compra para actualizar.");
            return;
        }
        if (cbNuevoEstado.getValue() == null) {
            mostrarAlerta("Selección requerida", "Seleccione un nuevo estado.");
            return;
        }

        String sql = "UPDATE dbo.Compra SET estado = ? WHERE id_compra = ?";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cbNuevoEstado.getValue());
            ps.setInt(2, seleccionada.getIdCompra());
            ps.executeUpdate();
            cargarHistorialCompleto();
            mostrarAlerta("Actualizado", "Estado actualizado correctamente.");
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo actualizar: " + e.getMessage());
        }
    }

    // ==================== BORRAR REGISTRO ====================
    @FXML
    private void borrarRegistroHistorial() {
        Compra seleccionada = tablaHistorial.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selección requerida", "Seleccione una compra para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Está seguro de eliminar esta compra? Se eliminarán también sus detalles.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        Connection con = null;
        try {
            con = DriverManager.getConnection(URL, USER, PASS);
            con.setAutoCommit(false);

            // Primero eliminar detalles
            String sqlDetalle = "DELETE FROM dbo.Detalle_compra WHERE fk_id_compra = ?";
            try (PreparedStatement psDetalle = con.prepareStatement(sqlDetalle)) {
                psDetalle.setInt(1, seleccionada.getIdCompra());
                psDetalle.executeUpdate();
            }

            // Luego eliminar compra
            String sqlCompra = "DELETE FROM dbo.Compra WHERE id_compra = ?";
            try (PreparedStatement psCompra = con.prepareStatement(sqlCompra)) {
                psCompra.setInt(1, seleccionada.getIdCompra());
                psCompra.executeUpdate();
            }

            con.commit();
            cargarHistorialCompleto();
            cargarOrdenesPendientes();
            mostrarAlerta("Eliminado", "Registro borrado correctamente.");
        } catch (Exception e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo eliminar: " + e.getMessage());
        } finally {
            try {
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ==================== VER DETALLE DE COMPRA ====================
    @FXML
    private void verDetalleCompra() {
        Compra seleccionada = tablaHistorial.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selección requerida", "Seleccione una compra para ver su detalle.");
            return;
        }

        cargarDetalleCompra(seleccionada.getIdCompra());
    }

    private void cargarDetalleCompra(int idCompra) {
        ObservableList<DetalleCompra> listaDetalles = FXCollections.observableArrayList();

        String sql = "SELECT dc.*, p.nombre as proveedor_nombre " +
                "FROM dbo.Detalle_compra dc " +
                "LEFT JOIN dbo.Proveedor p ON dc.fk_id_proveedor = p.id_proveedor " +
                "WHERE dc.fk_id_compra = ?";

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCompra);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                DetalleCompra detalle = new DetalleCompra(
                        rs.getString("producto_solicitado"),
                        rs.getDouble("cantidad"),
                        rs.getInt("descuento"),
                        rs.getInt("fk_id_proveedor"),
                        rs.getString("proveedor_nombre"),
                        rs.getInt("fk_id_compra")
                );
                listaDetalles.add(detalle);
            }

            if (tablaDetalleCompra != null) {
                tablaDetalleCompra.setItems(listaDetalles);
            }

            if (!listaDetalles.isEmpty()) {
                mostrarAlerta("Detalle de Compra", "La compra tiene " + listaDetalles.size() + " producto(s).");
            } else {
                mostrarAlerta("Detalle de Compra", "No se encontraron detalles para esta compra.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo cargar el detalle: " + e.getMessage());
        }
    }

    // ==================== CARGA DE DATOS ====================
    private void cargarDatosDesdeSQL() {
        cargarHistorialCompleto();
        cargarOrdenesPendientes();
    }

    private void cargarHistorialCompleto() {
        ObservableList<Compra> listaCompras = FXCollections.observableArrayList();
        String query = "SELECT * FROM dbo.Compra ORDER BY id_compra DESC";

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                Compra compra = new Compra(
                        rs.getInt("id_compra"),
                        rs.getDate("fecha_compra") != null ? rs.getDate("fecha_compra").toLocalDate() : null,
                        rs.getDouble("total"),
                        rs.getString("estado"),
                        rs.getString("metodo_pago"),
                        rs.getDouble("monto_factura")
                );
                listaCompras.add(compra);
            }
            tablaHistorial.setItems(listaCompras);

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error DB", "No se pudo cargar el historial: " + e.getMessage());
        }
    }

    private void cargarOrdenesPendientes() {
        ObservableList<Compra> listaPendientes = FXCollections.observableArrayList();
        ObservableList<String> pendientesParaCombo = FXCollections.observableArrayList();

        String query = "SELECT * FROM dbo.Compra WHERE estado = 'Pendiente' ORDER BY id_compra DESC";

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                Compra compra = new Compra(
                        rs.getInt("id_compra"),
                        rs.getDate("fecha_compra") != null ? rs.getDate("fecha_compra").toLocalDate() : null,
                        rs.getDouble("total"),
                        rs.getString("estado"),
                        rs.getString("metodo_pago"),
                        rs.getDouble("monto_factura")
                );
                listaPendientes.add(compra);
                pendientesParaCombo.add(compra.getIdCompra() + " - RD$" + compra.getMontoFactura());
            }
            tablaOrdenesPendientes.setItems(listaPendientes);
            cbOrdenesPendientes.setItems(pendientesParaCombo);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== MÉTODOS AUXILIARES ====================
    private int obtenerIdProveedorPorNombre(String nombreProveedor) {
        // Primero intentar obtener de la tabla Proveedor
        String sql = "SELECT id_proveedor FROM dbo.Proveedor WHERE nombre = ?";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreProveedor);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_proveedor");
            }
        } catch (SQLException e) {
            // Si no existe la tabla Proveedor, retornar un valor por defecto
            System.out.println("Tabla Proveedor no encontrada, usando ID por defecto");
        }

        // Retornar un ID temporal (deberías tener una tabla Proveedor)
        return 1;
    }

    // ==================== CONFIGURACIÓN DE TABLAS ====================
    private void configurarTablas() {
        // Configurar tabla historial
        TableColumn<Compra, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idCompra"));

        TableColumn<Compra, LocalDate> colFecha = new TableColumn<>("Fecha Compra");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaCompra"));

        TableColumn<Compra, Double> colTotal = new TableColumn<>("Total RD$");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        TableColumn<Compra, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        TableColumn<Compra, String> colMetodo = new TableColumn<>("Método Pago");
        colMetodo.setCellValueFactory(new PropertyValueFactory<>("metodoPago"));

        TableColumn<Compra, Double> colFactura = new TableColumn<>("Monto Factura");
        colFactura.setCellValueFactory(new PropertyValueFactory<>("montoFactura"));

        tablaHistorial.getColumns().setAll(colId, colFecha, colTotal, colEstado, colMetodo, colFactura);
        tablaOrdenesPendientes.getColumns().setAll(colId, colFecha, colTotal, colEstado, colMetodo, colFactura);

        // Configurar tabla detalle si existe
        if (tablaDetalleCompra != null) {
            TableColumn<DetalleCompra, String> colProducto = new TableColumn<>("Producto");
            colProducto.setCellValueFactory(new PropertyValueFactory<>("productoSolicitado"));

            TableColumn<DetalleCompra, Double> colCantidad = new TableColumn<>("Cantidad");
            colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));

            TableColumn<DetalleCompra, Integer> colDescuento = new TableColumn<>("Descuento %");
            colDescuento.setCellValueFactory(new PropertyValueFactory<>("descuento"));

            TableColumn<DetalleCompra, String> colProveedor = new TableColumn<>("Proveedor");
            colProveedor.setCellValueFactory(new PropertyValueFactory<>("proveedorNombre"));

            tablaDetalleCompra.getColumns().setAll(colProducto, colCantidad, colDescuento, colProveedor);
        }
    }

    // ==================== CARGAR COMBOS ====================
    private void cargarCombos() {
        // Proveedores/Suplidores
        ObservableList<String> proveedores = FXCollections.observableArrayList();

        // Intentar cargar desde tabla Proveedor
        String sqlProveedores = "SELECT nombre FROM dbo.Proveedor ORDER BY nombre";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sqlProveedores)) {
            while (rs.next()) {
                proveedores.add(rs.getString("nombre"));
            }
        } catch (SQLException e) {
            // Fallback si no existe tabla Proveedor
            proveedores.addAll(
                    "Distribuidora La Rosa",
                    "Suministros El Diamante",
                    "Empaques Cibao",
                    "Proveedora Caribeña SRL",
                    "Proveedor Genérico"
            );
        }
        cbSuplidor.setItems(proveedores);

        // Insumos/Productos desde tabla Ingrediente
        ObservableList<String> ingredientes = FXCollections.observableArrayList();
        String sqlIngredientes = "SELECT nombre FROM dbo.Ingrediente ORDER BY nombre";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sqlIngredientes)) {
            while (rs.next()) {
                ingredientes.add(rs.getString("nombre"));
            }
        } catch (SQLException e) {
            // Fallback
            ingredientes.addAll("Harina de trigo", "Azúcar Blanca", "Azúcar Morena", "Chocolate", "Huevos");
        }
        cbInsumo.setItems(ingredientes);

        // Estados
        cbNuevoEstado.setItems(FXCollections.observableArrayList(
                "Pendiente",
                "Recibido",
                "Cancelado",
                "En Tránsito",
                "Completado"
        ));

        // Métodos de pago
        cbMetodoPago.setItems(FXCollections.observableArrayList(
                "Efectivo",
                "Transferencia",
                "Cheque",
                "Tarjeta Crédito",
                "Crédito Proveedor"
        ));
    }

    // ==================== UTILIDADES ====================
    @FXML
    private void limpiarDatosOrden() {
        txtCantidad.clear();
        txtPrecio.clear();
        txtMontoFactura.clear();
        txtDescuento.clear();
        cbSuplidor.getSelectionModel().clearSelection();
        cbInsumo.getSelectionModel().clearSelection();
        cbMetodoPago.getSelectionModel().clearSelection();
        dpFechaCompra.setValue(LocalDate.now());
    }

    private void limpiarCamposRecepcion() {
        txtNoDocumento.clear();
        txtCantidadRecibida.clear();
        txtNotasRecepcion.clear();
        cbOrdenesPendientes.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // ==================== CLASES MODELO ====================

    public static class Compra {
        private int idCompra;
        private LocalDate fechaCompra;
        private double total;
        private String estado;
        private String metodoPago;
        private double montoFactura;

        public Compra(int idCompra, LocalDate fechaCompra, double total, String estado, String metodoPago, double montoFactura) {
            this.idCompra = idCompra;
            this.fechaCompra = fechaCompra;
            this.total = total;
            this.estado = estado;
            this.metodoPago = metodoPago;
            this.montoFactura = montoFactura;
        }

        public int getIdCompra() { return idCompra; }
        public LocalDate getFechaCompra() { return fechaCompra; }
        public double getTotal() { return total; }
        public String getEstado() { return estado; }
        public String getMetodoPago() { return metodoPago; }
        public double getMontoFactura() { return montoFactura; }
    }

    public static class DetalleCompra {
        private String productoSolicitado;
        private double cantidad;
        private int descuento;
        private int fkIdProveedor;
        private String proveedorNombre;
        private int fkIdCompra;

        public DetalleCompra(String productoSolicitado, double cantidad, int descuento, int fkIdProveedor, String proveedorNombre, int fkIdCompra) {
            this.productoSolicitado = productoSolicitado;
            this.cantidad = cantidad;
            this.descuento = descuento;
            this.fkIdProveedor = fkIdProveedor;
            this.proveedorNombre = proveedorNombre;
            this.fkIdCompra = fkIdCompra;
        }

        public String getProductoSolicitado() { return productoSolicitado; }
        public double getCantidad() { return cantidad; }
        public int getDescuento() { return descuento; }
        public int getFkIdProveedor() { return fkIdProveedor; }
        public String getProveedorNombre() { return proveedorNombre; }
        public int getFkIdCompra() { return fkIdCompra; }
    }
}