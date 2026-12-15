/** Reads the arguments text a model sends for a tool into a typed value.
 *
 * The compiler finds the right instance by type (a `given`)
 */

trait ArgsDecoder[A]:
  def decode(args: String): Either[String, A]