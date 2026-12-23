package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcomponents.Rereads.{Input, Load}
import com.raquo.airstream.ownership.ManualOwner
import com.raquo.laminar.api.L.*
import munit.FunSuite

class RereadsSuite extends FunSuite:

  /** Whether a read is owed and whether one is made, after each input. */
  private def run(inputs: (Input, Load, Boolean)*): List[(Boolean, Boolean)] =
    inputs
      .scanLeft((false, false)):
        case ((stale, _), (input, loaded, idle)) =>
          Rereads.step(stale, input, loaded, idle)
      .toList
      .tail

  test("A read asked while loading waits until the part has loaded."):
    assertEquals(
      run(
        (Input.Asked, Load.Pending, true),
        (Input.Loaded, Load.Loaded, true),
      ),
      List((true, false), (false, true)),
    )

  test("A read that crossed a write is made again once the writes settle."):
    assertEquals(
      run(
        (Input.Crossed, Load.Loaded, false),
        (Input.Settled, Load.Loaded, true),
        (Input.Settled, Load.Loaded, true),
      ),
      List(
        (true, false),
        (false, true),
        (false, false),
      ),
    )

  test("A read that crossed a write is made again at once if none is left."):
    assertEquals(
      run((Input.Crossed, Load.Loaded, true)),
      List((false, true)),
    )

  test("Another user's sign-in forgets a read set aside."):
    assertEquals(
      run(
        (Input.Crossed, Load.Loaded, false),
        (Input.Reset, Load.Loaded, false),
        (Input.Settled, Load.Loaded, true),
      ),
      List(
        (true, false),
        (false, false),
        (false, false),
      ),
    )

  test("Reads follow the part's load, its writes and the asks."):
    given Owner = new ManualOwner
    val writes  = Writes()
    val load    = Var(Load.Pending)
    val asks    = new EventBus[Unit]
    val rereads = Rereads(
      writes,
      asks.events,
      EventStream.empty,
      load.signal,
    )
    val reads = Var(0)
    rereads.reads.foreach(_ => reads.update(_ + 1))
    // A read set aside while loading is made once loaded.
    rereads.setAside()
    assertEquals(reads.now(), 0)
    load.set(Load.Loaded)
    assertEquals(reads.now(), 1)
    // A read asked after a failed load is made at once.
    load.set(Load.Failed)
    asks.emit(())
    assertEquals(reads.now(), 2)
    // A read set aside behind a write waits for it, and then for the load.
    load.set(Load.Loaded)
    val answer = new EventBus[Unit]
    writes.writing(answer.events).foreach(_ => ())
    rereads.setAside()
    load.set(Load.Pending)
    answer.emit(())
    assertEquals(reads.now(), 2)
    load.set(Load.Loaded)
    assertEquals(reads.now(), 3)
