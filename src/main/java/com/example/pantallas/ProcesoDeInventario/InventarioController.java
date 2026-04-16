package com.example.pantallas.ProcesoDeInventario;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import java.io.IOException;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;

public class InventarioController {

    public StackPane contentArea;
    @FXML private VBox viewStock, viewMovimientos, viewAjustes;
    @FXML private Button btnStock, btnMovimientos, btnAjustes;

    // Tablas
    @FXML private TableView<Ingrediente> tablaStock;
    @FXML private TableColumn<Ingrediente, String> colNombre, colCategoria, colUnidad;
    @FXML private TableColumn<Ingrediente, Integer> colCantidad;
    @FXML private TableColumn<Ingrediente, String> colRequiereRefrigeracion, colEsDelicado;
    @FXML private TableColumn<Ingrediente, Integer> colVidaUtil, colMinimo, colMaximo;

    @FXML private TableView<Movimiento> tablaKardex;
    @FXML private TableColumn<Movimiento, String> colKFecha, colKProducto, colKTipo, colKUnidad;
    @FXML private TableColumn<Movimiento, Integer> colKCant;

    // Filtros
    @FXML private TextField txtBusqueda;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private ComboBox<String> cbRequiereRefrigeracion;
    @FXML private ComboBox<String> cbEsDelicado;

    // Campos de Ajuste
    @FXML private ComboBox<Ingrediente> cbItemAjuste;
    @FXML private ComboBox<String> cbUnidadMedida;
    @FXML private TextField txtCantidadAjuste;
    @FXML private RadioButton rbEntrada;
    @FXML private ToggleGroup tgAjuste;

    // Listas y Filtros
    private ObservableList<Ingrediente> listaIngredientes = FXCollections.observableArrayList();
    private FilteredList<Ingrediente> listaFiltrada;
    private ObservableList<Movimiento> listaMovimientos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTablas();
        cargarBaseDeDatosEjemplo();

        listaFiltrada = new FilteredList<>(listaIngredientes, p -> true);
        tablaStock.setItems(listaFiltrada);

        cbCategoria.setOnAction(e -> aplicarFiltros());
        cbRequiereRefrigeracion.setOnAction(e -> aplicarFiltros());
        cbEsDelicado.setOnAction(e -> aplicarFiltros());
        txtBusqueda.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        cbItemAjuste.setItems(listaIngredientes);

        tablaStock.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                cbItemAjuste.setValue(newSelection);
                txtCantidadAjuste.setText(String.valueOf(newSelection.getCantidadActual()));
                cbUnidadMedida.setValue(newSelection.getUnidadMedida());
            }
        });

        // Inicializar ComboBox de filtros
        cbRequiereRefrigeracion.setItems(FXCollections.observableArrayList("Todos", "SI", "NO"));
        cbRequiereRefrigeracion.setValue("Todos");
        cbEsDelicado.setItems(FXCollections.observableArrayList("Todos", "SI", "NO"));
        cbEsDelicado.setValue("Todos");
    }

    private void aplicarFiltros() {
        String categoriaSeleccionada = cbCategoria.getValue();
        String textoBusqueda = txtBusqueda.getText().toLowerCase();
        String requiereRefri = cbRequiereRefrigeracion.getValue();
        String esDelicado = cbEsDelicado.getValue();

        listaFiltrada.setPredicate(ingrediente -> {
            boolean coincideCategoria = (categoriaSeleccionada == null ||
                    categoriaSeleccionada.equals("Todas las Categorías") ||
                    ingrediente.getCategoria().equals(categoriaSeleccionada));

            boolean coincideTexto = ingrediente.getNombre().toLowerCase().contains(textoBusqueda);

            boolean coincideRefri = (requiereRefri == null || requiereRefri.equals("Todos") ||
                    ingrediente.getRequiereRefrigeracion().equals(requiereRefri));

            boolean coincideDelicado = (esDelicado == null || esDelicado.equals("Todos") ||
                    ingrediente.getEsDelicado().equals(esDelicado));

            return coincideCategoria && coincideTexto && coincideRefri && coincideDelicado;
        });
    }

    private void configurarTablas() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidadActual"));
        colUnidad.setCellValueFactory(new PropertyValueFactory<>("unidadMedida"));
        colRequiereRefrigeracion.setCellValueFactory(new PropertyValueFactory<>("requiereRefrigeracion"));
        colEsDelicado.setCellValueFactory(new PropertyValueFactory<>("esDelicado"));
        colVidaUtil.setCellValueFactory(new PropertyValueFactory<>("tiempoVidaUtil"));
        colMinimo.setCellValueFactory(new PropertyValueFactory<>("cantidadMinima"));
        colMaximo.setCellValueFactory(new PropertyValueFactory<>("cantidadMaxima"));

        colKFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colKProducto.setCellValueFactory(new PropertyValueFactory<>("producto"));
        colKTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colKCant.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colKUnidad.setCellValueFactory(new PropertyValueFactory<>("unidad"));
        tablaKardex.setItems(listaMovimientos);
    }

    private void cargarBaseDeDatosEjemplo() {
        listaIngredientes.addAll(
                new Ingrediente(1, "Harina De Trigo", "Harina", "Libras (Lbs)", "NO", 15, 120, 50, 200, "NO", 101),
                new Ingrediente(2, "Azucar Blanca", "Azucar", "Libras (Lbs)", "NO", 30, 85, 30, 150, "NO", 102),
                new Ingrediente(3, "Azucar Crema", "Azucar", "Libras (Lbs)", "NO", 30, 50, 10, 800, "SI", 103),
                new Ingrediente(4, "Chocolate Negro", "Chocolate", "Unidades (Und)", "NO", 365, 10, 5, 50, "NO", 104),
                new Ingrediente(5, "Huevos Criollos", "Huevos", "Unidades (Und)", "NO", 730, 1000, 500, 2000, "NO", 105)
        );

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        listaMovimientos.add(new Movimiento(LocalDateTime.now().format(dtf), "Harina De Trigo", "ENTRADA", 50, "Libras (Lbs)"));
    }

    @FXML
    private void procesarAjuste() {
        Ingrediente seleccionado = cbItemAjuste.getValue();
        if (seleccionado != null && !txtCantidadAjuste.getText().isEmpty()) {
            int cantidad = Integer.parseInt(txtCantidadAjuste.getText());
            String tipo = rbEntrada.isSelected() ? "ENTRADA" : "SALIDA";

            if (tipo.equals("ENTRADA")) {
                seleccionado.setCantidadActual(seleccionado.getCantidadActual() + cantidad);
            } else {
                int nuevaCantidad = seleccionado.getCantidadActual() - cantidad;
                if (nuevaCantidad < 0) {
                    mostrarAlerta("Error", "No se puede realizar la salida. Stock insuficiente.");
                    return;
                }
                seleccionado.setCantidadActual(nuevaCantidad);

                // Verificar si está por debajo del mínimo
                if (nuevaCantidad < seleccionado.getCantidadMinima()) {
                    mostrarAlerta("Alerta de Stock", "El ingrediente " + seleccionado.getNombre() +
                            " está por debajo del stock mínimo (" + seleccionado.getCantidadMinima() + ")");
                }
            }

            String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            listaMovimientos.add(0, new Movimiento(fecha, seleccionado.getNombre(), tipo, cantidad, seleccionado.getUnidadMedida()));

            tablaStock.refresh();
            mostrarAlerta("Éxito", "Movimiento registrado.");
        }
    }

    @FXML
    private void actualizarAjuste() {
        Ingrediente seleccionado = cbItemAjuste.getValue();
        if (seleccionado != null) {
            try {
                seleccionado.setCantidadActual(Integer.parseInt(txtCantidadAjuste.getText()));
                seleccionado.setUnidadMedida(cbUnidadMedida.getValue());
                tablaStock.refresh();
                mostrarAlerta("Actualizado", "Datos base modificados.");
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "Cantidad inválida");
            }
        }
    }

    @FXML
    private void borrarAjuste() {
        Ingrediente seleccionado = cbItemAjuste.getValue();
        if (seleccionado != null) {
            listaIngredientes.remove(seleccionado);
            limpiarFormulario();
        }
    }

    @FXML
    private void borrarMovimientoSeleccionado() {
        Movimiento sel = tablaKardex.getSelectionModel().getSelectedItem();
        if (sel != null) listaMovimientos.remove(sel);
    }

    @FXML
    private void limpiarFormulario() {
        txtCantidadAjuste.clear();
        cbItemAjuste.getSelectionModel().clearSelection();
    }

    @FXML private void mostrarStock() { alternar(viewStock); }
    @FXML private void mostrarMovimientos() { alternar(viewMovimientos); }
    @FXML private void mostrarAjustes() { alternar(viewAjustes); }

    private void alternar(VBox vista) {
        viewStock.setVisible(false);
        viewStock.setManaged(false);
        viewMovimientos.setVisible(false);
        viewMovimientos.setManaged(false);
        viewAjustes.setVisible(false);
        viewAjustes.setManaged(false);
        vista.setVisible(true);
        vista.setManaged(true);
    }

    @FXML
    private void volverAlMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/pantallas/MenuPrincipal/MenuPrincipal.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) contentArea.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error de Navegación", "No se pudo cargar el Menú Principal. Verifica la ruta del FXML.");
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setContentText(mensaje);
        alerta.show();
    }

    // MODELO INGREDIENTE basado en la tabla
    public static class Ingrediente {
        private int idIngrediente;
        private String nombre;
        private String categoria;
        private String unidadMedida;
        private String requiereRefrigeracion;
        private int tiempoVidaUtil;
        private int cantidadActual;
        private int cantidadMinima;
        private int cantidadMaxima;
        private String esDelicado;
        private int fkIdCompra;

        public Ingrediente(int idIngrediente, String nombre, String categoria, String unidadMedida,
                           String requiereRefrigeracion, int tiempoVidaUtil, int cantidadActual,
                           int cantidadMinima, int cantidadMaxima, String esDelicado, int fkIdCompra) {
            this.idIngrediente = idIngrediente;
            this.nombre = nombre;
            this.categoria = categoria;
            this.unidadMedida = unidadMedida;
            this.requiereRefrigeracion = requiereRefrigeracion;
            this.tiempoVidaUtil = tiempoVidaUtil;
            this.cantidadActual = cantidadActual;
            this.cantidadMinima = cantidadMinima;
            this.cantidadMaxima = cantidadMaxima;
            this.esDelicado = esDelicado;
            this.fkIdCompra = fkIdCompra;
        }

        // Getters
        public int getIdIngrediente() { return idIngrediente; }
        public String getNombre() { return nombre; }
        public String getCategoria() { return categoria; }
        public String getUnidadMedida() { return unidadMedida; }
        public String getRequiereRefrigeracion() { return requiereRefrigeracion; }
        public int getTiempoVidaUtil() { return tiempoVidaUtil; }
        public int getCantidadActual() { return cantidadActual; }
        public int getCantidadMinima() { return cantidadMinima; }
        public int getCantidadMaxima() { return cantidadMaxima; }
        public String getEsDelicado() { return esDelicado; }
        public int getFkIdCompra() { return fkIdCompra; }

        // Setters
        public void setCantidadActual(int cantidadActual) { this.cantidadActual = cantidadActual; }
        public void setUnidadMedida(String unidadMedida) { this.unidadMedida = unidadMedida; }

        @Override
        public String toString() { return nombre + " (Stock: " + cantidadActual + " " + unidadMedida + ")"; }
    }

    // MODELO MOVIMIENTO (ajustado a int)
    public static class Movimiento {
        private String fecha, producto, tipo, unidad;
        private int cantidad;

        public Movimiento(String fecha, String producto, String tipo, int cantidad, String unidad) {
            this.fecha = fecha;
            this.producto = producto;
            this.tipo = tipo;
            this.cantidad = cantidad;
            this.unidad = unidad;
        }

        public String getFecha() { return fecha; }
        public String getProducto() { return producto; }
        public String getTipo() { return tipo; }
        public int getCantidad() { return cantidad; }
        public String getUnidad() { return unidad; }
    }
}