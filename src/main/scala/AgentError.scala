/** Everything that can go wrong while an agent runs. Errors are values, not exceptions. */
enum AgentError:
  /** The model could not answer (network down, service busy, unreadable reply). */
  case ModelUnavailable(reason: String)
  /** The model kept asking for tools and the step limit was reached. */
  case MaxStepsExceeded
  /** The model asked for a tool the agent does not have. */
  case UnknownTool(name: String)
  /** The tool ran but reported a failure. */
  case ToolFailed(tool: String, cause: String)
  /** The arguments the model sent could not be read for this tool. */
  case InvalidArguments(tool: String, details: String)
  /** The API key is not set. */
  case MissingApiKey
  case DuplicateTool(name: String)