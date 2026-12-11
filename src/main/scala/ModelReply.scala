/** @param signature opaque value the model asks to get back unchanged (e.g. Gemini's thought signature) */
case class ToolRequest(id: Option[String], name: String, arguments: String, signature: Option[String] = None)

enum ModelReply:
  case Text(text: String)
  case ToolCalls(requests: List[ToolRequest])
  