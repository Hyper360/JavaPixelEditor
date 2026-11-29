package com.pixel.editor;

import javafx.scene.control.Alert;
import javafx.stage.Window;

class ErrorDialog extends Alert {

  ErrorDialog(Window owner, String action, String message) {
    super(AlertType.ERROR);
    initOwner(owner);
    setTitle("File operation failed");
    setHeaderText("Could not " + action);
    setContentText(message);
  }
}
