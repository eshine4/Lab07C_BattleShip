import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Board {
    public static final int SIZE = 10;
    private final CellState[][] grid = new CellState[SIZE][SIZE];
    private final List<Ship> ships = new ArrayList<>();
    private final Random rnd = new Random();

    public Board() {
        reset();
    }

    public void reset() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                grid[r][c] = CellState.BLANK;
        ships.clear();
        placeAllShips(new int[]{5, 4, 3, 3, 2});
    }

    private void placeAllShips(int[] sizes) {
        for (int size : sizes) placeOneShip(size);
    }

    private void placeOneShip(int size) {
        while (true) {
            boolean horiz = rnd.nextBoolean();
            int r = rnd.nextInt(SIZE);
            int c = rnd.nextInt(SIZE);
            if (horiz) c = rnd.nextInt(SIZE - size + 1);
            else r = rnd.nextInt(SIZE - size + 1);
            Set<Ship.Point> candidate = new HashSet<>();
            boolean conflict = false;
            for (int i = 0; i < size; i++) {
                int rr = horiz ? r : r + i;
                int cc = horiz ? c + i : c;
                for (Ship s : ships) {
                    if (s.occupies(rr, cc)) { conflict = true; break; }
                }
                if (conflict) break;
                candidate.add(new Ship.Point(rr, cc));
            }
            if (!conflict) {
                ships.add(new Ship(candidate));
                break;
            }
        }
    }

    public FireResult fireAt(int r, int c) {
        if (grid[r][c] != CellState.BLANK) return new FireResult(FireStatus.ALREADY, null);
        for (Ship s : ships) {
            if (s.occupies(r, c)) {
                s.hit(r, c);
                grid[r][c] = CellState.HIT;
                boolean sunk = s.isSunk();
                boolean allSunk = ships.stream().allMatch(Ship::isSunk);
                return new FireResult(FireStatus.HIT, sunk ? s : null, allSunk);
            }
        }
        grid[r][c] = CellState.MISS;
        return new FireResult(FireStatus.MISS, null);
    }

    public CellState getState(int r, int c) { return grid[r][c]; }

    public enum FireStatus { HIT, MISS, ALREADY }

    public static class FireResult {
        public final FireStatus status;
        public final Ship sunkShip;
        public final boolean allSunk;
        public FireResult(FireStatus status, Ship sunkShip) { this(status, sunkShip, false); }
        public FireResult(FireStatus status, Ship sunkShip, boolean allSunk) {
            this.status = status;
            this.sunkShip = sunkShip;
            this.allSunk = allSunk;
        }
    }
}
