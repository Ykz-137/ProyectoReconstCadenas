ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.10.1"

lazy val root = (project in file("."))
  .settings(
    name := "ProyectoReconstCadenas",

    // Necesario para .par (colecciones paralelas) en ReconstCadenasPar
    libraryDependencies += "org.scala-lang.modules" %% "scala-parallel-collections" % "1.2.0",


    // scalameter solo para los benchmarks (src/test)
    libraryDependencies +=
      ("com.storm-enroute" %% "scalameter-core" % "0.21")
        .cross(CrossVersion.for3Use2_13) % Test,

    Test / parallelExecution := false,

    Test / fork := true,

    Test / javaOptions ++= Seq("-Xmx4g"),

    Compile / console / scalacOptions ++= Seq(
      "-deprecation",
      "-feature"
    )
  )

addCommandAlias("bench", "Test/runMain Brenchmark")