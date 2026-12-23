package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcss.Css.{rule, style}
import com.alecdorrington.laminarcss.CssProps.inset
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*
import org.scalajs.dom

/**
  * A button opening something beside it, such as a menu or a small dialog,
  * which is built as it opens and closed by the button again, a click anywhere
  * else, Escape, or by itself. Clicks within what it opens never reach the
  * document.
  *
  * Drawn as `.lc-popover`, its button `.lc-popover-toggle`, and what it opens
  * `.lc-popover-body`, either `.lc-popover-hung` or `.lc-popover-fixed`, whose
  * `data-side` is `below` or `above`, whichever side of the button it stands
  * on, and whose `--lc-popover-room` is the height it has room for there.
  */
object Popover:

  /** How what a popover opens is placed beside its button. */
  enum Placement:

    /**
      * Within the popover, beneath its button, or above it where there is more
      * room and too little beneath. Along the line it stands where its own
      * rules put it, and whatever clips or scrolls the popover clips it too.
      */
    case Hung

    /**
      * Over the page, beside its button and never past the window's edges,
      * placed again on every scroll and resize, so that nothing clips it.
      */
    case Fixed

  /**
    * Renders a button and what it opens.
    *
    * @param toggle
    *   The button's content and modifiers, given whether it is open.
    *
    * @param placement
    *   How what it opens is placed.
    *
    * @param openings
    *   What else opens it.
    *
    * @param closings
    *   What else closes it.
    *
    * @param body
    *   What it opens, built at each opening, given a function closing it.
    *
    * @return
    *   The popover.
    */
  def apply
    (
      toggle: Signal[Boolean] => Modifier[HtmlElement],
      placement: Placement = Placement.Hung,
      openings: EventStream[Any] = EventStream.empty,
      closings: EventStream[Any] = EventStream.empty,
    )
    (body: (() => Unit) => HtmlElement)
    : HtmlElement =
    val flips   = new EventBus[Unit]
    val choices = new EventBus[Unit]
    div(
      styles,
      popoverStyle,
      inContext: popover =>
        val open = Toggle.flag(
          flips.events,
          EventStream.merge(
            choices.events,
            closings,
            documentEvents(_.onClick).filterNot(within(popover.ref)),
            documentEvents(_.onKeyDown).filter(_.key == "Escape"),
          ),
          openings,
        )
        val opener = button(
          typ := "button",
          toggleStyle,
          aria.expanded <-- open,
          toggle(open),
          onClick.mapToUnit --> flips,
        )
        List(
          opener,
          child.maybe <-- open.map(Option.when(_)(placed(
            body(() => choices.emit(())),
            opener.ref,
            placement,
          ))),
        ),
    )

  private def within(element: dom.Element)(event: dom.Event): Boolean =
    event.target match
      case node: dom.Node => element.contains(node)
      case _              => false

  private def placed
    (
      body: HtmlElement,
      opener: dom.Element,
      placement: Placement,
    )
    : HtmlElement = body.amend(
    bodyStyle,
    if placement == Placement.Fixed then fixedStyle else hungStyle,
    onClick --> (_.stopPropagation()),
    onMountCallback(context => place(context.thisNode.ref, opener, placement)),
    // Again whenever it changes size, as one that outgrows the room on its
    // side moves to the other.
    Resized(place(_, opener, placement)),
    Option.when(placement == Placement.Fixed)(
      // Not on its own scrolling, which would move nothing but measure anew.
      List(
        documentEvents(_.onScroll.useCapture).filterNot(within(body.ref)),
        windowEvents(_.onResize),
      ).map(_ --> (_ => place(body.ref, opener, placement))),
    ),
  )

  private def place
    (
      body: dom.HTMLElement,
      opener: dom.Element,
      placement: Placement,
    )
    : Unit =
    val box  = opener.getBoundingClientRect()
    val page = dom.document.documentElement
    // Measured with all the room it could want, to see whether it fits.
    body.style.setProperty(room, "100000px")
    val above = box.top - apart - clearance
    val below = page.clientHeight - box.bottom - apart - clearance
    val up    = body.offsetHeight > below && above > below
    body
      .style
      .setProperty(
        room,
        pixels((if up then above else below) max 0),
      )
    body.setAttribute(
      "data-side",
      if up then "above" else "below",
    )
    if placement == Placement.Fixed then fix(body, box, up)

  // Fixed positions are physical in either direction, so this sets `left`, and
  // the direction picks only which edge of the button to start from.
  private def fix
    (
      body: dom.HTMLElement,
      box: dom.DOMRect,
      up: Boolean,
    )
    : Unit =
    val page  = dom.document.documentElement
    val start =
      if dom.window.getComputedStyle(body).direction == "rtl" then
        box.right - body.offsetWidth
      else box.left
    val height = body.offsetHeight
    body.style.left = pixels(kept(
      start,
      body.offsetWidth,
      page.clientWidth,
    ))
    body.style.top = pixels(kept(
      if up then box.top - apart - height else box.bottom + apart,
      height,
      page.clientHeight,
    ))

  private def kept(at: Double, size: Double, within: Double): Double = at min
    (within - size - clearance) max clearance

  private def pixels(length: Double): String = s"${ length }px"

  /** How far what it opens stands from its button, in pixels. */
  private val apart = 4.0

  /** How far what it opens stays from the window's edges, in pixels. */
  private val clearance = 8.0

  private val room = "--lc-popover-room"

  private val popoverStyle = style("lc-popover")(position.relative)

  private val toggleStyle =
    style("lc-popover-toggle")(font := "inherit", cursor.pointer)

  private val bodyStyle = style("lc-popover-body")(zIndex := 30)

  private val hungStyle = style("lc-popover-hung")(
    position.absolute,
    top := s"calc(100% + ${ apart }px)",
    rule("&[data-side='above']")(
      top    := "auto",
      bottom := s"calc(100% + ${ apart }px)",
    ),
  )

  private val fixedStyle =
    style("lc-popover-fixed")(position.fixed, inset := "auto")

  private val styles = Stylesheet.layered(Theme.layer)(
    popoverStyle,
    toggleStyle,
    bodyStyle,
    hungStyle,
    fixedStyle,
  )
