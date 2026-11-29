
package domain;

// Banco ficticio compartido por todos los cajeros de la simulación.
public class BancoSimulado {

    public static final int SALDO_INICIAL = 1000;

    private int saldoA = SALDO_INICIAL;
    private int saldoB = SALDO_INICIAL;
    private int aceptadas = 0;
    private int rechazadas = 0;

    // synchronized impide que dos cajeros ejecuten esta transferencia
    // a la vez sobre el mismo banco.
    public synchronized boolean transferir(boolean desdeA, int cantidad) {

        if (cantidad <= 0) {
            rechazadas++;
            return false;
        }

        if (desdeA) {

            // Transferencia de A hacia B.
            if (saldoA < cantidad) {
                rechazadas++;
                return false;
            }

            saldoA -= cantidad;
            saldoB += cantidad;

        } else {

            // Transferencia de B hacia A.
            if (saldoB < cantidad) {
                rechazadas++;
                return false;
            }

            saldoB -= cantidad;
            saldoA += cantidad;
        }

        aceptadas++;
        return true;
    }

    // Devuelve una copia de los datos de forma sincronizada.
    // Posiciones: saldo A, saldo B, aceptadas y rechazadas.
    public synchronized int[] obtenerEstado() {
        return new int[] {
            saldoA, saldoB, aceptadas, rechazadas
        };
    }
}
