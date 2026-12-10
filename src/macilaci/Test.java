/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

import java.util.List;

/**
 *

 */
public class Test {

    private static int successful = 0;
    private static int total = 0;

    public static void main(String[] args) throws InterruptedException {
        check("Kezdeti játékállapot", testInitialState());
        check("Szabályos lépés", testValidMove());
        check("Akadályra lépés", testObstacle());
        check("Pályahatár átlépése", testBoardBoundary());
        check("Mozgási időkorlát", testMoveCooldown());
        check("Kosár összegyűjtése", testBasketCollection());
        check("Vadőr mozgása", testRangerMove());
        check("Vadőr irányváltása", testRangerTurn());
        check("Játékos észlelése", testRangerDetection());
        check("Életvesztés", testLifeLoss());
        check("Pályaváltás", testLevelChange());
        check("Játék vége", testGameOver());
        check("Szüneteltetés", testPause());
        check("Játék folytatása", testResume());
        check("Generált pályák ellenőrzése", testGeneratedLevels());
        check("Elérhető kosár", testReachableBasket());
        check("Elzárt kosár", testUnreachableBasket());
        check("Áthaladás járőrútvonalon", testSingleDangerCell());
        check("Egymást követő veszélymezők", testConsecutiveDangerCells());
        check("Tartalékpálya", testFallbackLevel());

        System.out.println("Összesen: " + successful + "/" + total
                + " sikeres teszt");
    }

    private static void check(String name, boolean result) {
        total++;

        System.out.println(total + ". teszt: " + name);

        if (result) {
            successful++;
            System.out.println("SIKERES");
        } else {
            System.out.println("SIKERTELEN");
        }

        System.out.println();
    }

    private static boolean testInitialState() {
        GameModel model = new GameModel();
        Board board = model.getBoard();
        Player player = model.getPlayer();

        return model.getLives() == 3
                && model.getScore() == 0
                && !model.isGameOver()
                && player.getRow() == board.getStartRow()
                && player.getCol() == board.getStartCol();
    }

    private static boolean testValidMove() {
        Board board = new Board(10, 12);
        Player player = new Player(9, 0);

        return player.move(board, -1, 0)
                && player.getRow() == 8
                && player.getCol() == 0;
    }

    private static boolean testObstacle() {
        Board board = new Board(10, 12);
        Player player = new Player(9, 0);

        board.setCell(8, 0, Tile.TREE);
        board.setCell(9, 1, Tile.MOUNTAIN);

        return !player.move(board, -1, 0)
                && !player.move(board, 0, 1)
                && player.getRow() == 9
                && player.getCol() == 0;
    }

    private static boolean testBoardBoundary() {
        Board board = new Board(10, 12);
        Player bottomLeft = new Player(9, 0);
        Player topRight = new Player(0, 11);

        return !bottomLeft.move(board, 1, 0)
                && !bottomLeft.move(board, 0, -1)
                && !topRight.move(board, -1, 0)
                && !topRight.move(board, 0, 1)
                && bottomLeft.getRow() == 9
                && bottomLeft.getCol() == 0
                && topRight.getRow() == 0
                && topRight.getCol() == 11;
    }

    private static boolean testMoveCooldown() {
        Board board = new Board(10, 12);
        Player player = new Player(9, 0);

        if (!player.move(board, -1, 0)) {
            return false;
        }

        return !player.move(board, -1, 0)
                && player.getRow() == 8
                && player.getCol() == 0;
    }

    private static GameModel createTestModel() {
        GameModel model = new GameModel();
        Board board = model.getBoard();

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                board.setCell(row, col, Tile.EMPTY);
            }
        }

        for (int col = 1; col <= 5; col++) {
            board.setCell(9, col, Tile.BASKET);
        }

        List<Ranger> rangers = model.getRangers();

        Ranger first = rangers.get(0);
        first.setPosition(8, 0);

        if (first.getColChange() == -1) {
            first.move(board);
        }

        rangers.get(1).setPosition(2, 2);
        rangers.get(2).setPosition(4, 4);

        return model;
    }

    private static boolean testBasketCollection() {
        GameModel model = createTestModel();

        model.movePlayer(0, 1);

        return model.getScore() == 1
                && model.getBoard().getCell(9, 1) == Tile.EMPTY
                && model.getPlayer().getRow() == 9
                && model.getPlayer().getCol() == 1
                && model.getLives() == 3;
    }

    private static boolean testRangerMove() {
        Board board = new Board(10, 12);
        Ranger horizontal = new Ranger(3, 3, 0, 1);
        Ranger vertical = new Ranger(5, 5, -1, 0);

        horizontal.move(board);
        vertical.move(board);

        return horizontal.getRow() == 3
                && horizontal.getCol() == 4
                && vertical.getRow() == 4
                && vertical.getCol() == 5;
    }

    private static boolean testRangerTurn() {
        Board board = new Board(10, 12);
        board.setCell(3, 4, Tile.TREE);

        Ranger first = new Ranger(3, 3, 0, 1);
        Ranger second = new Ranger(0, 5, -1, 0);

        first.move(board);
        second.move(board);

        return first.getRow() == 3
                && first.getCol() == 3
                && first.getRowChange() == 0
                && first.getColChange() == -1
                && second.getRow() == 0
                && second.getCol() == 5
                && second.getRowChange() == 1
                && second.getColChange() == 0;
    }

    private static boolean testRangerDetection() {
        Ranger ranger = new Ranger(3, 3, 0, 1);

        Player same = new Player(3, 3);
        Player front = new Player(3, 4);
        Player behind = new Player(3, 2);
        Player above = new Player(2, 3);
        Player below = new Player(4, 3);
        Player far = new Player(3, 5);

        return ranger.detectsPlayer(same)
                && ranger.detectsPlayer(front)
                && !ranger.detectsPlayer(behind)
                && !ranger.detectsPlayer(above)
                && !ranger.detectsPlayer(below)
                && !ranger.detectsPlayer(far);
    }

    private static boolean testLifeLoss() {
        GameModel model = createTestModel();

        model.movePlayer(-1, 0);

        return model.getLives() == 2
                && !model.isGameOver()
                && model.getPlayer().getRow() == 9
                && model.getPlayer().getCol() == 0
                && model.getScore() == 0;
    }

    private static boolean testLevelChange() throws InterruptedException {
        GameModel model = createTestModel();
        Board oldBoard = model.getBoard();

        model.movePlayer(-1, 0);

        for (int i = 0; i < 5; i++) {
            Thread.sleep(210);
            model.movePlayer(0, 1);
        }

        return model.getBoard() != oldBoard
                && model.getScore() == 5
                && model.getLives() == 2
                && model.getPlayer().getRow() == model.getBoard().getStartRow()
                && model.getPlayer().getCol() == model.getBoard().getStartCol();
    }

    private static boolean testGameOver() throws InterruptedException {
        GameModel model = createTestModel();

        for (int i = 0; i < 3; i++) {
            model.movePlayer(-1, 0);
            Thread.sleep(210);
        }

        Player player = model.getPlayer();
        Ranger ranger = model.getRangers().get(0);

        int playerRow = player.getRow();
        int playerCol = player.getCol();
        int rangerRow = ranger.getRow();
        int rangerCol = ranger.getCol();

        long elapsed = model.getElapsedTime();

        model.movePlayer(0, 1);
        model.moveRangers();

        Thread.sleep(1100);

        return model.getLives() == 0 && model.isGameOver()
                && player.getRow() == playerRow
                && player.getCol() == playerCol
                && ranger.getRow() == rangerRow
                && ranger.getCol() == rangerCol
                && model.getElapsedTime() == elapsed;
    }

    private static boolean testPause() throws InterruptedException {
        GameModel model = createTestModel();

        model.pause();

        long elapsed = model.getElapsedTime();

        model.movePlayer(0, 1);
        model.moveRangers();

        Thread.sleep(1100);

        Player player = model.getPlayer();
        Ranger ranger = model.getRangers().get(0);

        return player.getRow() == 9 && player.getCol() == 0
                && ranger.getRow() == 8 && ranger.getCol() == 0
                && model.getScore() == 0
                && model.getElapsedTime() == elapsed;
    }

    private static boolean testResume() throws InterruptedException {
        GameModel model = createTestModel();
        Ranger ranger = model.getRangers().get(0);

        int expectedRow = ranger.getRow() + ranger.getRowChange();
        int expectedCol = ranger.getCol() + ranger.getColChange();

        model.pause();
        long pausedTime = model.getElapsedTime();

        Thread.sleep(2100);

        model.resume();
        long resumedTime = model.getElapsedTime();

        model.movePlayer(0, 1);
        model.moveRangers();

        Thread.sleep(1100);

        return resumedTime >= pausedTime
                && resumedTime - pausedTime <= 1
                && model.getElapsedTime() > resumedTime
                && model.getScore() == 1
                && ranger.getRow() == expectedRow
                && ranger.getCol() == expectedCol
                && model.getLives() == 3;
    }

    private static boolean testGeneratedLevels() {
        for (int i = 0; i < 100; i++) {
            GameModel model = new GameModel();

            if (!checkLevel(model.getBoard(), model.getRangers())) {
                return false;
            }
        }

        return true;
    }

    private static boolean checkLevel(Board board, List<Ranger> rangers) {
        if (board.getRows() != 10 || board.getCols() != 12
                || board.getStartRow() != 9 || board.getStartCol() != 0
                || board.getCell(9, 0) != Tile.EMPTY
                || rangers.size() != 3) {
            return false;
        }

        int trees = 0;
        int mountains = 0;
        int baskets = 0;

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                switch (board.getCell(row, col)) {
                    case TREE ->
                        trees++;
                    case MOUNTAIN ->
                        mountains++;
                    case BASKET ->
                        baskets++;
                }
            }
        }

        return trees == 12 && mountains == 8 && baskets == 5
                && checkPatrols(board, rangers)
                && new LevelGenerator().areBasketsReachable(board, rangers);
    }

    private static boolean checkPatrols(Board board, List<Ranger> rangers) {
        boolean[][] occupied = new boolean[board.getRows()][board.getCols()];

        for (Ranger ranger : rangers) {
            int dr = ranger.getRowChange();
            int dc = ranger.getColChange();
            int row = ranger.getRow();
            int col = ranger.getCol();

            if (Math.abs(dr) + Math.abs(dc) != 1
                    || !board.isWalkable(row, col)
                    || board.getCell(row, col) != Tile.EMPTY
                    || !board.isWalkable(row + dr, col + dc)) {
                return false;
            }

            while (board.isWalkable(row - dr, col - dc)) {
                row -= dr;
                col -= dc;
            }

            int length = 0;

            while (board.isWalkable(row, col)) {
                if (occupied[row][col]
                        || (row == board.getStartRow()
                        && col == board.getStartCol())) {
                    return false;
                }

                occupied[row][col] = true;
                length++;

                row += dr;
                col += dc;
            }

            if (length < 4) {
                return false;
            }
        }

        return true;
    }

    private static boolean testReachableBasket() {
        Board board = new Board(4, 5);
        board.setCell(0, 4, Tile.BASKET);

        return new LevelGenerator().areBasketsReachable(board, List.of());
    }

    private static boolean testUnreachableBasket() {
        Board board = new Board(4, 5);

        board.setCell(0, 4, Tile.BASKET);
        board.setCell(0, 3, Tile.TREE);
        board.setCell(1, 4, Tile.MOUNTAIN);

        return !new LevelGenerator().areBasketsReachable(board, List.of());
    }

    private static boolean testSingleDangerCell() {
        Board board = new Board(4, 5);
        board.setCell(3, 4, Tile.BASKET);

        Ranger ranger = new Ranger(1, 1, 1, 0);

        return new LevelGenerator().areBasketsReachable(
                board, List.of(ranger));
    }

    private static boolean testConsecutiveDangerCells() {
        Board board = new Board(4, 5);
        board.setCell(3, 4, Tile.BASKET);

        Ranger first = new Ranger(1, 1, 1, 0);
        Ranger second = new Ranger(1, 2, 1, 0);

        return !new LevelGenerator().areBasketsReachable(
                board, List.of(first, second));
    }

    private static boolean testFallbackLevel() {
        LevelGenerator generator = new LevelGenerator();

        return checkLevel(generator.createFallbackBoard(),
                generator.createFallbackRangers());
    }
}
