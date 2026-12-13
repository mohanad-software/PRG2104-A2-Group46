package a2.analysis

// ai-assisted: #4 (Q3 code generation)
/** Generic helpers shared by the analyses. */
object Helpers:
  /** The first n items in ascending order of key. */
  def topN[A, K: Ordering](xs: Seq[A], n: Int)(key: A => K): Seq[A] =
    xs.sortBy(key).take(n)

  /** Sort key: larger values first, ties at 2 dp by name. */
  def rank(value: Double, name: String): (BigDecimal, String) =
    (-BigDecimal(value).setScale(2, BigDecimal.RoundingMode.HALF_UP), name)