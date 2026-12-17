import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class CliTest extends AnyFlatSpec with Matchers:

  "La CLI" should "mostrare la risposta dell'agente" in :
    val model: Model = (_, _) => Right(ModelReply.Text("Ciao!"))

    Cli.answer(Agent(), model, "Ciao") should be("Ciao!")

  it should "mostrare un errore leggibile quando l'agente fallisce" in :
    val model: Model = (_, _) => Left(AgentError.ModelUnavailable("rete caduta"))

    Cli.answer(Agent(), model, "Ciao") should startWith("Error")

  it should "descrivere a parole un tool sconosciuto" in :
    val model: Model = (_, _) => Right(ModelReply.ToolCalls(List(ToolRequest(None, "meteo", "{}"))))

    Cli.answer(Agent(), model, "Ciao") should be("Error: unknown tool 'meteo'")

  it should "riconoscere l'opzione --log" in :
    Cli.parse(Seq("--log")) should be(Cli.Options(log = true))

  it should "avere il log spento se non viene scritto" in :
    Cli.parse(Nil) should be(Cli.Options(log = false))