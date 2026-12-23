package com.alecdorrington.laminarcomponents

import com.raquo.laminar.api.L.*

/** Edits saved once they settle. */
object Autosaves:

  /**
    * Saves settled edits to one property of every slot of a list, each slot
    * followed with its own debounce from when it appears until it leaves.
    * Airstream switches make-before-break, so a slot still listed keeps its
    * debounce as others come and go, and an edit inside its window is never
    * dropped.
    *
    * @tparam S
    *   A slot: something listed, holding what is edited.
    *
    * @tparam K
    *   What tells one slot from another.
    *
    * @tparam X
    *   The property's value.
    *
    * @param slots
    *   The slots listed.
    *
    * @param key
    *   A slot's identity among the slots.
    *
    * @param delay
    *   How long edits must pause before they are saved, in milliseconds.
    *
    * @param property
    *   The property followed, of a slot.
    *
    * @param save
    *   What saves a slot's property, once its edits settle.
    */
  def follow[S, K, X]
    (
      slots: Signal[Vector[S]],
      key: S => K,
      delay: Int,
    )
    (property: S => Signal[X])
    (save: (S, X) => Unit)
    (using Owner)
    : Unit = slots
    .splitSeq(key): listed =>
      val slot = listed.now()
      property(slot).updates.debounce(delay).map(slot -> _)
    .flatMapSwitch(EventStream.mergeSeq(_))
    .foreach(save.tupled)
