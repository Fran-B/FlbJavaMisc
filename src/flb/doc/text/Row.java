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
import java.util.ListIterator;

/**
 * Container for a rendered plain-text table row.
 * <br/>Helper class for {@link TableFormatter}.
 *
 * Contains a row of {@link RowSection} instances.
 *
 * @see TableFormatter
 *
 ***************************************************************************
 */
public class Row
{
    /** Columns-per-section to use when not using {@link #addColumn} */
    private static final List<Integer> NO_COLS_PER_SECTION =
        new LinkedList<>();
    /** Default character to use between columns within a row-section */
    public static final char DEFAULT_COL_DELIM_CHAR = '|';
    /** Default character to use between row-sections; end previous and start next */
    public static final char DEFAULT_SECT_DELIM_CHAR = '|';
    /** Default character to use at start or first and end of last row-section */
    public static final char DEFAULT_SECT_EDGE_CHAR = '|';

    /* *  */
    private final List<RowSection> mSections = new LinkedList<>();
    private final ListIterator<Integer> mColsPerSectionItt;
    private final char mColumnDelimChar;
    private final char mSectionDelimChar;
    private final char mSectionEdgeChar;
    private int mRemColsThisSection = 0;
    private RowSection mCurSection = null;
    private boolean mIsFinished = false;

    /**
     * Simple constructor for class Row.
     * Creates and empty Row with default edge and delimiter characters.
     *
     * @param colsPerSect List of integers identifying the number of columns
     *      to place in each table section; thus defining the number of
     *      horizontal sections table is broken into.
     *
     ***********************************************************************
     */
    public Row(List<Integer>colsPerSect)
    {
        this(colsPerSect, DEFAULT_COL_DELIM_CHAR);
    } /* Row */

    /**
     * Delim value constructor for class Row.
     * Creates and empty Row with specified column delimiter and section
     * defaults.
     * <p>
     * When and of the characters are null, the "default" will be used.
     * </p>
     * @param colsPerSect List of integers identifying the number of columns
     *      to place in each table section; thus defining the number of
     *      horizontal sections table is broken into.
     * @param colDelimChar Character to use between columns.
     *
     ***********************************************************************
     */
    public Row(List<Integer>colsPerSect, char colDelimChar)
    {
        this(colsPerSect, colDelimChar, DEFAULT_SECT_DELIM_CHAR);
    } /* Row */

    /**
     * Delim value constructor for class Row.
     * Creates and empty Row with specified delimiter characters and default
     * edges.
     * <p>
     * When and of the characters are null, the "default" will be used.
     * </p>
     * @param colsPerSect List of integers identifying the number of columns
     *      to place in each table section; thus defining the number of
     *      horizontal sections table is broken into.
     * @param colDelimChar Character to use between columns.
     * @param sectDelimChar Character to use between sections.
     *
     ***********************************************************************
     */
    public Row(
        List<Integer>colsPerSect, char colDelimChar, char sectDelimChar)
    {
        this(colsPerSect, colDelimChar, sectDelimChar, DEFAULT_SECT_EDGE_CHAR);
    } /* Row */

    /**
     * Full value constructor for class Row.
     * Creates and empty Row.
     * <p>
     * When and of the characters are null, the "default" will be used.
     * </p>
     * @param colsPerSect List of integers identifying the number of columns
     *      to place in each table section; thus defining the number of
     *      horizontal sections table is broken into.
     * @param colDelimChar Character to use between columns.
     * @param sectDelimChar Character to use between sections.
     * @param sectEdgeChar Character to use a start of first and end of
     *      last section.
     *
     ***********************************************************************
     */
    public Row(
        List<Integer>colsPerSect,
        Character colDelimChar,
        Character sectDelimChar,
        Character sectEdgeChar)
    {
        mColsPerSectionItt = colsPerSect.listIterator();
        mColumnDelimChar =
            ((null == colDelimChar) ? DEFAULT_COL_DELIM_CHAR : colDelimChar);
        mSectionDelimChar =
            ((null == sectDelimChar) ? DEFAULT_SECT_DELIM_CHAR : sectDelimChar);
        mSectionEdgeChar =
            ((null == sectEdgeChar) ? DEFAULT_SECT_EDGE_CHAR : sectEdgeChar);
    } /* Row */

    /**
     * Creates a finished row that does not include and section edges.
     *
     * @param lineSections List of strings, one per section, for the row.
     * @return New {@link Row}, with the given content, that {@link isFinished}.
     *
     ***********************************************************************
     */
    public static Row createFinishedRow(List<String> lineSections)
    {
        Row result = new Row(NO_COLS_PER_SECTION);

        for (int i = 0; i < lineSections.size(); ++i)
        {
            // col delim should never be used so select oddball '?'
            result.mSections.add(new RowSection('?', null, null));
        }
        result.addLine(lineSections);
        result.setFinished();
        return result;

    } /* createFinishedRow */

    /**
     * Adds a rendered line of text to the "sectoins" that this row is
     * spread accross.
     *
     * @param lineSections {@link List} of {@link String} instances
     *      representing a single line of text to add to each "section" of
     *      this row.
     *
     ***********************************************************************
     */
    public void addLine(List<String> lineSections)
    {
        assertNotFinished("add-line");
        if (mSections.size() != lineSections.size())
        {
            throw new RuntimeException(
                "Section count mismatch when adding line to row.");
        }
        //ListIterator<RowSection> sectItt = mSections.listIterator();
        ListIterator<String> lineItt = lineSections.listIterator();

        for (RowSection thisSection : mSections)
        {
            thisSection.addLine(lineItt.next());
        }
    } /* addLine */

    /**
     * Adds column text potentially containing multiple lines.
     *
     * @param colLines {@link List} of {@link String} instances representing
     *      each line in the column.
     *
     ***********************************************************************
     */
    public void addColumn(List<String> colLines)
    {
        assertNotFinished("add-column");
        if (0 >= mRemColsThisSection)
        {
            // need new section
            Character sectBeginCh =
                (mSections.isEmpty() ? mSectionEdgeChar : mSectionDelimChar);
            Character sectEndCh = null;

            if (mColsPerSectionItt.hasNext())
            {
                mRemColsThisSection = mColsPerSectionItt.next();
            }
            if (mColsPerSectionItt.hasNext())
            {
                sectEndCh = mSectionDelimChar;
            }
            else
            {
                sectEndCh = mSectionEdgeChar;
            }
            mCurSection =
                new RowSection(mColumnDelimChar, sectBeginCh, sectEndCh);
            mSections.add(mCurSection);

        }
        mCurSection.addColumn(colLines);
        --mRemColsThisSection;
    } /* addCol */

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
            for (RowSection thisSection : mSections)
            {
                thisSection.setFinished();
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
     * Obtains the number of lines that this row contains.
     *
     * @return The number of lines that this row contains.
     *
     ***********************************************************************
     */
    public int getHeight()
    {
        int result = 0;
        if (!mSections.isEmpty())
        {
            // all should be the same height
            result = mSections.get(0).getHeight();
        }
        return result;
    }

    /**
     * Obtains the number of sections that this row contains.
     *
     * @return The number of sections that this row contains.
     *
     ***********************************************************************
     */
    public int getSectionCount()
    {
        return mSections.size();
    }

    /**
     * Obtains the lines currently held by a given section of this row.
     *
     * @param sectionIndex Index for the desired "section" of this row.
     *
     * @return The lines currently held by the indicated section of this row.
     *
     ***********************************************************************
     */
    public List<String> getSectionLines(int sectionIndex)
    {
        return mSections.get(sectionIndex).getLines();
    }

    /**
     * Checks the {@link #isFinished} state and throws a RuntimeException
     * then true.
     *
     * @param callId Identity of the method called to modify this section.
     *
     ***********************************************************************
     */
    private void assertNotFinished(String callId)
    {
        if (mIsFinished)
        {
            throw new RuntimeException(
                "Attempt to " + callId + " to finished row-section");
        }
    }

}
