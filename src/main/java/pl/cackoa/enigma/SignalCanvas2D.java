package pl.cackoa.enigma;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;

/**
 * Komponent JavaFX Canvas pokazujący stałe okablowanie wirników i reflektora
 * lekką linią oraz animowany przepływ aktywnego sygnału grubszą kolorową linią.
 */
public class SignalCanvas2D extends Canvas {

  private static final int ALPHABET_SIZE = 26;
  private static final long SIGNAL_DURATION_NS = 550_000_000L;
  private static final long ROTOR_ANIM_NS = 220_000_000L;

  private Enigma currentEnigma;
  private boolean hasSignal = false;

  private long signalStartNs = 0;
  private double signalProgress = 1.0;

  private long rotorStartNs = 0;
  private double rotorAnimProgress = 1.0;
  private int prevR1 = 0, prevR2 = 0, prevR3 = 0;
  private int deltaR1 = 0, deltaR2 = 0, deltaR3 = 0;

  private final AnimationTimer timer;

  public SignalCanvas2D(double width, double height) {
    super(width, height);
    widthProperty().addListener(e -> render());
    heightProperty().addListener(e -> render());
    timer = new AnimationTimer() {
      @Override
      public void handle(long now) {
        boolean needsRedraw = false;

        if (signalProgress < 1.0) {
          signalProgress = Math.min(1.0, (now - signalStartNs) / (double) SIGNAL_DURATION_NS);
          needsRedraw = true;
        }
        if (rotorAnimProgress < 1.0) {
          rotorAnimProgress = Math.min(1.0, (now - rotorStartNs) / (double) ROTOR_ANIM_NS);
          needsRedraw = true;
        }

        if (needsRedraw && currentEnigma != null) {
          render();
        } else if (signalProgress >= 1.0 && rotorAnimProgress >= 1.0) {
          stop();
        }
      }
    };
  }

  public void draw(Enigma enigma) {
    if (this.currentEnigma == null) {
      prevR1 = enigma.rotor1.getPosition();
      prevR2 = enigma.rotor2.getPosition();
      prevR3 = enigma.rotor3.getPosition();
      this.currentEnigma = enigma;
      this.hasSignal = false;
      render();
      return;
    }

    int newR1 = enigma.rotor1.getPosition();
    int newR2 = enigma.rotor2.getPosition();
    int newR3 = enigma.rotor3.getPosition();

    deltaR1 = wrapDelta(prevR1, newR1);
    deltaR2 = wrapDelta(prevR2, newR2);
    deltaR3 = wrapDelta(prevR3, newR3);
    boolean rotorChanged = deltaR1 != 0 || deltaR2 != 0 || deltaR3 != 0;

    this.currentEnigma = enigma;
    long now = System.nanoTime();

    if (rotorChanged) {
      rotorStartNs = now;
      rotorAnimProgress = 0.0;
    }

    if (enigma.iloscZnakow > 0) {
      hasSignal = true;
      signalStartNs = now;
      signalProgress = 0.0;
    } else {
      hasSignal = false;
    }

    prevR1 = newR1;
    prevR2 = newR2;
    prevR3 = newR3;

    render();
    if (signalProgress < 1.0 || rotorAnimProgress < 1.0) {
      timer.start();
    }
  }

  private int wrapDelta(int from, int to) {
    int d = (to - from + ALPHABET_SIZE) % ALPHABET_SIZE;
    if (d > ALPHABET_SIZE / 2) d -= ALPHABET_SIZE;
    return d;
  }

  private void render() {
    if (currentEnigma == null) return;

    GraphicsContext gc = getGraphicsContext2D();
    double w = getWidth();
    double h = getHeight();

    gc.setLineCap(StrokeLineCap.ROUND);
    gc.setLineJoin(StrokeLineJoin.ROUND);

    gc.setFill(Color.web("#181825"));
    gc.fillRect(0, 0, w, h);

    double topMargin = 42;
    double bottomMargin = 16;
    double rowHeight = (h - topMargin - bottomMargin) / ALPHABET_SIZE;

    double sx = Math.max(0.5, w / 628.0);
    double xRef = 54 * sx;
    double xR1L = 124 * sx, xR1R = 184 * sx;
    double xR2L = 254 * sx, xR2R = 314 * sx;
    double xR3L = 384 * sx, xR3R = 444 * sx;
    double xPlugL = 514 * sx, xPlugR = 574 * sx;

    drawColumnCard(gc, xRef - 30 * sx, 10, 56 * sx, h - 20, "Ref", null);
    drawColumnCard(gc, xR1L - 18 * sx, 10, 96 * sx, h - 20, "Rotor I", currentEnigma.rotor1.getPositionChar());
    drawColumnCard(gc, xR2L - 18 * sx, 10, 96 * sx, h - 20, "Rotor II", currentEnigma.rotor2.getPositionChar());
    drawColumnCard(gc, xR3L - 18 * sx, 10, 96 * sx, h - 20, "Rotor III", currentEnigma.rotor3.getPositionChar());
    drawColumnCard(gc, xPlugL - 18 * sx, 10, 96 * sx, h - 20, "Plugboard", null);

    int[][] dane = currentEnigma.getDiagramData();

    double easeRotor = 1.0 - Math.pow(1.0 - rotorAnimProgress, 3);
    double remaining = 1.0 - easeRotor;

    int pos1 = currentEnigma.rotor1.getPosition();
    int pos2 = currentEnigma.rotor2.getPosition();
    int pos3 = currentEnigma.rotor3.getPosition();

    // Lekkie linie stałego okablowania wirników (przesuwane z wirnikiem), reflektora i łącznicy
    drawSubtleWiring(gc, dane, 0, pos3, deltaR3 * remaining, xR3R, xR3L, topMargin, h - bottomMargin, rowHeight);
    drawSubtleWiring(gc, dane, 29, pos2, deltaR2 * remaining, xR2R, xR2L, topMargin, h - bottomMargin, rowHeight);
    drawSubtleWiring(gc, dane, 58, pos1, deltaR1 * remaining, xR1R, xR1L, topMargin, h - bottomMargin, rowHeight);
    drawSubtleReflectorWiring(gc, xRef, topMargin, rowHeight);
    drawSubtlePlugboardWiring(gc, xPlugR, xPlugL, topMargin, rowHeight);

    gc.setFont(Font.font("Monospaced", FontWeight.NORMAL, 11.5));
    for (int i = 0; i < ALPHABET_SIZE; i++) {
      double y = topMargin + i * rowHeight + rowHeight * 0.68;
      gc.setFill(Color.web("#7f849c"));
      gc.fillText(String.valueOf((char) ('A' + i)), xRef - 4, y);
      String lPlug = String.valueOf((char) ('A' + i));
      gc.fillText(lPlug, xPlugL - 4, y);
      gc.fillText(lPlug, xPlugR - 4, y);
    }

    drawScrollingRotorLetters(gc, pos1, deltaR1 * remaining, xR1L, xR1R, topMargin, h - bottomMargin, rowHeight);
    drawScrollingRotorLetters(gc, pos2, deltaR2 * remaining, xR2L, xR2R, topMargin, h - bottomMargin, rowHeight);
    drawScrollingRotorLetters(gc, pos3, deltaR3 * remaining, xR3L, xR3R, topMargin, h - bottomMargin, rowHeight);

    if (!hasSignal) return;

    int r3FwdIn = dane[26][0], r3FwdOut = dane[26][1];
    int r3BwdIn = dane[27][0], r3BwdOut = dane[27][1];

    int r2FwdIn = dane[29 + 26][0], r2FwdOut = dane[29 + 26][1];
    int r2BwdIn = dane[29 + 27][0], r2BwdOut = dane[29 + 27][1];

    int r1FwdIn = dane[58 + 26][0], r1FwdOut = dane[58 + 26][1];
    int r1BwdIn = dane[58 + 27][0], r1BwdOut = dane[58 + 27][1];

    int plugFwdIn = dane[87][0], plugFwdOut = dane[87][1];
    int plugBwdIn = dane[88][0], plugBwdOut = dane[88][1];
    int refIn = dane[89][0], refOut = dane[89][1];

    List<Segment> path = new ArrayList<>();
    Color fwdColor = Color.web("#89b4fa");
    Color refColor = Color.web("#f38ba8");
    Color bwdColor = Color.web("#fab387");
    Color outColor = Color.web("#a6e3a1");

    path.add(new Segment(xPlugR, yOf(plugFwdIn, topMargin, rowHeight), xPlugL, yOf(plugFwdOut, topMargin, rowHeight), fwdColor));
    path.add(new Segment(xPlugL, yOf(plugFwdOut, topMargin, rowHeight), xR3R, yOf(r3FwdIn, topMargin, rowHeight), fwdColor));
    path.add(new Segment(xR3R, yOf(r3FwdIn, topMargin, rowHeight), xR3L, yOf(r3FwdOut, topMargin, rowHeight), fwdColor));
    path.add(new Segment(xR3L, yOf(r3FwdOut, topMargin, rowHeight), xR2R, yOf(r2FwdIn, topMargin, rowHeight), fwdColor));
    path.add(new Segment(xR2R, yOf(r2FwdIn, topMargin, rowHeight), xR2L, yOf(r2FwdOut, topMargin, rowHeight), fwdColor));
    path.add(new Segment(xR2L, yOf(r2FwdOut, topMargin, rowHeight), xR1R, yOf(r1FwdIn, topMargin, rowHeight), fwdColor));
    path.add(new Segment(xR1R, yOf(r1FwdIn, topMargin, rowHeight), xR1L, yOf(r1FwdOut, topMargin, rowHeight), fwdColor));
    path.add(new Segment(xR1L, yOf(r1FwdOut, topMargin, rowHeight), xRef - 6, yOf(refIn, topMargin, rowHeight), fwdColor));

    path.add(new Segment(xRef, yOf(refIn, topMargin, rowHeight), xRef, yOf(refOut, topMargin, rowHeight), refColor));

    path.add(new Segment(xRef - 6, yOf(refOut, topMargin, rowHeight), xR1L, yOf(r1BwdIn, topMargin, rowHeight), bwdColor));
    path.add(new Segment(xR1L, yOf(r1BwdIn, topMargin, rowHeight), xR1R, yOf(r1BwdOut, topMargin, rowHeight), bwdColor));
    path.add(new Segment(xR1R, yOf(r1BwdOut, topMargin, rowHeight), xR2L, yOf(r2BwdIn, topMargin, rowHeight), bwdColor));
    path.add(new Segment(xR2L, yOf(r2BwdIn, topMargin, rowHeight), xR2R, yOf(r2BwdOut, topMargin, rowHeight), bwdColor));
    path.add(new Segment(xR2R, yOf(r2BwdOut, topMargin, rowHeight), xR3L, yOf(r3BwdIn, topMargin, rowHeight), bwdColor));
    path.add(new Segment(xR3L, yOf(r3BwdIn, topMargin, rowHeight), xR3R, yOf(r3BwdOut, topMargin, rowHeight), bwdColor));
    path.add(new Segment(xR3R, yOf(r3BwdOut, topMargin, rowHeight), xPlugL, yOf(plugBwdIn, topMargin, rowHeight), bwdColor));
    path.add(new Segment(xPlugL, yOf(plugBwdIn, topMargin, rowHeight), xPlugR, yOf(plugBwdOut, topMargin, rowHeight), outColor));

    double eased = signalProgress < 0.5
        ? 2 * signalProgress * signalProgress
        : 1 - Math.pow(-2 * signalProgress + 2, 2) / 2;

    double currentPos = eased * path.size();
    for (int i = 0; i < path.size(); i++) {
      double segProgress = Math.max(0.0, Math.min(1.0, currentPos - i));
      if (segProgress <= 0.0) break;
      drawSmoothCurve(gc, path.get(i), segProgress);
    }

    highlightLetter(gc, xPlugR, plugFwdIn, topMargin, rowHeight, fwdColor);
    if (signalProgress > 0.9) {
      highlightLetter(gc, xPlugR, plugBwdOut, topMargin, rowHeight, outColor);
    }
  }

  private void drawScrollingRotorLetters(GraphicsContext gc, int pos, double shiftRows, double xL, double xR,
                                         double topY, double bottomY, double rowHeight) {
    gc.save();
    gc.beginPath();
    gc.rect(xL - 14, topY - 4, (xR - xL) + 28, (bottomY - topY) + 8);
    gc.clip();

    gc.setFill(Color.web("#7f849c"));
    gc.setFont(Font.font("Monospaced", FontWeight.NORMAL, 11.5));
    double shiftPx = shiftRows * rowHeight;

    for (int i = -1; i <= ALPHABET_SIZE; i++) {
      int letterIdx = ((pos + i) % ALPHABET_SIZE + ALPHABET_SIZE) % ALPHABET_SIZE;
      String letter = String.valueOf((char) ('A' + letterIdx));
      double y = topY + i * rowHeight + rowHeight * 0.68 + shiftPx;
      gc.fillText(letter, xL - 4, y);
      gc.fillText(letter, xR - 4, y);
    }
    gc.restore();
  }

  private void drawSubtleWiring(GraphicsContext gc, int[][] dane, int offset, int pos, double shiftRows,
                                double xRight, double xLeft, double topMargin, double bottomY, double rowHeight) {
    gc.save();
    gc.beginPath();
    gc.rect(xLeft - 4, topMargin - 4, (xRight - xLeft) + 8, (bottomY - topMargin) + 8);
    gc.clip();

    gc.setStroke(Color.web("#585b70", 0.35));
    gc.setLineWidth(0.9);
    double shiftPx = shiftRows * rowHeight;
    double cx = (xRight + xLeft) * 0.5;

    for (int i = 0; i < ALPHABET_SIZE; i++) {
      int rowIn = (dane[offset + i][0] - pos + ALPHABET_SIZE) % ALPHABET_SIZE;
      int rowOut = (dane[offset + i][1] - pos + ALPHABET_SIZE) % ALPHABET_SIZE;
      double y1 = yOf(rowIn, topMargin, rowHeight) + shiftPx;
      double y2 = yOf(rowOut, topMargin, rowHeight) + shiftPx;
      gc.beginPath();
      gc.moveTo(xRight - 6, y1);
      gc.bezierCurveTo(cx, y1, cx, y2, xLeft + 6, y2);
      gc.stroke();
    }
    gc.restore();
  }

  private void drawSubtleReflectorWiring(GraphicsContext gc, double xRef, double topMargin, double rowHeight) {
    gc.setStroke(Color.web("#585b70", 0.4));
    gc.setLineWidth(0.9);
    char[][] styki = currentEnigma.reflektor.styki;
    for (int i = 0; i < ALPHABET_SIZE; i++) {
      int outIdx = styki[i][1] - 'A';
      if (i < outIdx) {
        double y1 = yOf(i, topMargin, rowHeight);
        double y2 = yOf(outIdx, topMargin, rowHeight);
        double arcX = xRef - 34 - (outIdx - i) * 0.6;
        gc.beginPath();
        gc.moveTo(xRef - 6, y1);
        gc.bezierCurveTo(arcX, y1, arcX, y2, xRef - 6, y2);
        gc.stroke();
      }
    }
  }

  private void drawSubtlePlugboardWiring(GraphicsContext gc, double xRight, double xLeft, double topMargin, double rowHeight) {
    gc.setStroke(Color.web("#585b70", 0.35));
    gc.setLineWidth(0.9);
    char[][] styki = currentEnigma.lacznica.getWiring();
    for (int i = 0; i < ALPHABET_SIZE; i++) {
      int outIdx = styki[i][1] - 'A';
      double y1 = yOf(i, topMargin, rowHeight);
      double y2 = yOf(outIdx, topMargin, rowHeight);
      double cx = (xRight + xLeft) * 0.5;
      gc.beginPath();
      gc.moveTo(xRight - 6, y1);
      gc.bezierCurveTo(cx, y1, cx, y2, xLeft + 6, y2);
      gc.stroke();
    }
  }

  private void drawColumnCard(GraphicsContext gc, double x, double y, double w, double h, String title, Character pos) {
    gc.setFill(Color.web("#1e1e2e"));
    gc.fillRoundRect(x, y, w, h, 10, 10);
    gc.setStroke(Color.web("#313244"));
    gc.setLineWidth(1.0);
    gc.strokeRoundRect(x, y, w, h, 10, 10);

    gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
    gc.setFill(Color.web("#cdd6f4"));
    String header = pos != null ? title + " (" + pos + ")" : title;
    gc.fillText(header, x + 8, y + 18);
  }

  private void highlightLetter(GraphicsContext gc, double x, int idx, double topMargin, double rowHeight, Color color) {
    double y = topMargin + idx * rowHeight + rowHeight * 0.68;
    gc.setFill(color);
    gc.setFont(Font.font("Monospaced", FontWeight.BOLD, 12.5));
    gc.fillText(String.valueOf((char) ('A' + idx)), x - 4, y);
  }

  private void drawSmoothCurve(GraphicsContext gc, Segment seg, double t) {
    boolean isReflectorArc = Math.abs(seg.x1 - seg.x2) < 1.0;
    double startX = isReflectorArc ? seg.x1 - 6 : seg.x1;
    double endX = isReflectorArc ? seg.x2 - 6 : seg.x2;
    double cx1 = isReflectorArc ? seg.x1 - 38 : (seg.x1 + seg.x2) * 0.5;
    double cy1 = seg.y1;
    double cx2 = isReflectorArc ? seg.x1 - 38 : (seg.x1 + seg.x2) * 0.5;
    double cy2 = seg.y2;

    gc.setStroke(seg.color);
    gc.setLineWidth(2.8);

    if (t >= 0.999) {
      gc.beginPath();
      gc.moveTo(startX, seg.y1);
      gc.bezierCurveTo(cx1, cy1, cx2, cy2, endX, seg.y2);
      gc.stroke();
    } else {
      int steps = 16;
      gc.beginPath();
      gc.moveTo(startX, seg.y1);
      double lastX = startX, lastY = seg.y1;
      for (int s = 1; s <= steps; s++) {
        double u = (s / (double) steps) * t;
        double omt = 1.0 - u;
        lastX = omt * omt * omt * startX
            + 3 * omt * omt * u * cx1
            + 3 * omt * u * u * cx2
            + u * u * u * endX;
        lastY = omt * omt * omt * seg.y1
            + 3 * omt * omt * u * cy1
            + 3 * omt * u * u * cy2
            + u * u * u * seg.y2;
        gc.lineTo(lastX, lastY);
      }
      gc.stroke();

      gc.setFill(Color.WHITE);
      gc.fillOval(lastX - 3.5, lastY - 3.5, 7, 7);
    }
  }

  private double yOf(int idx, double topMargin, double rowHeight) {
    return topMargin + idx * rowHeight + rowHeight * 0.48;
  }

  private record Segment(double x1, double y1, double x2, double y2, Color color) {}
}
