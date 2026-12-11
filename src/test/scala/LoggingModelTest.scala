import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class LoggingModelTest extends AnyFlatSpec with Matchers:

  "Un modello con logging" should "restituire la stessa risposta del modello avvolto" in:
    val inner = MockModel.scripted(List(ModelReply.Text("Ciao!")))
    val model = LoggingModel(inner, _ => ())
    model(Nil, List(Message.User("Ciao"))) should be(Right(ModelReply.Text("Ciao!")))

  it should "registrare una riga per la richiesta e una per la risposta" in:
    val lines = scala.collection.mutable.ListBuffer.empty[String]
    val inner = MockModel.scripted(List(ModelReply.Text("Ciao!")))
    val model = LoggingModel(inner, line => lines += line)
    model(Nil, List(Message.User("Ciao")))
    lines.size should be(2)


  it should "registrare tutti i messaggi aggiunti dall'ultima risposta del modello" in :
    val lines = scala.collection.mutable.ListBuffer.empty[String]
    val inner: Model = (_, _) => Right(ModelReply.Text("Fatto"))
    val model = LoggingModel(inner, line => lines += line)

    val request = ToolRequest(None, "meteo", "{}")
    val conversation = List(
      Message.User("Che tempo fa?"),
      Message.Ai(ModelReply.ToolCalls(List(request, request))),
      Message.ToolResult("meteo", "sole"),
      Message.ToolResult("meteo", "pioggia")
    )
    model(Nil, conversation)

    val log = lines.mkString("\n")
    log should include("sole")
    log should include("pioggia")
    log should not include "Che tempo fa?"