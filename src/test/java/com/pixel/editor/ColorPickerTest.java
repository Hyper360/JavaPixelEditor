package com.pixel.editor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.MenuBar;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColorPickerTest {
  private Stage editorStage;
  private Stage pickerStage;
  private PixelCanvas canvas;
  private MenuBar menuBar;
  private javafx.scene.control.ColorPicker pickerControl;

  // We need to start JavaFX to open windows and controls
  @BeforeAll
  static void startJavaFx() throws Exception {
    CompletableFuture<Void> started = new CompletableFuture<>();
    Platform.startup(() -> {
      Platform.setImplicitExit(false);
      started.complete(null);
    });
    started.get(10, TimeUnit.SECONDS);
  }

  @BeforeEach
  void openEditorAndPicker() throws Exception {
    onJavaFxThread(() -> {
      editorStage = new Stage();
      new PixelEditorApplication().start(editorStage);
      BorderPane root = (BorderPane) editorStage.getScene().getRoot();
      canvas = (PixelCanvas) root.getCenter();
      menuBar = (MenuBar) root.lookup(".menu-bar");
      openPicker();
      pickerStage = (Stage) Window.getWindows().stream()
          .filter(window -> window instanceof Stage stage
              && "Color Picker".equals(stage.getTitle())
              && stage.getOwner() == editorStage)
          .findFirst().orElseThrow();
      FlowPane pickerRoot = (FlowPane) pickerStage.getScene().getRoot();
      pickerControl = (javafx.scene.control.ColorPicker) pickerRoot.getChildren().get(0);
    });
  }

  @AfterEach
  void closeWindows() throws Exception {
    onJavaFxThread(() -> {
      if (pickerStage != null) {
        pickerStage.hide();
      }
      if (editorStage != null) {
        editorStage.hide();
      }
    });
  }

  @AfterAll
  static void stopJavaFx() {
    Platform.exit();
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
      openPicker();
      assertTrue(pickerStage.isShowing());
      assertSame(editorStage, pickerStage.getOwner());
      assertEquals(Color.PURPLE, pickerControl.getValue());
      drawAt(10, 10);
      assertEquals(Color.PURPLE, canvas.sheet.grid[0][0]);
    });
  }

  private void openPicker() {
    menuBar.getMenus().stream()
        .filter(menu -> "Color".equals(menu.getText()))
        .findFirst().orElseThrow().getItems().get(0).fire();
  }

  private void selectColour(Color colour) {
    pickerControl.setValue(colour);
    pickerControl.fireEvent(new ActionEvent());
  }

  private void drawAt(double x, double y) {
    canvas.getOnMousePressed().handle(new MouseEvent(MouseEvent.MOUSE_PRESSED,
        x, y, x, y, MouseButton.PRIMARY, 1,
        false, false, false, false, true, false, false, false, false, true, null));
  }

  private static void onJavaFxThread(Runnable action) throws Exception {
    FutureTask<Void> task = new FutureTask<>(action, null);
    Platform.runLater(task);
    task.get(10, TimeUnit.SECONDS);
  }
}
