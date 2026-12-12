# Bloques de Memoria

Juego individual del miniproyecto 3 de FPOE de la Universidad del Valle, desarrollado con Java 17 y JavaFX. El objetivo es encontrar todas las parejas de fichas que tienen el mismo logo.

## Requisitos y ejecución

- JDK 17. En Windows, `JAVA_HOME` debe apuntar a la carpeta de instalación del JDK, que contiene `bin`.
- Un entorno de escritorio para abrir la ventana de JavaFX y conexión a Internet para la primera descarga de dependencias. El Maven Wrapper incluido obtiene Maven 3.8.5 y Maven descarga JavaFX 21.0.6.

Abra PowerShell en la raíz del repositorio clonado, donde está `pom.xml`, y ejecute el juego con este comando.

```powershell
.\mvnw.cmd javafx:run
```

Para compilar por separado, use el siguiente comando desde la misma carpeta.

```powershell
.\mvnw.cmd clean compile
```

En Linux o macOS, los comandos equivalentes son `sh ./mvnw javafx:run` y `sh ./mvnw clean compile`.

## Cómo jugar

Elija un nivel y pulse **Nueva partida**. Todas las fichas comienzan ocultas.

| Nivel | Filas × columnas | Parejas |
| --- | --- | --- |
| Fácil | 2 × 4 | 4 |
| Intermedio | 4 × 4 | 8 |
| Avanzado | 4 × 6 | 12 |

El primer clic válido revela el logo. El segundo clic válido suma un intento, sea acierto o fallo. Los clics sobre la misma ficha o sobre fichas emparejadas se ignoran. Si los logos coinciden, la pareja queda visible. Si son distintos, ambas fichas se muestran durante un segundo y luego se ocultan. Durante esa pausa se ignoran los clics en el tablero. La partida termina al encontrar todas las parejas y el mensaje final muestra el total de intentos.

## Guardado y recuperación

**Guardar partida** se habilita durante una partida en curso, entre intentos. Está deshabilitado antes de iniciar, mientras se elige la segunda ficha, durante la pausa de un fallo y al ganar. Cada guardado exitoso reemplaza al anterior en `.bloques-de-memoria/partida.bin`, una ruta relativa al directorio personal de Java (`user.home`).

El binario guarda el nivel, el símbolo y la marca de emparejamiento de cada ficha por fila y columna, y el número de intentos. Para comprobar la recuperación, encuentre una pareja, guarde, cierre la ventana y ejecute de nuevo el juego. Pulse **Continuar partida** para recuperar la misma distribución, con las parejas encontradas visibles, las demás fichas ocultas y los contadores restaurados.

La aplicación muestra «No hay una partida guardada» si falta el archivo y «La partida guardada es inválida o está dañada.» si el contenido es inválido. En ambos casos se conserva cualquier partida en curso y se puede iniciar una nueva.

## Arquitectura MVC

- **Modelo.** `Partida` aplica las reglas, lleva los contadores y reconstruye el tablero guardado. `PartidaGuardada` contiene los datos serializables. `ArchivoPartida` lee el binario y escribe primero en un archivo temporal antes de reemplazar el guardado.
- **Vista.** `hello-view.fxml` define la ventana y `bloques-de-memoria.css` define la apariencia de las fichas y los controles.
- **Controlador.** `HelloController` recibe los clics, consulta el modelo, controla la pausa de un segundo y actualiza el tablero y los mensajes.

## Pruebas

Codex ejecutó `.\mvnw.cmd clean test` con Java 17 y obtuvo `BUILD SUCCESS`. Maven informó `No tests to run`. Codex comprobó por separado los casos de la tabla con los controles de JavaFX. Las pruebas de persistencia usaron perfiles temporales.

| Caso | Qué se comprobó | Resultado observado |
| --- | --- | --- |
| P01 | Los tres tamaños, dos fichas por símbolo, una coincidencia, un clic repetido, un tercer clic durante la pausa y la victoria. | Pasó en Fácil, Intermedio y Avanzado. Los clics rechazados no sumaron intentos. Las partidas se completaron en 5, 9 y 13 intentos, respectivamente, con un fallo previo en cada nivel. |
| P02 | Guardar en Avanzado, cerrar la aplicación, reabrirla y continuar la partida. | Se recuperaron las 24 posiciones y sus estados, con 1 pareja visible y 1 intento. La partida se completó en 12 intentos. |
| P03 | Pulsar **Continuar partida** sin archivo y con un archivo inválido. | Se observó «No hay una partida guardada» cuando faltaba el archivo y «La partida guardada es inválida o está dañada.» cuando tenía datos inválidos. En ambos casos se pudo iniciar una nueva partida. |
