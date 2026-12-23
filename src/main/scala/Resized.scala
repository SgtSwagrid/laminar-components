package com.alecdorrington.laminarcomponents

import com.raquo.laminar.api.L.*
import org.scalajs.dom

/**
  * An element told whenever a size changes, its own or another element's, for
  * as long as it is mounted, so that what was laid out by measuring is laid out
  * again.
  */
object Resized:

  /**
    * Runs a handler whenever the element changes size, the first time once it
    * is first measured.
    *
    * @param handle
    *   The handler, given the element.
    *
    * @return
    *   The modifier watching the element.
    */
  def apply(handle: dom.HTMLElement => Unit): Modifier[HtmlElement] =
    of(element => List(element))(handle)

  /**
    * Runs a handler whenever any of the elements chosen changes size, the first
    * time once they are first measured.
    *
    * @param targets
    *   The elements whose sizes matter, found from the element as it mounts.
    *
    * @param handle
    *   The handler, given the element.
    *
    * @return
    *   The modifier watching them.
    */
  def of
    (targets: dom.HTMLElement => Iterable[dom.Element])
    (handle: dom.HTMLElement => Unit)
    : Modifier[HtmlElement] =
    onMountUnmountCallbackWithState[HtmlElement, dom.ResizeObserver](
      mount = context =>
        val element  = context.thisNode.ref
        val observer = new dom.ResizeObserver((_, _) => handle(element))
        targets(element).foreach(observer.observe)
        observer
      ,
      unmount = (_, observer) => observer.disconnect(),
    )
