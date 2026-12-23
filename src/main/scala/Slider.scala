package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcss.Css.{rule, style}
import com.alecdorrington.laminarcss.CssProps.{
  appearance, fontVariantNumeric, insetInline, insetInlineStart,
  webkitAppearance,
}
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*

/**
  * A slider choosing a number along a line, with what it stands at written over
  * its thumb, and any marks of other numbers on the line, each written beneath
  * it, such as where the number stood before.
  *
  * Drawn as `.lc-slider` (`.lc-slider-locked` while it cannot be moved), its
  * name `.lc-slider-name`, and its `.lc-slider-track` holding the
  * `.lc-slider-line`, the `.lc-slider-field` that is dragged, and the
  * `.lc-slider-mark`s: `.lc-slider-chosen` for the number chosen and
  * `.lc-slider-other` for each other, with its `.lc-slider-ball`, each written
  * in a `.lc-slider-figure`.
  */
object Slider:

  /**
    * A number marked on a slider's line.
    *
    * @param at
    *   The number, which stands at the line's start while it is not one.
    *
    * @param written
    *   The number as it is written by its mark.
    */
  final case class Mark
    (
      at: Signal[Double],
      written: Signal[String],
    )

  /**
    * Renders a slider.
    *
    * @param name
    *   What it chooses, written over it and said by screen readers.
    *
    * @param chosen
    *   The number chosen.
    *
    * @param choose
    *   The callback given each number it is moved to.
    *
    * @param most
    *   The number at the line's end.
    *
    * @param least
    *   The number at the line's start.
    *
    * @param marks
    *   The other numbers marked on the line.
    *
    * @param locked
    *   Whether it cannot be moved.
    *
    * @return
    *   The slider.
    */
  def apply
    (
      name: String,
      chosen: Mark,
      choose: Double => Unit,
      most: Double,
      least: Double = 0,
      marks: List[Mark] = Nil,
      locked: Signal[Boolean] = Val(false),
    )
    : HtmlElement =
    def place(number: Double): String = s"${
        if number.isNaN then 0
        else ((number - least) / (most - least) * 100).max(0).min(100)
      }%"
    def marked(kind: Modifier[HtmlElement], mark: Mark): HtmlElement = span(
      markStyle,
      kind,
      insetInlineStart <-- mark.at.map(place),
    )
    div(
      styles,
      sliderStyle,
      lockedStyle.when(locked),
      span(nameStyle, name),
      div(
        trackStyle,
        div(lineStyle),
        marks.map(mark =>
          marked(otherStyle, mark).amend(span(ballStyle), figure(mark)),
        ),
        marked(chosenStyle, chosen).amend(figure(chosen)),
        field(
          name,
          chosen.at,
          choose,
          most = most,
          least = least,
        )(
          fieldStyle,
          aria.valueText <-- chosen.written,
          disabled <-- locked,
        ),
      ),
    )

  /**
    * Renders the bare field of a slider, the browser's own, for a page that
    * draws the rest itself.
    *
    * @param name
    *   What it chooses, as screen readers say.
    *
    * @param chosen
    *   The number chosen, the least while it is not one.
    *
    * @param choose
    *   The callback given each number it is moved to.
    *
    * @param settle
    *   The callback run once it is let go.
    *
    * @param most
    *   The greatest number it chooses.
    *
    * @param least
    *   The least number it chooses.
    *
    * @param step
    *   The step between the numbers it chooses, any number unless given.
    *
    * @param more
    *   Any modifiers of the field.
    *
    * @return
    *   The field.
    */
  def field
    (
      name: String,
      chosen: Signal[Double],
      choose: Double => Unit,
      settle: () => Unit = () => (),
      most: Double = 100,
      least: Double = 0,
      step: Option[Double] = None,
    )
    (more: Modifier[Input]*)
    : Input = input(
    typ        := "range",
    minAttr    := written(least),
    maxAttr    := written(most),
    stepAttr   := step.fold("any")(written),
    aria.label := name,
    controlled(
      value <--
        chosen.map(number => written(if number.isNaN then least else number)),
      onInput.mapToValue --> (raw => raw.toDoubleOption.foreach(choose)),
    ),
    onChange --> (_ => settle()),
    more,
  )

  private def figure(mark: Mark): HtmlElement = span(
    figureStyle,
    dir := "ltr",
    child.text <-- mark.written,
  )

  // A whole number without the decimal point the JVM would write it with.
  private def written(number: Double): String =
    if number.isWhole then number.toLong.toString else number.toString

  private val thumb = s"0 0 0 1px ${ Theme.accent.value }"

  private val sliderStyle = style("lc-slider")(
    display.flex,
    flexDirection.column,
    minWidth := "0",
  )

  private val lockedStyle = style("lc-slider-locked")(opacity := 0.5)

  private val nameStyle = style("lc-slider-name")(
    fontSize.px(12),
    color := Theme.textMuted.value,
  )

  private val trackStyle =
    style("lc-slider-track")(position.relative, height.px(54))

  private val lineStyle = style("lc-slider-line")(
    position.absolute,
    insetInline := "0",
    top.px(25),
    height.px(4),
    borderRadius.px(2),
    background := Theme.border.value,
  )

  // A mark has no width, so that what it holds is centred on its place.
  private val markStyle = style("lc-slider-mark")(
    position.absolute,
    display.flex,
    flexDirection.column,
    alignItems.center,
    width := "0",
    pointerEvents.none,
  )

  private val chosenStyle = style("lc-slider-chosen")(top := "0")

  private val otherStyle = style("lc-slider-other")(top.px(18))

  private val figureStyle = style("lc-slider-figure")(
    fontSize.px(13),
    lineHeight         := "18px",
    fontWeight         := "600",
    fontVariantNumeric := "tabular-nums",
    whiteSpace.nowrap,
    color := Theme.text.value,
    rule(s"${ otherStyle.selector } &")(
      fontWeight := "400",
      color      := Theme.textMuted.value,
    ),
  )

  private val ballStyle = style("lc-slider-ball")(
    flex := "0 0 auto",
    width.px(12),
    height.px(12),
    margin       := "3px 0",
    borderRadius := "50%",
    background   := Theme.borderStrong.value,
  )

  // The thumb's middle runs the whole line, so the field reaches past it.
  private val fieldStyle = style("lc-slider-field")(
    position.absolute,
    top.px(18),
    insetInlineStart := "-9px",
    width            := "calc(100% + 18px)",
    height.px(18),
    margin.px(0),
    padding.px(0),
    background       := "none",
    appearance       := "none",
    webkitAppearance := "none",
    cursor.pointer,
    rule("&:disabled")(cursor := "default"),
    rule("&::-webkit-slider-runnable-track")(
      height.px(18),
      background := "none",
    ),
    rule("&::-moz-range-track")(height.px(18), background := "none"),
    rule("&::-webkit-slider-thumb")(
      webkitAppearance := "none",
      width.px(18),
      height.px(18),
      boxSizing    := "border-box",
      border       := s"2px solid ${ Theme.surface.value }",
      borderRadius := "50%",
      background   := Theme.accent.value,
      boxShadow    := thumb,
    ),
    rule("&::-moz-range-thumb")(
      width.px(18),
      height.px(18),
      boxSizing    := "border-box",
      border       := s"2px solid ${ Theme.surface.value }",
      borderRadius := "50%",
      background   := Theme.accent.value,
      boxShadow    := thumb,
    ),
    rule("&:focus-visible")(outline := "none"),
    rule("&:focus-visible::-webkit-slider-thumb")(
      boxShadow := s"$thumb, 0 0 0 4px ${ Theme.accentSoft.value }",
    ),
    rule("&:focus-visible::-moz-range-thumb")(
      boxShadow := s"$thumb, 0 0 0 4px ${ Theme.accentSoft.value }",
    ),
  )

  private val styles = Stylesheet.layered(Theme.layer)(
    sliderStyle,
    lockedStyle,
    nameStyle,
    trackStyle,
    lineStyle,
    markStyle,
    chosenStyle,
    otherStyle,
    figureStyle,
    ballStyle,
    fieldStyle,
  )
