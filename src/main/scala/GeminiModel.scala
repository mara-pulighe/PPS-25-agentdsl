/** A model that talks to Gemini. Sending is a parameter, so tests need no network. */
object GeminiModel:

  def apply(apiKey: Option[String], send: (String, String) => Either[AgentError, String]): Model =
    (tools, conversation) =>
      apiKey match
        case None => Left(AgentError.MissingApiKey)
        case Some(key) => send(key, GeminiJson.requestBody(tools, conversation)).flatMap(GeminiJson.parseReply)