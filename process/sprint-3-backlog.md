# Sprint 3: interprete reale (Gemini)

**Inizio:** 7/12/2026
**Ore previste:** 15
**Chiusura:** quando le ore dello sprint sono raggiunte, non a una data

## Obiettivo

Far parlare l'agente con un modello vero (Gemini): leggere le sue risposte, costruire
le richieste e chiamare l'API.

## Voci

| # | Voce | Stima | Stato |
|---|------|-------|-------|
| 1 | Tool tipati con `given`/`using` (`ArgsDecoder`) | 2 h | Fatto (preparazione 3/12) |
| 2 | Libreria JSON (uPickle) e lettura delle risposte di testo (`GeminiJson`) | 2 h | Fatto (preparazione 4/12) |
| 3 | Studio dell'API e prova a mano (chiave, formato della chiamata di tool) | 2 h | Fatto (preparazione 3-4/12) |
| 4 | `GeminiJson`: lettura delle chiamate di tool (con `signature`) | 1 h | Da fare |
| 5 | `GeminiJson`: costruzione della richiesta in JSON | 2 h | Da fare |
| 6 | `GeminiModel`: chiamata HTTP (`HttpClient` del JDK), chiave da variabile d'ambiente | 3 h | Da fare |
| 7 | Errore `MissingApiKey` e errori di rete (`503`) | 1 h | Da fare |
| 8 | Prova dal vivo con un tool d'esempio | 1 h | Da fare |
| 9 | Chiusura: report dello sprint, ore, backlog | 1 h | Da fare |
| 10 | *(opzionale)* `derives` per `ArgsDecoder` | 4 h | Se avanza tempo |

## Decisioni già prese

- Il modello reale è Gemini, con chiave nella variabile d'ambiente `GEMINI_API_KEY`
  (mai nel repository). Il nome del modello è configurabile.
- JSON con uPickle; REST diretto invece dell'SDK Java (vedi `docs/appunti-langchain4j.md`).
- I test non chiamano la rete: si testa solo la traduzione dei messaggi (`GeminiJson`).
  La chiamata vera si prova a mano.
- `ToolRequest` ha un campo `signature` opzionale, per rimandare a Gemini la firma di ragionamento.

## Rischi

- L'API di Gemini e i nomi dei modelli cambiano spesso (`gemini-2.5-flash` non è più
  disponibile ai nuovi utenti); a volte risponde `503`.
- `ToolInfo` non dice a Gemini gli argomenti del tool: se in prova sbaglia, aggiungere
  `parameters`.
- `derives` è la parte più difficile di Scala del progetto: opzionale.

## Definition of Done

Come in `process/definition-of-done.md`.