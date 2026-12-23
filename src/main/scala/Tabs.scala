package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcss.Css.{rule, style}
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*
import scala.collection.mutable

/**
  * Tabs over one pane at a time, each pane built when its tab is first opened
  * and kept, so that a half-filled form survives a look at another tab. Which
  * tab is open is a mode of the page, not where it is, unless the page draws
  * only the [[strip]] and shows what each tab opens itself, as for the places
  * within a page.
  *
  * Drawn as `.lc-tabs`, its tabs `.lc-tab` (`.lc-tab-current` while open) in a
  * `.lc-tab-strip` (`.lc-tab-strip-segmented` where drawn so), each name a
  * `.lc-tab-label`.
  */
object Tabs:

  /**
    * A tab and the pane it opens.
    *
    * @param label
    *   The tab's name.
    *
    * @param content
    *   The pane's builder, run once, when the tab is first opened.
    *
    * @param icon
    *   An icon drawn before its name, if any.
    *
    * @param mark
    *   Anything drawn after its name, such as a count.
    */
  final case class Tab
    (
      label: String,
      content: () => HtmlElement,
      icon: Option[SvgElement] = None,
      mark: Modifier[HtmlElement] = emptyMod,
    )

  /**
    * A tab of a strip with no panes, which opens whatever choosing it does.
    *
    * @param label
    *   The tab's name.
    *
    * @param current
    *   Whether it is the one open.
    *
    * @param choose
    *   What choosing it does, never asked of the one already open.
    *
    * @param shown
    *   Whether it is offered at all.
    *
    * @param icon
    *   An icon drawn before its name, if any.
    *
    * @param mark
    *   Anything drawn after its name, such as a count.
    */
  final case class Choice
    (
      label: String,
      current: Signal[Boolean],
      choose: () => Unit,
      shown: Signal[Boolean] = Val(true),
      icon: Option[SvgElement] = None,
      mark: Modifier[HtmlElement] = emptyMod,
    )

  /** How a strip of tabs is drawn. */
  enum Look:

    /** Along a line, the open tab underlined. */
    case Underlined

    /** As the segments of one control, the open tab filled. */
    case Segmented

  /**
    * Renders tabs, opening each as it is chosen, the first to begin with.
    *
    * @param tabs
    *   The tabs, at least one.
    *
    * @return
    *   The tabs and the open tab's pane.
    */
  def apply(tabs: List[Tab]): HtmlElement =
    val choices = new EventBus[Int]
    apply(
      tabs,
      choices.events.startWith(0),
      choices.writer,
    )

  /**
    * Renders tabs, the open one decided by the caller.
    *
    * @param tabs
    *   The tabs, at least one.
    *
    * @param current
    *   The open tab's place.
    *
    * @param choose
    *   The observer told the place of each tab chosen.
    *
    * @return
    *   The tabs and the open tab's pane.
    */
  def apply
    (
      tabs: List[Tab],
      current: Signal[Int],
      choose: Observer[Int],
    )
    : HtmlElement =
    val built = mutable.Map.empty[Int, HtmlElement]
    val open  = current.distinct
    div(
      cls := "lc-tabs",
      strip(
        tabs
          .zipWithIndex
          .map((tab, index) =>
            Choice(
              tab.label,
              open.map(_ == index),
              () => choose.onNext(index),
              icon = tab.icon,
              mark = tab.mark,
            ),
          ),
      ),
      child <--
        open.map(index => built.getOrElseUpdate(index, tabs(index).content())),
    )

  /**
    * Renders a strip of tabs alone, what each opens being the caller's to show.
    *
    * @param choices
    *   The tabs.
    *
    * @param look
    *   How the strip is drawn.
    *
    * @return
    *   The strip.
    */
  def strip
    (
      choices: List[Choice],
      look: Look = Look.Underlined,
    )
    : HtmlElement = div(
    styles,
    stripStyle,
    segmentedStyle.when(look == Look.Segmented),
    role := "tablist",
    choices.map(handle),
  )

  private def handle(choice: Choice): HtmlElement = button(
    typ := "button",
    tabStyle,
    role := "tab",
    currentStyle.when(choice.current),
    aria.selected <-- choice.current,
    Visible.when(choice.shown),
    onClick.compose(_.sample(choice.current).filterNot(identity)) -->
      (_ => choice.choose()),
    choice.icon,
    span(choice.label, cls := "lc-tab-label"),
    choice.mark,
  )

  private val stripStyle = style("lc-tab-strip")(
    display.flex,
    flexWrap.wrap,
    gap.px(4),
    marginBottom.px(16),
    borderBottom := s"1px solid ${ Theme.border.value }",
  )

  private val tabStyle = style("lc-tab")(
    padding := "8px 14px",
    font    := "inherit",
    fontSize.px(13),
    fontWeight   := "500",
    color        := Theme.textMuted.value,
    background   := "none",
    border       := "none",
    borderBottom := "2px solid transparent",
    marginBottom.px(-1),
    cursor.pointer,
    rule("&:hover")(color := Theme.text.value),
  )

  private val currentStyle = style("lc-tab-current")(
    color             := Theme.accent.value,
    borderBottomColor := Theme.accent.value,
  )

  // One control of several segments, as wide as they are.
  private val segmentedStyle = style("lc-tab-strip-segmented")(
    display.inlineFlex,
    gap.px(0),
    marginBottom.px(0),
    padding.px(3),
    background   := Theme.surface.value,
    border       := s"1px solid ${ Theme.border.value }",
    borderRadius := Theme.radiusSmall.value,
    rule(s"& > ${ tabStyle.selector }")(
      padding := "6px 12px",
      border  := "none",
      marginBottom.px(0),
      borderRadius.px(6),
    ),
    rule(s"& > ${ currentStyle.selector }")(
      fontWeight := "600",
      background := Theme.accentSoft.value,
    ),
  )

  private val styles = Stylesheet.layered(Theme.layer)(
    stripStyle,
    tabStyle,
    currentStyle,
    segmentedStyle,
  )
