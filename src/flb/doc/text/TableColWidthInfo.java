/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250321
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
package flb.doc.text;

/**
 * Table column layout helper class.
 *
 * <p>
 *
 * A table cell can be thought of as containing multiple lines of words.
 * However, many will contain a single word and few are sprcified with more
 * than one line.  The content in table cells within a column is likely to
 * differ among rows.
 *
 * </p><p>
 *
 * This class helps the {@link TableFormatter} determine how to render the
 * content of a table cell by holding the length of the largest word in a
 * column, and the longest line.
 *
 * </p><p>
 *
 * This supports padding within a cell in the form of one space either side
 * of the content.  Allowing this provides a more visually appealing
 * presentation to the user.
 *
 * </p>
 *
 ***************************************************************************
 */
public class TableColWidthInfo
{
    /** Normal padding amount is one space on each side */
    private static final Integer STD_PADDING_COUNT = 2;
    /** Longest content line length */
    private int mContentWidthMax = 1;
    /** Largest word/token length */
    private int mContentWidthMin = 1;
    
    //private int mFormatWidth = 0;
    /** Total Amount of padding to distribute */
    private int mPaddingCount = STD_PADDING_COUNT;
    /** Width requested by user */
    private int mRequestedWidth = 0;
    /** Width selected by table layout logic */
    private int mAssignedWidth = 0;

    /**
     * Default constructor for class TableColWidthInfo
     *
     * Creates a column with width of one with minimal padding.
     *
     ***********************************************************************
     */
    public TableColWidthInfo()
    {
        // nothing needed here
    } /* TableColWidthInfo */

    /**
     * Clears all member data to default values except the "user requested
     * width".
     *
     ***********************************************************************
     */
    public void clearContentInfo()
    {
        mContentWidthMax = 1;
        mContentWidthMin = 1;
        mPaddingCount = STD_PADDING_COUNT;
        mAssignedWidth = 0;
    } /* clearContentInfo */

    /**
     * Gets the maximum width the column content occupies.
     *
     * @return The maximum width the column content occupies.
     *
     ***********************************************************************
     */
    public int getMaxContentWidth()
    {
        return mContentWidthMax;
    } /* getMaxContentWidth */

    /**
     * Gets the minimum width the column content occupies.
     *
     * @return The minimum width the column content occupies.
     *
     ***********************************************************************
     */
    public int getMinContentWidth()
    {
        return mContentWidthMin;
    } /* getMinContentWidth */

    /**
     * Gets the logic-assigned column width.
     *
     * @return The logic-assigned column width.  This may return zero.
     *
     ***********************************************************************
     */
    public int getAssignedWidth()
    {
        return mAssignedWidth;
    } /* getAssignedWidth */

    /**
     * Gets the user-requested column width.
     *
     * @return The user-requested column width.  This may return zero.
     *
     ***********************************************************************
     */
    public int getRequestedWidth()
    {
        return mRequestedWidth;
    } /* getRequestedWidth */

    /**
     * Gets the width that content should be formatted within.
     * <p>
     *
     * This makes a prioritized choice between the various width values and
     * ensures that the returned value will not exceed the alowed maximum.
     * It will clear padding before returning the maxmum allowed value.
     *
     * </p>
     * @param maxAllowed Maximum allowed column width.
     * @return Width to use when formatting column content.
     *
     ***********************************************************************
     */
    public int getContentWidth(int maxAllowed)
    {
        int result = 1;

        if (0 != mRequestedWidth)
        {
            result = mRequestedWidth;
        }
        else if (0 != mAssignedWidth)
        {
            result = mAssignedWidth;
        }
        else
        {
            // just use maximum
            result = mContentWidthMax;
        }
        if (result >= maxAllowed)
        {
            removePadding();
            result = maxAllowed;
        }
        return result;
    } /* getContentWidth */

    /**
     * Gets the total amount of cell padding to distribute in the cell.
     * 
     * The value returned must be split between left and right by the cell
     * formatter.
     *
     * @return The total amount of cell padding to distribute in the cell.
     *
     ***********************************************************************
     */
    public int getPaddingAmount()
    {
        return mPaddingCount;
    } /* getPaddingAmount */

    /**
     * Removes all padding currently in place.
     *
     ***********************************************************************
     */
    public void removePadding()
    {
        mPaddingCount = 0;
    } /* removePadding */

    /**
     * Replaces the current padding with the standard default amount.
     *
     ***********************************************************************
     */
    public void replacePadding()
    {
        mPaddingCount = STD_PADDING_COUNT;
    } /* replacePadding */

    /**
     * Sets the user requested width.
     *
     * @param width Width value to set.  Use zero to clear.
     * @throws RuntimeException when less than zero.
     *
     ***********************************************************************
     */
    public void setRequestedWidth(int width)
    {
        assertValidWidth(width, 0, "requested");
        mRequestedWidth = width;
    } /* setRequestedWidth */

    /**
     * Assigns a desired content width.
     * This would be a value that the table formatter decided is reasonable.
     *
     * @param width Width value to set.  Use zero to clear.
     * @throws RuntimeException when less than zero.
     *
     ***********************************************************************
     */
    public void assignContentWidth(int width)
    {
        assertValidWidth(width, 0, "content");
        mAssignedWidth = width;
    } /* assignContentWidth */

    /**
     * Sets the maximum and minumum content widths.  Reverses values
     * when max is less than min.
     *
     * @param max Maximum width needed.
     * @param min Minimum width needed.
     * @throws RuntimeException when either is less than one.
     *
     ***********************************************************************
     */
    public void setContentWidths(int max, int min)
    {
        assertValidWidth(max, 1, "content maximum");
        assertValidWidth(min, 1, "content minimum");
        if (max < min)
        {
            // reverse values
            mContentWidthMax = min;
            mContentWidthMin = max;
        }
        else
        {
            mContentWidthMax = max;
            mContentWidthMin = min;
        }
    } /* setContentWidths */
    
    /**
     * Checks width against valid minimum and throws exception when not valid
     *
     * @param val Column width value to check.
     * @param min Minimum allowed value.
     * @param name Sring identifying the "width" being checked.
     *
     * @throws RuntimeException when width is less than minimum.
     *
     ***********************************************************************
     */
    private void assertValidWidth(int val, int min, String name)
    {
        if (val < min)
        {
            throw new RuntimeException("Invaid column width " + name);
        }
    } /* assertValidWidth */
}
