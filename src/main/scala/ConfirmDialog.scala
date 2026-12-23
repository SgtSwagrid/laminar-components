package com.alecdorrington.laminarcomponents

import com.alecdorrington.laminarcss.Css.{rule, style}
import com.alecdorrington.laminarcss.Stylesheet
import com.raquo.laminar.api.L.*

/**
  * The page's one confirmation dialog, a [[Dialog]] drawn by a single [[host]]
  * at the root so that no ancestor of the asking control can clip it.
  * Cancelling is the default.
  *
  * Drawn as `.lc-confirm-dialog` over a `.lc-confirm-backdrop`, its question a
  * `.lc-confirm-subject` over a `.lc-confirm-consequence`, and its buttons
  * `.lc-confirm-button`s in `.lc-confirm-actions`: `.lc-confirm-cancel`, and
  * each answer `.lc-confirm-answer`, or `.lc-confirm-danger` if it destroys.
  */
object ConfirmDialog:

  /**
    * A question asked before something is done that cannot be undone, such as
    * deleting it for good.
    *
    * @param question
    *   The question, as "Delete the report?".
    *
    * @param consequence
    *   What answering yes does, as "It cannot be brought back.".
    *
    * @param verb
    *   The button answering yes, as "Delete".
    */
  final case class Confirmation
    (
      question: String,
      consequence: String,
      verb: String,
    )

  /**
    * An answer a question offers besides cancelling.
    *
    * @param caption
    *   The answer's button.
    *
    * @param act
    *   What answering so does.
    *
    * @param danger
    *   Whether the answer destroys something, which its button shows.
    */
  final case class Answer
    (
      caption: String,
      act: () => Unit,
      danger: Boolean = false,
    )

  private final case class Request
    (
      subject: String,
      consequence: String,
      choices: List[Answer],
      cancelled: () => Unit,
    )

  private val pending: Var[Option[Request]] = Var(None)

  /**
    * Asks a question, running the action only if it is confirmed.
    *
    * @param confirmation
    *   The question.
    *
    * @param confirmed
    *   The action.
    */
  def ask
    (
      confirmation: Confirmation,
      confirmed: () => Unit,
    )
    : Unit = choose(
    confirmation.question,
    confirmation.consequence,
    List(Answer(
      confirmation.verb,
      confirmed,
      danger = true,
    )),
  )

  /**
    * Asks a question, running the answer taken, or `cancelled`.
    *
    * @param subject
    *   The question.
    *
    * @param consequence
    *   What follows from answering it.
    *
    * @param choices
    *   The answers offered besides cancelling.
    *
    * @param cancelled
    *   What cancelling does.
    */
  def choose
    (
      subject: String,
      consequence: String,
      choices: List[Answer],
      cancelled: () => Unit = () => (),
    )
    : Unit =
    pending.set(Some(Request(subject, consequence, choices, cancelled)))

  /**
    * Renders the dialog's host, mounted once at the root.
    *
    * @param active
    *   Whether questions may be shown. An open question is withdrawn when it
    *   turns `false`, so that none outlives, say, the session it was asked in.
    *
    * @param cancel
    *   The button cancelling, as "Cancel".
    *
    * @return
    *   The host.
    */
  def host(active: Signal[Boolean], cancel: String): HtmlElement = div(
    styles,
    hostStyle,
    child.maybe <--
      // Distinct: a repeated `true` would rebuild an open dialog, refocusing
      // Cancel.
      pending
        .signal
        .combineWith(active.distinct)
        .mapN((asked, open) => asked.filter(_ => open).map(dialog(_, cancel))),
    active.updates.filterNot(identity) --> (_ => pending.set(None)),
  )

  private def answer(taken: Option[Answer]): Unit = pending
    .now()
    .foreach: request =>
      pending.set(None)
      taken.fold(request.cancelled())(_.act())

  private def dialog(request: Request, cancel: String): HtmlElement =
    Dialog(() => answer(None))(
      dialogStyle,
      role             := "alertdialog",
      aria.labelledBy  := subjectId,
      aria.describedBy := consequenceId,
      p(
        idAttr := subjectId,
        subjectStyle,
        request.subject,
      ),
      p(
        idAttr := consequenceId,
        consequenceStyle,
        request.consequence,
      ),
      div(
        actionsStyle,
        button(
          cancel,
          buttonStyle,
          cancelStyle,
          onMountFocus,
          onClick --> (_ => answer(None)),
        ),
        request
          .choices
          .map(choice =>
            button(
              choice.caption,
              buttonStyle,
              if choice.danger then dangerStyle else answerStyle,
              onClick --> (_ => answer(Some(choice))),
            ),
          ),
      ),
    ).amend(cls := "lc-confirm-backdrop")

  private val subjectId = "lc-confirm-subject"

  private val consequenceId = "lc-confirm-consequence"

  // Mounted among the page's columns, but adds no gap after them.
  private val hostStyle = style("lc-confirm-host")(display.contents)

  private val dialogStyle =
    style("lc-confirm-dialog")(width := "min(480px, 100%)")

  private val subjectStyle = style("lc-confirm-subject")(
    margin := "0 0 6px",
    fontSize.px(15),
    fontWeight := "600",
    color      := Theme.text.value,
  )

  private val consequenceStyle = style("lc-confirm-consequence")(
    margin := "0 0 18px",
    fontSize.px(13),
    lineHeight := "1.5",
    color      := Theme.textMuted.value,
  )

  private val actionsStyle = style("lc-confirm-actions")(
    display.flex,
    flexWrap.wrap,
    justifyContent.flexEnd,
    gap.px(8),
  )

  // A transparent border keeps every kind of button the same height.
  private val buttonStyle = style("lc-confirm-button")(
    maxWidth := "100%",
    padding  := "9px 20px",
    fontSize.px(14),
    fontWeight   := "600",
    fontFamily   := "inherit",
    borderRadius := Theme.radiusSmall.value,
    border       := "1px solid transparent",
    cursor.pointer,
    transition :=
      "background-color 0.15s ease, border-color 0.15s ease, box-shadow 0.15s ease, transform 0.05s ease",
    rule("&:active")(transform := "translateY(1px)"),
  )

  private val cancelStyle = style("lc-confirm-cancel")(
    color      := Theme.text.value,
    background := Theme.surface.value,
    border     := s"1px solid ${ Theme.borderStrong.value }",
    rule("&:hover")(
      background  := Theme.surfaceHover.value,
      borderColor := Theme.textFaint.value,
    ),
  )

  private val answerStyle = style("lc-confirm-answer")(
    color      := "#ffffff",
    background := Theme.accent.value,
    boxShadow  := Theme.shadowSmall.value,
    rule("&:hover")(background := Theme.accentHover.value),
  )

  private val dangerStyle = style("lc-confirm-danger")(
    color      := "#ffffff",
    background := Theme.danger.value,
    boxShadow  := Theme.shadowSmall.value,
    rule("&:hover")(background := Theme.dangerHover.value),
  )

  private val styles = Stylesheet.layered(Theme.layer)(
    hostStyle,
    dialogStyle,
    subjectStyle,
    consequenceStyle,
    actionsStyle,
    buttonStyle,
    cancelStyle,
    answerStyle,
    dangerStyle,
  )
