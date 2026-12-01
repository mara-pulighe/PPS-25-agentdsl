/** Wraps a model and reports what goes in and what comes out, without changing the answer. */
object LoggingModel:

  def apply(inner: Model, log: String => Unit): Model =
    conversation =>
      log("asking the model, messages so far: " + conversation.size)
      val reply = inner(conversation)
      log("model replied: " + reply)
      reply