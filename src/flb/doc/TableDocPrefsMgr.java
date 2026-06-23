/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250724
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
package flb.doc;

import java.util.List;

import flb.data.GenericDataContainer;
import flb.data.GenericDataAccessorBool;
import flb.data.GenericDataAccessorInt;
//import flb.data.GenericDataValue;
//import flb.data.GenericDataValueBool;

/**
 * Manager for "table formating" preferences.
 * <p>
 *
 * At the most basic level, two preference values exist for a table:
 * repeat-headings and print-width-first. Repeat-headings controls what to
 * do when there are more rows that fit on a single document page.
 * Print-width-first is used to determine how to order the output when a row
 * is also too long to fit on a single page.
 *
 * </p><p>
 *
 * Additionally, one might expect a user to be able to provide some control
 * over column widths, but that would depend on the type of document so it
 * is not controlled by this manager.
 *
 * </p>
 * @todo Add support for column width preferences
 ***************************************************************************
 */
public class TableDocPrefsMgr extends GeneralDocPrefsMgr
{
    /** Default value for Print-Width_First flag is {@value} */
    public static final boolean PRINT_WIDTH_FIRST_DEFAULT = true;
    /** Default value for Repeat-Column-Headings flag is {@value} */
    public static final boolean REPEAT_COL_HEADINGS_DEFAULT = true;

    private static GenericDataAccessorBool mWidthFirstAccess =
        new GenericDataAccessorBool(TableDocPrefsEnum.PrintWidthFirst, true);
    private static GenericDataAccessorBool mRepeatHeadingsAccess =
        new GenericDataAccessorBool(TableDocPrefsEnum.RepeatColumnHeadings, true);
    private static final GenericDataAccessorInt mDisplayColWidthAccess =
        new GenericDataAccessorInt(
            TableDocPrefsEnum.DisplayColumnWidths, true, true);
    private static final GenericDataAccessorInt mPrintColWidthAccess =
        new GenericDataAccessorInt(
            TableDocPrefsEnum.PrintColumnWidths, true, true);

    private final GenericDataContainer mPrefsContainer;

    /**
     * Constructor for class TableDocPrefsMgr
     *
     * @param container {@link GenericDataContainer} where preferences are
     *      stored.
     *
     ***********************************************************************
     */
    public TableDocPrefsMgr(GenericDataContainer container)
    {
        super(container);
        mPrefsContainer = container;
    } /* TableDocPrefsMgr */

    /**
     * Determines if width-first is preferred.
     *
     * @return True if width-first is preferred, false if not.
     *
     ***********************************************************************
     */
    public boolean getWidthFirst()
    {
        return mWidthFirstAccess.getBoolValue(
            mPrefsContainer, PRINT_WIDTH_FIRST_DEFAULT);
    } /* getWidthFirst */

    /**
     * Determines if repeat-headings is preferred.
     *
     * @return True if repeat-headings is preferred, false if not.
     *
     ***********************************************************************
     */
    public boolean getRepeatHeadings()
    {
        return mRepeatHeadingsAccess.getBoolValue(
            mPrefsContainer, REPEAT_COL_HEADINGS_DEFAULT);
    } /* getRepeatHeadings */

    /**
     * Sets the preference value for width-first.
     *
     * @param val Preverence value to set.
     *
     ***********************************************************************
     */
    public void setWidthFirst(boolean val)
    {
        mWidthFirstAccess.setBoolValue(val, mPrefsContainer);
    } /* setWidthFirst */

    /**
     * Sets the preference value for repeat-headings.
     *
     * @param val Preverence value to set.
     *
     ***********************************************************************
     */
    public void setRepeatHeadings(boolean val)
    {
        mRepeatHeadingsAccess.setBoolValue(val, mPrefsContainer);
    } /* setRepeatHeadings */

    /**
     * Getter for implementation-specific "display" column widths.
     *
     * @return {@link List} of integer instances representing the column
     *      widths; null when not set.
     *
     ***********************************************************************
     */
    public List<Integer> getDisplayColumnWidths()
    {
        return mDisplayColWidthAccess.getIntList(mPrefsContainer);

    } /* getDisplayColumnWidths */

    /**
     * Setter for implementation-specific "display" column widths.
     *
     * When the {@code widths} parameter is null or empty, any
     * currently stored widths will be deleted.
     *
     * @param widths {@link List} of integer instances representing the
     *      ordered width values.
     *
     ***********************************************************************
     */
    public void setDisplayColumnWidths(List<Integer> widths)
    {
        if ((null == widths) || widths.isEmpty())
        {
            mDisplayColWidthAccess.removeFrom(mPrefsContainer);
        }
        else
        {
            mDisplayColWidthAccess.setIntList(widths, mPrefsContainer);
        }
    } /* setDisplayColumnWidths */

    /**
     * Getter for implementation-specific "print" column widths.
     *
     * @return {@link List} of integer instances representing the column
     *      widths; null when not set.
     *
     ***********************************************************************
     */
    public List<Integer> getPrintColumnWidths()
    {
        return mPrintColWidthAccess.getIntList(mPrefsContainer);

    } /* getPrintColumnWidths */

    /**
     * Setter for implementation-specific "print" column widths.
     *
     * When the {@code widths} parameter is null or empty, any
     * currently stored widths will be deleted.
     *
     * @param widths {@link List} of integer instances representing the
     *      ordered width values.
     *
     ***********************************************************************
     */
    public void setPrintColumnWidths(List<Integer> widths)
    {
        if ((null == widths) || widths.isEmpty())
        {
            mPrintColWidthAccess.removeFrom(mPrefsContainer);
        }
        else
        {
            mPrintColWidthAccess.setIntList(widths, mPrefsContainer);
        }
    } /* setPrintColumnWidths */
}
