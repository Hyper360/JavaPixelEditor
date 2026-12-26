package com.pixel.editor;

import org.junit.jupiter.api.Test;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PixelCanvasTest {

  @Test
  void gridToggleCanBeToggled() {
    PixelCanvas canvas = new PixelCanvas();

    assertTrue(canvas.isGridVisible());
    canvas.toggleGrid();
    assertFalse(canvas.isGridVisible());
    canvas.toggleGrid();
    assertTrue(canvas.isGridVisible());
  }
  @Test
  void resizesWidthAndHeightIndependently() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.changeSize(2, 3);
    canvas.sheet.drawPixel(1, 2, Color.RED);

    canvas.resizeGrid(4, 2);

    assertEquals(2, canvas.sheet.getRows());
    assertEquals(4, canvas.sheet.getCols());
    assertEquals(Color.RED, canvas.sheet.grid[1][2]);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[1][3]);

    canvas.resizeGrid(4, 3);

    assertEquals(3, canvas.sheet.getRows());
    assertEquals(4, canvas.sheet.getCols());
    assertEquals(Color.RED, canvas.sheet.grid[1][2]);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[2][2]);

    canvas.resizeGrid(3, 3);

    assertEquals(3, canvas.sheet.getRows());
    assertEquals(3, canvas.sheet.getCols());
    assertEquals(Color.RED, canvas.sheet.grid[1][2]);

    canvas.resizeGrid(3, 2);

    assertEquals(2, canvas.sheet.getRows());
    assertEquals(3, canvas.sheet.getCols());
    assertEquals(Color.RED, canvas.sheet.grid[1][2]);
  }

  @Test
  void drawingAndErasingOutsideCanvasLeaveEdgePixelsUnchanged() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.changeSize(2, 3);
    canvas.setPaintColor(Color.BLUE);
    for (int row = 0; row < 2; row++) {
      for (int col = 0; col < 3; col++) {
        canvas.sheet.drawPixel(row, col, Color.RED);
      }
    }

    for (MouseButton button : new MouseButton[] {MouseButton.PRIMARY, MouseButton.SECONDARY}) {
      for (double[] point : new double[][] {{-1, 10}, {10, -1}, {60, 10}, {10, 40}}) {
        canvas.getOnMousePressed().handle(new MouseEvent(MouseEvent.MOUSE_PRESSED,
            point[0], point[1], point[0], point[1], button, 1,
            false, false, false, false, button == MouseButton.PRIMARY, false,
            button == MouseButton.SECONDARY, false, false, true, null));
      }
    }

    for (Color[] row : canvas.sheet.grid) {
      for (Color pixel : row) {
        assertEquals(Color.RED, pixel);
      }
    }
  }
}
