# Mutua esclusione con Token Ring

Progetto 1 · Intelligenza Artificiale Distribuita · Angelo Cassella

Quattro processi Java simulano sportelli bancari che operano su un unico conto.
Il saldo viaggia nel token lungo l’anello **ATM1 → ATM2 → ATM3 → ATM4 → ATM1**.
Solo ATM1 crea il token, una volta per esecuzione.

## Video dimostrativo

[Scarica la registrazione completa in MP4](https://github.com/AngeloCassella/token-ring-atm/raw/refs/heads/main/Demo_Token_Ring.mp4) · 1 min 43 s · senza audio

Dal minuto 01:24 si possono seguire le tre transazioni nei quattro terminali. Al minuto 01:35 il token torna ad ATM1 con 400 euro.

Il messaggio di uso iniziale appare perché il sorgente viene avviato senza identificativo. I quattro comandi successivi usano la classe già compilata. Per riprodurre la prova da un nuovo download, compilare prima con il comando indicato sotto.

## Esecuzione

Occorre un JDK 17 o successivo con `java` e `javac` disponibili nel terminale.
Il progetto usa solo la libreria standard. Lasciare libere le porte TCP da 55101 a 55104 su localhost.

Aprire quattro terminali nella cartella che contiene `ATM.java`. Compilare una volta nel primo terminale.

```sh
javac ATM.java
```

Eseguire i comandi in ordine, ciascuno nel terminale indicato. I primi nodi attendono l’avvio dei successori.

| Terminale | Comando | Operazione | Saldo atteso |
|---|---|---|---:|
| 1 | `java ATM 1` | Creazione del token | 1.000 € |
| 2 | `java ATM 2 -200` | Prelievo | 800 € |
| 3 | `java ATM 3 +100` | Deposito | 900 € |
| 4 | `java ATM 4 -500` | Prelievo | 400 € |

Il primo parametro identifica lo sportello. Il secondo indica un solo movimento facoltativo, con segno e fino a due decimali. Un prelievo oltre il saldo viene rifiutato.

## Verifica della mutua esclusione

Come nell’algoritmo della lezione 27, ogni nodo invia il token solo al successore.
Il messaggio TCP contiene il saldo in formato decimale. Solo chi possiede il token può eseguire una transazione. La pausa di tre secondi simula l’elaborazione, mentre quella di un secondo precede la lettura del messaggio. Nessuna pausa è necessaria per garantire la mutua esclusione.

Confrontare gli orari nei log. La fine di ogni transazione precede l’inizio della successiva. ATM1 riceve 400 euro al termine del primo giro. Nei giri successivi ogni ATM inoltra il token senza ripetere il movimento.

Per terminare premere Ctrl+C nei terminali attivi. La simulazione presuppone connessioni integre. Se un nodo si arresta, chiudere gli altri e riavviare tutti e quattro.
