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

    private Partida(Nivel nivel, Bloque[][] tablero, int intentos, int parejasEncontradas) {
        this.nivel = nivel;
        this.tablero = tablero;
        this.intentos = intentos;
        this.parejasEncontradas = parejasEncontradas;
    }

    PartidaGuardada crearGuardado() {
        if (!puedeGuardar()) {
            throw new IllegalStateException("Solo se puede guardar entre intentos.");
        }

        String[][] simbolos = new String[nivel.getFilas()][nivel.getColumnas()];
        boolean[][] emparejadas = new boolean[nivel.getFilas()][nivel.getColumnas()];
        for (int fila = 0; fila < nivel.getFilas(); fila++) {
            for (int columna = 0; columna < nivel.getColumnas(); columna++) {
                Bloque bloque = tablero[fila][columna];
                simbolos[fila][columna] = bloque.getSimbolo();
                emparejadas[fila][columna] = bloque.getEstado() == EstadoBloque.EMPAREJADO;
            }
        }
        return new PartidaGuardada(nivel, simbolos, emparejadas, intentos);
    }

    static Partida restaurar(PartidaGuardada datos) {
        Nivel nivel = datos.nivel;
        if (nivel == null || datos.simbolos == null || datos.emparejadas == null
                || datos.simbolos.length != nivel.getFilas() || datos.emparejadas.length != nivel.getFilas()) {
            throw new IllegalArgumentException("El nivel o el número de filas es inválido.");
        }

        int totalParejas = nivel.getTotalParejas();
        List<String> simbolosValidos = SIMBOLOS.subList(0, totalParejas);
        int[] apariciones = new int[totalParejas];
        int[] fichasEmparejadas = new int[totalParejas];
        Bloque[][] tablero = new Bloque[nivel.getFilas()][nivel.getColumnas()];

        for (int fila = 0; fila < nivel.getFilas(); fila++) {
            String[] simbolosFila = datos.simbolos[fila];
            boolean[] emparejadasFila = datos.emparejadas[fila];
            if (simbolosFila == null || emparejadasFila == null
                    || simbolosFila.length != nivel.getColumnas() || emparejadasFila.length != nivel.getColumnas()) {
                throw new IllegalArgumentException("El número de columnas es inválido.");
            }
            for (int columna = 0; columna < nivel.getColumnas(); columna++) {
                String simbolo = simbolosFila[columna];
                int indice = simbolo == null ? -1 : simbolosValidos.indexOf(simbolo);
                if (indice < 0) {
                    throw new IllegalArgumentException("El tablero contiene un símbolo inválido.");
                }
                apariciones[indice]++;
                Bloque bloque = new Bloque(simbolo);
                if (emparejadasFila[columna]) {
                    fichasEmparejadas[indice]++;
                    bloque.cambiarEstado(EstadoBloque.EMPAREJADO);
                }
                tablero[fila][columna] = bloque;
            }
        }

        int parejasEncontradas = 0;
        for (int i = 0; i < totalParejas; i++) {
            if (apariciones[i] != 2 || fichasEmparejadas[i] == 1) {
                throw new IllegalArgumentException("Las parejas del tablero son inconsistentes.");
            }
            parejasEncontradas += fichasEmparejadas[i] / 2;
        }
        if (datos.intentos < parejasEncontradas || datos.intentos == Integer.MAX_VALUE
                || parejasEncontradas == totalParejas) {
            throw new IllegalArgumentException("La partida guardada debe estar en curso y tener intentos válidos.");
        }
        return new Partida(nivel, tablero, datos.intentos, parejasEncontradas);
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
