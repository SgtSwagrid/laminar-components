package com.alecdorrington.laminarcomponents

import org.scalajs.dom
import scala.scalajs.js

/** Files made by the page and saved as the browser saves downloads. */
object Download:

  /**
    * Saves text as a file.
    *
    * @param name
    *   The file's name.
    *
    * @param text
    *   What it holds.
    *
    * @param mime
    *   Its media type.
    *
    * @param marked
    *   Whether it begins with a byte order mark, by which a spreadsheet knows a
    *   file to be UTF-8, and so reads its accents.
    */
  def text
    (
      name: String,
      text: String,
      mime: String = "text/plain;charset=utf-8",
      marked: Boolean = false,
    )
    : Unit =
    val blob = dom.Blob(
      js.Array((if marked then "﻿" else "") + text),
      new dom.BlobPropertyBag:
        `type` = mime,
    )
    val url  = dom.URL.createObjectURL(blob)
    val link = dom
      .document
      .createElement("a")
      .asInstanceOf[dom.HTMLAnchorElement]
    link.href = url
    link.setAttribute("download", name)
    link.click()
    // Revoked later, as some browsers start the download only once this ends.
    js.timers.setTimeout(revokedAfterMillis)(dom.URL.revokeObjectURL(url)): Unit

  private val revokedAfterMillis = 10000.0
