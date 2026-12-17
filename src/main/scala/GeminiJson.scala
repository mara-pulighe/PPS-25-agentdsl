import scala.util.Try

object GeminiJson:

  def parseReply(json: String): Either[AgentError, ModelReply] =
    Try {
      val parts = ujson.read(json)("candidates")(0)("content")("parts").arr.toList
      val calls = parts.filter(_.obj.contains("functionCall")).map(toRequest)
      if calls.nonEmpty then ModelReply.ToolCalls(calls)
      else ModelReply.Text(parts.head("text").str)
    }.toEither.left.map(e => AgentError.ModelUnavailable("unreadable reply: " + e.getMessage))

  private def toRequest(part: ujson.Value): ToolRequest =
    val call = part("functionCall")
    ToolRequest(
      id = call.obj.get("id").map(_.str),
      name = call("name").str,
      arguments = ujson.write(call("args")),
      signature = part.obj.get("thoughtSignature").map(_.str)
    )

  def requestBody(tools: List[ToolInfo], conversation: List[Message]): String =
    val instructions = conversation.collect { case Message.System(text) => text }
    val dialogue = conversation.filterNot(_.isInstanceOf[Message.System])

    val body = ujson.Obj("contents" -> ujson.Arr.from(dialogue.map(toContent)))
    if instructions.nonEmpty then
      body("systemInstruction") = ujson.Obj(
        "parts" -> ujson.Arr.from(instructions.map(text => ujson.Obj("text" -> text)))
      )
    if tools.nonEmpty then
      body("tools") = ujson.Arr(ujson.Obj("functionDeclarations" -> ujson.Arr.from(tools.map(toDeclaration))))
    ujson.write(body)

  private def toDeclaration(tool: ToolInfo): ujson.Value =
    ujson.Obj("name" -> tool.name, "description" -> tool.description)

  private def toContent(message: Message): ujson.Value =
    message match
      case Message.User(text) =>
        ujson.Obj("role" -> "user", "parts" -> ujson.Arr(ujson.Obj("text" -> text)))
      case Message.Ai(ModelReply.ToolCalls(requests)) =>
        ujson.Obj("role" -> "model", "parts" -> ujson.Arr.from(requests.map(toPart)))

      case Message.ToolResult(name, text, id) =>
        val response = ujson.Obj("name" -> name, "response" -> ujson.Obj("result" -> text))
        id.foreach(i => response("id") = i)
        ujson.Obj("role" -> "user", "parts" -> ujson.Arr(ujson.Obj("functionResponse" -> response)))

      case Message.Ai(ModelReply.Text(text)) =>
         ujson.Obj("role" -> "model", "parts" -> ujson.Arr(ujson.Obj("text" -> text)))

  private def toPart(request: ToolRequest): ujson.Value =
    val call = ujson.Obj("name" -> request.name, "args" -> ujson.read(request.arguments))
    request.id.foreach(id => call("id") = id)
    val part = ujson.Obj("functionCall" -> call)
    request.signature.foreach(sig => part("thoughtSignature") = sig)
    part