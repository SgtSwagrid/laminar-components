package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcss.Css.{rule, style}
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*
import scala.scalajs.js
import scala.util.matching.Regex

/**
  * A field searching what is listed beside it as its text is typed, and the
  * folding that lets text be found whatever its letters' case or accents.
  *
  * Drawn as `.lc-search-box`.
  */
object SearchBox:

  /**
    * Renders a search field.
    *
    * @param query
    *   The text searched for, which the field shows and follows.
    *
    * @param hint
    *   What the field searches, as "Search books", shown while it is empty and
    *   said by screen readers.
    *
    * @param more
    *   Any modifiers of the field.
    *
    * @return
    *   The field.
    */
  def apply(query: FieldText, hint: String)(more: Modifier[Input]*): Input =
    input(
      styles,
      typ := "search",
      boxStyle,
      placeholder := hint,
      aria.label  := hint,
      query.control,
      more,
    )

  /**
    * Folds text for searching: in lower case, without accents and without space
    * at either end, so that `eleve` finds `Élève`.
    *
    * @param text
    *   The text, sought or searched.
    *
    * @return
    *   The text as it is compared.
    */
  def folded(text: String): String = accents
    .replaceAllIn(
      text.asInstanceOf[js.Dynamic].normalize("NFD").asInstanceOf[String],
      "",
    )
    .toLowerCase
    .trim

  /**
    * Tests text for what is sought, their case and accents aside.
    *
    * @param sought
    *   What is sought, as typed.
    *
    * @return
    *   Whether a text holds it.
    */
  def finds(sought: String): String => Boolean =
    val wanted = folded(sought)
    text => folded(text).contains(wanted)

  private val accents: Regex = "[\\u0300-\\u036f]".r

  private val boxStyle = style("lc-search-box")(
    width    := "100%",
    minWidth := "0",
    padding  := "6px 8px",
    font     := "inherit",
    fontSize.px(13),
    color        := Theme.text.value,
    background   := Theme.surface.value,
    border       := s"1px solid ${ Theme.border.value }",
    borderRadius := Theme.radiusSmall.value,
    outline      := "none",
    rule("&:focus")(
      borderColor := Theme.accent.value,
      boxShadow   := Theme.focusRing.value,
    ),
  )

  private val styles = Stylesheet.layered(Theme.layer)(boxStyle)
