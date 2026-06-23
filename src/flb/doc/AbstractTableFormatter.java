/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250318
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

import java.util.Collection;
import java.util.List;
import java.util.LinkedList;

/**
 * Provides a common interface for a table-formatter abstraction and tools
 * to help create an implementation.
 * <p>
 *
 * Different types of documents may have different requirements for the
 * returned table representation.  This common abstraction allows a table to
 * be formatted by defining header and content row information separately.
 * It is expected that each type of document representation will have
 * different needs for the "value" returned by a "get" method that returns
 * the table representation.
 *
 * </p><p>
 *
 * The initial implementation allows for:
 * </p>
 * <ul>
 *   <li>Multiple header rows.</li>
 *   <li>Entire rows to be added using a collection of strings.</li>
 *   <li>
 *     A row to be constructed with some cells spanning more than one column.
 *   </li>
 * </ul>
 *
 * It does not currently allow a table cell to span more than one row.
 *
 * <p>
 *
 * This implementation does not restrict the value used for the number of
 * spanned columns.  It is up to the implementation to decide what to do when
 * that value is less than one or causes a row to contain more columns than
 * defined by the header(s).
 *
 * </p><p>
 *
 * Any given table formatter may also be capable of providing some sort of
 * "preview" that allows for a dialog display and further adjustment of any
 * "attributes" that modify the representation.  Here we only define the
 * methods available for collecting the portions of the table to be
 * formatted.
 *
 * </p><p>
 *
 * This portion of the implementation allows the "table creator" to define
 * rows and headings independent of the form that the formatted table will
 * take.  Then a "get" method of the "child implementaiton can be called to
 * perform the actual formatting.
 *
 * </p>
 ***************************************************************************
 */
public class AbstractTableFormatter
{

    /** Information for the "header" rows. */
    private LinkedList<List<TableCellContentInfo>> mHeadingRows =
        new LinkedList<List<TableCellContentInfo>>();
    /** Information for the "content" rows. */
    private LinkedList<List<TableCellContentInfo>> mTableRows =
        new LinkedList<List<TableCellContentInfo>>();

    /**
     * Default constructor for class AbstractTableFormatter
     *
     * Creates an empty table to be formatted.
     *
     ***********************************************************************
     */
    public AbstractTableFormatter()
    {
        // nothing needed here
    } /* AbstractTableFormatter */

    /**
     * Gets the list of cell info for column heading rows.
     *
     * @return List of lists of {@link TableCellContentInfo} for the column
     *      heading rows.
     *
     ***********************************************************************
     */
    public final List<List<TableCellContentInfo>> getHeadingInfo()
    {
        /*
        System.out.println(
            "  atf.gHI() rc=" + Integer.toString(mHeadingRows.size())
            + ", r[0]cc=" + Integer.toString(mHeadingRows.get(0).size())
            + ""
            ); //*/
        return mHeadingRows;
    } /* getHeadingInfo */

    /**
     * Gets the list of cell info for the table content rows.
     *
     * @return List of lists of {@link TableCellContentInfo} for the table
     *      content rows.
     *
     ***********************************************************************
     */
    public final List<List<TableCellContentInfo>> getContentInfo()
    {
        /*
        System.out.println(
            "  atf.gCI() rc=" + Integer.toString(mTableRows.size())
            + ", r[0]cc=" + Integer.toString(mTableRows.get(0).size())
            + ""
            ); //*/
        return mTableRows;
    } /* getContentInfo */

    /**
     * Adds content for the next column heading row.
     *
     * @param headings Collection of strings containing column headings.
     *
     ***********************************************************************
     */
    public void addColHeadings(Collection<String> headings)
    {
        addColHeadingInfo(stringsToCellInfo(headings));

    } /* addColHeadings */

    /**
     * Adds content for the next column heading row.
     *
     * @param colInfo List of TableCellIno for the column headings.
     *
     ***********************************************************************
     */
    public void addColHeadingInfo(List<TableCellContentInfo> colInfo)
    {
        mHeadingRows.add(colInfo);
        newInfoAdded();

    } /* addColHeadingInfo */

    /**
     * Adds column content for the next table row.
     *
     * The collection of strings can be shorter than the number of columns
     * causing the remaining columns will simply be blank.
     *
     * @param colStrings Collection of strings containing column content.
     *
     ***********************************************************************
     */
    public void addRow(Collection<String> colStrings)
    {
        addRowInfo(stringsToCellInfo(colStrings));
    } /* addRow */

    /**
     * Adds column content for the next table row.
     *
     * @param colInfo List of TableCellIno for the columns.
     *
     ***********************************************************************
     */
    public void addRowInfo(List<TableCellContentInfo> colInfo)
    {
        mTableRows.add(colInfo);
        newInfoAdded();
    } /* addRowInfo */

    /**
     * Converts a collection of strings into a collection of TableColInfo.
     *
     * @param colStrings Collection of strings containing column content.
     *
     * @return {@link List} of {@link TableCellContentInfo} instances that
     *      the input strings represent.
     *
     ***********************************************************************
     */
    protected List<TableCellContentInfo> stringsToCellInfo(
        Collection<String> colStrings)
    {
        List<TableCellContentInfo> cellList =
            new LinkedList<TableCellContentInfo>();
        for (String thisStr : colStrings)
        {
            cellList.add(new TableCellContentInfo(thisStr));
        }
        return cellList;

    } /* addColHeadings */

    /**
     * Gets the total number of columns defined by the largest row in a
     * list of rows of TableCellContentInfo.
     * <p>
     *
     * This will iterate through each row totalling the number of columns
     * each cell in a row occupies; ignoring zero and negative col-spans.
     * The maximum value of the columns in each row is then returned.
     *
     * </p>
     * @param rows List of lists of {@link TableCellContentInfo} for the
     *      table content rows.
     *
     * @return Number of colums in largest row in the list.
     *
     ***********************************************************************
     */
    protected static int getColCount(List<List<TableCellContentInfo>> rows)
    {
        int result = 0;
        for (List<TableCellContentInfo> thisRow : rows)
        {
            int colCnt = 0;
            for (TableCellContentInfo thisInfo : thisRow)
            {
                if (0 < thisInfo.getColSpan())
                {
                    colCnt += thisInfo.getColSpan();
                }
            }
            if (colCnt > result)
            {
                result = colCnt;
            }
        }
        return result;
    } /* getColCount */

    /**
     * Method called by this implementation each time new information is
     * added to the table.
     * <p>
     *
     * This default implementation does nothing.  However, it exists for
     * implementations to override in order to clear any member data
     * previously created from table content.
     *
     * </p>
     ***********************************************************************
     */
    protected void newInfoAdded()
    {
    } /* newInfoAdded */
}
