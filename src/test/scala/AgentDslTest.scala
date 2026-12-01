import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class AgentDslTest extends AnyFlatSpec with Matchers:

  val weather = Tool("meteo", "Restituisce il meteo attuale di una città", _ => Right("pioggia, 14 gradi"))

  "Un agente" should "aggiungere un tool con withTool" in:
    Agent().withTool(weather).tools should be(List(weather))

  it should "cambiare il limite di giri con withMaxSteps" in:
    Agent().withMaxSteps(5).maxSteps should be(5)

  it should "non modificare l'agente di partenza" in:
    val base = Agent()
    val extended = base.withTool(weather).withMaxSteps(2)
    base should be(Agent())
    extended should be(Agent(List(weather), 2))