package concesiorario;

import java.util.concurrent.Semaphore;

public class Concesiorario {

    private static final int NUMVEH = 4;
    private static final Semaphore vehiculos = new Semaphore(NUMVEH);
    private static final boolean[] vehiculoOcupado = new boolean[NUMVEH];

    public static void main(String[] args) {
        String[] nombresClientes = {
            "Cliente_1", "Cliente_2", "Cliente_3", "Cliente_4",
            "Cliente_5", "Cliente_6", "Cliente_7", "Cliente_8", "Cliente_9"
        };
        for (String nombre_cliente : nombresClientes) {
            new Thread(new Cliente(nombre_cliente)).start();
        }
    }

    static class Cliente implements Runnable {

        private final String nombre_cliente;

        public Cliente(String nombre) {
            this.nombre_cliente = nombre;
        }

        @Override
        public void run() {
            int vehiculoUsado = -1;
            try {

                vehiculos.acquire();
                synchronized (vehiculoOcupado) {
                    for (int i = 0; i < NUMVEH; i++) {
                        if (!vehiculoOcupado[i]) {
                            vehiculoOcupado[i] = true;
                            vehiculoUsado = i + 1;
                            break;
                        }
                    }
                }

                System.out.println(nombre_cliente + "  probando vehiculo  " + vehiculoUsado);

                Thread.sleep((long) (Math.random() * 2000 + 1000));

                System.out.println(nombre_cliente + " terminó de probar el vehiculo  " + vehiculoUsado);
                synchronized (vehiculoOcupado) {
                    vehiculoOcupado[vehiculoUsado - 1] = false;
                }

                vehiculos.release();

            } catch (InterruptedException e) {
                System.err.println(nombre_cliente + " fue interrumpido durante la prueba.");
            }
        }
    }
}
