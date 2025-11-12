
class Main {
    public static void main(String[] args)
    {

        // Create Maze
        Maze maze = new Maze(10, 10, 3);
        maze.randomize(25);

        // Create Pathfinder
        PathFinder pathFinder = new PathFinder(maze);
        pathFinder.createRandomStart();
        pathFinder.createRandomTarget();

        // DFS
        System.out.println("DFS");
        System.out.println("------");

        pathFinder.DFS(true);
        System.out.println("Original Maze:");
        System.out.println(maze);
        System.out.println("\nInternal Pathfinder:");
        System.out.println(pathFinder.showNumMap(false) );
        System.out.println("\nPath:");
        System.out.println(pathFinder.showPath());
        
        // Regenerate like docta who
        maze.randomize(25);
        pathFinder.clear();
        pathFinder.createRandomStart();
        pathFinder.createRandomTarget();

        // BFS
        System.out.println("\n\nBFS");
        System.out.println("------\n");

        pathFinder.BFS(false);              // turned flood fill off
        System.out.println("Original Maze:");
        System.out.println(maze);
        System.out.println("\nInternal Pathfinder:");
        System.out.println(pathFinder.showNumMap(false) );
        System.out.println("\nPath:");
        System.out.println(pathFinder.showPath());


    }

}

