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

import java.util.ArrayList;
import java.util.Collection;

/**
 * Implements the concept of a plain-text formatted document page.
 *
 * <p>
 *
 * A formatted "document page" is conceptually a list, or array, of lines of
 * text to be printed on the page.  The representation is therefore, a list
 * of strings where each string contains a properly sized line of text for
 * the page.  Said "text" must be prefixed with spaces to obtain the
 * expected indentation, but need not end with enough spaces to fill the
 * page width.
 *
 * </p><p>
 *
 * The representation of a "formatted page" is slightly different for the
 * printer than for preview since the preview requires a newline terminator
 * be applied to each line, whereas, the printer will not need a newline
 * when the line fills the entire page width.
 *
 * </p>
 ***************************************************************************
 */
public class FormattedDocPage extends ArrayList<String>
{
    /**
     * Constructs an empty page with a specified initial line count.
     *
     * @param initialCapacity The initial line count for the page.
     *
     * @throws IllegalArgumentException if the specified initial capacity is
     *       negative.
     *
     ***********************************************************************
     */
    public FormattedDocPage(int initialCapacity)
        throws IllegalArgumentException
    {
        super(initialCapacity);
    } /* FormattedDocPage */

    /**
     * Constructs a page containing lines from the specified collection in
     * the order returned by its iterator.
     *
     * @param lines Collection whose strings represent the formatted lines
     *      for this page.
     *
     * @throws NullPointerException if the specified collection is null.
     *
     ***********************************************************************
     */
    public FormattedDocPage(Collection<? extends String> lines)
        throws NullPointerException
    {
        super(lines);
    } /* FormattedDocPage */

    /**
     * Obtains the number of lines of text currently on this page.
     *
     * @return The number of lines of text currently on this page.
     *
     ***********************************************************************
     */
    public int getLineCount()
    {
        return this.size();
    } /* getLineCount */

    /**
     * Concatenates the lines of the page together with newline separators,
     * but without a terminating newline.
     *
     * @return String containing the formatted text for previewing the page.
     *
     ***********************************************************************
     */
    public String getPreviewText()
    {
        StringBuilder buff = new StringBuilder();

        for (String thisLine : this)
        {
            if (0 != buff.length())
            {
                buff.append("\n");
            }
            buff.append(thisLine);
        }
        return buff.toString();

    } /* getPreviewText */

    /**
     * Concatenates the lines of the page together with newline separators
     * when needed, but without a terminating newline or formfeed.
     *
     * Newlines are only appended to lines shorter than the given page width.
     *
     * @param pageWidth Number of characters required to fill a line on the
     *      page.
     *
     * @return String containing the formatted text for printing the page.
     *
     ***********************************************************************
     */
    public String getPrinterText(int pageWidth)
    {
        StringBuilder buff = new StringBuilder();
        boolean isNewlineNeeded = false;

        for (String thisLine : this)
        {
            if (isNewlineNeeded)
            {
                buff.append("\n");
            }
            buff.append(thisLine);
            isNewlineNeeded = thisLine.length() < pageWidth;
        }
        return buff.toString();

    } /* getPrinterText */

}
