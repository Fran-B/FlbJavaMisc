/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250331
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

//import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
//import java.util.ListIterator;

/**
 * Container for a group of rendered plain-text table rows.
 * <br/>Helper class for {@link TableFormatter}.
 * <p>
 *
 * Contains a group of {@link Row} instances that fit within the max-height
 * of a table.
 *
 * </p>
 ***************************************************************************
 */
public class RowGroup
{
    private final List<Row> mRows = new LinkedList<>();
    private final Row mFirstRow;
    private final Row mLastRow;
    private boolean mIsFinished = false;

    /**
     * Default constructor for class RowGroup.
     *
     * Creates an empty group without additional first and last lines.
     *
     ***********************************************************************
     */
    public RowGroup()
    {
        this(null, null);
    } /* RowGroup */

    /**
     * Constructor for class RowGroup.
     *
     * Creates an empty group with given first and last lines.
     *
     * @param firstRow {@link Row} to place at the top of the table.
     * @param lastRow {@link Row} to place at the end of the table.
     *
     ***********************************************************************
     */
    public RowGroup(Row firstRow, Row lastRow)
    {
        mFirstRow = firstRow;
        mLastRow  = lastRow;
    } /* RowGroup */

    /**
     * Adds a row to this group.
     *
     * @param newRow {@link Row} to add to this group.
     *
     ***********************************************************************
     */
    public void addRow(Row newRow)
    {
        mRows.add(newRow);

    } /* addRow */

    /**
     * Adds a group of rows to this group.
     *
     * @param otherGroup {@link RowGroup} containing rows to add to this
     *      group.
     *
     ***********************************************************************
     */
    public void addRows(RowGroup otherGroup)
    {
        for (Row thisRow: otherGroup.mRows)
        {
            addRow(thisRow);
        }
    } /* addRows */

    /**
     * Adds a single line row to this group.
     *
     * @param lineSections {@link List} of {@link String} instances
     *      representing the line of text in each section of the new row.
     *
     ***********************************************************************
     */
    public void addLine(List<String> lineSections)
    {
        addRow(Row.createFinishedRow(lineSections));

    } /* addLine */

    /**
     * Gets the total height occupied by all rows in this group.
     *
     * @return The total height occupied by all rows in this group.
     *
     ***********************************************************************
     */
    public int getHeight()
    {
        int result = 0;
        for (Row thisRow : mRows)
        {
            // all should be the same height
            result += thisRow.getHeight();
        }
        return result;
    }

    /**
     * Gets the 
     *
     * @return The 
     *
     ***********************************************************************
     */
    public boolean isEmpty()
    {
        return mRows.isEmpty();
    }

    /**
     * Gets the number of rows in this group.
     *
     * @return The number of rows in this group.
     *
     ***********************************************************************
     */
    public int getRowCount()
    {
        return mRows.size();
    }

    /**
     * Sets the {@link #isFinished} state to true for this row and all
     * its sections, thus preventing further modifications.
     ***********************************************************************
     */
    public void setFinished()
    {
        if (!mIsFinished)
        {
            mIsFinished = true;
            for (Row thisRow : mRows)
            {
                thisRow.setFinished();
            }
        }
    } /* setFinished */

    /**
     * Determines if this row can still be modified.
     *
     * @return True if this row can still be modified, false if not.
     *
     ***********************************************************************
     */
    public boolean isFinished()
    {
        return mIsFinished;
    }

    /**
     * Gets the number of sections that this group of rows is horizontally
     * spread accross.
     *
     * @return The number of sections that this group of rows is
     *      horizontally spread accross.
     *
     ***********************************************************************
     */
    public int getSectionCount()
    {
        int result = 0;

        if (!mRows.isEmpty())
        {
            result = mRows.get(0).getSectionCount();

            /* debug-validate group
            int rowNum = 0;
            for (Row thisRow : mRows)
            {
                int sectCount = thisRow.getSectionCount();
                if (sectCount != result)
                {
                    System.out.println(
                        "RowGroup section validation failure; row "
                        + Integer.toString(rowNum)
                        + " has "
                        + Integer.toString(sectCount)
                        + " section(s) rather than "
                        + Integer.toString(result)
                        );
                    System.out.println(
                        "    Row Sect[0]: '"
                        + PlainTextFormatter.concatenate(
                            thisRow.getSectionLines(0), "", "\n")
                        + "'"
                        );
                }
                ++rowNum;
            } //*/
        }
        return result;

    } /* getSectionCount */

    /**
     * Gets the lines of text for a given section of this row.
     *
     * @param sectionIndex Index into the array of sections in this group.
     *
     * @return {@link List} of {@link String} instances representing
     *      each line of text in the indicated section.
     *
     ***********************************************************************
     */
    public List<String> getSectionLines(int sectionIndex)
    {
        List<String> result = new LinkedList<>();

        if (null != mFirstRow)
        {
            result.addAll(mFirstRow.getSectionLines(sectionIndex));
        }
        for (Row thisRow : mRows)
        {
            result.addAll(thisRow.getSectionLines(sectionIndex));
        }
        if (null != mLastRow)
        {
            result.addAll(mLastRow.getSectionLines(sectionIndex));
        }
        return result;

    } /* getSectionLines */
}
