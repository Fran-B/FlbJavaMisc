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

import java.awt.geom.Point2D;
import flb.util.Formatting;

/**
 * Extends {@link Point2D} implementations with additional functionality.
 *
 ***************************************************************************
 */
public abstract class Point2d extends Point2D
{
    /**
     * This is an abstract class that cannot be instantiated directly.
     *
     *
     ***********************************************************************
     */
    protected Point2d()
    {
        super();
    } /* Point2d */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public abstract Point2d clone();

    /**
     * Moves this point to a new location.
     *
     * @param dx The signed amount to add to the x-coordinate.
     * @param dy the signed amount to add to the y-coordinate.
     *
     ***********************************************************************
     */
    public void move(double dx, double dy)
    {
        movePoint(this, dx, dy);
    } /* move */

    /**
     * Moves given point to a new location based on coordinate deltas.
     *
     * @param p {@link Point2D} to move.
     * @param dx The signed amount to add to the x-coordinate.
     * @param dy the signed amount to add to the y-coordinate.
     *
     ***********************************************************************
     */
    public static void movePoint(Point2D p, double dx, double dy)
    {
        /*
        System.out.print(
            "  mvPnt=" + pointToStringFixed(p, 4)
            + " by (" + Formatting.formatDbl(dx, 4)
            + ", " + Formatting.formatDbl(dy, 4)
            + ")");
        //*/
        p.setLocation(p.getX() + dx, p.getY() + dy);
        //System.out.println("->" + pointToStringFixed(p, 4));
    } /* move */

    /**
     * Creates a string representation of a given point using
     * {@link java.lang.Double#toString} to represent its coordinates.
     *
     * The format of the returned string is {@code (x,y)}.
     *
     * <p>This exists because {@link Point2D} does not provide such a
     * method.
     *
     * @param p {@link Point2D} to represent.
     * @return {@link String} representation of the point.
     *
     ***********************************************************************
     */
    public static String pointToString(Point2D p)
    {
        StringBuilder buff = new StringBuilder();

        buff.append("(");
        buff.append(java.lang.Double.toString(p.getX()));
        buff.append(",");
        buff.append(java.lang.Double.toString(p.getY()));
        buff.append(")");

        return buff.toString();
    } /* toStringFixed */

    /**
     * Creates a string representation for a given point using a specified
     * number of decimal places when representing coordinates.
     *
     * The format of the returned string is {@code (x,y)}.
     *
     * @param p {@link Point2D} to represent.
     * @param places Number of decimal places to show.
     * @return {@link String} representation of the point.
     *
     ***********************************************************************
     */
    public static String pointToStringFixed(Point2D p, int places)
    {
        StringBuilder buff = new StringBuilder();

        buff.append("(");
        buff.append(Formatting.formatDbl(p.getX(), places));
        buff.append(",");
        buff.append(Formatting.formatDbl(p.getY(), places));
        buff.append(")");

        return buff.toString();
    } /* pointToStringFixed */

    /**
     * Creates a string representation of this point using
     * {@link java.lang.Double#toString} to represent its coordinates.
     *
     * The format of the returned string is {@code (x,y)}.
     *
     * @return {@link String} representation of the point.
     *
     * @see pointToString
     *
     ***********************************************************************
     */
    public String toString()
    {
        return pointToString(this);
    } /* toString */

    /**
     * Creates a string representation of this point using a specified
     * number of decimal places when representing coordinates.
     *
     * The format of the returned string is {@code (x,y)}.
     *
     * @param places Number of decimal places to show.
     * @return {@link String} representation of the point.
     *
     ***********************************************************************
     */
    public String toStringFixed(int places)
    {
        return pointToStringFixed(this, places);
    } /* toStringFixed */

    /**
     * This Double class defines a point specified in double precision.
     *
     * It is independent of {@link Point2D.Double} but is still an instance
     * of {@link Point2D} since it is an instance of {@link Point2d}.
     *
     ***********************************************************************
     */
    public static class Double extends Point2d
    {
        private double mX = 0.0;
        private double mY = 0.0;

        /**
         * Default constructor expected to initialize Point2d with
         * cordinates {@code (0, 0)}.
         *
         *******************************************************************
         */
        public Double()
        {
            super();
        } /* Double */

        /**
         * Constructor for class Double with the specified cordinates.
         *
         * @param x The x-coordinate of the new point.
         * @param y the y-coordinate of the new point.
         *
         *******************************************************************
         */
        public Double(double x, double y)
        {
            this();
            this.setLocation(x, y);

        } /* Double */

        /**
         * Copy constructor for class Double with cordinates copied from a
         * given point.
         *
         * @param p {@link Point2D} to copy coordinates for the new point
         *      from.
         *
         *******************************************************************
         */
        public Double(Point2D p)
        {
            this(p.getX(), p.getY());
        } /* Double */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public Point2d.Double clone()
        {
            return new Double(this);
        } /* clone */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public double getX()
        {
            return mX;
        } /* getX */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public double getY()
        {
            return mY;
        } /* getY */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public void setLocation(double x, double y)
        {
            mX = x;
            mY = y;
        } /* setLocation */
    } /* class Double */

    /**
     * This Float class defines a point specified in float precision.
     *
     * It is independent of {@link Point2D.Float} but is still an instance
     * of {@link Point2D} since it is an instance of {@link Point2d}.
     *
     ***********************************************************************
     */
    public static class Float extends Point2d
    {
        private float mX = (float)0.0;
        private float mY = (float)0.0;

        /**
         * Default constructor expected to initialize Point2d with
         * cordinates {@code (0, 0)}.
         *
         *******************************************************************
         */
        public Float()
        {
            super();
        } /* Float */

        /**
         * Constructor for class Float with the specified cordinates.
         *
         * @param x The x-coordinate of the new point.
         * @param y the y-coordinate of the new point.
         *
         *******************************************************************
         */
        public Float(float x, float y)
        {
            this();
            this.setLocation(x, y);

        } /* Float */

        /**
         * Copy constructor for class Float with cordinates copied from a
         * given point.
         *
         * @param p {@link Point2D} to copy coordinates for the new point
         *      from.
         *
         *******************************************************************
         */
        public Float(Point2D p)
        {
            this((float)p.getX(), (float)p.getY());
        } /* Float */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public Point2d.Float clone()
        {
            return new Float(this);
        } /* clone */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public double getX()
        {
            return mX;
        } /* getX */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public double getY()
        {
            return mY;
        } /* getY */

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public void setLocation(double x, double y)
        {
            this.setLocation((float)x, (float)y);
        } /* setLocation */

        /**
         * Sets the location of this Point2D to the specified float
         * coordinates.
         *
         * @param x The new x-coordinate of this point.
         * @param y the new y-coordinate of this point.
         *
         *******************************************************************
         */
        public void setLocation(float x, float y)
        {
            mX = x;
            mY = y;
        } /* setLocation */
    } /* class Float */
}
