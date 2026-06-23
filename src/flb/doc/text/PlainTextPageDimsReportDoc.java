/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250407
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

import flb.data.GenericDataContainer;
import flb.print.PaperSizeEnum;

/**
 * Plain-text document for reporting printer page dimensions.
 *
 * This creates a table of all supported plain-text page dimensions.
 *
 ***************************************************************************
 */
public class PlainTextPageDimsReportDoc extends PlainTextTablePrintDoc
{
    //private final TableFormatter mFormatter;

    /**
     * Default constructor for class PlainTextPageDimsReportDoc uses empty
     * document preferences.
     *
     ***********************************************************************
     */
    public PlainTextPageDimsReportDoc()
    {
        this(new GenericDataContainer());
    } /* PlainTextPageDimsReportDoc */

    /**
     * Constructor for class PlainTextPageDimsReportDoc
     *
     * @param docPrefs {@link GenericDataContainer} containing document
     *      preferences for the report table document.
     *
     ***********************************************************************
     */
    public PlainTextPageDimsReportDoc(GenericDataContainer docPrefs)
    {
        super(new TableFormatter(), docPrefs);
        fillTable();
    } /* PlainTextPageDimsReportDoc */

    private void fillTable()
    {
        TableFormatter mFormatter = getFormatter();
        mFormatter.addColHeadings(
            Arrays.asList("Enum", "Portrait", "Landscape", "Dimensions.....")
            );
        for (PlainTextPageDims thisPage : PlainTextPageDims.values())
        {
            String sizeDesc = "";
            try
            {
                PaperSizeEnum paperSize =
                    PaperSizeEnum.valueOf(thisPage.name());
                sizeDesc = paperSize.getDimensions(false);
            }
            catch (Exception ex)
            {
                // ignore
            }
            mFormatter.addRow(
                Arrays.asList(
                    thisPage.name(),
                    thisPage.getDims(false).toString(),
                    thisPage.getDims(true).toString(),
                    sizeDesc));
        }
    } /* fillTable */
}
