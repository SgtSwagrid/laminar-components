package com.alecdorrington.laminarcss

import com.raquo.laminar.api.L.styleProp
import com.raquo.laminar.keys.StyleProp
import com.raquo.laminar.modifiers.SimpleKeySetter.StyleSetter

/**
  * A custom property (`--name`), set as a style prop is and read with a
  * fallback wherever nothing sets it:
  *
  * {{{
  * val accent = CssVariable("--accent", "#4f46e5")
  *
  * Stylesheet(
  *   rule(":root")(accent := "#0b7a75"),
  *   rule(".button")(background := accent.value),
  * )
  * }}}
  *
  * @param name
  *   Its name, as `--accent`.
  *
  * @param fallback
  *   Its value wherever the page leaves it unset.
  */
final case class CssVariable(name: String, fallback: String):

  /** The property itself. */
  val prop: StyleProp[String] = styleProp(name)

  /** Its value, or the fallback, as a declaration's value reads it. */
  val value: String = s"var($name, $fallback)"

  /**
    * Sets the property.
    *
    * @param to
    *   The value, as `#0b7a75` or another property's `var(--brand)`.
    *
    * @return
    *   The declaration.
    */
  def := (to: String): StyleSetter[String, String] = prop := to
