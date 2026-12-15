package com.example.examen_doo.model;

import java.util.List;

public abstract class Pedido {

    public static final List<String> SABORES = List.of("Vainilla", "Chocolate", "Limón", "Zanahoria");
    public static final List<String> ESTADOS = List.of("Recibido", "En preparación", "Listo", "Entregado");

    public static final int DESCUENTO_CUPON = 10;

    private final String codigo;
    private String saborBase;
    private String observaciones;
    private String estado;
    private Cliente cliente;
    private boolean cuponDescuento;

    public Pedido(String codigo, char prefijo, String saborBase, String observaciones, Cliente cliente) {
        if (codigo == null || !codigo.trim().toUpperCase().matches(prefijo + "\\d{4}")) {
            throw new IllegalArgumentException("El código debe ser la letra " + prefijo
                    + " seguida de 4 dígitos (ejemplo: " + prefijo + "0001).");
        }
        this.codigo = codigo.trim().toUpperCase();
        setSaborBase(saborBase);
        setObservaciones(observaciones);
        setCliente(cliente);
        this.estado = ESTADOS.get(0); // Se registra en el primer estado
    }

    // Cada tipo de pedido calcula su precio
    public abstract int calcularPrecio();

    public abstract String getTipo();

    public abstract String getDetalle();

    // Descuento
    public int calcularPrecio(int porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100 %.");
        }
        int base = calcularPrecio();
        return base - base * porcentajeDescuento / 100;
    }

    public int getPrecioFinal() {
        if (cuponDescuento) {
            return calcularPrecio(DESCUENTO_CUPON);
        }
        return calcularPrecio();
    }

    public String getRefrigeracion() {
        if (this instanceof Refrigerable && ((Refrigerable) this).requiereRefrigeracion()) {
            return "Sí";
        }
        return "No";
    }

    public void avanzarEstado() {
        int posicion = ESTADOS.indexOf(estado);
        if (posicion == ESTADOS.size() - 1) {
            throw new IllegalArgumentException("El pedido ya está en el último estado (" + estado + ").");
        }
        estado = ESTADOS.get(posicion + 1);
    }

    // código no se puede modificar
    public String getCodigo() {
        return codigo;
    }

    public String getSaborBase() {
        return saborBase;
    }

    public void setSaborBase(String saborBase) {
        if (saborBase == null || !SABORES.contains(saborBase)) {
            throw new IllegalArgumentException("Seleccione un sabor base válido: " + SABORES);
        }
        this.saborBase = saborBase;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        String texto = (observaciones == null) ? "" : observaciones.trim();
        if (texto.length() > 200) {
            throw new IllegalArgumentException("Las observaciones no pueden superar los 200 caracteres.");
        }
        this.observaciones = texto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("Seleccione un estado válido: " + ESTADOS);
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El pedido debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    public boolean isCuponDescuento() {
        return cuponDescuento;
    }

    public void setCuponDescuento(boolean cuponDescuento) {
        this.cuponDescuento = cuponDescuento;
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo() + " (" + estado + ")";
    }
}
