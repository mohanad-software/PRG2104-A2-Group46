package a2.report

case class DataQualityReport(
  totalRecords: Int,
  missingValues: Int,
  invalidValues: Int,
  negativeValues: Int,
  duplicateRecords: Int,
  inconsistentRows: Int
)

object DataQuality:

  def check(data: List[List[String]]): DataQualityReport =

    if data.isEmpty then
      return DataQualityReport(0, 0, 0, 0, 0, 0)

    val header = data.head
    val records = data.tail

    val validRows =
      records.filter(_.exists(_.trim.nonEmpty))

    val inconsistentRows =
      validRows.count(_.length != header.length)

    val missingValues =
      validRows.map(_.count(_.trim.isEmpty)).sum

    val completeRows =
      validRows.filter(_.length == header.length)

    val invalidValues =
      completeRows.map { row =>
        val invalidYear =
          row(1).toIntOption.isEmpty

        val invalidProduction =
          row.drop(2).count(_.toDoubleOption.isEmpty)

        (if invalidYear then 1 else 0) + invalidProduction
      }.sum

    val negativeValues =
      completeRows.map { row =>
        row.drop(2)
          .flatMap(_.toDoubleOption)
          .count(_ < 0)
      }.sum

    val duplicateRecords =
      completeRows
        .groupBy(row => (row(0).trim, row(1).trim))
        .values
        .map(rows => rows.size - 1)
        .sum

    DataQualityReport(
      validRows.size,
      missingValues,
      invalidValues,
      negativeValues,
      duplicateRecords,
      inconsistentRows
    )
