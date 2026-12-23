package com.alecdorrington.laminarcomponents

import com.raquo.laminar.api.L.*
import org.scalajs.dom

/**
  * A field's text: whichever came last, the typing or a change of `put`, so
  * that a field may be cleared or filled from outside without a [[Var]].
  *
  * @param put
  *   The text put in the field from outside, as when it is cleared once sent.
  */
final class FieldText(put: Signal[String] = Val("")):

  private val typing = new EventBus[String]

  /** The text in the field. */
  val text: Signal[String] = put.updates(_.mergeWith(typing.events))

  /** The binder making a field show and follow [[text]]. */
  val control: Binder[HtmlElement] = controlled(
    value <-- text,
    onInput.mapToValue --> typing,
  )

object FieldText:

  /**
    * Makes a field's text, emptied by every clearing.
    *
    * @param clearings
    *   The events emptying the field.
    *
    * @return
    *   The field's text.
    */
  def clearedBy(clearings: EventStream[Any]): FieldText =
    FieldText(clearings.mapTo("").startWith(""))

  /**
    * Makes a field edit text stored elsewhere, such as a name, which is sent
    * only as the field is left. The stored text replaces the field's only while
    * the field is unfocused, so that an untouched field never undoes a change
    * made elsewhere, and a field left blank, or as it was found, shows the
    * stored text again.
    *
    * @param stored
    *   The text as stored.
    *
    * @param commit
    *   The callback given the text the field was left with, trimmed, never
    *   blank nor the stored text, and a function putting the stored text back
    *   in the field, as when the change is refused.
    *
    * @return
    *   The modifier making its field edit the text.
    */
  def committed
    (stored: Signal[String])
    (commit: (String, () => Unit) => Unit)
    : Modifier[Input] = inContext[Input]: field =>
    List(
      stored --> { text =>
        if dom.document.activeElement != field.ref then field.ref.value = text
      },
      field
        .events(onFocus.mapToValue)
        .flatMapSwitch(before =>
          field.events(onBlur.mapToValue).map((before, _)),
        )
        .withCurrentValueOf(stored) --> { (before, typed, kept) =>
          val restore = () => field.ref.value = kept
          val changed = typed.trim
          if changed.isEmpty || typed == before || changed == kept then
            restore()
          else commit(changed, restore)
        },
    )
