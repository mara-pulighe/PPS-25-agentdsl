import scala.annotation.tailrec

object Cli:

  case class Options(log: Boolean)

  /** Reads the words written after the program name. */
  def parse(args: Seq[String]): Options =
    Options(log = args.contains("--log"))

  /** Runs the agent on one question and returns the text to show. */
  def answer(agent: Agent, model: Model, question: String): String =
    agent.run(model, question) match
      case Right(text) => text
      case Left(error) => "Error: " + describe(error)

  private def describe(error: AgentError): String =
    error match
      case AgentError.ModelUnavailable(reason)        => "the model is not available (" + reason + ")"
      case AgentError.MaxStepsExceeded                => "the agent reached its step limit"
      case AgentError.UnknownTool(name)               => "unknown tool '" + name + "'"
      case AgentError.ToolFailed(tool, cause)         => "tool '" + tool + "' failed (" + cause + ")"
      case AgentError.InvalidArguments(tool, details) => "invalid arguments for tool '" + tool + "' (" + details + ")"
      case AgentError.MissingApiKey                   => "missing API key: set GEMINI_API_KEY"
      case AgentError.DuplicateTool(name)             => "two tools are named '" + name + "'"

  private val today = Tool.withoutArguments("today", "gives today's date")(
    Right(java.time.LocalDate.now.toString)
  )

  private val now = Tool.withoutArguments("time", "gives the current local time")(
    Right(java.time.LocalTime.now.withNano(0).toString)
  )

  /** Reads questions from the terminal until the user writes "exit". */
  @tailrec
  def repl(agent: Agent, model: Model): Unit =
    val line = scala.io.StdIn.readLine("> ")
    if line != null && line.trim != "exit" then
      if line.trim.nonEmpty then println(answer(agent, model, line))
      repl(agent, model)

  def start(args: Seq[String]): Unit =
    val options = parse(args)
    val base: Model = GeminiModel.fromEnv()
    val model = if options.log then LoggingModel(base, println) else base
    val agent = Agent().withTool(today).withTool(now)
    println("AgentDSL. Write a question, or 'exit' to quit.")
    repl(agent, model)

@main def agentdsl(args: String*): Unit = Cli.start(args)