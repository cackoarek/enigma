# Enigma Simulator

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-4285F4?logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.8+-C71A36?logo=apachemaven&logoColor=white)
![JUnit5](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white)

Desktop 3-rotor Enigma machine simulator (Wehrmacht Enigma) built with **Java 21** and **JavaFX 21**.

## Features

- Configurable rotors (`I–V`), starting positions (`A–Z`), and plugboard pairs (`Steckerbrett`)
- Live encryption/decryption (typing, pasting, and `Backspace` stepping)
- File encryption and output export
- **2D View** with 60 FPS signal flow and scrolling rotor animation
- **3D View** with translucent rotating drums, signal path animation, and mouse camera controls

## Screenshots

| 2D View | 3D View |
|---|---|
| <img src="docs/img/2d-view.png" alt="2D View" width="420" /> | <img src="docs/img/3d-view.png" alt="3D View" width="420" /> |

## How It Works

Each keystroke (`A–Z`) steps the rotors first (including authentic *double-stepping*), then routes the signal through:

`Plugboard → Rotor III → Rotor II → Rotor I → Reflector (UKW-B) → Rotor I → Rotor II → Rotor III → Plugboard`

Because the reflector and plugboard are symmetric, encrypting and decrypting use the exact same operation with identical initial settings.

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

Detailed documentation is available in `docs/`:
- [Enigma Machine Mechanism](docs/enigma-mechanism.md)
- [Architecture & Implementation](docs/architecture.md)
- [Testing & Running](docs/testing.md)
