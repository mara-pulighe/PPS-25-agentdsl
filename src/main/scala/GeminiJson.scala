import scala.util.Try

object GeminiJson:

  def parseReply(json: String): Either[AgentError, ModelReply] =
    Try {
      val parsed = ujson.read(json)
      ModelReply.Text(parsed("candidates")(0)("content")("parts")(0)("text").str)
    }.toEither.left.map(e => AgentError.ModelUnavailable("unreadable reply: " + e.getMessage))