package a2.report

import a2.analysis.Analysis
import a2.model.Row

/** Builds the output sections. */
object Report:
  /** A section header followed by its lines. */
  def titled(title: String, lines: List[String]): List[String] =
    s"== $title ==" :: lines

  /** Runs one analysis and formats its result as a section. */
  def section[R](analysis: Analysis[R], rows: Seq[Row])(format: R => List[String]): List[String] =
    titled(analysis.name, format(analysis.run(rows)))