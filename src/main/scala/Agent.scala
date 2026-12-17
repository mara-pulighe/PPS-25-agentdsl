/** An agent: the tools it can use, plus the loop that talks to a model.
 *
 * It doesn't know who the model is. It just gets a [[Model]] function,
 * so the same agent works with a fake model, a real one or a logging one.
 */
import scala.annotation.tailrec
case class Agent(tools: List[Tool] = Nil, maxSteps: Int = 10, instructions: Option[String] = None):

  /** Asks the model, runs the tools it requests, and repeats until it answers with text.
   *
   * @return the final answer, or the first error found along the way
   */
  def run(model: Model, question: String): Either[AgentError, String] =
    duplicateToolName match
      case Some(name) => Left(AgentError.DuplicateTool(name))
      case None =>
        val start = instructions.map(Message.System(_)).toList :+ Message.User(question)
        loop(model, start, maxSteps)
  @tailrec
  private def loop(model: Model, conversation: List[Message], stepsLeft: Int): Either[AgentError, String] =
    if stepsLeft <= 0 then Left(AgentError.MaxStepsExceeded)
    else
      model(toolInfos, conversation) match
        case Left(error) => Left(error)
        case Right(ModelReply.Text(text)) => Right(text)
        case Right(reply: ModelReply.ToolCalls) =>
          val results = reply.requests.map(executeTool)
          results.collectFirst { case Left(error) => error } match
            case Some(error) => Left(error)
            case None =>
              val toolResults = results.collect { case Right(message) => message }
              loop(model, conversation ++ (Message.Ai(reply) :: toolResults), stepsLeft - 1)

  private def executeTool(request: ToolRequest): Either[AgentError, Message] =
    tools.find(_.name == request.name) match
      case Some(tool) => tool.run(request.arguments).map(text => Message.ToolResult(request.name, text, request.id))
      case None       => Left(AgentError.UnknownTool(request.name))

  /** Returns a new agent with one more tool. */
  def withTool(tool: Tool): Agent = copy(tools = tools :+ tool)

  /** Returns a new agent with a different step limit. */
  def withMaxSteps(steps: Int): Agent = copy(maxSteps = steps)

  private def toolInfos: List[ToolInfo] =
    tools.map(tool => ToolInfo(tool.name, tool.description))

  /** Returns a new agent that gives the model a standing instruction, e.g. the language to use. */
  def withInstructions(text: String): Agent = copy(instructions = Some(text))


  private def duplicateToolName: Option[String] =
    val names = tools.map(_.name)
    names.find(name => names.count(_ == name) > 1)