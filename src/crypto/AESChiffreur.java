package crypto;

import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import javax.swing.JOptionPane;

/**
 * Implémentation du chiffrement symétrique AES.
 * Utilise une clé de 128 bits pour chiffrer et déchiffrer les données.
 */
public class AESChiffreur implements Chiffreur {
    private SecretKey key; // clé secrète AES

    public AESChiffreur() throws Exception {
        try {
            KeyGenerator generator = KeyGenerator.getInstance("AES");
            generator.init(128);
            this.key = generator.generateKey(); // Génération automatique de la clé
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erreur génération clé AES : " + e.getMessage());
            throw e;
        }
    }

    @Override
    public String chiffrer(String texte) {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            return Base64.getEncoder().encodeToString(cipher.doFinal(texte.getBytes()));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erreur chiffrement AES : " + e.getMessage());
            return null;
        }
    }

    @Override
    public String dechiffrer(String texte) {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] decoded = Base64.getDecoder().decode(texte);
            return new String(cipher.doFinal(decoded));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erreur déchiffrement AES : " + e.getMessage());
            return null;
        }
    }

    @Override
    public void setKey(byte[] keyBytes) {
        this.key = new SecretKeySpec(keyBytes, "AES"); // Définir clé manuellement
    }

    @Override
    public byte[] getKey() {
        return key.getEncoded(); // Retourne la clé en bytes
    }
}
