/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260811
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
 ***************************************************************************
 */
package flb.gui;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;

/**
 * Manager for a list of HTML bookmarks.
 *
 * This provides the functionality needed to manage, and navigate within, a
 * list of bookmarks.
 *
 * This provides functionality for the following user navigation actions:
 *
 * <ul>
 *   <li>
 *
 *     The "hyper-link" action that occurs when a user clicks on a
 *     hyperlink.  This is implemented by the "insert" method that inserts a
 *     new bookmark into the current list.
 *
 *   </li>
 *   <li>
 *
 *     The "back-up" action that occurs when the user wants to go back to a
 *     previous document location.
 *
 *   </li>
 *   <li>
 *
 *     The "forward" action that is meant to "reverse" or "undo" a
 *     "back-up" action.
 *
 *   </li>
 * </ul>
 *
 * Besides user navigation actions, there may be a need to display the
 * "browsing history" to the user.  The following types of history are
 * available:
 *
 * <ul>
 *   <li>
 *     Full history that has the current position at the start, followed by
 *     where the "back-up" action would move to, then followed by where the
 *     "go-forward" action would take the user.
 *
 *   </li>
 *   <li>
 *
 *     Unique history that has the "Full history" with all duplicate entries
 *     removed.  This is useful for implementing a pull-down selection menu.
 *
 *   </li>
 * </ul>
 *
 ***************************************************************************
 */
public class TextBookmarkMgr
{
    /** List that the "go back" action traverses. */
    private LinkedList<TextBookmark> mBackList =
        new LinkedList<TextBookmark>();
    /** List that the "go forward" action traverses. */
    private LinkedList<TextBookmark> mForeList =
        new LinkedList<TextBookmark>();
    /** First bookmark inserted representing "top" of first document. */
    private TextBookmark mFirstBookmark = null;

    /**
     * Default constructor for class TextBookmarkMgr creates an empty
     * manager referring to no document.
     *
     ***********************************************************************
     */
    public TextBookmarkMgr()
    {
        // nothing needed here
    } /* TextBookmarkMgr */

    /* OBSOLETE -- moved to panel
    private TextBookmark createDocBookmark(
        int docPos, String labelStr, String hrefStr)
    {
        TextBookmark result = null; // fault forces null-pointer problem

        if (mCurIsHtml)
        {
            result =
                TextBookmark.createHtmlBookmark(
                    mCurDoc, docPos, hrefStr, labelStr);
        }
        else
        {
            result =
                TextBookmark.createPlainTextBookmark(
                    mCurDoc, docPos, labelStr);
        }
        return result;

    } /* createDocBookmark * --/

    private TextBookmark createTopBookmark()
    {
        return TextBookmark.createPlainTextBookmark(null, 0, "Top");

    } /* createTopBookmark */

    /**
     * Gets the current bookmarked position.
     *
     * This defaults to the top of a null document when no bookmarks have
     * been inserted into the history.
     *
     * @return The current {@link TextBookmark} position.
     *
     ***********************************************************************
     */
    public TextBookmark getCurPos()
    {
        TextBookmark result = null; // fault forces null-pointer problem

        if (mBackList.isEmpty())
        {
            result = mFirstBookmark;
        }
        else
        {
            result = mBackList.peekFirst();
        }
        return result;

    } /* getCurPos */

    /**
     * Moves backward in the current bookmark list.
     *
     * This is a "safe" action in that when at the beginning of the list, no
     * change will take place and the document "top" will be returned.
     *
     * @return The new {@link TextBookmark} position after the move
     *      action is completed.
     *
     ***********************************************************************
     */
    public TextBookmark goBackward()
    {
        if (1 < mBackList.size())
        {
            mForeList.addFirst(mBackList.removeFirst());
        }
        return mBackList.peekFirst();

    } /* goBackward */

    /**
     * Moves forward in the current bookmark list.
     *
     * This is a "safe" action in that when at the end of the list, no change
     * will take place and the document "current position" will be returned.
     *
     * @return The new {@link TextBookmark} position after the move
     *      action is completed.
     *
     ***********************************************************************
     */
    public TextBookmark goForward()
    {
        if (!mForeList.isEmpty())
        {
            mBackList.addFirst(mForeList.removeFirst());
        }
        return mBackList.peekFirst();

    } /* goForward */

    /**
     * Determines if there is a forward bookmark position to move to.
     *
     * @return True if there is a forward bookmark position available; false
     *      otherwise.
     *
     ***********************************************************************
     */
    public boolean hasForward()
    {
        return !(mForeList.isEmpty());

    } /* hasForward */

    /**
     * Inserts a new bookmark into the list that represents the new current
     * position.
     *
     * This method may be used by a hyper-link action that changes the
     * current position within the document, or by a user action marking a
     * position within a text document.
     *
     * @param bookmark {@link TextBookmark} to set as the current
     *      bookmarked position.
     *
     ***********************************************************************
     */
    public void insertBookmark(TextBookmark bookmark)
    {
        if (null == mFirstBookmark)
        {
            mFirstBookmark = bookmark;
        }
        mBackList.addFirst(
            Objects.requireNonNull(
                bookmark, "Inserted 'bookmark' must not be null."));

    } /* insertBookmark */

    /**
     * Gets the "full history" bookmark list.
     *
     * @return List of all {@link TextBookmark} positions that are
     *      being managed.
     *
     ***********************************************************************
     */
    public List<TextBookmark> getFullHistory()
    {
        LinkedList<TextBookmark> result =
            new LinkedList<TextBookmark>(mBackList);

        result.addAll(mForeList);

        return result;

    } /* getFullHistory */

    /**
     * Gets the "history" of "unique" bookmarks being managed.
     *
     * @return List of unique {@link TextBookmark} positions that are
     *      being managed.
     *
     ***********************************************************************
     */
    public List<TextBookmark> getUniqueHistory()
    {
        List<TextBookmark> result = getFullHistory();
        TreeSet<TextBookmark> listed = new TreeSet<>();
        Iterator<TextBookmark> it = result.iterator();

        while (it.hasNext())
        {
            TextBookmark thisEntry = it.next();
            if (listed.contains(thisEntry))
            {
                it.remove();
            }
            else
            {
                listed.add(thisEntry);
            }
        }
        return result;

    } /* getUniqueHistory */
}
