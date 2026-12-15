package a2

import a2.io.{CsvLoader, RowParser}
import a2.report.DataQuality

/** Entry point: `sbt "run <file>"`; with no argument reads data/dataset.csv.
 * Print ONLY the five sections to standard output (see brief, Section 1.4). */
@main def analyse(args: String*): Unit =
  val path = args.headOption.getOrElse("data/dataset.csv")
  Console.err.println(s"Reading $path")
  CsvLoader.loadCSV(path) match
    case Left(error) =>
      Console.err.println(s"Cannot read $path: ${error.getMessage}")
    case Right(records) =>
      val result = RowParser.parseAll(records)
      println("== DATA QUALITY ==")
      DataQuality.lines(result).foreach(println)
      println("== Q1 ==")
      println("== Q2 ==")
      println("== Q3 ==")
      println("== Q4 ==")