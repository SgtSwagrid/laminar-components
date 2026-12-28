<div align="center">

  <h1>🧩 Laminar Components</h1>
  <p>Components for <a href="https://laminar.dev/">Laminar</a>, styled in Scala: tooltips, dialogs, menus, tabs, switches, a colour picker and more.</p>

  <span>
    <a href="https://github.com/SgtSwagrid/laminar-components/actions/workflows/build-integrity.yml"><img src="https://github.com/SgtSwagrid/laminar-components/actions/workflows/build-integrity.yml/badge.svg" alt="Build status" /></a>
    <a href="https://central.sonatype.com/artifact/com.alecdorrington/laminar-components_sjs1_3"><img src="https://img.shields.io/maven-central/v/com.alecdorrington/laminar-components_sjs1_3.svg" alt="Maven Central" /></a>
  </span>

</div>

> [!WARNING]
> Laminar Components is still a prototype. Anything could be broken or change between minor versions.

A handful of the components every Laminar application ends up writing for itself, each styled by a stylesheet written
in Scala rather than in CSS files, so that a component's look lives beside the view that draws it.
The styling is a library of its own, [Laminar CSS](css/README.md) (`laminar-css`), which the components depend on and
which can be used without them.
Both are built on Laminar alone.

## ⬇️ Installation

The following applies for [Scala.js](https://www.scala-js.org/) projects in [Scala 3](https://www.scala-lang.org/), built with [sbt 2](https://www.scala-sbt.org/).
Add the library to your `build.sbt` file, with the desired version number (e.g. [latest](https://github.com/SgtSwagrid/laminar-components/releases/latest)):

```scala
libraryDependencies += "com.alecdorrington" %% "laminar-components" % "{version}"
```

Or, for the styling alone:

```scala
libraryDependencies += "com.alecdorrington" %% "laminar-css" % "{version}"
```

## 🎨 Theming

The components are styled with [Laminar CSS](css/README.md). Their stylesheets are in a cascade layer (`Theme.layer`),
which any rule in no layer outweighs, so a page restyles a component by its classes, whatever their selectors. Each
component says which classes it draws, all beginning `lc-`. Their colours and shapes come from custom properties, each
with a default, listed in [`Theme`](src/main/scala/Theme.scala):

```scala
Stylesheet(rule(":root")(Theme.accent := "#0b7a75", Theme.radius := "4px"))
```

## 🧱 Components

| | Is | Worth knowing |
| --- | --- | --- |
| [`Tooltip`](src/main/scala/Tooltip.scala) | A hint shown on hover, keyboard focus or a tap, for any element | Mount `Tooltip.host` once at the root, so that no ancestor clips it. `Tooltip.whole` shows a text only while its element cuts it short. |
| [`Dialog`](src/main/scala/Dialog.scala) | A box of anything over the page, behind a backdrop | Closed by Escape or a press beside it; focus stays within it and goes back to whatever opened it. `Dialog.over` draws one on the document's body, so that no ancestor holds it. |
| [`ConfirmDialog`](src/main/scala/ConfirmDialog.scala) | A question asked before something cannot be undone, or with several answers | A `Dialog`. Mount `ConfirmDialog.host` once at the root. Cancelling is the default. |
| [`Popover`](src/main/scala/Popover.scala) | A button opening anything beside it | Hung beneath its button, or above where there is more room, or fixed to the window so that no scrolling ancestor clips it. Closed by a click elsewhere or Escape. |
| [`Menu`](src/main/scala/Menu.scala) | A button opening a list of choices | A `Popover`, closed by a choice too. |
| [`Disclosure`](src/main/scala/Disclosure.scala) | A button showing and hiding something in place | Says whether it is open to screen readers; `Disclosure.toggle` is the button alone, for a state of yours. |
| [`Dropdown`](src/main/scala/Dropdown.scala) | A `select` of typed options | Each option is sent under a code of yours, and matched by it; `changing` takes options that change, from a signal. |
| [`Tabs`](src/main/scala/Tabs.scala) | Tabs over one pane at a time | Each pane is built when first opened and kept, so that a half-filled form survives. `Tabs.strip` is the tabs alone, underlined or segmented, for places a router shows. |
| [`Switch`](src/main/scala/Switch.scala) | An on/off setting, as a slider or a tick box | Either can be locked against changes. |
| [`NumberInput`](src/main/scala/NumberInput.scala) | A number field with arrows of its own, which repeat while held | The same in every browser. `NumberInput.count` binds it to a whole count. |
| [`Slider`](src/main/scala/Slider.scala) | A slider with its number written over its thumb, and marks of other numbers on its line | `Slider.field` is the browser's own range field alone. |
| [`SearchBox`](src/main/scala/SearchBox.scala) | A search field | `SearchBox.finds` matches whatever the case or accents. |
| [`FilePicker`](src/main/scala/FilePicker.scala) | A button choosing files | The same files can be chosen twice running. A [`FileFormat`](src/main/scala/FileFormat.scala) tells a kind of file by its media type or its name's ending. |
| [`ColourPicker`](src/main/scala/ColourPicker.scala) | A swatch opening a popover of swatches, shades, hues and a code | A colour is chosen only once a gesture settles, never mid-drag. [`Hsv`](src/main/scala/Hsv.scala) keeps a grey's hue. |
| [`Glide`](src/main/scala/Glide.scala) | Elements sliding into new places after a change, rather than jumping there | Matched by keys of yours, so that an element drawn afresh slides as the one it replaced. Nothing moves for a reader who prefers reduced motion. |
| [`Drag`](src/main/scala/Drag.scala) | A pointer followed from a press to its release, wherever it goes | No element of its own: a fold of the pointer's events, naming what is dragged and how far. `Drag.grip` starts one from an element. |
| [`Reordering`](src/main/scala/Reordering.scala) | A row dragged to a new place in a list, the rows it passes moving aside | The arithmetic is pure: where the row lands and where each row is drawn. `Reordering.rows()` wires it to a list, its rows and their grips, over `Drag` and `Glide`. |
| [`SidePanel`](src/main/scala/SidePanel.scala) | A panel at either end of a row of columns, widened by dragging its inner edge | Bounded by its `minWidth` and `maxWidth` (half the window unless given), which a page's own `min-width` and `max-width` outweigh, and never squeezing the row's growing columns below their own least widths. Its background ends with its row, so a column beside it that may grow taller should scroll within the row. |
| [`Handover`](src/main/scala/Handover.scala) | Typing on text shown for reading handed to the field editing it | The keystroke itself lands in the field. |
| [`TextCaret`](src/main/scala/TextCaret.scala) | Offsets in an element's text, from points, the selection and back, and the lines it is drawn on | Skips the text of elements you name, such as notes drawn between the words. |
| [`Baseline`](src/main/scala/Baseline.scala) | Where an element's text stands on its baseline, and how far its boxes reach below it | Measured, as fonts differ by platform and script. |
| [`PageBadge`](src/main/scala/PageBadge.scala) | A count shown before the page's title, on the tab's icon and on an installed app's | |
| [`Chime`](src/main/scala/Chime.scala) | A short chime as something arrives | Silent until the reader first clicks or types; one tab chimes for each arrival. |

## 🔁 Reactive helpers

| | Is |
| --- | --- |
| [`Toggle`](src/main/scala/Toggle.scala) | Something open or closed, folded from every cause of either |
| [`Visible`](src/main/scala/Visible.scala) | An element shown only while a signal says so |
| [`FieldText`](src/main/scala/FieldText.scala) | A field's text, whichever came last, the typing or a change from outside; `FieldText.committed` keeps a field in step with a stored text and commits what is typed as the field is left |
| [`Requests`](src/main/scala/Requests.scala) | A request fired from a handler and followed only until it answers, changes to one thing sent one at a time, and answers told apart from those of a session since ended |
| [`Autosaves`](src/main/scala/Autosaves.scala) | Each item of a changing list saved a while after its last edit, an edit surviving the list's changes |
| [`Rereads`](src/main/scala/Rereads.scala) | When to read part of a server's state again as it may have changed, never while it loads and never across a write |
| [`Socket`](src/main/scala/Socket.scala) | A websocket as a stream of events, reopened with a growing wait whenever it drops |
| [`Page`](src/main/scala/Page.scala) | The page being left, hidden or looked at again, and what a request outliving it may carry |
| [`Clock`](src/main/scala/Clock.scala) | The time, told again at an interval |
| [`Resized`](src/main/scala/Resized.scala) | An element's changes of size |
| [`Clipboard`](src/main/scala/Clipboard.scala) | Text written to and read from the clipboard, and a button copying some |
| [`Download`](src/main/scala/Download.scala) | A text saved as a file |
| [`Router`](src/main/scala/Router.scala) | The page's route, kept in step with the address bar and history |
| [`Streaming`](src/main/scala/Streaming.scala) | A response read line by line as it arrives |
| [`Writes`](src/main/scala/Writes.scala) | The writes a client makes, kept so that a read never undoes an edit not yet sent |
