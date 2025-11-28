package crypto;

/**
 * Interface commune pour les chiffreurs (AES, RSA…)
 * Définit les méthodes essentielles pour chiffrer, déchiffrer et gérer la clé.
 */
public interface Chiffreur {
    String chiffrer(String texte);      // Chiffre le texte fourni et retourne le résultat en Base64
    String dechiffrer(String texte);    // Déchiffre le texte fourni et retourne le texte original
    void setKey(byte[] key);            // Définit la clé du chiffreur (pour AES ou RSA)
    byte[] getKey();                    // Récupère la clé utilisée par le chiffreur
}
