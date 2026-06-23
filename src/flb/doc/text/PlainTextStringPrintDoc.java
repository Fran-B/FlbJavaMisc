/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250401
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
import java.util.Map;
import javax.swing.JComponent;
//import javax.swing.JDialog;

import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.SimpleDoc;

//import flb.doc.DocPrefsMgr;
import flb.data.GenericDataContainer;
import flb.data.GenericDataValue;
import flb.doc.GeneralDocPrefsMgr;
//import flb.doc.GeneralDocPrefsEnum;
import flb.doc.MarginIdEnum;
import flb.print.PaperSizeEnum;
import flb.print.PresentationDirectionEnum;
import flb.print.PrinterDialog;
import flb.print.PrintDocument;
import flb.print.PrintPrefsMgr;
import flb.print.PageOrientationEnum;
import flb.util.RectDimInt;

/**
 * Abstract plain-text {@link PrintDocument} that expects a String can
 * contain the entire document.
 * <p>
 *
 * This provides a few simple method implementations that reduce the effort
 * required of actual implementatins.
 *
 * </p>
 ***************************************************************************
 */
public abstract class PlainTextStringPrintDoc implements PrintDocument
{
    private final GeneralDocPrefsMgr mDocPrefs;
    private PlainTextStringPrintPreviewDialog mPreviewDlg = null;

    /**
     * Constructor for class PlainTextStringPrintDoc
     *
     * @param docPrefs {@link GenericDataContainer} containing document
     *      preferences.
     *
     ***********************************************************************
     */
    public PlainTextStringPrintDoc(GenericDataContainer docPrefs)
    {
        mDocPrefs = new GeneralDocPrefsMgr(docPrefs);
    } /* PlainTextStringPrintDoc */

    /** {@inheritDoc} */
    public DocFlavor getFlavor()
    {
        return
            new DocFlavor("text/plain; charset=utf-16", "java.lang.String");

    } /* getFlavor */

    /** {@inheritDoc} */
    public Doc getPrintDoc(PrinterDialog printDialog)
    {
        Doc result = null;
        String printText = getPrinterText(printDialog);
        if (null != printText)
        {
            result = new SimpleDoc(printText, getFlavor(), null);
        }
        return result;

    } /* getPrintDoc */

    /** {@inheritDoc} */
    public void showPreview(PrinterDialog printDialog)
    {
        mPreviewDlg =
            new PlainTextStringPrintPreviewDialog(this, printDialog);
        mPreviewDlg.setVisible(true);
        mPreviewDlg = null;
    } /* showPreview */

    /** {@inheritDoc} */
    public void refreshPreview()
    {
        if (null == mPreviewDlg)
        {
            throw new RuntimeException(
                "Cannot refresh preview not in progress.");
        }
        mPreviewDlg.refreshPreviewText();
    } /* showPreview */

    /**
     * Gets the text to send to the printer.
     * <p>
     *
     * It is expected that the user will be informed of the reason before
     * this method returns null.
     *
     * </p>
     * @param printDialog {@link PrinterDialog} that contains user print
     *      selections.
     *
     * @return String containing the formatted document text for printing.
     *      May return null if printer selections are not compatible.
     *
     ***********************************************************************
     */
    protected abstract String getPrinterText(PrinterDialog printDialog);

    /**
     * Creates the text to display in a print preview text area.
     * <p>
     *
     * It is expected that the user will be informed of the reason before
     * this method returns null.
     *
     * </p>
     * @param printDialog {@link PrinterDialog} that contains user print
     *      selections.
     *
     * @return String containing the formatted document text for display.
     *      May return null if printer selections are not compatible.
     *
     ***********************************************************************
     */
    public abstract String getPreviewText(PrinterDialog printDialog);

    /**
     * Gets the document-specific preview controls.
     * <p>
     *
     * This allows the print preview dialog to contain document-specific
     * print controls.  The supplied default implementation returns null
     * so that this need not be implemented by documents that have none.
     *
     * </p>
     * @param printDialog {@link PrinterDialog} that contains user print
     *      selections.
     * @return {@link JComponent} that contains any desired controls.
     *
     ***********************************************************************
     */
    public JComponent getPreviewDocControls(PrinterDialog printDialog)
    {
        return null;
    } /* getPreviewDocControls */

    /**
     * Gets the {@link PresentationDirectionEnum} identifying how to
     * order multiple pages on a single sheet of paper.
     *
     * This prioritized information from document preferences using
     * printer preferences only when needed preferences are not set at
     * the document level.
     *
     * @param printDialog {@link PrinterDialog} that contains user print
     *      selections, such as paper size, orientation, etc.
     * @return {@link PresentationDirectionEnum} to use; null when none set.
     *
     ***********************************************************************
     */
    public PresentationDirectionEnum getPresentationDirection(
        PrinterDialog printDialog)
    {
        PresentationDirectionEnum result =
            mDocPrefs.getPresentationDirection();

        if (null == result)
        {
            PrintPrefsMgr printerPrefs = printDialog.getPrintPrefs();

            if (null != printerPrefs)
            {
                result = printerPrefs.getPresentationDirection();
            }
        }
        return result;
        
    } /* getPresentationDirection */

    /**
     * Gets the number of document pages to print per sheet of paper.
     *
     * This prioritized information from document preferences using
     * printer preferences only when needed preferences are not set at
     * the document level.
     *
     * @param printDialog {@link PrinterDialog} that contains user print
     *      selections, such as paper size, orientation, etc.
     * @return The number of document pages to print per sheet of paper.
     *
     ***********************************************************************
     */
   public int getPagesPerSheet(PrinterDialog printDialog)
    {
        int result = 1;

        Integer pps = mDocPrefs.getPagesPerSheet();
        if (null == pps)
        {
            PrintPrefsMgr printerPrefs = printDialog.getPrintPrefs();

            if (null != printerPrefs)
            {
                pps = printerPrefs.getPagesPerSheet();
            }
        }
        if (null != pps)
        {
            result = pps;
        }
        return result;
    } /* getPagerPerSheet */

    /**
     * Gets the dimensions of the selected printer page based on
     * orientation and margins.
     *
     * This prioritized information from document preferences using
     * printer preferences only when needed preferences are not set at
     * the document level.
     *
     * @param printDialog {@link PrinterDialog} that contains user print
     *      selections, such as paper size, orientation, etc.
     * @return {@link RectDimInt} containing the page dimensions.
     *
     ***********************************************************************
     */
    public RectDimInt getPageDims(PrinterDialog printDialog)
    {
        RectDimInt result = null;
        PrintPrefsMgr printerPrefs = printDialog.getPrintPrefs();

        try
        {
            PaperSizeEnum paperSize = getPaperSize(printerPrefs);

            if (null == paperSize)
            {
                printDialog.informUser("Paper selection is required.");
            }
            else
            {
                result = getPageDims(paperSize, isPortrait(printerPrefs));
                Map<MarginIdEnum, Integer> margins = mDocPrefs.getMargins();

                if (null != margins)
                {
                    int marginTotal =
                        margins.get(MarginIdEnum.TOP)
                        + margins.get(MarginIdEnum.BOTTOM);
                    if (0 < marginTotal)
                    {
                        if (result.getHeight() <= marginTotal)
                        {
                            printDialog.informUser(
                                "Ignoring margins that exceed paper height; ("
                                + Integer.toString(marginTotal)
                                + " > "
                                + Integer.toString(result.getHeight())
                                + ")");
                        }
                        else
                        {
                            result.setHeight(result.getHeight() - marginTotal);
                        }
                    }
                    marginTotal =
                        margins.get(MarginIdEnum.LEFT)
                        + margins.get(MarginIdEnum.RIGHT);
                    if (0 < marginTotal)
                    {
                        if (result.getWidth() <= marginTotal)
                        {
                            printDialog.informUser(
                                "Ignoring margins that exceed paper width; ("
                                + Integer.toString(marginTotal)
                                + " > "
                                + Integer.toString(result.getWidth())
                                + ")");
                        }
                        else
                        {
                            result.setWidth(result.getWidth() - marginTotal);
                        }
                    }
                }
            }
        }
        catch (Exception ex)
        {
            printDialog.informUser(
                "Unable to obtain page dimensions. "
                + ex.toString());
        }
        return result;
    } /* getPageDims */

    /*
     * Obtains paper size selected prioritized from document preferences
     * then printer preferences.
     */
    private PaperSizeEnum getPaperSize(PrintPrefsMgr printerPrefs)
    {
        PaperSizeEnum result = mDocPrefs.getPaperSize();

        if ((null == result) && (null != printerPrefs))
        {
            result = printerPrefs.getPaperSize();
        }
        return result;
    }
    /*
     * Determines if page orientation is portrait or not prioritized
     * from document preferences then printer preferences.
     *
     * Defaults to true when both are not set.
     */
    private boolean isPortrait(PrintPrefsMgr printerPrefs)
    {
        boolean result = true; // assumed default
        PageOrientationEnum orientation = mDocPrefs.getOrientation();

        if ((null == orientation) && (null != printerPrefs))
        {
            orientation = printerPrefs.getOrientation();
        }
        if (null != orientation)
        {
            result = orientation.isPortrait();
        }
        return result;
    }

    private static RectDimInt getPageDims(
        PaperSizeEnum paperSize, boolean isPortrait)
    {
        RectDimInt result = null;
        if (null != paperSize)
        {
            try
            {
                PlainTextPageDims pageDims =
                    PlainTextPageDims.valueOf(paperSize.name());
                result = pageDims.getDims(!isPortrait);
            }
            catch (Exception ex)
            {
                System.out.println(ex.toString());
                throw new RuntimeException(
                    "Paper selection '"
                    + paperSize.name()
                    + "' not supported by Plain Text implementation.");
            }
        }
        return result;
    } /* getPageDims */

    /**
     * Gets the dimensions of the selected printer page based on
     * orientation.
     *
     * Takes page size and orientation from preferences when they exist,
     * otherwise they are taken from the supplied dialog.  Then any margins
     * from the preferences are applied to determine the rectanular
     * dimensions of the document print area.
     *
     * @param printDialog {@link PrinterDialog} that contains user print
     *      selections, such as paper size, orientation, etc.
     *
     * @param docPrefs {@link GenericDataContainer} containing the document
     *      formatting preferences.
     *
     * @return {@link RectDimInt} containing the page dimensions.
     *
     ***********************************************************************
     * OBEOLETE? /
    private static RectDimInt getPageDims(
        PrinterDialog printDialog, GenericDataContainer docPrefs)
    {
        RectDimInt result = null;
        PrintPrefsMgr printPrefs = printDialog.getPrintPrefs();

        try
        {
            if (null == docPrefs)
            {
                result = getPageDims(printPrefs);
            }
            else
            {
                DocPrefsMgr genPrefs = new DocPrefsMgr(docPrefs);
                PaperSizeEnum paperSize = genPrefs.getPaperSize();
                PageOrientationEnum orientation = genPrefs.getOrientation();

                if (null == paperSize)
                {
                    paperSize = printPrefs.getPaperSize();
                }

                if (null == orientation)
                {
                    orientation = printPrefs.getOrientation();
                }
                boolean isPortrait =
                    ((null == orientation) ? true // default
                     : orientation.isPortrait());

                result = getPageDims(paperSize, isPortrait);
            }
        }
        catch (Exception ex)
        {
            printDialog.informUser(
                "Unable to obtain paper dimensions. "
                + ex.toString());
        }
        return result;
    } /* getPageDims */

    /**
     * Converts a list of {@link FormattedDocPage} instances into a string
     * of text for delivery to a printer.
     *
     * @param pages List of {@link FormattedDocPage} instances to convert.
     * @param pageDims {@link RectDimInt} containing the document's page
     *      dimensions.
     *
     * @return {@link String} containing the {@code pages} text, formatted
     *      for printing withing the given {@code pageDims}.
     *
     ***********************************************************************
     */
    protected static String createPrinterText(
        List<FormattedDocPage> pages, RectDimInt pageDims)
    {
        StringBuilder buff = new StringBuilder();
        final int pageHeight = pageDims.getHeight();
        final int pageWidth = pageDims.getWidth();
        int prevPageLineCount = 0;

        for (FormattedDocPage thisPage : pages)
        {
            if ((0 < prevPageLineCount) && (pageHeight > prevPageLineCount))
            {
                buff.append('\f');
            }
            prevPageLineCount = thisPage.getLineCount();
            if (0 == prevPageLineCount)
            {
                buff.append('\f');
            }
            else
            {
                // ? problem is last line is short but page is full ?
                buff.append(thisPage.getPrinterText(pageWidth));
            }
        } // end for each page

        return buff.toString();
    } /* createPrinterText */
}
