package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcss.Css.{rule, style}
import com.alecdorrington.laminarcss.CssProps.{
  insetInlineEnd, overscrollBehavior,
}
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*

/**
  * A drop-down menu, a [[Popover]] of choices, closed by a choice, a click
  * elsewhere, or Escape.
  *
  * Drawn as `.lc-menu`, its button `.lc-menu-toggle`, the list `.lc-menu-list`
  * and its choices `.lc-menu-item`.
  */
object Menu:

  /**
    * Renders a button opening a menu beneath it.
    *
    * @param toggle
    *   The button's content and modifiers.
    *
    * @param items
    *   The choices, built when the menu opens, given a function closing it.
    *
    * @return
    *   The button and its menu.
    */
  def apply
    (toggle: Modifier[HtmlElement]*)
    (items: (() => Unit) => List[HtmlElement])
    : HtmlElement = Popover(_ =>
    List[Modifier[HtmlElement]](cls := "lc-menu-toggle", toggle),
  )(close => div(listStyle, items(close))).amend(styles, cls := "lc-menu")

  /**
    * Renders a choice of a menu.
    *
    * @param close
    *   The function closing the menu, as [[apply]] gives it.
    *
    * @param act
    *   What choosing it does, after the menu closes.
    *
    * @param contents
    *   The choice's content and modifiers.
    *
    * @return
    *   The choice.
    */
  def item
    (close: () => Unit, act: () => Unit)
    (contents: Modifier[HtmlElement]*)
    : HtmlElement = button(
    itemStyle,
    contents,
    onClick --> { _ =>
      close()
      act()
    },
  )

  private val listStyle = style("lc-menu-list")(
    insetInlineEnd := "0",
    minWidth.px(160),
    maxHeight          := "min(420px, max(160px, var(--lc-popover-room)))",
    overflow           := "hidden auto",
    overscrollBehavior := "contain",
    padding.px(6),
    background   := Theme.surface.value,
    border       := s"1px solid ${ Theme.border.value }",
    borderRadius := Theme.radiusSmall.value,
    boxShadow    := Theme.shadow.value,
  )

  private val itemStyle = style("lc-menu-item")(
    display.flex,
    alignItems.center,
    gap.px(8),
    width   := "100%",
    padding := "8px 10px",
    font    := "inherit",
    fontSize.px(13),
    textAlign  := "start",
    color      := Theme.text.value,
    background := "transparent",
    border     := "none",
    borderRadius.px(6),
    cursor.pointer,
    rule("&:hover")(
      color      := Theme.accent.value,
      background := Theme.accentSoft.value,
    ),
  )

  private val styles = Stylesheet.layered(Theme.layer)(listStyle, itemStyle)
