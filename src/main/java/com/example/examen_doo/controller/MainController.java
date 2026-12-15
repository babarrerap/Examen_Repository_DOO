package com.example.examen_doo.controller;

import com.example.examen_doo.dao.PedidoRepository;
import com.example.examen_doo.dao.PersistenciaException;
import com.example.examen_doo.model.Cliente;
import com.example.examen_doo.model.Pedido;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Pedido> tblPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colSabor;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, String> colPrecio;
    @FXML private Label lblMensaje;
    @FXML private TableColumn<Pedido, String> colRefrigeracion;
    @FXML private TableColumn<Pedido, String> colDetalle;
    @FXML private Label lblResumenCliente;

    private final PedidoRepository repository;
    private ObservableList<Pedido> pedidos = FXCollections.observableArrayList();
    private FilteredList<Pedido> filtrados = new FilteredList<>(pedidos, pedido -> true);

    public MainController(PedidoRepository repository) {
        this.repository = repository;
    }

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colSabor.setCellValueFactory(new PropertyValueFactory<>("saborBase"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCliente.setCellValueFactory(
                datos -> new SimpleStringProperty(datos.getValue().getCliente().getNombreCompleto()));
        colPrecio.setCellValueFactory(
                datos -> new SimpleStringProperty(precio(datos.getValue())));
        colRefrigeracion.setCellValueFactory(new PropertyValueFactory<>("refrigeracion"));
        colDetalle.setCellValueFactory(new PropertyValueFactory<>("detalle"));

        // La tabla muestra la lista filtrada por la búsqueda; SortedList permite ordenar al hacer clic en las columnas
        SortedList<Pedido> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tblPedidos.comparatorProperty());
        tblPedidos.setItems(ordenados);
        tblPedidos.getSelectionModel().selectedItemProperty()
                .addListener((o, anterior, pedido) -> mostrarResumenCliente(pedido));
        txtBuscar.textProperty().addListener((o, anterior, texto) -> filtrar(texto));

        cargarPedidos();
    }

    @FXML
    private void nuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void editar() {
        Pedido pedido = tblPedidos.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            mostrar("Debe seleccionar un pedido de la tabla para editarlo.", "aviso");
            return;
        }
        abrirFormulario(pedido);
    }

    @FXML
    private void eliminar() {
        Pedido pedido = tblPedidos.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            mostrar("Debe seleccionar un pedido de la tabla para eliminarlo.", "aviso");
            return;
        }
        if (!confirmarEliminacion(pedido)) {
            return;
        }

        try {
            repository.eliminar(pedido.getCodigo());
        } catch (PersistenciaException e) {
            mostrarError(e);
            return;
        }

        if (cargarPedidos()) {
            mostrar(pedido.getCodigo() + " (" + pedido.getTipo() + ") eliminado correctamente.", "exito");
        }
    }

    @FXML
    private void avanzarEstado() {
        Pedido pedido = tblPedidos.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            mostrar("Debe seleccionar un pedido de la tabla para avanzar su estado.", "aviso");
            return;
        }

        String estadoAnterior = pedido.getEstado();
        try {
            pedido.avanzarEstado();
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage(), "aviso");
            return;
        }

        try {
            if (!repository.actualizarEstado(pedido.getCodigo(), pedido.getEstado())) {
                pedido.setEstado(estadoAnterior);
                mostrar("No se encontró el pedido " + pedido.getCodigo() + ".", "error");
                return;
            }
        } catch (PersistenciaException e) {
            pedido.setEstado(estadoAnterior);
            mostrarError(e);
            return;
        }

        if (cargarPedidos()) {
            seleccionar(pedido.getCodigo());
            mostrar(pedido.getCodigo() + " (" + pedido.getTipo() + ") ahora está " + pedido.getEstado() + ".", "exito");
        }
    }

    // Abre el formulario en una ventana secundaria. Si recibe un pedido, lo abre en modo edición.
    private void abrirFormulario(Pedido pedidoAEditar) {
        PedidoController formulario = new PedidoController(repository, pedidoAEditar);
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainController.class.getResource("/com/example/examen_doo/pedido-view.fxml"));
            loader.setControllerFactory(tipo -> formulario);

            Stage ventana = new Stage();
            ventana.setTitle(pedidoAEditar == null ? "Nuevo pedido" : "Editar pedido " + pedidoAEditar.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tblPedidos.getScene().getWindow());
            ventana.setScene(new Scene(loader.load()));
            ventana.showAndWait();
        } catch (IOException e) {
            mostrar("No fue posible abrir el formulario.", "error");
            e.printStackTrace();
            return;
        }

        // Al cerrarse el formulario, la vista principal recibe el resultado desde su controlador
        if (formulario.isGuardado() && cargarPedidos()) {
            if (pedidoAEditar != null) {
                seleccionar(pedidoAEditar.getCodigo());
            }
            mostrar(formulario.getMensaje(), "exito");
        }
    }

    // Búsqueda en tiempo real: se ejecuta cada vez que cambia el texto del campo
    private void filtrar(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        filtrados.setPredicate(pedido -> coincide(pedido, criterio));
    }

    // Un pedido coincide si el texto está en su código o en algún dato de su cliente
    static boolean coincide(Pedido pedido, String criterio) {
        if (criterio.isEmpty()) {
            return true;
        }
        Cliente cliente = pedido.getCliente();
        return pedido.getCodigo().toLowerCase().contains(criterio)
                || cliente.getNombreCompleto().toLowerCase().contains(criterio)
                || cliente.getRut().toLowerCase().contains(criterio)
                || cliente.getTelefono().contains(criterio);
    }

    // Pide confirmación antes de eliminar. Retorna true si el usuario acepta.
    private boolean confirmarEliminacion(Pedido pedido) {
        ButtonType eliminar = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar pedido");
        alerta.setHeaderText("¿Eliminar el pedido " + pedido.getCodigo() + "?");
        alerta.setContentText("Esta acción no se puede deshacer.");
        alerta.getButtonTypes().setAll(eliminar, cancelar);
        alerta.initOwner(tblPedidos.getScene().getWindow());

        URL estilos = MainController.class.getResource("/com/example/examen_doo/estilos.css");
        if (estilos != null) {
            alerta.getDialogPane().getStylesheets().add(estilos.toExternalForm());
        }

        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == eliminar;
    }

    // Deja seleccionada la fila del pedido indicado
    private void seleccionar(String codigo) {
        for (Pedido pedido : pedidos) {
            if (pedido.getCodigo().equals(codigo)) {
                tblPedidos.getSelectionModel().select(pedido);
                return;
            }
        }
    }

    private boolean cargarPedidos() {
        try {
            pedidos.setAll(repository.buscarTodos());
            return true;
        } catch (PersistenciaException e) {
            mostrarError(e);
            return false;
        }
    }

    private void mostrarError(PersistenciaException e) {
        mostrar(e.getMessage(), "error");
        if (e.getCause() != null) {
            e.getCause().printStackTrace();
        }
    }

    // tipo: "exito", "error" o "aviso" (cada uno tiene su color en estilos.css)
    private void mostrar(String mensaje, String tipo) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-error", "mensaje-aviso");
        lblMensaje.getStyleClass().add("mensaje-" + tipo);
        lblMensaje.setText(mensaje);
    }

    private String precio(Pedido pedido) {
        return "$" + String.format("%,d", pedido.getPrecioFinal()).replace(',', '.');
    }

    private void mostrarResumenCliente(Pedido pedido) {
        if (pedido == null) {
            lblResumenCliente.setText("");
            return;
        }
        Cliente cliente = pedido.getCliente();
        lblResumenCliente.setText("Cliente: " + cliente.getNombreCompleto()
                + "  |  Pedidos: " + cliente.getPedidos().size()
                + "  |  Total: $" + String.format("%,d", cliente.calcularTotal()).replace(',', '.'));
    }
}
