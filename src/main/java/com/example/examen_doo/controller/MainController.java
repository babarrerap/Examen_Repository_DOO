package com.example.examen_doo.controller;

import com.example.examen_doo.dao.PedidoRepository;
import com.example.examen_doo.model.Cliente;
import com.example.examen_doo.model.Cupcake;
import com.example.examen_doo.model.Pedido;
import com.example.examen_doo.model.Torta;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class MainController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbSabor;
    @FXML private TextField txtObservaciones;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;
    @FXML private CheckBox chkCupon;

    @FXML private TitledPane panelTorta;
    @FXML private TextField txtPorciones;
    @FXML private ComboBox<String> cmbRelleno;
    @FXML private CheckBox chkDecoracion;

    @FXML private TitledPane panelCupcake;
    @FXML private TextField txtUnidades;
    @FXML private ComboBox<String> cmbCobertura;
    @FXML private CheckBox chkConRelleno;

    @FXML private TableView<Pedido> tblPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colSabor;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, String> colPrecio;

    @FXML private Label lblMensaje;

    private PedidoRepository repository = new PedidoRepository();
    private ObservableList<Pedido> pedidos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        configurarCombo(cmbTipo, List.of("Torta", "Cupcakes"));
        configurarCombo(cmbSabor, Pedido.SABORES);
        configurarCombo(cmbEstado, Pedido.ESTADOS);
        cmbEstado.setValue(Pedido.ESTADOS.get(0));
        configurarCombo(cmbRelleno, Torta.RELLENOS);
        configurarCombo(cmbCobertura, Cupcake.COBERTURAS);

        panelTorta.setDisable(true);
        panelCupcake.setDisable(true);
        cmbTipo.valueProperty().addListener((o, anterior, nuevo) -> {
            panelTorta.setDisable(!"Torta".equals(nuevo));
            panelCupcake.setDisable(!"Cupcakes".equals(nuevo));
        });

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colSabor.setCellValueFactory(new PropertyValueFactory<>("saborBase"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCliente.setCellValueFactory(
                datos -> new SimpleStringProperty(datos.getValue().getCliente().getNombreCompleto()));
        colPrecio.setCellValueFactory(
                datos -> new SimpleStringProperty(precio(datos.getValue())));
        tblPedidos.setItems(pedidos);

        cargarPedidos();
    }

    @FXML
    private void registrar() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            mostrar("Tipo: debe seleccionar un tipo de pedido.", "red");
            return;
        }

        Pedido pedido;
        try {
            // El modelo valida cada dato y lanza IllegalArgumentException con el motivo
            Cliente cliente = new Cliente(txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText());
            if (tipo.equals("Torta")) {
                pedido = new Torta(txtCodigo.getText(), cmbSabor.getValue(), txtObservaciones.getText(),
                        cliente, numero(txtPorciones, "Porciones"), cmbRelleno.getValue(),
                        chkDecoracion.isSelected());
            } else {
                pedido = new Cupcake(txtCodigo.getText(), cmbSabor.getValue(), txtObservaciones.getText(),
                        cliente, numero(txtUnidades, "Unidades"), cmbCobertura.getValue(),
                        chkConRelleno.isSelected());
            }
            pedido.setEstado(cmbEstado.getValue());
            pedido.setCuponDescuento(chkCupon.isSelected());
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage(), "red");
            return;
        }

        try {
            repository.agregar(pedido);
        } catch (SQLIntegrityConstraintViolationException e) {
            mostrar("Ya existe un pedido con el código " + pedido.getCodigo() + ".", "red");
            return;
        } catch (SQLException e) {
            mostrar("No fue posible guardar el pedido.", "red");
            e.printStackTrace();
            return;
        }

        limpiar();
        if (cargarPedidos()) {
            mostrar(pedido.getCodigo() + " (" + pedido.getTipo() + ") registrado correctamente.", "green");
        }
    }

    @FXML
    private void eliminar() {
        Pedido pedido = tblPedidos.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            mostrar("Debe seleccionar un pedido de la tabla para eliminarlo.", "orange");
            return;
        }

        try {
            repository.eliminar(pedido.getCodigo());
        } catch (SQLException e) {
            mostrar("No fue posible eliminar el pedido.", "red");
            e.printStackTrace();
            return;
        }

        if (cargarPedidos()) {
            mostrar(pedido.getCodigo() + " (" + pedido.getTipo() + ") eliminado correctamente.", "green");
        }
    }

    @FXML
    private void avanzarEstado() {
        Pedido pedido = tblPedidos.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            mostrar("Debe seleccionar un pedido de la tabla para avanzar su estado.", "orange");
            return;
        }

        String estadoAnterior = pedido.getEstado();
        try {
            pedido.avanzarEstado();
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage(), "orange");
            return;
        }

        try {
            if (!repository.actualizarEstado(pedido.getCodigo(), pedido.getEstado())) {
                pedido.setEstado(estadoAnterior);
                mostrar("No se encontró el pedido " + pedido.getCodigo() + ".", "red");
                return;
            }
        } catch (SQLException e) {
            pedido.setEstado(estadoAnterior);
            mostrar("No fue posible actualizar el estado.", "red");
            e.printStackTrace();
            return;
        }

        if (cargarPedidos()) {
            seleccionar(pedido.getCodigo());
            mostrar(pedido.getCodigo() + " (" + pedido.getTipo() + ") ahora está " + pedido.getEstado() + ".", "green");
        }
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
        } catch (SQLException e) {
            mostrar("No fue posible consultar los pedidos.", "red");
            e.printStackTrace();
            return false;
        }
    }

    private void configurarCombo(ComboBox<String> combo, List<String> opciones) {
        combo.setItems(FXCollections.observableArrayList(opciones));
        combo.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Seleccione..." : item);
            }
        });
    }

    private int numero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + ": debe ser un número entero.");
        }
    }

    private void limpiar() {
        cmbTipo.setValue(null);
        txtCodigo.clear();
        cmbSabor.setValue(null);
        txtObservaciones.clear();
        cmbEstado.setValue(Pedido.ESTADOS.get(0));
        txtRut.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        chkCupon.setSelected(false);
        txtPorciones.clear();
        cmbRelleno.setValue(null);
        chkDecoracion.setSelected(false);
        txtUnidades.clear();
        cmbCobertura.setValue(null);
        chkConRelleno.setSelected(false);
    }

    private void mostrar(String mensaje, String color) {
        lblMensaje.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
        lblMensaje.setText(mensaje);
    }

    private String precio(Pedido pedido) {
        return "$" + String.format("%,d", pedido.getPrecioFinal()).replace(',', '.');
    }
}
