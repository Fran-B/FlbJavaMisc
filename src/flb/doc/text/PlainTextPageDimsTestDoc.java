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

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.LinkedList;
import java.util.NoSuchElementException;

import javax.swing.JDialog;

import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.SimpleDoc;

import flb.data.GenericDataContainer;
import flb.print.PaperSizeEnum;
import flb.print.PrinterDialog;
import flb.print.PrintDocument;
import flb.util.RectDimInt;
import flb.util.Formatting;

/**
 * Plain-text document for testing printer page dimensions.
 *
 * This creates a plain-text layout that fills the line and page length with
 * information that allows a user to see the print boundaries as well as
 * easily counting the number of characters per line and number of lines per
 * page.  The dimensions to work with are taken from the
 * {@link PrinterDialog} so it will work with any supported paper size.
 *
 ***************************************************************************
 */
public class PlainTextPageDimsTestDoc
    extends PlainTextStringPrintDoc
            //implements PlainTextFormatter
{
    private static final List<List<String>> DOCUMENTATION =
        Arrays.asList(
            Arrays.asList(
                "The first line of the test document begins with a pipe '|'"
                + " character, followed by four underscores, then the 'tens'"
                + " values for the horizontal ruler."
                , "This 'tens' ruler line is intentionally cut short in an"
                + " attempt to not overflow the page width."
                , "The pipe is first to help establish the upper edge of the"
                + " print area for the chosen paper."
                , "When a print line is expected to hold more than 100"
                + " characters, a zero is printed as the 100th character"
                + " on the 'tens' line."
                , "Consecutive underscores are printed to help determine"
                + " the expected minimum space between such characters."
                ),
            Arrays.asList(
                "The second line line of the test document contains the"
                + " character sequence '1234567890' repeated enough times"
                + " to ensure that the line overflows onto a 'THIRD Line'."
                , "This helps establish the total number of characters that"
                + " fit on a page line in the chosen orientation."
                ),
            Arrays.asList(
                "The fourth line begins with an underscore '_' followed by"
                + " a space and then the digit 4, then the sequence"
                + " ':tab:tab:tabtab::'."
                , "The leading underscore is there"
                + " to help establish the left edge of the"
                + " print area for the chosen paper."
                , "The digit marks the test's expected line number for the"
                + " user to verify."
                ),
            Arrays.asList(
                "The 'tab-colon' sequence on line fout is there to help"
                + " establish if/how the printer supports tab-stops."
                , "The first colon should certainly line up with column 4"
                + " of the print-ruler two lines above it."
                , "The second colon would then be expected at column 8."
                , "The position of the third colon, and last two, will depend"
                + " on the printer implementation."
                , "Not all printers implement tab characters."
                , "Those that do normally place tab stops either every 4 or 8"
                + " columns.  The last three colons are guaranteed to help"
                + " establish which convention the printer uses."
                )
            /*
            Arrays.asList(
                ""
                + " "
                , ""
                + " "
                )
            */
            );
    /**
     * Default constructor for class PlainTextPageDimsTestDoc
     *
     *
     ***********************************************************************
     */
    public PlainTextPageDimsTestDoc()
    {
        super(new GenericDataContainer());
        // nothing needed here
    } /* PlainTextPageDimsTestDoc */

    /* * {@inheritDoc} * /
    public void showPreview(PrinterDialog printDialog)
    {
        throw new RuntimeException("Preview not yet implemented");
        / *
        PlainTextTablePrintPreviewDialog preview =
            new PlainTextTablePrintPreviewDialog(this, printDialog);
        preview.setVisible(true);
        * /
    } /* showPreview */

    /* * {@inheritDoc} * /
    protected JDialog getPreviewDialog(PrinterDialog printDialog)
    {
    } /* getPreviewDialog */

    /** {@inheritDoc} */
    protected String getPrinterText(PrinterDialog printDialog)
    {
        String result = null;
        RectDimInt pageDims = getPageDims(printDialog);
        if (null != pageDims)
        {
            result = createPrinterText(pageDims);
        }
        return result;
    } /* getPrinterText */

    /** {@inheritDoc} */
    public String getPreviewText(PrinterDialog printDialog)
    {
        String result = null;
        RectDimInt pageDims = getPageDims(printDialog);
        if (null != pageDims)
        {
            result = createPreviewText(pageDims);
        }
        return result;
    } /* getPreviewText */

    /**
     * Creates text for a given set of rectangular dimensions.
     *
     * @param pageDims {@link RectDimInt} defining the dimensions of the
     *      print area to use.
     *
     * @return {@link String} representing plain-text printer document
     *      content.
     *
     ***********************************************************************
     */
    protected String createPrinterText(RectDimInt pageDims)
    {
        int docMaxWidth = getAvailDocWidth(pageDims);
        boolean docFits = isWideEnoughForDoc(docMaxWidth);
        List<String> docRect = null;
        if (docFits)
        {
            docRect = createDocumentationRect(docMaxWidth);
        }
        return getPrinterText(pageDims, docRect);
        
    } /* createPrinterText */

    /**
     * Create text for preview display.
     *
     * @param pageDims {@link RectDimInt} defining the dimensions of the
     *      print area to use.
     *
     * @return {@link String} representing plain-text printer document
     *      content to display.
     *
     ***********************************************************************
     */
    public String createPreviewText(RectDimInt pageDims)
    {
        int docMaxWidth = getAvailDocWidth(pageDims);
        boolean docFits = isWideEnoughForDoc(docMaxWidth);
        if (docFits)
        {
            // use preview width and doc on prev page.
            docMaxWidth = 80;
        }
        List<String> docRect = createDocumentationRect(docMaxWidth);
        String result = null;

        // assemble result
        if (docFits)
        {
            result = getPrinterText(pageDims, docRect);
        }
        else
        {
            StringBuilder buff = new StringBuilder();
            for (String thisLine : docRect)
            {
                buff.append(thisLine + "\n");
            }
            buff.append(
                "\n"
                + "----------------------------------------"
                + "\n\n");
            buff.append(getPrinterText(pageDims, null));
            buff.append("\n");
        }
        return result;

    } /* createPreviewText */

    private boolean isPageWideEnoughForDoc(RectDimInt pageDims)
    {
        int availWidth = getAvailDocWidth(pageDims);
        // require an arbitrary 40 chars
        return isWideEnoughForDoc(availWidth);
    } /* isPageWideEnoughForDoc */

    private boolean isWideEnoughForDoc(int docWidth)
    {
        return (40 <= docWidth);
    } /* isWideEnoughForDoc */

    private int getReqLineNumWidth(RectDimInt pageDims)
    {
        int lineNumWidth = Integer.toString(pageDims.getHeight()).length();
        if (2 > lineNumWidth)
        {
            // enforce a minimum of 2 columns
            lineNumWidth = 2;
        }
        return lineNumWidth;
    } /* getReqLineNumWidth */

    private int getAvailDocHeight(RectDimInt pageDims)
    {
        /*
         * Assume 3 lines for top ruler, plus tab-seq line and then a blank.
         * Also discount 10 lines for potential height overflow.
         */
        final int avoidCount = 3 + 2 + 10;
        int availHeight = pageDims.getHeight() - avoidCount;
        return availHeight;
    } /* getAvailDocHeight */

    private int getAvailDocWidth(RectDimInt pageDims)
    {
        /*
         * Assume a minimum of two columns for line number, plus four as a
         * margin for the documentation.  Also discount 30 for potential
         * width overflow.
         */
        final int avoidCount = getReqLineNumWidth(pageDims) + 4 + 30;
        int availWidth = pageDims.getWidth() - avoidCount;
        return availWidth;
    } /* getAvailDocWidth */

    private String getPrinterText(RectDimInt pageDims, List<String> docRect)
    {
        StringBuilder buff = new StringBuilder();
        Iterator<String> docIt =
            (null == docRect)
            ? new Iterator<String>()
                {
                    public boolean hasNext() 
                    {
                        return false;
                    }
                    public String next()
                    {
                        throw new NoSuchElementException();
                    }
                }
            : docRect.iterator();
        int pageWidth = pageDims.getWidth();
        int decadeCount = pageWidth / 10;

        if ((pageWidth % 10) < 5)
        {
            --decadeCount;
        }
        int pageHeight = pageDims.getHeight();
        int textHeight = pageHeight + 10;

        // First line = decade ruler
        String firstStr = "|____    1";
        String fillStr = Formatting.fill(' ', 9);
        buff.append(firstStr);
        for (int i = 2; i <= decadeCount; ++i)
        {
            String numStr = Integer.toString(i);
            buff.append(fillStr);
            buff.append(numStr.substring(numStr.length() - 1));
        }
        buff.append("\n");

        // Second ruler line
        decadeCount += 2;
        String decadeStr = "1234567890";
        for (int i = 0; i < decadeCount; ++i)
        {
            buff.append(decadeStr);
        }
        buff.append("\n");

        // Potential line 4
        buff.append("_ 4:\t:\t:\t\t::\n");

        // Potential line 5
        if (5 <= textHeight)
        {
            StringBuilder line = new StringBuilder();
            line.append("  5");
            if (16 <= pageWidth)
            {
                line.append(" WxH: ");
            }
            if (10 <= pageWidth)
            {
                line.append(" ");
                line.append(Integer.toString(pageWidth));
                line.append("x");
                line.append(Integer.toString(pageHeight));
            }
            line.append("\n");
            buff.append(line.toString());
        }

        // Remaining lines
        for (int i = 6; i <= textHeight; ++i)
        {
            String numStr = Integer.toString(i);
            int pfxWidth = 3 - numStr.length();

            for (int j = 0; j < pfxWidth; ++j)
            {
                buff.append(' ');
            }
            buff.append(numStr);

            if (docIt.hasNext())
            {
                buff.append("    ");
                buff.append(docIt.next());
            }
            buff.append("\n");
        }
        return buff.toString();
    } /* getPrinterText */

    private List<String> createDocumentationRect(int maxWidth)
    {
        List<String> result = new LinkedList<>();
        ParagraphFormatter paraFormatter = new ParagraphFormatter(maxWidth);
        BulletListFormatter listFormatter = new BulletListFormatter('*');

        for (List<String> thisSection : DOCUMENTATION)
        {
            boolean isFirst = true;
            listFormatter.clear();

            for (String thisEntry : thisSection)
            {
                if (isFirst)
                {
                    result.addAll(paraFormatter.formatParagraph(thisEntry));
                    isFirst = false;
                }
                else
                {
                    listFormatter.addItem(thisEntry);
                }
            }
            if (!listFormatter.isEmpty())
            {
                result.addAll(
                    flatten(listFormatter.getFormattedList(maxWidth)));
            }
        }
        return result;

    } /* createDocumentationRect */

    private List<String> flatten(List<List<String>> entryList)
    {
        List<String> result = new LinkedList<>();

        for (List<String> thisEntry : entryList)
        {
            result.addAll(thisEntry);
        }
        return result;
    }
}
