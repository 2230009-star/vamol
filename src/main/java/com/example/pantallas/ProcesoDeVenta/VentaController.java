package com.example.pantallas.ProcesoDeVenta;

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
import java.util.HashMap;
import java.util.Map;

public class VentaController {

    @FXML private HBox rootPane;
    @FXML private VBox viewVentas, viewEnvios, viewCobro, viewEmpleados, viewPagos;
    @FXML private Button btnEditar, btnAñadir;
    @FXML private TableView<ItemProducto> tablaVentas;
    @FXML private TableView<Pedido> tablaEnvios;
    @FXML private TableView<Empleado> tablaEmpleados;
    @FXML private TableView<Pago> tablaPagos;

    @FXML private TextField txtCantidad, txtPrecioUnitario, txtImporteTotal, txtEfectivoRecibido;
    @FXML private TextField txtNombreEmpleado, txtCedulaEmpleado, txtTelefonoEmpleado, txtExperienciaEmpleado;
    @FXML private TextField txtDisponibilidadEmpleado, txtSalarioEmpleado, txtAreaTrabajoEmpleado;
    @FXML private TextField txtMontoPago, txtReferenciaPago, txtRecibidoPorPago;
    @FXML private TextField txtAdelanto, txtObservaciones, txtDescuento;
    @FXML private Label lblTotal, lblMontoCobro, lblDevuelta, lblSaldoRestante;

    @FXML private ComboBox<Producto> cbProducto;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<String> comboMetodoPago, cbCambiarEstado, cbTipoPago, cbMetodoContacto;
    @FXML private ComboBox<Empleado> cbEmpleado;
    @FXML private DatePicker dpFechaPedido, dpFechaEntrega, dpFechaPago;

    private final ObservableList<ItemProducto> listaVenta = FXCollections.observableArrayList();
    private final ObservableList<Pedido> listaPedidos = FXCollections.observableArrayList();
    private final ObservableList<Empleado> listaEmpleados = FXCollections.observableArrayList();
    private final ObservableList<Pago> listaPagos = FXCollections.observableArrayList();
    private final Map<Integer, Producto> productosMap = new HashMap<>();

    private int idPedidoActual = -1;
    private double totalVentaActual = 0;

    private final String URL = "jdbc:sqlserver://localhost:1433;databaseName=Reposteria;encrypt=true;trustServerCertificate=true;";
    private final String USER = "AnelizCx";
    private final String PASS = "12345678";

    @FXML
    public void initialize() {
        configurarTablas();
        cargarDatosDesdeDB();

        if (comboMetodoPago != null) {
            comboMetodoPago.setItems(FXCollections.observableArrayList("Efectivo", "Tarjeta", "Transferencia", "Cheque"));
        }

        if (cbTipoPago != null) {
            cbTipoPago.setItems(FXCollections.observableArrayList("Contado", "Crédito", "Anticipo"));
        }

        if (cbCambiarEstado != null) {
            cbCambiarEstado.setItems(FXCollections.observableArrayList("Pendiente", "En Preparación", "En Ruta", "Entregado", "Cancelado"));
        }

        if (cbMetodoContacto != null) {
            cbMetodoContacto.setItems(FXCollections.observableArrayList("Teléfono", "WhatsApp", "Instagram", "Facebook", "Presencial"));
        }

        tablaVentas.getSelectionModel().selectedItemProperty().addListener((obs, old, newSel) -> {
            if (newSel != null) {
                btnEditar.setVisible(true);
                btnEditar.setManaged(true);
                btnAñadir.setVisible(false);
                btnAñadir.setManaged(false);
                cbProducto.setValue(newSel.getProducto());
                txtCantidad.setText(String.valueOf(newSel.getCantidad()));
                txtPrecioUnitario.setText(String.valueOf(newSel.getPrecioUnitario()));
                txtDescuento.setText(String.valueOf(newSel.getDescuento()));
                calcularItem();
            } else {
                btnEditar.setVisible(false);
                btnEditar.setManaged(false);
                btnAñadir.setVisible(true);
                btnAñadir.setManaged(true);
            }
        });

        // Calcular saldo cuando cambia el adelanto
        txtAdelanto.textProperty().addListener((obs, old, newVal) -> calcularSaldo());
    }

    private void configurarTablas() {
        // Tabla de Ventas (Productos)
        TableColumn<ItemProducto, String> colP = new TableColumn<>("Producto");
        colP.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colP.setPrefWidth(200);

        TableColumn<ItemProducto, Integer> colC = new TableColumn<>("Cantidad");
        colC.setCellValueFactory(new PropertyValueFactory<>("cantidad"));

        TableColumn<ItemProducto, Double> colPr = new TableColumn<>("Precio Unit.");
        colPr.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));

        TableColumn<ItemProducto, Double> colDesc = new TableColumn<>("Descuento");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("descuento"));

        TableColumn<ItemProducto, Double> colS = new TableColumn<>("Subtotal");
        colS.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        tablaVentas.getColumns().setAll(colP, colC, colPr, colDesc, colS);
        tablaVentas.setItems(listaVenta);

        // Tabla de Pedidos
        TableColumn<Pedido, Integer> colID = new TableColumn<>("ID Pedido");
        colID.setCellValueFactory(new PropertyValueFactory<>("idPedido"));

        TableColumn<Pedido, Date> colFechaPedido = new TableColumn<>("Fecha Pedido");
        colFechaPedido.setCellValueFactory(new PropertyValueFactory<>("fechaPedido"));

        TableColumn<Pedido, Date> colFechaEntrega = new TableColumn<>("Fecha Entrega");
        colFechaEntrega.setCellValueFactory(new PropertyValueFactory<>("fechaEntrega"));

        TableColumn<Pedido, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        TableColumn<Pedido, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        TableColumn<Pedido, Double> colSaldo = new TableColumn<>("Saldo");
        colSaldo.setCellValueFactory(new PropertyValueFactory<>("saldo"));

        tablaEnvios.getColumns().setAll(colID, colFechaPedido, colFechaEntrega, colEstado, colTotal, colSaldo);
        tablaEnvios.setItems(listaPedidos);

        // Tabla de Empleados
        if (tablaEmpleados != null) {
            TableColumn<Empleado, Integer> colIdEmp = new TableColumn<>("ID");
            colIdEmp.setCellValueFactory(new PropertyValueFactory<>("idEmpleado"));

            TableColumn<Empleado, String> colNombreEmp = new TableColumn<>("Nombre");
            colNombreEmp.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));

            TableColumn<Empleado, String> colCedulaEmp = new TableColumn<>("Cédula");
            colCedulaEmp.setCellValueFactory(new PropertyValueFactory<>("cedula"));

            TableColumn<Empleado, String> colAreaEmp = new TableColumn<>("Área");
            colAreaEmp.setCellValueFactory(new PropertyValueFactory<>("areaTrabajo"));

            TableColumn<Empleado, String> colEstadoEmp = new TableColumn<>("Estado");
            colEstadoEmp.setCellValueFactory(new PropertyValueFactory<>("estado"));

            TableColumn<Empleado, Double> colSalarioEmp = new TableColumn<>("Salario");
            colSalarioEmp.setCellValueFactory(new PropertyValueFactory<>("salario"));

            tablaEmpleados.getColumns().setAll(colIdEmp, colNombreEmp, colCedulaEmp, colAreaEmp, colEstadoEmp, colSalarioEmp);
            tablaEmpleados.setItems(listaEmpleados);
        }

        // Tabla de Pagos
        if (tablaPagos != null) {
            TableColumn<Pago, Integer> colIdPago = new TableColumn<>("ID Pago");
            colIdPago.setCellValueFactory(new PropertyValueFactory<>("idPago"));

            TableColumn<Pago, String> colTipoPago = new TableColumn<>("Tipo");
            colTipoPago.setCellValueFactory(new PropertyValueFactory<>("tipoPago"));

            TableColumn<Pago, Double> colMontoPago = new TableColumn<>("Monto");
            colMontoPago.setCellValueFactory(new PropertyValueFactory<>("monto"));

            TableColumn<Pago, Date> colFechaPago = new TableColumn<>("Fecha");
            colFechaPago.setCellValueFactory(new PropertyValueFactory<>("fechaPago"));

            TableColumn<Pago, String> colMetodoPago = new TableColumn<>("Método");
            colMetodoPago.setCellValueFactory(new PropertyValueFactory<>("metodoPago"));

            tablaPagos.getColumns().setAll(colIdPago, colTipoPago, colMontoPago, colFechaPago, colMetodoPago);
            tablaPagos.setItems(listaPagos);
        }
    }

    @FXML
    private void volverAlMenu() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/example/pantallas/MenuPrincipal/MenuPrincipal.fxml"));
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo encontrar el MenuPrincipal.fxml");
            e.printStackTrace();
        }
    }

    @FXML private void mostrarVentas() { alternarVista(viewVentas); }
    @FXML private void mostrarEnvios() { alternarVista(viewEnvios); cargarPedidos(); }
    @FXML private void mostrarCobro() {
        lblMontoCobro.setText(String.format("RD$ %.2f", totalVentaActual));
        alternarVista(viewCobro);
    }
    @FXML private void mostrarEmpleados() { alternarVista(viewEmpleados); cargarEmpleados(); }
    @FXML private void mostrarPagos() { alternarVista(viewPagos); cargarPagos(); }

    private void alternarVista(VBox vista) {
        if (viewVentas != null) { viewVentas.setVisible(false); viewVentas.setManaged(false); }
        if (viewEnvios != null) { viewEnvios.setVisible(false); viewEnvios.setManaged(false); }
        if (viewCobro != null) { viewCobro.setVisible(false); viewCobro.setManaged(false); }
        if (viewEmpleados != null) { viewEmpleados.setVisible(false); viewEmpleados.setManaged(false); }
        if (viewPagos != null) { viewPagos.setVisible(false); viewPagos.setManaged(false); }
        if (vista != null) { vista.setVisible(true); vista.setManaged(true); }
    }

    @FXML
    private void cargarPrecioSugerido() {
        if (cbProducto.getValue() != null) {
            txtPrecioUnitario.setText(String.valueOf(cbProducto.getValue().getPrecioBase()));
            calcularItem();
        }
    }

    @FXML
    private void calcularItem() {
        try {
            double cant = Double.parseDouble(txtCantidad.getText().replace(",", "."));
            double precio = Double.parseDouble(txtPrecioUnitario.getText().replace(",", "."));
            double descuento = txtDescuento.getText().isEmpty() ? 0 : Double.parseDouble(txtDescuento.getText().replace(",", "."));
            double subtotal = (cant * precio) - descuento;
            txtImporteTotal.setText(String.format("%.2f", subtotal));
        } catch (Exception e) {
            txtImporteTotal.setText("0.00");
        }
    }

    @FXML
    private void calcularSaldo() {
        try {
            double total = totalVentaActual;
            double adelanto = txtAdelanto.getText().isEmpty() ? 0 : Double.parseDouble(txtAdelanto.getText());
            double saldo = total - adelanto;
            lblSaldoRestante.setText(String.format("Saldo Restante: RD$ %.2f", saldo));
        } catch (Exception e) {
            lblSaldoRestante.setText("Saldo Restante: RD$ 0.00");
        }
    }

    @FXML
    private void calcularDevuelta() {
        try {
            double total = totalVentaActual;
            double rec = Double.parseDouble(txtEfectivoRecibido.getText());
            if (rec >= total) {
                lblDevuelta.setText(String.format("Devuelta: RD$ %.2f", rec - total));
            } else {
                lblDevuelta.setText(String.format("Faltante: RD$ %.2f", total - rec));
            }
        } catch (Exception e) {
            lblDevuelta.setText("Devuelta: RD$ 0.00");
        }
    }

    @FXML
    private void añadirItem() {
        if (cbProducto.getValue() == null || txtCantidad.getText().isEmpty()) {
            mostrarAlerta("Advertencia", "Seleccione un producto y cantidad");
            return;
        }

        Producto producto = cbProducto.getValue();
        double cantidad = Double.parseDouble(txtCantidad.getText());
        double precioUnitario = Double.parseDouble(txtPrecioUnitario.getText());
        double descuento = txtDescuento.getText().isEmpty() ? 0 : Double.parseDouble(txtDescuento.getText());

        if (cantidad > producto.getStockActual()) {
            mostrarAlerta("Stock Insuficiente", "Solo hay " + producto.getStockActual() + " unidades disponibles");
            return;
        }

        listaVenta.add(new ItemProducto(producto, cantidad, precioUnitario, descuento));
        actualizarTotal();
        limpiarCampos();
    }

    @FXML
    private void editarItem() {
        ItemProducto sel = tablaVentas.getSelectionModel().getSelectedItem();
        if (sel != null) {
            sel.setCantidad(Double.parseDouble(txtCantidad.getText()));
            sel.setPrecioUnitario(Double.parseDouble(txtPrecioUnitario.getText()));
            sel.setDescuento(txtDescuento.getText().isEmpty() ? 0 : Double.parseDouble(txtDescuento.getText()));
            sel.setSubtotal((sel.getCantidad() * sel.getPrecioUnitario()) - sel.getDescuento());
            tablaVentas.refresh();
            actualizarTotal();
            limpiarCampos();
            btnEditar.setVisible(false);
            btnAñadir.setVisible(true);
        }
    }

    @FXML
    private void eliminarItem() {
        ItemProducto sel = tablaVentas.getSelectionModel().getSelectedItem();
        if (sel != null) {
            listaVenta.remove(sel);
            actualizarTotal();
            limpiarCampos();
        }
    }

    @FXML
    private void guardarEmpleado() {
        String sql = "INSERT INTO Empleado (nombre_completo, cedula, telefono, experiencia_reposteria, disponibilidad, fecha_contratacion, estado, salario, area_trabajo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtNombreEmpleado.getText());
            ps.setString(2, txtCedulaEmpleado.getText());
            ps.setString(3, txtTelefonoEmpleado.getText());
            ps.setString(4, txtExperienciaEmpleado.getText());
            ps.setString(5, txtDisponibilidadEmpleado.getText());
            ps.setDate(6, Date.valueOf(LocalDate.now()));
            ps.setString(7, "Activo");
            ps.setDouble(8, Double.parseDouble(txtSalarioEmpleado.getText()));
            ps.setString(9, txtAreaTrabajoEmpleado.getText());
            ps.executeUpdate();
            mostrarAlerta("Éxito", "Empleado registrado correctamente");
            limpiarCamposEmpleado();
            cargarEmpleados();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al guardar empleado: " + e.getMessage());
        }
    }

    @FXML
    private void limpiarCamposEmpleado() {
        txtNombreEmpleado.clear();
        txtCedulaEmpleado.clear();
        txtTelefonoEmpleado.clear();
        txtExperienciaEmpleado.clear();
        txtDisponibilidadEmpleado.clear();
        txtSalarioEmpleado.clear();
        txtAreaTrabajoEmpleado.clear();
        if (tablaEmpleados != null) tablaEmpleados.getSelectionModel().clearSelection();
    }

    @FXML
    private void actualizarEstadoPedido() {
        Pedido sel = tablaEnvios.getSelectionModel().getSelectedItem();
        String nuevoEstado = cbCambiarEstado.getValue();
        if (sel != null && nuevoEstado != null) {
            String sql = "UPDATE Pedido SET estado = ? WHERE id_pedido = ?";
            try (Connection con = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nuevoEstado);
                ps.setInt(2, sel.getIdPedido());
                ps.executeUpdate();
                cargarPedidos();
                mostrarAlerta("Éxito", "Estado actualizado a: " + nuevoEstado);
            } catch (Exception e) {
                e.printStackTrace();
                mostrarAlerta("Error", "Error al actualizar: " + e.getMessage());
            }
        }
    }

    @FXML
    private void registrarPago() {
        if (idPedidoActual == -1) {
            mostrarAlerta("Advertencia", "No hay una venta activa para registrar pago");
            return;
        }

        String sql = "INSERT INTO Pago (tipo_pago, monto, fecha_pago, metodo_pago, referencia, recibido_por, fk_id_pedido) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cbTipoPago.getValue());
            ps.setDouble(2, Double.parseDouble(txtMontoPago.getText()));
            ps.setDate(3, dpFechaPago.getValue() != null ? Date.valueOf(dpFechaPago.getValue()) : Date.valueOf(LocalDate.now()));
            ps.setString(4, comboMetodoPago.getValue());
            ps.setString(5, txtReferenciaPago.getText());
            ps.setString(6, txtRecibidoPorPago.getText());
            ps.setInt(7, idPedidoActual);
            ps.executeUpdate();

            actualizarSaldoPedido();

            mostrarAlerta("Éxito", "Pago registrado correctamente");
            limpiarCamposPago();
            cargarPagos();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al registrar pago: " + e.getMessage());
        }
    }

    private void actualizarSaldoPedido() {
        String sql = "UPDATE Pedido SET saldo = total - (SELECT ISNULL(SUM(monto), 0) FROM Pago WHERE fk_id_pedido = ?) WHERE id_pedido = ?";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedidoActual);
            ps.setInt(2, idPedidoActual);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void limpiarCamposPago() {
        cbTipoPago.setValue(null);
        txtMontoPago.clear();
        dpFechaPago.setValue(null);
        comboMetodoPago.setValue(null);
        txtReferenciaPago.clear();
        txtRecibidoPorPago.clear();
    }

    @FXML
    private void finalizarVenta() {
        if (cbCliente.getValue() == null || listaVenta.isEmpty()) {
            mostrarAlerta("Advertencia", "Seleccione un cliente y agregue productos");
            return;
        }

        Cliente cliente = cbCliente.getValue();
        totalVentaActual = Double.parseDouble(lblTotal.getText().replace("RD$ ", "").replace(",", ""));
        double adelanto = txtAdelanto.getText().isEmpty() ? 0 : Double.parseDouble(txtAdelanto.getText());
        double saldo = totalVentaActual - adelanto;

        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            // Insertar pedido
            String sqlPedido = "INSERT INTO Pedido (fecha_pedido, fecha_entrega, estado, total, adelanto, saldo, metodo_contacto, observaciones) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, dpFechaPedido.getValue() != null ? Date.valueOf(dpFechaPedido.getValue()) : Date.valueOf(LocalDate.now()));
                ps.setDate(2, dpFechaEntrega.getValue() != null ? Date.valueOf(dpFechaEntrega.getValue()) : null);
                ps.setString(3, "Pendiente");
                ps.setDouble(4, totalVentaActual);
                ps.setDouble(5, adelanto);
                ps.setDouble(6, saldo);
                ps.setString(7, cbMetodoContacto.getValue());
                ps.setString(8, txtObservaciones.getText());
                ps.executeUpdate();

                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    idPedidoActual = rs.getInt(1);
                }
            }

            // Insertar detalles del pedido
            for (ItemProducto item : listaVenta) {
                String sqlDetalle = "INSERT INTO Detalle_pedido (producto_solicitado, cantidad, descuento, fk_id_cliente, fk_id_pedido) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sqlDetalle)) {
                    ps.setString(1, item.getProducto().getTipoProducto());
                    ps.setInt(2, (int) item.getCantidad());
                    ps.setDouble(3, item.getDescuento());
                    ps.setInt(4, Integer.parseInt(cliente.getIdCliente()));
                    ps.setInt(5, idPedidoActual);
                    ps.executeUpdate();
                }

                // Actualizar stock del producto
                String sqlUpdateStock = "UPDATE Producto SET stock_actual = stock_actual - ? WHERE id_producto = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlUpdateStock)) {
                    ps.setInt(1, (int) item.getCantidad());
                    ps.setInt(2, item.getProducto().getIdProducto());
                    ps.executeUpdate();
                }
            }

            // Si hay adelanto, registrar el pago
            if (adelanto > 0) {
                String sqlPago = "INSERT INTO Pago (tipo_pago, monto, fecha_pago, metodo_pago, referencia, recibido_por, fk_id_pedido) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sqlPago)) {
                    ps.setString(1, "Anticipo");
                    ps.setDouble(2, adelanto);
                    ps.setDate(3, Date.valueOf(LocalDate.now()));
                    ps.setString(4, "Efectivo");
                    ps.setString(5, "Anticipo inicial");
                    ps.setString(6, "Cajero");
                    ps.setInt(7, idPedidoActual);
                    ps.executeUpdate();
                }
            }

            listaVenta.clear();
            actualizarTotal();
            cargarPedidos();
            mostrarVentas();
            mostrarAlerta("Venta Exitosa", "Pedido #" + idPedidoActual + " registrado correctamente");
            limpiarCamposVenta();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al finalizar venta: " + e.getMessage());
        }
    }

    @FXML
    private void limpiarCamposVenta() {
        cbCliente.setValue(null);
        cbProducto.setValue(null);
        txtCantidad.clear();
        txtPrecioUnitario.clear();
        txtDescuento.clear();
        txtImporteTotal.setText("0.00");
        txtAdelanto.clear();
        txtObservaciones.clear();
        dpFechaPedido.setValue(null);
        dpFechaEntrega.setValue(null);
        cbMetodoContacto.setValue(null);
        listaVenta.clear();
        actualizarTotal();
    }

    @FXML
    private void procesarCobro() {
        if (idPedidoActual == -1) {
            mostrarAlerta("Advertencia", "No hay una venta activa");
            return;
        }

        double montoRecibido = Double.parseDouble(txtEfectivoRecibido.getText());
        if (montoRecibido < totalVentaActual) {
            mostrarAlerta("Advertencia", "El monto recibido es menor al total");
            return;
        }

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement("INSERT INTO Pago (tipo_pago, monto, fecha_pago, metodo_pago, referencia, recibido_por, fk_id_pedido) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, "Contado");
            ps.setDouble(2, totalVentaActual);
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.setString(4, comboMetodoPago.getValue());
            ps.setString(5, "Pago en tienda");
            ps.setString(6, "Cajero");
            ps.setInt(7, idPedidoActual);
            ps.executeUpdate();

            String sqlUpdate = "UPDATE Pedido SET estado = 'Pagado', saldo = 0 WHERE id_pedido = ?";
            try (PreparedStatement psUpdate = con.prepareStatement(sqlUpdate)) {
                psUpdate.setInt(1, idPedidoActual);
                psUpdate.executeUpdate();
            }

            mostrarAlerta("Éxito", "Pago procesado correctamente. Devuelta: RD$ " + (montoRecibido - totalVentaActual));
            idPedidoActual = -1;
            totalVentaActual = 0;
            mostrarVentas();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al procesar pago: " + e.getMessage());
        }
    }

    // --- CARGA DE DATOS ---
    private void cargarDatosDesdeDB() {
        cargarProductos();
        cargarClientes();
        cargarPedidos();
        cargarEmpleados();
        cargarPagos();
    }

    private void cargarProductos() {
        String sql = "SELECT * FROM Producto WHERE activo = 'SI'";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            cbProducto.getItems().clear();
            productosMap.clear();
            while (rs.next()) {
                Producto p = new Producto(
                        rs.getInt("id_producto"),
                        rs.getString("tipo_producto"),
                        rs.getDouble("peso_libras"),
                        rs.getDouble("precio_base"),
                        rs.getInt("tiempo_preparacion"),
                        rs.getString("activo"),
                        rs.getInt("stock_minimo"),
                        rs.getInt("stock_actual"),
                        rs.getInt("stock_maximo")
                );
                productosMap.put(p.getIdProducto(), p);
                cbProducto.getItems().add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarClientes() {
        String sql = "SELECT id_cliente, nombre, apellido, telefono, rnc_cedula FROM Cliente";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            cbCliente.getItems().clear();
            while (rs.next()) {
                Cliente c = new Cliente(
                        rs.getString("id_cliente"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getDate("telefono"),
                        rs.getString("rnc_cedula")
                );
                cbCliente.getItems().add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarPedidos() {
        String sql = "SELECT * FROM Pedido ORDER BY id_pedido DESC";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            listaPedidos.clear();
            while (rs.next()) {
                listaPedidos.add(new Pedido(
                        rs.getInt("id_pedido"),
                        rs.getDate("fecha_pedido"),
                        rs.getDate("fecha_entrega"),
                        rs.getString("estado"),
                        rs.getDouble("total"),
                        rs.getDouble("adelanto"),
                        rs.getDouble("saldo"),
                        rs.getString("metodo_contacto"),
                        rs.getString("observaciones")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarEmpleados() {
        String sql = "SELECT * FROM Empleado WHERE estado = 'Activo'";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            listaEmpleados.clear();
            while (rs.next()) {
                listaEmpleados.add(new Empleado(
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
            if (cbEmpleado != null) cbEmpleado.setItems(listaEmpleados);
            if (tablaEmpleados != null) tablaEmpleados.setItems(listaEmpleados);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarPagos() {
        String sql = "SELECT * FROM Pago ORDER BY fecha_pago DESC";
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            listaPagos.clear();
            while (rs.next()) {
                listaPagos.add(new Pago(
                        rs.getInt("id_pago"),
                        rs.getString("tipo_pago"),
                        rs.getDouble("monto"),
                        rs.getDate("fecha_pago"),
                        rs.getString("metodo_pago"),
                        rs.getString("referencia"),
                        rs.getString("recibido_por"),
                        rs.getInt("fk_id_pedido")
                ));
            }
            if (tablaPagos != null) tablaPagos.setItems(listaPagos);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void actualizarTotal() {
        double total = listaVenta.stream().mapToDouble(ItemProducto::getSubtotal).sum();
        lblTotal.setText(String.format("RD$ %.2f", total));
        totalVentaActual = total;
    }

    @FXML
    private void limpiarCampos() {
        cbProducto.setValue(null);
        txtCantidad.clear();
        txtPrecioUnitario.clear();
        txtDescuento.clear();
        txtImporteTotal.setText("0.00");
        tablaVentas.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // --- CLASES MODELO ---

    public static class Producto {
        private int idProducto;
        private String tipoProducto;
        private double pesoLibras;
        private double precioBase;
        private int tiempoPreparacion;
        private String activo;
        private int stockMinimo;
        private int stockActual;
        private int stockMaximo;

        public Producto(int id, String tp, double pl, double pb, int tpPrep, String a, int sm, int sa, int smax) {
            this.idProducto = id;
            this.tipoProducto = tp;
            this.pesoLibras = pl;
            this.precioBase = pb;
            this.tiempoPreparacion = tpPrep;
            this.activo = a;
            this.stockMinimo = sm;
            this.stockActual = sa;
            this.stockMaximo = smax;
        }

        public int getIdProducto() { return idProducto; }
        public String getTipoProducto() { return tipoProducto; }
        public double getPesoLibras() { return pesoLibras; }
        public double getPrecioBase() { return precioBase; }
        public int getTiempoPreparacion() { return tiempoPreparacion; }
        public String getActivo() { return activo; }
        public int getStockMinimo() { return stockMinimo; }
        public int getStockActual() { return stockActual; }
        public int getStockMaximo() { return stockMaximo; }

        @Override
        public String toString() { return tipoProducto + " (Stock: " + stockActual + ")"; }
    }

    public static class ItemProducto {
        private Producto producto;
        private double cantidad;
        private double precioUnitario;
        private double descuento;
        private double subtotal;

        public ItemProducto(Producto p, double c, double pu, double d) {
            this.producto = p;
            this.cantidad = c;
            this.precioUnitario = pu;
            this.descuento = d;
            this.subtotal = (c * pu) - d;
        }

        public Producto getProducto() { return producto; }
        public String getNombreProducto() { return producto.getTipoProducto(); }
        public double getCantidad() { return cantidad; }
        public double getPrecioUnitario() { return precioUnitario; }
        public double getDescuento() { return descuento; }
        public double getSubtotal() { return subtotal; }
        public void setCantidad(double c) { this.cantidad = c; this.subtotal = (this.cantidad * this.precioUnitario) - this.descuento; }
        public void setPrecioUnitario(double pu) { this.precioUnitario = pu; this.subtotal = (this.cantidad * this.precioUnitario) - this.descuento; }
        public void setDescuento(double d) { this.descuento = d; this.subtotal = (this.cantidad * this.precioUnitario) - this.descuento; }
        public void setSubtotal(double s) { this.subtotal = s; }
    }

    public static class Pedido {
        private int idPedido;
        private Date fechaPedido, fechaEntrega;
        private String estado, metodoContacto, observaciones;
        private double total, adelanto, saldo;

        public Pedido(int id, Date fp, Date fe, String e, double t, double a, double s, String mc, String o) {
            this.idPedido = id;
            this.fechaPedido = fp;
            this.fechaEntrega = fe;
            this.estado = e;
            this.total = t;
            this.adelanto = a;
            this.saldo = s;
            this.metodoContacto = mc;
            this.observaciones = o;
        }

        public int getIdPedido() { return idPedido; }
        public Date getFechaPedido() { return fechaPedido; }
        public Date getFechaEntrega() { return fechaEntrega; }
        public String getEstado() { return estado; }
        public double getTotal() { return total; }
        public double getAdelanto() { return adelanto; }
        public double getSaldo() { return saldo; }
        public String getMetodoContacto() { return metodoContacto; }
        public String getObservaciones() { return observaciones; }
    }

    public static class Cliente {
        private String idCliente;
        private String nombre, apellido;
        private Date telefono;
        private String rncCedula;

        public Cliente(String id, String n, String a, Date t, String r) {
            this.idCliente = id;
            this.nombre = n;
            this.apellido = a;
            this.telefono = t;
            this.rncCedula = r;
        }

        public String getIdCliente() { return idCliente; }
        public String getNombre() { return nombre; }
        public String getApellido() { return apellido; }
        public Date getTelefono() { return telefono; }
        public String getRncCedula() { return rncCedula; }
        @Override public String toString() { return nombre + " " + (apellido != null ? apellido : ""); }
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

    public static class Pago {
        private int idPago;
        private String tipoPago, metodoPago, referencia, recibidoPor;
        private double monto;
        private Date fechaPago;
        private int fkIdPedido;

        public Pago(int id, String tp, double m, Date fp, String mp, String r, String rp, int fk) {
            this.idPago = id;
            this.tipoPago = tp;
            this.monto = m;
            this.fechaPago = fp;
            this.metodoPago = mp;
            this.referencia = r;
            this.recibidoPor = rp;
            this.fkIdPedido = fk;
        }

        public int getIdPago() { return idPago; }
        public String getTipoPago() { return tipoPago; }
        public double getMonto() { return monto; }
        public Date getFechaPago() { return fechaPago; }
        public String getMetodoPago() { return metodoPago; }
        public String getReferencia() { return referencia; }
        public String getRecibidoPor() { return recibidoPor; }
        public int getFkIdPedido() { return fkIdPedido; }
    }
}