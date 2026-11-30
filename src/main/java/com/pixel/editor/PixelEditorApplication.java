package com.pixel.editor;

import java.io.File;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class PixelEditorApplication extends Application {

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
    root.setTop(new VBox(menuBar, createToolBar()));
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

    MenuItem newItem = new MenuItem("New");
    newItem.setOnAction(e -> handleNew());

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
        newItem,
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

    editMenu.getItems().addAll(toggleGridItem);

    // ===== COLOR PICKER =====
    Menu colorMenu = new Menu("Color");

    MenuItem colorItem = new MenuItem("Color");
    colorItem.setOnAction(this::handlePickColor);

    colorMenu.getItems().addAll(colorItem);

    menuBar.getMenus().addAll(fileMenu, editMenu, colorMenu);
    return menuBar;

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

  private ToolBar createToolBar() {
    ToggleGroup editingTools = new ToggleGroup();
    ToggleButton pencilButton = new ToggleButton("Pencil");
    pencilButton.setToggleGroup(editingTools);
    pencilButton.setSelected(true);
    pencilButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.PENCIL));

    ToggleButton bucketFillButton = new ToggleButton("Bucket Fill");
    bucketFillButton.setToggleGroup(editingTools);
    bucketFillButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.BUCKET_FILL));
    
    ToggleButton lineButton = new ToggleButton("Line");
    lineButton.setToggleGroup(editingTools);
    lineButton.setOnAction(event ->
      pixelCanvas.setEditingTool(PixelCanvas.EditingTool.LINE));

    ToggleButton lightenButton = new ToggleButton("Lighten");
    lightenButton.setToggleGroup(editingTools);
    lightenButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.LIGHTEN));

    ToggleButton darkenButton = new ToggleButton("Darken");
    darkenButton.setToggleGroup(editingTools);
    darkenButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.DARKEN));


    ToggleButton rectangleButton = new ToggleButton("Rectangle");
    rectangleButton.setToggleGroup(editingTools);
    rectangleButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.RECTANGLE));

    ToggleButton circleButton = new ToggleButton("Circle");
    circleButton.setToggleGroup(editingTools);
    circleButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.CIRCLE));

    ToggleButton eyedropperButton = new ToggleButton("Eyedropper");
    eyedropperButton.setToggleGroup(editingTools);
    eyedropperButton.setOnAction(event ->
        pixelCanvas.setEditingTool(PixelCanvas.EditingTool.EYEDROPPER));

    editingTools.selectedToggleProperty().addListener((observable, previous, selected) -> {
      if (selected == null) {
        editingTools.selectToggle(previous);
      }
      pixelCanvas.requestFocus();
    });

    return new ToolBar(pencilButton, bucketFillButton, lineButton,
        lightenButton, darkenButton, rectangleButton, circleButton, eyedropperButton);
  }

  // ===== FILE HANDLERS =====

  private void handleNew() {
    pixelCanvas.newGrid();
    System.out.println("New grid created");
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
          new ErrorDialog(primaryStage, "open the pixel file",
              "The selected file is not a valid .pgrid file.").showAndWait();
          return;
        }
        pixelCanvas.loadGridFromBinary(file.getAbsolutePath());
      } catch (Exception e) {
        System.err.println("Failed to open file: " + e.getMessage());
        new ErrorDialog(primaryStage, "open the pixel file",
            "Check that the file is a valid .pgrid file and that you have permission to read it.")
            .showAndWait();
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
        new ErrorDialog(primaryStage, "import the image",
            "Check that the file is a supported image and that you have permission to read it.")
            .showAndWait();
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
        new ErrorDialog(primaryStage, "save the pixel grid",
            "Check that you have permission to write to the selected location and enough disk space.")
            .showAndWait();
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
        new ErrorDialog(primaryStage, "export the PNG",
            "Check that you have permission to write to the selected location and enough disk space.")
            .showAndWait();
      }
    }
  }


  public static void main(String[] args) {
    launch(args);
  }
}
