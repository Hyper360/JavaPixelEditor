package com.pixel.editor;

import javafx.event.EventType;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EraserTest {
  @Test
  void eraserErasesDrawnColour() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.setPaintColor(Color.RED);
    press(canvas, 10, 10);
    press(canvas, 30, 10);
    press(canvas, 10, 30);
    assertEquals(Color.RED, canvas.sheet.grid[0][0]);
    assertEquals(Color.RED, canvas.sheet.grid[0][1]);
    assertEquals(Color.RED, canvas.sheet.grid[1][0]);

    canvas.setEditingTool(PixelCanvas.EditingTool.ERASER);
    press(canvas, 10, 10);
    canvas.getOnMouseDragged().handle(mouse(MouseEvent.MOUSE_DRAGGED, 30, 10, true));

    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][1]);
    assertEquals(Color.RED, canvas.sheet.grid[1][0]);
  }

  @Test
  void eraserErasesDifferentColours() {
    PixelCanvas canvas = new PixelCanvas();
    Color[] colours = {Color.RED, Color.BLUE, Color.GREEN};
    for (int col = 0; col < colours.length; col++) {
      canvas.setPaintColor(colours[col]);
      press(canvas, col * 20 + 10, 10);
      assertEquals(colours[col], canvas.sheet.grid[0][col]);
    }

    canvas.setEditingTool(PixelCanvas.EditingTool.ERASER);
    for (int col = 0; col < colours.length; col++) {
      press(canvas, col * 20 + 10, 10);
      assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][col]);
    }
  }

  @Test
  void eraserErasesDrawnOverColourWithoutRestoringPreviousColour() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.setPaintColor(Color.RED);
    press(canvas, 10, 10);
    assertEquals(Color.RED, canvas.sheet.grid[0][0]);

    canvas.setPaintColor(Color.BLUE);
    press(canvas, 10, 10);
    assertEquals(Color.BLUE, canvas.sheet.grid[0][0]);

    canvas.setEditingTool(PixelCanvas.EditingTool.ERASER);
    press(canvas, 10, 10);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
  }

  @Test
  void eraserUsesZoomedAndPannedCoordinates() {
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
    canvas.sheet.drawPixel(2, 2, Color.BLUE);
    canvas.setEditingTool(PixelCanvas.EditingTool.ERASER);

    press(canvas, 55, 55);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[1][1]);
    assertEquals(Color.BLUE, canvas.sheet.grid[2][2]);
  }

  @Test
  void rightClickStillErasesWithPencilSelected() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.drawPixel(0, 0, Color.RED);
    canvas.getOnMousePressed().handle(new MouseEvent(MouseEvent.MOUSE_PRESSED,
        10, 10, 10, 10, MouseButton.SECONDARY, 1,
        false, false, false, false, false, false, true, false, false, true, null));
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
  }

  private void press(PixelCanvas canvas, double x, double y) {
    canvas.getOnMousePressed().handle(mouse(MouseEvent.MOUSE_PRESSED, x, y, true));
  }

  private MouseEvent mouse(EventType<MouseEvent> type, double x, double y, boolean down) {
    return new MouseEvent(type, x, y, x, y, MouseButton.PRIMARY, 1,
        false, false, false, false, down, false, false, false, false, true, null);
  }
}
