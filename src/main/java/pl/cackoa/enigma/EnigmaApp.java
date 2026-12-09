package pl.cackoa.enigma;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Główna aplikacja JavaFX 21 dla symulatora maszyny Enigma.
 */
public class EnigmaApp extends Application {

  private Enigma enigma;
  private RysunekCanvas canvas;
  private TextArea inputArea;
  private TextArea outputArea;
  private Label statusLabel;

  private ComboBox<String> rotor1Box;
  private ComboBox<String> rotor2Box;
  private ComboBox<String> rotor3Box;
  private ComboBox<Character> pos1Box;
  private ComboBox<Character> pos2Box;
  private ComboBox<Character> pos3Box;

  private boolean updatingText = false;

  @Override
  public void start(Stage stage) {
    enigma = new Enigma(1, 2, 3, 'A', 'A', 'A');
    canvas = new RysunekCanvas(620, 480);

    VBox root = new VBox(12);
    root.setPadding(new Insets(14));
    root.setStyle("-fx-background-color: #181825; -fx-text-fill: #cdd6f4;");

    root.getChildren().addAll(
        createRotorConfigPane(),
        createPlugboardPane(),
        createMainContentPane(stage),
        createStatusBar()
    );

    canvas.rysuj(enigma);

    Scene scene = new Scene(root, 1080, 660);
    stage.setTitle("Symulator Enigmy (Java 21 + JavaFX)");
    stage.setScene(scene);
    stage.show();
  }

  private HBox createRotorConfigPane() {
    List<String> rotors = List.of("I", "II", "III", "IV", "V");
    rotor1Box = new ComboBox<>();
    rotor2Box = new ComboBox<>();
    rotor3Box = new ComboBox<>();
    rotor1Box.getItems().addAll(rotors);
    rotor2Box.getItems().addAll(rotors);
    rotor3Box.getItems().addAll(rotors);
    rotor1Box.getSelectionModel().select(0);
    rotor2Box.getSelectionModel().select(1);
    rotor3Box.getSelectionModel().select(2);

    pos1Box = createLetterComboBox();
    pos2Box = createLetterComboBox();
    pos3Box = createLetterComboBox();

    rotor1Box.setOnAction(e -> applyRotorSelection());
    rotor2Box.setOnAction(e -> applyRotorSelection());
    rotor3Box.setOnAction(e -> applyRotorSelection());

    pos1Box.setOnAction(e -> applyPositions());
    pos2Box.setOnAction(e -> applyPositions());
    pos3Box.setOnAction(e -> applyPositions());

    Button resetBtn = new Button("Resetuj pozycje");
    resetBtn.setOnAction(e -> {
      enigma.ustawPolozenie(0, 0, 0, 1);
      syncPositionBoxes();
      canvas.rysuj(enigma);
      updateStatus("Przywrócono pozycję startową.");
    });

    HBox box = new HBox(10,
        styledLabel("Wirniki:"), rotor1Box, rotor2Box, rotor3Box,
        styledLabel("Pozycja:"), pos1Box, pos2Box, pos3Box,
        resetBtn
    );
    box.setAlignment(Pos.CENTER_LEFT);
    return box;
  }

  private HBox createPlugboardPane() {
    TextField plugField = new TextField();
    plugField.setPromptText("Pary liter, np. AB CD EF");
    plugField.setPrefWidth(260);
    plugField.setTextFormatter(new TextFormatter<>(change -> {
      change.setText(change.getText().toUpperCase());
      return change;
    }));

    Button applyBtn = new Button("Zastosuj łącznicę");
    applyBtn.setOnAction(e -> {
      String cleaned = plugField.getText().replaceAll("[^A-Z]", "");
      String err = enigma.lacznica.zamienZnaki(cleaned.toCharArray());
      if (err.isEmpty()) {
        updateStatus("Łącznica zaktualizowana: " + enigma.lacznica.getZamienioneZnaki());
      } else {
        updateStatus(err);
      }
      canvas.rysuj(enigma);
    });

    Button resetPlugBtn = new Button("Resetuj łącznicę");
    resetPlugBtn.setOnAction(e -> {
      enigma.lacznica.resetuj();
      plugField.clear();
      canvas.rysuj(enigma);
      updateStatus("Łącznica wyczyszczona.");
    });

    HBox box = new HBox(10, styledLabel("Łącznica:"), plugField, applyBtn, resetPlugBtn);
    box.setAlignment(Pos.CENTER_LEFT);
    return box;
  }

  private HBox createMainContentPane(Stage stage) {
    inputArea = new TextArea();
    inputArea.setPromptText("Wpisz tekst (litery A-Z)...");
    inputArea.setWrapText(true);

    outputArea = new TextArea();
    outputArea.setPromptText("Zaszyfrowany wynik...");
    outputArea.setEditable(false);
    outputArea.setWrapText(true);

    inputArea.textProperty().addListener((obs, oldText, newText) -> {
      if (updatingText) return;
      if (newText.length() > oldText.length() && newText.startsWith(oldText)) {
        String added = newText.substring(oldText.length()).toUpperCase();
        StringBuilder encrypted = new StringBuilder();
        for (int i = 0; i < added.length(); i++) {
          char c = added.charAt(i);
          if (c >= 'A' && c <= 'Z') {
            encrypted.append(enigma.koduj(c));
          }
        }
        if (!encrypted.isEmpty()) {
          outputArea.appendText(encrypted.toString());
          syncPositionBoxes();
          canvas.rysuj(enigma);
          updateStatus(enigma.zwrocPolozenie());
        }
      } else if (newText.length() < oldText.length() && oldText.startsWith(newText)) {
        String removed = oldText.substring(newText.length()).toUpperCase();
        int lettersRemoved = 0;
        for (int i = 0; i < removed.length(); i++) {
          char c = removed.charAt(i);
          if (c >= 'A' && c <= 'Z') {
            lettersRemoved++;
          }
        }
        for (int i = 0; i < lettersRemoved; i++) {
          enigma.przekrec(-1);
        }
        String out = outputArea.getText();
        int keep = Math.max(0, out.length() - lettersRemoved);
        outputArea.setText(out.substring(0, keep));
        syncPositionBoxes();
        canvas.rysuj(enigma);
        updateStatus(enigma.zwrocPolozenie());
      }
    });

    Button clearBtn = new Button("Wyczyść tekst");
    clearBtn.setOnAction(e -> {
      updatingText = true;
      inputArea.clear();
      outputArea.clear();
      updatingText = false;
    });

    Button fileEncryptBtn = new Button("Szyfruj z pliku...");
    fileEncryptBtn.setOnAction(e -> encryptFromFile(stage));

    Button fileSaveBtn = new Button("Zapisz wynik...");
    fileSaveBtn.setOnAction(e -> saveOutputToFile(stage));

    HBox fileButtons = new HBox(10, clearBtn, fileEncryptBtn, fileSaveBtn);

    VBox textPane = new VBox(8,
        styledLabel("Tekst wejściowy (A-Z):"), inputArea,
        styledLabel("Tekst zaszyfrowany:"), outputArea,
        fileButtons
    );
    VBox.setVgrow(inputArea, Priority.ALWAYS);
    VBox.setVgrow(outputArea, Priority.ALWAYS);
    textPane.setPrefWidth(420);

    HBox main = new HBox(14, textPane, canvas);
    VBox.setVgrow(main, Priority.ALWAYS);
    return main;
  }

  private Label createStatusBar() {
    statusLabel = styledLabel(enigma.zwrocPolozenie());
    return statusLabel;
  }

  private void encryptFromFile(Stage stage) {
    FileChooser chooser = new FileChooser();
    chooser.setTitle("Wybierz plik wejściowy");
    File inFile = chooser.showOpenDialog(stage);
    if (inFile == null) return;

    chooser.setTitle("Zapisz zaszyfrowany plik");
    File outFile = chooser.showSaveDialog(stage);
    if (outFile == null) return;

    try {
      ObslugaPlikow.koduj(inFile.toPath(), outFile.toPath(), enigma);
      updateStatus("Zaszyfrowano plik: " + outFile.getName());
    } catch (IOException ex) {
      updateStatus("Błąd pliku: " + ex.getMessage());
    }
  }

  private void saveOutputToFile(Stage stage) {
    FileChooser chooser = new FileChooser();
    chooser.setTitle("Zapisz wynik");
    File outFile = chooser.showSaveDialog(stage);
    if (outFile == null) return;

    try {
      ObslugaPlikow.zapisz(outFile.toPath(), outputArea.getText());
      updateStatus("Zapisano wynik do: " + outFile.getName());
    } catch (IOException ex) {
      updateStatus("Błąd zapisu: " + ex.getMessage());
    }
  }

  private ComboBox<Character> createLetterComboBox() {
    ComboBox<Character> box = new ComboBox<>();
    for (char c = 'A'; c <= 'Z'; c++) {
      box.getItems().add(c);
    }
    box.getSelectionModel().select(0);
    return box;
  }

  private void applyRotorSelection() {
    enigma.ustawRotory(
        rotor1Box.getSelectionModel().getSelectedIndex() + 1,
        rotor2Box.getSelectionModel().getSelectedIndex() + 1,
        rotor3Box.getSelectionModel().getSelectedIndex() + 1
    );
    canvas.rysuj(enigma);
    updateStatus(enigma.zwrocPolozenie());
  }

  private void applyPositions() {
    if (updatingText) return;
    enigma.ustawPolozenie(
        pos1Box.getSelectionModel().getSelectedIndex(),
        pos2Box.getSelectionModel().getSelectedIndex(),
        pos3Box.getSelectionModel().getSelectedIndex(),
        0
    );
    canvas.rysuj(enigma);
    updateStatus(enigma.zwrocPolozenie());
  }

  private void syncPositionBoxes() {
    updatingText = true;
    pos1Box.getSelectionModel().select(enigma.rotor1.getPolozenie());
    pos2Box.getSelectionModel().select(enigma.rotor2.getPolozenie());
    pos3Box.getSelectionModel().select(enigma.rotor3.getPolozenie());
    updatingText = false;
  }

  private Label styledLabel(String text) {
    Label label = new Label(text);
    label.setStyle("-fx-text-fill: #cdd6f4;");
    return label;
  }

  private void updateStatus(String message) {
    if (statusLabel != null) {
      statusLabel.setText(message);
    }
  }

  public static void main(String[] args) {
    launch(args);
  }
}
