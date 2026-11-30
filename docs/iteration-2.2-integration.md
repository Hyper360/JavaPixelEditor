# Iteration 2.2 code integration

This record describes the integrated code baseline, not the completed submission.

## Source branches

| Source | Commit | Included work |
| --- | --- | --- |
| main | c55cba2 | Core editor and colour picker |
| editor-prototype | 9de29f4 | Bucket fill, right-click erase baseline, PNG export revision |
| feature-line-tool | e4cc61b | Line drawing and model tests |
| lighten-darken-tools | 575bf04 | Brightness tools and model tests |
| anjali/issue#33 | 86cc772 | Rectangle, circle, and eyedropper |

Merge commits preserve the source histories. The unfinished `erase-tool` branch
was excluded: its menu item has no action handler. Right-click erasing remains
available from the existing canvas implementation.

## Integration decisions

- Use one `EditingTool` selection and one toolbar for all included drawing tools.
- Retain line and brightness tests from both branches.
- Cancel unfinished shape and line gestures when selecting another tool.
- Apply zoom and panning transforms to shape previews.
- Use floor-based coordinates so positions just outside the grid stay out of bounds.
- Keep Eyedropper selected after sampling; choose another toolbar tool to paint.
- Keep one visible toolbar tool selected and return keyboard focus to the canvas.

## Validation

Run `./mvnw --batch-mode verify` for compilation, tests, and packaging.
`ToolIntegrationTest` covers shape commit behavior, circle boundaries,
eyedropper-to-line/bucket/brightness interactions, gesture cancellation, and
out-of-grid pencil coordinates. These checks supplement existing feature tests.

Feature authors must still manually check their tools on the final integrated
version, especially previews after zoom/pan, toolbar selection, colour-picker
interaction, and file dialogs. Automated checks do not replace that evidence.

## Branch roles

`development` is the shared integration branch. `main` contains verified stable
code. `editor-prototype` points to the demonstrated prototype. All three start
from this same verified baseline; future feature work should target `development`.
CI runs on pushes to each of these branches and on pull requests.

## Remaining submission work

- Reconcile the team's actual FR/NFR document and record agreed feature scope.
- Complete the requirement-to-test-to-feature traceability matrix and actual results.
- Complete the user manual and capture screenshots of this integrated version.
- Assemble the combined PDF and commit final documentation.
- Tag that final verified submission commit `ITR2.2` and submit the PDF.

Do not claim Undo/Redo, layers, dithering, or an unfinished selectable eraser as
implemented. Record feature deferrals against the team's agreed requirements.
