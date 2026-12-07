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