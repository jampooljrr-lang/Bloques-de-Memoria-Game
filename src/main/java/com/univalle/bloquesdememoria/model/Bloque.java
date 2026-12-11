package com.univalle.bloquesdememoria.model;

public final class Bloque {
    private final String simbolo;
    private EstadoBloque estado = EstadoBloque.OCULTO;

    Bloque(String simbolo) {
        this.simbolo = simbolo;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public EstadoBloque getEstado() {
        return estado;
    }

    void cambiarEstado(EstadoBloque estado) {
        this.estado = estado;
    }
}
