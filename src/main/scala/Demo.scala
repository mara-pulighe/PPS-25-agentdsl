case class Weather(city: String)
case class Clock(city: String)

given ArgsDecoder[Weather] with
  def decode(args: String): Either[String, Weather] =
    scala.util.Try(Weather(ujson.read(args)("city").str)).toEither.left.map(_ => "missing field: city")

given ArgsDecoder[Clock] with
  def decode(args: String): Either[String, Clock] =
    scala.util.Try(Clock(ujson.read(args)("city").str)).toEither.left.map(_ => "missing field: city")

@main def demo(): Unit =
  val weather = Tool.typed[Weather]("weather", "gives the weather of a city, argument: city") { w =>
    Right("sunny, 5 degrees in " + w.city)
  }
  val clock = Tool.typed[Clock]("clock", "gives the current time of a city, argument: city") { c =>
    Right("14:30 in " + c.city)
  }
  val clockVienna = Tool.typed[Clock]("clock_vienna", "gives the current time in Vienna, argument: city") { _ =>
    Right("15:30 in Vienna")
  }

  val today = Tool.withoutArguments("today", "gives today's date")(Right("2026-12-16"))

  //val agent = Agent().withTool(weather).withTool(clock).withTool(clockVienna).withInstructions("always answer in Italian").withTool(today)
  val model = LoggingModel(GeminiModel.fromEnv(), println)
  //println(agent.run(model, "what time is it in Vienna?"))
  //println(agent.run(model, "what is today's date?"))
  val agent = Agent()
  println(agent.run(model, "what is the capital of France?"))