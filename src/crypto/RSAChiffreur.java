package crypto;

import java.security.*;
import java.security.spec.*;
import javax.crypto.Cipher;
import java.util.Base64;
import javax.swing.JOptionPane;

/**
 * Implémentation du chiffrement asymétrique RSA.
 * Utilise une paire de clés (publique/privée) pour chiffrer et déchiffrer.
 */
public class RSAChiffreur implements Chiffreur {
    private PrivateKey privateKey;
    private PublicKey publicKey;

    public RSAChiffreur() throws Exception {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            KeyPair pair = keyGen.generateKeyPair();
            this.privateKey = pair.getPrivate();
            this.publicKey = pair.getPublic();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erreur génération clés RSA : " + e.getMessage());
            throw e;
        }
    }

    @Override
    public String chiffrer(String texte) {
        try {
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            return Base64.getEncoder().encodeToString(cipher.doFinal(texte.getBytes()));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erreur chiffrement RSA : " + e.getMessage());
            return null;
        }
    }

    @Override
    public String dechiffrer(String texte) {
        try {
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            byte[] decoded = Base64.getDecoder().decode(texte);
            return new String(cipher.doFinal(decoded));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erreur déchiffrement RSA : " + e.getMessage());
            return null;
        }
    }

    @Override
    public void setKey(byte[] keyBytes) {
        try {
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            this.privateKey = kf.generatePrivate(spec);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erreur définition clé RSA : " + e.getMessage());
        }
    }

    @Override
    public byte[] getKey() {
        return privateKey.getEncoded(); // Retourne la clé privée en bytes
    }
}
