package a2.model

/** What loading produced: records read, accepted rows and rejections. */
final case class LoadResult(read: Int, rows: List[Row], errors: List[ParseError]):
  /** Number of accepted records. */
  def accepted: Int = rows.size

  /** Number of rejected records. */
  def rejected: Int = errors.size