/*
 * Playing around with the JavaDoc
 * I had a bit of fun with this
 */

import java.util.HashMap;

/**
 * A maze manages the its grid (Ex: {@code Maze.grid})
 * 
 * A grid is a 2D array made up of blocks called Tiles. 
 * The outer array index is the y, the inner array index is the x.  
 * For example, a Tile located x=2, y=5 can be found by doing {@code [maze_obj].grid[5][2]}.  
 * The higher the y value, the farther down the Tile is.  
 * 
 * Tiles hold properties.  
 * The primary property is if its solid or not.  
 * Solid means that it cannot be moved through.  
 * Tiles will have different textures depending if they're solid or not.  
 * 
 * Tile class is encapsulated in the Maze class.  
 * Tiles are automatically created and managed by a Maze instance.  
 * 
 * Example Code:
 * 
 * <pre>
 * {@code
 * // Make a 10x10 maze with a character width of 3
 * Maze maze = new Maze(10, 10, 3);
 * 
 * // Randomly make 25% of the maze solid
 * maze.randomize(25);           
 *      
 * // Print text version of maze
 * System.out.println( maze.toString() );
 * 
 * // See if tile at x=8, y=4 is solid
 * System.out.println( maze.grid[4][8].isSolid() );
 * 
 * }
 * </pre>
 * 
 * Dependencies: TextureSet.java
 * 
 * @author Elvie Box
 * @version 1.0
 * @since 2025-10-16
 */
public class Maze { 

    // CONFIG
    private final String DEFAULT_TILE_TYPE = "air";
    private final int text_stretch;
    private final HashMap<String, Character> text_texture_set = TextureSet.get_type_text_textures();


    // Assignments
    // accessible outside of class
    public final Tile[][] grid;
    public final int width; 
    public final int height;



    /**
     * Creates a grid of Tiles (Tile class is encapsulated in the Maze class)
     * @param width of the grid
     * @param height of the grid
     * @param text_stretch How wide each tile should be in the text grid. Wider means more characters can be displayed per tile. 
     * @throws IllegalArgumentException
     */
    public Maze(int width, int height, int text_stretch) {
        // Validate height and width
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("Maze's height and width need to be 1 or higher");
        }

        // Validate text_stretch
        if (text_stretch < 1) {
            throw new IllegalArgumentException("Text stretch must be 1 or greater");
        }

        // Assign Variables
        this.width = width;
        this.height = height;
        this.text_stretch = text_stretch;
        this.grid = new Tile[height][width];

        // Fill grid with new Tiles
        for (Tile[] row : this.grid) {
            for (int i=0; i < row.length; i++) {
                row[i] = new Tile(DEFAULT_TILE_TYPE);
            }
        }

    }



    /**
     * Creates a grid of Tiles (Tile class is encapsulated in the Maze class)
     * 
     * Sets text stretch to 2 by default
     * @param width of the grid
     * @param height of the grid
     * @throws IllegalArgumentException
     */
    public Maze(int width, int height) {                // Overload
        this(width, height, 2);
    }



    /**
     * Randomly set tiles in the maze to solid
     * @param density What percent of the Maze should be solid (0 = 0%, 100 = 100%)
     * @throws IllegalArgumentException
     */
    public void randomize(int density) {
        // Validate Inputs
        if (density < 0 || density > 100) {
            throw new IllegalArgumentException("Density needs to be between 0 and 100 (inclusive)");
        }

        // Find the number of tiles to change
        int to_change = ((this.height * this.width) * density) / 100;     // keeps it as an int

        // Method 1 if density is majority not solid
        if (density < 50) {
            // Go until there's nothing left to change
            while (to_change != 0) {
                // Choose Random Tile
                int x_coor = (int)(Math.random() * this.width);
                int y_coor = (int)(Math.random() * this.height);
                Tile tile = this.grid[y_coor][x_coor];
                // Only change if the tile is not yet a wall
                if (! tile.type().equals("wall")) {
                    tile.setType("wall");
                    to_change--;
                }
            }
        }
        // Method 2 if density is majority solid
        else {
            to_change = (this.height * this.width) - to_change;         // flip the to_change cause filling in the empty instead of solids
            // Change all Tiles to solid
            for (Tile[] row : this.grid) {
                for (Tile tile : row) {
                    tile.setType("wall");
                }
            }
            // Go until there's nothing left to change
            while (to_change != 0) {
                // Choose Random Tile
                int x_coor = (int)(Math.random() * this.width);
                int y_coor = (int)(Math.random() * this.height);
                Tile tile = this.grid[y_coor][x_coor];
                // Only change if its a wall
                if (tile.type().equals("wall")) {
                    tile.setType("air");
                    to_change--;
                }
            }
        }

        /* 
           Why 2 Methods???????????
           If density=100% and loop is on the last remaining non-solid tile, Method 1 will continue to guess over and over which one is not yet solid
           Method 2 cuts it down so the max number of guessing is 50%
           This means that there will never be a higher than 50% chance of hitting an already swapped tile
        */
    }



    public Character tile_text_texture(Tile tile) {
        return this.text_texture_set.get(tile.type());
    }



    /***
     * Returns the text stretch of the maze. Text stretch is how wide each cell should be
     * @return int text stretch
     */
    public int get_text_stretch() {
        return this.text_stretch;
    }



    /***
     * Gets the tile of a specified coordinate.
     * @param x x coordinate of the tile
     * @param y y coordinate of the tile
     * @return Tile object or null if out of bounds or doesn't exist  
     * 
     * See
     */
    public Tile getTile(int x, int y) {
        // Check if out of bounds
        if (x < 0 || y < 0) {
            return null;
        }
        else if (x > this.width-1 || y > this.height-1) {
            return null;
        }
        else {
            return this.grid[y][x];
        }

    }



    /**
     * Creates a string of a character c repeating
     * Used to widen the maze text output
     * 
     * @param c Character to repeat
     * @param stretch How many of that character c to put in a string
     * @return String of repeating character
     */
    private static String repeatChar(char c, int repeat) {
        char[] repeatArr = new char[repeat];
        for (int i=0; i < repeat; i++) {    // makes each item in the array that char
            repeatArr[i] = c;
        }
        return new String(repeatArr);       // return string version of the array
    }



    /**
     * Output the text version of the maze. 
     * Good for console output
     * Uses each TextureSet.java for textures
     * 
     * @return Maze represented as a string of each tile's character texture
     */
    @Override
    public String toString() {

        // Find Maze text's size
        // [ (width + border) * horizontal stretch + newlines] * (height + border)
        int text_size = ((this.width + 2) * this.text_stretch + this.height) * (this.height + 2);

        // Start Maze's text
        StringBuilder text = new StringBuilder(text_size); 
        
        // getting texture from an instance cause the "texture_set" is not implemented yet
        char border_char = text_texture_set.get("wall");
        String border_str = repeatChar(border_char, this.text_stretch);

        // Add Top Border        
        for (int i=0; i < this.width + 2; i++) {        // +2 for border sides
            text.append(border_str);
        }
        text.append('\n');

        // Add Main Body
        for (Tile[] row : this.grid) {
            text.append(border_str);                    // add left border
            for (Tile tile : row) {
                String stretched_char = repeatChar(this.tile_text_texture(tile), this.text_stretch);
                text.append(stretched_char);            // add tile texture
            } 
            text.append(border_str);                    // add right border
            text.append('\n');                          // add newline
        }

        // Add Bottom Border
        for (int i=0; i < this.width+2; i++) {          // +2 for border sides
            text.append(border_str);
        }
        //text.append('\n');

        return text.toString();
    }












    /**
     * Tiles are each element in a Map's grid. They hold information or can be used as parents to new tile classes with special attributes. 
     * The Tile class is encapsulated in the Maze class to avoid confusion. 
     * Tiles are exclusively used by the Maze or as a parent. 
     * 
     * Each tile's texture is saved in TextureSet instead of being stored per-tile. 
     * Textures are handled *outside* of the tile class, matching tile type to texture. 
     * 
     * @param type Type of the tile. Ex: "wall", "air". This is used to apply the correct attributes and texture
     */
    public static class Tile {

        // CONFIG
        // would make each type have different properties, but I'd want to use a more complex data structure than an array for that
        // Hardcoding stuff in the updateProperties() method
        private final String[] TILE_TYPES = {"air", "wall"};

        // Assignments
        private String type;
        private boolean isSolid;



        /**
         * Tile Constructor
         * @param isSolid T/F if the object blocks movement (F = can move through)
         */
        public Tile(String type) {
            this.setType(type);
            this.updateProperties();
        }



        /**
         * Updates the properties of an object to match the type
         * @throws IllegalStateException
         */
        public final void updateProperties() {
            if (this.type.equals("air")) {
                this.setSolid(false);
                return;
            }
            if (this.type.equals("wall")) {
                this.setSolid(true);
                return;
            }
            // If the type is not one of the above...
            throw new IllegalStateException("Type is in TILE_TYPES but doesn't have any configuration options in updateProperties()");
        }



        /**
         * Changes the tile's type
         * @param type must be in the list of possible types
         * @throws IllegalArgumentException
         */
        public final void setType(String type) {
            type = type.toLowerCase();
            // Validate type argument
            boolean valid = false;
            for (String a : TILE_TYPES) {
                if (type.equals(a)) {
                    valid = true;
                    break;
                }
            }
            if (!valid) {
                throw new IllegalArgumentException("Tile type must be one of the options in TILE_TYPES");
            }

            this.type = type;
            this.updateProperties();
        }



        /**
         * Change the solidity to the inputted solidity
         * @param solid T/F solid or not (T=Solid, F=Not Solid)
         */
        public void setSolid(boolean solid) {
            this.isSolid = solid;
        }



        /**
         * @return T/F if the object blocks movement (F = can move through)
         */
        public boolean isSolid() {
            return this.isSolid;
        }



        /**
         * See the type of the Tile
         * @return String of the type
         */
        public String type() {
            return this.type;
        }



        /**
         * Returns the texture (for text output) of the tile
         * 
         * @deprecated 
         * While this method has been adapted to remain working, it is heavily discouraged
         * It creates a new instance of the text texture set and references that once before getting rid of it
         * 
         * Suggested to use {@code Map.tile_text_texture(tile)} instead
         * 
         * @return character used as the Tile's "texture" for console output
         */
        @Deprecated
        public char textTexture() {
            HashMap<String, Character> text_texture_set = TextureSet.get_type_text_textures();
            return text_texture_set.get(this.type());
        }



        /**
         * See the possible types a tile can be
         * @return String array of tile options
         */
        public String[] seePossibleTypes() {
            return TILE_TYPES;
        }


    }

}
