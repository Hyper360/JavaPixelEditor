package com.pixel.editor;

import java.util.ArrayDeque;
import java.util.Objects;

import javafx.scene.paint.Color;

public class PixelGrid {
  private int ROWS = 32;
  private int COLUMNS = 32;
  final double CELLSIZE = 20;
  Color[][] grid = new Color[ROWS][COLUMNS];

  public PixelGrid() {
    for (int h = 0; h < ROWS; h++) {
      for (int w = 0; w < COLUMNS; w++) {
        grid[h][w] = new Color(0, 0, 0, 0);
      }
    }
  }

  public int getRows() {
    return ROWS;
  }

  public int getCols() {
    return COLUMNS;
  }

  public void changeSize(int rows, int cols) {
    // Create a new grid with the new size then
    // copy the existing pixel layout to the new grid
    // That new grid becomes the base grid for Canvas

    // Program should be able to handle grids with an
    // area of 1^2 to 256^2
    if (rows < 1 || cols < 1) {
      return;
    }
    if (rows > 256 || cols > 256) {
      return;
    }

    Color[][] newGrid = new Color[rows][cols];

    for (int h = 0; h < Math.min(rows, ROWS); h++) {
      for (int w = 0; w < Math.min(cols, COLUMNS); w++) {
        newGrid[h][w] = grid[h][w];
      }
    }

    for (int h = 0; h < rows; h++) {
      for (int w = 0; w < cols; w++) {
        if (newGrid[h][w] == null) {
          newGrid[h][w] = new Color(0, 0, 0, 0);
        }
      }
    }

    ROWS = rows;
    COLUMNS = cols;
    grid = newGrid;
  }

  public void drawPixel(int row, int col, Color c) {
    if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
      grid[row][col] = c;
    }
  }

  public void drawLine(int startRow, int startCol, int endRow, int endCol, Color color) {
    int deltaCol = Math.abs(endCol - startCol);
    int deltaRow = -Math.abs(endRow - startRow);
    int colStep = startCol < endCol ? 1 : -1;
    int rowStep = startRow < endRow ? 1 : -1;
    int error = deltaCol + deltaRow;

    int row = startRow;
    int col = startCol;

    while (true) {
      drawPixel(row, col, color);

      if (row == endRow && col == endCol) {
        break;
      }

      int doubledError = 2 * error;
      if (doubledError >= deltaRow) {
        error += deltaRow;
        col += colStep;
      }
      if (doubledError <= deltaCol) {
        error += deltaCol;
        row += rowStep;
      }
    }
  }

  public void fillContiguousArea(int row, int col, Color color) {
    if (row < 0 || row >= ROWS || col < 0 || col >= COLUMNS) {
      return;
    }

    Color originalColor = grid[row][col];
    if (Objects.equals(originalColor, color)) {
      return;
    }

    ArrayDeque<Integer> cellsToFill = new ArrayDeque<>();
    cellsToFill.add(row * COLUMNS + col);
    grid[row][col] = color;

    while (!cellsToFill.isEmpty()) {
      int cell = cellsToFill.remove();
      int currentRow = cell / COLUMNS;
      int currentCol = cell % COLUMNS;

      addMatchingNeighbor(cellsToFill, currentRow - 1, currentCol, originalColor, color);
      addMatchingNeighbor(cellsToFill, currentRow + 1, currentCol, originalColor, color);
      addMatchingNeighbor(cellsToFill, currentRow, currentCol - 1, originalColor, color);
      addMatchingNeighbor(cellsToFill, currentRow, currentCol + 1, originalColor, color);
    }
  }

  private void addMatchingNeighbor(ArrayDeque<Integer> cellsToFill, int row, int col,
      Color originalColor, Color replacementColor) {
    if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS
        && Objects.equals(grid[row][col], originalColor)) {
      grid[row][col] = replacementColor;
      cellsToFill.add(row * COLUMNS + col);
    }
  }

  public void clear() {
    for (int h = 0; h < ROWS; h++) {
      for (int w = 0; w < COLUMNS; w++) {
        grid[h][w] = new Color(0, 0, 0, 0);
      }
    }
  }

  public void lightenPixel(int row, int col) {
    if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
      Color color = grid[row][col];
      if (color.getOpacity() == 0) {
        return;
      }

      grid[row][col] = new Color(
          clamp(color.getRed() + 0.1),
          clamp(color.getGreen() + 0.1),
          clamp(color.getBlue() + 0.1),
          color.getOpacity());
    }
  }

  public void darkenPixel(int row, int col) {
    if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
      Color color = grid[row][col];
      if (color.getOpacity() == 0) {
        return;
      }

      grid[row][col] = new Color(
          clamp(color.getRed() - 0.1),
          clamp(color.getGreen() - 0.1),
          clamp(color.getBlue() - 0.1),
          color.getOpacity());
    }
  }

  private double clamp(double value) {
    return Math.max(0.0, Math.min(1.0, value));
  }
}
