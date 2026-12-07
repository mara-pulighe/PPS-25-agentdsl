/** A fake model that answers with a prepared script, for deterministic tests. */
object MockModel:

  def scripted(replies: List[ModelReply]): Model =
    (_, conversation) =>
      val turn = conversation.count {
        case Message.Ai(_) => true
        case _             => false
      }
      replies.lift(turn) match
        case Some(reply) => Right(reply)
        case None        => Left(AgentError.ModelUnavailable("Fine copione"))