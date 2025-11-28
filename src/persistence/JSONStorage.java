package persistence;

import org.json.JSONObject;
import java.util.Base64;
import java.nio.file.Files;
import java.nio.file.Paths;

public class JSONStorage {
    private String filePath;

    public JSONStorage(String filePath) {
        this.filePath = filePath;
    }

    // ✔ Version avec 3 paramètres
    public void save(String texteChiffre, String algo, byte[] key) throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("texte_chiffre", texteChiffre);
        obj.put("algo", algo);

        if (key != null) {
            obj.put("key", Base64.getEncoder().encodeToString(key));
        }

        Files.writeString(Paths.get(filePath), obj.toString());
    }

    public JSONObject load() throws Exception {
        if (Files.exists(Paths.get(filePath))) {
            String content = Files.readString(Paths.get(filePath));
            return new JSONObject(content);
        }
        return null;
    }
}
