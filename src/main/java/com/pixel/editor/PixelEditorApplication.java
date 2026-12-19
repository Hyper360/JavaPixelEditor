package com.pixel.editor;

import java.io.File;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Spinner;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class PixelEditorApplication extends Application {
  private static final int MIN_GRID_SIZE = 1;
  private static final int MAX_GRID_SIZE = 256;


  private PixelCanvas pixelCanvas;
  private ColorPicker colorPicker;
  private Stage primaryStage;


  @Override
  public void start(Stage stage) {
    this.primaryStage = stage;
    pixelCanvas = new PixelCanvas();

    colorPicker = new ColorPicker(stage);
    colorPicker.setOnColorChanged(this::handleColorChanged);
    colorPicker.setOnClosed(this::handleColorPickerClosed);

    MenuBar menuBar = createMenuBar();

    BorderPane root = new BorderPane();
    root.setTop(menuBar);
    root.setCenter(pixelCanvas);

    Scene scene = new Scene(root, 800, 700);
    stage.setTitle("Java Pixel Editor");
    stage.setScene(scene);
    stage.show();

    pixelCanvas.requestFocus();
  }

  private MenuBar createMenuBar() {
    MenuBar menuBar = new MenuBar();

    // ===== FILE MENU =====
    Menu fileMenu = new Menu("File");

    MenuItem clearItem = new MenuItem("Clear");
    clearItem.setOnAction(e -> handleClear());

    MenuItem openBinaryItem = new MenuItem("Open Pixel File (.pgrid)");
    openBinaryItem.setOnAction(e -> handleOpenBinary());

    MenuItem importPNGItem = new MenuItem("Import from PNG");
    importPNGItem.setOnAction(e -> handleImportPNG());

    MenuItem saveBinaryItem = new MenuItem("Save as Binary (.pgrid)");
    saveBinaryItem.setOnAction(e -> handleSaveBinary());

    MenuItem exportPNGItem = new MenuItem("Export as PNG");
    exportPNGItem.setOnAction(e -> handleExportPNG());

    MenuItem exitItem = new MenuItem("Exit");
    exitItem.setOnAction(e -> primaryStage.close());

    fileMenu.getItems().addAll(
        clearItem,
        new SeparatorMenuItem(),
        openBinaryItem,
        importPNGItem,
        new SeparatorMenuItem(),
        saveBinaryItem,
        exportPNGItem,
        new SeparatorMenuItem(),
        exitItem
    );

    // ===== EDIT MENU =====
    Menu editMenu = new Menu("Edit");

    MenuItem toggleGridItem = new MenuItem("Toggle Grid (G)");
    toggleGridItem.setOnAction(e -> pixelCanvas.toggleGrid());

    MenuItem resizeGridItem = new MenuItem("Resize Grid...");
    resizeGridItem.setOnAction(event -> showResizeDialog());

    editMenu.getItems().addAll(
        toggleGridItem,
        new SeparatorMenuItem(),
        resizeGridItem
    );

    // ===== COLOR PICKER =====
    Menu colorMenu = new Menu("Color");

    MenuItem colorItem = new MenuItem("Color");
    colorItem.setOnAction(this::handlePickColor);

    colorMenu.getItems().addAll(colorItem);

    menuBar.getMenus().addAll(fileMenu, editMenu, colorMenu, createToolsMenu());
    return menuBar;

  }
  private void showResizeDialog() {
    Dialog<ButtonType> dialog = new Dialog<>();
    dialog.initOwner(primaryStage);
    dialog.setTitle("Resize Grid");
    dialog.setHeaderText("Width × Height");

    Spinner<Integer> widthSpinner = createSizeSpinner(pixelCanvas.sheet.getCols());
    Spinner<Integer> heightSpinner = createSizeSpinner(pixelCanvas.sheet.getRows());
    widthSpinner.setAccessibleText("Grid width");
    heightSpinner.setAccessibleText("Grid height");

    HBox sizeControls = new HBox(8, widthSpinner, new Label("×"), heightSpinner);
    dialog.getDialogPane().setContent(sizeControls);
    dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
    dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(
        ActionEvent.ACTION, event -> {
          if (!hasValidGridSize(widthSpinner) || !hasValidGridSize(heightSpinner)) {
            dialog.setHeaderText(
                "Width and height must be whole numbers from 1 to 256.");
            event.consume();
          }
        });

    dialog.showAndWait().ifPresent(result -> {
      if (result == ButtonType.OK) {
        pixelCanvas.resizeGrid(
            Integer.parseInt(widthSpinner.getEditor().getText()),
            Integer.parseInt(heightSpinner.getEditor().getText()));
      }
    });
    pixelCanvas.requestFocus();
  }

  private Spinner<Integer> createSizeSpinner(int initialValue) {
    Spinner<Integer> spinner =
        new Spinner<>(MIN_GRID_SIZE, MAX_GRID_SIZE, initialValue);
    spinner.setEditable(true);
    spinner.setPrefWidth(90);
    return spinner;
  }

  private boolean hasValidGridSize(Spinner<Integer> spinner) {
    try {
      int value = Integer.parseInt(spinner.getEditor().getText());
      return value >= MIN_GRID_SIZE && value <= MAX_GRID_SIZE;
    } catch (NumberFormatException exception) {
      return false;
    }
  }


  // ==== COLOR HANDLERS ====

  private void handlePickColor(ActionEvent event) {
    colorPicker.pickColor();
  }

  private void handleColorChanged(ActionEvent event) {
    pixelCanvas.setPaintColor(colorPicker.getColor());
  }

  private void handleColorPickerClosed(WindowEvent event) {
    pixelCanvas.requestFocus();
  }

  private Menu createToolsMenu() {
    Menu toolsMenu = new Menu("Tools");
    ToggleGroup editingTools = new ToggleGroup();
    RadioMenuItem pencilButton = new RadioMenuItem("Pencil");
    pencilButton.setToggleGroup(editingTools);
    pencilButton.setSelected(true);
    pencilButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.PENCIL));

    RadioMenuItem eraserItem = new RadioMenuItem("Eraser");
    eraserItem.setToggleGroup(editingTools);
    eraserItem.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.ERASER));

    RadioMenuItem bucketFillButton = new RadioMenuItem("Bucket Fill");
    bucketFillButton.setToggleGroup(editingTools);
    bucketFillButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.BUCKET_FILL));
    
    RadioMenuItem lineButton = new RadioMenuItem("Line");
    lineButton.setToggleGroup(editingTools);
    lineButton.setOnAction(event ->
      pixelCanvas.setEditingTool(PixelCanvas.EditingTool.LINE));

    RadioMenuItem lightenButton = new RadioMenuItem("Lighten");
    lightenButton.setToggleGroup(editingTools);
    lightenButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.LIGHTEN));

    RadioMenuItem darkenButton = new RadioMenuItem("Darken");
    darkenButton.setToggleGroup(editingTools);
    darkenButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.DARKEN));


    RadioMenuItem rectangleButton = new RadioMenuItem("Rectangle");
    rectangleButton.setToggleGroup(editingTools);
    rectangleButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.RECTANGLE));

    RadioMenuItem circleButton = new RadioMenuItem("Circle");
    circleButton.setToggleGroup(editingTools);
    circleButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.CIRCLE));

    RadioMenuItem eyedropperButton = new RadioMenuItem("Eyedropper");
    eyedropperButton.setToggleGroup(editingTools);
    eyedropperButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.EYEDROPPER));

    editingTools.selectedToggleProperty().addListener((observable, previous, selected) -> {
      if (selected == null) {
        editingTools.selectToggle(previous);
      }
      pixelCanvas.requestFocus();
    });

    toolsMenu.getItems().addAll(pencilButton, eraserItem, bucketFillButton, lineButton,
        lightenButton, darkenButton, rectangleButton, circleButton, eyedropperButton);
    return toolsMenu;
  }

  // ===== FILE HANDLERS =====

  private void handleClear() {
    pixelCanvas.clearCanvas();
    System.out.println("Canvas cleared");
  }

  private void handleOpenBinary() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Open Pixel Grid File");
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter("Pixel Grid Files (*.pgrid)", "*.pgrid"),
        new FileChooser.ExtensionFilter("All Files (*.*)", "*.*")
    );

    File file = fileChooser.showOpenDialog(primaryStage);
    if (file != null) {
      try {
        if (!PixelGridSerializer.isValidBinaryFile(file.getAbsolutePath())) {
          System.err.println("Invalid grid file format");
          return;
        }
        pixelCanvas.loadGridFromBinary(file.getAbsolutePath());
      } catch (Exception e) {
        System.err.println("Failed to open file: " + e.getMessage());
      }
    }
  }

  private void handleImportPNG() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Import PNG Image");
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter("PNG Images (*.png)", "*.png"),
        new FileChooser.ExtensionFilter("All Images (*.jpg, *.jpeg, *.gif)", "*.jpg", "*.jpeg", "*.gif"),
        new FileChooser.ExtensionFilter("All Files (*.*)", "*.*")
    );

    File file = fileChooser.showOpenDialog(primaryStage);
    if (file != null) {
      try {
        pixelCanvas.importPNG(file.getAbsolutePath());
      } catch (Exception e) {
        System.err.println("Failed to import image: " + e.getMessage());
      }
    }
  }

  private void handleSaveBinary() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Save Pixel Grid");
    fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("Pixel Grid Files (*.pgrid)", "*.pgrid")
    );
    fileChooser.setInitialFileName("untitled.pgrid");

    File file = fileChooser.showSaveDialog(primaryStage);
    if (file != null) {
      try {
        pixelCanvas.saveGridAsBinary(file.getAbsolutePath());
      } catch (Exception e) {
        System.err.println("Failed to save file: " + e.getMessage());
      }
    }
  }

  private void handleExportPNG() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Export as PNG");
    fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("PNG Images (*.png)", "*.png")
    );
    fileChooser.setInitialFileName("pixelart.png");

    File file = fileChooser.showSaveDialog(primaryStage);
    if (file != null) {
      try {
        pixelCanvas.exportGridAsPNG(file.getAbsolutePath());
      } catch (Exception e) {
        System.err.println("Failed to export PNG: " + e.getMessage());
      }
    }
  }

  public static void main(String[] args) {
    launch(args);
  }
}
