package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcomponents.Rereads.Load
import com.raquo.laminar.api.L.*

/**
  * When to read one part of the server's state again: whenever asked, though a
  * read asked while the part is loading waits until it has loaded, and one set
  * aside, as it crossed a write, is made again once no write is on its way.
  *
  * @param writes
  *   The writes of the part.
  *
  * @param asks
  *   Emits whenever the part may have changed.
  *
  * @param resets
  *   Emits whenever what was read stops mattering, as when another user signs
  *   in, whose part a read set aside is not.
  *
  * @param load
  *   How far the part has loaded; loaded at once unless it loads apart.
  */
final class Rereads
  (
    writes: Writes,
    asks: EventStream[Unit],
    resets: EventStream[Unit],
    load: Signal[Load] = Val(Load.Loaded),
  ):

  private val crossed = new EventBus[Unit]

  /** Emits whenever the part is to be read. */
  val reads: EventStream[Unit] = EventStream
    .mergeSeq(List(
      asks.mapTo(Rereads.Input.Asked),
      crossed.events.mapTo(Rereads.Input.Crossed),
      writes.settled.mapTo(Rereads.Input.Settled),
      load.updates.filter(_ == Load.Loaded).mapTo(Rereads.Input.Loaded),
      resets.mapTo(Rereads.Input.Reset),
    ))
    .withCurrentValueOf(load)
    .map((input, loaded) => (input, loaded, writes.idle))
    .scanLeft((false, false)):
      case ((stale, _), (input, loaded, idle)) =>
        Rereads.step(stale, input, loaded, idle)
    .updates
    .filter(_._2)
    .mapToUnit

  /** Sets aside a read a write may have crossed, to be made again. */
  def setAside(): Unit = crossed.emit(())

object Rereads:

  /** How far a part has loaded. */
  enum Load:

    /** It is being read for the first time. */
    case Pending

    /** It has been read. */
    case Loaded

    /** Its first read failed. */
    case Failed

  /** What happens to a part read again. */
  enum Input:

    /** The part may have changed. */
    case Asked

    /** A read crossed a write, and was set aside. */
    case Crossed

    /** The last write on its way was answered. */
    case Settled

    /** The part has loaded. */
    case Loaded

    /** What was read stopped mattering. */
    case Reset

  /**
    * Decides what an input leaves owed, and whether to read now.
    *
    * @param stale
    *   Whether a read was owed before it.
    *
    * @param input
    *   The input.
    *
    * @param loaded
    *   How far the part has loaded.
    *
    * @param idle
    *   Whether no write is on its way.
    *
    * @return
    *   Whether a read is still owed, and whether to read now.
    */
  def step
    (
      stale: Boolean,
      input: Input,
      loaded: Load,
      idle: Boolean,
    )
    : (Boolean, Boolean) =
    val asked = (loaded == Load.Pending, loaded != Load.Pending)
    input match
      case Input.Asked   => asked
      case Input.Crossed =>
        if idle && loaded == Load.Loaded then asked else (true, false)
      case Input.Settled => if stale then asked else (false, false)
      case Input.Loaded  => (false, stale)
      case Input.Reset   => (false, false)
