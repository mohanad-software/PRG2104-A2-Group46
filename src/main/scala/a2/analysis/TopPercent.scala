package a2.analysis

import a2.model.Row

// ai-assisted: #4 (Q3 code generation)
/** Q3: top 30% by mean wheat, keeping those with above-average mean rice. */
object TopPercent extends Analysis[Seq[(String, Double, Double)]]:
  private val Percent = 30

  /** Section name. */
  val name: String = "Q3"

  /** Entity, mean wheat and mean rice, in wheat rank order. */
  def run(rows: Seq[Row]): Seq[(String, Double, Double)] =
    val stats = rows.groupBy(_.entity).toSeq.map { (entity, group) =>
      (entity, mean(group.map(_.wheat)), mean(group.map(_.rice)))
    }
    val k = (stats.size * Percent + 99) / 100
    val threshold = mean(stats.map((_, _, rice) => rice))
    Helpers
      .topN(stats, k)((entity, wheat, _) => Helpers.rank(wheat, entity))
      .filter((_, _, rice) => rice > threshold)

  private def mean(values: Seq[Double]): Double =
    values.sum / values.size