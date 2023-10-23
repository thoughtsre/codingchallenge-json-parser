import sbt.Keys.libraryDependencies

val scala3Version = "3.3.1"
val circeVersion = "0.14.1"

lazy val root = project
    .in(file("."))
    .settings(
        name := "Coding Challenge JSON Parser",
        version := "0.1.0-SNAPSHOT",
        scalaVersion := scala3Version,
        // libraryDependencies += "org.scalameta" %% "munit" % "0.7.29" % Tes
        libraryDependencies += "org.scala-lang.modules" %% "scala-parser-combinators" % "2.3.0",
        libraryDependencies += "org.apache.commons" % "commons-text" % "1.3",
        libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.17" % "test",
        libraryDependencies ++= Seq(
            "io.circe" %% "circe-core",
            "io.circe" %% "circe-generic",
            "io.circe" %% "circe-parser"
        ).map(_ % circeVersion)
    
    )
