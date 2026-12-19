import java.io.*;
import java.net.*;
import java.math.BigDecimal;
import java.time.LocalTime;

public class ATM {
    private static final String HOST = "127.0.0.1";
    private static final int BASE = 55100;
    private final int id;
    private final int successore;

    ATM(int id) {
        this.id = id;
        successore = id % 4 + 1;
    }

    private void log(String messaggio) {
        System.out.println(LocalTime.now() + " ATM" + id + " | " + messaggio);
    }

    // Il successore potrebbe essere avviato manualmente anche diversi minuti dopo.
    private Socket collega() throws IOException, InterruptedException {
        while (true) {
            try {
                return new Socket(HOST, BASE + successore);
            } catch (ConnectException e) {
                Thread.sleep(500);
            }
        }
    }

    // Sezione critica: solo il possessore del token può modificare il saldo.
    private BigDecimal transazione(BigDecimal saldo, BigDecimal movimento) throws InterruptedException {
        String tipo = movimento.signum() < 0 ? "prelievo" : "deposito";
        log("Inizio transazione - " + tipo + " di " + movimento.abs() + " EUR");
        // Simula il tempo di elaborazione mentre questo ATM possiede il token.
        Thread.sleep(3000);
        BigDecimal nuovo = saldo.add(movimento);
        if (nuovo.signum() < 0) {
            log("Prelievo rifiutato per fondi insufficienti");
        } else {
            saldo = nuovo;
        }
        log("Fine transazione - saldo " + saldo + " EUR");
        return saldo;
    }

    private void avvia(BigDecimal movimento) throws IOException, InterruptedException {
        log("Porta " + (BASE + id) + " - successore ATM" + successore);
        // Ogni nodo apre la propria porta prima di collegarsi al successore.
        try (ServerSocket server = new ServerSocket(BASE + id, 1, InetAddress.getByName(HOST));
             Socket uscita = collega();
             Socket ingresso = server.accept();
             DataInputStream in = new DataInputStream(ingresso.getInputStream());
             DataOutputStream out = new DataOutputStream(uscita.getOutputStream())) {

            // Il messaggio TCP contiene il saldo e rappresenta il token.
            boolean creaToken = id == 1;
            while (true) {
                BigDecimal saldo;
                if (creaToken) {
                    saldo = new BigDecimal("1000.00");
                    log("Token iniziale - saldo " + saldo + " EUR");
                    creaToken = false;
                } else {
                    Thread.sleep(1000); // Pausa prima della lettura per seguire i log.
                    saldo = new BigDecimal(in.readUTF());
                    log("Token ricevuto - saldo " + saldo + " EUR");
                }

                if (movimento != null) {
                    saldo = transazione(saldo, movimento);
                    movimento = null; // La richiesta viene eseguita una sola volta.
                }

                log("Inoltro token ad ATM" + successore + " - saldo " + saldo + " EUR");
                out.writeUTF(saldo.toPlainString());
                out.flush();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        if (args.length < 1 || args.length > 2 || !args[0].matches("[1-4]") ||
                (args.length == 2 && !args[1].matches("[+-][0-9]+([.,][0-9]{1,2})?"))) {
            System.err.println("Uso: java ATM <1-4> [movimento con segno, es. -200 o +100]");
            return;
        }
        BigDecimal movimento = null;
        if (args.length == 2) {
            movimento = new BigDecimal(args[1].replace(',', '.'));
            if (movimento.signum() == 0) {
                System.err.println("Importo nullo");
                return;
            }
        }
        try {
            new ATM(Integer.parseInt(args[0])).avvia(movimento);
        } catch (IOException e) {
            System.err.println("Anello interrotto: " + e);
        }
    }
}
