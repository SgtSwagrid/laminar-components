import IdeSettings.packagePrefix
import org.scalajs.jsenv.nodejs.NodeJSEnv
import org.scalajs.sbtplugin.ScalaJSPlugin
import sbtunidoc.ScalaUnidocPlugin

ThisBuild / description :=
  "Components for Laminar, styled in Scala: tooltips, dialogs, menus, tabs, switches, a colour picker and more."

ThisBuild / homepage :=
  Some(uri("https://github.com/SgtSwagrid/laminar-components"))

ThisBuild / organization         := "com.alecdorrington"
ThisBuild / organizationName     := "SgtSwagrid"
ThisBuild / organizationHomepage := Some(uri("https://github.com/SgtSwagrid"))

// Still in beta: anything may change between minor versions until 1.0.0.
ThisBuild / versionScheme := Some("early-semver")

ThisBuild / licenses :=
  List("MIT" -> uri("https://opensource.org/licenses/MIT"))

ThisBuild / developers := List(Developer(
  id = "SgtSwagrid",
  name = "Alec Dorrington",
  email = "alecdorrington@gmail.com",
  url = uri("https://github.com/SgtSwagrid"),
))

val scala3 = "3.9.0"

ThisBuild / scalaVersion := scala3

ThisBuild / scalacOptions ++= Seq(
  "-explain",
  "-explain-types",
  "-explain-cyclic",
  "-deprecation",
  "-feature",
  "-unchecked",
  "-Wunused:all",
)

// Whatever is compiled to JavaScript runs in the Node.js that sbt downloads
// itself (see `ManagedNode`), never in one on the `PATH`.
ThisBuild / jsEnv := Def.uncached {
  val node = ManagedNode.nodeExecutable.value.getAbsolutePath
  NodeJSEnv(NodeJSEnv.Config().withExecutable(node))
}

// Styling in Scala, on Laminar alone: a library of its own, kept in this build
// until it moves to a repository of its own.
lazy val `laminar-css` = project
  .in(file("css"))
  .enablePlugins(ScalaJSPlugin)
  .settings(
    name        := "laminar-css",
    description :=
      "Stylesheets for Laminar, written in Scala with Laminar's own typed style props.",
    packagePrefix := "com.alecdorrington.laminarcss",
    Dependencies.laminar,
    Dependencies.munit,
  )

// Named after the library so as not to clash with the projects of a build that
// includes this one by reference.
lazy val `laminar-components` = project
  .in(file("."))
  .enablePlugins(ScalaJSPlugin, ScalaUnidocPlugin)
  .dependsOn(`laminar-css`)
  .aggregate(`laminar-css`)
  .settings(
    name          := "laminar-components",
    packagePrefix := "com.alecdorrington.laminarcomponents",
    Dependencies.laminar,
    Dependencies.munit,
    // sbt already names the project to Scaladoc, after its artifact, so that
    // name is replaced: an option given twice is warned of.
    ScalaUnidoc / unidoc / scalacOptions ~= { options =>
      val (before, after) = options.span(_ != "-project")
      before ++ Seq("-project", "Laminar Components") ++ after.drop(2)
    },
  )
