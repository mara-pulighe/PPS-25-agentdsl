import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class AgentTest extends AnyFlatSpec with Matchers:

  "Un agente" should "restituire il testo quando il modello risponde con testo" in :

    def model(tools: List[ToolInfo], conversation: List[Message]): Either[AgentError, ModelReply] =
      Right(ModelReply.Text("Ciao!"))

    val agent = Agent()
    agent.run(model, "Ciao") should be(Right("Ciao!"))


  it should "restituire l'errore quando il modello fallisce" in :

    def model(tools: List[ToolInfo], conversation: List[Message]): Either[AgentError, ModelReply] =
      Left(AgentError.ModelUnavailable("rete caduta"))

    val agent = Agent()
    agent.run(model, "Ciao") should be(Left(AgentError.ModelUnavailable("rete caduta")))

  it should "eseguire il tool richiesto dal modello e usare il risultato" in :
    val weather = Tool("meteo", "Restituisce il meteo attuale di una città", _ => Right("pioggia, 14 gradi"))

    def model(tools: List[ToolInfo], conversation: List[Message]): Either[AgentError, ModelReply] =
      conversation.last match
        case Message.User(_) =>
          Right(ModelReply.ToolCalls(List(ToolRequest(None, "meteo", """{"città": "Cesena"}"""))))
        case Message.ToolResult(_, result, _) =>
          Right(ModelReply.Text(s"Il meteo è: $result"))
        case _ =>
          Left(AgentError.ModelUnavailable("conversazione inattesa"))

    val agent = Agent(List(weather))
    agent.run(model, "Che tempo fa a Cesena?") should be(Right("Il meteo è: pioggia, 14 gradi"))

  it should "fermarsi con un errore se il modello chiede tool all'infinito" in :
    val weather = Tool("meteo", "Restituisce il meteo attuale di una città", _ => Right("pioggia, 14 gradi"))

    def model(tools: List[ToolInfo], conversation: List[Message]): Either[AgentError, ModelReply] =
      Right(ModelReply.ToolCalls(List(ToolRequest(None, "meteo", """{"città": "Cesena"}"""))))

    val agent = Agent(List(weather), maxSteps = 3)
    agent.run(model, "Che tempo fa a Cesena?") should be(Left(AgentError.MaxStepsExceeded))


  it should "restituire UnknownTool se il modello chiede un tool che non esiste" in :

    def model(tools: List[ToolInfo], conversation: List[Message]): Either[AgentError, ModelReply] =
      Right(ModelReply.ToolCalls(List(ToolRequest(None, "meteo", """{"città": "Cesena"}"""))))

    val agent = Agent()
    agent.run(model, "Che tempo fa a Cesena?") should be(Left(AgentError.UnknownTool("meteo")))


  it should "restituire ToolFailed se il tool fallisce" in :
    val weather = Tool("meteo", "Restituisce il meteo attuale di una città",
      _ => Left(AgentError.ToolFailed("meteo", "servizio non disponibile")))

    def model(tools: List[ToolInfo], conversation: List[Message]): Either[AgentError, ModelReply] =
      Right(ModelReply.ToolCalls(List(ToolRequest(None, "meteo", """{"città": "Cesena"}"""))))

    val agent = Agent(List(weather))
    agent.run(model, "Che tempo fa a Cesena?") should be(Left(AgentError.ToolFailed("meteo", "servizio non disponibile")))

  it should "dire al modello quali tool ha a disposizione" in :
    var seen: List[ToolInfo] = Nil
    val model: Model = (tools, _) =>
      seen = tools
      Right(ModelReply.Text("ok"))
    Agent().withTool(Tool("weather", "dà il meteo di una città", _ => Right("sereno"))).run(model, "ciao")
    seen shouldBe List(ToolInfo("weather", "dà il meteo di una città"))

  it should "restituire DuplicateTool se due tool hanno lo stesso nome" in :

    def model(tools: List[ToolInfo], conversation: List[Message]): Either[AgentError, ModelReply] =
      Right(ModelReply.Text("ok"))

    val one = Tool("meteo", "primo", _ => Right("a"))
    val two = Tool("meteo", "secondo", _ => Right("b"))
    val agent = Agent().withTool(one).withTool(two)

    agent.run(model, "Ciao") should be(Left(AgentError.DuplicateTool("meteo")))