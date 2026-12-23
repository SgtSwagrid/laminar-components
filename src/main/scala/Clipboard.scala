package com.alecdorrington.laminarcomponents

import com.raquo.laminar.api.L
import com.raquo.laminar.api.L.*
import org.scalajs.dom
import scala.scalajs.js

/**
  * The clipboard, which a page reaches only where it is served securely, and
  * only as its reader lets it.
  *
  * A [[button]] is drawn as `.lc-copy-button`, and `.lc-copied` for a moment
  * once it has copied.
  */
object Clipboard:

  /**
    * Copies text to the clipboard.
    *
    * @param text
    *   The text.
    *
    * @return
    *   A stream emitting once whether it was copied.
    */
  def write(text: String): EventStream[Boolean] =
    if !writable then EventStream.fromValue(false)
    else
      EventStream
        .fromJsPromise(clipboard.writeText(text).asInstanceOf[js.Promise[Unit]])
        .mapTo(true)
        .recover { case _ => Some(false) }

  /**
    * Whether the page may ask to read the clipboard at all.
    *
    * @return
    *   Whether [[read]] can give anything.
    */
  def readable: Boolean = !js.isUndefined(clipboard) &&
    !js.isUndefined(clipboard.readText)

  /**
    * Reads the clipboard's text, asked for at once, so call it from the gesture
    * asking for it.
    *
    * @return
    *   A stream emitting once the text, or `None` where it may not be read.
    */
  def read(): EventStream[Option[String]] =
    if !readable then EventStream.fromValue(None)
    else
      EventStream
        .fromJsPromise(clipboard.readText().asInstanceOf[js.Promise[String]])
        .map(Option(_))
        .recover { case _ => Some(None) }

  /**
    * Renders a button copying a text, which says so for a moment once it has.
    *
    * @param text
    *   The text to copy, as it stands when pressed.
    *
    * @param caption
    *   What the button says.
    *
    * @param copied
    *   What it says once it has copied.
    *
    * @param contents
    *   Any modifiers of the button.
    *
    * @return
    *   The button.
    */
  def button
    (
      text: Signal[String],
      caption: String,
      copied: String,
    )
    (contents: Modifier[HtmlElement]*)
    : HtmlElement =
    val copies = new EventBus[Unit]
    val shown  = copies
      .events
      .flatMapSwitch(_ =>
        EventStream.merge(
          EventStream.fromValue(true),
          EventStream.delay(copiedForMillis, false),
        ),
      )
      .startWith(false)
    L.button(
      typ := "button",
      cls := "lc-copy-button",
      cls("lc-copied") <-- shown,
      child.text <-- shown.map(if _ then copied else caption),
      onClick.compose(
        _.sample(text).flatMapSwitch(write).filter(identity).mapToUnit,
      ) --> copies,
      contents,
    )

  /** How long a button says it has copied, in milliseconds. */
  private val copiedForMillis = 2000

  private def clipboard: js.Dynamic = dom
    .window
    .navigator
    .asInstanceOf[js.Dynamic]
    .clipboard

  private def writable: Boolean = !js.isUndefined(clipboard) &&
    !js.isUndefined(clipboard.writeText)
