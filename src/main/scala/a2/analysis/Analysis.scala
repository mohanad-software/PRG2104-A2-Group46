package a2.analysis

import a2.model.Row


/** One question run over the accepted rows. */
trait Analysis[R]:
  /** Section name. */
  def name: String

  /** Computes the answer. */
  def run(rows: Seq[Row]): R

