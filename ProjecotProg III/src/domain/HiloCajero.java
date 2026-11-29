
package domain;

import java.util.Random;
import java.util.function.BiConsumer;

// Runnable define la tarea que ejecutará cada hilo de cajero.
public class HiloCajero implements Runnable {

    private final int id;
    private final int numOperaciones;
    private final BancoSimulado banco;
    private final BiConsumer<Integer, String> avisar;

    public HiloCajero(int id, int numOperaciones,
            BancoSimulado banco,
            BiConsumer<Integer, String> avisar) {

        this.id = id;
        this.numOperaciones = numOperaciones;
        this.banco = banco;
        this.avisar = avisar;
    }

    // Método que ejecutará cada hilo cuando se inicie.
    @Override
    public void run() {

        Random random = new Random();

        // Cada cajero realiza el número de operaciones indicado.
        for (int i = 0; i < numOperaciones; i++) {

            if (Thread.currentThread().isInterrupted()) {
                return;
            }

            // Elegimos aleatoriamente la dirección de la transferencia.
            boolean desdeA = random.nextBoolean();

            // Generamos una cantidad aleatoria entre 10 y 100 euros.
            int cantidad = 10 + random.nextInt(91);

            // Realizamos la transferencia sobre el banco compartido.
            boolean correcta = banco.transferir(desdeA, cantidad);

            String direccion = desdeA ? "A -> B" : "B -> A";

            String resultado = correcta
                    ? "Aceptada" : "Saldo insuficiente";

            // Enviamos el resultado de la operación al panel.
            avisar.accept(id, "Cajero " + id + ": "
                    + direccion + " | "
                    + cantidad + " € | " + resultado);

            try {

                // Pausamos este hilo para poder observar la simulación.
                // Los demás cajeros pueden seguir trabajando.
                Thread.sleep(200);

            } catch (InterruptedException e) {

                // Finalizamos el cajero si el hilo es interrumpido.
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
