package com.alecdorrington.laminarcomponents

import org.scalajs.dom

/**
  * A kind of file a page reads, known by its media type or by its name's
  * ending, as browsers give some files another type, or none.
  */
trait FileFormat:

  /** The media types it reads. */
  def accepted: List[String]

  /** The endings of the names of the files it reads, each in lower case. */
  def endings: List[String]

  /**
    * Tests whether it reads a file.
    *
    * @param file
    *   The file.
    *
    * @return
    *   Whether it reads the file.
    */
  def reads(file: dom.File): Boolean = reads(file.`type`, file.name)

  /**
    * Tests whether it reads a file of a media type and name.
    *
    * @param kind
    *   The file's media type, empty if unknown.
    *
    * @param name
    *   The file's name.
    *
    * @return
    *   Whether it reads such a file.
    */
  def reads(kind: String, name: String): Boolean = accepted.contains(kind) ||
    endings.exists(name.toLowerCase.endsWith)

object FileFormat:

  /**
    * Lists every media type and ending some formats read, as a [[FilePicker]]
    * is told what to offer.
    *
    * @param formats
    *   The formats.
    *
    * @return
    *   The media types and endings, separated by commas.
    */
  def accepting(formats: List[FileFormat]): String =
    (formats.flatMap(_.accepted) ++ formats.flatMap(_.endings)).mkString(",")

  /** A PDF. */
  trait Pdf extends FileFormat:

    override val accepted: List[String] = List("application/pdf")

    override val endings: List[String] = List(".pdf")
