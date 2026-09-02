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
import java.awt.geom.Rectangle2D;

import java.util.function.ToDoubleFunction;

/**
 * Extends the {@link Line2D} "line segment" implementations with additional
 * functionality.
 *
 * @see Line2dUnbounded
 *
 ***************************************************************************
 */
public abstract class Line2d extends Line2D
{
    /**
     * Default constructor for class Line2d construct a line with
     * coordinates {@code (0, 0) -> (0, 0)}.
     *
     ***********************************************************************
     */
    protected Line2d()
    {
        super();
    } /* Line2d */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public abstract Line2d clone();

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public double getX1()
    {
        return getP1().getX();
    } /* getX1 */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public double getY1()
    {
        return getP1().getY();
    } /* getY1 */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public double getX2()
    {
        return getP2().getX();
    } /* getX2 */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public double getY2()
    {
        return getP2().getY();
    } /* getY2 */

    /**
     * Creates a string-representation of this line.
     *
     * The format of the returned string is {@code {p1,p2}}.
     *
     * @return {@link String} containing a representation of this line.
     *
     * @see Point2d#toString
     *
     ***********************************************************************
     */
    @Override
    public String toString()
    {
        StringBuilder buff = new StringBuilder();
        buff.append("{");
        buff.append(Point2d.pointToString(getP1()));
        buff.append(",");
        buff.append(Point2d.pointToString(getP2()));
        buff.append("}");
        return buff.toString();
    } /* toString */

    /**
     * Creates a string-representation of this line using a fixed number of
     * decimal places when specifying the end-points.
     *
     * The format of the returned string is {@code {p1,p2}}.
     *
     * @param places Number of decimal places for line end coordinates.
     * @return {@link String} containing a representation of this line.
     *
     * @see Point2d#toStringFixed
     *
     ***********************************************************************
     */
    public String toString(int places)
    {
        return toString(this, places);
    } /* toString */

    /**
     * Creates a string representation for a given line using a fixed number
     * of decimal places when specifying the end-points.
     *
     * The format of the returned string is {@code {p1,p2}}.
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
        buff.append("{");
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
            + " by (" + flb.util.Formatting.format(dx, 4)
            + ", " + flb.util.Formatting.format(dy, 4)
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

    /**
     * Motion indicators for moving a line in a direction that is
     * perpendicular to itself.
     *
     * When moving a ling perperdicular to itself there are actually only
     * two directions to choose from.  However, conceptually there are four:
     * right, left, up, down.  Those four map directly onto standard
     * coordinate directions of +/- X or Y. This enumeration allows one to
     * specify the movement direction interms of those choices.
     *
     ***********************************************************************
     */
    public static enum MovePerpDir
    {
        /** Moves the line to the right and up/down as necessary */
        PLUS_X(true, true),
        /** Moves the line up and left/right as necessary */
        PLUS_Y(false, true),
        /** Moves the line to the left and up/down as necessary */
        MINUS_X(true, false),
        /** Moves the line down and left/right as necessary */
        MINUS_Y(false, false);

        private final boolean mIsRelativeToX;
        private final boolean mIsPositiveDir;

        MovePerpDir(boolean isRelativeToX, boolean isPositiveDir)
        {
            mIsRelativeToX = isRelativeToX;
            mIsPositiveDir = isPositiveDir;
        }
        /**
         * Determines if motion is relative to the x-axis.
         *
         * @return True if motion is relative to the x-axis;
         *      false when relative to the y-axis.
         *
         *******************************************************************
         */
        public boolean isRelativeToX()
        {
            return mIsRelativeToX;
        } /* isRelativeToX */
        /**
         * Determines if motion is in the positive direction along the axis
         * the motion is relative to.
         *
         * @return True if motion is in the positive direction along the
         *      axis the motion is relative to; false otherwise.
         *
         *******************************************************************
         */
        public boolean isPositiveDir()
        {
            return mIsPositiveDir;
        } /* isPositiveDir */

    } /* enum MovePerpDir */

    /**
     * Moves the center of the line a given distance perpendicular to
     * itself.
     *
     * @param distance Distance to move the line in the perpendicular
     *      direction.
     *
     * @param dir {@link MovePerpDir} identifying which direction to move
     *      the line in.
     *
     ***********************************************************************
     */
    public void moveLinePerpendicular(double distance, MovePerpDir dir)
    {
        DeltaPointInfo dp = new DeltaPointInfo(this);
        double angle = dp.calcAnglePerp();
        double dx = distance * DeltaPointInfo.angleToUnitDeltaX(angle);
        double dy = distance * DeltaPointInfo.angleToUnitDeltaY(angle);

        switch (dir)
        {
        case PLUS_X:
            if (0.0 > dx)
            {
                dx = -dx;
                dy = -dy;
            }
            break;
        case PLUS_Y:
            if (0.0 > dy)
            {
                dx = -dx;
                dy = -dy;
            }
            break;
        case MINUS_X:
            if (0.0 < dx)
            {
                dx = -dx;
                dy = -dy;
            }
            break;
        case MINUS_Y:
            if (0.0 < dy)
            {
                dx = -dx;
                dy = -dy;
            }
            break;
        }
        this.move(dx, dy);

    } /* moveLinePerpendicular */

    /**
     * A line segment specified with double coordinates.
     *
     ***********************************************************************
     */
    public static class Double extends Line2d
    {
        private Point2d.Double mP1 = new Point2d.Double();
        private Point2d.Double mP2 = new Point2d.Double();

        /**
         * Default constructor for class Double constructs a line with
         * coordinates {@code (0, 0) -> (0, 0)}.
         *
         *******************************************************************
         */
        public Double()
        {
            this(0.0, 0.0, 0.0, 0.0);
        } /* Double */

        /**
         * Constructs and initializes a {@link Line2d} from the
         * specified coordinates.
         *
         * @param x1 The x-coordinate of the start point of the line segment.
         * @param y1 The y-coordinate of the start point of the line segment.
         * @param x2 The x-coordinate of the end point of the line segment.
         * @param y2 The y-coordinate of the end point of the line segment.
         *
         *******************************************************************
         */
        public Double(double x1, double y1, double x2, double y2)
        {
            super();
            this.setLine(x1, y1, x2, y2);
        } /* Double */

        /**
         * Constructs and initializes a {@link Line2d} from the specified
         * {@link Point2D} objects.
         *
         * @param p1 {@link Point2D} for the start point of the line segment.
         * @param p2 {@link Point2D} for the end point of the line segment.
         *
         ***********************************************************************
         */
        public Double(Point2D p1, Point2D p2)
        {
            this(p1.getX(), p1.getY(), p2.getX(), p2.getY());
        } /* Double */

        /**
         * Copy constructor for class Double from a {@link Line2D}
         *
         * @param line {@link Line2D} to copy from.
         *
         ***********************************************************************
         */
        public Double(Line2D line)
        {
            this(line.getP1(), line.getP2());
        } /* Double */

        /**
         * {@inheritDoc}
         ***********************************************************************
         */
        @Override
        public Double clone()
        {
            return new Double(this);
        } /* clone */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public Point2d.Double getP1()
        {
            return mP1;
        } /* getX */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public Point2d.Double getP2()
        {
            return mP2;
        } /* getY */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public Rectangle2D.Double getBounds2D()
        {
            return DeltaPointInfo.createBounds2D(this);
        } /* getBounds2D */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public void setLine(double x1, double y1, double x2, double y2)
        {
            mP1 = new Point2d.Double(x1, y1);
            mP2 = new Point2d.Double(x2, y2);
        } /* setLine */

    } /* class Double */

    /**
     * A line segment specified with float coordinates.
     *
     ***********************************************************************
     */
    public static class Float extends Line2d
    {
        private Point2d.Float mP1 = new Point2d.Float();
        private Point2d.Float mP2 = new Point2d.Float();

        /**
         * Default constructor for class Float constructs a line with
         * coordinates {@code (0, 0) -> (0, 0)}.
         *
         *******************************************************************
         */
        public Float()
        {
            this((float)0.0, (float)0.0, (float)0.0, (float)0.0);
        } /* Float */

        /**
         * Constructs and initializes a {@link Line2d} from the
         * specified coordinates.
         *
         * @param x1 The x-coordinate of the start point of the line segment.
         * @param y1 The y-coordinate of the start point of the line segment.
         * @param x2 The x-coordinate of the end point of the line segment.
         * @param y2 The y-coordinate of the end point of the line segment.
         *
         *******************************************************************
         */
        public Float(float x1, float y1, float x2, float y2)
        {
            super();
            this.setLine(x1, y1, x2, y2);
        } /* Float */

        /**
         * Constructs and initializes a {@link Line2d} from the specified
         * {@link Point2D} objects.
         *
         * @param p1 {@link Point2D} for the start point of the line segment.
         * @param p2 {@link Point2D} for the end point of the line segment.
         *
         ***********************************************************************
         */
        public Float(Point2D p1, Point2D p2)
        {
            this((float)p1.getX(), (float)p1.getY(),
                 (float)p2.getX(), (float)p2.getY());
        } /* Float */

        /**
         * Copy constructor for class Float from a {@link Line2D}
         *
         * @param line {@link Line2D} to copy from.
         *
         ***********************************************************************
         */
        public Float(Line2D line)
        {
            this(line.getP1(), line.getP2());
        } /* Float */

        /**
         * {@inheritDoc}
         ***********************************************************************
         */
        @Override
        public Float clone()
        {
            return new Float(this);
        } /* clone */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public Point2d.Float getP1()
        {
            return mP1;
        } /* getX */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public Point2d.Float getP2()
        {
            return mP2;
        } /* getY */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public Rectangle2D.Float getBounds2D()
        {
            return
                DeltaPointInfo.createFloatRect(
                    DeltaPointInfo.createBounds2D(this));
        } /* getBounds2D */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public void setLine(double x1, double y1, double x2, double y2)
        {
            this.setLine((float)x1, (float)y1, (float)x2, (float)y2);
        } /* setLine */

        /**
         * Sets the location of the end points of this Line2D to the
         * specified float coordinates.
         *
         * @param x1 The new x-coordinate of the start point of the line.
         * @param y1 The new y-coordinate of the start point of the line.
         * @param x2 The new x-coordinate of the end point of the line.
         * @param y2 The new y-coordinate of the end point of the line.
         *
         *******************************************************************
         */
        public void setLine(float x1, float y1, float x2, float y2)
        {
            mP1 = new Point2d.Float(x1, y1);
            mP2 = new Point2d.Float(x2, y2);
        } /* setLine */

    } /* class Float */
}
