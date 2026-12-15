package a2

/** Entry point: `sbt "run <file>"`; with no argument reads data/dataset.csv.
  * Print ONLY the five sections to standard output (see brief, Section 1.4). */
@main def analyse(args: String*): Unit =
  val path = args.headOption.getOrElse("data/dataset.csv")
  Console.err.println(s"Reading $path")
  val dataset = CsvLoader.loadCSV(path)
  val quality = DataQuality.check(dataset)
  // TODO: load with io, report data quality, run the Analysis instances from analysis, format with report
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
