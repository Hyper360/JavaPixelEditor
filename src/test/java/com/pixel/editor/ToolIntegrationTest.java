package com.pixel.editor;

import javafx.event.EventType;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToolIntegrationTest {
  @Test
  void rectangleCommitsOnReleaseAndLeavesOtherPixelsUntouched() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.setPaintColor(Color.RED);
    canvas.setEditingTool(PixelCanvas.EditingTool.RECTANGLE);
    press(canvas, 30, 30);
    drag(canvas, 70, 50);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[1][1]);
    release(canvas, 70, 50);
    for (int row = 1; row <= 2; row++) {
      for (int col = 1; col <= 3; col++) {
        assertEquals(Color.RED, canvas.sheet.grid[row][col]);
      }
    }
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[3][3]);
  }

  @Test
  void circleFillsItsCenterWithoutFillingBoundingBoxCorners() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.setPaintColor(Color.BLUE);
    canvas.setEditingTool(PixelCanvas.EditingTool.CIRCLE);
    press(canvas, 10, 10);
    drag(canvas, 90, 90);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[2][2]);
    release(canvas, 90, 90);
    assertEquals(Color.BLUE, canvas.sheet.grid[2][2]);
    assertEquals(Color.BLUE, canvas.sheet.grid[0][2]);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[4][4]);
  }

  @Test
  void shapesClampDragToGridBounds() {
    for (PixelCanvas.EditingTool tool : new PixelCanvas.EditingTool[] {
        PixelCanvas.EditingTool.RECTANGLE, PixelCanvas.EditingTool.CIRCLE}) {
      PixelCanvas canvas = new PixelCanvas();
      canvas.sheet.changeSize(4, 4);
      canvas.setPaintColor(Color.RED);
      canvas.setEditingTool(tool);
      press(canvas, 10, 10);
      drag(canvas, 100, 100);
      release(canvas, 100, 100);
      assertEquals(Color.RED, canvas.sheet.grid[2][3]);
      assertEquals(Color.RED, canvas.sheet.grid[1][1]);
    }
  }

  @Test
  void shapesDoNotStartOutsideGrid() {
    for (PixelCanvas.EditingTool tool : new PixelCanvas.EditingTool[] {
        PixelCanvas.EditingTool.RECTANGLE, PixelCanvas.EditingTool.CIRCLE}) {
      PixelCanvas canvas = new PixelCanvas();
      canvas.sheet.changeSize(4, 4);
      canvas.setPaintColor(Color.RED);
      canvas.setEditingTool(tool);
      press(canvas, 100, 10);
      drag(canvas, 30, 30);
      release(canvas, 30, 30);
      assertEquals(Color.TRANSPARENT, canvas.sheet.grid[1][1]);
    }
  }

  @Test
  void eyedropperColorCanBeUsedByLineAndBucketTools() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.drawPixel(0, 0, Color.RED);
    canvas.setEditingTool(PixelCanvas.EditingTool.EYEDROPPER);
    press(canvas, 10, 10);
    canvas.setEditingTool(PixelCanvas.EditingTool.LINE);
    press(canvas, 30, 30);
    release(canvas, 70, 30);
    assertEquals(Color.RED, canvas.sheet.grid[1][1]);
    assertEquals(Color.RED, canvas.sheet.grid[1][2]);
    assertEquals(Color.RED, canvas.sheet.grid[1][3]);
    canvas.setEditingTool(PixelCanvas.EditingTool.BUCKET_FILL);
    press(canvas, 110, 110);
    assertEquals(Color.RED, canvas.sheet.grid[5][5]);
    canvas.setEditingTool(PixelCanvas.EditingTool.DARKEN);
    press(canvas, 110, 110);
    assertTrue(canvas.sheet.grid[5][5].getRed() < 1);
    canvas.setEditingTool(PixelCanvas.EditingTool.LIGHTEN);
    press(canvas, 110, 110);
    assertEquals(1.0, canvas.sheet.grid[5][5].getRed(), 0.000001);
    assertEquals(0.1, canvas.sheet.grid[5][5].getGreen(), 0.000001);
    assertEquals(0.1, canvas.sheet.grid[5][5].getBlue(), 0.000001);
  }

  @Test
  void eyedropperIgnoresCoordinatesOutsideGrid() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.changeSize(4, 4);
    canvas.sheet.drawPixel(0, 0, Color.RED);
    canvas.setPaintColor(Color.BLUE);
    canvas.setEditingTool(PixelCanvas.EditingTool.EYEDROPPER);
    press(canvas, 100, 10);
    canvas.setEditingTool(PixelCanvas.EditingTool.PENCIL);
    press(canvas, 30, 30);
    assertEquals(Color.BLUE, canvas.sheet.grid[1][1]);
  }

  @Test
  void switchingToolsCancelsAnUncommittedShapeOrLine() {
    for (PixelCanvas.EditingTool tool : new PixelCanvas.EditingTool[] {
        PixelCanvas.EditingTool.RECTANGLE, PixelCanvas.EditingTool.LINE}) {
      PixelCanvas canvas = new PixelCanvas();
      canvas.setEditingTool(tool);
      press(canvas, 10, 10);
      canvas.setEditingTool(PixelCanvas.EditingTool.PENCIL);
      release(canvas, 70, 70);
      assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
      assertEquals(Color.TRANSPARENT, canvas.sheet.grid[3][3]);
    }
  }

  @Test
  void pencilIgnoresCoordinatesJustOutsideTheGrid() {
    PixelCanvas canvas = new PixelCanvas();
    press(canvas, -1, 10);
    press(canvas, 10, -1);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
  }

  private void press(PixelCanvas canvas, double x, double y) {
    canvas.getOnMousePressed().handle(mouse(MouseEvent.MOUSE_PRESSED, x, y, true));
  }

  private void release(PixelCanvas canvas, double x, double y) {
    canvas.getOnMouseReleased().handle(mouse(MouseEvent.MOUSE_RELEASED, x, y, false));
  }

  private void drag(PixelCanvas canvas, double x, double y) {
    canvas.getOnMouseDragged().handle(mouse(MouseEvent.MOUSE_DRAGGED, x, y, true));
  }

  private MouseEvent mouse(EventType<MouseEvent> type, double x, double y, boolean down) {
    return new MouseEvent(type, x, y, x, y, MouseButton.PRIMARY, 1,
        false, false, false, false, down, false, false, false, false, true, null);
  }
}
