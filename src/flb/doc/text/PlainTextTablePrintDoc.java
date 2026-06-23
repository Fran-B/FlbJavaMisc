/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250325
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

import java.util.List;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.SimpleDoc;
import javax.swing.JComponent;

import flb.data.GenericDataContainer;
import flb.doc.TableDocPrefsMgr;
import flb.print.PaperSizeEnum;
import flb.print.PrinterDialog;
import flb.print.PrintDocument;
import flb.util.RectDimInt;

/**
 * Plain text print document for a document that only contains a table.
 *
 *
 ***************************************************************************
 */
public class PlainTextTablePrintDoc
    extends PlainTextStringPrintDoc
    //implements PrintDocument
{
    private final TableFormatter mFormatter;
    //private boolean mWidthFirst = true;
    //private boolean mRepeatHeadings = true;
    private TableDocPrefsMgr mTablePrefs;

    /**
     * Constructor for class PlainTextTablePrintDoc
     *
     * Creates document that prints "width first" and "repeats headings".
     *
     * @param formatter {@link TableFormatter} containing the table info.
     *
     * @param docPrefs {@link GenericDataContainer} containing the document
     *      formatting preferences.
     *
     ***********************************************************************
     */
    public PlainTextTablePrintDoc(
        TableFormatter formatter, GenericDataContainer docPrefs)
    {
        super(docPrefs);
        mTablePrefs = new TableDocPrefsMgr(docPrefs);
        mFormatter = formatter;
        //this(formatter, true, true);

    } /* PlainTextTablePrintDoc */

    /* *
     * Full constructor for class PlainTextTablePrintDoc
     *
     * Creates document that prints "width first" and "repeats headings".
     *
     * @param formatter {@link TableFormatter} containing the table info.
     *
     * @param widthFirst Set true to have pages contain overflow columns
     *      before overflow rows; false to print rows first.
     *
     * @param repeatHeadings Set true to have pages with additonal rows
     *      also contain column headings.
     *
     ***********************************************************************
     * /
    public PlainTextTablePrintDoc(
        TableFormatter formatter, boolean widthFirst, boolean repeatHeadings)
    {
        mFormatter = formatter;
        mWidthFirst = widthFirst;
        mRepeatHeadings = repeatHeadings;

    } /* PlainTextTablePrintDoc */

    /**
     * Returns the {@link TableFormatter} being used to format the table.
     *
     * @return {@link TableFormatter} in use.
     *
     ***********************************************************************
     */
    protected TableFormatter getFormatter()
    {
        return mFormatter;
    } /* getFormatter */

    /**
     * Determines if the 'Repeat Headings' flag is set.
     *
     * @return True if the 'Repeat Headings' flag is set.
     *
     ***********************************************************************
     */
    public boolean isRepeatHeadings()
    {
        return mTablePrefs.getRepeatHeadings();
    } /* isRepeatHeadings */

    /**
     * Deterines if the 'Width First' flag is set.
     *
     * @return True if the 'Width First' flag is set.
     *
     ***********************************************************************
     */
    public boolean isWidthFirst()
    {
        return mTablePrefs.getWidthFirst();
    } /* isWidthFirst */

    /**
     * Sets the value of the 'Repeat Headings' flag.
     *
     * @param newVal New flag value to set.
     *
     ***********************************************************************
     */
    public void setRepeatHeadings(boolean newVal)
    {
        mTablePrefs.setRepeatHeadings(newVal);
    } /* setRepeatHeadings */

    /**
     * Sets the value of the 'Width First' flag.
     *
     * @param newVal New flag value to set.
     *
     ***********************************************************************
     */
    public void setWidthFirst(boolean newVal)
    {
        mTablePrefs.setWidthFirst(newVal);
    } /* setWidthFirst */

    /** {@inheritDoc} */
    public String getPreviewText(PrinterDialog printDialog)
    {
        String result = "Not available";

        //boolean isMultiUp = (printDialog.getPagesPerSheet() > 1);
        RectDimInt pageDims = getPageDims(printDialog);
        if (null != pageDims)
        {
            List<FormattedDocPage> pages =
                mFormatter.getFormattedTable(
                    pageDims, isWidthFirst(), isRepeatHeadings());
            PrintPreviewHtmlBuilder builder =
                new PrintPreviewHtmlBuilder(
                    this.getPagesPerSheet(printDialog),
                    this.getPresentationDirection(printDialog));
            builder.addPages(pages);
            result = builder.getPreviewHtml(pageDims);
        }
        return result;
    } /* getPreviewText */

    /** {@inheritDoc} */
    protected String getPrinterText(PrinterDialog printDialog)
    {
        String result = null;
        RectDimInt pageDims = getPageDims(printDialog);
        if (null != pageDims)
        {
            /* ** Old Way
            result =
                mFormatter.createPrinterText(
                    mFormatter.getFormattedTable(
                        pageDims, mWidthFirst, mRepeatHeadings),
                    pageDims);
             ** */
            // new way
            List<FormattedDocPage> pages =
                mFormatter.getFormattedTable(
                    pageDims, isWidthFirst(), isRepeatHeadings());
            result = createPrinterText(pages, pageDims);
        }
        return result;

    } /* getPrinterText */

    /** {@inheritDoc} */
    public JComponent getPreviewDocControls(PrinterDialog printDialog)
    {
        return new PlainTextTablePrintPreviewCtlPanel(this);

    } /* getPreviewDocControls */

}
