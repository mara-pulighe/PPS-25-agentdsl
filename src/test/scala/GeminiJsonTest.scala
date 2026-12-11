import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class GeminiJsonTest extends AnyFlatSpec with Matchers:

  "La risposta di Gemini" should "diventare un testo quando contiene solo testo" in:
    val json = """{"candidates":[{"content":{"role":"model","parts":[{"text":"Ciao!"}]}}]}"""
    GeminiJson.parseReply(json) should be(Right(ModelReply.Text("Ciao!")))

  it should "diventare un errore quando il JSON non è valido" in :
    GeminiJson.parseReply("questo non è JSON") should matchPattern { case Left(AgentError.ModelUnavailable(_)) => }

  it should "diventare un errore quando mancano i campi attesi" in :
    GeminiJson.parseReply("""{"candidates":[]}""") should matchPattern { case Left(AgentError.ModelUnavailable(_)) => }

  it should "diventare una richiesta di tool quando Gemini chiama una funzione" in :
    val json = """{"candidates":[{"content":{"role":"model","parts":[{"functionCall":{"name":"weather","args":{"city":"Bologna"},"id":"call_1"},"thoughtSignature":"sig-1"}]}}]}"""
    GeminiJson.parseReply(json) should be(Right(ModelReply.ToolCalls(List(
      ToolRequest(Some("call_1"), "weather", """{"city":"Bologna"}""", Some("sig-1"))
    ))))

  "La richiesta per Gemini" should "contenere la domanda dell'utente" in :
    val body = GeminiJson.requestBody(Nil, List(Message.User("Ciao")))
    ujson.read(body) should be(ujson.read("""{"contents":[{"role":"user","parts":[{"text":"Ciao"}]}]}"""))


  it should "dichiarare i tool disponibili" in :
    val tools = List(ToolInfo("weather", "dà il meteo di una città"))
    val body = GeminiJson.requestBody(tools, List(Message.User("Ciao")))
    ujson.read(body)("tools") should be(ujson.read(
      """[{"functionDeclarations":[{"name":"weather","description":"dà il meteo di una città"}]}]"""
    ))


  it should "rimandare la chiamata di tool del modello con la sua firma" in :
    val request = ToolRequest(Some("call_1"), "weather", """{"city":"Bologna"}""", Some("sig-1"))
    val conversation = List(Message.User("Che tempo fa?"), Message.Ai(ModelReply.ToolCalls(List(request))))

    val body = ujson.read(GeminiJson.requestBody(Nil, conversation))
    val part = body("contents")(1)("parts")(0)

    part("functionCall")("name").str should be("weather")
    part("thoughtSignature").str should be("sig-1")


  it should "rimandare il risultato del tool come functionResponse" in :
    val request = ToolRequest(Some("call_1"), "weather", """{"city":"Bologna"}""", Some("sig-1"))
    val conversation = List(
      Message.User("Che tempo fa?"),
      Message.Ai(ModelReply.ToolCalls(List(request))),
      Message.ToolResult("weather", "sereno, 18 gradi", Some("call_1"))
    )

    val body = ujson.read(GeminiJson.requestBody(Nil, conversation))
    val turn = body("contents")(2)

    turn("role").str should be("user")
    turn("parts")(0)("functionResponse")("response")("result").str should be("sereno, 18 gradi")
    turn("parts")(0)("functionResponse")("name").str should be("weather")