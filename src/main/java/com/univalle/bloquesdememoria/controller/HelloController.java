package com.univalle.bloquesdememoria.controller;

import com.univalle.bloquesdememoria.model.Bloque;
import com.univalle.bloquesdememoria.model.EstadoBloque;
import com.univalle.bloquesdememoria.model.Nivel;
import com.univalle.bloquesdememoria.model.Partida;
import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class HelloController {
    private static final String CARPETA_LOGOS = "/com/univalle/bloquesdememoria/view/img/";

    @FXML
    private ComboBox<String> difficultyComboBox;
    @FXML
    private Button newGameButton;
    @FXML
    private Button saveGameButton;
    @FXML
    private Button loadGameButton;
    @FXML
    private Label currentLevelLabel;
    @FXML
    private Label attemptsLabel;
    @FXML
    private Label pairsLabel;
    @FXML
    private Label messageLabel;
    @FXML
    private GridPane boardGridPane;

    private final PauseTransition pausaFallo = new PauseTransition(Duration.seconds(1));
    private final Map<String, Image> logos = new HashMap<>();
    private Partida partida;
    private Button[][] botones;

    @FXML
    private void initialize() {
        newGameButton.setOnAction(evento -> iniciarPartida());
        saveGameButton.setDisable(true);
        loadGameButton.setDisable(true);
        pausaFallo.setOnFinished(evento -> {
            partida.ocultarBloquesPendientes();
            actualizarTablero();
            messageLabel.setText("Selecciona otro bloque.");
        });
    }

    private void iniciarPartida() {
        String opcion = difficultyComboBox.getValue();
        if (opcion == null) {
            messageLabel.setText("Selecciona un nivel para iniciar la partida.");
            return;
        }

        Nivel nivel = switch (opcion) {
            case "Fácil" -> Nivel.FACIL;
            case "Intermedio" -> Nivel.INTERMEDIO;
            case "Avanzado" -> Nivel.AVANZADO;
            default -> throw new IllegalArgumentException("Nivel desconocido: " + opcion);
        };

        pausaFallo.stop();
        partida = new Partida(nivel);
        crearTablero(nivel);
        actualizarTablero();
        currentLevelLabel.setText("Nivel actual · " + opcion);
        actualizarContadores();
        messageLabel.setText("Selecciona el primer bloque.");
    }

    private void crearTablero(Nivel nivel) {
        boardGridPane.getChildren().clear();
        botones = new Button[nivel.getFilas()][nivel.getColumnas()];
        for (int fila = 0; fila < nivel.getFilas(); fila++) {
            for (int columna = 0; columna < nivel.getColumnas(); columna++) {
                Button boton = new Button();
                boton.getStyleClass().add("memory-block");

                int filaBloque = fila;
                int columnaBloque = columna;
                boton.setOnAction(evento -> seleccionarBloque(filaBloque, columnaBloque));
                botones[fila][columna] = boton;
                boardGridPane.add(boton, columna, fila);
            }
        }
    }

    private void seleccionarBloque(int fila, int columna) {
        if (!partida.seleccionarBloque(fila, columna)) {
            return;
        }

        actualizarTablero();
        actualizarContadores();

        if (partida.estaTerminada()) {
            messageLabel.setText("¡Ganaste! Encontraste todas las parejas en " + partida.getIntentos() + " intentos.");
        } else if (partida.hayFalloPendiente()) {
            messageLabel.setText("Los bloques son distintos.");
            pausaFallo.playFromStart();
        } else if (partida.getBloque(fila, columna).getEstado() == EstadoBloque.VOLTEADO) {
            messageLabel.setText("Selecciona el segundo bloque.");
        } else {
            messageLabel.setText("¡Pareja encontrada! Selecciona otro bloque.");
        }
    }

    private void actualizarContadores() {
        attemptsLabel.setText("Intentos · " + partida.getIntentos());
        pairsLabel.setText("Parejas · " + partida.getParejasEncontradas() + " de " + partida.getNivel().getTotalParejas());
    }

    private void actualizarTablero() {
        for (int fila = 0; fila < botones.length; fila++) {
            for (int columna = 0; columna < botones[fila].length; columna++) {
                dibujarBloque(botones[fila][columna], partida.getBloque(fila, columna));
            }
        }
    }

    private void dibujarBloque(Button boton, Bloque bloque) {
        String estilo = switch (bloque.getEstado()) {
            case OCULTO -> "block-hidden";
            case VOLTEADO -> "block-flipped";
            case EMPAREJADO -> "block-matched";
        };
        if (boton.getStyleClass().contains(estilo)) {
            return;
        }

        boton.getStyleClass().removeAll("block-hidden", "block-flipped", "block-matched");
        boton.getStyleClass().add(estilo);

        if (bloque.getEstado() == EstadoBloque.OCULTO) {
            boton.setText("?");
            boton.setGraphic(null);
            boton.setAccessibleText("Bloque oculto");
        } else {
            boton.setText("");
            boton.setAccessibleText(bloque.getSimbolo());
            if (boton.getGraphic() == null) {
                ImageView logo = new ImageView(logos.computeIfAbsent(bloque.getSimbolo(), this::cargarLogo));
                logo.setPreserveRatio(true);
                logo.fitWidthProperty().bind(Bindings.min(54, boton.widthProperty().multiply(0.7)));
                logo.fitHeightProperty().bind(Bindings.min(54, boton.heightProperty().multiply(0.7)));
                boton.setGraphic(logo);
            }
        }
    }

    private Image cargarLogo(String simbolo) {
        URL recurso = HelloController.class.getResource(CARPETA_LOGOS + simbolo + ".png");
        Objects.requireNonNull(recurso, "No se encontró el logo de " + simbolo);
        return new Image(recurso.toExternalForm());
    }
}
