package a2.analysis

import a2.model.Row
import a2.query.Query

/** Q1: top 4 entities by total maize production, built from composed queries. */
object TopN extends Analysis[Seq[(String, Double)]]:
  private val N = 4

  // ai-assisted: #2 (Q1)
  /** Section name. */
  val name: String = "Q1"

  private def totalMaize(rows: Seq[Row]): Seq[(String, Double)] =
    rows.groupMapReduce(_.entity)(_.maize)(_ + _).toSeq

  private def topEntries(entries: Seq[(String, Double)]): Seq[(String, Double)] =
    Helpers.topN(entries, N)((entity, total) => Helpers.rank(total, entity))

  private val totals: Query[Seq[Row], Seq[(String, Double)]] =
    Query[Seq[Row], Seq[(String, Double)]](totalMaize)

  private val largest: Query[Seq[(String, Double)], Seq[(String, Double)]] =
    Query[Seq[(String, Double)], Seq[(String, Double)]](topEntries)

  /** Q1 as a composition: totals, then the largest N. */
  val query: Query[Seq[Row], Seq[(String, Double)]] = totals.andThen(largest)

  /** Entity and total, largest first, ties at 2 dp by name. */
  def run(rows: Seq[Row]): Seq[(String, Double)] = query.run(rows)