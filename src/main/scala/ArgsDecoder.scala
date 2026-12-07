trait ArgsDecoder[A]:
  def decode(args: String): Either[String, A]