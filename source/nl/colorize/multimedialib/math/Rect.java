//-----------------------------------------------------------------------------
// Colorize MultimediaLib
// Copyright 2009-2027 Colorize
// Apache license (http://www.apache.org/licenses/LICENSE-2.0)
//-----------------------------------------------------------------------------

package nl.colorize.multimedialib.math;

import com.google.common.base.Preconditions;

import java.util.List;

/**
 * Immutable two-dimensional rectangle that is defined by its top-left
 * coordinate, and its width and height relative to that point. Negative X/Y
 * coordinates are allowed, but negative width and height are not allowed.
 */
public record Rect(double x, double y, double width, double height) implements Shape {

    public Rect {
        Preconditions.checkArgument(width >= 0.0, "Negative width");
        Preconditions.checkArgument(height >= 0.0, "Negative height");
    }

    public double getEndX() {
        return x + width;
    }

    public double getEndY() {
        return y + height;
    }

    public double getCenterX() {
        return x + width / 2f;
    }

    public double getCenterY() {
        return y + height / 2f;
    }

    @Override
    public Point2D getCenter() {
        return new Point2D(getCenterX(), getCenterY());
    }

    public Point2D getTopLeft() {
        return new Point2D(x, y);
    }

    public Point2D getBottomRight() {
        return new Point2D(x + width, y + height);
    }

    /**
     * Returns true if the specified point is located within this rectangle.
     */
    @Override
    public boolean contains(Point2D p) {
        return contains(p.x(), p.y());
    }

    /**
     * Returns true if the specified point is located within this rectangle.
     */
    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    /**
     * Returns true if the specified other rectangle is entirely or partially
     * located within this rectangle.
     */
    public boolean contains(Rect other) {
        return other.x >= x &&
            other.x + other.width <= x + width &&
            other.y >= y &&
            other.y + other.height <= y + height;
    }

    /**
     * Returns true if {@code other} is located either entirely or partially
     * within this rectangle.
     */
    public boolean intersects(Rect other) {
        boolean outside = other.x + other.width < x ||
            other.x > x + width ||
            other.y + other.height < y ||
            other.y > y + height;

        return !outside;
    }

    /**
     * Returns a new rectangle that has the same width and height as this
     * rectangle, but moves its X and Y coordinates by the specified delta.
     */
    public Rect add(Point2D delta) {
        return new Rect(x + delta.x(), y + delta.y(), width, height);
    }

    /**
     * Returns a new rectangle that encompasses both this rectangle and the
     * specified other rectangle.
     */
    public Rect combine(Rect other) {
        return fromPoints(
            Math.min(x, other.x),
            Math.min(y, other.y),
            Math.max(getEndX(), other.getEndX()),
            Math.max(getEndY(), other.getEndY())
        );
    }

    @Override
    public Rect getBoundingBox() {
        return this;
    }

    @Override
    public Rect reposition(Point2D offset) {
        return new Rect(x + offset.x(), y + offset.y(), width, height);
    }

    /**
     * Expands this rectangle by the specified amount and returns the
     * resulting new rectangle. The rectangle is expanded around its center.
     * That is, {@code r.getCenter().equals(r.expand(...).getCenter())}.
     * Using a negative value for {@code amount} is possible and will result
     * in a rectangle that is smaller than the original.
     */
    public Rect expand(double amountX, double amountY) {
        return around(getCenter(), width + amountX, height + amountY);
    }

    /**
     * Expands this rectangle by the specified amount and returns the
     * resulting new rectangle. The rectangle is expanded around its center.
     * That is, {@code r.getCenter().equals(r.expand(...).getCenter())}.
     * Using a negative value for {@code amount} is possible and will result
     * in a rectangle that is smaller than the original.
     */
    public Rect expand(double amount) {
        return expand(amount, amount);
    }

    public Polygon toPolygon() {
        return new Polygon(List.of(
            new Point2D(x, y),
            new Point2D(x + width, y),
            new Point2D(x + width, y + height),
            new Point2D(x, y + height)
        ));
    }

    @Override
    public String toString() {
        return String.format("(%d, %d, %d, %d)",
            Math.round(x), Math.round(y), Math.round(width), Math.round(height));
    }

    /**
     * Factory method that creates a rectangle based on two points describing
     * its top-left and bottom-right corners. The points are automatically
     * flipped if necessary, to avoid creating a rectangle with a negative
     * width or height.
     */
    public static Rect fromPoints(Point2D p0, Point2D p1) {
        return fromPoints(p0.x(), p0.y(), p1.x(), p1.y());
    }

    /**
     * Factory method that creates a rectangle based on two points describing
     * its top-left and bottom-right corners. The points are automatically
     * flipped if necessary, to avoid creating a rectangle with a negative
     * width or height.
     */
    public static Rect fromPoints(double x0, double y0, double x1, double y1) {
        double left = Math.min(x0, x1);
        double top = Math.min(y0, y1);
        double width = Math.abs(x1 - x0);
        double height = Math.abs(y1 - y0);
        return new Rect(left, top, width, height);
    }

    /**
     * Returns a rectangle that has X and Y coordinates so that the specified
     * point becomes its center.
     */
    public static Rect around(double x, double y, double width, double height) {
        return around(new Point2D(x, y), width, height);
    }

    /**
     * Returns a rectangle that has X and Y coordinates so that the specified
     * point becomes its center.
     */
    public static Rect around(Point2D center, double width, double height) {
        return new Rect(center.x() - width / 2f, center.y() - height / 2f, width, height);
    }

    /**
     * Returns a rectangle that has the specified width and height, with its
     * X and Y coordinates positioned so that the origin {@code (0, 0)} ends
     * up as the center of the rectangle.
     */
    public static Rect aroundOrigin(double width, double height) {
        return new Rect(-width / 2f, -height / 2f, width, height);
    }
}
