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

/**
 * Represents a line that extends to infinity in both directions.
 *
 ***************************************************************************
 */
public class Line2dUnbounded
{
    /**
     * Default tolerance used to determine if a line intersects a point is
     * {@value}
     *
     * <p>This is the smallest value that can be represented by a float
     * value.  Since there is no way to know if a point is using double or
     * float precision, this is the minimum recommended default value.
     */
    public static final double DEFAULT_INTERSECTION_TOLERANCE =
        Float.MIN_NORMAL;
    /**
     * Minimum tolerance that can be used to determine if a line intersects
     * a point is {@value}
     *
     * <p>This is the smallest value that can be represented by a double value.
     */
    public static final double MIN_INTERSECTION_TOLERANCE =
        Double.MIN_NORMAL;

    private double mSlope;
    private double mIntercept;

    /**
     * Constructor for class Line2dUnbounded given slope and y-intercept.
     *
     * @param slope Slope of this line.
     * @param yIntercept Value of point on this line where {@code x=0}.
     *
     ***********************************************************************
     */
    public Line2dUnbounded(double slope, double yIntercept)
    {
        mSlope = slope;
        mIntercept = yIntercept;
    } /* Line2dUnbounded */

    /**
     * Constructor for class Line2dUnbounded given its slope and a point on
     * the line.
     *
     * @param slope Slope of this line.
     * @param p {@link Point2D} that this line must intersect.
     *
     ***********************************************************************
     */
    public Line2dUnbounded(double slope, Point2D p)
    {
        this(slope, calcYIntercept(slope, p));
    } /* Line2dUnbounded */

    /**
     * Constructor for class Line2dUnbounded given two points.
     *
     * @param p1 {@link Point2D} defining the "start" of this line.
     * @param p2 {@link Point2D} defining the "end" of this line.
     *
     ***********************************************************************
     */
    public Line2dUnbounded(Point2D p1, Point2D p2)
    {
        this(calcSlope(p1, p2), p1);
    } /* Line2dUnbounded */

    /**
     * Constructor for class Line2dUnbounded from a {@link Line2D}
     *
     * @param boundedLine {@link Line2D} whose end-points define this line.
     *
     ***********************************************************************
     */
    public Line2dUnbounded(Line2D boundedLine)
    {
        this(boundedLine.getP1(), boundedLine.getP2());
    } /* Line2dUnbounded */

    /**
     * Creates an unbounded line, perpendicular to this line, that
     * intersects a given point.
     *
     * @param p {@link Point2D} to intersect.
     *
     * @return {@link Line2dUnbounded} perpendicular to this line.
     *
     ***********************************************************************
     */
    public Line2dUnbounded createPerpendicular(Point2D p)
    {
        return new Line2dUnbounded(-1.0 / mSlope, p);
    } /* createPerpendicular */

    /**
     * Obtains the y-intercept of this line.
     *
     * @return The y-intercept of this line.
     *
     ***********************************************************************
     */
    public double getIntercept()
    {
        return mIntercept;
    } /* getIntercept */

    /**
     * Determines if this line intersects a given point using the
     *
     * {@code DEFAULT_INTERSECTION_TOLERANCE}.
     *
     * @param p {@link Point2D} to check.
     *
     * @return True if the given point is intersected by this line.
     *
     * @see intersectsPoint(Point2D,double)
     *
     ***********************************************************************
     */
    public boolean intersectsPoint (Point2D p)
    {
        return intersectsPoint(p, DEFAULT_INTERSECTION_TOLERANCE);
    } /* intersectsPoint */

    /**
     * Determines if this line intersects a given point using a specified
     * tolerance.
     *
     * <p>It is important to consider the fact that this compares
     * the difference between
     * a coordinate in the given point and a coordinate
     * calculated to be on this line at the point's other axis coordinate.
     *
     * Since the two values are calculated using different expressions, it
     * is unlikely that they will ever actually be equal.  Therefore, some
     * "tolerance" must be provided to identify the result as "close
     * enough".  The given tolerance value is assumed to be a positive
     * value.  Therefore, providing a negative, non-zero, tolerance value
     * will guarantee false will be returned.  Specifying zero for the
     * tolerance is most likely to also cause false to be returned.
     *
     * @param p {@link Point2D} to check.
     * @param tolerance Tolerence to apply to the comparison; must be
     *      positive to function correctly.
     *
     * @return True if the given point is intersected by this line.
     *
     ***********************************************************************
     */
    public boolean intersectsPoint (Point2D p, double tolerance)
    {
        return (tolerance
                >= Math.abs(p.getY() - ((p.getX() * mSlope) - mIntercept)));
    } /* intersectsPoint */

    /**
     * Obtains the slope of this line.
     *
     * @return The slope of this line.
     *
     ***********************************************************************
     */
    public double getSlope()
    {
        return mSlope;
    } /* getSlope */

    /**
     * Converts a given slope to one that is perpendicular to it.
     *
     * @param slope Slope value to convert.
     * @return Slope value perpendicular to the guven {@code slope} value.
     *
     ***********************************************************************
     */
    public static double convertSlopePerpendicular(double slope)
    {
        return -1.0 / slope;
    } /* convertSlopePerpendicular */

    /**
     * Calculates the slope of a line defined by two points.
     *
     * @param p1 {@link Point2D} defining the "start" of this line.
     * @param p2 {@link Point2D} defining the "end" of this line.
     * @return The slope of the line defined by the given points.
     *
     ***********************************************************************
     */
    public static double calcSlope(Point2D p1, Point2D p2)
    {
        return ((p2.getX() - p1.getX()) / (p2.getY() - p1.getY()));
    } /* calcSlope */

    /**
     * Calculates the y-intercept for a line of given slope that intersects a
     * given point.
     *
     * @param slope Slope of the line whose y-intercept is needed.
     * @param p {@link Point2D} on the line whose y-intercept is needed.
     *
     * @return The y-intercept of a line of given slope that intersects a
     *      given point.
     *
     ***********************************************************************
     */
    public static double calcYIntercept(double slope, Point2D p)
    {
        // if:   Y = mX + b
        // then: b = Y - mX
        return (p.getY() - (p.getX() * slope));
    } /* calcYIntercept */
}
