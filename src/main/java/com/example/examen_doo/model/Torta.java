package com.example.examen_doo.model;

import java.util.List;

public class Torta extends Pedido implements Refrigerable{
    public static final List<String> RELLENOS = List.of("Manjar", "Crema pastelera", "Frambuesa", "Chocolate");

    private int porciones;
    private String relleno;
    private boolean decoracionPersonalizada;

    public Torta(String codigo, String saborBase, String observaciones, Cliente cliente,
                 int porciones, String relleno, boolean decoracionPersonalizada) {
        super(codigo, 'T', saborBase, observaciones, cliente);
        setPorciones(porciones);
        setRelleno(relleno);
        this.decoracionPersonalizada = decoracionPersonalizada;
    }

    public int getPorciones() {
        return porciones;
    }

    public void setPorciones(int porciones) {
        if (porciones < 1 || porciones > 50) {
            throw new IllegalArgumentException("Las porciones de la torta deben estar entre 1 y 50.");
        }
        this.porciones = porciones;
    }

    public String getRelleno() {
        return relleno;
    }

    public void setRelleno(String relleno) {
        if (relleno == null || !RELLENOS.contains(relleno)) {
            throw new IllegalArgumentException("Seleccione un relleno válido: " + RELLENOS);
        }
        this.relleno = relleno;
    }

    public boolean isDecoracionPersonalizada() {
        return decoracionPersonalizada;
    }

    public void setDecoracionPersonalizada(boolean decoracionPersonalizada) {
        this.decoracionPersonalizada = decoracionPersonalizada;
    }

    @Override
    public int calcularPrecio() {
        int precio = porciones * 3000;
        if (decoracionPersonalizada) {
            precio += porciones * 1500;
        }
        return precio;
    }

    @Override
    public String getTipo() {
        return "Torta";
    }

    @Override
    public String getDetalle() {
        String detalle = porciones + " porciones, relleno " + relleno.toLowerCase();
        if (decoracionPersonalizada) {
            detalle += ", con decoración";
        }
        return detalle;
    }

    @Override
    public boolean requiereRefrigeracion() {
        return relleno.equals("Crema pastelera") || relleno.equals("Frambuesa");
    }
}
