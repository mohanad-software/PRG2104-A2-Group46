package a2.analysis

import a2.model.Row
import a2.query.Query


/** Q3: top 30% by mean wheat, keeping those with above-average mean rice. */
object TopPercent extends Analysis[Seq[(String, Double, Double)]]:
  private val Percent = 30

  /** Section name. */
  val name: String = "Q3"

  private val means: Query[Seq[Row], Seq[(String, Double, Double)]] =
    Query[Seq[Row], Seq[(String, Double, Double)]] { rows =>
      rows.groupBy(_.entity).toSeq.map { (entity, group) =>
        (entity, mean(group.map(_.wheat)), mean(group.map(_.rice)))
      }
    }

  private val topByWheat: Query[Seq[(String, Double, Double)], Seq[(String, Double, Double)]] =
    Query[Seq[(String, Double, Double)], Seq[(String, Double, Double)]] { stats =>
      val k = (stats.size * Percent + 99) / 100
      Helpers.topN(stats, k)((entity, wheat, _) => Helpers.rank(wheat, entity))
    }

  private val meanRice: Query[Seq[(String, Double, Double)], Double] =
    Query[Seq[(String, Double, Double)], Double](stats => mean(stats.map((_, _, rice) => rice)))

  /** Q3 as a composition: entity means, then the top slice and the threshold, then the filter. */
  val query: Query[Seq[Row], Seq[(String, Double, Double)]] =
    means
      .andThen(Query.both(topByWheat, meanRice))
      .map((top, threshold) => top.filter((_, _, rice) => rice > threshold))

  /** Entity, mean wheat and mean rice, in wheat rank order. */
  def run(rows: Seq[Row]): Seq[(String, Double, Double)] = query.run(rows)

  private def mean(values: Seq[Double]): Double =
    values.sum / values.size