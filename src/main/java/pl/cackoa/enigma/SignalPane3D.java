package pl.cackoa.enigma;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Point3D;
import javafx.scene.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Cylinder;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.Sphere;
import javafx.scene.shape.TriangleMesh;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

/**
 * Widok 3D maszyny Enigma w JavaFX: pięć walców (Reflektor, Wirniki I-III, Łącznica)
 * z płynnym obrotem wirników, ścieżką sygnału oraz obsługą kamery myszką.
 */
public class SignalPane3D extends StackPane {

  private static final int ALPHABET_SIZE = 26;
  private static final double STEP_ANGLE = 360.0 / ALPHABET_SIZE;
  private static final double RADIUS = 75.0;
  private static final double HEIGHT = 48.0;

  private final Group world = new Group();
  private final Group signalGroup = new Group();

  private final Rotate r1Rotate = new Rotate(0, Rotate.Y_AXIS);
  private final Rotate r2Rotate = new Rotate(0, Rotate.Y_AXIS);
  private final Rotate r3Rotate = new Rotate(0, Rotate.Y_AXIS);

  private final Rotate cameraRotX = new Rotate(-15, Rotate.X_AXIS);
  private final Rotate cameraRotY = new Rotate(20, Rotate.Y_AXIS);
  private final PerspectiveCamera camera = new PerspectiveCamera(true);

  private double anchorX, anchorY;

  public SignalPane3D(double width, double height) {
    setPrefSize(width, height);
    setStyle("-fx-background-color: linear-gradient(to bottom, #0f172a, #1e293b);");

    SubScene subScene = new SubScene(buildSceneRoot(), width, height, true, SceneAntialiasing.BALANCED);
    subScene.setFill(Color.web("#0f172a"));
    subScene.setCamera(camera);

    subScene.widthProperty().bind(widthProperty());
    subScene.heightProperty().bind(heightProperty());

    setupMouseControls(subScene);
    getChildren().add(subScene);
  }

  private Group buildSceneRoot() {
    Group root = new Group();

    // Kamera
    camera.setNearClip(0.1);
    camera.setFarClip(2000.0);
    camera.setTranslateZ(-480);

    Group cameraPivot = new Group(camera);
    cameraPivot.getTransforms().addAll(cameraRotY, cameraRotX);
    root.getChildren().add(cameraPivot);

    // Oświetlenie
    AmbientLight ambient = new AmbientLight(Color.color(0.55, 0.55, 0.62));
    PointLight keyLight = new PointLight(Color.WHITE);
    keyLight.setTranslateX(180);
    keyLight.setTranslateY(-220);
    keyLight.setTranslateZ(-320);
    root.getChildren().addAll(ambient, keyLight);

    // Tekstura liter A-Z na obwodzie walców
    WritableImage alphabetTexture = createAlphabetTexture();

    // 5 walców ułożonych wzdłuż osi X (od lewej: Reflektor, R1, R2, R3, Łącznica)
    Group refCyl = createDrum(RADIUS, HEIGHT * 0.8, Color.web("#45475a"), alphabetTexture);
    refCyl.setTranslateX(-170);

    Group r1Cyl = createDrum(RADIUS, HEIGHT, Color.web("#585b70"), alphabetTexture);
    r1Cyl.setTranslateX(-85);
    r1Cyl.getTransforms().add(r1Rotate);

    Group r2Cyl = createDrum(RADIUS, HEIGHT, Color.web("#585b70"), alphabetTexture);
    r2Cyl.setTranslateX(0);
    r2Cyl.getTransforms().add(r2Rotate);

    Group r3Cyl = createDrum(RADIUS, HEIGHT, Color.web("#585b70"), alphabetTexture);
    r3Cyl.setTranslateX(85);
    r3Cyl.getTransforms().add(r3Rotate);

    Group plugCyl = createDrum(RADIUS, HEIGHT * 0.8, Color.web("#313244"), alphabetTexture);
    plugCyl.setTranslateX(170);

    // Najpierw signalGroup (nieprzezroczysty), potem półprzezroczyste walce, aby sygnał był widoczny w środku
    world.getChildren().addAll(signalGroup, refCyl, r1Cyl, r2Cyl, r3Cyl, plugCyl);
    root.getChildren().add(world);

    return root;
  }

  private Group createDrum(double radius, double height, Color baseColor, WritableImage texture) {
    // Otwarty walec (sama powierzchnia boczna) z teksturą alfabetu — brak tekstu na płaskich bokach
    MeshView sideWall = createOpenCylinder(radius, height, 52);
    sideWall.getTransforms().add(new Rotate(180, Rotate.Y_AXIS));
    Color translucent = Color.color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 0.55);
    PhongMaterial mat = new PhongMaterial(translucent);
    mat.setDiffuseMap(texture);
    mat.setSpecularColor(Color.web("#cdd6f4"));
    mat.setSpecularPower(24);
    sideWall.setMaterial(mat);

    // Gładkie, półprzezroczyste ścianki boczne bez żadnego tekstu
    Cylinder caps = new Cylinder(radius - 0.5, height - 0.2, 52);
    Color capTranslucent = Color.color(baseColor.darker().getRed(), baseColor.darker().getGreen(), baseColor.darker().getBlue(), 0.45);
    PhongMaterial capMat = new PhongMaterial(capTranslucent);
    capMat.setSpecularColor(Color.web("#cdd6f4"));
    caps.setMaterial(capMat);

    Group drum = new Group(caps, sideWall);
    drum.getTransforms().add(new Rotate(90, Rotate.Z_AXIS));
    return drum;
  }

  private MeshView createOpenCylinder(double radius, double height, int divisions) {
    TriangleMesh mesh = new TriangleMesh();
    double halfH = height / 2.0;

    for (int i = 0; i <= divisions; i++) {
      double angle = 2.0 * Math.PI * i / divisions;
      float x = (float) (radius * Math.sin(angle));
      float z = (float) (radius * Math.cos(angle));
      mesh.getPoints().addAll(x, (float) -halfH, z);
      mesh.getPoints().addAll(x, (float) halfH, z);

      float u = 1.0f - (float) i / divisions;
      mesh.getTexCoords().addAll(u, 0f, u, 1f);
    }

    for (int i = 0; i < divisions; i++) {
      int p0 = i * 2;
      int p1 = p0 + 1;
      int p2 = p0 + 2;
      int p3 = p0 + 3;
      mesh.getFaces().addAll(
          p0, p0, p2, p2, p1, p1,
          p2, p2, p3, p3, p1, p1
      );
    }

    return new MeshView(mesh);
  }

  private WritableImage createAlphabetTexture() {
    int texW = 520;
    int texH = 96;
    Canvas c = new Canvas(texW, texH);
    GraphicsContext gc = c.getGraphicsContext2D();

    gc.setFill(Color.web("#313244"));
    gc.fillRect(0, 0, texW, texH);

    double stepW = (double) texW / ALPHABET_SIZE;
    gc.setFont(Font.font("Monospaced", FontWeight.BOLD, 16));
    for (int i = 0; i < ALPHABET_SIZE; i++) {
      double x = i * stepW;
      gc.setStroke(Color.web("#45475a"));
      gc.strokeLine(x, 0, x, texH);
      gc.setFill(Color.web("#cdd6f4"));
      gc.fillText(String.valueOf((char) ('A' + i)), x + 4, texH * 0.56);
    }

    return c.snapshot(null, null);
  }

  public void draw(Enigma enigma) {
    // Płynna animacja obrotu wirników
    Timeline timeline = new Timeline(
        new KeyFrame(Duration.millis(240),
            new KeyValue(r1Rotate.angleProperty(), enigma.rotor1.getPosition() * STEP_ANGLE, Interpolator.EASE_BOTH),
            new KeyValue(r2Rotate.angleProperty(), enigma.rotor2.getPosition() * STEP_ANGLE, Interpolator.EASE_BOTH),
            new KeyValue(r3Rotate.angleProperty(), enigma.rotor3.getPosition() * STEP_ANGLE, Interpolator.EASE_BOTH)
        )
    );
    timeline.play();

    signalGroup.getChildren().clear();
    if (enigma.iloscZnakow <= 0) return;

    int[][] dane = enigma.getDiagramData();
    int r3FwdIn = dane[26][0], r3FwdOut = dane[26][1];
    int r3BwdIn = dane[27][0], r3BwdOut = dane[27][1];
    int r2FwdIn = dane[29 + 26][0], r2FwdOut = dane[29 + 26][1];
    int r2BwdIn = dane[29 + 27][0], r2BwdOut = dane[29 + 27][1];
    int r1FwdIn = dane[58 + 26][0], r1FwdOut = dane[58 + 26][1];
    int r1BwdIn = dane[58 + 27][0], r1BwdOut = dane[58 + 27][1];
    int plugFwdIn = dane[87][0], plugFwdOut = dane[87][1];
    int plugBwdIn = dane[88][0], plugBwdOut = dane[88][1];
    int refIn = dane[89][0], refOut = dane[89][1];

    Color fwd = Color.web("#89b4fa");
    Color ref = Color.web("#f38ba8");
    Color bwd = Color.web("#fab387");
    Color out = Color.web("#a6e3a1");

    // Punkty na brzegach walców (prawy brzeg = centerX + halfW, lewy brzeg = centerX - halfW)
    double r = RADIUS + 4;
    double halfDrum = HEIGHT * 0.5;
    double halfEnd = HEIGHT * 0.4;

    Point3D pPlugIn = pointOnDrum(170 + halfEnd, plugFwdIn, r);
    Point3D pPlugOut = pointOnDrum(170 - halfEnd, plugFwdOut, r);
    Point3D pR3FwdIn = pointOnDrum(85 + halfDrum, r3FwdIn, r);
    Point3D pR3FwdOut = pointOnDrum(85 - halfDrum, r3FwdOut, r);
    Point3D pR2FwdIn = pointOnDrum(0 + halfDrum, r2FwdIn, r);
    Point3D pR2FwdOut = pointOnDrum(0 - halfDrum, r2FwdOut, r);
    Point3D pR1FwdIn = pointOnDrum(-85 + halfDrum, r1FwdIn, r);
    Point3D pR1FwdOut = pointOnDrum(-85 - halfDrum, r1FwdOut, r);
    Point3D pRefIn = pointOnDrum(-170 + halfEnd, refIn, r);
    Point3D pRefOut = pointOnDrum(-170 + halfEnd, refOut, r);

    Point3D pR1BwdIn = pointOnDrum(-85 - halfDrum, r1BwdIn, r);
    Point3D pR1BwdOut = pointOnDrum(-85 + halfDrum, r1BwdOut, r);
    Point3D pR2BwdIn = pointOnDrum(0 - halfDrum, r2BwdIn, r);
    Point3D pR2BwdOut = pointOnDrum(0 + halfDrum, r2BwdOut, r);
    Point3D pR3BwdIn = pointOnDrum(85 - halfDrum, r3BwdIn, r);
    Point3D pR3BwdOut = pointOnDrum(85 + halfDrum, r3BwdOut, r);
    Point3D pPlugBwdIn = pointOnDrum(170 - halfEnd, plugBwdIn, r);
    Point3D pPlugBwdOut = pointOnDrum(170 + halfEnd, plugBwdOut, r);

    java.util.List<javafx.scene.Node> segments = new java.util.ArrayList<>();
    segments.add(addConnection(pPlugIn, pPlugOut, fwd));
    segments.add(addConnection(pPlugOut, pR3FwdIn, fwd));
    segments.add(addConnection(pR3FwdIn, pR3FwdOut, fwd));
    segments.add(addConnection(pR3FwdOut, pR2FwdIn, fwd));
    segments.add(addConnection(pR2FwdIn, pR2FwdOut, fwd));
    segments.add(addConnection(pR2FwdOut, pR1FwdIn, fwd));
    segments.add(addConnection(pR1FwdIn, pR1FwdOut, fwd));
    segments.add(addConnection(pR1FwdOut, pRefIn, fwd));

    segments.add(addConnection(pRefIn, pRefOut, ref));

    segments.add(addConnection(pRefOut, pR1BwdIn, bwd));
    segments.add(addConnection(pR1BwdIn, pR1BwdOut, bwd));
    segments.add(addConnection(pR1BwdOut, pR2BwdIn, bwd));
    segments.add(addConnection(pR2BwdIn, pR2BwdOut, bwd));
    segments.add(addConnection(pR2BwdOut, pR3BwdIn, bwd));
    segments.add(addConnection(pR3BwdIn, pR3BwdOut, bwd));
    segments.add(addConnection(pR3BwdOut, pPlugBwdIn, bwd));
    segments.add(addConnection(pPlugBwdIn, pPlugBwdOut, out));

    addNode(pPlugIn, fwd);
    Sphere outNode = addNode(pPlugBwdOut, out);
    outNode.setVisible(false);

    Timeline signalAnim = new Timeline();
    double stepMs = 32.0;
    for (int i = 0; i < segments.size(); i++) {
      javafx.scene.Node seg = segments.get(i);
      if (seg != null) {
        seg.setVisible(false);
        signalAnim.getKeyFrames().add(
            new KeyFrame(Duration.millis((i + 1) * stepMs), new KeyValue(seg.visibleProperty(), true))
        );
      }
    }
    signalAnim.getKeyFrames().add(
        new KeyFrame(Duration.millis((segments.size() + 1) * stepMs), new KeyValue(outNode.visibleProperty(), true))
    );
    signalAnim.play();
  }

  private Point3D pointOnDrum(double x, int index, double radius) {
    double angleRad = Math.toRadians((index + 0.5) * STEP_ANGLE);
    double y = radius * Math.sin(angleRad);
    double z = -radius * Math.cos(angleRad);
    return new Point3D(x, y, z);
  }

  private Sphere addNode(Point3D p, Color color) {
    Sphere s = new Sphere(4.5);
    s.setMaterial(new PhongMaterial(color));
    s.setTranslateX(p.getX());
    s.setTranslateY(p.getY());
    s.setTranslateZ(p.getZ());
    signalGroup.getChildren().add(s);
    return s;
  }

  private Cylinder addConnection(Point3D a, Point3D b, Color color) {
    Point3D diff = b.subtract(a);
    double len = diff.magnitude();
    if (len < 0.001) return null;

    Point3D mid = a.midpoint(b);
    Cylinder line = new Cylinder(1.6, len);
    line.setMaterial(new PhongMaterial(color));
    line.setTranslateX(mid.getX());
    line.setTranslateY(mid.getY());
    line.setTranslateZ(mid.getZ());

    Point3D yAxis = new Point3D(0, 1, 0);
    Point3D axis = yAxis.crossProduct(diff);
    double angle = Math.acos(Math.max(-1.0, Math.min(1.0, yAxis.normalize().dotProduct(diff.normalize()))));
    if (axis.magnitude() > 0.0001) {
      line.getTransforms().add(new Rotate(Math.toDegrees(angle), axis));
    }

    signalGroup.getChildren().add(line);
    return line;
  }

  private void setupMouseControls(SubScene subScene) {
    subScene.setOnMousePressed(e -> {
      anchorX = e.getSceneX();
      anchorY = e.getSceneY();
    });

    subScene.setOnMouseDragged(e -> {
      double dx = e.getSceneX() - anchorX;
      double dy = e.getSceneY() - anchorY;
      cameraRotY.setAngle(cameraRotY.getAngle() + dx * 0.4);
      cameraRotX.setAngle(Math.max(-80, Math.min(80, cameraRotX.getAngle() - dy * 0.4)));
      anchorX = e.getSceneX();
      anchorY = e.getSceneY();
    });

    subScene.setOnScroll(e -> {
      double z = camera.getTranslateZ() + e.getDeltaY() * 0.8;
      camera.setTranslateZ(Math.max(-900, Math.min(-220, z)));
    });
  }
}
