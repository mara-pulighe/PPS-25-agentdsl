# Sprint 3: modello reale e tool tipati

**Inizio:** /12/2026 (da confermare, vedi nota sotto)
**Ore previste:** 15
**Chiusura:** quando le ore dello sprint sono raggiunte, non a una data

## Obiettivo

Far parlare l'agente con un modello vero (Gemini) e rendere i tool tipati comodi da
definire, senza scrivere il decoder a mano.

## Voci

| # | Voce | Stima | Stato |
|---|------|-------|-------|
| 1 | `ToolInfo`: il modello riceve le schede dei tool | 2 h | Fatto (2/12) |
| 2 | Tool tipati con `derives`: il decoder si ricava dalla `case class` | 4 h | Da fare |
| 3 | Scelta e uso di una libreria JSON | 2 h | Da fare |
| 4 | Interprete reale `GeminiModel` (HTTP con `HttpClient` del JDK) | 5 h | Da fare |
| 5 | Errore `MissingApiKey` se manca `GEMINI_API_KEY` | 1 h | Da fare |
| 6 | Chiusura: report dello sprint, ore, backlog | 1 h | Da fare |

## Decisioni già prese

- Il modello reale è Gemini, con chiave nella variabile d'ambiente `GEMINI_API_KEY`
  (mai nel repository).
- I test non chiamano la rete: si testa solo la traduzione dei messaggi. La chiamata
  vera si prova a mano.
- `Model` riceve le schede dei tool (vedi `docs/appunti-langchain4j.md`).

## Rischi

- `derives` e le typeclass sono la parte più difficile di Scala del progetto:
  possibile sforamento delle ore.
- L'API di Gemini può cambiare: controllare la documentazione ufficiale prima di
  scrivere il codice.

## Definition of Done

Come in `process/definition-of-done.md`.