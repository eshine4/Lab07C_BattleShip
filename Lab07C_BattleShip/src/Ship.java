import java.util.HashSet;
import java.util.Set;

public class Ship {
    private final Set<Point> coords = new HashSet<>();
    private final Set<Point> hits = new HashSet<>();

    public Ship(Set<Point> coords) {
        this.coords.addAll(coords);
    }

    public boolean occupies(int r, int c) {
        return coords.contains(new Point(r, c));
    }

    public boolean hit(int r, int c) {
        Point p = new Point(r, c);
        if (coords.contains(p)) {
            hits.add(p);
            return true;
        }
        return false;
    }

    public boolean isSunk() {
        return hits.size() == coords.size();
    }

    public int size() {
        return coords.size();
    }

    public static class Point {
        public final int r, c;
        public Point(int r, int c) { this.r = r; this.c = c; }
        @Override public boolean equals(Object o) {
            if (!(o instanceof Point)) return false;
            Point p = (Point) o;
            return p.r == r && p.c == c;
        }
        @Override public int hashCode() { return r * 31 + c; }
    }
}
