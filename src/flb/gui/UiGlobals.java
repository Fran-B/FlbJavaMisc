/**
 *
 * Copyright (C) 2023 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20231121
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
package flb.gui;

import java.awt.Dimension;

/**
 * Globals for use by UI components.
 *
 ***************************************************************************
 */
public interface UiGlobals
{
    /** Standard Horizontal component spacing */
    public static final int H_SPACE = 1;
    /** Standard Vertical component spacing */
    public static final int V_SPACE = 1;

    /**
     * Standard dialog component preferred width ({@value}).
     * @see STD_DLG_COMPONENT_PREF_DIM
     */
    public static final int STD_DLG_COMPONENT_PREF_WIDTH = 320;
    /**
     * Standard dialog component preferred height ({@value}).
     * @see STD_DLG_COMPONENT_PREF_DIM
     */
    public static final int STD_DLG_COMPONENT_PREF_HEIGHT = 240;
    /**
     * Standard frame component preferred width ({@value}).
     * @see STD_DLG_COMPONENT_PREF_DIM
     */
    public static final int STD_FRAME_COMPONENT_PREF_WIDTH =
        2 * STD_DLG_COMPONENT_PREF_WIDTH;
    /**
     * Standard frame component preferred height ({@value}).
     * @see STD_DLG_COMPONENT_PREF_DIM
     */
    public static final int STD_FRAME_COMPONENT_PREF_HEIGHT =
        2 * STD_DLG_COMPONENT_PREF_HEIGHT;
    /**
     * Standard dialog component preferred dimension.
     *
     * Large components, like scroll-panes, need to have a preferred
     * dimension set in order to cause them to occupy a reasonable amount of
     * space when they are empty.  This provides a reasonable value to use
     * for that purpose.  A distinction between the size used for a Dialog
     * anf a Frame is made because a Dialog window is generally expected to
     * be smaller than that for a Frame.
     *
     * <p>
     *
     * <b>Note:</b> It is recommended that this instance be cloned when used
     * in order to prevent global modification when a component's preferred
     * dimension is directly manipulated during application execution.
     *
     * </p>
     * @see STD_DLG_COMPONENT_PREF_WIDTH
     * @see STD_DLG_COMPONENT_PREF_HEIGHT
     */
    public static final Dimension STD_DLG_COMPONENT_PREF_DIM =
        new Dimension(
            STD_DLG_COMPONENT_PREF_WIDTH, STD_DLG_COMPONENT_PREF_HEIGHT);
    /**
     * Standard frame component preferred dimension.
     *
     * Large components, like scroll-panes, need to have a preferred
     * dimension set in order to cause them to occupy a reasonable amount of
     * space when they are empty.  This provides a reasonable value to use
     * for that purpose.  A distinction between the size used for a Dialog
     * anf a Frame is made because a Dialog window is generally expected to
     * be smaller than that for a Frame.
     *
     * <p>
     *
     * <b>Note:</b> It is recommended that this instance be cloned when used
     * in order to prevent global modification when a component's preferred
     * dimension is directly manipulated during application execution.
     *
     * </p>
     * @see STD_FRAME_COMPONENT_PREF_WIDTH
     * @see STD_FRAME_COMPONENT_PREF_HEIGHT
     */
    public static final Dimension STD_FRAME_COMPONENT_PREF_DIM =
        new Dimension(
            STD_FRAME_COMPONENT_PREF_WIDTH, STD_FRAME_COMPONENT_PREF_HEIGHT);

    /**
     * Creates a Dimension with the largest of the the member values from a
     * given group of dimensions.
     * 
     * The returned dimension will contain the largest width and largest
     * height of those found in the given dimensions.  A new Dimension
     * instance will be created even if only one dimension is supplied.
     *
     * <br/>When no dimensions are supplied, (0,0) will be returned.
     *
     * @param dims Array of {@link Dimension} instances to check.
     *
     * @return A new {@link Dimension} containing the largest width and
     *      height from the two provided.
     *
     ***********************************************************************
     */
    public static Dimension largestDim(final Dimension... dims)
    {
        int maxH = Integer.MIN_VALUE;
        int maxW = Integer.MIN_VALUE;

        if (0 == dims.length)
        {
            maxH = 0;
            maxW = 0;
        }
        else
        {
            for (Dimension thisDim : dims)
            {
                if (thisDim.height > maxH)
                {
                    maxH = thisDim.height;
                }
                if (thisDim.width > maxW)
                {
                    maxW = thisDim.width;
                }
            } // end for all dims
        }
        return new Dimension(maxW, maxH);
    }

    /**
     * Creates a Dimension with the larger of the the member values from a
     * given pair of dimensions.
     * 
     * The returned dimension will contain the largest width and
     * largest height of those found in the given dimensions.
     *
     * @param dim1 First dimension to check.
     * @param dim2 Second dimension to check.
     * @return A new Dimension containing the largest width and height from
     *      the two provided.
     *
     ***********************************************************************
     * /
    public static Dimension largestDim(
        final Dimension dim1, final Dimension dim2)
    {
        double maxH = 0.0;
        double maxW = 0.0;

        if (dim1.getHeight() > dim2.getHeight())
        {
            maxH = dim1.getHeight();
        }
        else
        {
            maxH = dim2.getHeight();
        }
        if (dim1.getWidth() > dim2.getWidth())
        {
            maxW = dim1.getWidth();
        }
        else
        {
            maxW = dim2.getWidth();
        }
        Dimension result = new Dimension();
        result.setSize(maxW, maxH);
        return result;

    } /* largestDim */
}
