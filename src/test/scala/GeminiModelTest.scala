import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers



class GeminiModelTest extends AnyFlatSpec with Matchers:

  "Un modello Gemini" should "restituire MissingApiKey se manca la chiave" in:
    val model = GeminiModel(apiKey = None, send = (_, _)=> Right("{}"))
    model(Nil, List(Message.User("Ciao"))) should be(Left(AgentError.MissingApiKey))

  it should "tradurre la risposta di Gemini in una ModelReply" in:
    val reply = """{"candidates":[{"content":{"role":"model","parts":[{"text":"Ciao!"}]}}]}"""
    val model = GeminiModel(apiKey = Some("k"), send = (_, _) => Right(reply))
    model(Nil, List(Message.User("Ciao"))) should be(Right(ModelReply.Text("Ciao!")))

  it should "restituire l'errore se l'invio fallisce" in:
    val down = AgentError.ModelUnavailable("503")
    val model = GeminiModel(apiKey = Some("k"), send = (_, _)=> Left(down))
    model(Nil, List(Message.User("Ciao"))) should be(Left(down))

  it should "passare la chiave a chi invia" in :
    var seenKey = ""
    val model = GeminiModel(apiKey = Some("chiave-1"), send = (key, _) =>
      seenKey = key
      Right("""{"candidates":[{"content":{"parts":[{"text":"ok"}]}}]}"""))
    model(Nil, List(Message.User("Ciao")))
    seenKey should be("chiave-1")