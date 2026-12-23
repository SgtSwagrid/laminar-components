package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcss.Css.{rule, style}
import com.alecdorrington.laminarcss.CssProps.{
  inset, maxBlockSize, maxInlineSize,
}
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*
import com.raquo.laminar.codecs.Codec
import com.raquo.laminar.nodes.RootNode
import org.scalajs.dom

/**
  * A dialog over the whole page, which keeps the focus within itself and is
  * closed by Escape or a press beside it. Of several open at once, only the one
  * opened last hears the keys. Closing gives the focus back to whatever had it
  * as the dialog was made, unless closing moved it elsewhere.
  *
  * Drawn as `.lc-dialog` over a `.lc-dialog-backdrop`, in a `.lc-dialog-host`
  * where [[over]] draws it.
  */
object Dialog:

  /**
    * Renders a dialog.
    *
    * @param close
    *   The function closing it, called on Escape or a press beside it, which is
    *   to take the dialog off the page.
    *
    * @param contents
    *   What the dialog holds, and any modifiers of its box, which ought to name
    *   it, as by `aria.label`.
    *
    * @return
    *   The dialog's backdrop, holding it.
    */
  def apply(close: () => Unit)(contents: Modifier[HtmlElement]*): HtmlElement =
    val opener = focused
    // Only a press and release both on the backdrop close it, so that a drag
    // begun inside the dialog does not.
    val presses = new EventBus[Boolean]
    val box     = div(
      dialogStyle,
      role     := "dialog",
      tabIndex := -1,
      modal    := "true",
      contents,
    )
    div(
      styles,
      backdropStyle,
      onMouseDown.map(beside) --> presses,
      onClick
        .filter(beside)
        .compose(_.sample(presses.events.startWith(false)).filter(identity)) -->
        (_ => close()),
      // On the whole document, as a click on the dialog's text leaves the focus
      // outside it.
      documentEvents(_.onKeyDown).filter(_ =>
        shown.lastOption.contains(box.ref),
      ) -->
        (event =>
          event.key match
            case "Escape" => close()
            case "Tab"    => trapFocus(box.ref, event)
            case _        => ()
        ),
      onMountUnmountCallback(
        mount = _ => opened(box.ref),
        unmount = _ => closed(box.ref, opener),
      ),
      box,
    )

  /**
    * Draws what a signal gives over the whole page from the document's body,
    * for as long as the element given this is mounted, so that nothing the
    * element lies within clips it or places a fixed box within itself.
    *
    * @param content
    *   What is drawn, usually a dialog, while there is any.
    *
    * @return
    *   The modifier drawing it.
    */
  def over(content: Signal[Option[HtmlElement]]): Modifier[HtmlElement] =
    onMountUnmountCallbackWithState[HtmlElement, (dom.Element, RootNode)](
      mount = _ =>
        val host = dom.document.createElement("div")
        dom.document.body.appendChild(host)
        host -> render(
          host,
          div(
            cls := "lc-dialog-host",
            child.maybe <-- content,
          ),
        )
      ,
      unmount = (_, mounted) =>
        val (host, root) = mounted
        root.unmount()
        host.parentNode.removeChild(host): Unit,
    )

  /** The dialogs on the page, in the order they were opened. */
  private var shown = Vector.empty[dom.Element]

  private def opened(box: dom.HTMLElement): Unit =
    shown = shown :+ box
    // Once its contents are mounted, any of which may have taken the focus.
    dom
      .window
      .setTimeout(
        () => if !box.contains(dom.document.activeElement) then box.focus(),
        0,
      ): Unit

  private def closed
    (
      box: dom.HTMLElement,
      opener: Option[dom.HTMLElement],
    )
    : Unit =
    shown = shown.filterNot(_ == box)
    val active = dom.document.activeElement
    if active == null || active == dom.document.body || box.contains(active)
    then opener.filter(dom.document.contains(_)).foreach(_.focus())

  private def trapFocus
    (
      box: dom.HTMLElement,
      event: dom.KeyboardEvent,
    )
    : Unit =
    val stops   = focusable(box)
    val current = dom.document.activeElement
    val target  =
      if !stops.contains(current) then
        Some(if event.shiftKey then stops.lastOption else stops.headOption).map(
          _.getOrElse(box),
        )
      else if event.shiftKey && stops.headOption.contains(current) then
        stops.lastOption
      else if !event.shiftKey && stops.lastOption.contains(current) then
        stops.headOption
      else None
    target.foreach: element =>
      event.preventDefault()
      element.focus()

  /** What the Tab key stops at within a dialog, in order, hidden things aside. */
  private def focusable(box: dom.HTMLElement): Vector[dom.HTMLElement] = box
    .querySelectorAll(
      "a[href], button:not(:disabled), input:not(:disabled), " +
        "select:not(:disabled), textarea:not(:disabled), " +
        "[tabindex]:not([tabindex='-1'])",
    )
    .toVector
    .map(_.asInstanceOf[dom.HTMLElement])
    .filter(_.getClientRects().length > 0)

  private def beside(event: dom.MouseEvent): Boolean = event.target ==
    event.currentTarget

  private def focused: Option[dom.HTMLElement] =
    dom.document.activeElement match
      case element: dom.HTMLElement => Some(element)
      case _                        => None

  private val modal: HtmlAttr[String] = htmlAttr("aria-modal", Codec.stringAsIs)

  private val backdropStyle = style("lc-dialog-backdrop")(
    position.fixed,
    inset  := "0",
    zIndex := 100,
    display.flex,
    alignItems.center,
    justifyContent.center,
    padding.px(16),
    background := "rgba(16, 24, 40, 0.35)",
  )

  // No wider or taller than the window leaves it, scrolling within itself.
  private val dialogStyle = style("lc-dialog")(
    boxSizing     := "border-box",
    maxInlineSize := "100%",
    maxBlockSize  := "100%",
    overflow      := "hidden auto",
    padding       := "20px 22px 18px",
    background    := Theme.surface.value,
    border        := s"1px solid ${ Theme.border.value }",
    borderRadius  := Theme.radius.value,
    boxShadow     := Theme.shadow.value,
    rule("&:focus")(outline := "none"),
  )

  private val styles =
    Stylesheet.layered(Theme.layer)(backdropStyle, dialogStyle)
