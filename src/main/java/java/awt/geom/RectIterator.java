package java.awt.geom;

import java.util.NoSuchElementException;

/** Iterates over a snapshot of a rectangle's outline. */
final class RectIterator implements PathIterator {
    private final double x, y, width, height;
    private final AffineTransform transform;
    private int index;

    RectIterator(Rectangle2D rectangle, AffineTransform transform) {
        x = rectangle.getX();
        y = rectangle.getY();
        width = rectangle.getWidth();
        height = rectangle.getHeight();
        this.transform = transform;
        if (width < 0 || height < 0) index = 6;
    }

    public int getWindingRule() {
        return WIND_NON_ZERO;
    }

    public boolean isDone() {
        return index > 5;
    }

    public void next() {
        index++;
    }

    public int currentSegment(float[] coords) {
        if (isDone()) throw new NoSuchElementException("rectangle iterator out of bounds");
        if (index == 5) return SEG_CLOSE;
        coords[0] = (float) (x + (index == 1 || index == 2 ? width : 0));
        coords[1] = (float) (y + (index == 2 || index == 3 ? height : 0));
        if (transform != null) transform.transform(coords, 0, coords, 0, 1);
        return index == 0 ? SEG_MOVETO : SEG_LINETO;
    }

    public int currentSegment(double[] coords) {
        if (isDone()) throw new NoSuchElementException("rectangle iterator out of bounds");
        if (index == 5) return SEG_CLOSE;
        coords[0] = x + (index == 1 || index == 2 ? width : 0);
        coords[1] = y + (index == 2 || index == 3 ? height : 0);
        if (transform != null) transform.transform(coords, 0, coords, 0, 1);
        return index == 0 ? SEG_MOVETO : SEG_LINETO;
    }
}
