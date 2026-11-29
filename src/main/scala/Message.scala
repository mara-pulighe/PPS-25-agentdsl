enum Message:
  case User(text: String)
  case System(text: String)
  case Ai(reply: ModelReply)
  case ToolResult(text: String)