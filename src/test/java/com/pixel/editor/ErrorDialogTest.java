package com.pixel.editor;

import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorDialogTest {

  @BeforeAll
  static void startJavaFx() {
    Platform.startup(() -> {
    });
  }

  @AfterAll
  static void stopJavaFx() {
    Platform.exit();
  }

  @Test
  void errorDialogCanBeCreated() throws Exception {
    FutureTask<ErrorDialog> createDialog = new FutureTask<>(() ->
        new ErrorDialog(null, "import the image", "The selected image could not be read."));
    Platform.runLater(createDialog);

    ErrorDialog dialog = createDialog.get(5, TimeUnit.SECONDS);

    assertEquals(Alert.AlertType.ERROR, dialog.getAlertType());
    assertEquals("File operation failed", dialog.getTitle());
    assertEquals("Could not import the image", dialog.getHeaderText());
    assertEquals("The selected image could not be read.", dialog.getContentText());
    Platform.runLater(dialog::close);
  }
}
