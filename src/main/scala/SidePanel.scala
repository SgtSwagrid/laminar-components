package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcss.Css.{rule, style}
import com.alecdorrington.laminarcss.CssProps.{
  borderInlineEnd, borderInlineStart, insetBlock, insetInlineEnd,
  insetInlineStart, touchAction, userSelect,
}
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*
import com.raquo.laminar.keys.StyleProp
import org.scalajs.dom

/**
  * A panel at one end of a row of columns (`.lc-side-panel`, with
  * `.lc-side-panel-start` or `.lc-side-panel-end`), widened by dragging its
  * inner edge (`.lc-side-panel-edge`, `.lc-side-panel-edge-held` while dragged)
  * and reset to its least width by double-clicking it. The width dragged to is
  * kept for as long as the page is, between its least and greatest widths, and
  * never takes more room than the row's growing columns can give up. A page's
  * own `min-width` or `max-width` on the panel outweighs those it was given.
  *
  * The panel is a column of its contents, stretched to its row's height, so its
  * background ends where the row does: if anything beside it may be taller than
  * the row, that column should scroll within the row rather than overflow it.
  */
object SidePanel:

  /** Which end of its row, along the line of text, a panel stands at. */
  enum Side:

    /** Where a line of text begins. */
    case Start

    /** Where a line of text ends. */
    case End

  /**
    * Renders a panel.
    *
    * @param side
    *   The end of its row it stands at, its edge on the other side.
    *
    * @param minWidth
    *   Its least width, a CSS length such as `240px`.
    *
    * @param maxWidth
    *   Its greatest width, a CSS length such as `50vw`.
    *
    * @param contents
    *   What it holds, and any modifiers of the panel itself.
    *
    * @return
    *   The panel.
    */
  def apply
    (
      side: Side,
      minWidth: String = "0px",
      maxWidth: String = "50vw",
    )
    (contents: Modifier[HtmlElement]*)
    : HtmlElement = div(
    styles,
    panelStyle,
    if side == Side.Start then startStyle else endStyle,
    least := minWidth,
    most  := maxWidth,
    contents,
    edge(side),
  )

  /** The width a panel was dragged to, set on it by its edge. */
  private val dragged = "--lc-side-panel-width"

  // Custom properties, not inline styles, so that a page's rules outweigh them.
  private val least: StyleProp[String] = styleProp("--lc-side-panel-min-width")

  private val most: StyleProp[String] = styleProp("--lc-side-panel-max-width")

  private def edge(side: Side): HtmlElement = div(
    edgeStyle,
    aria.hidden := true,
    inContext(edge =>
      val holding =
        (event: dom.PointerEvent) => edge.ref.hasPointerCapture(event.pointerId)
      List(
        cls(held) <--
          EventStream
            .merge(
              edge.events(onPointerDown.filter(_.button == 0)).mapTo(true),
              edge.events(lostPointerCapture).mapTo(false),
            )
            .startWith(false),
        onPointerDown.filter(_.button == 0) --> { event =>
          event.preventDefault()
          edge.ref.setPointerCapture(event.pointerId)
        },
        onPointerMove.filter(holding) -->
          (event =>
            widen(
              edge.ref.parentElement,
              side,
              event.clientX,
            )
          ),
        onDblClick -->
          (_ => edge.ref.parentElement.style.removeProperty(dragged): Unit),
      ),
    ),
  )

  /**
    * Moves the panel's edge to `x`, no further than its greatest width and its
    * growing siblings allow.
    */
  private def widen
    (
      panel: dom.html.Element,
      side: Side,
      x: Double,
    )
    : Unit =
    val box   = panel.getBoundingClientRect()
    val style = dom.window.getComputedStyle(panel)
    val rtl   = style.direction == "rtl"
    val width =
      if (side == Side.Start) != rtl then x - box.left else box.right - x
    val room = (box.width + siblings(panel).map(slack).sum).min(
      pixels(style.maxWidth).getOrElse(Double.PositiveInfinity),
    )
    panel.style.setProperty(dragged, s"${ width.min(room) }px")

  private def siblings(panel: dom.html.Element): List[dom.Element] = Option(
    panel.parentElement,
  ).toList
    .flatMap(parent =>
      List.tabulate(parent.children.length)(parent.children(_)),
    )
    .filterNot(_ == panel)

  /** How far an element growing into its container's room can narrow. */
  private def slack(element: dom.Element): Double =
    val style = dom.window.getComputedStyle(element)
    val grows = style.getPropertyValue("flex-grow").toDoubleOption.exists(_ > 0)
    val narrowest = pixels(style.minWidth).getOrElse(0.0)
    if grows then (element.getBoundingClientRect().width - narrowest).max(0)
    else 0

  /** A computed length in pixels, none for `none`, `auto` or a percentage. */
  private def pixels(length: String): Option[Double] = length
    .stripSuffix("px")
    .toDoubleOption

  private val panelStyle = style("lc-side-panel")(
    position      := "relative",
    flex          := s"0 1 var($dragged, 0px)",
    minWidth      := s"var(${ least.name }, 0px)",
    maxWidth      := s"var(${ most.name }, none)",
    minHeight     := "0",
    display       := "flex",
    flexDirection := "column",
    background    := Theme.sidePanel.value,
  )

  private val startStyle = style("lc-side-panel-start")(
    borderInlineEnd := s"1px solid ${ Theme.border.value }",
  )

  private val endStyle = style("lc-side-panel-end")(
    borderInlineStart := s"1px solid ${ Theme.border.value }",
  )

  // A strip astride the panel's border, which lights while it is hovered or
  // dragged.
  private val edgeStyle = style("lc-side-panel-edge")(
    position   := "absolute",
    insetBlock := "0",
    zIndex     := "2",
    width.px(9),
    cursor      := "col-resize",
    touchAction := "none",
    userSelect  := "none",
  )

  /** The class an edge has while it is dragged. */
  private val held = "lc-side-panel-edge-held"

  private val styles = Stylesheet.layered(Theme.layer)(
    panelStyle,
    startStyle,
    endStyle,
    edgeStyle,
    rule(s"${ startStyle.selector } > ${ edgeStyle.selector }")(
      insetInlineEnd := "-5px",
    ),
    rule(s"${ endStyle.selector } > ${ edgeStyle.selector }")(
      insetInlineStart := "-5px",
    ),
    rule(s"${ edgeStyle.selector }::after")(
      contentCss       := "\"\"",
      position         := "absolute",
      insetBlock       := "0",
      insetInlineStart := "3px",
      width.px(3),
      transition := "background-color 0.15s ease",
    ),
    rule(s"${ edgeStyle.selector }:hover::after, .$held::after")(
      background := Theme.accent.value,
    ),
    // Nothing on the page is selected while an edge is dragged across it.
    rule(s":root:has(.$held)")(userSelect := "none"),
  )
