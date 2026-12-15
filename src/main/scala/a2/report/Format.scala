package a2.report

import java.util.Locale

/** Turns analysis results into output lines in the brief's fixed format. */
object Format:
  private def fixed(value: Double): String = "%.2f".formatLocal(Locale.ROOT, value)

  /** Q1 style: rank|name|value. */
  def ranked(entries: Seq[(String, Double)]): List[String] =
    entries.zipWithIndex.map { case ((name, value), i) => s"${i + 1}|$name|${fixed(value)}" }.toList

  /** Q2 style: key|value. */
  def keyValues(entries: Seq[(String, Double)]): List[String] =
    entries.map((key, value) => s"$key|${fixed(value)}").toList

  /** Q3 style: name|a1|a2. */
  def triples(entries: Seq[(String, Double, Double)]): List[String] =
    entries.map((name, a1, a2) => s"$name|${fixed(a1)}|${fixed(a2)}").toList

  /** Q4 style: repeat_rate|value. */
  def rate(value: Double): List[String] =
    List(s"repeat_rate|${fixed(value)}")