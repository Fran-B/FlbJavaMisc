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

import java.net.URL;
import java.util.Comparator;
import java.util.Objects;

/**
 * Container for a "bookmark" to a location in a, potentially HTML,
 * "text" document.
 *
 * A "bookmark" needs to contain the following pieces of information:
 *
 * <ul>
 *   <li>
 *     The "document" or file that the bookmark points into.
 *   </li>
 *   <li>
 *     The document position to jump to.
 *   </li>
 *   <li>
 *     The text to label said position for user reference.
 *   </li>
 * </ul>
 *
 * An additional item for more global management will require the "link text"
 * or "href" that a Hyper-Text listener provides in order to determine if
 * a position is new or not.
 *
 * This class captures these data items in support of creating browser
 * history and navigation buttons.
 *
 * <p>
 *
 * <b>Note</b> that the curent implementation only supports HTML and "plain
 * text" document bookmarks.  However, there is no reason why this cannot be
 * expanded to also support some other type, like RTF, in the future.
 *
 * </p>
 ***************************************************************************
 */
public class TextBookmark implements Comparable<TextBookmark>
{
    /** Information regarding document associated with this bookmark */
    private final TextDocInfo mDocInfo;
    /** Position locating this bookmark within the document. */
    private final int mDocPos;
    /** String labelling this bookmark for the user. */
    private String mLabel;
    /** String reprsenting the bookmark location to the Hypertext Listener. */
    private final String mHrefStr;
    private final URL mTgtUrl;

    /**
     * Full constructor for class TextBookmark.
     *
     * <p><b>Note</b> that only one of {@code tgtUrl} or {@code hrefStr}
     * may be specified and both cannot be null.</p>
     *
     * @param docInfo {@link TextDocInfo} identifying the document
     *      associated with this bookmark.
     *
     * @param docPos Integer position of bookmark within the document.
     *
     * @param labelStr {@link String} containing the text to show user for
     *      bookmark selection.  This must not be null and should not be
     *      blank.
     *
     * @param tgtUrl {@link URL} containing the HTML "reference" for this
     *      bookmark.  This must be null when not used.
     *
     * @param hrefStr {@link String} containing the HTML "href" for this
     *      bookmark.  This must be null when not used.
     *
     ***********************************************************************
     */
    public TextBookmark(
        TextDocInfo docInfo,
        int docPos,
        String labelStr,
        URL tgtUrl,
        String hrefStr)
    {
        mDocInfo =
            Objects.requireNonNull(docInfo, "'docInfo' must not be null");
        mDocPos = docPos;
        mHrefStr = hrefStr;
        mTgtUrl = tgtUrl;
        mLabel =
            Objects.requireNonNull(labelStr, "'labelStr' must not be null");

        if ((null != mTgtUrl) && (null != mHrefStr))
        {
            throw new RuntimeException(
                "'tgtUrl' and 'hrefStr' must not both be non-null.");
        }
    } /* TextBookmark */

    /**
     * Gets the position of this bookmark in the document.
     *
     * @return Integer position in the document for this bookmark.
     *
     ***********************************************************************
     */
    public int getDocPos()
    {
        return mDocPos;
    } /* getDocPos */

    /**
     * Gets the "information" about the "document" that this bookmark refers
     * to.
     *
     * @return {@link TextDocInfo} for the "document" that this bookmark
     *      refers to.
     *
     ***********************************************************************
     */
    public TextDocInfo getDocInfo()
    {
        return mDocInfo;
    } /* getDocInfo */

    /**
     * Gets the String that the hypertext listener uses to identify this
     * bookmark.
     *
     * @return String identifying this bookmark to a Hypertext Listener;
     *      null when there is none.
     *
     ***********************************************************************
     */
    public String getHrefStr()
    {
        return mHrefStr;
    } /* getHrefStr */

    /**
     * Gets the string to use as a user label for this bookmark.
     *
     * @return String containing the user label for this bookmark.
     *
     ***********************************************************************
     */
    public String getLabel()
    {
        return mLabel;
    } /* getLabel */

    /**
     * Gets the string containing the "reference" for the bookmark.
     *
     * @return String containing the "reference" for this bookmark.
     *
     ***********************************************************************
     */
    public String getRef()
    {
        return (hasTgtUrl() ? getTgtUrl().getRef() : getHrefStr());

    } /* getRef */

    /**
     * Gets the {@link URL} in this bookmark.
     *
     * @return {@link URL} in this bookmark; may be null.
     *
     * @see hasTgtUrl
     *
     ***********************************************************************
     */
    public URL getTgtUrl()
    {
        return mTgtUrl;
    } /* getTgtUrl */

    /**
     * Determines if this has an "HREF String".
     *
     * @return True if this has an "HREF String"; false otherwise.
     *
     * @see getHrefStr
     *
     ***********************************************************************
     */
    public boolean hasHrefStr()
    {
        return (null != mHrefStr);
    } /* hasHrefStr */

    /**
     * Determines if this has a "target URL".
     *
     * @return True if this has a "target URL"; false otherwise.
     *
     ***********************************************************************
     */
    public boolean hasTgtUrl()
    {
        return (null != mTgtUrl);
    } /* hasTgtUrl */

    /**
     * Determines if this is an HTML bookmark.
     *
     * @return True if this is an HTML bookmark; false otherwise.
     *
     ***********************************************************************
     */
    public boolean isHtml()
    {
        return mDocInfo.isHtml();
    } /* isHtml */

    /**
     * Sets the "label" for this bookmark to a new value.
     *
     * @param label {@link String} containing the new label for tis bookmark.
     *      This must not be null and should not be blank.
     *
     ***********************************************************************
     */
    public void setLabel(String label)
    {
        mLabel = Objects.requireNonNull(label, "'label' must not be null");
    } /* setLabel */

    /**
     * Since the {@link #toString} method simply shows the label in order to
     * facilitate use within a combo-box, this method provides full content
     * info for debug display purposes.
     *
     * @return {@link String} of info from this bookmark.
     *
     ***********************************************************************
     */
    public String toInfoString()
    {
        StringBuilder buff = new StringBuilder();

        buff.append("{docInfo is ");
        buff.append(mDocInfo.toString());
        buff.append(", pos=");
        buff.append(Integer.toString(mDocPos));
        buff.append(", lbl='");
        buff.append(mLabel);
        buff.append("', href='");
        buff.append(mHrefStr);
        buff.append("'}");

        return buff.toString();
    } /* toString */

    /**
     * Converts this bookmark to a string for user display.
     *
     * This method simplifies placing bookmarks into GUI components.
     *
     * @return Label string for this bookmark.
     *
     ***********************************************************************
     */
    public String toString()
    {
        return mLabel;
    } /* toString */

    private static class ComparableComparator<T extends Comparable>
        implements Comparator<T>
    {
        @Override
        public int compare(T o1, T o2)
        {
            return o1.toString().compareTo(o2.toString());
        }
    }
    private static final Comparator<String> StringComparator =
        new ComparableComparator<>();

    /**
     * Compares null {@link URL} members considering null less than any
     * value.
     ***********************************************************************
     */
    public static final Comparator<String> NullStringMemberComp =
        Comparator.nullsFirst(StringComparator);

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public int compareTo(TextBookmark other)
    {
        // Doc-Info has priority over label because label may be reused.
        int result = mDocInfo.compareTo(other.mDocInfo);

        if (0 == result)
        {
            result = mLabel.compareTo(other.mLabel);

            if (0 == result)
            {
                result =
                    NullStringMemberComp.compare(mHrefStr, other.mHrefStr);
                if (0 == result)
                {
                    result =
                        TextDocInfo.UrlMemberComp.compare(
                            mTgtUrl, other.mTgtUrl);

                    if (0 == result)
                    {
                        result = Integer.compare(mDocPos, other.mDocPos);
                    }
                }
            }
        }
        return result;
    } /* compareTo */
}
