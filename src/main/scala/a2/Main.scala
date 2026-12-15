package a2

import a2.analysis.{Median, RepeatRate, TopN, TopPercent}
import a2.io.{CsvLoader, RowParser}
import a2.report.{DataQuality, Format, Report}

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
      val rows = result.rows
      val sections = List(
        Report.titled("DATA QUALITY", DataQuality.lines(result)),
        Report.section(TopN, rows)(Format.ranked),
        Report.section(Median, rows)(Format.keyValues),
        Report.section(TopPercent, rows)(Format.triples),
        Report.section(RepeatRate, rows)(Format.rate)
      )
      sections.flatten.foreach(println)