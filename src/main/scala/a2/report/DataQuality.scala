package a2.report

import a2.model.*

/** Formats the DATA QUALITY section. */
object DataQuality:

  /** Lines for the section: read, accepted, rejected, then one line per error type. */
  def lines(result: LoadResult): List[String] =
    val totals = List(
      s"read|${result.read}",
      s"accepted|${result.accepted}",
      s"rejected|${result.rejected}"
    )
    val byType = result.errors
      .groupBy(label)
      .toList
      .sortBy((name, _) => name)
      .map((name, errors) => s"$name|${errors.size}")
    totals ++ byType

  private def label(error: ParseError): String =
    error match
      case _: WrongColumnCount => "wrong_column_count"
      case _: MissingField     => "missing_field"
      case _: BadNumber        => "bad_number"
      case _: DuplicateRecord  => "duplicate"