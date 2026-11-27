import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.Set;

public class ClienteMetricasUDP {

    private static final String HOST_SERVIDOR = "127.0.0.1";
    private static final int PUERTO_SERVIDOR = 7070;
    private static final int TIMEOUT_MS = 3000;
    private static final int TAMANO_BUFFER = 1024;
    private static final Set<String> COMANDOS_VALIDOS = Set.of("TIME", "RAM", "PING");

    public static void main(String[] args) {
        System.out.println("Cliente UDP de métricas. Servidor: " + HOST_SERVIDOR + ":" + PUERTO_SERVIDOR);
        System.out.println("Comandos: TIME, RAM, PING, SALIR");

        try (DatagramSocket socket = new DatagramSocket();
             Scanner scanner = new Scanner(System.in)) {

            socket.setSoTimeout(TIMEOUT_MS);
            InetAddress direccionServidor = InetAddress.getByName(HOST_SERVIDOR);

            while (true) {
                System.out.print("Comando> ");
                String entrada = scanner.nextLine().trim();

                if (entrada.isEmpty()) {
                    continue;
                }

                if (entrada.equalsIgnoreCase("SALIR")) {
                    break;
                }

                // Opcional: descomenta estas 4 líneas si quieres bloquear en el cliente los comandos no admitidos
                // if (!COMANDOS_VALIDOS.contains(entrada.toUpperCase())) {
                //     System.out.println("Comando no válido. Use: TIME, RAM, PING o SALIR.");
                //     continue;
                // }

                byte[] datosEnvio = entrada.getBytes(StandardCharsets.UTF_8);
                DatagramPacket paqueteEnvio = new DatagramPacket(
                        datosEnvio,
                        datosEnvio.length,
                        direccionServidor,
                        PUERTO_SERVIDOR
                );

                socket.send(paqueteEnvio);

                byte[] bufferRecepcion = new byte[TAMANO_BUFFER];
                DatagramPacket paqueteRespuesta = new DatagramPacket(bufferRecepcion, bufferRecepcion.length);

                try {
                    socket.receive(paqueteRespuesta);
                    String respuesta = new String(
                            paqueteRespuesta.getData(),
                            0,
                            paqueteRespuesta.getLength(),
                            StandardCharsets.UTF_8
                    );
                    System.out.println("Respuesta: " + respuesta);
                } catch (SocketTimeoutException e) {
                    System.out.println("Error: Paquete UDP perdido o servidor inalcanzable");
                }
            }
        } catch (IOException e) {
            System.err.println("Error de comunicación UDP en el cliente: " + e.getMessage());
        }
    }
}