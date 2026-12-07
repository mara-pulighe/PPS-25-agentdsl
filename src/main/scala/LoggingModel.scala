/** Wraps a model and reports what goes in and what comes out, without changing the answer. */
object LoggingModel:

  def apply(inner: Model, log: String => Unit): Model =
    (tools, conversation) =>
      newMessages(conversation).foreach(message => log("-> " + message))
      val reply = inner(tools, conversation)
      log("<- " + reply)
      reply
      
  // what was added after the model's last reply (the whole conversation, on the first call)
  private def newMessages(conversation: List[Message]): List[Message] =
    val lastAi = conversation.lastIndexWhere {
      case Message.Ai(_) => true
      case _             => false
    }
    conversation.drop(lastAi + 1)