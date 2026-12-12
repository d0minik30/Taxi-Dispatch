package model;

/**
 * A point on the city grid. Coordinates go from 0 to MAX_COORDINATE.
 */
public class Location {
    public static final int MAX_COORDINATE = 20;

    private final int x;
    private final int y;

    /**
     * @throws IllegalArgumentException if x or y is outside the grid
     */
    public Location(int x, int y) {
        if (x < 0 || x > MAX_COORDINATE || y < 0 || y > MAX_COORDINATE) {
            throw new IllegalArgumentException(
                    "Coordinates must be between 0 and " + MAX_COORDINATE + ": (" + x + "," + y + ")");
        }
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /**
     * Manhattan distance: taxis drive along city blocks, no diagonals.
     */
    public int distanceTo(Location other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Location)) {
            return false;
        }
        Location other = (Location) obj;
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        return 31 * x + y;
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}