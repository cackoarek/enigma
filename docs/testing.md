# Testing & Running

## Prerequisites

- **Java 21** (JDK 21)
- **Apache Maven 3.8+**

## Running Tests

The project uses **JUnit 5** (`junit-jupiter` 5.11.3) and `maven-surefire-plugin`.

```shell
mvn test
```

## Test Coverage (`src/test/java/pl/cackoa/enigma/EnigmaTest.java`)

- `shouldEncryptAndDecryptSymmetrically` — verifies encryption/decryption symmetry for a multi-character message.
- `shouldEncryptAndDecryptWithPlugboard` — checks encryption/decryption with active plugboard pairs.
- `shouldHandleDoubleStepping` — tests the rotor double-stepping mechanism at the notch boundary.
- `shouldStepBackwardCorrectly` — verifies backward stepping (`step(-1)`).
- `shouldRejectInvalidPlugboardInput` — checks validation of invalid plugboard input (odd character count, duplicate letters).

## Running the Application

```shell
mvn javafx:run
```
