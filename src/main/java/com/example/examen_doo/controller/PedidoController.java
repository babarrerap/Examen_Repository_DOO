package com.example.examen_doo.controller;

import com.example.examen_doo.dao.PedidoRepository;
import com.example.examen_doo.dao.PersistenciaException;
import com.example.examen_doo.model.Cliente;
import com.example.examen_doo.model.Cupcake;
import com.example.examen_doo.model.Pedido;
import com.example.examen_doo.model.Torta;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.stage.Stage;

import java.util.List;

// Formulario de la ventana secundaria: sirve para registrar un pedido nuevo o para editar uno existente
public class PedidoController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbSabor;
    @FXML private TextField txtObservaciones;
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

    @FXML private Label lblMensaje;

    private final PedidoRepository repository;
    private final Pedido pedidoAEditar;   // null cuando se registra un pedido nuevo
    private boolean guardado = false;
    private String mensaje = "";

    public PedidoController(PedidoRepository repository, Pedido pedidoAEditar) {
        this.repository = repository;
        this.pedidoAEditar = pedidoAEditar;
    }

    // Resultado que lee el controlador principal cuando se cierra la ventana
    public boolean isGuardado() {
        return guardado;
    }

    public String getMensaje() {
        return mensaje;
    }

    @FXML
    private void initialize() {
        configurarCombo(cmbTipo, List.of("Torta", "Cupcakes"));
        configurarCombo(cmbSabor, Pedido.SABORES);
        configurarCombo(cmbRelleno, Torta.RELLENOS);
        configurarCombo(cmbCobertura, Cupcake.COBERTURAS);

        panelTorta.setDisable(true);
        panelCupcake.setDisable(true);
        cmbTipo.valueProperty().addListener((o, anterior, nuevo) -> {
            panelTorta.setDisable(!"Torta".equals(nuevo));
            panelCupcake.setDisable(!"Cupcakes".equals(nuevo));
        });

        if (pedidoAEditar == null) {
            lblTitulo.setText("Nuevo pedido");
        } else {
            lblTitulo.setText("Editar pedido " + pedidoAEditar.getCodigo());
            cargarDatos(pedidoAEditar);
        }
    }

    @FXML
    private void guardar() {
        Pedido pedido;
        try {
            pedido = construirPedido();
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage());
            return;
        }

        try {
            if (pedidoAEditar == null) {
                repository.agregar(pedido);
                mensaje = pedido.getCodigo() + " (" + pedido.getTipo() + ") registrado correctamente.";
            } else {
                if (!repository.actualizar(pedido)) {
                    mostrar("El pedido " + pedido.getCodigo() + " ya no existe.");
                    return;
                }
                mensaje = pedido.getCodigo() + " (" + pedido.getTipo() + ") actualizado correctamente.";
            }
        } catch (PersistenciaException e) {
            mostrar(e.getMessage());
            if (e.getCause() != null) {
                e.getCause().printStackTrace();
            }
            return;
        }

        guardado = true;
        cerrar();
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    // El modelo valida cada dato y lanza IllegalArgumentException con el motivo
    private Pedido construirPedido() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: debe seleccionar un tipo de pedido.");
        }

        Cliente cliente = new Cliente(txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText());
        Pedido pedido;
        if (tipo.equals("Torta")) {
            pedido = new Torta(txtCodigo.getText(), cmbSabor.getValue(), txtObservaciones.getText(),
                    cliente, numero(txtPorciones, "Porciones"), cmbRelleno.getValue(),
                    chkDecoracion.isSelected());
        } else {
            pedido = new Cupcake(txtCodigo.getText(), cmbSabor.getValue(), txtObservaciones.getText(),
                    cliente, numero(txtUnidades, "Unidades"), cmbCobertura.getValue(),
                    chkConRelleno.isSelected());
        }
        pedido.setCuponDescuento(chkCupon.isSelected());

        // Un pedido nuevo parte en el primer estado; al editar se conserva el estado actual
        if (pedidoAEditar != null) {
            pedido.setEstado(pedidoAEditar.getEstado());
        }
        return pedido;
    }

    // Carga los datos del pedido en el formulario. El tipo y el código no se pueden modificar.
    private void cargarDatos(Pedido pedido) {
        cmbTipo.setValue(pedido.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(pedido.getCodigo());
        txtCodigo.setDisable(true);
        cmbSabor.setValue(pedido.getSaborBase());
        txtObservaciones.setText(pedido.getObservaciones());
        txtRut.setText(pedido.getCliente().getRut());
        txtNombreCliente.setText(pedido.getCliente().getNombreCompleto());
        txtTelefono.setText(pedido.getCliente().getTelefono());
        chkCupon.setSelected(pedido.isCuponDescuento());

        if (pedido instanceof Torta) {
            Torta torta = (Torta) pedido;
            txtPorciones.setText(String.valueOf(torta.getPorciones()));
            cmbRelleno.setValue(torta.getRelleno());
            chkDecoracion.setSelected(torta.isDecoracionPersonalizada());
        } else if (pedido instanceof Cupcake) {
            Cupcake cupcake = (Cupcake) pedido;
            txtUnidades.setText(String.valueOf(cupcake.getUnidades()));
            cmbCobertura.setValue(cupcake.getCobertura());
            chkConRelleno.setSelected(cupcake.isConRelleno());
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

    private void mostrar(String texto) {
        if (!lblMensaje.getStyleClass().contains("mensaje-error")) {
            lblMensaje.getStyleClass().add("mensaje-error");
        }
        lblMensaje.setText(texto);
    }

    private void cerrar() {
        ((Stage) lblMensaje.getScene().getWindow()).close();
    }
}
