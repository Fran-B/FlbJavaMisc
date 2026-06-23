/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250328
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

import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import flb.doc.TableCellContentInfo;
import flb.util.Formatting;

/**
 * Object for formatting a plain-text table row.
 * <p>
 *
 * This handles formatting the lines of text required to render a row of
 * table data.  Tables are expected to be rendered into rectangular areas,
 * or sections, of a document.  When a table is too wide to fit, it must be
 * split into multiple horizontal "sections".  This formatter operates using
 * a list of column widths for each section, with the list of widths in a
 * given section are contained in a list of integers.
 *
 * </p><p>
 *
 * This class only handles formatting the content of each cell in a row.  It
 * does not add any delimiters between columns since it does not have the
 * information needed to deal with cell-padding.
 *
 * </p>
 ***************************************************************************
 */
public class TableCellRenderer
{
    private final TableColWidthInfo mColWidthInfo;
    private final TableCellContentInfo mCellContent;

    /**
     * Constructor for class TableCellRenderer
     *
     * @param colWidthInfo {@link TableColWidthInfo} controlling the width of
     *      this cell.
     * @param cellContentInfo {@link TableCellContentInfo} providing the
     *      content for this cell.
     *
     ***********************************************************************
     */
    public TableCellRenderer(
        TableColWidthInfo colWidthInfo, TableCellContentInfo cellContentInfo)
    {
        mColWidthInfo = colWidthInfo;
        mCellContent = cellContentInfo;

    } /* TableCellRenderer */

    /**
     * Gets the minimum number of lines needed to render this cell.
     *
     * @param maxWidth Maximm width of the cell content.
     *
     * @return The minimum number of lines needed to render this cell.
     *
     ***********************************************************************
     */
    public int getMinLineCount(int maxWidth)
    {
        return getRawFormattedLines(maxWidth).size();
    } /* getMinLineCount */

    private List<String> getRawFormattedLines(int maxWidth)
    {
        int contentWidth = mColWidthInfo.getContentWidth(maxWidth);
        ParagraphFormatter formatter = new ParagraphFormatter(contentWidth);

        return formatter.formatParagraph(mCellContent.getContent());
    } /* getMinLineCount */

    /**
     * Creates the lines of text needed to fill this table cell.
     *
     * All lines in the returned list will be the same length; full
     * column-content-width.
     *
     * @param lineCount Number of lines cell must span.
     * @param maxWidth Maximm width of the cell content.
     *
     * @return List of strings containing the lines of text for the cell.
     *
     ***********************************************************************
     */
    public List<String> getPaddedCellLines(
        int lineCount, int maxWidth)
    {
        List<String> rawLines = getRawFormattedLines(maxWidth);
            
        int contentWidth = mColWidthInfo.getContentWidth(maxWidth);
        int paddingCount = mColWidthInfo.getPaddingAmount();

        if (1 < paddingCount)
        {
            rawLines = PlainTextFormatter.prefixEach(rawLines, " ");
        }
        List<String> result =
            PlainTextFormatter.padFixedWidth(
                rawLines, contentWidth + paddingCount, true, ' ');

        if (result.size() < lineCount)
        {
            int fillWidth = contentWidth + paddingCount;
            String filler = Formatting.fill(' ', fillWidth);

            for (int i = result.size(); i < lineCount; ++i)
            {
                result.add(filler);
            }
            return result;
        }
        return result;

    } /* getPaddedCellLines */
}
