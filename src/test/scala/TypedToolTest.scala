import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

case class Weather(city: String)

class TypedToolTest extends AnyFlatSpec with Matchers:

  given ArgsDecoder[Weather] with
    def decode(args: String): Either[String, Weather] =
      if args.nonEmpty then Right(Weather(args)) else Left("city is missing")

  "Un tool tipizzato" should "passare all'azione gli argomenti già convertiti" in:
    val tool = Tool.typed[Weather]("meteo", "Restituisce il meteo di una città")(w => Right("Sole a " + w.city))
    tool.run("Cesena") should be(Right("Sole a Cesena"))

  it should "restituire InvalidArguments se gli argomenti non sono validi" in:
    val tool = Tool.typed[Weather]("meteo", "Restituisce il meteo di una città")(w => Right("Sole a " + w.city))
    tool.run("") should be(Left(AgentError.InvalidArguments("meteo", "city is missing")))

  it should "restituire InvalidArguments quando il modello manda argomenti non validi" in :
    val weather = Tool.typed[Weather]("meteo", "Restituisce il meteo di una città")(w => Right("Sole a " + w.city))
    val model = MockModel.scripted(List(ModelReply.ToolCalls(List(ToolRequest(None, "meteo", "")))))
    Agent().withTool(weather).run(model, "Che tempo fa?") should be(Left(AgentError.InvalidArguments("meteo", "city is missing")))


  it should "eseguire un tool senza argomenti ignorando quelli ricevuti" in :
    val clock = Tool.withoutArguments("clock", "gives the current time")(Right("14:30"))

    clock.run("{}") should be(Right("14:30"))