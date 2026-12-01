import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class LoggingModelTest extends AnyFlatSpec with Matchers:

  "Un modello con logging" should "restituire la stessa risposta del modello avvolto" in:
    val inner = MockModel.scripted(List(ModelReply.Text("Ciao!")))
    val model = LoggingModel(inner, _ => ())
    model(List(Message.User("Ciao"))) should be(Right(ModelReply.Text("Ciao!")))

  it should "registrare una riga per la richiesta e una per la risposta" in:
    val lines = scala.collection.mutable.ListBuffer.empty[String]
    val inner = MockModel.scripted(List(ModelReply.Text("Ciao!")))
    val model = LoggingModel(inner, line => lines += line)
    model(List(Message.User("Ciao")))
    lines.size should be(2)