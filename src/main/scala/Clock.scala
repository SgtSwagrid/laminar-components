package com.alecdorrington.laminarcomponents

import com.raquo.laminar.api.L.*
import scala.scalajs.js

/** The time, as the page reads it. */
object Clock:

  /**
    * Reads the time again and again, so that what depends on it, such as
    * whether a deadline has passed, moves on while the page is open.
    *
    * @param millis
    *   How long passes between two readings, in milliseconds.
    *
    * @return
    *   The time, in milliseconds since the epoch.
    */
  def every(millis: Int): Signal[Long] = EventStream
    .periodic(millis)
    .map(_ => js.Date.now().toLong)
    .toSignal(js.Date.now().toLong)
