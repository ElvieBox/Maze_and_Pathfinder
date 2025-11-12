
import java.util.Queue;
import java.util.LinkedList;
import java.util.Stack;
import java.util.HashMap;


/**
 * Dependencies: TextureSet.java
 */
public class PathFinder {

    // DATA VALUE CONFIG
    /* 
    HIGHLY discouraged against changing without adjusting Search functioning
    > Distance Value = positive
    > Flag Value = negative
    > Unexplored = 0
    Flag values are either ignored or have special treatment in the searches
    */  
    private final int UNEXPLORED_DATA_VALUE = 0;       
    private final int START_DATA_VALUE = -1;
    private final int TARGET_DATA_VALUE = -2;
    private final int SOLID_DATA_VALUE = -3;
    private final int PATH_DATA_VALUE = -4;

    // Assignments
    private final Maze maze;
    private TrackingMap tracker;
    private final int[] start_coord = new int[2];
    private final int[] target_coord = new int[2];
    private LinkedList<Integer> path_x;
    private LinkedList<Integer> path_y;
    


    /**
     * ******* Continue writing this
     * Find the best path through a given maze <br>
     * Can use either DFS traversal method or BFS traversal method
     * @param maze 
     */
    public PathFinder(Maze maze) {
        this.maze = maze;
        this.tracker = new TrackingMap(this.maze, this.UNEXPLORED_DATA_VALUE);
        this.path_x = null;
        this.path_y = null;
    }


    /**
     * Resets the tracking map that holds all the distance values and flags. 
     */
    public void clear() {
        this.tracker = new TrackingMap(this.maze, this.UNEXPLORED_DATA_VALUE);
        this.path_x = null;
        this.path_y = null;
    }



    /**
     * Show the internal TrackingMap. 
     * The tracking map keeps track of the distances of tiles from the start. 
     * It also keeps track of flags on specific tiles indicating a start or target. 
     * 
     * Has two settings: numeric (texture = false) and textured (texture = true). 
     * Numeric will represent all the flags as their flag numbers. 
     * Textured will represent all the flags as their texture. 
     * 
     * @return String of the map with textures
     */
    public String showNumMap(boolean texture) {
        if (texture) {
            return this.tracker.toTexturedMap();
        }
        else {
            return this.tracker.toString();
        }
    }



    /**
     * BFS Traversal - Circular Battern
     * @param do_flood_fill Should it visit every tile it can (true) or not (false)
     * @return How many steps away the target is away from the start. Flag -1 = Can't get to target from starting point
     */
    public int DFS(boolean do_flood_fill) {
        // same code as bfs, just swapped queue with stack
        // could have the data structure more general so the code isn't duplicated, but I'm tight on time

        int found = -1;          // -1 = haven't found
        int x;
        int y;
        int distance;

        // X,Y offsets making checking neighbors easier in a loop
        int[][] neighboring_offsets = {
            {0,1}, {1,0}, {0,-1}, {-1,0}
        };
        
        // Create Queue of places to search
        Stack<Integer> stack_x = new Stack<>();
        Stack<Integer> stack_y = new Stack<>();

        // Set the starting current coordinate as the starting point of the maze
        stack_x.add(start_coord[0]);
        stack_y.add(start_coord[1]);
        
        // Temporarily make the value (distance) 0
        this.tracker.setValue(start_coord[0], start_coord[1], 0);

        // Start of main BFS Search
        // Stop when we ran out of spots to check
        while (!stack_x.isEmpty()) {

            // Stop if we found the target and flood fill is not on
            if (found != -1 && !do_flood_fill) {
                break;
            }

            // Current "Pivot" coordinates
            x = stack_x.pop();
            y = stack_y.pop();
            distance = this.tracker.getValue(x, y);

            // Inspect each neighboring Tile, and maybe add to queue
            // Did Iterative instead of For Each cause it kept giving me errors
            for (int i=0; i < neighboring_offsets.length; i++) {

                // Get neighbor
                int neigh_x = x + neighboring_offsets[i][0];
                int neigh_y = y + neighboring_offsets[i][1];
                Maze.Tile neighbor = this.maze.getTile(neigh_x, neigh_y);

                // Out of bounds, nonexistent, etc?
                if (neighbor == null) {continue;}

                // Check Value of Neighbor
                int neigh_val = this.tracker.getValue(neigh_x, neigh_y);
  
                // Is a flag?
                if (neigh_val < 0) {
                    // Target
                    if (neigh_val == this.TARGET_DATA_VALUE) {
                        if (found == -1 || distance + 1 < found) {
                            found = distance + 1;
                        }
                        continue;
                    }
                    // Other Flag Value - Ignore
                    else {
                        continue;
                    }
                }
                
                // Can move through?
                if (neighbor.isSolid()) {
                    this.tracker.setValue(neigh_x, neigh_y, this.SOLID_DATA_VALUE);
                    continue;
                }

                // Faster path OR unexplored?
                else if (distance+1 < neigh_val || neigh_val == this.UNEXPLORED_DATA_VALUE) {
                    // Write new distance
                    this.tracker.setValue(neigh_x, neigh_y, distance + 1);

                    // Add to Queue
                    stack_x.add(neigh_x);
                    stack_y.add(neigh_y);
                }

            }

        }

        // Turn start value back into the flag
        this.tracker.setValue(start_coord[0], start_coord[1], this.START_DATA_VALUE);

        //System.out.println( showPath() );           // debug
        
        if (found != -1) {          // if found
            this.generatePath();
        }

        return found;

    }


    
    /**
     * BFS Traversal
     * Defaults do_flood_fill to false
     * @return How many steps away the target is away from the start. Flag -1 = Can't get to target from starting point
     */
    public int DFS() {
        return DFS(false);
    } 



    /**
     * BFS Traversal - Circular Battern
     * @param do_flood_fill Should it visit every tile it can (true) or not (false)
     * @return How many steps away the target is away from the start. Flag -1 = Can't get to target from starting point
     */
    public int BFS(boolean do_flood_fill) {

        int found = -1;          // -1 = haven't found
        int x;
        int y;
        int distance;

        // X,Y offsets making checking neighbors easier in a loop
        int[][] neighboring_offsets = {
            {0,1}, {1,0}, {0,-1}, {-1,0}
        };
        
        // Create Queue of places to search
        Queue<Integer> queue_x = new LinkedList<>();
        Queue<Integer> queue_y = new LinkedList<>();

        // Set the starting current coordinate as the starting point of the maze
        queue_x.add(start_coord[0]);
        queue_y.add(start_coord[1]);
        
        // Temporarily make the value (distance) 0
        this.tracker.setValue(start_coord[0], start_coord[1], 0);

        // Start of main BFS Search
        // Stop when we ran out of spots to check
        while (!queue_x.isEmpty()) {

            // Stop if we found the target and flood fill is not on
            if (found != -1 && !do_flood_fill) {
                break;
            }

            // Current "Pivot" coordinates
            x = queue_x.remove();
            y = queue_y.remove();
            distance = this.tracker.getValue(x, y);

            // Inspect each neighboring Tile, and maybe add to queue
            // Did Iterative instead of For Each cause it kept giving me errors
            for (int i=0; i < neighboring_offsets.length; i++) {

                // Get neighbor
                int neigh_x = x + neighboring_offsets[i][0];
                int neigh_y = y + neighboring_offsets[i][1];
                Maze.Tile neighbor = this.maze.getTile(neigh_x, neigh_y);

                // Out of bounds, nonexistent, etc?
                if (neighbor == null) {continue;}

                // Check Value of Neighbor
                int neigh_val = this.tracker.getValue(neigh_x, neigh_y);
  
                // Is a flag?
                if (neigh_val < 0) {
                    // Target
                    if (neigh_val == this.TARGET_DATA_VALUE) {
                        if (found == -1 || distance + 1 < found) {
                            found = distance + 1;
                        }
                        continue;
                    }
                    // Other Flag Value - Ignore
                    else {
                        continue;
                    }
                }
                
                // Can move through?
                if (neighbor.isSolid()) {
                    this.tracker.setValue(neigh_x, neigh_y, this.SOLID_DATA_VALUE);
                    continue;
                }

                // Faster path OR unexplored?
                else if (distance+1 < neigh_val || neigh_val == this.UNEXPLORED_DATA_VALUE) {
                    // Write new distance
                    this.tracker.setValue(neigh_x, neigh_y, distance + 1);

                    // Add to Queue
                    queue_x.add(neigh_x);
                    queue_y.add(neigh_y);
                }

            }

        }

        // Turn start value back into the flag
        this.tracker.setValue(start_coord[0], start_coord[1], this.START_DATA_VALUE);

        //System.out.println( showPath() );           // debug
        
        if (found != -1) {          // if found
            this.generatePath();
        }

        return found;

    }


    
    /**
     * BFS Traversal
     * Defaults do_flood_fill to true
     * @return How many steps away the target is away from the start. Flag -1 = Can't get to target from starting point
     */
    public int BFS() {
        return BFS(false);
    } 



    /**
     * Use the tracker map to find the optimal path between the start and target. 
     * Will continually loop if the start and end cannot reach each other. 
     * Make sure to add a if (found) {generatePath()} if planning to run this
     */
    private void generatePath() {
        // I was really tired when making this
        // Could probably be a LOT more optimised

        this.path_x = new LinkedList<>();
        this.path_y = new LinkedList<>();
        int x, y;
        int[] neighbors_x = new int[4];     // north, east, south, west
        int[] neighbors_y = new int[4];
        int min, idx, value;

        // Start from target
        path_x.add(this.target_coord[0]);
        path_y.add(this.target_coord[1]);

        while (true) {

            // Get value of pivot
            x = path_x.getLast();
            y = path_y.getLast();
            int pivot_value = this.tracker.getValue(x, y);

            // Check if you reached the start
            if (pivot_value == this.START_DATA_VALUE) {
                break;
            }

            // Load neighbors
            // Could be better written, but I've been having issues with arrays
            neighbors_x[0] = x; 
            neighbors_y[0] = y + 1; 
            neighbors_x[1] = x + 1; 
            neighbors_y[1] = y; 
            neighbors_x[2] = x; 
            neighbors_y[2] = y - 1; 
            neighbors_x[3] = x - 1; 
            neighbors_y[3] = y; 

            // Find lowest neighboring value
            idx = 0;
            min = Integer.MAX_VALUE;
            for (int i=0; i < 4; i++) {
                value = this.tracker.getValue(neighbors_x[i], neighbors_y[i]);

                // Check for start
                if (value == this.START_DATA_VALUE) {
                    idx = i;
                    break;
                }

                // Exclude other flag values
                if (value <= 0) {
                    continue;
                }

                // Look for lowest
                if (value < min) {
                    min = value;
                    idx = i;
                }
            }

            // Add to path
            path_x.add(neighbors_x[idx]);
            path_y.add(neighbors_y[idx]);

        }

    }



    
    
    // Start and Target Creation
    //---------------------------------------------------------------
    

    /**
     * Set the coordinate as the starting point 
     * Start coordinate's flag is -1
     * @param x of the tile (horizontal coord)
     * @param y of the tile (verticle coord)
     */
    public void setStart(int x, int y) {
        this.tracker.setValue(x, y, this.START_DATA_VALUE);
        this.start_coord[0] = x;
        this.start_coord[1] = y;
    }


    /**
     * Set the coordinate as the target point 
     * Start coordinate's flag is -2
     * @param x of the tile (horizontal coord)
     * @param y of the tile (verticle coord)
     */
    public void setTarget(int x, int y) {
        this.tracker.setValue(x, y, this.TARGET_DATA_VALUE);
        this.target_coord[0] = x;
        this.target_coord[1] = y;
    }


    /**
     * Make a random coordinate the start (flag: -1)
     * @param x of the tile (horizontal coord)
     * @param y of the tile (verticle coord)
     */
    public void createRandomStart() {
        // repeat until found a coordinate to change
        while (true) {                                      
            int x = (int)(Math.random() * this.maze.width); 
            int y = (int)(Math.random() * this.maze.height); 
            // Save only if not already a target
            if (this.tracker.getValue(x, y) != this.TARGET_DATA_VALUE) {
                this.setStart(x, y);
                break;
            } 
        }
    }

    
    /**
     * Make a random coordinate the target (flag: -2)
     * @param x of the tile (horizontal coord)
     * @param y of the tile (verticle coord)
     */
    public void createRandomTarget() {
        // repeat until found a coordinate to change
        while (true) {                                      
            int x = (int)(Math.random() * this.maze.width); 
            int y = (int)(Math.random() * this.maze.height); 
            // Save only if not already a start
            if (this.tracker.getValue(x, y) != this.START_DATA_VALUE) {
                this.setTarget(x, y);
                break;
            }
        }
    }


    /**
     * Get the coordinate of the start tile
     * @return int[] where [0] = x, [1] = y
     */
    public int[] getStart() {
        // return a clone to make sure original isn't edited
        return start_coord.clone(); 
    }


    /**
     * Get the coordinate of the target tile
     * @return int[] where [0] = x, [1] = y
     */
    public int[] getTarget() {
        // return a clone to make sure original isn't edited
        return target_coord.clone(); 
    }


    //---------------------------------------------------------------



    /**
     * Output the text version of the maze and the ideal path through it. 
     * Good for console output
     * Uses each TextureSet.java for textures
     * 
     * @return Maze and Pathfinder represented as a string of each tile's character texture
     */
    public String showPath() {
        // From Maze toString
        // VERY cobbled together

        // Get the textures
        HashMap<Integer, Character> text_texture_set = TextureSet.get_value_text_textures();
        char texture;

        // Retrieve the text stretch from the maze (reusing since already used)
        int text_stretch = this.maze.get_text_stretch();

        // Find Maze text's size
        // [ (width + border) * horizontal stretch + newlines] * (height + border)
        int text_size = ((this.maze.width + 2) * text_stretch + this.maze.height) * (this.maze.height + 2);

        // Start Maze's text
        StringBuilder text = new StringBuilder(text_size); 
        
        // getting texture from an instance cause the "texture_set" is not implemented yet
        char border_char = text_texture_set.get(this.SOLID_DATA_VALUE);
        String border_str = this.tracker.repeatChar(border_char, text_stretch);         // use the tracker's function

        // Add Top Border        
        for (int i=0; i < this.maze.width + 2; i++) {        // +2 for border sides
            text.append(border_str);
        }
        text.append('\n');

        // Add Main Body
        for (int[] row : this.tracker.map) {
            text.append(border_str);                    // add left border
            for (int value : row) {

                // If value is not in the texture set, default to the air texture (1)
                if (text_texture_set.containsKey(value)) {
                    texture = text_texture_set.get(value);
                } else {
                    texture = text_texture_set.get(1);
                }

                // Append
                String stretched_char = this.tracker.repeatChar(texture, text_stretch);
                text.append(stretched_char);            // add tile texture

            } 
            text.append(border_str);                    // add right border
            text.append('\n');                          // add newline
        }

        // Add Bottom Border
        for (int i=0; i < this.maze.width+2; i++) {          // +2 for border sides
            text.append(border_str);
        }
        //text.append('\n');

        // Overwrite Path over StringBuilder
        if (this.path_x != null) {
            int x, y, pos, row_width, end;
            String textblock;
            for (int i = 0; i < this.path_x.size(); i++) {
                x = this.path_x.get(i);
                y = this.path_y.get(i);
                
                // Get coords
                y++;                                      // offset for top border
                row_width = this.maze.width + 2;          // offset for borders
                row_width *= text_stretch;                // stretch
                row_width += 1;                           // newline
                pos = y * row_width;                      // move to row defined by the y value
                pos += (x+1) * text_stretch;              // add x position of that row
                end  = pos + text_stretch;            // find end index

                // Get texture
                texture = text_texture_set.get(this.PATH_DATA_VALUE);
                textblock = this.tracker.repeatChar(texture, text_stretch);

                // Only replace air
                if (text.charAt(pos) == text_texture_set.get(1)) {
                    text.replace(pos, end, textblock);
                }
            }
        }


        return text.toString();
    }








    private class TrackingMap {

        // CONFIG
        private final int CELL_WIDTH = 3;
        private final int OUT_OF_BOUNDS_FLAG = Integer.MAX_VALUE;


        // Assignments
        private final int[][] map;


        /**
         * Acts as an overlay over a Maze object to track distances from a start and target without
         * actually touching the Maze object. 
         * Its data is stored in the map variable which is a 2D integer array containing distances and flags. 
         * Flags are negative numbers and distances are positive numbers. 
         * scope. 
         * 
         * Note: The TrackingMap doesn't initially load up all the walls. 
         * This function would not be hard to implement if it was wanted. 
         * 
         * Dependencies: Maze.java
         * 
         * @param maze The Maze to create an overlay from
         * @param UNEXPLORED_DATA_VALUE Data value that the map is filled with by default (suggest 0)
         */
        public TrackingMap(Maze maze, int UNEXPLORED_DATA_VALUE) {

            // Create Map
            this.map = new int[maze.height][maze.width];

            // Fill Map with empty data values
            for (int y=0; y < maze.height; y++) {
                for (int x=0; x < maze.width; x++) {
                    this.setValue(x, y, UNEXPLORED_DATA_VALUE);
                }
            }   

        }


        /**
         * Set the specific coordinate to a distance or a flag
         * @param x of the coordinate (horizontal)
         * @param y of the coordinate (vertical)
         */
        public final void setValue(int x, int y, int value) {
            this.map[y][x] = value;
        }


        /**
         * Get the distance (or flag) of that coordinate from the start point. 
         * @param x of coordinate (horizontal)
         * @param y of coordinate (vertical)
         * @return Flag Value or Distance from the start <br>
         * - 0 = Unexplored <br>
         * - -1 = Start Point <br>
         * - -2 = Target (End) Point <br>
         * - -3 = Solid (Can't go on)
         * - 2147483647 = Max Integer Limit = Out of bounds
         * - Other = Distance away from start
         */
        public int getValue(int x, int y) {
            // Check boundaries
            if (x < 0 || y < 0) {
                return this.OUT_OF_BOUNDS_FLAG;
            }
            else if (x > this.map[0].length -1 || y > this.map.length - 1) {
                return this.OUT_OF_BOUNDS_FLAG;
            }

            // If the point's value == the empty flag
            return this.map[y][x];
        }



        /**
         * Output the text version of the tracking map. 
         * Good for console output. 
         * @return Shows all the values of each coordinate
         */
        @Override
        public String toString() {

            // Create base string
            StringBuilder text = new StringBuilder(); 

            // For each item on the x and y
            for (int[] row : this.map) {

                // Add row's first border
                text.append('|');

                for (int value : row) {

                    // Format Cell and Add
                    String cell = String.format("%" + this.CELL_WIDTH + "s", value);
                    text.append(cell);

                    // Add cell border
                    text.append("|");

                }

                text.append('\n');
            }

            // remove last newline
            text.setLength(text.length() - 1);

            return text.toString();
        }


        /**
         * Creates a string of a character c repeating
         * Used to widen the maze text output
         * 
         * @param c Character to repeat
         * @param stretch How many of that character c to put in a string
         * @return String of repeating character
         */
        private String repeatChar(char c, int repeat) {
            char[] repeatArr = new char[repeat];
            for (int i=0; i < repeat; i++) {    // makes each item in the array that char
                repeatArr[i] = c;
            }
            return new String(repeatArr);       // return string version of the array
        }


        /**
         * Output the text version of the tracking map. 
         * Good for console output. 
         * Includes textures for flags from TextureSet
         * @return Shows all the values of each coordinate
         */
        public String toTexturedMap() {

            // Create utils
            StringBuilder text = new StringBuilder(); 
            Character texture;
            HashMap<Integer, Character> text_texture_set = TextureSet.get_flag_text_textures();

            // For each item on the x and y
            for (int[] row : this.map) {

                // Add row's first border
                text.append('|');

                for (int value : row) {

                    // Format Cell and Add to String
                    // If flag
                    if (value <= 0) {
                        texture = text_texture_set.get(value);
                        String cell = this.repeatChar(texture, this.CELL_WIDTH);
                        text.append(cell);
                    }
                    // If distance value
                    else {
                        String cell = String.format("%" + this.CELL_WIDTH + "s", value);
                        text.append(cell);
                    }

                    // Add cell border
                    text.append("|");

                }

                text.append('\n');
            }

            // remove last newline
            text.setLength(text.length() - 1);

            return text.toString();
        }


    }
}
