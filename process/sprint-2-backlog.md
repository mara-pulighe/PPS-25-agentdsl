# Sprint 2 (inizio 30/11/2026 fine 05/12/2026

Obiettivo: ciclo dell'agente robusto, con errori espliciti, un modello finto riutilizzabile e un primo DSL per definire l'agente.

- [x] Limite di giri (maxSteps) con errore MaxStepsExceeded
- [x] Tool inesistente: errore UnknownTool al posto del ???
- [x] Argomenti non validi e tool fallito (InvalidArguments, ToolFailed)
- [x] Mock riutilizzabile con risposte configurabili
- [x] Interprete di logging
- [x] DSL a catena per definire l'agente (Agent().withTool(...).withMaxSteps(...))
- [x] Scaladoc sui tipi del dominio e sugli interpreti

Aggiunto durante lo sprint:
- [x] Tool tipati (`Tool.typed`), con il decoder passato a mano
- [x] `ToolInfo`: il modello riceve le schede dei tool

Rimandato agli sprint successivi:
- Tool tipati con `given`/`using` (`ArgsDecoder`) e `derives` (sprint 3, `derives` opzionale)
- Interprete reale con Gemini e `MissingApiKey` (sprint 3)
- CLI, esempi, fat JAR, release (sprint 4)