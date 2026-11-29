case class Agent(tools: List[Tool] = Nil):

  def run(model: Model, question: String): Either[AgentError, String] =
    loop(model, List(Message.User(question)))

  private def loop(model: Model, conversation: List[Message]): Either[AgentError, String] =
    model(conversation) match
      case Left(error) => Left(error)
      case Right(ModelReply.Text(text)) => Right(text)
      case Right(reply: ModelReply.ToolCalls) =>
        val results = reply.requests.map(executeTool)
        results.collectFirst { case Left(error) => error } match
          case Some(error) => Left(error)
          case None =>
            val toolResults = results.collect { case Right(message) => message }
            loop(model, conversation ++ (Message.Ai(reply) :: toolResults))

  private def executeTool(request: ToolRequest): Either[AgentError, Message] =
    tools.find(_.name == request.name) match
      case Some(tool) => tool.run(request.arguments).map(Message.ToolResult(_))
      case None       => ???