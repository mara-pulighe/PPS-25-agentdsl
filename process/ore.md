# Registro ore

| Sprint | Attività                                                                                                                                         | Ore |
|--------|--------------------------------------------------------------------------------------------------------------------------------------------------|----|
| 1      | Setup repo, build sbt, import IntelliJ                                                                                                           | 1  |
| 1      | Studio LangChain4j                                                                                                                               | 2  |
| 1      | Studio LangChain4j (Tools)                                                                                                                       | 1  |
| 1      | Lettura pagina Tools, appunti langchain4j, decisioni di design                                                                                   | 3  |
| 1      | Modello di dominio, decisioni di design, CI con GitHub Actions, Message.scala                                                                    | 3  |
| 1      | Message, ModelReply, ToolRequest con test (TDD)                                                                                                  | 4  |
| 1      | Agent con ciclo e tool, Tool, test con mock                                                                                                      | 3  |
| 2      | Limite di giri (maxSteps) con errore MaxStepsExceeded,Argomenti non validi e tool fallito (InvalidArguments, ToolFailed)                         | 2  |
| 2      | Mock riutilizzabile con risposte configurabili, requisiti                                                                                        | 3  |
| 2      | Interprete di logging,Tool inesistente: errore UnknownTool al posto del ???                                                                      | 2  |
| 2      | DSL a catena per definire l'agente (Agent().withTool(...).withMaxSteps(...)), Argomenti non validi e tool fallito (InvalidArguments, ToolFailed) | 3  |
| 2      | `ToolInfo`: il modello riceve le schede dei tool,Tool tipati (`Tool.typed`), con il decoder passato a mano                                       | 3  |
| 2      | Scaladoc sui tipi del dominio e sugli interpreti                                                                                                 | 1  |
| 3      | Tool tipati con given/using (ArgsDecoder)                                                                                                        | 2  |
| 3      | Libreria JSON (uPickle), lettura delle risposte di testo (GeminiJson)                                                                            | 2  |
| 3      | Studio dell'API Gemini, chiave e prove a mano con curl                                                                                           | 3  |
| 3      | GeminiJson: chiamate di tool con la firma, costruzione della richiesta, ToolResult con nome e id                                                 | 3  |
| 3      | GeminiModel: chiamata HTTP, chiave da variabile d'ambiente, MissingApiKey                                                                        | 3  |
| 3      | Prova dal vivo con Demo.scala, Scaladoc su ArgsDecoder, GeminiJson, GeminiModel                                                                  | 2  |



