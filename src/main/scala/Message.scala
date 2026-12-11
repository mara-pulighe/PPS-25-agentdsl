enum Message:
  case User(text: String)
  case System(text: String)
  case Ai(reply: ModelReply)
  case ToolResult(name: String, text: String, id: Option[String] = None)