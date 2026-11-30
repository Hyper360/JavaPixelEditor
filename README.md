# Java Pixel Editor

A 2D pixel editor built in Java with JavaFX.

## Get Started

### Requirements

- JDK 21
- Maven is downloaded by the included wrapper.

### Setup

```
git clone https://github.com/Hyper360/JavaPixelEditor.git
cd JavaPixelEditor
git switch editor-prototype
```

Install JDK 21 and ensure `JAVA_HOME` points to it. The Maven wrapper downloads
Maven, but does not install or select a JDK.

Build and run the application:
```bash
# Linux / MacOS
./mvnw clean javafx:run

# Windows
mvnw.cmd clean javafx:run
```

Run the tests:
```bash
# Linux / MacOS
./mvnw test
# Windows
mvnw.cmd test
```

> [!NOTE]
> Maven downloads JavaFX automatically, so you don't need to install the SDK.

### VS Code
Install the **Extension Pack for Java**, open the repository folder, and ensure VS Code is using JDK 21.

## Branching strategy

- `main`: the stable, tested integrated application.
- `development`: the shared integration branch for ongoing development.
- `editor-prototype`: the working prototype used for demonstrations and screenshots.
- Feature branches: focused changes submitted through pull requests to `development`.

After integration and verification, promote `development` to `main` and update
`editor-prototype` to the same verified commit. Initially, all three branches point
to the iteration 2.2 integration baseline. Existing feature branches are retained
to preserve their history.

## Prototype features and controls

Choose a drawing tool from the **Tools** menu. The selected tool is marked.
Choose the drawing colour through **Color → Color**.

| Tool | How to use it |
| --- | --- |
| Pencil | Left-click or drag to paint pixels with the selected colour. |
| Eraser | Left-click or drag to erase pixels to transparency. |
| Bucket Fill | Click to fill the connected region of matching pixels with the selected colour. |
| Line | Press, drag, and release to draw a straight line. A preview appears before release. |
| Lighten / Darken | Click or drag over painted pixels to adjust their RGB channels. Transparent pixels are unchanged. |
| Rectangle / Circle | Press, drag, and release to draw a filled shape. A grey outline previews the shape. |
| Eyedropper | Click a pixel to sample its colour, then select another tool to draw with it. Sampling does not change the drawing. |

Right-click or right-drag erases with any tool. With Line selected, right-drag
creates an erased line. Select **Tools → Pencil** to return to painting.

### View and grid controls

- Middle-button drag pans the grid; scrolling zooms in or out.
- **Edit → Toggle Grid (G)** or `G` shows or hides grid lines.
- `=` grows the grid and `-` shrinks it, changing both dimensions together.
- Grid dimensions are limited to 1–256 rows and columns.
- Keyboard controls require the canvas to have focus; click the canvas to focus it.

### File operations

| File menu action | Behavior |
| --- | --- |
| Clear | Removes every pixel and cancels unfinished line or shape gestures. |
| Open Pixel File (.pgrid) | Loads a saved pixel grid with its dimensions and colours. |
| Save as Binary (.pgrid) | Saves grid dimensions and RGBA pixel values for later editing. |
| Import from PNG | Imports an image and resamples it to a 32×32 grid. The chooser also offers JPEG and GIF files. |
| Export as PNG | Exports the current grid as a PNG, scaling each grid pixel to a 20×20 image block. |
| Exit | Closes the editor. |

**File → Clear** preserves canvas dimensions, zoom, pan, grid visibility,
selected colour, and selected tool. It has no confirmation dialog. Save artwork
before clearing if you need to keep it; Undo/Redo is not implemented.

## Testing

`./mvnw test` runs the automated tests. To compile, test, and package together, run:

```bash
./mvnw --batch-mode verify
```

On Windows, use `mvnw.cmd --batch-mode verify`.
