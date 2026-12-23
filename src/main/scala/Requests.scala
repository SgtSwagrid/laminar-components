package com.alecdorrington.laminarcomponents

import com.raquo.airstream.ownership.ManualOwner
import com.raquo.laminar.api.L.*

/** Requests made from event handlers, each followed only until it answers. */
object Requests:

  /**
    * Runs a request from a handler, releasing its subscription once it answers.
    *
    * Always write the second argument list, even empty: `fire(request)()`. A
    * bare `fire(request)` is a function awaiting its handler; discarded, it
    * compiles silently and sends nothing.
    *
    * @tparam X
    *   The answer.
    *
    * @param request
    *   The request, sent when followed, emitting its answer once.
    *
    * @param handle
    *   The handler of its answer.
    */
  def fire[X](request: EventStream[X])(handle: X => Unit = (_: X) => ()): Unit =
    val owner   = new ManualOwner
    given Owner = owner
    request.foreach: answer =>
      handle(answer)
      owner.killSubscriptions()

  /**
    * Runs a request as [[fire]] does, and passes its answer on, so that what
    * asked for it can follow the answer too, or not, without the request
    * depending on it.
    *
    * @tparam X
    *   The answer.
    *
    * @param request
    *   The request, sent when followed, emitting its answer once.
    *
    * @param handle
    *   The handler of its answer, run before it is passed on.
    *
    * @return
    *   A stream emitting the answer once it comes.
    */
  def outcome[X]
    (request: EventStream[X])
    (handle: X => Unit = (_: X) => ())
    : EventStream[X] =
    val answers = new EventBus[X]
    fire(request): answer =>
      handle(answer)
      answers.emit(answer)
    answers.events

  /**
    * Pairs a request's answers with whether they still belong to whoever asked:
    * `false` once anything has reset meanwhile, as when another user signs in,
    * so that nothing asked for one lands with another. Make it in a transaction
    * of its own, as an [[EventBus]] emits, never while a reset is being told,
    * which a stream subscribing meanwhile would hear.
    *
    * @tparam X
    *   An answer.
    *
    * @param resets
    *   Emits whenever earlier requests stop belonging to whoever is there.
    *
    * @param request
    *   The request.
    *
    * @return
    *   Each answer, with whether nothing has reset since the request was made.
    */
  def owned[X]
    (resets: EventStream[Any])
    (request: EventStream[X])
    : EventStream[(X, Boolean)] = EventStream
    .merge(
      resets.mapTo(Option.empty[X]),
      request.map(Some(_)),
    )
    .scanLeft((Option.empty[X], true)):
      case (_, None)           => (None, false)
      case ((_, same), answer) => (answer, same)
    .updates
    .collect { case (Some(answer), same) => (answer, same) }

  /**
    * Fires each key's changes one at a time, so that two quick changes never
    * apply out of order. One made while its key is in flight waits, replacing
    * any already waiting, as only the latest matters.
    *
    * @tparam K
    *   What a change is to.
    *
    * @tparam V
    *   A change.
    *
    * @param send
    *   The request making a change, emitting once when answered.
    */
  final class Serial[K, V](send: (K, V) => EventStream[Unit]):

    private var running = Set.empty[K]

    private var waiting = Map.empty[K, V]

    /**
      * Makes a change, at once or once the key's last change has answered.
      *
      * @param key
      *   What the change is to.
      *
      * @param change
      *   The change.
      */
    def apply(key: K, change: V): Unit =
      if running(key) then waiting = waiting.updated(key, change)
      else start(key, change)

    private def start(key: K, change: V): Unit =
      running += key
      fire(send(key, change))(_ => next(key))

    private def next(key: K): Unit =
      running -= key
      waiting
        .get(key)
        .foreach: change =>
          waiting -= key
          start(key, change)
