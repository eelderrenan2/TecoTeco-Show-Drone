package controledrone;

// Classe Drone - representa o drone virtual
// Guarda o estado atual: bateria, altura, posicao e se esta voando
public class Drone {
    private int bateria = 100; // 0 a 100%
    private int altura = 0; // em cm
    private int posX = 0; // posicao horizontal
    private int posY = 0; // posicao vertical no mapa
    private boolean voando = false;
    private boolean ligado = false;

    // Liga o drone - precisa ligar antes de decolar
    public void ligar() {
        ligado = true;
    }

    // Decola: so funciona se estiver ligado, com bateria e no chao
    public String decolar() {
        if (!ligado) return "Ligue o drone primeiro!";
        if (bateria < 20) return "Bateria fraca! Carregue antes de voar.";
        if (voando) return "Ja esta voando!";
        voando = true;
        altura = 50;
        gastarBateria(2);
        return "Decolando... Altura: " + altura + "cm";
    }

    // Pousa o drone e zera a altura
    public String pousar() {
        if (!voando) return "Drone ja esta no chao.";
        voando = false;
        altura = 0;
        gastarBateria(1);
        return "Pousando com seguranca.";
    }

    // Sobe 20cm por vez, limite maximo 300cm
    public String subir() {
        if (!voando) return "Decole primeiro!";
        if (altura >= 300) return "Altura maxima atingida!";
        altura += 20;
        gastarBateria(1);
        return "Subindo... Altura: " + altura + "cm";
    }

    public String descer() {
        if (!voando) return "Decole primeiro!";
        altura -= 20;
        if (altura <= 0) { altura = 0; voando = false; return "Drone pousou."; }
        gastarBateria(1);
        return "Descendo... Altura: " + altura + "cm";
    }

    // Movimentos no plano - cada um move 20 unidades no mapa === AQUI FOI BEM COMPLICADO ENTENDER
    public String frente() { return mover(0, -20, "Indo para frente"); }
    public String tras() { return mover(0, 20, "Indo para tras"); }
    public String esquerda() { return mover(-20, 0, "Indo para esquerda"); }
    public String direita() { return mover(20, 0, "Indo para direita"); }

    private String mover(int dx, int dy, String msg) {
        if (!voando) return "Decole primeiro!";
        posX += dx; posY += dy;
        gastarBateria(1);
        return msg + " | Pos: (" + posX + "," + posY + ")";
    }

    public String girarEsquerda() { if(!voando) return "Decole primeiro!"; gastarBateria(1); return "Girando para esquerda..."; }
    public String girarDireita() { if(!voando) return "Decole primeiro!"; gastarBateria(1); return "Girando para direita..."; }

    // Emergencia: pousa na hora
    public String emergencia() {
        voando = false; altura = 0;
        return "EMERGENCIA! Drone pousado imediatamente.";
    }

    private void gastarBateria(int qtd) {
        bateria -= qtd;
        if (bateria < 0) bateria = 0;
        if (bateria == 0 && voando) { voando = false; altura = 0; }
    }

    public void carregar() { bateria = 100; }

    // Getters - usados pela tela para mostrar os dados
    public int getBateria() { return bateria; }
    public int getAltura() { return altura; }
    public int getPosX() { return posX; }
    public int getPosY() { return posY; }
    public boolean isVoando() { return voando; }
    public boolean isLigado() { return ligado; }
}
