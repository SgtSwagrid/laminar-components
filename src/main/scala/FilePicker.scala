package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcss.Css.{rule, style}
import com.alecdorrington.laminarcss.CssProps.clipPath
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*
import org.scalajs.dom
import scala.scalajs.js
import scala.scalajs.js.typedarray.{ArrayBuffer, Uint8Array}

/**
  * A button choosing files from the reader's device: a label drawn as the page
  * likes over the browser's own file field, which is kept out of sight but
  * within reach of the keyboard.
  *
  * Drawn as `.lc-file-picker`, its field `.lc-file-field`.
  */
object FilePicker:

  /**
    * Renders a button choosing files.
    *
    * @param accepted
    *   The media types and endings of the files offered, separated by commas,
    *   as [[FileFormat.accepting]] lists them.
    *
    * @param choose
    *   The callback given the files chosen, each time some are.
    *
    * @param field
    *   Any modifiers of the file field itself, as `multiple := true`.
    *
    * @param contents
    *   The button's content and modifiers.
    *
    * @return
    *   The button.
    */
  def apply
    (
      accepted: String,
      choose: List[dom.File] => Unit,
      field: Modifier[Input] = emptyMod,
    )
    (contents: Modifier[HtmlElement]*)
    : HtmlElement = label(
    styles,
    pickerStyle,
    contents,
    input(
      typ := "file",
      fieldStyle,
      accept := accepted,
      field,
      inContext(chosen =>
        onChange --> { _ =>
          choose(chosen.ref.files.toList)
          // Cleared, so that the same file can be chosen again.
          chosen.ref.value = ""
        },
      ),
    ),
  )

  /**
    * Reads a file's bytes.
    *
    * @param file
    *   The file.
    *
    * @return
    *   The file's bytes, once read.
    */
  def bytes(file: dom.File): EventStream[Uint8Array] = EventStream
    .fromJsPromise(
      file
        .asInstanceOf[js.Dynamic]
        .arrayBuffer()
        .asInstanceOf[js.Promise[ArrayBuffer]],
    )
    .map(Uint8Array(_))

  private val pickerStyle = style("lc-file-picker")(
    position.relative,
    cursor.pointer,
    rule("&:focus-within")(boxShadow := Theme.focusRing.value),
  )

  private val fieldStyle = style("lc-file-field")(
    position.absolute,
    width.px(1),
    height.px(1),
    opacity := 0,
    overflow.hidden,
    clipPath := "inset(50%)",
  )

  private val styles = Stylesheet.layered(Theme.layer)(pickerStyle, fieldStyle)
