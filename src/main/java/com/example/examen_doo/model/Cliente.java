package com.example.examen_doo.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Cliente {

    private final String rut;
    private String nombreCompleto;
    private String telefono;
    private final List<Pedido> pedidos = new ArrayList<>();

    public Cliente(String rut, String nombreCompleto, String telefono) {
        if (rut == null || !rut.trim().matches("\\d{7,8}-[\\dKk]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        this.rut = rut.trim().toUpperCase();
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    // Relación uno a muchos: un cliente tiene varios pedidos
    public List<Pedido> getPedidos() {
        return pedidos;
    }

    public void agregarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        if (buscarPedido(pedido.getCodigo()) != null) {
            throw new IllegalArgumentException("El cliente ya tiene un pedido con el código " + pedido.getCodigo() + ".");
        }
        pedidos.add(pedido);
    }

    public Pedido buscarPedido(String codigo) {
        for (Pedido p : pedidos) {
            if (p.getCodigo().equals(codigo)) {
                return p;
            }
        }
        return null;
    }

    public boolean eliminarPedido(String codigo) {
        Iterator<Pedido> it = pedidos.iterator();
        while (it.hasNext()) {
            if (it.next().getCodigo().equals(codigo)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    // Polimorfismo: cada pedido calcula su precio con su propia regla
    public int calcularTotal() {
        int total = 0;
        for (Pedido p : pedidos) {
            total += p.getPrecioFinal();
        }
        return total;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }

}
