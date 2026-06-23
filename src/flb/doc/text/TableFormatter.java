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
/*
 * Cell content test stuff.
ExtraLongTextCellWord=60-char:123456789012345678901234567890
SecondLine=40-chars:12345678901234567890
 */
package flb.doc.text;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import flb.doc.AbstractTableFormatter;
import flb.doc.TableCellContentInfo;
import flb.util.Formatting;
import flb.util.MinMaxCollector;
import flb.util.RectDimInt;

/**
 * Object for formatting a plain-text table.
 * <p>
 *
 * The main concept here is to be able to convert the table into a rectangle
 * of characters assuming a fixed-width font will be used for dispaying
 * them.  However, something must be done to handle the possibility that the
 * table will not fit into the provided rectangular dimensions.
 *
 * </p><p>
 *
 * This accomplished by allocating horizontal space for each column in the
 * table in order to determine if each row of the table can fit into the
 * width of a single page.  The table is then divided into "sections" where
 * each "section" represents a rectangle of text to place on a single page.
 * Thus each row may occupy multiple horizontal sections, and rows
 * are vertically grouped into "sections".  Then the sections must be
 * arranged into "page print order" depending on the user preference of
 * width-first or not.
 *
 * </p><p>
 *
 * It is also possible that the application will want to provide a "preview"
 * of the table formatted for printing.  There is a difference between that
 * and the printed page because a text display will require each line to be
 * terminated by a newline.  However, a plain-text page that goes to the
 * paper edge will not want those newlines to be incuded.  Therrefore,
 * multiple methods are provided to properly produce a result for each of
 * these situations.
 *
 * </p>
 ***************************************************************************
 */
public class TableFormatter
    extends AbstractTableFormatter implements PlainTextFormatter
{
    /**
     * Additional content information needed for each column.
     * This holds minimum and maximum word and line sizes for a column.
     * This is useful when determining how wide a column should be.
     */
    private class ColContentWidthInfo
    {
        private MinMaxCollector<Integer> mColLineLengths =
            new MinMaxCollector<Integer>(Integer.MAX_VALUE,-1);
        private MinMaxCollector<Integer> mColWordLengths =
            new MinMaxCollector<Integer>(Integer.MAX_VALUE,-1);

        protected void considerLineLen(int val)
        {
            mColLineLengths.consider(val);
        }
        protected void considerWordLen(int val)
        {
            mColWordLengths.consider(val);
        }
        protected void considerLineVals(MinMaxCollector<Integer> vals)
        {
            mColLineLengths.consider(vals);
        }
        protected void considerWordVals(MinMaxCollector<Integer> vals)
        {
            mColWordLengths.consider(vals);
        }
        public Integer getMinWidth()
        {
            return mColWordLengths.getMax();
        }
        public Integer getMaxWidth()
        {
            return mColLineLengths.getMax();
        }
    } /* class ColContentWidthInfo */
    
    private List<ColContentWidthInfo> mColContentWidthInfo = null;
    //private List<MinMaxCollector<Integer>> mColCharCounts = null;
    //private List<MinMaxCollector<Integer>> mColWordSizes = null;

    /** Width info for each column */
    private LinkedList<TableColWidthInfo> mColWidthInfo = new LinkedList<>();
    private boolean mIsColWidthInfoCleared = true;
    /* * Total number of columns */
    //private int mColCount = 0;


    /**
     * Default constructor for class TableFormatter
     *
     * Creates an empty table.
     *
     ***********************************************************************
     */
    public TableFormatter()
    {
        // nothing needed here
    } /* TableFormatter */

    /* *
     * This method allows a user to adjust the automated column width
     * assignment to improve the result.
     * <p>
     *
     * It cannot proceed if width assignments have yet to be created.
     * A minimum width of one will be guaranteed.
     *
     * </p>
     * @param colIndex Zero-based index of the column to be adjusted.
     * @param delta Signed integer amount to adjustment to apply.
     * @throws RuntimeException when column widths do not yet exist.
     *
     * @throws IndexOutOfBounds exception when index is negative or beyond
     *      number of columns.
     *
     ***********************************************************************
     * /
    public void adjustColWidth(int colIndex, int delta)
    {
        if (mIsColWidthsCleared)
        {
            throw new RuntimeException("Column widths not yet created.");
        }
        else
        {
            // Next may throw bounds exception
            TableColWidthInfo curInfo = mColWidthInfo.get(colIndex);
            int newWidth = curWidth + delta;
            if (0 >= newWidth)
            {
                newWidth = 1;
            }
            mColWidths.set(colIndex, newWidth);
        }
    } /* adjustColWidth */

    /**
     * Clears all currently determined column widths forcing them to be
     * recreated the next time 
     * {@link #getFormattedTable}
     * is called.
     *
     ***********************************************************************
     */
    public void clearColWidths()
    {
        for (TableColWidthInfo thisInfo : mColWidthInfo)
        {
            thisInfo.clearContentInfo();
        }
        mIsColWidthInfoCleared = true;
    } /* clearColWidths */

    /**
     * Obtains the column width information for a given column index.
     *
     * @param colIndex Zero-based index of the column whose info is wanted.
     *
     * @return {@link TableColWidthInfo} for the column at {@code colIndex}.
     *
     * @throws IndexOutOfBoundsException when index is negative or beyond
     *      number of columns.
     *
     ***********************************************************************
     */
    public TableColWidthInfo getColWidthInfo(int colIndex)
        throws IndexOutOfBoundsException
    {
        // Next may throw bounds exception
        return mColWidthInfo.get(colIndex);
    }

    /**
     * Obtains the plain-text table representation for a given set of
     * dimensions.
     * <p>
     *
     * If column widths have yet to be determined, this will first define
     * column widths based on column content and available space.  A minumum
     * width will be first be assigned to each column.  That minumum will
     * then be increased only if the table does not exceed the width of the
     * page.
     *
     * </p><p>
     *
     * It is entirely possible that a table may not fit into the given
     * rectangular space; it may either be too wide, too long or both.
     * There are also multiple possibilities regarding what the caller wants
     * to do with the formatted table.  Therefore, this method returns a
     * list of "table sections" with each "section" being a list of strings.
     * Each string in a section represents a different "line" for output.
     * The individual "lines" in each section will all be the same length,
     * but may not fully fill the width, or height, of the given rectangle.
     * Each "section" can be thought of as a separate page for printing the
     * table and would normally contain the appropriate column headings,
     * unless headings are not to be repeated.
     *
     * </p><p>
     *
     * The concept of "width first" provides control over how the "sections"
     * are ordered.  When the table is both too wide and too tall, the
     * sections can be ordered such that the sections span the entire width
     * of the table first, or the entire height.
     *
     * </p><p>
     *
     * A further concept is the repeating of column headings at the top of
     * each section.  This may not be desirable when the user intends to
     * paste multiple pages together into a single sheet containing the
     * entire table.  It also saves vertical space in the output.
     *
     * </p>
     * @param tableDims Rectangular space that the table should occupy.
     *
     * @param widthFirst Set true to have the separate sections needed to
     *      complete the table width precede those needed to complete the
     *      height.  False will output the sections t complete height first.
     *
     * @param repeatHeadings Set true to repeate headings on the additional
     *      sections needed to complete the height of the table.  False to
     *      not include headers on additional table sections.
     *
     * @return {@link List} of {@link FormattedDocPage} instances
     *      representing the formatted table.
     *
     ***********************************************************************
     */
    public List<FormattedDocPage> getFormattedTable(
        RectDimInt tableDims, boolean widthFirst, boolean repeatHeadings)
    {
        List<Integer> colsPerSect = new LinkedList<>();
        int colsInThisSection = 0;
        int totalWidthThisSect = 1;// start with left delim
        final int maxColWidth = tableDims.getWidth() - 1;
        /*
        System.out.println(
            "  tf.gFT(dims=" + tableDims.toString()
            + ", wf=" + Boolean.toString(widthFirst)
            + ", rh=" + Boolean.toString(repeatHeadings)
            + ")"
            ); //*/

        createColWidths(tableDims.getWidth());

        for (TableColWidthInfo thisCol : mColWidthInfo)
        {
            // must add one for delim
            int colWidth = thisCol.getContentWidth(maxColWidth) + 1;
            int newSectWidth = totalWidthThisSect + colWidth;
            if (tableDims.getWidth() >= newSectWidth)
            {
                // Column fits so add to section
                totalWidthThisSect = newSectWidth;
                ++colsInThisSection;
            }
            else
            {
                // Column overflows section, place on next
                colsPerSect.add(colsInThisSection);
                colsInThisSection = 1;
                totalWidthThisSect = colWidth + 1;
            }
        }
        if (0 < colsInThisSection)
        {
            colsPerSect.add(colsInThisSection);
        }
        /*
         * Not every cell will require the same number of lines to contain
         * its content.  Therefore, the lines in each cell need to be
         * collected, and the maximum must become the number of lines needed
         * to contain the table row.
         *
         * Ignore colSpan for now.  Note that logic above may have put a
         * spanned column into two horizontal sections.
         */
        Row tableTopBot =
            Row.createFinishedRow(genTopBotLine(colsPerSect, maxColWidth));
        LinkedList<String> rowDelim =
            genRowDelim(colsPerSect, maxColWidth, '-');
        RowGroup headerLines =
            renderRows(
                getHeadingInfo(), colsPerSect, maxColWidth, rowDelim, 
                genRowDelim(colsPerSect, maxColWidth, '='));
        int minTableLineCount = 2; // top plus bottom line
        int headingHeight = headerLines.getHeight();
        /*
         * A "section" of the table is a "list of lines".  Table sections
         * need to be generated on a per-row basis.  Therefore, groups of
         * horizontal sections, based on max-width, must be created first.
         * Then they are divided into vertical groups, based on max-height,
         * of horizontal sections, while taking the repeatHeadings flags
         * into account.
         *
         * So a "horizontal section" is a list of lists of lines, and a
         * fully formatted table is a list of those.
         *
         * After creating all that, the "lists" must be arragned in "page
         * order" while taking the widthFirst flag into account.
         */
        List<RowGroup> vertGroups = new LinkedList<>();
        RowGroup horizGroup = null;
        List<List<TableCellContentInfo>> tableCellInfo = getContentInfo();
        ListIterator<List<TableCellContentInfo>> rowItt =
            tableCellInfo.listIterator();
        Row thisRow = null;
        boolean needRowDelim = false;
        boolean skipHeadings = false;
        boolean needHeadings = true;
        // reserve 1 for table bottom line
        final int maxVertLimit = tableDims.getHeight() - 1;
        //int rowsThisHorizSection = 0;

        while (rowItt.hasNext() || (null != thisRow))
        {
            /*
            System.out.print(
                "...PTTF.gFT: hN=" + Boolean.toString(rowItt.hasNext())
                + ", tRn=" + Boolean.toString(null == thisRow)
                + ", hGe=" + Boolean.toString(horizGroup.isEmpty())
                + ", hGRC=" + Integer.toString(horizGroup.getRowCount())
                + ", sH=" + Boolean.toString(skipHeadings)
                + ", nRD=" + Boolean.toString(needRowDelim)
                ); //*/
            if (null == horizGroup)
            {
                horizGroup = new RowGroup(tableTopBot, tableTopBot);
                //horizGroup.addLine(tableTopBot);
                if (needHeadings && !skipHeadings)
                {
                    horizGroup.addRows(headerLines);
                    needHeadings = repeatHeadings;
                }
                else if (skipHeadings)
                {
                    skipHeadings = false;
                }
                //rowsThisHorizSection = 0;
                needRowDelim = false;
            }
            if (null == thisRow)
            {
                thisRow =
                    renderRow(rowItt.next(), colsPerSect, maxColWidth);
            }
            int rowHeight = thisRow.getHeight();
            int groupHeight = horizGroup.getHeight();
            int availLines = maxVertLimit - groupHeight;

            if (needRowDelim)
            {
                // add one for row delim
                ++rowHeight;
            }
            /*
            System.out.println(
                ", rH=" + Integer.toString(rowHeight)
                + ", gH=" + Integer.toString(groupHeight)
                + ", aL=" + Integer.toString(availLines)
                + ", mVL=" + Integer.toString(maxVertLimit)
                ); //*/
            if (rowHeight <= availLines)
            {
                // row fits so append
                if (needRowDelim)
                {
                    horizGroup.addLine(rowDelim);
                }
                else
                {
                    needRowDelim = true;
                }
                horizGroup.addRow(thisRow);
                //++rowsThisHorizSection;
                thisRow = null;
            }
            //else if (0 != rowsThisHorizSection)
            else if (1 < horizGroup.getRowCount())
            {
                // end group and try fitting it into next
                vertGroups.add(horizGroup);
                horizGroup = null;
            }
            else if (1 != groupHeight)
            {
                // toss the headings and retry
                vertGroups.add(horizGroup);
                horizGroup = null;

                // This messes up repeated headings, but a table will result.
                skipHeadings = true;
            }
            else
            {
                throw new RuntimeException(
                    "Row height ("
                    + Integer.toString(rowHeight)
                    + ") exceeds table height ("
                    + Integer.toString(maxVertLimit)
                    + ").");
            }
        }
        if (null != horizGroup)
        {
            vertGroups.add(horizGroup);
        }
        // finish all groups to apply any terminators.
        for (RowGroup thisGroup : vertGroups)
        {
            thisGroup.setFinished();
        }

        // The difference between widthFirst and not is section traverse order
        List<FormattedDocPage> result = new LinkedList<>();

        //List<RowGroup> vertGroups = new LinkedList<>();
        final int hSectCount = colsPerSect.size();
        /*
        System.out.println(
            "  vSC=" + Integer.toString(vertGroups.size())
            + ", v0H=" + Integer.toString(vertGroups.get(0).getHeight())
            + ", hSC=" + Integer.toString(hSectCount)
            + ", wF=" + Boolean.toString(widthFirst)
            + " ..."
            ); //*/


        if (widthFirst)
        {
            for (RowGroup thisGroup : vertGroups)
            {
                for (int hSect = 0; hSectCount > hSect; ++hSect)
                {
                    /*
                    System.out.println(
                        "  ...hS=" + Integer.toString(hSect)
                        + ", gSc="
                        + Integer.toString(thisGroup.getSectionCount())
                        ); //*/
                    result.add(
                        new FormattedDocPage(
                            thisGroup.getSectionLines(hSect)));

                } // end for all horizGroups
            } // end for all vertGroups
        }
        else
        {
            // vertical first
            for (int hSect = 0; hSectCount > hSect; ++hSect)
            {
                for (RowGroup thisGroup : vertGroups)
                {
                    result.add(
                        new FormattedDocPage(
                            thisGroup.getSectionLines(hSect)));

                } // end for all vertGroups
            } // end for each horiz-sect index
        }
        return result;
    } /* getFormattedTable */

    /**
     *
     ***********************************************************************
     */
    private RowGroup renderRows(
        List<List<TableCellContentInfo>> cellInfo,
        List<Integer> colsPerSect,
        int maxWidth,
        List<String> rowDelim,
        List<String> sfxDelim)
    {
        RowGroup result = new RowGroup();

        for (List<TableCellContentInfo> thisRowInfo : cellInfo)
        {
            if (!result.isEmpty())
            {
                result.addLine(rowDelim);
            }
            result.addRow(renderRow(thisRowInfo, colsPerSect, maxWidth));
        }
        if (null != sfxDelim)
        {
            result.addLine(sfxDelim);
        }
        return result;
    } /* renderRows */

    /* *
     *
     ***********************************************************************
     * /
    private int getRowHeight(List<List<String>> sect)
    {
        return sect.get(0).size();
    } /* getRowHeight */

    /**
     *
     ***********************************************************************
     */
    private LinkedList<String> genTopBotLine(
        List<Integer> colsPerSect, int maxColWidth)
    {
        LinkedList<String> result = new LinkedList<>();
        ListIterator<TableColWidthInfo> widthIterator =
            mColWidthInfo.listIterator();
        final char ch = '-';

        for (int sectColCnt : colsPerSect)
        {
            StringBuilder buff = new StringBuilder();
            buff.append(' ');

            // Add columns to this section
            for (int colCnt = 0; sectColCnt > colCnt; ++colCnt)
            {
                if (0 != colCnt)
                {
                    // end prev column delim
                    buff.append(ch);
                }
                TableColWidthInfo widthInfo = widthIterator.next();
                int colWidth =
                    widthInfo.getContentWidth(maxColWidth)
                    + widthInfo.getPaddingAmount();

                buff.append(Formatting.fill(ch, colWidth));
            }
            // terminate section
            buff.append(' ');
            result.add(buff.toString());
        }
        return result;

    } /* genTopBotLine */

    /**
     *
     * @return List of strings, one for each horizontal section of the row.
     *
     ***********************************************************************
     */
    private LinkedList<String> genRowDelim(
        List<Integer> colsPerSect,
        int maxWidth,
        char ch)
    {
        LinkedList<String> result = new LinkedList<>();

        ListIterator<TableColWidthInfo> widthIterator =
            mColWidthInfo.listIterator();

        // render the row-delim for this each column into sections of lines

        for (int sectColCnt : colsPerSect)
        {
            StringBuilder buff = new StringBuilder();
            buff.append('|');

            // Add columns to this section
            for (int colCnt = 0; sectColCnt > colCnt; ++colCnt)
            {
                if (0 != colCnt)
                {
                    // end prev column delim
                    buff.append('+');
                }
                TableColWidthInfo widthInfo = widthIterator.next();
                int colWidth =
                    widthInfo.getContentWidth(maxWidth)
                    + widthInfo.getPaddingAmount();

                buff.append(Formatting.fill(ch, colWidth));
            }
            // terminate section
            buff.append('|');
            result.add(buff.toString());
        }
        return result;
    } /* genRowDelim */

    /**
     * Renders a row of table cell information.
     *
     * @param cellInfo {@link List} of {@link TableCellContentInfo}
     *      representing the cell content for each column in the row.
     *
     * @param colsPerSect {@link List} if integers defining the number of
     *      columns to render in each horizontal section being rendered.
     *
     * @param maxWidth Maximum number of characters allowed per ?.
     *
     * @return {@link Row} of rendered information.
     *
     ***********************************************************************
     */
    private Row renderRow(
        List<TableCellContentInfo> cellInfo,
        List<Integer> colsPerSect,
        int maxWidth)
    {
        Row result = new Row(colsPerSect);

        ListIterator<TableColWidthInfo> widthIterator =
            mColWidthInfo.listIterator();
        LinkedList<TableCellRenderer> rowRenderer = new LinkedList<>();
        int reqLineCount = 0;

        for (TableCellContentInfo thisCellInfo : cellInfo)
        {
            if (thisCellInfo.getColSpan() > 1)
            {
                throw new RuntimeException(
                    "Spanning multiple columns not yet supported.");
            }
            rowRenderer.add(
                new TableCellRenderer(widthIterator.next(), thisCellInfo));
            int thisLineCount =
                rowRenderer.getLast().getMinLineCount(maxWidth);
            if (thisLineCount > reqLineCount)
            {
                reqLineCount = thisLineCount;
            }
        }
        // add any needed trailing blank cells
        while (widthIterator.hasNext())
        {
            rowRenderer.add(
                new TableCellRenderer(
                    widthIterator.next(), TableCellContentInfo.BLANK_CELL));
        }
        //System.out.println(" rLC=" + Integer.toString(reqLineCount));

        //boolean isFirst = true;

        // Add columns to this row
        //for (int colCnt = 0; sectColCnt > colCnt; ++colCnt)
        for (TableCellRenderer cellRenderer : rowRenderer)
        {
            List<String> cellLines =
                cellRenderer.getPaddedCellLines(reqLineCount, maxWidth);
            /*
            // append cell right delim
            cellLines = PlainTextFormatter.appendToEach(cellLines, "|");

            //if (sectionLines.isEmpty())
            if (isFirst)
            {
                // prefix with start of section line
                cellLines = PlainTextFormatter.prefixEach(cellLines, "|");
                //Add this column to new section
                //sectionLines.add(cellLines);
                isFirst = false;
            }
            */
            result.addColumn(cellLines);
        }
        return result;

    } /* renderRow */

    /* *
     *
     ***********************************************************************
     * /
    private static List<String> appendColumn(
        List<String> sectionLines, List<String> columnLines)
    {
        List<String> result = new LinkedList<>();
        ListIterator<String> colItt = columnLines.listIterator();
        ListIterator<String> sectItt = sectionLines.listIterator();

        while (colItt.hasNext() && sectItt.hasNext())
        {
            String sectLine = sectItt.next();
            result.add(sectLine.concat(colItt.next()));
        }
        if (colItt.hasNext())
        {
            dumpLines("Concat lines", result);
            dumpLines("Column lines", columnLines);
            throw new RuntimeException("Column has more lines than section");
        }
        if (sectItt.hasNext())
        {
            dumpLines("Section lines", sectionLines);
            dumpLines("Concat  lines", result);
            throw new RuntimeException("Section has more lines than column");
        }
        return result;
    } /* appendColumn */

    /**
     * Prints a given set of lines to STDOUT.
     *
     * @param label {@link String} to prefix the output with.
     *
     * @param lines {@link List} of {@link String} instances to be written,
     *      one per line of output.
     *
     ***********************************************************************
     */
    private static void dumpLines(String label, List<String> lines)
    {
        System.out.println(label + ":");
        for (String thisLine : lines)
        {
            System.out.println("    '" + thisLine + "'");
        }
    }

    /**
     *
     ***********************************************************************
     */
    /* not needed? ***
    private List<String> renderCellContent(
        TableCellContentInfo cellInfo, List<Integer> colsPerSect, int width)
    {
        LinkedList<String> result = new LinkedList<>();

        ParagraphFormatter formatter = new ParagraphFormatter(width);
        List<String> formattedContent =
            formatter.formatParagraph(cellInfo.getContent());
        result = later(formattedContent);

        return result;

    } /* renderCellInfo */

    /**
     * Converts formatted table output into a text string formatted for
     * printing.
     * <p>
     *
     * This expects that the formatted table dimensions is compatible with the
     * dimensions of the page.
     *
     * </p>
     * @param formattedTable Output from the {@link #getFormattedTable} method.
     * @param pageDims Dimensions for the printed page.
     *
     * @return String containing the text to be printed.
     *
     ***********************************************************************
     */
    public String createPrinterText(
        List<List<String>> formattedTable, RectDimInt pageDims)
    {
        StringBuilder buff = new StringBuilder();

        for (List<String> thisPage : formattedTable)
        {
            // Terminate each line that has room
            List<String> lines =
                PlainTextFormatter.appendToEach(
                    thisPage, '\n', pageDims.getWidth());
            // Concatenate lines onto page without and delimiters
            buff.append(PlainTextFormatter.concatenate(lines, "", ""));
            // Terminate age is needed
            if (lines.size() < pageDims.getHeight())
            {
                buff.append('\f');
            }
        }
        return buff.toString();
    } /* createPrinterText */

    /**
     * Converts formatted table output into a text string formatted for
     * displaying to a user, or saving to a file.
     * <p>
     *
     * Display, or file, formatting requires each line to be terminated.
     * When ther printout is 2-up or 4-up, two page lines need to be output
     * per display line.  This method will separate those lines by a pair of
     * spaces.  Likewise, pages will be separated using a pair of blank
     * lines because text displays do not usually support formfeed
     * characters.
     *
     * </p><p>
     *
     * Note that this formatting method looks the same for both 2-up dnd
     * 4-up output.  Therefore, only a 2-up flag is needed.
     *
     * </p>
     * @param formattedTable Output from the {@link #getFormattedTable} method.
     * @param isTwoUp Set true when priview is for  2-up or 4-up output, false
     *      for single-page output.
     *
     * @return String to be displayed.
     *
     ***********************************************************************
     */
    public String createPrintPreview(
        List<List<String>> formattedTable, boolean isTwoUp)
    {
        StringBuilder buff = new StringBuilder();
        final String pageDelim = "\n\n";
        final String lineDelim = "  ";
        List<String> pageLines = null;
        /*
        System.out.println(
            "  tf.cPP(ftsz=" + Integer.toString(formattedTable.size())
            + ", 2up=" + Boolean.toString(isTwoUp)
            + ")"
            ); //*/

        for (List<String> thisPage : formattedTable)
        {
            if ((null == pageLines) && (0 != buff.length()))
            {
                // start new page
                buff.append(pageDelim);
            }
            if (!isTwoUp)
            {
                // simply terminate each line and append result.
                buff.append(
                    PlainTextFormatter.concatenate(thisPage, "", "\n"));
            }
            else
            {
                if (null == pageLines)
                {
                    // start new page
                    pageLines = new LinkedList<String>();
                    for (String thisLine : thisPage)
                    {
                        pageLines.add(thisLine);
                    }
                }
                else
                {
                    // create second half of the page
                    ListIterator<String> it = pageLines.listIterator();
                    final int prevPageWidth = pageLines.get(0).length();

                    for (String thisLine : thisPage)
                    {
                        String prevLine = null;
                        if (it.hasNext())
                        {
                            prevLine = it.next();
                        }
                        else
                        {
                            // ran out of prev lines
                            prevLine =
                                Formatting.fill(' ', prevPageWidth);
                        }
                        buff.append(prevLine + lineDelim + thisLine + "\n");
                    }
                    // append any remaining lines from previous page
                    while (it.hasNext())
                    {
                        buff.append(it.next() + "\n");
                    }
                    pageLines = null;
                }
            } // end if isTwoUp else
        } // end for each page
        return buff.toString();
    } /* createPrintPreview */

    /**
     * Creates column widths if they do not already exist.
     * <p>
     *
     * Column widths are initially set to minimum and then expanded if there
     * is room without exceeding the maximum width of the table.
     *
     * </p>
     * @param maxWidth Maximum width allowed for the table.
     *
     ***********************************************************************
     */
    private void createColWidths(int maxWidth)
    {
        //List<ColContentWidthInfo> mColContentWidthInfo = null;
        //LinkedList<TableColWidthInfo> mColWidthInfo
        if (mIsColWidthInfoCleared)
        {
            collectContentCounts();
            assignContentWidthInfo();

            // Start with count of columns and delims
            int colCount = mColContentWidthInfo.size();
            int delimCount = 1 + colCount;
            /*
             * Any column that contains a URL can easily have a word larger
             * than half a page, or even an entire page.  Therefore, such
             * instances are totalled separately to see if they can be split
             * to make the table fit into the allotted width.
             */
            // maximum width of a column is table width plus side delims
            int maxColWidth = maxWidth-2;
            // min size is total of max word sizes
            int minWidthTotal = 0;
            int reqWidthTotal = 0;
            int expWidthTotal = 0;

            for (TableColWidthInfo thisColInfo : mColWidthInfo)
            {
                int reqWidth =
                    limitedVal(thisColInfo.getRequestedWidth(), maxColWidth);

                if (0 != reqWidth)
                {
                    reqWidthTotal += reqWidth;
                    minWidthTotal += reqWidth;
                    expWidthTotal += reqWidth;
                }
                else
                {
                    minWidthTotal +=
                        limitedVal(
                            thisColInfo.getMinContentWidth(), maxColWidth);
                    expWidthTotal += thisColInfo.getContentWidth(maxColWidth);
                }
                if (expWidthTotal > maxColWidth)
                {
                    if (minWidthTotal <= maxColWidth)
                    {
                        // There is room to dial things back
                        
                    }
                }
            }
        }
    } /* createColWidths */

    /**
     * Limits a value to a given maximum.
     *
     * @param val Value to be limited.
     * @param maxVal Maximum allowed value.
     * @return Value or its maximum, whichever is the lesser.
     *
     ***********************************************************************
     */
    private int limitedVal(int val, int maxVal)
    {
        int result = ((maxVal > val) ? val : maxVal);

        return result;
    } /* limitedVal */

    /**
     * Creates counts of column contents needed in order to determine the
     * widths of the columns.  This is safe to call at any time since it
     * do nothing if counts already exist.
     *
     ***********************************************************************
     */
    private void collectContentCounts()
    {
        if (null == mColContentWidthInfo)
        {
            mColContentWidthInfo = new LinkedList<>();
            
            for (List<TableCellContentInfo> thisRow : getHeadingInfo())
            {
                collectContentSizeInfo(thisRow);
            }
            for (List<TableCellContentInfo> thisRow : getContentInfo())
            {
                collectContentSizeInfo(thisRow);
            }
        }
    } /* collectContentCounts */

    private void assignContentWidthInfo()
    {
        int i = 0;
        for (ColContentWidthInfo contentInfo : mColContentWidthInfo)
        {
            if (mColWidthInfo.size() - 1 < i)
            {
                mColWidthInfo.add(new TableColWidthInfo());
            }
            TableColWidthInfo widthInfo = mColWidthInfo.get(i);
            widthInfo.setContentWidths(
                contentInfo.getMaxWidth(), contentInfo.getMinWidth());
            ++i;
        }
        mIsColWidthInfoCleared = false;

    } /* assignContentWidthInfo */

    /**
     * Collects content size information for a given set of row cell info.
     *
     *
     * @param colInfo Collection of {@link TableCellContentInfo} containing
     *      cell info for a row.
     *
     ***********************************************************************
     */
    private void collectContentSizeInfo(
        Collection<TableCellContentInfo> colInfo)
    {
        int i = 0;
        for (TableCellContentInfo thisCellInfo : colInfo)
        {
            thisCellInfo.ensurePositiveColSpan();
            final int colSpan = thisCellInfo.getColSpan();
            final String thisString = thisCellInfo.getContent();

            MinMaxCollector<Integer> wordSizeCollector =
                new MinMaxCollector<Integer>(Integer.MAX_VALUE, -1);
            for (String thisWord : thisString.split("[ \t\n]+"))
            {
                wordSizeCollector.consider(
                    colSpanWidth(thisWord.length(), colSpan));
            }
            MinMaxCollector<Integer> lineSizeCollector =
                new MinMaxCollector<Integer>(Integer.MAX_VALUE, -1);
            for (String thisLine : thisString.split("[n]+"))
            {
                lineSizeCollector.consider(
                    colSpanWidth(thisLine.length(), colSpan));
            }

            for (int j = 0; colSpan > j; ++i, ++j)
            {
                if (mColContentWidthInfo.size() - 1 < i)
                {
                    mColContentWidthInfo.add(new ColContentWidthInfo());
                }
                ColContentWidthInfo widthInfo = mColContentWidthInfo.get(i);
                widthInfo.considerLineVals(lineSizeCollector);
                widthInfo.considerWordVals(wordSizeCollector);
                //++i;
            }
        }
    } /* collectContentSizeInfo */

    /**
     * Computes single-column contribution of a cell width quantity.
     * <p>
     *
     * When cell spans multiple columns, it only contributes a portion of
     * its content to each column it occupies.
     *
     * </p>
     * @param val Width value to spread across columns.
     * @param colSpan Number of colums being spanned.
     * @return Per-column width contribution.
     *
     ***********************************************************************
     */
    private static int colSpanWidth(int val, int colSpan)
    {
        int result = val / colSpan;
        // Ignore any remainder because it is covered by column dividers
        // However, a minimum of 1 should be returned
        if (0 >= result)
        {
            result = 1;
        }
        return result;
    }

    /**
     * Method to clear information counts from content; also calls
     * {@link #clearColWidths}.
     * <p>
     *
     * This is automatically called whenever new information is added to the
     * table.  It exists in case it is needed by a child class.
     *
     * </p>
     ***********************************************************************
     */
    protected void clearContentCounts()
    {
        clearColWidths();
        if (null != mColContentWidthInfo)
        {
            mColContentWidthInfo.clear();
        }
        mColContentWidthInfo = null;

    } /* clearContentCounts */

    //List<List<List<String>>> vertGroups = new LinkedList<>();
    //List<List<String>> horizGroup = new LinkedList<>();

    /*
    private void appendLine(List<String> dest, String val)
    {
        dest.add(val);
    } /* appendLine * /

    private void appendHorizLine(List<List<String>> dest, List<String> val)
    {
        ListIterator<String> valItt = val.listIterator();
        for (List<String> thisDest : dest)
        {
            thisDest.add(valItt.next());
        }
    } /* appendHorizLine * /

    private void appendRowLines(
        List<List<List<String>>> dest, List<List<String>> val)
    {
        ListIterator<List<String>> valItt = val.listIterator();
        for (List<List<String>> thisDest : dest)
        {
            appendHorizLine(thisDest, valItt.next());
        }
    } /* appendRowLines */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void newInfoAdded()
    {
        clearContentCounts();
    } /* newInfoAdded */
}
