package a2.analysis

import a2.model.Row
import a2.query.Query

/** Q2: median rice production per entity, built from composed queries. */
object Median extends Analysis[Seq[(String, Double)]]:
  /** Section name. */
  val name: String = "Q2"

  private val riceByEntity: Query[Seq[Row], Seq[(String, Seq[Double])]] =
    Query[Seq[Row], Seq[(String, Seq[Double])]](rows => rows.groupMap(_.entity)(_.rice).toSeq)

  /** Q2 as a composition: collect rice values, take medians, sort by entity. */
  val query: Query[Seq[Row], Seq[(String, Double)]] =
    riceByEntity
      .map(entries => entries.map((entity, values) => (entity, median(values))))
      .map(entries => entries.sortBy((entity, _) => entity))

  /** Entity and median, entities in ascending order. */
  def run(rows: Seq[Row]): Seq[(String, Double)] = query.run(rows)

  private def median(values: Seq[Double]): Double =
    val sorted = values.sorted.toVector
    val mid = sorted.size / 2
    if sorted.size % 2 == 1 then sorted(mid)
    else (sorted(mid - 1) + sorted(mid)) / 2