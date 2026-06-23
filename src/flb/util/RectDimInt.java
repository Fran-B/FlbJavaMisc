/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250219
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
 *
 ***************************************************************************
 */
package flb.util;

import java.awt.Dimension;

/**
 * Object to contain rectangular dimensions using integers.
 * <p>
 *
 * Although there exists java.awt.Dimension, that extends
 * java.awt.geom.Dimension2D, they untimately define sizes using
 * floating-point values.  This rectangular dimension exists to define
 * rectangles using only integers to avoid the use of floating-point
 * math where it does make any sense.  This is most useful when
 * defining a rectangle in terms of either characters or pixels when
 * laying out documents.
 *
 * </p><p>
 *
 * Normally dimensions are defined using positive integers.  However, this
 * class poses no restrictions on the dimension values.  It is up to the
 * using logic to deal with validating the dimensions.
 *
 * </p><p>
 *
 * This object also provides methods for converting to/from
 * java.awt.Dimension instances to help allow for interoperability.
 *
 * </p>
 ***************************************************************************
 */
public class RectDimInt implements Cloneable
{
    private int mWidth;
    private int mHeight;

    /**
     * Default constructor for class RectDimInt
     *
     * Defines a rectangle with zero width and height.
     *
     ***********************************************************************
     */
    public RectDimInt()
    {
        this(0, 0);
    } /* RectDimInt */

    /**
     * Constructor for class RectDimInt using individual values.
     *
     * Defines a rectangle with a given set of dimensions.
     *
     * @param width Width of the rectangle.
     * @param height Height of the rectangle.
     *
     ***********************************************************************
     */
    public RectDimInt(int width, int height)
    {
        mWidth = width;
        mHeight = height;
    } /* RectDimInt */

    /**
     * Copy constructor for class RectDimInt
     *
     * Defines a rectangle with the same dimensions as another.
     *
     * @param rectDim RecDimInt to copy dimensions from.
     *
     ***********************************************************************
     */
    public RectDimInt(RectDimInt rectDim)
    {
        this(rectDim.mWidth, rectDim.mHeight);
    } /* RectDimInt */

    /**
     * Constructor for class RectDimInt that copies from java.awt.Dimension
     *
     * Defines a rectangle with the same dimensions as those provided.
     *
     * @param dimension Dimension to copy dimensions from.
     *
     ***********************************************************************
     */
    public RectDimInt(Dimension dimension)
    {
        this((int)(dimension.getWidth()), (int)(dimension.getHeight()));
    } /* RectDimInt */

    /**
     * Creates a new instance of this class with the same member values.
     *
     * @return RecDimInt instance, as an Object, with the same
     *      dimensions as this one.
     *
     ***********************************************************************
     */
    public Object clone()
    {
        return new RectDimInt(this);
    } /* clone */

    /**
     * Determines if this rectangle has the same dimensions of another.
     *
     * @param other RectDimInt instance to compare to.
     *
     * @return True if the dimenstions of this instance equal those of
     *      the other, false otherwise.
     *
     ***********************************************************************
     */
    public boolean equals(RectDimInt other)
    {
        return ((mWidth == other.mWidth) && (mHeight == other.mHeight));
    }

    /**
     * Gets the Width of this instance.
     *
     * @return The Width of this instance.
     *
     ***********************************************************************
     */
    public int getWidth()
    {
        return mWidth;
    } /* getWidth */

    /**
     * Gets the Height of this instance.
     *
     * @return The Height of this instance.
     *
     ***********************************************************************
     */
    public int getHeight()
    {
        return mHeight;
    } /* getHeight */

    /**
     * Gets the Area defined by the dimensions of this instance.
     *
     * @return The (Width * Height) of this instance.
     *
     ***********************************************************************
     */
    public int getArea()
    {
        return (mWidth * mHeight);
    } /* getArea */

    /**
     * Sets the Width of this instance.
     *
     * @param val The Width value to set for this instance.
     *
     ***********************************************************************
     */
    public void setWidth(int val)
    {
        mWidth = val;
    } /* setWidth */

    /**
     * Sets the Height of this instance.
     *
     * @param val The Height value to set for this instance.
     *
     ***********************************************************************
     */
    public void setHeight(int val)
    {
        mHeight = val;
    } /* setHeight */

    /**
     * Sets the size of this instance in terms of another instance.
     *
     * @param val The dimension value to set for this instance.
     *
     ***********************************************************************
     */
    public void setSize(RectDimInt val)
    {
        mWidth = val.getWidth();
        mHeight = val.getHeight();
    } /* setSize */

    /**
     * Sets the size of this instance in terms of a java.awt.Dimension
     *
     * @param val The dimension value to set for this instance.
     *
     ***********************************************************************
     */
    public void setSize(Dimension val)
    {
        mWidth = (int)val.getWidth();
        mHeight = (int)val.getHeight();
    } /* setSize */

    /**
     * Sets the dimensions of this instance to new values.
     *
     * @param width New width for the rectangle.
     * @param height New height for the rectangle.
     *
     ***********************************************************************
     */
    public void setSize(int width, int height)
    {
        mWidth = width;
        mHeight = height;
    } /* setSize */

    /**
     * Gets a string representation of this instance.
     *
     * This takes the form "(width, height)"
     *
     * @return String representation of the width and height fields.
     *
     ***********************************************************************
     */
    public String toString()
    {
        StringBuilder result = new StringBuilder();

        result.append("(");
        result.append(Integer.toString(mWidth));
        result.append(", ");
        result.append(Integer.toString(mHeight));
        result.append(")");

        return result.toString();

    } /* setSize */
}
