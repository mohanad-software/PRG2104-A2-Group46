package a2.analysis

import a2.model.Row

// ai-assisted: #3 (Q4)
/** Q4: percentage of entities appearing in more than one year. */
object RepeatRate extends Analysis[Double]:
  /** Section name. */
  val name: String = "Q4"

  private def yearsByEntity(rows: Seq[Row]): Iterable[Seq[String]] =
    rows.groupMap(_.entity)(_.year).values

  private def repeatsAcrossYears(years: Seq[String]): Boolean =
    years.distinct.size > 1

  private def percentage(part: Int, whole: Int): Double =
    part * 100.0 / whole

  /** Repeat rate from 0 to 100, or 0 if there are no rows. */
  def run(rows: Seq[Row]): Double =
    val years = yearsByEntity(rows)
    if years.isEmpty then 0.0
    else percentage(years.count(repeatsAcrossYears), years.size)