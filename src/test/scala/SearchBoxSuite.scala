package com.alecdorrington.laminarcomponents

import munit.FunSuite

class SearchBoxSuite extends FunSuite:

  test("Text is folded to lower case without its accents or outer spaces"):
    assertEquals(
      SearchBox.folded("  Crème Brûlée "),
      "creme brulee",
    )
    assertEquals(
      SearchBox.folded("ÅNGSTRÖM"),
      "angstrom",
    )

  test("What is sought is found whatever its case or accents"):
    val finds = SearchBox.finds("CAFE")
    assert(finds("The café on the corner"))
    assert(!finds("The tea room"))

  test("Nothing sought finds everything"):
    assert(SearchBox.finds("  ")("anything"))
