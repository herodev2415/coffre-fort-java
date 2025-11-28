package ihm;

import crypto.Chiffreur;
import factory.CryptoFactory;
import persistence.JSONStorage;

import javax.swing.*;
import java.awt.*;
import java.util.Base64;
import org.json.JSONObject;
import com.formdev.flatlaf.FlatDarkLaf;

/**
 * Coffre-Fort Numérique : Interface principale
 * Permet de saisir un texte, choisir un algorithme (AES/RSA), chiffrer et déchiffrer
 * Affiche le résultat et sauvegarde les données dans un fichier JSON
 */
public class CoffreFortIHM {

    public static void main(String[] args) {

        // 🔑 Création des chiffreurs AES et RSA via la factory
        final Chiffreur aesChiffreur;
        final Chiffreur rsaChiffreur;

        try {
            aesChiffreur = CryptoFactory.getChiffreur("AES");
            rsaChiffreur = CryptoFactory.getChiffreur("RSA");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, 
                "Erreur lors de la création des chiffreurs : " + e.getMessage());
            return;
        }

        // 🌑 Setup thème sombre FlatLaf
        FlatDarkLaf.setup();

        // 🖥 Création de la fenêtre principale
        JFrame frame = new JFrame("Coffre-Fort Numérique");
        frame.setSize(600, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null); // centre écran
        frame.setLayout(new GridBagLayout()); // pour centrer le panel principal

        // 📦 Panel principal avec ombre et arrondi
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(new Color(45, 45, 45));
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20),
                BorderFactory.createMatteBorder(0,0,0,0, Color.GRAY)
        ));

        // Shadow effect
        mainPanel.setUI(new javax.swing.plaf.basic.BasicPanelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);
                g2.setColor(new Color(0,0,0,50));
                g2.fillRoundRect(5, 5, c.getWidth()-10, c.getHeight()-10, 20, 20);
                g2.dispose();
                super.paint(g, c);
            }
        });

        // 🖊 Grid constraints pour composants
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // 🎨 Composants : labels, zones de texte et boutons
        JLabel algoLabel = new JLabel("Choisir l'algorithme:");
        algoLabel.setForeground(Color.WHITE);
        JComboBox<String> algoBox = new JComboBox<>(new String[]{"AES", "RSA"});

        JLabel texteLabel = new JLabel("Texte:");
        texteLabel.setForeground(Color.WHITE);

        JTextArea inputText = new JTextArea(4, 30);
        inputText.setLineWrap(true);
        inputText.setWrapStyleWord(true);
        inputText.setBackground(new Color(60, 63, 65));
        inputText.setForeground(Color.WHITE);
        inputText.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));

        JTextArea outputText = new JTextArea(4, 30);
        outputText.setLineWrap(true);
        outputText.setWrapStyleWord(true);
        outputText.setBackground(new Color(60, 63, 65));
        outputText.setForeground(Color.WHITE);
        outputText.setEditable(false);
        outputText.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));

        JButton encryptBtn = new JButton("Chiffrer");
        JButton decryptBtn = new JButton("Déchiffrer");

        encryptBtn.setBackground(new Color(75, 110, 175));
        encryptBtn.setForeground(Color.WHITE);
        encryptBtn.setFocusPainted(false);
        encryptBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        decryptBtn.setBackground(new Color(120, 175, 80));
        decryptBtn.setForeground(Color.WHITE);
        decryptBtn.setFocusPainted(false);
        decryptBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        // 🧩 Ajouter les composants au panel
        gbc.gridy = 0; mainPanel.add(algoLabel, gbc);
        gbc.gridy = 1; mainPanel.add(algoBox, gbc);
        gbc.gridy = 2; mainPanel.add(texteLabel, gbc);
        gbc.gridy = 3; mainPanel.add(new JScrollPane(inputText), gbc);
        gbc.gridy = 4; mainPanel.add(encryptBtn, gbc);
        gbc.gridy = 5; mainPanel.add(decryptBtn, gbc);
        gbc.gridy = 6; mainPanel.add(new JScrollPane(outputText), gbc);

        frame.add(mainPanel);
        frame.setVisible(true);

        // 📄 Gestion des sauvegardes JSON
        JSONStorage storage = new JSONStorage("data.json");

        // 🔒 Bouton Chiffrer : récupère texte, chiffre et sauvegarde
        encryptBtn.addActionListener(e -> {
            try {
                String texte = inputText.getText();
                if (texte.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Veuillez écrire un texte avant de chiffrer !");
                    return;
                }

                Chiffreur c = algoBox.getSelectedItem().toString().equals("AES")
                        ? aesChiffreur : rsaChiffreur;

                String texteChiffre = c.chiffrer(texte);
                if (texteChiffre != null) outputText.setText(texteChiffre);

                storage.save(
                        texteChiffre,
                        algoBox.getSelectedItem().toString(),
                        c.getKey()
                );
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(frame, "Erreur lors du chiffrement : " + ex.getMessage());
            }
        });

        // 🔓 Bouton Déchiffrer : récupère texte sauvegardé et déchiffre
        decryptBtn.addActionListener(e -> {
            try {
                JSONObject data = storage.load();
                if (data == null) {
                    JOptionPane.showMessageDialog(frame, "Aucune donnée à déchiffrer !");
                    return;
                }

                Chiffreur c = algoBox.getSelectedItem().toString().equals("AES")
                        ? aesChiffreur : rsaChiffreur;

                String texteChiffre = data.getString("texte_chiffre");

                if (data.has("key")) {
                    byte[] key = Base64.getDecoder().decode(data.getString("key"));
                    c.setKey(key);
                }

                String texteDechiffre = c.dechiffrer(texteChiffre);
                if (texteDechiffre != null) outputText.setText(texteDechiffre);

            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(frame, "Erreur lors du déchiffrement : " + ex.getMessage());
            }
        });
    }
}
