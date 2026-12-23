package com.alecdorrington.laminarcomponents

import com.raquo.airstream.ownership.ManualOwner
import com.raquo.laminar.api.L.*
import munit.FunSuite
import scala.concurrent.{Future, Promise}
import scala.concurrent.ExecutionContext.Implicits.global
import scala.scalajs.js

class AutosavesSuite extends FunSuite:

  private val delay = 40

  private final case class Slot(key: String, text: Var[String])

  private def slot(key: String): Slot = Slot(key, Var(""))

  /** The slots followed, and the saves made, in order. */
  private def followed
    (first: Slot*)
    : (Var[Vector[Slot]], Var[List[(String, String)]]) =
    val slots = Var(first.toVector)
    val saves = Var(List.empty[(String, String)])
    Autosaves.follow(slots.signal, _.key, delay)(_.text.signal)((slot, text) =>
      saves.update(_ :+ (slot.key -> text)),
    )(using new ManualOwner)
    (slots, saves)

  private def after(millis: Int): Future[Unit] =
    val waited = Promise[Unit]()
    js.timers.setTimeout(millis.toDouble)(waited.success(()))
    waited.future

  test("An edit is saved once it settles, as it last stood."):
    val first      = slot("first")
    val (_, saves) = followed(first)
    first.text.set("draft")
    for
      _ <- after(delay / 2)
      _ = first.text.set("final")
      _ <- after(delay * 3)
    yield assertEquals(saves.now(), List("first" -> "final"))

  test("An edit inside its window is saved though another slot joins."):
    val first          = slot("first")
    val (slots, saves) = followed(first)
    first.text.set("edited")
    for
      _ <- after(delay / 2)
      _ = slots.update(_ :+ slot("second"))
      _ <- after(delay * 3)
    yield assertEquals(saves.now(), List("first" -> "edited"))

  test("A slot that leaves inside its window is not saved."):
    val first          = slot("first")
    val (slots, saves) = followed(first)
    first.text.set("edited")
    slots.set(Vector.empty)
    after(delay * 3).map(_ => assertEquals(saves.now(), Nil))
