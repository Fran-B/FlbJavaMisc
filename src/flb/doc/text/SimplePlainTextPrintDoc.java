/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250526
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


//import javax.print.Doc;
//import javax.print.DocFlavor;
//import javax.print.SimpleDoc;
//import javax.swing.JComponent;

import flb.data.GenericDataContainer;
//import flb.data.GenericDataValue;

import flb.print.PaperSizeEnum;
import flb.print.PresentationDirectionEnum;
import flb.print.PrinterDialog;
//import flb.print.PrintDocument;
import flb.util.RectDimInt;

/**
 * Print Document for a document Simple Plain Text Document.
 *
 *
 ***************************************************************************
 */
public class SimplePlainTextPrintDoc
    extends PlainTextStringPrintDoc
{
    private final SimplePlainTextDocFormatter mFormatter;

    /**
     * Default constructor for class SimplePlainTextPrintDoc
     *
     * @param formatter {@link SimplePlainTextDocFormatter} containing the
     *      document info.
     *
     * @param docPrefs {@link GenericDataContainer} containing document
     *      preferences.
     *
     ***********************************************************************
     */
    public SimplePlainTextPrintDoc(
        SimplePlainTextDocFormatter formatter, GenericDataContainer docPrefs)
    {
        super(docPrefs);
        mFormatter = formatter;
    } /* SimplePlainTextPrintDoc */

    /** {@inheritDoc} */
    public String getPreviewText(PrinterDialog printDialog)
    {
        String result = "Not available";
        RectDimInt pageDims = getPageDims(printDialog);

        if (null != pageDims)
        {
            List<FormattedDocPage> pages =
                mFormatter.getFormattedDocPages(pageDims);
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
            List<FormattedDocPage> pages =
                mFormatter.getFormattedDocPages(pageDims);
            result = createPrinterText(pages, pageDims);
        }
        return result;

    } /* getPrinterText */

    /* * {@inheritDoc} * /
    public JComponent getPreviewDocControls(PrinterDialog printDialog)
    {
        return new PlainTextTablePrintPreviewCtlPanel(this);

    } /* getPreviewDocControls */

    private String createPrintPreviewText (
        List<FormattedDocPage> pages,
        RectDimInt pageDims,
        int numberUp,
        PresentationDirectionEnum layoutDir)
    {
        PrintPreviewHtmlBuilder builder =
            new PrintPreviewHtmlBuilder(numberUp, layoutDir);

        builder.addPages(pages);
        return builder.getPreviewHtml(pageDims);

    } /* createPrintPreviewText */

    private void setLayout(
        RectDimInt layoutDims,
        int normWidth, int normHeight, boolean isHorizFirst)
    {
        if (isHorizFirst)
        {
            layoutDims.setWidth(normWidth);
            layoutDims.setHeight(normHeight);
        }
        else
        {
            layoutDims.setWidth(normHeight);
            layoutDims.setHeight(normWidth);
        }
    } /* setLayout */
}
