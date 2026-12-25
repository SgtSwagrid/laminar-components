# AGENTS.md

This file provides guidance to [Claude Code](https://claude.com/product/claude-code) when working with code in this repository.
It is not intended for human eyes.

### Maintenance

You (robot or human) have standing permission to update this file without asking.
Add important patterns, gotchas, or context that would help future sessions.
Keep it concise and actionable.

## Project overview

This is Laminar Components, a Scala.js library of components for [Laminar](https://laminar.dev/), styled in Scala. It is
still a prototype.

It is two Scala.js modules, each depending on Laminar alone:

- `laminar-css` (`css/`, `com.alecdorrington.laminarcss`) - styling in Scala, a library of its own, kept in this build
  until it moves to a repository of its own: it must never depend on the components, nor name them. Styling is Scala,
  never CSS files. `Css` builds rules (`rule`, `media`, `supports`, `keyframes`, `fontFace`) from Laminar's own typed
  style setters, and `CssProps` holds the props Laminar lacks. `Css.style(name)(...)` is a class and its rule named
  once: a `Block` in a stylesheet, and a `Modifier` adding its class to an element; another rule names it by
  `selector`. A style referred to by another's rule must be defined before it, as an object's vals are made in order.
  `CssVariable` is a custom property with a fallback. `Css.render` writes nested rules out whole (`&` for the outer
  selector, else a descendant; selector lists crossed), so no browser needs CSS nesting. A `Stylesheet` is a
  `Modifier`: the first element given it adds it to the page's head, once, for good. `added` adds it at once instead,
  as a value of a view's object, when the object is first used, and does nothing without a `document` (Node), so that
  tests touching the object still run.
- `laminar-components` (the root, `com.alecdorrington.laminarcomponents`) - the components, depending on `laminar-css`.
  Each keeps its stylesheet beside its view, as a `private val styles`, in the `Theme.layer` cascade layer, so that
  any unlayered rule of the host's outweighs it. Its classes all begin `lc-`, and its scaladoc lists them, as hosts
  restyle by them. Colours and shapes come from `Theme`'s tokens (`--lc-*` `CssVariable`s, each with a fallback), read
  in rules as `Theme.accent.value`. Every component's classes are `Css.style`s, named `<part>Style`, as the plain
  name is often the part's builder; a class toggled by a flag or signal is `style.when(...)`, and a hook
  class with no rule of the library's own (`lc-tabs`, `lc-tab-label`, `lc-tooltip-host`) stays a plain `cls`.
- One foundation per kind of thing, and the rest built on it, never beside it: a pointer followed from a press is a
  `Drag` (`SidePanel`'s edge, `ColourPicker`'s shades, `Reordering.rows`); whatever a button opens beside itself is a
  `Popover` (`Menu`, `ColourPicker`); whatever lies over the page is a `Dialog` (`ConfirmDialog`); a button showing and
  hiding something in place is a `Disclosure`; tabs are `Tabs` (`apply` over `strip`); a range field is `Slider.field`
  (`Slider`, `ColourPicker`'s hue). A new component that overlaps one of these extends or uses it.
- Stylesheets of the layer apply in the order they are first used, so a component built on another must not rely on
  outweighing the other's rule of equal specificity: have the foundation leave the property unset, or expose a custom
  property (`Popover`'s `--lc-popover-room`, which `Menu` reads for its greatest height).
- A component object's private vals must not take a style prop's name (`gap`, `margin`, `top`...): inside the object
  they shadow Laminar's, and its stylesheet then fails to compile.
- Values are encoded by `Css` itself (`String.valueOf`, a derived prop's `encode`), never by Laminar's `cssValue`,
  which initialises `DomApi` and so needs a page: the tests run on Node, with no `document`.
- Hosts supply all wording (`ConfirmDialog.host`'s cancel, `ColourPicker.Labels`), so that nothing here is in one
  language.
- Avoid names Laminar's `L` already has: they clash where both are imported whole. `CssProps.translation` and
  `fontSource` are named apart from Laminar's `translate` and `src` attributes; `Css.media` is imported by name.

See [README.md](README.md) for usage.

### Where this code lives

Laminar Components is developed here: make every change in this repository, by pull request. The shared configuration
(workflows, Scalafmt, IDE settings, `project/plugins-common.sbt` and `project/plugins-library.sbt`, `LICENSE.md`,
`CONTRIBUTING.md`) is synced into it from [Scala Library Config](https://github.com/SgtSwagrid/scala-library-config) by
[GitHub Graph](https://github.com/SgtSwagrid/github-graph), which overwrites local edits, so change those files there.
`build.sbt`, `release.sbt`, `project/Dependencies.scala`, `project/plugins-scalajs.sbt`, `README.md`, this file and the
sources belong to the library.

Other projects build it from source, at the commit of `main` their own build names, so a change one of them needs
reaches it once it is on `main` here and their commit is moved there. Where two builds loaded together both depend on
this library, both must name the same commit of it. A release is only needed to publish it.

### Build

- The root project `laminar-components` is the components library, published as `laminar-components`, for Scala.js
  alone, and aggregates `laminar-css` (in `css/`), published as `laminar-css` from the same release. Their ids are the
  libraries' names because the private project includes this build by reference
  (`ProjectRef(file("laminar-components"), "laminar-components")`, and likewise `laminar-css`), alongside projects of
  its own.
- The library must never depend on anything in the project that includes it.
- Versions come from git tags (`sbt-ci-release`); publishing a GitHub release publishes to Maven Central.

## Instructions

### Compilation and Diagnostics

- When the user asks for help with a compilation or type error, start by running `sbt compile` to see the error for yourself.
  If there are many errors, making it unclear which one the user is referring to, ask them to clarify, and then focus only on that issue.
- IntelliJ MCP integration is active. When a request seems to implicitly refer to something the user is looking at, always check
  `mcp__ide__getDiagnostics` first to see which file(s) are open and get associated diagnostics (errors, warnings, and info hints with line numbers).

#### Testing

- After making code changes, always run `sbt compile` to verify that issues are fixed and no new ones are introduced.
- Repeatedly retry upon failure until the build succeeds. If you are unsure how to fix an issue, ask for help or refer to existing code for examples.
- Before trying to fix an error, make sure you first understand it fully.
- You should never report that a feature is complete without testing it first.

### Code Style

- You must read the [Code Style Guidelines](docs/STYLE_GUIDE.md).
- Document every public type and member: a summary, then `@param` for each explicit parameter,
  `@tparam` for each type parameter, and `@return` for any result but `Unit`, each one short
  sentence. Summaries read: types "A ...", values "The ...", Booleans "Whether ...", methods a
  third-person verb ("Sends ..."), never "Returns ...". Private members get a comment only for a
  non-obvious contract or gotcha, usually in one sentence.

### Pull Requests

When asked to publish the code changes, your task is to open one or more pull requests (PRs) to merge the changes into `main` on GitHub:

- Use `git` to check what has changed as compared to the `main` branch on `origin`.
- If the changes are thematically linked, they can be published as a single PR.
- Otherwise, you'll need to divide the changes into multiple PRs using your own judgement.
- Each PR should have a singular focus, shouldn't break anything, and should be able to be merged independently.
- Ensure that all code is staged, committed and pushed. Ensure no new files are left uncommitted, and no debug code is left in the codebase.
- When creating a PR, ensure that the title and description are clear, informative, and comprehensive.
- All feature/bugfix/etc branch names should be formatted as "feature_<short description>" or "fix_<short description>" or similar.
- All PR titles should be formatted as "[<scope>] <Short summary>", e.g. "[renderer] Fixed colour inversion bug."
- Use the `gh` CLI to do the above.
