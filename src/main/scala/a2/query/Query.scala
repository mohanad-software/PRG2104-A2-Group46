package a2.query

/** A function-like query from A to B that can be composed with other queries.
 * A is contravariant and B is covariant, like the parameter and result of a function. */
trait Query[-A, +B]:
  /** Runs the query on the input. */
  def run(input: A): B

  /** Transforms the result with f. */
  def map[C](f: B => C): Query[A, C] =
    input => f(run(input))

  /** Keeps the elements of a sequence result that satisfy the predicate. */
  def filter[T](keep: T => Boolean)(using ev: B <:< Seq[T]): Query[A, Seq[T]] =
    input => ev(run(input)).filter(keep)

  /** Feeds this query's result into the next query. */
  def andThen[C](next: Query[B, C]): Query[A, C] =
    input => next.run(run(input))

/** Ways to build queries. */
object Query:
  /** A query from a plain function. */
  def apply[A, B](f: A => B): Query[A, B] =
    input => f(input)

  /** Runs two queries on the same input and pairs the results. */
  def both[A, B, C](first: Query[A, B], second: Query[A, C]): Query[A, (B, C)] =
    input => (first.run(input), second.run(input))