package com.pixel.editor;

import javafx.event.ActionEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColorPickerTest extends EditorTestSupport {
  private Stage pickerStage;
  private javafx.scene.control.ColorPicker pickerControl;

  @BeforeEach
  void openPicker() throws Exception {
    onJavaFxThread(() -> {
      choose("Color", "Color");
      pickerStage = (Stage) Window.getWindows().stream()
          .filter(window -> window instanceof Stage stage
              && "Color Picker".equals(stage.getTitle())
              && stage.getOwner() == editorStage)
          .findFirst().orElseThrow();
      FlowPane pickerRoot = (FlowPane) pickerStage.getScene().getRoot();
      pickerControl = (javafx.scene.control.ColorPicker) pickerRoot.getChildren().get(0);
    });
  }

  @Test
  void pickerStartsWithBlackSelected() throws Exception {
    onJavaFxThread(() -> {
      assertEquals(Color.BLACK, pickerControl.getValue());
      drawAt(10, 10);
      assertEquals(Color.BLACK, canvas.sheet.grid[0][0]);
    });
  }

  @Test
  void selectedColourIsUsedForDrawing() throws Exception {
    onJavaFxThread(() -> {
      selectColour(Color.RED);
      drawAt(10, 10);
      assertEquals(Color.RED, canvas.sheet.grid[0][0]);
    });
  }

  @Test
  void changingColourDoesNotRecolourExistingPixels() throws Exception {
    onJavaFxThread(() -> {
      selectColour(Color.RED);
      drawAt(10, 10);
      selectColour(Color.BLUE);
      drawAt(30, 10);
      assertEquals(Color.RED, canvas.sheet.grid[0][0]);
      assertEquals(Color.BLUE, canvas.sheet.grid[0][1]);
    });
  }

  @Test
  void customColourRetainsRgbValuesAndOpacity() throws Exception {
    onJavaFxThread(() -> {
      Color customColour = new Color(0.2, 0.4, 0.6, 0.5);
      selectColour(customColour);
      drawAt(10, 10);
      assertEquals(customColour, canvas.sheet.grid[0][0]);
    });
  }

  @Test
  void closingAndReopeningPickerRetainsSelectedColour() throws Exception {
    onJavaFxThread(() -> {
      selectColour(Color.PURPLE);
      pickerStage.close();
      assertFalse(pickerStage.isShowing());
      choose("Color", "Color");
      assertTrue(pickerStage.isShowing());
      assertSame(editorStage, pickerStage.getOwner());
      assertEquals(Color.PURPLE, pickerControl.getValue());
      drawAt(10, 10);
      assertEquals(Color.PURPLE, canvas.sheet.grid[0][0]);
    });
  }

  private void selectColour(Color colour) {
    pickerControl.setValue(colour);
    pickerControl.fireEvent(new ActionEvent());
  }
}
