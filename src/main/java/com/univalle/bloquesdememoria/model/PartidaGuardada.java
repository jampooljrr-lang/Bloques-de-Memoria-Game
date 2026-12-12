package com.univalle.bloquesdememoria.model;

import java.io.Serial;
import java.io.Serializable;

final class PartidaGuardada implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    final Nivel nivel;
    final String[][] simbolos;
    final boolean[][] emparejadas;
    final int intentos;

    PartidaGuardada(Nivel nivel, String[][] simbolos, boolean[][] emparejadas, int intentos) {
        this.nivel = nivel;
        this.simbolos = simbolos;
        this.emparejadas = emparejadas;
        this.intentos = intentos;
    }
}
