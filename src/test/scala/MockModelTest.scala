import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class MockModelTest extends AnyFlatSpec with Matchers:

  "Un modello mock" should "restituire le risposte preparate, una per giro" in:
    val weather = Tool("meteo", "Restituisce il meteo attuale di una città", _ => Right("pioggia, 14 gradi"))
    val request = ToolRequest(None, "meteo", """{"città": "Cesena"}""")
    val model = MockModel.scripted(List(
      ModelReply.ToolCalls(List(request)),
      ModelReply.Text("Piove, porta l'ombrello")
    ))

    val agent = Agent(List(weather))
    agent.run(model, "Che tempo fa a Cesena?") should be(Right("Piove, porta l'ombrello"))


  it should "rispondere in base a quante risposte ci sono già nella conversazione" in :
    val model = MockModel.scripted(List(ModelReply.Text("prima"), ModelReply.Text("seconda")))
    val firstTurn = List(Message.User("Ciao"))
    val secondTurn = firstTurn :+ Message.Ai(ModelReply.Text("prima"))

    model(Nil, firstTurn) should be(Right(ModelReply.Text("prima")))
    model(Nil, secondTurn) should be(Right(ModelReply.Text("seconda")))

  it should "restituire un errore quando il copione è finito" in :
    val model = MockModel.scripted(List(ModelReply.Text("prima")))
    val conversation = List(Message.User("Ciao"), Message.Ai(ModelReply.Text("prima")))

    model(Nil, conversation) should matchPattern { case Left(AgentError.ModelUnavailable(_)) => }