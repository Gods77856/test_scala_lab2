ThisBuild / scalaVersion := "3.8.2"
ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / organization := "ar.edu.famaf"

lazy val root = (project in file("."))
  .settings(
    name := "lab2-analizador-textos-poo",
    libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % Test
  )
