enum AgentError:
  case ModelUnavailable(reason: String)
  case MaxStepsExceeded
  case UnknownTool(name: String)
