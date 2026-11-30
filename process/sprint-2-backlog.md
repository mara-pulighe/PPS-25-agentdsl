# Sprint 2 (inizio 30/11/2026)

Obiettivo: ciclo dell'agente robusto, con errori espliciti, un modello finto riutilizzabile e un primo DSL per definire l'agente.

- [ ] Limite di giri (maxSteps) con errore MaxStepsExceeded
- [ ] Tool inesistente: errore UnknownTool al posto del ???
- [ ] Argomenti non validi e tool fallito (InvalidArguments, ToolFailed)
- [ ] Mock riutilizzabile con risposte configurabili
- [ ] Interprete di logging
- [ ] DSL a catena per definire l'agente (Agent().withTool(...).withMaxSteps(...))
- [ ] Scaladoc

Rimandato agli sprint successivi:
- Tool tipizzati con derives (sprint 3)
- Interprete reale (sprint 3)
- CLI, esempi, fat JAR (sprint 4)