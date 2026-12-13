package a2.analysis

import a2.model.Row

// ai-assisted: #2 (Q1 code generation)
/** Q1: top 4 entities by total maize production. */
object TopN extends Analysis[Seq[(String, Double)]]:
  private val N = 4

  /** Section name. */
  val name: String = "Q1"

  /** Entity and total, largest first, ties at 2 dp by name. */
  def run(rows: Seq[Row]): Seq[(String, Double)] =
    val totals = rows.groupMapReduce(_.entity)(_.maize)(_ + _).toSeq
    Helpers.topN(totals, N)((entity, total) => Helpers.rank(total, entity))