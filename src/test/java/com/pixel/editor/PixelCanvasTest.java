package com.pixel.editor;

import java.nio.file.Path;
import javafx.event.EventType;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
  void addingLayersCreatesBlankGridsAndSelectingRestoresTheirContents() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.changeSize(3, 5);
    canvas.sheet.drawPixel(1, 2, Color.RED);
    canvas.addLayer();
    assertEquals(3, canvas.sheet.getRows());
    assertEquals(5, canvas.sheet.getCols());
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[1][2]);
    canvas.sheet.drawPixel(1, 2, Color.BLUE);
    canvas.selectLayer(0);
    assertEquals(Color.RED, canvas.sheet.grid[1][2]);
    canvas.addLayer();
    canvas.sheet.drawPixel(1, 2, Color.GREEN);
    assertEquals(2, canvas.getSelectedLayerIndex());
    canvas.selectLayer(1);
    assertEquals(Color.BLUE, canvas.sheet.grid[1][2]);
    canvas.selectLayer(2);
    assertEquals(Color.GREEN, canvas.sheet.grid[1][2]);
  }

  @ParameterizedTest
  @EnumSource(value = PixelCanvas.EditingTool.class, names = "EYEDROPPER",
      mode = EnumSource.Mode.EXCLUDE)
  void drawingToolsOnlyChangeTheSelectedGrid(PixelCanvas.EditingTool tool) {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.changeSize(4, 4);
    PixelGrid first = canvas.sheet;
    canvas.addLayer();
    PixelGrid second = canvas.sheet;
    canvas.setEditingTool(tool);
    canvas.setPaintColor(Color.RED);

    for (int index = 0; index < 2; index++) {
      first.clear();
      second.clear();
      first.fillContiguousArea(0, 0, Color.GRAY);
      second.fillContiguousArea(0, 0, Color.GRAY);
      canvas.selectLayer(index);
      mouse(canvas, MouseEvent.MOUSE_PRESSED, MouseButton.PRIMARY, 30, 30);
      mouse(canvas, MouseEvent.MOUSE_RELEASED, MouseButton.PRIMARY, 50, 50);

      double gray = Color.GRAY.getRed();
      Color expected = switch (tool) {
        case LIGHTEN -> new Color(gray + 0.1, gray + 0.1, gray + 0.1, 1);
        case DARKEN -> new Color(gray - 0.1, gray - 0.1, gray - 0.1, 1);
        default -> Color.RED;
      };
      assertEquals(expected, canvas.sheet.grid[1][1]);
      PixelGrid untouched = index == 0 ? second : first;
      for (int row = 0; row < 4; row++) {
        for (int col = 0; col < 4; col++) {
          assertEquals(Color.GRAY, untouched.grid[row][col]);
        }
      }
    }
  }

  @Test
  void draggingAndErasingLeaveOtherLayersUntouched() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.drawLine(0, 0, 0, 2, Color.BLUE);
    PixelGrid first = canvas.sheet;
    canvas.addLayer();
    canvas.setPaintColor(Color.RED);
    mouse(canvas, MouseEvent.MOUSE_PRESSED, MouseButton.PRIMARY, 10, 10);
    mouse(canvas, MouseEvent.MOUSE_DRAGGED, MouseButton.PRIMARY, 50, 10);
    assertEquals(Color.RED, canvas.sheet.grid[0][0]);
    assertEquals(Color.RED, canvas.sheet.grid[0][2]);
    mouse(canvas, MouseEvent.MOUSE_PRESSED, MouseButton.SECONDARY, 10, 10);
    mouse(canvas, MouseEvent.MOUSE_DRAGGED, MouseButton.SECONDARY, 50, 10);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][2]);
    assertEquals(Color.BLUE, first.grid[0][0]);
    assertEquals(Color.BLUE, first.grid[0][2]);
  }

  @ParameterizedTest
  @EnumSource(value = PixelCanvas.EditingTool.class, names = {"LINE", "RECTANGLE", "CIRCLE"})
  void changingLayersCancelsUncommittedShapes(PixelCanvas.EditingTool tool) {
    PixelCanvas canvas = new PixelCanvas();
    PixelGrid first = canvas.sheet;
    canvas.setEditingTool(tool);
    mouse(canvas, MouseEvent.MOUSE_PRESSED, MouseButton.PRIMARY, 10, 10);
    canvas.addLayer();
    PixelGrid second = canvas.sheet;
    mouse(canvas, MouseEvent.MOUSE_RELEASED, MouseButton.PRIMARY, 50, 50);
    mouse(canvas, MouseEvent.MOUSE_PRESSED, MouseButton.PRIMARY, 10, 10);
    canvas.selectLayer(0);
    mouse(canvas, MouseEvent.MOUSE_RELEASED, MouseButton.PRIMARY, 50, 50);
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        assertEquals(Color.TRANSPARENT, first.grid[row][col]);
        assertEquals(Color.TRANSPARENT, second.grid[row][col]);
      }
    }
  }

  @Test
  void resizingKeepsEveryLayerAlignedAndClipsPixelsOutsideTheNewSize() {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.changeSize(3, 5);
    canvas.sheet.drawPixel(1, 1, Color.RED);
    canvas.sheet.drawPixel(2, 4, Color.BLUE);
    canvas.addLayer();
    canvas.sheet.drawPixel(1, 1, Color.GREEN);
    canvas.sheet.drawPixel(2, 4, Color.YELLOW);
    canvas.shrinkGrid();
    canvas.growGrid();

    for (int index = 0; index < 2; index++) {
      canvas.selectLayer(index);
      assertEquals(3, canvas.sheet.getRows());
      assertEquals(5, canvas.sheet.getCols());
      assertEquals(index == 0 ? Color.RED : Color.GREEN, canvas.sheet.grid[1][1]);
      assertEquals(Color.TRANSPARENT, canvas.sheet.grid[2][4]);
    }
  }

  @Test
  void newAndOpenReplaceTheLayerStack(@TempDir Path directory) throws Exception {
    PixelCanvas canvas = new PixelCanvas();
    canvas.sheet.changeSize(3, 5);
    canvas.sheet.drawPixel(1, 2, Color.BLUE);
    String file = directory.resolve("grid.pgrid").toString();
    canvas.saveGridAsBinary(file);
    canvas.addLayer();
    canvas.newGrid();
    assertEquals(1, canvas.getLayerCount());
    assertEquals(0, canvas.getSelectedLayerIndex());
    assertEquals(3, canvas.sheet.getRows());
    assertEquals(5, canvas.sheet.getCols());
    assertEquals(Color.TRANSPARENT, canvas.sheet.grid[1][2]);
    canvas.addLayer();
    canvas.loadGridFromBinary(file);
    assertEquals(1, canvas.getLayerCount());
    assertEquals(0, canvas.getSelectedLayerIndex());
    assertEquals(Color.BLUE, canvas.sheet.grid[1][2]);
    canvas.addLayer();
    canvas.selectLayer(0);
    assertEquals(Color.BLUE, canvas.sheet.grid[1][2]);
  }

  @Test
  void invalidSelectionDoesNotChangeWhereDrawingGoes() {
    PixelCanvas canvas = new PixelCanvas();
    PixelGrid first = canvas.sheet;
    canvas.addLayer();
    assertThrows(IndexOutOfBoundsException.class, () -> canvas.selectLayer(-1));
    assertThrows(IndexOutOfBoundsException.class, () -> canvas.selectLayer(2));
    mouse(canvas, MouseEvent.MOUSE_PRESSED, MouseButton.PRIMARY, 10, 10);
    assertEquals(Color.BLACK, canvas.sheet.grid[0][0]);
    assertEquals(Color.TRANSPARENT, first.grid[0][0]);
    assertEquals(1, canvas.getSelectedLayerIndex());
  }

  private void mouse(PixelCanvas canvas, EventType<MouseEvent> type,
      MouseButton button, double x, double y) {
    boolean down = type != MouseEvent.MOUSE_RELEASED;
    MouseEvent event = new MouseEvent(type, x, y, x, y, button, 1,
        false, false, false, false, down && button == MouseButton.PRIMARY,
        false, down && button == MouseButton.SECONDARY, false, false, true, null);
    if (type == MouseEvent.MOUSE_PRESSED) {
      canvas.getOnMousePressed().handle(event);
    } else if (type == MouseEvent.MOUSE_DRAGGED) {
      canvas.getOnMouseDragged().handle(event);
    } else {
      canvas.getOnMouseReleased().handle(event);
    }
  }
}
