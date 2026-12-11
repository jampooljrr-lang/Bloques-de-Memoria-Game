package com.univalle.bloquesdememoria.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Partida {
    private static final List<String> SIMBOLOS = List.of(
            "c++", "chatgpt", "claude", "git", "github", "java",
            "js", "php", "python", "react", "red-neuronal", "vs code"
    );

    private final Nivel nivel;
    private final Bloque[][] tablero;
    private int intentos;
    private int parejasEncontradas;
    private Bloque primerBloque;
    // El segundo bloque queda pendiente cuando los símbolos son distintos.
    private Bloque segundoBloque;

    public Partida(Nivel nivel) {
        this.nivel = Objects.requireNonNull(nivel, "El nivel es obligatorio");
        tablero = new Bloque[nivel.getFilas()][nivel.getColumnas()];

        List<Bloque> bloques = new ArrayList<>();
        for (int i = 0; i < nivel.getTotalParejas(); i++) {
            String simbolo = SIMBOLOS.get(i);
            bloques.add(new Bloque(simbolo));
            bloques.add(new Bloque(simbolo));
        }
        Collections.shuffle(bloques);

        int indice = 0;
        for (int fila = 0; fila < nivel.getFilas(); fila++) {
            for (int columna = 0; columna < nivel.getColumnas(); columna++) {
                tablero[fila][columna] = bloques.get(indice);
                indice++;
            }
        }
    }

    /** Devuelve si la selección fue aceptada. Las coordenadas empiezan en cero. */
    public boolean seleccionarBloque(int fila, int columna) {
        if (estaTerminada() || hayFalloPendiente()
                || fila < 0 || fila >= nivel.getFilas()
                || columna < 0 || columna >= nivel.getColumnas()) {
            return false;
        }

        Bloque seleccionado = tablero[fila][columna];
        if (seleccionado.getEstado() != EstadoBloque.OCULTO) {
            return false;
        }

        seleccionado.cambiarEstado(EstadoBloque.VOLTEADO);
        if (primerBloque == null) {
            primerBloque = seleccionado;
            return true;
        }

        intentos++;
        if (primerBloque.getSimbolo().equals(seleccionado.getSimbolo())) {
            primerBloque.cambiarEstado(EstadoBloque.EMPAREJADO);
            seleccionado.cambiarEstado(EstadoBloque.EMPAREJADO);
            parejasEncontradas++;
            primerBloque = null;
        } else {
            segundoBloque = seleccionado;
        }
        return true;
    }

    public void ocultarBloquesPendientes() {
        if (hayFalloPendiente()) {
            primerBloque.cambiarEstado(EstadoBloque.OCULTO);
            segundoBloque.cambiarEstado(EstadoBloque.OCULTO);
            primerBloque = null;
            segundoBloque = null;
        }
    }

    public boolean hayFalloPendiente() {
        return segundoBloque != null;
    }

    public boolean estaTerminada() {
        return parejasEncontradas == nivel.getTotalParejas();
    }

    public boolean puedeGuardar() {
        return !estaTerminada() && primerBloque == null;
    }

    public Nivel getNivel() {
        return nivel;
    }

    public Bloque getBloque(int fila, int columna) {
        return tablero[fila][columna];
    }

    public int getIntentos() {
        return intentos;
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }
}
