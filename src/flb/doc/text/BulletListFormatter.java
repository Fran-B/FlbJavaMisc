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

//import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import flb.util.Formatting;

/**
 * Class for creating a formatted bullet-list.
 * <p>
 *
 * A bullet-list needs to fit into a "maximum width".  A single line
 * list item would typically be formatted as follows:
 *
 * </p>
 * <ul>
 *   <li>
 *     An optional indentation from the start of the preceeding paragraph.
 *   </li>
 *   <li>A "bullet character".</li>
 *   <li>Some amount of "offset space".</li>
 *   <li>The "text" of the "list item".</li>
 * </ul>
 *
 * A list item that spane more than one line would have its first character
 * aligned with the first text character following the bullet character on
 * the first line of said list item.
 *
 * <p>
 *
 * An instance of this class takes care of all that in a manner similar to
 * how the {@link TableFormatter} class works.  It accepts the "formatting
 * parameters", and the "list items".  Then the
 * 
 * {@link #getFormattedList}
 *
 * method is called to obtain formatted text in the form of a list of
 * "formatted list items" where each "list item" is just a list of strings.
 *
 * </p>
 ***************************************************************************
 */
public class BulletListFormatter implements PlainTextFormatter
{
    private int mLeftMarginWidth = 2;
    private int mBulletOffset = 1;
    private char mBulletChar = '*';
    private final List<ListItem> mListItems = new LinkedList<>();

    /**
     * Default constructor for class BulletListFormatter
     *
     * Creates an empty list using '*' as the bullet character, a default
     * left-margin of two, and a bullet offset of one.
     *
     ***********************************************************************
     */
    public BulletListFormatter()
    {
        // nothing needed here
    } /* BulletListFormatter */

    /**
     * Default constructor for class BulletListFormatter
     *
     * Creates an empty list using the given bullet character, with default
     * left-margin and bullet offset.
     *
     * @param bulletChar Character to use as the bullet.
     *
     ***********************************************************************
     */
    public BulletListFormatter(char bulletChar)
    {
        setBulletChar(bulletChar);
    } /* BulletListFormatter */

    /**
     * Full value constructor for class BulletListFormatter
     *
     * Creates an empty list using given parameter values.
     *
     * @param leftMargin Number of spaces preceeding the bullet character.
     * @param bulletChar Character to use as the bullet.
     * @param offset Number of spaces to insert between the bullet and first
     *      character of the list item text.
     *
     * @throws RuntimeException When either of the "number of spaces" is
     *      less than zero.
     *
     ***********************************************************************
     */
    public BulletListFormatter(int leftMargin, char bulletChar, int offset)
    {
        setLeftMargin(leftMargin);
        setBulletOffset(offset);
        setBulletChar(bulletChar);
    } /* BulletListFormatter */

    /**
     * Removes all items from this list causing {@link #isEmpty} to become
     * true.
     *
     ***********************************************************************
     */
    public void clear()
    {
        mListItems.clear();
    }

    /**
     * Determines if this list is empty.
     *
     * @return True if this list is empty, false when not.
     *
     ***********************************************************************
     */
    public boolean isEmpty()
    {
        return mListItems.isEmpty();
    } /* isEmpty */

    /*
    public BulletListFormatter createSubBulletFormatter(
        char bulletChar, int indent)
    {
    } /* createSubBulletFormatter */

    /**
     * Gets the value being used for the bullet character.
     *
     * @return Character being used as the bullet.
     *
     ***********************************************************************
     */
    public char getBulletChar()
    {
        return mBulletChar;
    } /* getBulletChar */

    /**
     * Gets the value being used for the left margin.
     *
     * @return Number of spaces preceeding the bullet character.
     *
     ***********************************************************************
     */
    public int getLeftMargin()
    {
        return mLeftMarginWidth;
    } /* getLeftMargin */

    /**
     * Gets the value being used for the bullet offset.
     *
     * @return Number of spaces to insert between the bullet and first
     *      character of the list item text.
     *
     ***********************************************************************
     */
    public int getBulletOffset()
    {
        return mBulletOffset;
    } /* getBulletOffset */

    /**
     * Sets the value to use for the bullet character.
     *
     * @param bulletChar Character to use as the bullet.
     *
     ***********************************************************************
     */
    public void setBulletChar(char bulletChar)
    {
        mBulletChar = bulletChar;
    } /* setBulletChar */

    /**
     * Sets the value to use for the left margin.
     *
     * @param value Number of spaces preceeding the bullet character.
     *
     * @throws RuntimeException When the given value is less than zero.
     *
     ***********************************************************************
     */
    public void setLeftMargin(int value)
    {
        assertValidCount("left margin", value);
        mLeftMarginWidth = value;
    } /* setLeftMargin */

    /**
     * Sets the value to use for the bullet offset.
     *
     * @param value Number of spaces to insert between the bullet and first
     *      character of the list item text.
     *
     * @throws RuntimeException When the given value is less than zero.
     *
     ***********************************************************************
     */
    public void setBulletOffset(int value)
    {
        assertValidCount("bullet offset", value);
        mBulletOffset = value;
    } /* setBulletOffset */

    /**
     * Adds a "paragraph string to this bullet list.
     *
     * @param para {@link String} containing the paragraph of text to add as
     *      ad single item in this list.
     *
     ***********************************************************************
     */
    public void addItem(String para)
    {
        addItem(new ListItem(para));
    } /* addItem */

    /**
     * Adds a {@link ListItem} to this bullet list.
     *
     * @param item {@link ListItem} to add to this list.
     *
     ***********************************************************************
     */
    public void addItem(ListItem item)
    {
        mListItems.add(item);
    } /* addItem */

    /**
     * Creates the properly formatted list text.
     *
     * @param maxWidth Maxium number of characters iallowed in each returned
     *      string/line.
     *
     * @return List of lists of strings representing the groups of lines of
     *      text for the item.
     *
     ***********************************************************************
     */
    public List<List<String>> getFormattedList(int maxWidth)
    {
        /*
    private int mLeftMarginWidth = 2;
    private int mBulletOffset = 1;
    private char mBulletChar = '*';
         */

        List<List<String>> result = new LinkedList<>();
        String firstPfx =
            Formatting.fill(' ', mLeftMarginWidth)
            + mBulletChar
            + Formatting.fill(' ', mBulletOffset);
        String otherPfx = Formatting.fill(' ', firstPfx.length());
        int itemWidth = maxWidth - firstPfx.length();

        if (1 > itemWidth)
        {
            throw new RuntimeException("Width too small to contain list.");
        }
        for (ListItem thisItem : mListItems)
        {
            result.addAll(
                thisItem.getFormattedItem(itemWidth, firstPfx, otherPfx));
        }
        return result;

    } /* getFormattedList */

    /**
     * Checks that the given value is not negative and throws a
     * RuntimeException if it is.
     *
     * @param countId String to use to itentify the invalid count in the
     *      exception message.
     *
     ***********************************************************************
     */
    private static void assertValidCount(String countId, int value)
    {
        if (0 > value)
        {
            throw new RuntimeException(
                "The " + countId + " cannot be less than zero.");
        }
    }
}
