package com.example.examen_doo.model;

import java.util.List;

public class Cupcake extends Pedido implements Refrigerable{

    public static final List<String> COBERTURAS = List.of("Buttercream", "Ganache", "Fondant");

    private int unidades;
    private String cobertura;
    private boolean conRelleno;

    public Cupcake(String codigo, String saborBase, String observaciones, Cliente cliente,
                    int unidades, String cobertura, boolean conRelleno) {
        super(codigo, 'C', saborBase, observaciones, cliente);
        setUnidades(unidades);
        setCobertura(cobertura);
        this.conRelleno = conRelleno;
    }

    public int getUnidades() {
        return unidades;
    }

    public void setUnidades(int unidades) {
        if (unidades < 1 || unidades > 100) {
            throw new IllegalArgumentException("Las unidades de cupcakes deben estar entre 1 y 100.");
        }
        this.unidades = unidades;
    }

    public String getCobertura() {
        return cobertura;
    }

    public void setCobertura(String cobertura) {
        if (cobertura == null || !COBERTURAS.contains(cobertura)) {
            throw new IllegalArgumentException("Seleccione una cobertura válida: " + COBERTURAS);
        }
        this.cobertura = cobertura;
    }

    public boolean isConRelleno() {
        return conRelleno;
    }

    public void setConRelleno(boolean conRelleno) {
        this.conRelleno = conRelleno;
    }

    @Override
    public int calcularPrecio() {
        int precioUnidad = 1500;
        if (conRelleno) {
            precioUnidad += 500;
        }
        return unidades * precioUnidad;
    }

    @Override
    public String getTipo() {
        return "Cupcakes";
    }

    @Override
    public String getDetalle() {
        String detalle = unidades + " unidades, cobertura " + cobertura.toLowerCase();
        if (conRelleno) {
            detalle += ", con relleno";
        }
        return detalle;
    }

    @Override
    public boolean requiereRefrigeracion() {
        return !cobertura.equals("Fondant");
    }
}
