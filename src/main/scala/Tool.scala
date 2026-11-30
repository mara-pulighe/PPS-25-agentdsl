/** A function the model can ask us to run, e.g. "get the weather".
 *
 * The model chooses a tool only from its name and description.
 *
 * @param run takes the arguments (JSON text), returns the result or an error
 */
case class Tool(name: String, description: String, run: String => Either[AgentError, String])