/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250603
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
import java.util.Collection;
//import java.util.List;

import flb.print.PresentationDirectionEnum;
import flb.util.RectDimInt;
import flb.util.XmlAttribute;
import flb.util.XmlBuilder;

/**
 * Converts a list of FormattedDocPage instances into HTML for printing
 * preview.
 *
 *
 ***************************************************************************
 */
public class PrintPreviewHtmlBuilder
{
    private final PrintPreviewHtmlLayoutAccum mAccum;
    
    /**
     * Constructor for class PrintPreviewHtml
     *
     * @param numberUp Number of document pages to print per printout sheet.
     * @param layoutDir {@link PresentationDirectionEnum} identifying how
     *      multiple document pages will be printed per sheet of paper.
     *
     ***********************************************************************
     */
    public PrintPreviewHtmlBuilder(
        int numberUp, PresentationDirectionEnum layoutDir)
    {
        RectDimInt layoutDims = null;

        switch (numberUp)
        {
        case 1:
            layoutDims = new RectDimInt(1, 1);
            break;
        case 2:
            layoutDims = new RectDimInt(2, 1);
            break;
        case 3:
        case 4:
            layoutDims = new RectDimInt(2, 2);
            break;
        case 5:
        case 6:
            layoutDims = new RectDimInt(3, 2);
            break;
        case 7:
        case 8:
        case 9:
            layoutDims = new RectDimInt(3, 3);
            break;
        case 10:
        case 11:
        case 12:
            layoutDims = new RectDimInt(4, 3);
            break;
        default:
            layoutDims = new RectDimInt(4, 4);
            break;
        }
        mAccum = new PrintPreviewHtmlLayoutAccum(layoutDir, layoutDims);

    } /* PrintPreviewHtmlBuilder */

    /**
     * Collects {@link FormattedDocPage} instances into this builder.
     *
     * @param pages List of {@link FormattedDocPage} instances to preview.
     *
     ***********************************************************************
     */
    public void addPages(Collection<FormattedDocPage> pages)
    {
        mAccum.addPages(pages);

    } /* addPages */

    /**
     * Gets the formatted HTML string for the preview display.
     *
     * @param docPageDims Dimensions of the document page.
     * @return String containing the HTML text for the document preview.
     *
     ***********************************************************************
     */
    public String getPreviewHtml(RectDimInt docPageDims)
    {
        XmlBuilder builder = new XmlBuilder();

        builder.append("<!DOCTYPE html>\n");
        builder.pushOpenElement("html", new XmlAttribute("lang", "en"));

        addHeadEle(builder);
        builder.pushOpenElement("body");

        mAccum.insertPreviewHtmlContent(builder);

        builder.popElements(2); // body, html

        return builder.toString();

    } /* getPreviewHtml */

    private void addHeadEle(XmlBuilder builder)
    {
        builder.pushOpenElement("head");
        builder.pushOpenElement("style");

        builder.append(
            Arrays.asList(
                "table {",
                "    margin: 0px;",
                "    border: none;",
                "    padding: 0px;",
                //"    background-color: LightGray;",
                "    background-color: Silver;",
                "}",
                "tr {",
                "    margin: 0px;",
                "    border: none;",
                "    padding: 0px;",
                "}",
                "td {",
                "    margin: 0px;",
                "    border: none;",
                "    padding: 0px 0.2em;",
                "}",
                "pre {",
                "    background-color: white;",
                /*
                 * xx-small is larger than 50%
                 * 50% is very readable
                 * 25% is barely readable
                 */
                //"    font-size: xx-small;",
                "    font-size: 50%;",
                "}"
            ));
        builder.popCurrentElement(); // style

        builder.addWholeElement("title", "Print Page Preview");
        builder.popCurrentElement(); // head
        
    } /* addHeadEle */
}
