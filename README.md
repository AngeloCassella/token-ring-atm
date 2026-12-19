# Token Ring con quattro ATM

Serve un JDK (provato con JDK 25). Tutte le librerie sono incluse in Java.
Ferma eventuali ATM della versione precedente, che usa le stesse porte.

Apri quattro finestre di Terminale con ⌘N e affiancale. In ciascuna digita
`cd ` con uno spazio, trascina la cartella «03 - progetto manuale» dal Finder
e premi Invio. Nel primo terminale compila una volta con `javac ATM.java`.

| Terminale | Comando | Operazione | Saldo atteso |
|---|---|---|---|
| 1 | `java ATM 1` | Crea il token e lo inoltra | 1000 € |
| 2 | `java ATM 2 -200` | Prelievo | 800 € |
| 3 | `java ATM 3 +100` | Deposito | 900 € |
| 4 | `java ATM 4 -500` | Prelievo | 400 € |

Avvia i comandi in ordine. È normale che i primi nodi attendano.
Ogni processo ascolta su localhost alla porta 55100 più il proprio ID.
Il saldo viaggia nel token TCP. Solo chi lo riceve può eseguire il movimento
indicato all'avvio. Senza movimento il nodo inoltra subito il token.
La pausa prima della lettura rende visibile il passaggio tra terminali.

Nel video mostra gli orari di inizio e fine delle transazioni e il ritorno
di 400.00 EUR ad ATM1. Lascia passare un altro giro per mostrare che il saldo
resta invariato. Ferma i processi con Ctrl+C. La chiusura di un canale può
interrompere gli altri nodi. Per ripetere la prova riavvia tutti e quattro.

Ogni transazione dura circa tre secondi per simulare l’elaborazione bancaria.
Confronta gli orari di inizio e fine nei quattro terminali. Il possesso
esclusivo del token garantisce la mutua esclusione anche senza le pause.
Ogni nodo accetta un solo movimento facoltativo, espresso in euro con
segno e al massimo due decimali. Un prelievo oltre il saldo viene rifiutato.
