package a2.analysis

import a2.model.Row

// ai-assisted: #5 (Q4 code generation)
/** Q4: percentage of entities appearing in more than one year. */
object RepeatRate extends Analysis[Double]:
  /** Section name. */
  val name: String = "Q4"

  /** Repeat rate from 0 to 100, or 0 if there are no rows. */
  def run(rows: Seq[Row]): Double =
    val years = rows.groupMap(_.entity)(_.year).values
    if years.isEmpty then 0.0
    else years.count(_.distinct.size > 1) * 100.0 / years.size