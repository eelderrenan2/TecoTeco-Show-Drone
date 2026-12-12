package controledrone;

// Main - ponto de partida do programa
// Abre a tela de controle
public class Main {
    public static void main(String[] args) {
        // Abre a interface na thread grafica do Java
        javax.swing.SwingUtilities.invokeLater(() -> {
            new TelaControle().setVisible(true);
        });
    }
}
