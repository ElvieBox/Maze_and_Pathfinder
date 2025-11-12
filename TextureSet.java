
import java.util.HashMap;

/**
 * Holds all the texture mappings
 * Write new lines in here when adding new tile types
 */
public class TextureSet {
    
    /**
     * Creates and returns a hashmap mapping a tile's type to its text texture (what is displayed when printed)
     * @return Hashmap of (String type : Character texture)
     */
    public static HashMap<String, Character> get_type_text_textures() {
        // Create new hashmap of the textures
        HashMap<String, Character> texture_set = new HashMap<>();

        // Assign textures to types
        // https://en.wikipedia.org/wiki/Block_Elements
        texture_set.put("air", '░');
        texture_set.put("wall", '█');
        texture_set.put("start", 'S');
        texture_set.put("target", 'T');

        return texture_set;
    }



    /**
     * Creates and returns a hashmap mapping a tile's value to its text texture (what is displayed when printed).
     * Used for displaying the path. 
     * @return Hashmap of (String type : Character texture)
     */
    public static HashMap<Integer, Character> get_value_text_textures() {
        // Create new hashmap of the textures
        HashMap<Integer, Character> texture_set = new HashMap<>();

        // Assign textures to types
        // https://en.wikipedia.org/wiki/Block_Elements
        texture_set.put(1, '░');
        texture_set.put(0, ' ');
        texture_set.put(-3, '█');
        texture_set.put(-1, 'S');
        texture_set.put(-2, 'T');
        texture_set.put(-4, '+');

        return texture_set;
    }



    /**
     * Creates and returns a hashmap mapping a tile's value to its text texture (what is displayed when printed)
     * @return Hashmap of (Integer value : Character texture)
     */
    public static HashMap<Integer, Character> get_flag_text_textures() {
        // Create new hashmap of the textures
        HashMap<Integer, Character> texture_set = new HashMap<>();

        // Assign textures to types
        // https://en.wikipedia.org/wiki/Block_Elements
        texture_set.put(0, ' ');
        texture_set.put(-1, 'S');
        texture_set.put(-2, 'T');
        texture_set.put(-3, '█');

        return texture_set;
    }

}
