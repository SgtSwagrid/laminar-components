package com.alecdorrington.laminarcomponents

import munit.FunSuite

class FileFormatSuite extends FunSuite:

  private object Pdf extends FileFormat.Pdf

  private object Text extends FileFormat:

    override val accepted: List[String] = List("text/plain")
    override val endings: List[String]  = List(".txt", ".md")

  test("A file is read by its media type, or else by its name's ending"):
    assert(Pdf.reads("application/pdf", "report"))
    assert(Pdf.reads(
      "application/octet-stream",
      "Report.PDF",
    ))
    assert(Text.reads("", "notes.md"))
    assert(!Text.reads("image/png", "notes.png"))

  test("A file field accepts every format's media types and endings"):
    assertEquals(
      FileFormat.accepting(List(Pdf, Text)),
      "application/pdf,text/plain,.pdf,.txt,.md",
    )
