import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class MessageTest extends AnyFlatSpec with Matchers:

  "Un messaggio utente" should "contenere il testo scritto dall'utente" in:
    val m: Message.User = Message.User("Che tempo fa a Cesena?")

    m.text should be("Che tempo fa a Cesena?")

  "Un messaggio di sistema" should "contenere le istruzioni" in:
    val ms: Message.System = Message.System("Sei un assistente meteorologico")

    ms.text should be("Sei un assistente meteorologico")

  //"Un messaggio dell'assistente" should "contenere la risposta del modello" in:
    //val ma: Message.Ai = Message.Ai("Ciao, come posso aiutarti?")

    //ma.text should be("Ciao, come posso aiutarti?")

  "Un risultato di tool" should "contenere il risultato dell'esecuzione" in :
    val m: Message.ToolResult = Message.ToolResult("meteo", "18 gradi e cielo nuvoloso")

    m.text should be("18 gradi e cielo nuvoloso")

  "Un messaggio dell'assistente" should "contenere la risposta del modello" in :
    val reply = ModelReply.Text("Ciao, come posso aiutarti?")
    val ma: Message.Ai = Message.Ai(reply)
    ma.reply should be(reply)

  "Un messaggio dell'assistente" should "poter contenere una richiesta di tool" in :
    val req = ToolRequest(None, "meteo", """{"città": "Cesena"}""")
    val reply = ModelReply.ToolCalls(List(req))
    val ma: Message.Ai = Message.Ai(reply)
    ma.reply should be(reply)