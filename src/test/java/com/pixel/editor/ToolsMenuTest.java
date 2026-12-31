package com.pixel.editor;

import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ToolsMenuTest extends EditorTestSupport {
  @Test
  void eraserRemovesPixelsOnPressAndDrag() throws Exception {
    onJavaFxThread(() -> {
      canvas.sheet.drawPixel(0, 0, Color.RED);
      canvas.sheet.drawPixel(0, 1, Color.RED);
      choose("Tools", "Eraser");
      drawAt(10, 10);
      canvas.getOnMouseDragged().handle(new MouseEvent(MouseEvent.MOUSE_DRAGGED,
          30, 10, 30, 10, MouseButton.PRIMARY, 1,
          false, false, false, false, true, false, false, false, false, true, null));
      assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
      assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][1]);
    });
  }

  @Test
  void switchingBackToPencilRestoresPaintColour() throws Exception {
    onJavaFxThread(() -> {
      canvas.setPaintColor(Color.BLUE);
      choose("Tools", "Eraser");
      choose("Tools", "Pencil");
      drawAt(10, 10);
      assertEquals(Color.BLUE, canvas.sheet.grid[0][0]);
    });
  }

  @Test
  void fileClearRemovesPaintedPixels() throws Exception {
    onJavaFxThread(() -> {
      canvas.sheet.drawPixel(0, 0, Color.BLUE);
      choose("File", "Clear");
      assertEquals(Color.TRANSPARENT, canvas.sheet.grid[0][0]);
    });
  }
}
