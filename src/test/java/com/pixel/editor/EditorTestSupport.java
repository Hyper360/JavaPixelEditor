package com.pixel.editor;

import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import javafx.scene.control.MenuBar;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

abstract class EditorTestSupport {
  private static boolean started;
  Stage editorStage;
  PixelCanvas canvas;
  private MenuBar menuBar;

  @BeforeAll
  static synchronized void startJavaFx() {
    if (!started) {
      Platform.startup(() -> Platform.setImplicitExit(false));
      started = true;
    }
  }

  @BeforeEach
  void openEditor() throws Exception {
    onJavaFxThread(() -> {
      editorStage = new Stage();
      new PixelEditorApplication().start(editorStage);
      BorderPane root = (BorderPane) editorStage.getScene().getRoot();
      canvas = (PixelCanvas) root.getCenter();
      menuBar = (MenuBar) root.getTop();
    });
  }

  @AfterEach
  void closeEditor() throws Exception {
    onJavaFxThread(() -> editorStage.hide());
  }

  void choose(String menuName, String itemName) {
    menuBar.getMenus().stream()
        .filter(menu -> menuName.equals(menu.getText()))
        .flatMap(menu -> menu.getItems().stream())
        .filter(item -> itemName.equals(item.getText()))
        .findFirst().orElseThrow().fire();
  }

  void drawAt(double x, double y) {
    canvas.getOnMousePressed().handle(new MouseEvent(MouseEvent.MOUSE_PRESSED,
        x, y, x, y, MouseButton.PRIMARY, 1,
        false, false, false, false, true, false, false, false, false, true, null));
  }

  static void onJavaFxThread(Runnable action) throws Exception {
    FutureTask<Void> task = new FutureTask<>(action, null);
    Platform.runLater(task);
    task.get(10, TimeUnit.SECONDS);
  }
}
