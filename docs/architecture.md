# Architecture & Implementation

The project uses **Java 21**, **JavaFX 21**, and **Apache Maven**. All source files reside in the `pl.cackoa.enigma` package under `src/main/java/pl/cackoa/enigma/`.

## Core Logic

- **`Enigma`** — main machine facade: holds the three rotors (`rotor1`, `rotor2`, `rotor3`), `Plugboard`, and `Reflector`. Handles character/text encryption (`encode`), stepping (`step`), position resets (`setPositions`), and visualization data (`getDiagramData`).
- **`Rotor`** — implementation of a single rotor (`I–V`), storing its current position (`0–25`), starting position, notch, and contact wiring. Performs forward (`encodeForward`) and backward (`encodeBackward`) transformations.
- **`Reflector`** — UKW-B reversing drum (`encode`).
- **`Plugboard`** — plugboard mapping with pair validation (`setPairs`) and reset (`reset`).
- **`FileHandler`** — text file encryption and output saving using `java.nio.file.Files` and `Path` (UTF-8).

## User Interface (JavaFX 21)

- **`EnigmaApp`** — main JavaFX `Application` window:
  - rotor selection (`I–V`) and starting positions (`A–Z`),
  - plugboard configuration,
  - live encryption (typing and pasting via `textProperty().addListener`) with `Backspace` support,
  - file encryption and saving via `FileChooser`,
  - tab switcher between **2D View** and **3D View**.
- **`SignalCanvas2D`** — resizable 2D `Canvas` with 60 FPS animation (`AnimationTimer`):
  - scrolling rotor letters and shifting internal wiring in the background,
  - smooth Bezier-curve signal flow animation.
- **`SignalPane3D`** — interactive 3D scene (`SubScene`, `PerspectiveCamera`):
  - five translucent drums with alphabet textures around their circumference,
  - smooth rotor rotation around their own axis and sequential 3D signal path animation,
  - mouse drag camera rotation and scroll-wheel zoom.
