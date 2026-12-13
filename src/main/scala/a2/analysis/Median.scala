package a2.analysis

import a2.model.Row

// ai-assisted: #3 (Q2 code generation)
/** Q2: median rice production per entity. */
object Median extends Analysis[Seq[(String, Double)]]:
  /** Section name. */
  val name: String = "Q2"

  /** Entity and median, entities in ascending order. */
  def run(rows: Seq[Row]): Seq[(String, Double)] =
    rows
      .groupMap(_.entity)(_.rice)
      .toSeq
      .map((entity, values) => (entity, median(values)))
      .sortBy((entity, _) => entity)

  private def median(values: Seq[Double]): Double =
    val sorted = values.sorted.toVector
    val mid = sorted.size / 2
    if sorted.size % 2 == 1 then sorted(mid)
    else (sorted(mid - 1) + sorted(mid)) / 2
