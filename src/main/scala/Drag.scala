package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcomponents.Drag.{Held, Input, Step}
import com.raquo.laminar.api.L.*
import org.scalajs.dom

/**
  * A drag of something by any pointer, a mouse, a finger or a pen, followed
  * across the whole page from where it was pressed to where it is let go, as
  * what it drags may be drawn again from under the pointer meanwhile. It is
  * followed only while [[held]] or [[steps]] is observed.
  *
  * @tparam A
  *   What a drag says of what it drags.
  */
final class Drag[A] private ():

  private val presses = new EventBus[Held[A]]

  private val last: Signal[Option[Step[A]]] = EventStream
    .merge(
      presses.events.map(Input.Pressed(_)),
      documentEvents(_.onPointerMove).map(Input.Moved(_)),
      documentEvents(_.onPointerUp).map(Input.Lifted(_)),
      documentEvents(_.onPointerCancel).map(Input.Cancelled(_)),
    )
    .scanLeft(Option.empty[Step[A]])(Drag.step)
    .distinct

  /** The drag under way, if any. */
  val held: Signal[Option[Held[A]]] = last.map(_.flatMap(_.holding))

  /** Each step of each drag, as it is made. */
  val steps: EventStream[Step[A]] = last
    .updates
    .collect { case Some(step) => step }

  /**
    * Begins a drag from a pointer's press, without capturing the pointer.
    *
    * @param subject
    *   What the drag says of what it drags.
    *
    * @param event
    *   The press.
    */
  def begin(subject: A, event: dom.PointerEvent): Unit = presses.emit(Held(
    subject,
    event.pointerId,
    Drag.at(event),
    Drag.at(event),
  ))

  /**
    * Makes an element a grip: a press on it begins a drag and captures the
    * pointer, so that a finger dragging it scrolls nothing, given the grip is
    * styled `touch-action: none`.
    *
    * @param subject
    *   What a drag begun here says of what it drags, read at each press.
    *
    * @param accepts
    *   Whether a press begins a drag: unless given, one of the main button.
    *
    * @return
    *   The modifier making its element a grip.
    */
  def grip
    (
      subject: => A,
      accepts: dom.PointerEvent => Boolean = Drag.main,
    )
    : Modifier[HtmlElement] = inContext(grip =>
    onPointerDown.filter(accepts) --> { event =>
      event.preventDefault()
      grip.ref.setPointerCapture(event.pointerId)
      begin(subject, event)
    },
  )

object Drag:

  /**
    * A place in the viewport, in pixels.
    *
    * @param x
    *   How far across it lies.
    *
    * @param y
    *   How far down it lies.
    */
  final case class Point(x: Double, y: Double)

  /**
    * A drag under way.
    *
    * @tparam A
    *   What it says of what it drags.
    *
    * @param subject
    *   What it says of what it drags.
    *
    * @param pointerId
    *   The identifier of the pointer dragging.
    *
    * @param from
    *   Where the pointer was pressed.
    *
    * @param to
    *   Where the pointer now is.
    */
  final case class Held[+A]
    (
      subject: A,
      pointerId: Double,
      from: Point,
      to: Point,
    ):

    /** How far across it has been dragged (back where negative). */
    def across: Double = to.x - from.x

    /** How far down it has been dragged (up where negative). */
    def down: Double = to.y - from.y

  /**
    * A step of a drag.
    *
    * @tparam A
    *   What the drag says of what it drags.
    */
  enum Step[+A]:

    /** The drag as it stood at this step. */
    def held: Held[A]

    /** The pointer was pressed. */
    case Began(held: Held[A])

    /** The pointer moved. */
    case Moved(held: Held[A])

    /** The pointer let go, ending the drag where it stood. */
    case Dropped(held: Held[A])

    /** The drag was called off, as by the browser taking the pointer. */
    case Cancelled(held: Held[A])

    /** The drag, if this step leaves it under way. */
    def holding: Option[Held[A]] = this match
      case Began(_) | Moved(_)       => Some(held)
      case Dropped(_) | Cancelled(_) => None

  /**
    * Makes a drag, with no pointer yet dragging.
    *
    * @tparam A
    *   What a drag says of what it drags.
    *
    * @return
    *   A drag of its own.
    */
  def apply[A](): Drag[A] = new Drag[A]

  /**
    * Makes an element a grip of a drag of its own, followed for as long as the
    * element is mounted.
    *
    * @param handle
    *   The callback given each step of each drag.
    *
    * @return
    *   The modifier making its element a grip.
    */
  def of(handle: Step[Unit] => Unit): Modifier[HtmlElement] =
    val drag = Drag[Unit]()
    List[Modifier[HtmlElement]](drag.grip(()), drag.steps --> handle)

  /** What a drag hears. */
  private enum Input[+A]:

    case Pressed(held: Held[A])
    case Moved(event: dom.PointerEvent)
    case Lifted(event: dom.PointerEvent)
    case Cancelled(event: dom.PointerEvent)

  /** Whether a press is of the main button, as a touch or a pen's also is. */
  private val main = (event: dom.PointerEvent) => event.button == 0

  private def at(event: dom.PointerEvent): Point =
    Point(event.clientX, event.clientY)

  // A move with no button held ends the drag too, as after a release outside
  // the window, which an uncaptured pointer never reports.
  private def step[A](last: Option[Step[A]], input: Input[A]): Option[Step[A]] =
    (last.flatMap(_.holding), input) match
      case (_, Input.Pressed(held)) => Some(Step.Began(held))
      case (Some(held), Input.Moved(event))
        if event.pointerId == held.pointerId =>
        Some(
          if event.buttons == 0 then Step.Dropped(held)
          else Step.Moved(held.copy(to = at(event))),
        )
      case (Some(held), Input.Lifted(event))
        if event.pointerId == held.pointerId =>
        Some(Step.Dropped(held.copy(to = at(event))))
      case (Some(held), Input.Cancelled(event))
        if event.pointerId == held.pointerId => Some(Step.Cancelled(held))
      case _ => last
