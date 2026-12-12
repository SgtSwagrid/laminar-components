package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcss.CssVariable

/**
  * The custom properties the components are coloured and shaped by, each with a
  * default. A page sets them to its own, usually on `:root`:
  *
  * {{{
  * Stylesheet(rule(":root")(Theme.accent := "#0b7a75", Theme.radius := "4px"))
  * }}}
  *
  * The components' rules are in the cascade layer [[layer]].
  */
object Theme:

  /**
    * The cascade layer the components' stylesheets are in, which any rule in no
    * layer outweighs, so that a page restyles a component by its classes.
    */
  val layer: String = "laminar-components"

  /** The colour of popovers, menus and dialogs. */
  val surface: CssVariable = CssVariable("--lc-surface", "#ffffff")

  /** The colour of a plain button under the pointer. */
  val surfaceHover: CssVariable = CssVariable("--lc-surface-hover", "#f9fafb")

  /** The colour of a panel at the side of the page. */
  val sidePanel: CssVariable = CssVariable("--lc-side-panel", "#f7f8fa")

  /** The colour of a field to type in, until focused. */
  val field: CssVariable = CssVariable("--lc-field", "#fafbfc")

  /** The colour of text. */
  val text: CssVariable = CssVariable("--lc-text", "#1c2333")

  /** The colour of text of less note. */
  val textMuted: CssVariable = CssVariable("--lc-text-muted", "#667085")

  /** The colour of text of least note, and of borders under the pointer. */
  val textFaint: CssVariable = CssVariable("--lc-text-faint", "#98a2b3")

  /** The colour of borders. */
  val border: CssVariable = CssVariable("--lc-border", "#e4e7ec")

  /** The colour of borders that stand out, as a field's. */
  val borderStrong: CssVariable = CssVariable("--lc-border-strong", "#d0d5dd")

  /** The colour of what is chosen or to be pressed. */
  val accent: CssVariable = CssVariable("--lc-accent", "#4f46e5")

  /** The accent under the pointer. */
  val accentHover: CssVariable = CssVariable("--lc-accent-hover", "#4338ca")

  /** The accent, faint, behind what it marks. */
  val accentSoft: CssVariable = CssVariable("--lc-accent-soft", "#eef0fd")

  /** The colour of what deletes or cannot be undone. */
  val danger: CssVariable = CssVariable("--lc-danger", "#d92d20")

  /** The danger colour under the pointer. */
  val dangerHover: CssVariable = CssVariable("--lc-danger-hover", "#b42318")

  /** The rounding of the corners of dialogs and popovers. */
  val radius: CssVariable = CssVariable("--lc-radius", "12px")

  /** The rounding of the corners of buttons, fields and menus. */
  val radiusSmall: CssVariable = CssVariable("--lc-radius-small", "8px")

  /** The shadow beneath buttons. */
  val shadowSmall: CssVariable = CssVariable(
    "--lc-shadow-small",
    "0 1px 2px rgba(16, 24, 40, 0.05)",
  )

  /** The shadow beneath menus and dialogs. */
  val shadow: CssVariable = CssVariable(
    "--lc-shadow",
    "0 4px 12px rgba(16, 24, 40, 0.08)",
  )

  /** The ring around what has the keyboard's focus. */
  val focusRing: CssVariable = CssVariable(
    "--lc-focus-ring",
    "0 0 0 3px rgba(79, 70, 229, 0.18)",
  )

  /** The colour of a tooltip. */
  val tooltipBackground: CssVariable =
    CssVariable("--lc-tooltip-background", "#1c2333")

  /** The colour of a tooltip's text. */
  val tooltipText: CssVariable = CssVariable("--lc-tooltip-text", "#eef1f7")

  /** Every property of the theme. */
  val tokens: List[CssVariable] = List(
    surface,
    surfaceHover,
    sidePanel,
    field,
    text,
    textMuted,
    textFaint,
    border,
    borderStrong,
    accent,
    accentHover,
    accentSoft,
    danger,
    dangerHover,
    radius,
    radiusSmall,
    shadowSmall,
    shadow,
    focusRing,
    tooltipBackground,
    tooltipText,
  )
