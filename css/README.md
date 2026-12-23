# 🎨 Laminar CSS

Stylesheets for [Laminar](https://laminar.dev/), written in Scala with Laminar's own typed style props, so that a
view's look lives beside the view that draws it. They hold what inline styles cannot: states such as `:hover`, parts
such as `::after`, media queries, keyframes, font faces and cascade layers. It is built on Laminar alone.

> [!WARNING]
> Laminar CSS is still a prototype. Anything could be broken or change between minor versions.

It is developed beside [Laminar Components](../README.md), which is styled with it, and released with it.

## ⬇️ Installation

For [Scala.js](https://www.scala-js.org/) projects in [Scala 3](https://www.scala-lang.org/), built with [sbt 2](https://www.scala-sbt.org/):

```scala
libraryDependencies += "com.alecdorrington" %% "laminar-css" % "{version}"
```

## 🎨 Styling in Scala

A [`Stylesheet`](src/main/scala/Stylesheet.scala) is a modifier: give it to the element of the view it styles, and the
first element given it adds it to the page's head. Or end it in `.added`, as a value of the view's object, to add it as
the object is first used, which covers every helper of the view's at once (and does nothing where there is no page, as
in tests on Node). Its rules are written with [`Css`](src/main/scala/Css.scala), in Laminar's style props, and those
Laminar lacks (logical properties, grid layout and more) are in [`CssProps`](src/main/scala/CssProps.scala).

A class's rule is best made a style (`Css.style`), named once, and given both to the stylesheet, as its rule, and to the
elements it styles, as their class, so that no class name is written twice:

```scala
import com.alecdorrington.laminarcss.Css.{media, rule, style}
import com.alecdorrington.laminarcss.CssProps.{gridTemplateColumns, paddingInline}
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*

object Shelf:

  def apply(books: List[Book]): HtmlElement =
    div(styles, shelf, books.map(book => div(entry, book.title)))

  private val shelf = style("shelf")(
    display.grid,
    gridTemplateColumns := "repeat(auto-fill, minmax(160px, 1fr))",
    gap.px(12),
    media("(max-width: 600px)")(gap.px(8)),
  )

  private val entry = style("book")(
    paddingInline := "12px",
    borderRadius.px(8),
    rule("&:hover")(backgroundColor := "#f4f4f8"),
  )

  private val styles = Stylesheet(shelf, entry)
```

Any other rule names a style by its `selector`, as `rule(s"input:checked + ${ track.selector }")`; define the style
first, as an object's values are made in order. A class an element has only some of the time is `style.when(flag)`, for
a `Boolean` or a signal of one. Rules for any selector are written with `rule`, as above.

A rule nested in another applies within it, `&` standing for the outer rule's selector (else a descendant of it), as in
CSS nesting, but each is written out whole, for any browser. Import `media` by name, as Laminar has one of its own.

Besides `media` and `supports`, `container(query)` makes rules for a container's size (`@container`), and the commonest
media queries are named, so that none is mistyped: `reducedMotion`, `coarsePointer` and `finePointer`.

A [`CssVariable`](src/main/scala/CssVariable.scala) is a custom property, set as a style prop is and read with a
fallback:

```scala
val accent = CssVariable("--accent", "#4f46e5")

Stylesheet(rule(":root")(accent := "#0b7a75"), rule(".button")(background := accent.value))
```

One made with a name alone (`CssVariable("--row-height")`) has no fallback, for a property always set wherever it is
read.

`Stylesheet.layered(layer)` puts a stylesheet's rules in a cascade layer, which any rule in no layer outweighs, so that
a library's look can be restyled without matching its selectors.
