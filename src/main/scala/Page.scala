package com.alecdorrington.laminarcomponents

import com.raquo.laminar.api.L.*
import java.nio.charset.StandardCharsets.UTF_8
import org.scalajs.dom

/** The page as its reader holds it: in front of them, hidden or left. */
object Page:

  /**
    * Emits whenever the page is left or hidden, when whatever is not yet saved
    * should be sent: a hidden page counts as left, as a browser may discard it
    * unseen.
    *
    * @return
    *   The leavings.
    */
  def left: EventStream[Unit] = EventStream.merge(
    windowEvents(_.onPageHide).mapToUnit,
    documentEvents(_.onVisibilityChange)
      .filter(_ => dom.document.hidden)
      .mapToUnit,
  )

  /**
    * Whether the reader is looking at the page: its tab in front, in a window
    * with the focus.
    *
    * @return
    *   Whether it is being looked at.
    */
  def watched: Boolean = dom.document.visibilityState == "visible" &&
    dom.document.hasFocus()

  /**
    * Emits whenever the reader comes to look at the page, its tab brought in
    * front or its window given the focus.
    *
    * @return
    *   The lookings.
    */
  def looks: EventStream[Unit] = EventStream
    .merge(
      documentEvents(_.onVisibilityChange).mapToUnit,
      windowEvents(_.onFocus).mapToUnit,
    )
    .filter(_ => watched)

  /**
    * The largest body a browser sends with a request marked `keepalive`, which
    * outlives the page, in bytes; it refuses a longer one.
    */
  val keepaliveBytes: Int = 64 * 1024

  /**
    * Tells whether a request with this body may be sent with `keepalive`, and
    * so as the page is left.
    *
    * @param body
    *   The request's body.
    *
    * @return
    *   Whether the body is within [[keepaliveBytes]].
    */
  def outlives(body: String): Boolean = body.getBytes(UTF_8).length <=
    keepaliveBytes
