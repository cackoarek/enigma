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
  private SignalCanvas2D canvas;
  private SignalPane3D view3d;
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
    canvas = new SignalCanvas2D(620, 480);
    view3d = new SignalPane3D(620, 480);

    VBox root = new VBox(12);
    root.setPadding(new Insets(14));
    root.getStyleClass().add("root-pane");

    root.getChildren().addAll(
        createRotorConfigPane(),
        createPlugboardPane(),
        createMainContentPane(stage),
        createStatusBar()
    );

    canvas.draw(enigma);
    view3d.draw(enigma);

    Scene scene = new Scene(root, 1080, 660);
    var css = getClass().getResource("/styles.css");
    if (css != null) {
      scene.getStylesheets().add(css.toExternalForm());
    }
    stage.setTitle("Enigma Simulator");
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

    Button resetBtn = new Button("Reset Positions");
    resetBtn.setOnAction(e -> {
      enigma.setPositions(0, 0, 0, 1);
      syncPositionBoxes();
      canvas.draw(enigma);
    view3d.draw(enigma);
      updateStatus("Restored starting position.");
    });

    HBox box = new HBox(10,
        styledLabel("Rotors:"), rotor1Box, rotor2Box, rotor3Box,
        styledLabel("Position:"), pos1Box, pos2Box, pos3Box,
        resetBtn
    );
    box.setAlignment(Pos.CENTER_LEFT);
    return box;
  }

  private HBox createPlugboardPane() {
    TextField plugField = new TextField();
    plugField.setPromptText("Letter pairs, e.g. AB CD EF");
    plugField.setPrefWidth(260);
    plugField.setTextFormatter(new TextFormatter<>(change -> {
      change.setText(change.getText().toUpperCase());
      return change;
    }));

    Button applyBtn = new Button("Apply Plugboard");
    applyBtn.setOnAction(e -> {
      String cleaned = plugField.getText().replaceAll("[^A-Z]", "");
      String err = enigma.lacznica.setPairs(cleaned.toCharArray());
      if (err.isEmpty()) {
        updateStatus("Plugboard updated: " + enigma.lacznica.getSwappedPairs());
      } else {
        updateStatus(err);
      }
      canvas.draw(enigma);
    view3d.draw(enigma);
    });

    Button resetPlugBtn = new Button("Reset Plugboard");
    resetPlugBtn.setOnAction(e -> {
      enigma.lacznica.reset();
      plugField.clear();
      canvas.draw(enigma);
    view3d.draw(enigma);
      updateStatus("Plugboard cleared.");
    });

    HBox box = new HBox(10, styledLabel("Plugboard:"), plugField, applyBtn, resetPlugBtn);
    box.setAlignment(Pos.CENTER_LEFT);
    return box;
  }

  private HBox createMainContentPane(Stage stage) {
    inputArea = new TextArea();
    inputArea.setPromptText("Enter text (A-Z)...");
    inputArea.setWrapText(true);
    inputArea.getStyleClass().add("enigma-text-area");

    outputArea = new TextArea();
    outputArea.setPromptText("Encrypted output...");
    outputArea.setEditable(false);
    outputArea.setWrapText(true);
    outputArea.getStyleClass().add("enigma-text-area");

    inputArea.textProperty().addListener((obs, oldText, newText) -> {
      if (updatingText) return;
      if (newText.length() > oldText.length() && newText.startsWith(oldText)) {
        String added = newText.substring(oldText.length()).toUpperCase();
        StringBuilder encrypted = new StringBuilder();
        for (int i = 0; i < added.length(); i++) {
          char c = added.charAt(i);
          if (c >= 'A' && c <= 'Z') {
            encrypted.append(enigma.encode(c));
          }
        }
        if (!encrypted.isEmpty()) {
          outputArea.appendText(encrypted.toString());
          syncPositionBoxes();
          canvas.draw(enigma);
    view3d.draw(enigma);
          updateStatus(enigma.getPositionInfo());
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
          enigma.step(-1);
        }
        String out = outputArea.getText();
        int keep = Math.max(0, out.length() - lettersRemoved);
        outputArea.setText(out.substring(0, keep));
        syncPositionBoxes();
        canvas.draw(enigma);
    view3d.draw(enigma);
        updateStatus(enigma.getPositionInfo());
      }
    });

    Button clearBtn = new Button("Clear Text");
    clearBtn.setOnAction(e -> {
      updatingText = true;
      inputArea.clear();
      outputArea.clear();
      enigma.iloscZnakow = 0;
      updatingText = false;
      canvas.draw(enigma);
      view3d.draw(enigma);
    });

    Button fileEncryptBtn = new Button("Encrypt File...");
    fileEncryptBtn.setOnAction(e -> encryptFromFile(stage));

    Button fileSaveBtn = new Button("Save Output...");
    fileSaveBtn.setOnAction(e -> saveOutputToFile(stage));

    HBox fileButtons = new HBox(10, clearBtn, fileEncryptBtn, fileSaveBtn);

    VBox textPane = new VBox(8,
        styledLabel("Input Text (A-Z):"), inputArea,
        styledLabel("Encrypted Output:"), outputArea,
        fileButtons
    );
    VBox.setVgrow(inputArea, Priority.ALWAYS);
    VBox.setVgrow(outputArea, Priority.ALWAYS);
    textPane.setPrefWidth(420);

    StackPane canvasWrapper = new StackPane(canvas);
    canvas.widthProperty().bind(canvasWrapper.widthProperty());
    canvas.heightProperty().bind(canvasWrapper.heightProperty());

    Tab tab2d = new Tab("2D View", canvasWrapper);
    tab2d.setClosable(false);
    Tab tab3d = new Tab("3D View", view3d);
    tab3d.setClosable(false);

    TabPane viewTabs = new TabPane(tab2d, tab3d);
    HBox.setHgrow(viewTabs, Priority.ALWAYS);

    HBox main = new HBox(14, textPane, viewTabs);
    VBox.setVgrow(main, Priority.ALWAYS);
    return main;
  }

  private Label createStatusBar() {
    statusLabel = styledLabel(enigma.getPositionInfo());
    return statusLabel;
  }

  private void encryptFromFile(Stage stage) {
    FileChooser chooser = new FileChooser();
    chooser.setTitle("Select Input File");
    File inFile = chooser.showOpenDialog(stage);
    if (inFile == null) return;

    chooser.setTitle("Save Encrypted File");
    File outFile = chooser.showSaveDialog(stage);
    if (outFile == null) return;

    try {
      FileHandler.encodeFile(inFile.toPath(), outFile.toPath(), enigma);
      updateStatus("Encrypted file: " + outFile.getName());
    } catch (IOException ex) {
      updateStatus("File error: " + ex.getMessage());
    }
  }

  private void saveOutputToFile(Stage stage) {
    FileChooser chooser = new FileChooser();
    chooser.setTitle("Save Output");
    File outFile = chooser.showSaveDialog(stage);
    if (outFile == null) return;

    try {
      FileHandler.saveText(outFile.toPath(), outputArea.getText());
      updateStatus("Saved output to: " + outFile.getName());
    } catch (IOException ex) {
      updateStatus("Save error: " + ex.getMessage());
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
    enigma.setRotors(
        rotor1Box.getSelectionModel().getSelectedIndex() + 1,
        rotor2Box.getSelectionModel().getSelectedIndex() + 1,
        rotor3Box.getSelectionModel().getSelectedIndex() + 1
    );
    canvas.draw(enigma);
    view3d.draw(enigma);
    updateStatus(enigma.getPositionInfo());
  }

  private void applyPositions() {
    if (updatingText) return;
    enigma.setPositions(
        pos1Box.getSelectionModel().getSelectedIndex(),
        pos2Box.getSelectionModel().getSelectedIndex(),
        pos3Box.getSelectionModel().getSelectedIndex(),
        0
    );
    canvas.draw(enigma);
    view3d.draw(enigma);
    updateStatus(enigma.getPositionInfo());
  }

  private void syncPositionBoxes() {
    updatingText = true;
    pos1Box.getSelectionModel().select(enigma.rotor1.getPosition());
    pos2Box.getSelectionModel().select(enigma.rotor2.getPosition());
    pos3Box.getSelectionModel().select(enigma.rotor3.getPosition());
    updatingText = false;
  }

  private Label styledLabel(String text) {
    Label label = new Label(text);
    label.getStyleClass().add("app-label");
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
