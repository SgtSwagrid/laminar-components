package com.alecdorrington.laminarcomponents

import com.raquo.laminar.api.L.*

/**
  * Something a button shows and hides in place, such as the details beneath a
  * row, closed until its button is pressed.
  *
  * @param closings
  *   What else hides it.
  */
final class Disclosure private (closings: EventStream[Any]):

  private val flips = new EventBus[Unit]

  /** Whether it is shown. */
  val open: Signal[Boolean] = Toggle.flag(flips.events, closings)

  /** The modifier making a button the one that shows and hides it. */
  val toggle: Modifier[HtmlElement] = Disclosure.toggle(open, flips.writer)

  /**
    * Draws what it shows, built each time it is shown.
    *
    * @param contents
    *   What it shows.
    *
    * @return
    *   The modifier drawing it within its element while it is shown.
    */
  def region(contents: => HtmlElement): Modifier[HtmlElement] = child.maybe <--
    open.map(Option.when(_)(contents))

object Disclosure:

  /**
    * Makes something shown and hidden by a button, hidden at first.
    *
    * @param closings
    *   What else hides it.
    *
    * @return
    *   A disclosure of its own.
    */
  def apply(closings: EventStream[Any] = EventStream.empty): Disclosure =
    new Disclosure(closings)

  /**
    * Makes a button the one that shows and hides something kept elsewhere: it
    * says whether that is shown, as screen readers hear, and asks for it to be
    * flipped at each press.
    *
    * @param open
    *   Whether it is shown.
    *
    * @param flips
    *   Told at each press.
    *
    * @return
    *   The modifier making its element that button.
    */
  def toggle
    (
      open: Signal[Boolean],
      flips: Observer[Unit],
    )
    : Modifier[HtmlElement] = List[Modifier[HtmlElement]](
    typ := "button",
    aria.expanded <-- open,
    onClick.mapToUnit --> flips,
  )
