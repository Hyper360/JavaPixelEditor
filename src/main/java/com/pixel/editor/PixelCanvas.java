package com.pixel.editor;

import java.util.ArrayList;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;

class PixelCanvas extends Canvas {
  private final ArrayList<PixelGrid> layers = new ArrayList<>();
  private int selectedLayerIndex;
  // Current layer reference, used by the existing drawing tools.
  public PixelGrid sheet = new PixelGrid();
  private final GraphicsContext graphics;
  private boolean gridVisible = true;

  private double viewportX = 0;
  private double viewportY = 0;
  private double lastMouseX = 0;
  private double lastMouseY = 0;
  private double zoom = 1.0;
  private Integer lineStartRow;
  private Integer lineStartCol;
  private Integer lineEndRow;
  private Integer lineEndCol;
  private boolean lineInProgress;
  private boolean lineErasing;
  private EditingTool editingTool = EditingTool.PENCIL;
  public enum EditingTool {
    PENCIL,
    BUCKET_FILL,
    LINE,
    LIGHTEN,
    DARKEN,
    RECTANGLE,
    CIRCLE,
    EYEDROPPER
  }


  private int startCol = -1;
  private int startRow = -1;
  private int previewCol = -1;
  private int previewRow = -1;

  private Color paintColor = Color.BLACK;

  public PixelCanvas() {

    super(640, 640);
    layers.add(sheet);

    graphics = getGraphicsContext2D(); // Needed to draw stuff on the canvas

    setOnMousePressed(this::handleMousePressed);
    setOnMouseDragged(this::handleMouseDragged);
    setOnMouseReleased(this::handleMouseReleased);
    setOnScroll(this::handleScroll);
    setFocusTraversable(true);
    setOnKeyPressed(event -> {
      if (event.getCode() == KeyCode.G) {
        toggleGrid();
      }
      if (event.getCode() == KeyCode.EQUALS) {
        growGrid();
      }
      if (event.getCode() == KeyCode.MINUS) {
        shrinkGrid();
      }
    });

    render();
  }

  public boolean isGridVisible() { return gridVisible; }

  public int getLayerCount() {
    return layers.size();
  }

  public int getSelectedLayerIndex() {
    return selectedLayerIndex;
  }

  public void addLayer() {
    PixelGrid layer = new PixelGrid();
    layer.changeSize(sheet.getRows(), sheet.getCols());
    layers.add(layer);
    selectLayer(layers.size() - 1);
  }

  public void selectLayer(int index) {
    sheet = layers.get(index);
    selectedLayerIndex = index;
    setEditingTool(editingTool);
  }

  private void replaceLayers(PixelGrid grid) {
    layers.clear();
    layers.add(grid);
    selectLayer(0);
  }

  public void toggleGrid() {
    gridVisible = !gridVisible;
    render();
  }

  public void setEditingTool(EditingTool editingTool) {
    lineInProgress = false;
    lineStartRow = null;
    lineStartCol = null;
    lineEndRow = null;
    lineEndCol = null;
    startCol = -1;
    startRow = -1;
    previewCol = -1;
    previewRow = -1;
    this.editingTool = editingTool;
    render();
  }


  // ===== SAVE/LOAD METHODS =====

  /**
   * Save current grid to binary file
   */
  public void saveGridAsBinary(String filepath) {
    try {
      PixelGridSerializer.saveBinary(sheet, filepath);
      System.out.println("✓ Grid saved to: " + filepath);
    } catch (Exception e) {
      System.err.println("✗ Error saving grid: " + e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Load grid from binary file
   */
  public void loadGridFromBinary(String filepath) {
    try {
      replaceLayers(PixelGridSerializer.loadBinary(filepath));
      System.out.println("✓ Grid loaded from: " + filepath);
    } catch (Exception e) {
      System.err.println("✗ Error loading grid: " + e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Export grid as PNG image
   */
  public void exportGridAsPNG(String filepath) {
    try {
      ImageExporter.exportAsPNG(sheet, filepath);
      System.out.println("✓ Grid exported as PNG: " + filepath);
    } catch (Exception e) {
      System.err.println("✗ Error exporting PNG: " + e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Import PNG image into grid
   */
  public void importPNG(String filepath) {
    try {
      replaceLayers(ImageExporter.importFromPNG(filepath));
      System.out.println("✓ PNG imported: " + filepath);
    } catch (Exception e) {
      System.err.println("✗ Error importing PNG: " + e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Clear the grid
   */
  public void newGrid() {
    PixelGrid grid = new PixelGrid();
    grid.changeSize(sheet.getRows(), sheet.getCols());
    replaceLayers(grid);
  }

  public void growGrid() {
    resizeLayers(1);
  }

  public void shrinkGrid() {
    resizeLayers(-1);
  }

  private void resizeLayers(int change) {
    int rows = sheet.getRows() + change;
    int cols = sheet.getCols() + change;
    for (PixelGrid layer : layers) {
      layer.changeSize(rows, cols);
    }
    render();
  }

  private void handleScroll(ScrollEvent event) {
    double scrollAmount = event.getDeltaY();
    // Using a zoom factor instead of a constant for smoother "zooming"
    double zoomFactor = 1.1;

    if (scrollAmount == 0) {
      return;
    }

    if (scrollAmount > 0) {
      zoom *= zoomFactor;
      if (zoom > 3) {
        zoom = 3;
      }
    } else {
      zoom /= zoomFactor;
      if (zoom < 0.2) {
        zoom = 0.2;
      }
    }
    render();
  }

  private void handleMousePressed(MouseEvent event) {
    requestFocus();
    lastMouseX = event.getX();
    lastMouseY = event.getY();

    if (event.isPrimaryButtonDown()) {
      if (editingTool == EditingTool.EYEDROPPER) {
        sampleColorAt(event.getX(), event.getY());
      } else if (editingTool == EditingTool.RECTANGLE || editingTool == EditingTool.CIRCLE) {
        startCol = toGridCol(event.getX());
        startRow = toGridRow(event.getY());
        previewCol = startCol;
        previewRow = startRow;
        render();
      } else if (editingTool == EditingTool.LINE) {
        startLine(event.getX(), event.getY(), false);
      } else if (editingTool == EditingTool.BUCKET_FILL) {
        fill(event.getX(), event.getY());
      } else if (editingTool == EditingTool.LIGHTEN) {
        adjustBrightness(event.getX(), event.getY(), true);
      } else if (editingTool == EditingTool.DARKEN) {
        adjustBrightness(event.getX(), event.getY(), false);
      } else {
        draw(event.getX(), event.getY(), false);
      }
    } else if (event.isSecondaryButtonDown()) {
      if (editingTool == EditingTool.LINE) {
        startLine(event.getX(), event.getY(), true);
      } else {
        draw(event.getX(), event.getY(), true);
      }
    }
  }

  private void handleMouseDragged(MouseEvent event) {
    if (event.isMiddleButtonDown()) {
      double deltaX = event.getX() - lastMouseX;
      double deltaY = event.getY() - lastMouseY;

      viewportX -= deltaX / zoom;
      viewportY -= deltaY / zoom;

      lastMouseX = event.getX();
      lastMouseY = event.getY();
      render();
      return;
    } else if (event.isPrimaryButtonDown()
        && (editingTool == EditingTool.RECTANGLE || editingTool == EditingTool.CIRCLE)) {
      previewCol = toGridCol(event.getX());
      previewRow = toGridRow(event.getY());
      render();
    } else if (editingTool == EditingTool.LINE && event.isPrimaryButtonDown()) {
      updateLinePreview(event.getX(), event.getY());
    } else if (editingTool == EditingTool.LINE && event.isSecondaryButtonDown()) {
      updateLinePreview(event.getX(), event.getY());
    } else if (event.isPrimaryButtonDown() && editingTool == EditingTool.PENCIL) {
      draw(event.getX(), event.getY(), false);
    } else if (event.isPrimaryButtonDown() && editingTool == EditingTool.LIGHTEN) {
      adjustBrightness(event.getX(), event.getY(), true);
    } else if (event.isPrimaryButtonDown() && editingTool == EditingTool.DARKEN) {
      adjustBrightness(event.getX(), event.getY(), false);
    } else if (event.isSecondaryButtonDown()) {
      draw(event.getX(), event.getY(), true);
    }
  }

  private void handleMouseReleased(MouseEvent event) {
    if (editingTool == EditingTool.RECTANGLE || editingTool == EditingTool.CIRCLE) {
      if (startCol >= 0 && startRow >= 0) {
        previewCol = toGridCol(event.getX());
        previewRow = toGridRow(event.getY());
        if (previewCol >= 0 && previewRow >= 0) {
          commitShape();
        }
      }
      startCol = -1;
      startRow = -1;
      previewCol = -1;
      previewRow = -1;
      render();
      return;
    }
    if (editingTool != EditingTool.LINE || !lineInProgress) {
      return;
    }

    updateLinePreview(event.getX(), event.getY());
    sheet.drawLine(lineStartRow, lineStartCol, lineEndRow, lineEndCol,
        lineErasing ? new Color(0, 0, 0, 0) : paintColor);

    lineInProgress = false;
    lineStartRow = null;
    lineStartCol = null;
    lineEndRow = null;
    lineEndCol = null;
    render();
  }

  private void startLine(double x, double y, boolean erase) {
    int[] cell = getGridCell(x, y);
    lineStartRow = cell[0];
    lineStartCol = cell[1];
    lineEndRow = cell[0];
    lineEndCol = cell[1];
    lineErasing = erase;
    lineInProgress = true;
    render();
  }

  private void updateLinePreview(double x, double y) {
    int[] cell = getGridCell(x, y);
    lineEndRow = cell[0];
    lineEndCol = cell[1];
    render();
  }

  private int[] getGridCell(double x, double y) {
    int col = toGridCol(x);
    int row = toGridRow(y);
    return new int[] {row, col};
  }

  private void drawLinePreview() {
    if (!lineInProgress) {
      return;
    }

    double startX = ((lineStartCol * sheet.CELLSIZE) - viewportX
        + sheet.CELLSIZE / 2) * zoom;
    double startY = ((lineStartRow * sheet.CELLSIZE) - viewportY
        + sheet.CELLSIZE / 2) * zoom;
    double endX = ((lineEndCol * sheet.CELLSIZE) - viewportX
        + sheet.CELLSIZE / 2) * zoom;
    double endY = ((lineEndRow * sheet.CELLSIZE) - viewportY
        + sheet.CELLSIZE / 2) * zoom;

    graphics.setGlobalAlpha(0.45);
    graphics.setStroke(lineErasing ? Color.WHITE : paintColor);
    graphics.setLineWidth(sheet.CELLSIZE * zoom);
    graphics.strokeLine(startX, startY, endX, endY);
    graphics.setGlobalAlpha(1.0);
  }

  private int toGridCol(double x) {
    return (int) Math.floor(((x / zoom) + viewportX) / sheet.CELLSIZE);
  }

  private int toGridRow(double y) {
    return (int) Math.floor(((y / zoom) + viewportY) / sheet.CELLSIZE);
  }

  private void sampleColorAt(double x, double y) {
    int col = toGridCol(x);
    int row = toGridRow(y);

    if (row < 0 || row >= sheet.getRows() || col < 0 || col >= sheet.getCols()) {
      return;
    }

    Color sampledColor = sheet.grid[row][col];
    if (sampledColor != null) {
      paintColor = sampledColor;
      render();
    }
  }

  private void commitShape() {
    int minCol = Math.min(startCol, previewCol);
    int maxCol = Math.max(startCol, previewCol);
    int minRow = Math.min(startRow, previewRow);
    int maxRow = Math.max(startRow, previewRow);

    if (editingTool == EditingTool.RECTANGLE) {
      for (int row = minRow; row <= maxRow; row++) {
        for (int col = minCol; col <= maxCol; col++) {
          sheet.drawPixel(row, col, paintColor);
        }
      }
    } else if (editingTool == EditingTool.CIRCLE) {
      double width = maxCol - minCol + 1.0;
      double height = maxRow - minRow + 1.0;
      double radius = Math.max(1.0, Math.min(width, height) / 2.0);

      double centerX = minCol + (width / 2.0);
      double centerY = minRow + (height / 2.0);

      for (int row = minRow; row <= maxRow; row++) {
        for (int col = minCol; col <= maxCol; col++) {
          double dx = (col + 0.5) - centerX;
          double dy = (row + 0.5) - centerY;

          if (dx * dx + dy * dy <= radius * radius) {
            sheet.drawPixel(row, col, paintColor);
          }
        }
      }
    }
  }

  private void draw(double x, double y, boolean erase) {
    int col = toGridCol(x);
    int row = toGridRow(y);

    if (erase) {
      sheet.drawPixel(row, col, new Color(0, 0, 0, 0));
    } else {
      sheet.drawPixel(row, col, paintColor);
    }
    render();
  }

  private void fill(double x, double y) {
    int col = toGridCol(x);
    int row = toGridRow(y);

    sheet.fillContiguousArea(row, col, paintColor);
    render();
  }

  private void adjustBrightness(double x, double y, boolean lighten) {
    int col = toGridCol(x);
    int row = toGridRow(y);

    if (lighten) {
      sheet.lightenPixel(row, col);
    } else {
      sheet.darkenPixel(row, col);
    }
    render();
  }

  private void drawGridCells() {
    // Layer 1 is on top, so paint the array from bottom to top.
    for (int index = layers.size() - 1; index >= 0; index--) {
      PixelGrid layer = layers.get(index);
      for (int row = 0; row < layer.getRows(); row++) {
        for (int col = 0; col < layer.getCols(); col++) {
          Color color = layer.grid[row][col];
          if (color.getOpacity() == 0) {
            continue;
          }
          graphics.setFill(color);
          double screenX = ((col * layer.CELLSIZE) - viewportX) * zoom;
          double screenY = ((row * layer.CELLSIZE) - viewportY) * zoom;
          double visibleCellsize = layer.CELLSIZE * zoom;
          graphics.fillRect(screenX, screenY, visibleCellsize, visibleCellsize);
        }
      }
    }
  }

  private void drawGridLines() {
    graphics.setStroke(Color.LIGHTGRAY);
    graphics.setLineWidth(1);
    double gridWidth = (sheet.getCols() * sheet.CELLSIZE) * zoom;
    double gridHeight = (sheet.getRows() * sheet.CELLSIZE) * zoom;
    for (int row = 0; row <= sheet.getRows(); row++) {
      double drawRowStart = ((row * sheet.CELLSIZE) - viewportY) * zoom;
      graphics.strokeLine(-viewportX * zoom, drawRowStart,
          gridWidth - (viewportX * zoom), drawRowStart);
    }
    for (int col = 0; col <= sheet.getCols(); col++) {
      double drawColStart = ((col * sheet.CELLSIZE) - viewportX) * zoom;
      graphics.strokeLine(drawColStart, -viewportY * zoom,
          drawColStart, gridHeight - (viewportY * zoom));
    }
  }

  private void drawShapePreview(GraphicsContext gc) {
    if (editingTool != EditingTool.RECTANGLE && editingTool != EditingTool.CIRCLE) {
      return;
    }

    if (startCol < 0 || startRow < 0 || previewCol < 0 || previewRow < 0) {
      return;
    }

    int minCol = Math.min(startCol, previewCol);
    int maxCol = Math.max(startCol, previewCol);
    int minRow = Math.min(startRow, previewRow);
    int maxRow = Math.max(startRow, previewRow);

    gc.save();
    gc.scale(zoom, zoom);
    gc.translate(-viewportX, -viewportY);
    gc.setStroke(paintColor);
    gc.setLineWidth(1.5);
    gc.setGlobalAlpha(0.75);

    if (editingTool == EditingTool.RECTANGLE) {
      gc.strokeRect(minCol * sheet.CELLSIZE, minRow * sheet.CELLSIZE,
          (maxCol - minCol + 1) * sheet.CELLSIZE,
          (maxRow - minRow + 1) * sheet.CELLSIZE);
    } else if (editingTool == EditingTool.CIRCLE) {
      double width = maxCol - minCol + 1.0;
      double height = maxRow - minRow + 1.0;
      double radius = Math.max(1.0, Math.min(width, height) / 2.0);

      double centerX = minCol + (width / 2.0);
      double centerY = minRow + (height / 2.0);

      gc.strokeOval(
          (centerX - radius) * sheet.CELLSIZE,
          (centerY - radius) * sheet.CELLSIZE,
          radius * 2 * sheet.CELLSIZE,
          radius * 2 * sheet.CELLSIZE
      );
    }

    gc.restore();
  }

  private void render() {
    graphics.clearRect(0, 0, getWidth(), getHeight());
    graphics.setFill(Color.WHITE);
    graphics.fillRect(0, 0, getWidth(), getHeight());

    // Drawing the grid cells
    drawGridCells();

    // Drawing the grid lines
    if (gridVisible) {
      drawGridLines();
    }

    drawLinePreview();
    drawShapePreview(graphics);
  }

  public void setPaintColor(Color color) {
    paintColor = color;
  }
}
