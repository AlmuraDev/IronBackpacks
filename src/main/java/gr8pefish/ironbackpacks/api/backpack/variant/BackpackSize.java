package gr8pefish.ironbackpacks.api.backpack.variant;

import com.google.common.base.Preconditions;

/**
 * The size of a backpack's inventory, in columns and rows.
 */
public record BackpackSize(int columns, int rows) {

    public static final int MAX_COLUMNS = 17;
    public static final int MAX_ROWS = 7;

    public BackpackSize {
        Preconditions.checkArgument(columns >= 1 && columns <= MAX_COLUMNS, "Columns must be between 1 and %s", MAX_COLUMNS);
        Preconditions.checkArgument(rows >= 1 && rows <= MAX_ROWS, "Rows must be between 1 and %s", MAX_ROWS);
    }

    public int totalSize() {
        return columns * rows;
    }

    @Override
    public String toString() {
        return columns + "x" + rows + " => " + totalSize();
    }
}
