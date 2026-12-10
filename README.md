# Enigma Simulator

Desktop 3-rotor Enigma machine simulator (Wehrmacht Enigma) built with **Java 21** and **JavaFX 21**.

## Features

- Configurable rotors (`I–V`), starting positions (`A–Z`), and plugboard pairs (`Steckerbrett`)
- Live encryption/decryption (typing, pasting, and `Backspace` stepping)
- File encryption and output export
- **2D View** with 60 FPS signal flow and scrolling rotor animation
- **3D View** with translucent rotating drums, signal path animation, and mouse camera controls

## Prerequisites

- **Java 21** (JDK 21)
- **Apache Maven 3.8+**

## Build, Test & Run

Run unit tests:
```shell
mvn test
```

Run directly with Maven:
```shell
mvn javafx:run
```

Build and run standalone fat-JAR:
```shell
mvn package
java -jar target/enigma-2.0-SNAPSHOT.jar
```

## Documentation

Full documentation and screenshots are available in [docs/README.md](docs/README.md).
