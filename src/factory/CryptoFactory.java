package factory;

import crypto.AESChiffreur;
import crypto.RSAChiffreur;
import crypto.Chiffreur;

/**
 * Factory pour créer dynamiquement un chiffreur selon le type choisi.
 * Permet d’ajouter facilement de nouveaux algorithmes sans modifier l’IHM.
 */
public class CryptoFactory {
    public static Chiffreur getChiffreur(String type) throws Exception {
        if (type.equalsIgnoreCase("AES")) return new AESChiffreur();
        if (type.equalsIgnoreCase("RSA")) return new RSAChiffreur();
        throw new IllegalArgumentException("Algorithme non supporté");
    }
}
