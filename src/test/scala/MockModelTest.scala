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