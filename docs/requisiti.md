# Requisiti

## 1. Requisiti di business

Si vuole sviluppare una libreria Scala 3 per definire agenti ed eseguirli. Un agente dialoga con il modello, esegue gli strumenti (tool) che il modello richiede e ripete il ciclo fino alla risposta finale.

Chi usa la libreria vuole:
- descrivere un agente una sola volta ed eseguirlo in modi diversi (modello finto, modello reale, con registrazione dei passi);
- trovare gli errori nei tipi e non con eccezioni a sorpresa;
- poter testare l'agente.

## 2. Modello di dominio

- **Message**: un messaggio della conversazione. Ce ne sono quattro tipi: istruzioni di sistema, messaggio dell'utente, risposta del modello, risultato di un tool. Il messaggio del modello contiene la sua risposta (`ModelReply`).
- **ModelReply**: la risposta del modello. È o testo (l'esecuzione finisce) o una richiesta di uno o più tool (l'esecuzione continua), mai entrambe.
- **ToolRequest**: la richiesta di un tool fatta dal modello, con un identificatore facoltativo, il nome del tool e gli argomenti.
- **Tool**: un nome, una descrizione che il modello legge per scegliere, e un'azione. L'azione riceve gli argomenti e restituisce un risultato in testo o un errore.
- **Agent**: i tool disponibili e il limite di giri. Descrive il ciclo, ma non sa come si parla col modello.
- **Interprete**: il modo in cui si interroga il modello. È una funzione che, data la conversazione, restituisce la risposta del modello o un errore. Ce ne sono tre: reale, mock, logging.
- **AgentError**: gli errori previsti.

## 3. Requisiti funzionali

### 3.1 Requisiti utente

- **RF1 – Definizione di un agente:** si parte da un agente senza tool e con limite di giri 10. Si possono aggiungere tool e cambiare il limite. Ogni operazione produce un nuovo agente e non modifica quello di partenza.
- **RF2 – Definizione dei tool:** un tool ha un nome, una descrizione e un'azione. L'azione restituisce un risultato in testo oppure un errore. Un tool può dichiarare il tipo dei suoi argomenti, e che se la conversione fallisce l'azione non viene chiamata e l'esecuzione si ferma con InvalidArguments.
- **RF3 – Associazione dei tool:** a un agente si possono associare uno o più tool. Il modello li richiama per nome. Se due tool hanno lo stesso nome, vale il primo aggiunto.
- **RF7 – Esempi e riga di comando:** la libreria include alcuni agenti di esempio e un programma da riga di comando, che legge una domanda alla volta, mostra la risposta o l'errore e continua finché l'utente non esce.

### 3.2 Requisiti di sistema

- **RF4 – Esecuzione:** l'esecuzione riceve un interprete e la domanda dell'utente e restituisce la risposta finale (testo) oppure un errore.
  - La conversazione iniziale contiene solo la domanda: ogni esecuzione è indipendente dalle precedenti.
  - Il sistema chiede una risposta all'interprete, passandogli la conversazione.
  - Se la risposta è testo, l'esecuzione termina e restituisce quel testo.
  - Se è una richiesta di tool, il sistema li esegue, aggiunge alla conversazione la risposta del modello e i risultati, e interroga di nuovo l'interprete.
  - Se un tool non esiste o fallisce, l'esecuzione si ferma con l'errore corrispondente.
  - Per evitare cicli infiniti, l'esecuzione si ferma dopo un numero massimo di giri e restituisce l'errore di limite superato.
- **RF5 – Interpreti (funzioni di tipo Model):** lo stesso agente può essere eseguito con interpreti diversi, senza modificarne la definizione. Gli interpreti sono tre:
  - reale: dialoga con un modello linguistico vero;
  - mock: risponde con una sequenza di risposte preparate in anticipo, una per ogni interrogazione del modello, in modo deterministico e senza rete. Quando le risposte finiscono restituisce un errore;
  - logging: avvolge un altro interprete e, a ogni interrogazione del modello, registra i messaggi aggiunti dall'ultima risposta e la risposta ricevuta, senza modificarla.
- **RF6 – Gestione degli errori:** gli errori sono restituiti come valori, mai come eccezioni, e fermano l'esecuzione. Gli errori previsti sono:
  - tool inesistente: il modello chiede un tool che l'agente non ha;
  - tool fallito: l'azione del tool restituisce un errore;
  - modello non raggiungibile: l'interprete non riesce a ottenere una risposta;
  - limite di giri superato;
  - argomenti non validi: gli argomenti non corrispondono a quanto atteso;
  - chiave API mancante: manca la variabile d'ambiente dell'interprete reale.

## 4. Requisiti non funzionali

- **RNF1:** i test automatici non usano la rete e danno sempre lo stesso risultato.
- **RNF2:** nessun errore previsto viene segnalato con un'eccezione.
- **RNF3:** ogni esecuzione termina: al massimo dopo il numero di giri impostato.
- **RNF4:** la chiave API non compare mai nel codice né nel repository.
- **RNF5:** a ogni push, compilazione e test girano in automatico su una macchina Linux pulita.

## 5. Requisiti di implementazione

Scala 3, sbt, JDK 21. Test con ScalaTest e ScalaCheck. L'applicazione si consegna come fat JAR eseguibile su Linux.

## Da completare 

- RF2: argomenti dei tool tipizzati a partire da case class.
- RF4: come l'interprete reale comunica al modello quali tool esistono.
- RF5: descrizione dell'interprete reale.
- RF6: "chiave API mancante" non sono ancora implementati.
- RF7: la riga di comando e gli esempi non esistono ancora.