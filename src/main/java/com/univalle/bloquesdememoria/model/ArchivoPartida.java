package com.univalle.bloquesdememoria.model;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ArchivoPartida {
    private static final long MAXIMO_BYTES = 8192;

    private final Path ruta = Path.of(System.getProperty("user.home"), ".bloques-de-memoria", "partida.bin");

    public void guardar(Partida partida) throws IOException {
        PartidaGuardada datos = partida.crearGuardado();
        Path carpeta = Files.createDirectories(ruta.getParent());
        Path temporal = Files.createTempFile(carpeta, "partida-", ".tmp");
        try {
            try (var archivo = Files.newOutputStream(temporal);
                 var salida = new ObjectOutputStream(archivo)) {
                salida.writeObject(datos);
            }
            Files.move(temporal, ruta, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException error) {
            try {
                Files.deleteIfExists(temporal);
            } catch (IOException errorLimpieza) {
                error.addSuppressed(errorLimpieza);
            }
            throw error;
        }
    }

    public Partida cargar() throws IOException, ClassNotFoundException {
        if (Files.size(ruta) > MAXIMO_BYTES) {
            throw new InvalidObjectException("El archivo excede el tamaño de una partida.");
        }
        try (var archivo = Files.newInputStream(ruta);
             var entrada = new ObjectInputStream(archivo)) {
            entrada.setObjectInputFilter(ArchivoPartida::filtrarEntrada);
            if (!(entrada.readObject() instanceof PartidaGuardada datos)) {
                throw new InvalidObjectException("El archivo no contiene una partida.");
            }
            return Partida.restaurar(datos);
        }
    }

    private static ObjectInputFilter.Status filtrarEntrada(ObjectInputFilter.FilterInfo dato) {
        if (dato.depth() > 5 || dato.references() > 128 || dato.streamBytes() > MAXIMO_BYTES
                || dato.arrayLength() > Nivel.AVANZADO.getColumnas()) {
            return ObjectInputFilter.Status.REJECTED;
        }
        Class<?> tipo = dato.serialClass();
        if (tipo == null) {
            return ObjectInputFilter.Status.UNDECIDED;
        }
        if (tipo == PartidaGuardada.class || tipo == Nivel.class || tipo == Enum.class
                || tipo == String[][].class || tipo == String[].class
                || tipo == boolean[][].class || tipo == boolean[].class) {
            return ObjectInputFilter.Status.ALLOWED;
        }
        return ObjectInputFilter.Status.REJECTED;
    }
}
