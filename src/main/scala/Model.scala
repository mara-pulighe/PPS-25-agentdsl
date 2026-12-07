/** A model, as the agent sees it: given the available tools and the conversation,
 * it answers or fails.
 *
 * It is a plain function, so a real model, a fake one and a logging one
 * can be swapped without touching the agent.
 */
type Model = (List[ToolInfo], List[Message]) => Either[AgentError, ModelReply]