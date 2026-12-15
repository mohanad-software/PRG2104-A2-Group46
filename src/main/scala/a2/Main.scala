package a2

import a2.io.CsvLoader
import a2.report.DataQuality

/** Entry point: `sbt "run <file>"`; with no argument reads data/dataset.csv.
 * Print ONLY the five sections to standard output (see brief, Section 1.4). */
@main def analyse(args: String*): Unit =
  val path = args.headOption.getOrElse("data/dataset.csv")
  Console.err.println(s"Reading $path")
  CsvLoader.loadCSV(path) match
    case Left(error) =>
      Console.err.println(s"Cannot read $path: ${error.getMessage}")
    case Right(dataset) =>
      val quality = DataQuality.check(dataset)
      println("== DATA QUALITY ==")
      println(s"Total records: ${quality.totalRecords}")
      println(s"Missing values: ${quality.missingValues}")
      println(s"Invalid values: ${quality.invalidValues}")
      println(s"Negative values: ${quality.negativeValues}")
      println(s"Duplicate records: ${quality.duplicateRecords}")
      println(s"Inconsistent rows: ${quality.inconsistentRows}")
      println("== Q1 ==")
      println("== Q2 ==")
      println("== Q3 ==")
      println("== Q4 ==")