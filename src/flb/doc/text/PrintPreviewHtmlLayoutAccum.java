/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250604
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

//import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;

import flb.print.PresentationDirectionEnum;
import flb.util.RectDimInt;
import flb.util.XmlBuilder;

/**
 * Print Priview Layout Accumulator for HTML text.
 * <p>
 *
 * A instance of this class can be used to accumulate plain-text formatted
 * document pages into a print-preview layout where one or more pages are to
 * be printed per sheet of paper.  The implementation assumes that multiple
 * document pages will be printed in a grid of rows and columns on a single
 * sheet of paper.
 *
 * </p>
 ***************************************************************************
 */
public class PrintPreviewHtmlLayoutAccum
{
    private LinkedList<PrinterLayoutPage> mPageSheets = new LinkedList<>();
    private final PresentationDirectionEnum mLayoutDir;
    private final RectDimInt mLayoutDims;
    private PrinterLayoutPage mCurSheet = null;

    /**
     * Renames {@link LinkedList} of {@link FormattedDocPage} instances to
     * improve code readability of code in the {@link PrinterLayoutPage}
     * class.  Each member of a "row" repressents a "document page" in a
     * "column" of that row on the paper.
     *
     ***********************************************************************
     */
    protected static class PrinterLayoutRow
        extends LinkedList<FormattedDocPage>
    {
        /**
         * Default constructor creates an empty layout.
         *******************************************************************
         */
        public PrinterLayoutRow()
        {
            super();
        }
    } /* class PrinterLayoutRow */

    /**
     * Implements the preview layout of document page(s) onto a single sheet
     * of printer paper.  This class will only accept the limited number of
     * document pages needed to fill all rows and columns of the layout.
     *
     ***********************************************************************
     */
    protected static class PrinterLayoutPage
    {
        private LinkedList<PrinterLayoutRow> mPageRows = new LinkedList<>();
        private final PresentationDirectionEnum mLayoutDir;
        private final int mColCount;
        private boolean mIsPageFull = false;
        private Iterator<PrinterLayoutRow> mRowItt = null;
        private PrinterLayoutRow mCurRow = null;

        /**
         * Constructor.
         *
         * @param layoutDir {@link PresentationDirectionEnum} identifying how
         *      multiple document pages will be printed per sheet of paper.
         *
         * @param layoutDims {@link RectDimInt} identifying the number of rows
         *      (height) and columns (width) of the layout.
         *
         *******************************************************************
         */
        public PrinterLayoutPage(
            PresentationDirectionEnum layoutDir, RectDimInt layoutDims)
        {
            mLayoutDir = layoutDir;
            mColCount = layoutDims.getWidth();
            final int rowCnt = layoutDims.getHeight();

            for (int i = 0; rowCnt > i; ++i)
            {
                mPageRows.add(new PrinterLayoutRow());
            }
            setFirstAddRow();
        } /* PrinterLayoutPage */

        /**
         * Determines if this page can accept another document page.
         *
         * @return True if this page can accept another document page,
         *      false otherwise.
         *
         *******************************************************************
         */
        public boolean isPageFull()
        {
            return mIsPageFull;
        }

        /**
         * Used to add another {@link FormattedDocPage} to this page layout.
         *
         * @param page {@link FormattedDocPage} instance to add.
         *
         * @return True if this page can accept another document page,
         *      false otherwise.
         *
         * @throws RuntimeException when this layout does not have room to
         *      add the page.
         *
         *******************************************************************
         */
        public boolean add(FormattedDocPage page)
            throws RuntimeException
        {
            if (mIsPageFull)
            {
                throw new RuntimeException("PrinterLayoutPage is complete.");
            }
            mCurRow.add(page);

            /* **** Debug output ****
            System.out.println("** PLP.add(page)");
            for (String thisLine : page)
            {
                System.out.println("'" + thisLine + "'");
            }
            System.out.println("*** stack-trace");
            Thread.dumpStack();
            System.out.println("****");
            // **** */

            if (mLayoutDir.isHorizFirst())
            {
                if (isCurRowFull())
                {
                    setNextAddRow();
                }
                // else add next to this row
            }
            else
            {
                setNextAddRow();
            }
            return isPageFull();

        } /* add */

        private boolean isCurRowFull()
        {
            return (mCurRow.size() >= mColCount);
        } /* isCurRowFull */

        /*
         * Sets next row to add pages to; potentially setting page-is-full.
         */
        private void setNextAddRow()
        {
            if (mRowItt.hasNext())
            {
                mCurRow = mRowItt.next();
            }
            else
            {
                setFirstAddRow();
            }
        } /* setNextAddRow */

        /*
         * Sets current row to first row to add pages to; potentially
         * setting page-is-full.
         */
        private void setFirstAddRow()
        {
            if (mLayoutDir.isTopToBottom())
            {
                mRowItt = mPageRows.iterator();
            }
            else
            {
                mRowItt = mPageRows.descendingIterator();
            }
            mCurRow = mRowItt.next();
            mIsPageFull = isCurRowFull();

        } /* setFirstAddRow */

        /**
         * Ensures that any unused space in this page layout is filled.
         * {@link #isPageFull} will return true after calling this method.
         *
         *******************************************************************
         */
        public void completePage()
        {
            if (!isPageFull())
            {
                while (!add(null));
            }
        } /* completePage */

        /**
         * Inserts the HTML representation for this page into a given
         * {@link XmlBuilder}.
         *
         * @param builder {@link XmlBuilder} to add HTML to.
         *
         *******************************************************************
         */
        public void insertPreviewHtmlContent(XmlBuilder builder)
        {
            Iterator<PrinterLayoutRow> rowIter = mPageRows.iterator();

            builder.pushOpenElement("table");

            for (PrinterLayoutRow curRow : mPageRows)
            {
                Iterator<FormattedDocPage> colIter =
                    (mLayoutDir.isLeftToRight()
                     ? curRow.iterator()
                     : curRow.descendingIterator()
                     );
                builder.pushOpenElement("tr");

                while (colIter.hasNext())
                {
                    insertPageTd(builder, colIter.next());
                }
                builder.popCurrentElement(); // tr
            }
            builder.popCurrentElement(); // table

        } /* insertPreviewHtmlContent */

        private static void insertPageTd(
            XmlBuilder builder, FormattedDocPage page)
        {
            String pageContent =
                ((null == page)
                 ? " "
                 : XmlBuilder.makeXmlCompatible(page.getPreviewText())
                 );

            /*
            if (null != page)
            {
                System.out.println("::: page-previewText :::");
                System.out.println(page.getPreviewText());
                System.out.println("::: XML Compat-Text :::");
                System.out.println(pageContent);
                System.out.println("::: end :::");
            }
            //*/

            builder.pushOpenElement("td");
            builder.addWholeElement("pre", pageContent);
            builder.popCurrentElement(); // td
        } /* insertPageTd */

    } /* class PrinterLayoutPage */


    /**
     * Constructor for class PrintPreviewHtmlLayoutAccum
     *
     * @param layoutDir {@link PresentationDirectionEnum} identifying how
     *      multiple document pages will be printed per sheet of paper.
     *
     * @param layoutDims {@link RectDimInt} identifying the number of rows
     *      (height) and columns (width) of the layout.
     *
     ***********************************************************************
     */
    public PrintPreviewHtmlLayoutAccum(
        PresentationDirectionEnum layoutDir, RectDimInt layoutDims)
    {
        mLayoutDir = layoutDir;
        mLayoutDims = layoutDims;
    } /* PrintPreviewHtmlLayoutAccum */

    /**
     * Adds a given page to this accumulated layout.
     *
     * @param page {@link FormattedDocPage} instance to add.
     *
     ***********************************************************************
     */
    public void addPage(FormattedDocPage page)
    {
        if (null == mCurSheet)
        {
            mCurSheet = new PrinterLayoutPage(mLayoutDir, mLayoutDims);
            mPageSheets.add(mCurSheet);
        }
        if (mCurSheet.add(page))
        {
            mCurSheet = null;
        }
    } /* addPage */

    /**
     * Adds all pages in the given collection.
     *
     * @param pages {@link Collection} of {@link FormattedDocPage} instances
     *      to add.
     *
     ***********************************************************************
     */
    public void addPages(Collection<FormattedDocPage> pages)
    {
        /*
        System.out.println(
            "PPHLA adding " + Integer.toString(pages.size()) + " pages.");
        //*/
        for (FormattedDocPage thisPage : pages)
        {
            addPage(thisPage);
        }
    } /* addPages */

    /**
     * Terminates the accumulation of pages onto the current sheet of paper.
     *
     ***********************************************************************
     */
    protected void terminateAccum()
    {
        if (null != mCurSheet)
        {
            mCurSheet.completePage();
            mCurSheet = null;
        }
    } /* terminteAccum */

    /**
     * Terminates the accumulation of pages onto the current sheet of paper,
     * and adds HTML for all accumulated pages to a given builder instance.
     *
     * @param builder {@link XmlBuilder} to add HTML to.
     *
     ***********************************************************************
     */
    public void insertPreviewHtmlContent(XmlBuilder builder)
    {
        boolean isFirst = true;
        terminateAccum();

        /*
        System.out.println(
            "PPHLA previewing " + Integer.toString(mPageSheets.size()) + " sheets.");
        //*/
        for (PrinterLayoutPage thisSheet : mPageSheets)
        {
            if (isFirst)
            {
                isFirst = false;
            }
            else
            {
                builder.addEmptyElement("br");
            }
            thisSheet.insertPreviewHtmlContent(builder);
        }
    } /* insertPreviewContent */

}
