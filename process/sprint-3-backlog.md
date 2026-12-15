# Sprint 3 (inizio 07/12/2026 fine __/12/2026)

Obiettivo: far parlare l'agente con un modello vero (Gemini): leggere le sue risposte, costruire le richieste e chiamare l'API.

- [x] Tool tipati con `given`/`using` (`ArgsDecoder`)
- [x] Libreria JSON (uPickle) e lettura delle risposte di testo (`GeminiJson`)
- [x] Studio dell'API e prova a mano (chiave, formato della chiamata di tool)
- [x] `GeminiJson`: lettura delle chiamate di tool, con la firma (`signature`)
- [x] `GeminiJson`: costruzione della richiesta in JSON
- [x] `GeminiModel`: chiamata HTTP (`HttpClient` del JDK), chiave da variabile d'ambiente
- [x] Errore `MissingApiKey` 
- [x] Prova con un tool d'esempio (`Demo.scala`)
- [x] Scaladoc su `ArgsDecoder`, `GeminiJson`, `GeminiModel`

Aggiunto durante lo sprint:
- [x] `ToolResult` con nome e id del tool, richiesti da Gemini nella risposta al tool

Rimandato agli sprint successivi:
- Errore come valore al posto di `???` in `toContent` per `Ai(Text)` e `System` (sprint 4)
- CLI, esempi, fat JAR, release (sprint 4)
- Miglioramenti: nomi di tool duplicati in `withTool`, `parameters` in `ToolInfo`, tool senza argomenti