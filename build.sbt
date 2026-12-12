import IdeSettings.packagePrefix
import org.scalajs.sbtplugin.ScalaJSPlugin
import sbt._
import sbt.Keys._
import sbtunidoc.BaseUnidocPlugin.autoImport.*
import sbtunidoc.ScalaUnidocPlugin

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
    ScalaUnidoc / unidoc / scalacOptions ++=
      Seq("-project", "Laminar Components"),
  )
