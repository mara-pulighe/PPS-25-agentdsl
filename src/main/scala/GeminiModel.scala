import java.net.URI
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.time.Duration
import scala.util.Try
/** A model that talks to Gemini. Sending is a parameter, so tests need no network. */
object GeminiModel:

  def apply(apiKey: Option[String], send: (String, String) => Either[AgentError, String]): Model =
    (tools, conversation) =>
      apiKey match
        case None => Left(AgentError.MissingApiKey)
        case Some(key) => send(key, GeminiJson.requestBody(tools, conversation)).flatMap(GeminiJson.parseReply)


  val DefaultModel = "gemini-3.5-flash-lite"
  
  /** The real model: the key comes from GEMINI_API_KEY, requests go over HTTP. */
  def fromEnv(modelName: String = DefaultModel): Model =
    apply(sys.env.get("GEMINI_API_KEY"), httpSend(modelName))
  
  private def httpSend(modelName: String)(key: String, body: String): Either[AgentError, String] =
    val url = "https://generativelanguage.googleapis.com/v1beta/models/" + modelName + ":generateContent"
    val request = HttpRequest.newBuilder(URI.create(url))
      .header("x-goog-api-key", key)
      .header("Content-Type", "application/json")
      .timeout(Duration.ofSeconds(60))
      .POST(HttpRequest.BodyPublishers.ofString(body))
      .build()
    Try(HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()))
      .toEither
      .left.map(e => AgentError.ModelUnavailable("network error: " + e.getMessage))
      .flatMap(response =>
        if response.statusCode == 200 then Right(response.body)
        else Left(AgentError.ModelUnavailable("Gemini answered " + response.statusCode + ": " + response.body))
      )