# Java Pixel Editor

A 2D pixel editor built in Java with JavaFX.

## Get Started

### Requirements

- JDK 21
- Maven is downloaded by the included wrapper.

### Setup

```bash
git clone https://github.com/Hyper360/JavaPixelEditor.git
cd JavaPixelEditor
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

Tag the final code and documentation commit as `ITR2.2` after the requirements,
testing document, user manual, and submission PDF are finalized. The integrated
code baseline alone is not the complete course submission.

## Prototype controls

- Select Pencil, Bucket Fill, Line, Lighten, Darken, Rectangle, Circle, or
  Eyedropper from the toolbar.
- Select the drawing colour through the Color menu.
- Click or drag to paint. Drag and release to commit a line, rectangle, or circle.
- Eyedropper samples a pixel's colour; select another tool to use the sampled colour.
- Right-click or drag to erase. With Line selected, right-drag erases a line.
- Middle-drag pans; scrolling zooms.
- `G` toggles grid lines; `=` grows the square grid and `-` shrinks it.
- File → New clears pixels while retaining dimensions and the viewport.
- Save/Open uses `.pgrid` files; PNG export creates an image. Image import
  resamples to a 32×32 grid.

Undo/Redo, layers, and dithering are not implemented in this baseline.

See [the integration record](docs/iteration-2.2-integration.md) for source branches,
validation, and remaining submission work.

## Eraser and clear canvas

- Select **Tools → Eraser**, then left-click or drag over pixels to erase them to
  transparency. Select **Tools → Pencil** to draw again with the previous colour.
  The selected tool is marked in the Tools menu. Right-click erasing still works.
- Select **File → Clear** to immediately erase every pixel.
