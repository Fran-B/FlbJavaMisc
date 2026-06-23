/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250402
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

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Container for an item in a list.
 * <p>
 *
 * Generally, lists can be numbered or not, and a "list item" may contain
 * just text, or text that contains sub-list items.  This class exists to
 * provide an abstraction to contain all those possibilities.
 *
 * </p><p>
 *
 * The initial implementation only supports simple text.  However, it is
 * expected to be expanede over time to allow for more complexity.
 *
 * </p>
 ***************************************************************************
 */
public class ListItem
{
    /*
    class ItemMember
    {
    };*/

    private List<String> mParagraphs = new LinkedList<>();

    /**
     * Default constructor for empty ListItem.
     *
     ***********************************************************************
     */
    public ListItem()
    {
        // nothing needed here
    } /* ListItem */

    /**
     * Constructor for class ListItem using a single paragraph.
     *
     * @param text String containing the text for the item.
     *
     ***********************************************************************
     */
    public ListItem(String text)
    {
        addParagraph(text);
    } /* ListItem */

    /**
     * Constructor for class ListItem from a number of paragraphs.
     *
     * @param paragraphs Collection of strings each containing the text for
     *      a paragraph within the item.
     *
     ***********************************************************************
     */
    public ListItem(Collection<String> paragraphs)
    {
        addParagraphs(paragraphs);
    } /* ListItem */

    /**
     * Determines if this item is empty.
     *
     * @return True if this item is empty, false when not.
     *
     ***********************************************************************
     */
    public boolean isEmpty()
    {
        return mParagraphs.isEmpty();
    } /* isEmpty */

    /**
     * Adds a paragraph of text to this item.
     *
     * @param paragraph String containing pragraph of text to add.
     *
     ***********************************************************************
     */
    public void addParagraph(String paragraph)
    {
        mParagraphs.add(paragraph);
    } /* addParagraph */

    /**
     * Adds a number of paragraphs of text to this item.
     *
     * @param paragraphs Collection of strings each containing the text for
     *      a paragraph within the item.
     *
     ***********************************************************************
     */
    public void addParagraphs(Collection<String> paragraphs)
    {
        mParagraphs.addAll(paragraphs);
    } /* addParagraphs */

    /**
     * Creates the properly formatted text.
     * <p>
     *
     * Each paragraph in this item will be formatted to fit within the given
     * maximum-width.  Then the firstPfx will be concatenated to the
     * beginning of the first line and the otherPfx to any other lines in
     * the formatted text.  The firstPfx and otherPfx should be the same
     * length, but that is not required.  The maxWidth should only include
     * the space for text beyoud either prefix.
     *
     * </p>
     * @param maxWidth Maximum number of characters allowed for each line of
     *      the item.
     * @param firstPfx String containing the prefix for the first line.
     *      This is expected to contain the bullet or number of the item.
     * @param otherPfx String containing the prefix to use for each line
     *      other than the first one.
     *
     * @return List of lists of strings representing the groups of lines of
     *      text for the item.
     *
     ***********************************************************************
     */
    public List<List<String>> getFormattedItem(
        int maxWidth, String firstPfx, String otherPfx)
    {
        List<List<String>> result = new LinkedList<>();
        String pfxOne = firstPfx;

        ParagraphFormatter formatter = new ParagraphFormatter(maxWidth);

        for (String thisPara : mParagraphs)
        {
            List<String> para = formatter.formatParagraph(thisPara);
            List<String> newContent = new LinkedList<>();
            newContent.add(pfxOne + para.remove(0));
            pfxOne = otherPfx;
            newContent.addAll(PlainTextFormatter.prefixEach(para, otherPfx));
            result.add(newContent);
        }
        return result;

    } /* getFormattedItem */
}
