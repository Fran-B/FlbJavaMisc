/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260802
 *
 * Permission is hereby granted, free of charge, to any person obtaining a
 * copy of this software and associated documentation files (the "Software"),
 * to deal in the Software without restriction, including without limitation
 * the rights to use, copy, modify, merge, publish, distribute, sublicense,
 * and/or sell copies of the Software, and to permit persons to whom the
 * Software is furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
 * FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER
 * DEALINGS IN THE SOFTWARE.
 *
 ***************************************************************************
 */
package flb.geometry;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;

import java.util.function.ToDoubleFunction;

/**
 * Extends the {@link Line2D.Double} "line segment" with additional
 * functionality.
 *
 * @see Line2dUnbounded
 *
 ***************************************************************************
 */
public class Line2dDbl extends Line2D.Double
{
    /**
     * Default constructor for class Line2dDbl construct a line with
     * coordinates {@code (0, 0) -> (0, 0)}.
     *
     ***********************************************************************
     */
    public Line2dDbl()
    {
        super();
    } /* Line2dDbl */

    /**
     * Constructor for class Line2dDbl from the specified coordinates.
     *
     * @param x1 The x-coordinate of the start point of the line segment.
     * @param y1 The y-coordinate of the start point of the line segment.
     * @param x2 The x-coordinate of the end point of the line segment.
     * @param y2 The y-coordinate of the end point of the line segment.
     *
     ***********************************************************************
     */
    public Line2dDbl(double x1, double y1, double x2, double y2)
    {
        super(x1, y1, x2, y2);
    } /* Line2dDbl */

    /**
     * Constructor for class Line2dDbl between a given pair of points.
     *
     * @param p1 {@link Point2D} for the start point of the line segment.
     * @param p2 {@link Point2D} for the end point of the line segment.
     *
     ***********************************************************************
     */
    public Line2dDbl(Point2D p1, Point2D p2)
    {
        super(p1, p2);
    } /* Line2dDbl */

    /**
     * Copy constructor for class Line2dDbl from a {@link Line2D}
     *
     * @param line {@link Line2D} to copy from.
     *
     ***********************************************************************
     */
    public Line2dDbl(Line2D line)
    {
        super(new Point2d.Double(line.getP1()), new Point2d.Double(line.getP2()));
    } /* Line2dDbl */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public Line2dDbl clone()
    {
        return new Line2dDbl(this);
    } /* clone */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public String toString()
    {
        return this.toString(4);
    } /* toString */

    /**
     * Creates a string-representatopm of this line.
     *
     * @param places Number of decimal places for line end coordinates.
     * @return {@link String} containing a representation of this line.
     *
     ***********************************************************************
     */
    public String toString(int places)
    {
        return toString(this, places);
    } /* toString */

    /**
     * Creates a string representation for a given line.
     *
     * @param line {@link Line2D} to represent.
     * @param places Number of decimal places for line end coordinates.
     * @return {@link String} containing a representation of the line.
     *
     ***********************************************************************
     */
    public static String toString(Line2D line, int places)
    {
        StringBuilder buff = new StringBuilder();
        buff.append("line{");
        buff.append(Point2d.pointToStringFixed(line.getP1(), places));
        buff.append(",");
        buff.append(Point2d.pointToStringFixed(line.getP2(), places));
        buff.append("}");
        return buff.toString();
    } /* toString */

    /**
     * Calculates the length of this line.
     *
     * @return The length of this line.
     *
     ***********************************************************************
     */
    public double calcLength()
    {
        return calcLineLength(this);
    } /* calcLength */

    /**
     * Calculates the length of a given line.
     *
     * @param line {@link Line2D} to calculate the length of.
     * @return The length of the line.
     *
     ***********************************************************************
     */
    public static double calcLineLength(Line2D line)
    {
        Point2D p1 = line.getP1();
        Point2D p2 = line.getP2();
        double dx = p2.getX() - p1.getX();
        double dy = p2.getY() - p1.getY();

        return Math.sqrt((dx * dx) + (dy * dy));
    } /* calcLineLength */

    /**
     * Determines if a given point is intersected by this line segment.
     *
     * Thus differs from {@link #intersectsPoint} in that the given point
     * must also be between the bounding points of this line.
     *
     * @param p {@link Point2D} to check.
     *
     * @return True if the given point would be intersected by wthis line
     *      when unbounded.
     *
     ***********************************************************************
     */
    public boolean containsPoint(Point2D p)
    {
        boolean result = false;
        if (intersectsPoint(p))
        {
            result = isInRange(p, POINT_X_FUNC) && isInRange(p, POINT_Y_FUNC);
        }
        return result;
    } /* containsPoint */

    /**
     * Determines if this line would intersect a given point when extended
     * beyond its segment bounding points.
     *
     * @param p {@link Point2D} to check.
     *
     * @return True if the given point would be intersected by this line
     *      when unbounded.
     *
     ***********************************************************************
     */
    public boolean intersectsPoint(Point2D p)
    {
        Line2dUnbounded lu = new Line2dUnbounded(this);
        return lu.intersectsPoint(p);
    }

    private static ToDoubleFunction<Point2D> POINT_X_FUNC = (t)->t.getX();
    private static ToDoubleFunction<Point2D> POINT_Y_FUNC = (t)->t.getY();

    /**
     * Determines if a given point in inside the range of bounding points on
     * a single axis.
     *
     * @param p {@link Point2D} to check.
     *
     * @param func {@link ToDoubleFunction} to use for accessing each point's
     *      axis coordinate to check.
     *
     ***********************************************************************
     */
    private boolean isInRange(Point2D p, ToDoubleFunction<Point2D> func)
    {
        double v1 = func.applyAsDouble(getP1());
        double v2 = func.applyAsDouble(getP2());
        double tv = func.applyAsDouble(p);
        double max = Math.max(v1, v2);
        double min = Math.min(v1, v2);

        return ((max >= tv) && (min <= tv));
    } /* isInRange */

    /**
     * Elongates this line by a given amount without moving its center.
     *
     * @param amount Amount the length of this line should change.
     *
     ***********************************************************************
     */
    public void elongate(double amount)
    {
        double delta = amount / 2.0;
        moveEnd(delta, true, true);
        moveEnd(delta, false, true);

    } /* elongate */

    /**
     * Moves the center of this line as defined by a pair of deltas without
     * changing its slope.
     *
     * @param dx Amount to move this line in the X direction.
     * @param dy Amount to move this line in the Y direction.
     *
     ***********************************************************************
     */
    public void move(double dx, double dy)
    {
        moveLine(this, dx, dy);
    } /* move */

    /**
     * Moves the center of a given line as defined by a pair of deltas without
     * changing its slope.
     *
     * @param line {@link Line2D} to move.
     * @param dx Amount to move this line in the X direction.
     * @param dy Amount to move this line in the Y direction.
     *
     ***********************************************************************
     */
    public static void moveLine(Line2D line, double dx, double dy)
    {
        /*
        System.out.println(
            "  mvLine=" + toString(line, 4)
            + " by (" + flb.util.Formatting.formatDbl(dx, 4)
            + ", " + flb.util.Formatting.formatDbl(dy, 4)
            + ")");
        //*/
        Point2d.Double p1 = new Point2d.Double(line.getP1());
        Point2d.Double p2 = new Point2d.Double(line.getP2());
        //Point2d.movePoint(line.getP2(), dx, dy);
        p1.move(dx, dy);
        p2.move(dx, dy);
        line.setLine(p1, p2);
        //System.out.println("  mvLine->" + toString(line, 4));
    } /* moveLine */

    /*
     * Extend line by D equally from center moves each point d=D/2 away from
     * each other.
     *
     * L = line length
     * A = P1
     * B = P2
     *
     * The coordinates of a point P at a distance "d" from A, on the same
     * side as B for d>0 and on the other side if d<0 , can be written as:
     *
     *     P = A + (d/L)(B - A)
     *
     * Where the sum or difference of two points is computed
     * coordinate-wise, as you do with vectors.
     *
     *
     *
     */
    private void moveEnd(double distance, boolean isP1, boolean isOutward)
    {
        Point2D a = isP1 ? getP1() : getP2();
        Point2D b = isP1 ? getP2() : getP1();
        double len = calcLength();
        double ddL = distance / len;

        if (isOutward)
        {
            ddL = -ddL;
        }
        double x = a.getX() + (ddL * (b.getX() - a.getX()));
        double y = a.getY() + (ddL * (b.getY() - a.getY()));

        a.setLocation(x, y);
        if (isP1)
        {
            this.setLine(a, b);
        }
        else
        {
            this.setLine(b, a);
        }
    }
}
