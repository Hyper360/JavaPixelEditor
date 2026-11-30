package com.pixel.editor;

import javafx.event.EventType;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClearCanvasTest {
  @Test
  void clearRemovesAllDrawnPixels() {
    PixelCanvas canvas = new PixelCanvas();
    for (int row = 0; row < canvas.sheet.getRows(); row++) {
      for (int col = 0; col < canvas.sheet.getCols(); col++) {
        canvas.sheet.drawPixel(row, col, Color.BLUE);
      }
    }

    canvas.clearCanvas();

    assertEmpty(canvas);
  }

  @Test
  void clearPreservesDimensions() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.changeSize(3, 5);
    canvas.sheet.drawPixel(2, 4, Color.BLUE);

    canvas.clearCanvas();

    assertEquals(3, canvas.sheet.getRows());
    assertEquals(5, canvas.sheet.getCols());
  }

  @Test
  void clearPreservesSelectedEraser() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.setEditingTool(PixelCanvas.EditingTool.ERASER);

    canvas.clearCanvas();

    canvas.sheet.drawPixel(0, 0, Color.RED);
    press(canvas, 10, 10);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
  }

  @Test
  void clearPreservesPaintColour() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.setPaintColor(Color.ORANGE);

    canvas.clearCanvas();

    press(canvas, 10, 10);
    assertEquals(Color.ORANGE, canvas.sheet.grid[0][0]);
  }

  @Test
  void clearPreservesZoomedAndPannedCoordinates() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.getOnScroll().handle(new ScrollEvent(ScrollEvent.SCROLL,
        0, 0, 0, 0, false, false, false, false, false, false,
        0, 40, 0, 40, ScrollEvent.HorizontalTextScrollUnits.NONE, 0,
        ScrollEvent.VerticalTextScrollUnits.NONE, 0, 0, null));
    canvas.getOnMousePressed().handle(new MouseEvent(MouseEvent.MOUSE_PRESSED,
        100, 100, 100, 100, MouseButton.MIDDLE, 1,
        false, false, false, false, false, true, false, false, false, true, null));
    canvas.getOnMouseDragged().handle(new MouseEvent(MouseEvent.MOUSE_DRAGGED,
        122, 122, 122, 122, MouseButton.MIDDLE, 1,
        false, false, false, false, false, true, false, false, false, true, null));
    canvas.sheet.drawPixel(1, 1, Color.RED);
    canvas.clearCanvas();
    assertEmpty(canvas);
    canvas.setPaintColor(Color.GREEN);
    press(canvas, 55, 55);
    assertEquals(Color.GREEN, canvas.sheet.grid[1][1]);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[2][2]);
  }

  private void assertEmpty(PixelCanvas canvas) {
    for (Color[] row : canvas.sheet.grid) {
      for (Color pixel : row) {
        assertEquals(Color.TRANSPARENT, pixel);
      }
    }
  }

  private void press(PixelCanvas canvas, double x, double y) {
    canvas.getOnMousePressed().handle(mouse(MouseEvent.MOUSE_PRESSED, x, y, true));
  }

  private MouseEvent mouse(EventType<MouseEvent> type, double x, double y, boolean down) {
    return new MouseEvent(type, x, y, x, y, MouseButton.PRIMARY, 1,
        false, false, false, false, down, false, false, false, false, true, null);
  }
}
