# AGENTS.md

## Project Overview

Desktop Enigma machine simulator written in Java 21 with a JavaFX 21 UI.

## Tech Stack

- **Language:** Java 21 (`<maven.compiler.release>21</maven.compiler.release>`)
- **Build System:** Apache Maven (`pom.xml`, `maven-compiler-plugin` 3.13.0, `javafx-maven-plugin` 0.0.8)
- **UI Framework:** JavaFX 21 (`org.openjfx:javafx-controls:21.0.5`)
- **Testing:** JUnit 5 (`org.junit.jupiter:junit-jupiter:5.11.3`)
- **Main Class:** `pl.cackoa.enigma.EnigmaApp`

## Build, Test & Run

```shell
mvn test
mvn javafx:run
```

## Project Structure

Source files live in `src/main/java/pl/cackoa/enigma/`:

- `EnigmaApp.java` — JavaFX main window and UI event wiring
- `RysunekCanvas.java` — JavaFX `Canvas` visualizing signal flow through plugboard, rotors, and reflector
- `Enigma.java` — Core Enigma machine simulation logic
- `Rotor.java` — Rotor implementation and stepping/wiring
- `Reflektor.java` — Reflector (Umkehrwalze) logic
- `Lacznica.java` — Plugboard (Steckerbrett) mapping
- `ObslugaPlikow.java` — File I/O helpers using `java.nio.file`

Tests live in `src/test/java/pl/cackoa/enigma/`:

- `EnigmaTest.java` — Unit tests for encryption symmetry, double-stepping, backward stepping, and plugboard validation

## Conventions & Notes

- Domain identifiers, class names, and comments are primarily in Polish.
