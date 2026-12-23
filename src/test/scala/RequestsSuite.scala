package com.alecdorrington.laminarcomponents

import com.raquo.airstream.ownership.ManualOwner
import com.raquo.laminar.api.L.*
import munit.FunSuite

class RequestsSuite extends FunSuite:

  /** Another user signing in, a request's answers, and what was heard. */
  private final class Fixture:

    val switches = new EventBus[Unit]
    val answers  = new EventBus[Int]
    val heard    = Var(List.empty[(Int, Boolean)])

    def request()(using Owner): Unit = Requests
      .owned(switches.events)(answers.events)
      .foreach(answer => heard.update(_ :+ answer))

  test("An answer is its user's until another user signs in."):
    given Owner = new ManualOwner
    val made    = Fixture()
    made.request()
    made.answers.emit(1)
    made.switches.emit(())
    made.answers.emit(2)
    assertEquals(
      made.heard.now(),
      List(1 -> true, 2 -> false),
    )

  test("A request made in a transaction after a sign-in is the new user's."):
    given Owner = new ManualOwner
    val made    = Fixture()
    val asks    = new EventBus[Unit]
    made.switches.events.foreach(_ => asks.emit(()))
    asks.events.foreach(_ => made.request())
    made.switches.emit(())
    made.answers.emit(1)
    assertEquals(made.heard.now(), List(1 -> true))

  test("A request made while a sign-in is told hears it, so none may be."):
    given Owner = new ManualOwner
    val made    = Fixture()
    made.switches.events.foreach(_ => made.request())
    made.switches.emit(())
    made.answers.emit(1)
    assertEquals(made.heard.now(), List(1 -> false))
