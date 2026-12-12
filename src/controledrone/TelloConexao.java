/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controledrone;

import java.net.*;

// TelloConexao - Fala com o drone Tello real via Wi-Fi / UDP
// IP do Tello: 192.168.10.1 | Porta: 8889
public class TelloConexao {
    private DatagramSocket socket;
    private InetAddress ipTello;
    private int porta = 8889;
    private boolean conectado = false;

    // Conecta no Tello - precisa estar conectado no Wi-Fi do Tello antes!
    public String conectar() {
        try {
            socket = new DatagramSocket();
            socket.setSoTimeout(3000); // espera 3 segundos pela resposta
            ipTello = InetAddress.getByName("192.168.10.1");
            String resposta = enviarComando("command"); // entra no modo SDK
            if (resposta.contains("ok")) {
                conectado = true;
                return "Conectado no Tello! Pronto para voar.";
            } else {
                return "Tello respondeu: " + resposta;
            }
        } catch (Exception e) {
            return "ERRO: Conecte no Wi-Fi do Tello primeiro! (" + e.getMessage() + ")";
        }
    }

    // Envia um comando e espera a resposta do Tello
    public String enviarComando(String comando) {
        try {
            byte[] dados = comando.getBytes();
            DatagramPacket pacote = new DatagramPacket(dados, dados.length, ipTello, porta);
            socket.send(pacote);

            // Espera a resposta
            byte[] buffer = new byte[1024];
            DatagramPacket resposta = new DatagramPacket(buffer, buffer.length);
            socket.receive(resposta);
            return new String(resposta.getData(), 0, resposta.getLength()).trim();
        } catch (Exception e) {
            return "error - sem resposta: " + e.getMessage();
        }
    }

    // Comandos traduzidos do seu simulador para o Tello
    public String decolar() { return enviarComando("takeoff"); }
    public String pousar() { return enviarComando("land"); }
    public String subir() { return enviarComando("up 30"); }
    public String descer() { return enviarComando("down 30"); }
    public String frente() { return enviarComando("forward 50"); }
    public String tras() { return enviarComando("back 50"); }
    public String esquerda() { return enviarComando("left 50"); }
    public String direita() { return enviarComando("right 50"); }
    public String girarEsquerda() { return enviarComando("ccw 45"); }
    public String girarDireita() { return enviarComando("cw 45"); }
    public String emergencia() { return enviarComando("emergency"); }

    // Pergunta a bateria real do Tello
    public String bateria() { return enviarComando("battery?"); }

    public boolean isConectado() { return conectado; }

    public void desconectar() {
        if (socket != null) socket.close();
        conectado = false;
    }
}