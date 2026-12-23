package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcomponents.Reordering.Extent
import com.alecdorrington.laminarcss.Css.{media, rule, style}
import com.alecdorrington.laminarcss.CssProps.{touchAction, userSelect}
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*
import org.scalajs.dom

/**
  * A row of a list being dragged into a new place, against the rows as they lay
  * when the drag began, the rows it passes moving aside to make room.
  *
  * @param rows
  *   Each row's extent down the page, in order.
  *
  * @param from
  *   The dragged row's place.
  *
  * @param offset
  *   How far down it has been dragged, in pixels (up where negative).
  */
final case class Reordering
  (
    rows: Vector[Extent],
    from: Int,
    offset: Double,
  ):

  /**
    * Where the dragged row lands: past every row whose middle its leading edge
    * has crossed.
    */
  val to: Int = from +
    rows
      .indices
      .count(at => at > from && rows(at).middle < rows(from).bottom + offset) -
    rows
      .indices
      .count(at => at < from && rows(at).middle > rows(from).top + offset)

  /**
    * Measures how far down a row is drawn from its place: the dragged row as
    * far as it was dragged, and each row it passed by as much room as it takes.
    *
    * @param at
    *   The row's place.
    *
    * @return
    *   How far down it is drawn, in pixels (up where negative).
    */
  def shift(at: Int): Double =
    if at == from then offset
    else if from < at && at <= to then rows(from).top - rows(from + 1).top
    else if to <= at && at < from then rows(from).bottom - rows(from - 1).bottom
    else 0

object Reordering:

  /**
    * Where a row lies down the page, in pixels.
    *
    * @param top
    *   Where its top lies.
    *
    * @param height
    *   How tall it is.
    */
  final case class Extent(top: Double, height: Double):

    /** Where its bottom lies. */
    def bottom: Double = top + height

    /** Where its middle lies. */
    def middle: Double = top + height / 2

  /**
    * The rows of a list put in order by dragging each by its grip, with any
    * pointer: while one is dragged the rows it passes slide aside, and once
    * dropped every row slides from where it was drawn into its place.
    *
    * The list is drawn `.lc-reorder-list` (`.lc-reordering` while a row is
    * dragged), each row `.lc-reorder-row` (`.lc-reorder-row-dragged` while it
    * is the one dragged), and each grip `.lc-reorder-grip`.
    */
  final class Rows private[Reordering] ():

    private val drag = Drag[Reordering]()

    // A cell, cleared only once a drop has read where the rows were drawn.
    private val shown = Var(Option.empty[Reordering])

    /** The order the drag under way makes, if any row is dragged. */
    val order: Signal[Option[Reordering]] = shown.signal

    /**
      * Makes an element the list holding the rows.
      *
      * @param move
      *   The callback given the place a row was dragged from and the place it
      *   was dropped at, never the same, which is to put it there.
      *
      * @return
      *   The modifier making its element the list.
      */
    def list(move: (Int, Int) => Unit): Modifier[HtmlElement] =
      List[Modifier[HtmlElement]](
        styles,
        cls := held,
        cls(dragging) <-- order.map(_.isDefined),
        inContext(list =>
          drag.steps --> {
            case Drag.Step.Began(held)   => shown.set(Some(made(held)))
            case Drag.Step.Moved(held)   => shown.set(Some(made(held)))
            case Drag.Step.Dropped(held) => glided(list.ref): () =>
                shown.set(None)
                Some(made(held))
                  .filter(order => order.to != order.from)
                  .foreach(order => move(order.from, order.to))
            case Drag.Step.Cancelled(_) =>
              glided(list.ref)(() => shown.set(None))
          },
        ),
      )

    /**
      * Makes an element a row of the list, drawn where the drag under way puts
      * it.
      *
      * @param at
      *   The row's place in the list.
      *
      * @param key
      *   What tells the row from the others wherever it stands, so that it
      *   slides as itself once drawn again in another place.
      *
      * @return
      *   The modifier making its element a row.
      */
    def row(at: Int, key: String): Modifier[HtmlElement] =
      List[Modifier[HtmlElement]](
        cls   := rowClass,
        keyed := key,
        rowDraggedStyle.when(order.map(_.exists(_.from == at))),
        transform <--
          order.map(_.fold("")(order => s"translateY(${ order.shift(at) }px)")),
      )

    /**
      * Makes an element the grip its row is dragged by.
      *
      * @param at
      *   The row's place in the list.
      *
      * @return
      *   The modifier making its element a grip.
      */
    def grip(at: Int): Modifier[HtmlElement] = List[Modifier[HtmlElement]](
      gripStyle,
      inContext(grip =>
        drag.grip(Reordering(
          extents(grip.ref.closest(s".$held")),
          at,
          0,
        )),
      ),
    )

    private def made(held: Drag.Held[Reordering]): Reordering = held
      .subject
      .copy(offset = held.down)

  /**
    * Makes the rows of a list to be put in order by dragging.
    *
    * @return
    *   Rows of their own, with none dragged.
    */
  def rows(): Rows = new Rows

  /**
    * Moves one of some items to another place, the others keeping their order:
    * what a list's `move` does to what its rows show.
    *
    * @param items
    *   The items, in order.
    *
    * @param from
    *   The place of the item to move.
    *
    * @param to
    *   The place it is to have among them.
    *
    * @tparam A
    *   The items' type.
    *
    * @return
    *   The items in their new order, or as they were where either place is none
    *   of theirs.
    */
  def moved[A](items: Vector[A], from: Int, to: Int): Vector[A] =
    if items.indices.contains(from) && items.indices.contains(to) then
      items.patch(from, Nil, 1).patch(to, List(items(from)), 0)
    else items

  /**
    * Makes a change to a list's rows, such as removing one, and slides each row
    * left from where it was drawn into its place.
    *
    * @param list
    *   The list holding the rows.
    *
    * @param change
    *   The change.
    */
  def glided(list: dom.Element)(change: () => Unit): Unit =
    Glide(list, keyedRows)(change)

  private def rowsOf(list: dom.Element): Vector[dom.HTMLElement] = list
    .querySelectorAll(s".$rowClass")
    .toVector
    .map(_.asInstanceOf[dom.HTMLElement])
    .filter(_.closest(s".$held") == list)

  /** Where each row lies down its list, as laid out. */
  private def extents(list: dom.Element): Vector[Extent] =
    rowsOf(list).map(row => Extent(row.offsetTop, row.offsetHeight))

  private def keyedRows(list: dom.Element): Vector[(String, dom.Element)] =
    rowsOf(list).map(row => row.dataset(key) -> row)

  /** The class of a list, which has no rule of its own. */
  private val held = "lc-reorder-list"

  private val key = "lcReorderKey"

  private val keyed: HtmlAttr[String] = dataAttr("lc-reorder-key")

  /** The class a list has while a row of it is dragged. */
  private val dragging = "lc-reordering"

  /** The class of a row, which has no rule of its own. */
  private val rowClass = "lc-reorder-row"

  // The row being dragged follows the pointer above the others.
  private val rowDraggedStyle =
    style("lc-reorder-row-dragged")(position := "relative", zIndex := "2")

  // The one place a row is dragged from, so a finger on it never scrolls the
  // page instead.
  private val gripStyle = style("lc-reorder-grip")(
    cursor      := "grab",
    touchAction := "none",
    userSelect  := "none",
  )

  private val styles = Stylesheet.layered(Theme.layer)(
    rowDraggedStyle,
    gripStyle,
    rule(s"${ rowDraggedStyle.selector } ${ gripStyle.selector }")(
      cursor := "grabbing",
    ),
    media("(prefers-reduced-motion: no-preference)")(
      rule(s".$dragging .$rowClass:not(${ rowDraggedStyle.selector })")(
        transition := "transform 0.2s ease",
      ),
    ),
  )
