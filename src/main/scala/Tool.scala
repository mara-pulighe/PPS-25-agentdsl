/** A function the model can ask us to run, e.g. "get the weather".
 *
 * The model chooses a tool only from its name and description.
 *
 * @param run takes the arguments (JSON text), returns the result or an error
 */
case class Tool(name: String, description: String, run: String => Either[AgentError, String])

object Tool:

  /** Builds a tool whose action receives typed arguments instead of raw text.
   *
   * The arguments are converted first, using the `ArgsDecoder` for `A` that the
   * compiler finds. If the conversion fails, the action is not called and the
   * result is an `InvalidArguments` error.
   *
   * @param action the real work, called only with a valid `A`
   */
  def typed[A](
                name: String,
                description: String
              )(action: A => Either[AgentError, String])(using decoder: ArgsDecoder[A]): Tool =
    Tool(name, description, args =>
      decoder.decode(args) match
        case Left(details) => Left(AgentError.InvalidArguments(name, details))
        case Right(value) => action(value)
    )

  def withoutArguments(name: String, description: String)(action: => Either[AgentError, String]): Tool =
    Tool(name, description, _ => action)