package com.example.examen_doo.dao;

// Error de la capa de persistencia. Oculta al resto de la aplicación si se usó MySQL, archivos u otra tecnología.
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}