package com.alecdorrington.laminarcomponents

import com.raquo.airstream.web.DomEventStream
import com.raquo.laminar.api.L.*
import org.scalajs.dom

/**
  * A websocket as a stream of what happens on it, open only while followed, and
  * one opened again whenever it drops.
  */
object Socket:

  /** What happens on a socket. */
  enum Event:

    /** The connection has opened. */
    case Opened

    /**
      * A message has arrived.
      *
      * @param text
      *   The message.
      */
    case Received(text: String)

    /** The connection has closed, or never opened. */
    case Dropped

  /**
    * Opens a socket when called, and emits what happens on it until it drops.
    * It is closed as soon as nothing follows it any more.
    *
    * @param url
    *   The socket's address, as [[address]] gives one.
    *
    * @return
    *   The socket's events.
    */
  def open(url: String): EventStream[Event] =
    val socket = dom.WebSocket(url)
    EventStream.merge(
      DomEventStream[dom.Event](socket, "open").mapTo(Event.Opened),
      DomEventStream[dom.MessageEvent](socket, "message").map(message =>
        Event.Received(message.data.toString),
      ),
      DomEventStream[dom.Event](socket, "close").mapTo(Event.Dropped),
      EventStream.fromCustomSource[Event](
        start = (_, _, _, _) => (),
        stop = _ => socket.close(),
      ),
    )

  /**
    * Opens a socket when first followed, and again after a wait whenever it
    * drops, for as long as it is followed.
    *
    * @param url
    *   The socket's address, as [[address]] gives one.
    *
    * @param wait
    *   The wait before opening again, in milliseconds, given how many times in
    *   a row the connection has dropped without opening.
    *
    * @return
    *   The events of each connection in turn.
    */
  def reopening(url: String, wait: Int => Int = backoff): EventStream[Event] =
    val happened = new EventBus[Event]
    val failures = happened
      .events
      .scanLeft(0):
        case (_, Event.Opened)  => 0
        case (n, Event.Dropped) => n + 1
        case (n, _)             => n
    val reopenings = failures
      .updates
      .filter(_ > 0)
      .flatMapSwitch(n => EventStream.delay(wait(n)))
    EventStream
      .merge(EventStream.unit(), reopenings)
      .flatMapSwitch(_ => open(url))
      .tapEach(happened.emit)

  /**
    * Makes the socket address of a path on the page's own host, secure where
    * the page is.
    *
    * @param path
    *   The path, as `/api/changes`.
    *
    * @return
    *   The address.
    */
  def address(path: String): String =
    val location = dom.window.location
    val protocol = if location.protocol == "https:" then "wss" else "ws"
    s"$protocol://${ location.host }$path"

  /**
    * Reckons the usual wait before opening again: a second, doubling with each
    * failure up to thirty.
    *
    * @param failures
    *   How many times in a row the connection has dropped without opening, at
    *   least one.
    *
    * @return
    *   The wait, in milliseconds.
    */
  def backoff(failures: Int): Int = (1000 * math.pow(2, (failures - 1).min(5)))
    .toInt
    .min(30000)
