/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260814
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

import javax.swing.JTextPane;
import javax.swing.text.StyledDocument;

/**
 * Container for document information needed for a bookmark.
 *
 * A "text document" can be loaded into a JTextPane by using either the
 * setText(String) or setPage(URL) method.  When loaded using a URL, that
 * can be used to identify the document.  However, when loaded from a
 * String, the resulting styled document must be used.  This aso captures
 * the content type for reference when dealing with bookmarks.
 *
 * <br/>
 * A factory method is provided to simplify initial document-tracking
 * construction.
 *
 * <p>
 *
 * <b>Note</b> that the URL held by this document is not necessarily the URL
 * to use when activating a bookmark.
 *
 * </p>
 ***************************************************************************
 */
public class TextDocInfo implements Comparable<TextDocInfo>
{
    private final URL mUrl;
    private final StyledDocument mDoc;
    private final String mContentType;

    /**
     * URL document constructor for class TextDocInfo for use when
     * document was loaded by {@link URL}.
     *
     * @param url {@link URL} identifying the original loaded document.
     *
     * @param contentType {@link String} containing the "content type"
     *      descriptor.
     *
     * @throws NullPointerException when url or contenttype is null
     *
     ***********************************************************************
     */
    public TextDocInfo(URL url, String contentType)
        throws NullPointerException
    {
        mUrl =
            Objects.requireNonNull(
                url,
                "The 'url' must not be null when styled-document is null.");
        mDoc = null;
        mContentType = validContentType(contentType);

    } /* TextDocInfo */

    /**
     * String document constructor for class TextDocInfo for use when
     * document was loaded by {@link String}.
     *
     * @param doc {@link StyledDocument} identifying the original loaded document.
     *
     * @param contentType {@link String} containing the "content type"
     *      descriptor.
     *
     * @throws NullPointerException when doc or contenttype is null
     *
     ***********************************************************************
     */
    public TextDocInfo(StyledDocument doc, String contentType)
        throws NullPointerException
    {
        mUrl = null;
        mDoc =
            Objects.requireNonNull(
                doc,
                "The 'doc' must not be null when URL is null.");
        mContentType = validContentType(contentType);

    } /* TextDocInfo */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public int compareTo(TextDocInfo other)
        //throws NullPointerException // when other is null
    {
        // result = this - other
        int result = mContentType.compareTo(other.mContentType);

        if (0 == result) // equal so far
        {
            result = UrlMemberComp.compare(mUrl, other.mUrl);

            if (0 == result) // still equal
            {
                DocMemberComp.compare(mDoc, other.mDoc);
            }
        }
        return result;
    } /* compareTo */

    /**
     * Factory method that extracts "content type" from a {@link JTextPane}
     * and combines it with either the given {@link URL} or the pane's
     * {@link StyledDocument}.
     *
     * @param textPane {@link JTextPane} containing the document whose info
     *      is needed.
     *
     * @param url {@link URL} The document was loaded from; null when a
     *      {@link URL} was not used.
     *
     * @return New {@link TextDocInfo} instance for the pane's content.
     *
     ***********************************************************************
     */
    public static TextDocInfo createInfo(JTextPane textPane, URL url)
    {
        String type = textPane.getContentType();
        TextDocInfo result =
            (null == url)
            ? new TextDocInfo(textPane.getStyledDocument(), type)
            : new TextDocInfo(url, type);
        return result;
    } /* createInfo */

    /**
     * Gets the {@link String} identifying the "content-type" of the
     * document represented by this info.
     *
     * @return {@link String} identifying the "content-type" of the document
     *      represented by this info.
     *
     ***********************************************************************
     */
    public String getContentType()
    {
        return mContentType;
    } /* getContentType */

    /**
     * Gets the {@link StyledDocument} for the document represented by this
     * info.
     *
     * @return {@link StyledDocument} for the document represented by this
     *      info; will be null when {@link hasDoc} returns false.
     *
     ***********************************************************************
     */
    public StyledDocument getDoc()
    {
        return mDoc;
    } /* getDoc */

    /**
     * Gets the {@link URL} for the document represented by this info.
     *
     * @return {@link URL} for the document represented by this
     *      info; will be null when {@link hasUrl} returns false.
     *
     ***********************************************************************
     */
    public URL getUrl()
    {
        return mUrl;
    } /* getUrl */

    /**
     * Determines if this info contains a {@link StyledDocument} reference.
     *
     * @return True when this info contains a {@link StyledDocument}
     *      reference.
     *
     ***********************************************************************
     */
    public boolean hasDoc()
    {
        return (null != mDoc);
    } /* hasDoc */

    /**
     * Determines if this info contains a {@link URL} reference.
     *
     * @return True when this info contains a {@link URL} reference.
     *
     ***********************************************************************
     */
    public boolean hasUrl()
    {
        return (null != mUrl);
    } /* hasUrl */

    /**
     * Determines if the document represented by this info is considered to
     * be an HTML document.
     *
     * @return True when the document represented by this info is considered to
     *      be an HTML document; false when not.
     *
     ***********************************************************************
     */
    public boolean isHtml()
    {
        return mContentType.startsWith("text/html");
    } /* isHtml */

    /**
     * Determines if another {@link TextDocInfo} instance references
     * the same document/file as this info.
     *
     * <p><b>Note</b> that the value returned is only guaranteed correct
     * when either {@link hasUrl} or {@link hasDoc} returns the same value
     * for both this and the other instance.  Otherwise, this method will
     * return false when there is potential for that to not be correct.
     *
     * @param other {@link TextDocInfo} to check.
     *
     * @return True if the given {@link TextDocInfo} references the same
     *      document/file as this info.
     *
     ***********************************************************************
     */
    public boolean isSameDoc(TextDocInfo other)
    {
        boolean result = false;

        if (other.hasDoc() && this.hasDoc())
        {
            result = (this.mDoc == other.mDoc);
        }
        else
        {
            // one or both have URL
            result = this.isSameDoc(other.mUrl);
        }
        return result;
    } /* isSameDoc */

    /**
     * Determines if a given {@link URL} references the same document/file
     * as this info.
     *
     * <p><b>Note</b> that the value returned is only a hopeful guess when
     * either {@link hasUrl} returns false or the given {@code url} is null,
     * or both.  In any of those cases, this method will return false when
     * there is potential for that to not be correct.
     *
     * @param url {@link URL} to check.
     *
     * @return True if the given {@link URL} references the same document/file
     *      as this info.
     *
     ***********************************************************************
     */
    public boolean isSameDoc(URL url)
    {
        boolean result = false; // safe guess?
        if (null != mUrl)
        {
            if (null != url)
            {
                // Note that URL file may have extra stuff that to ignore
                result = mUrl.getPath().equals(url.getPath());
            }
        }
        return result;
    } /* isSameDoc */

    /**
     * Creates a string showing the member data values in this info.
     *
     * The returned string is contained within curly braces "{}".
     *
     ***********************************************************************
     */
    @Override
    public String toString()
    {
        StringBuilder buff = new StringBuilder();
        buff.append("{URL is ");
        buff.append((null == mUrl) ? "null" : "not null");
        buff.append(", Doc is ");
        buff.append((null == mDoc) ? "null" : "not null");
        buff.append(", type is '");
        buff.append(mContentType);
        buff.append("'");
        return buff.toString();
    }

    private static String validContentType(String typeDesc)
    {
        return Objects.requireNonNull(
            typeDesc, "'contentType' must not be null.");
    }

    /**
     * Comparator for {@link StyledDocument} instances.
     *
     * Since there is no easy method to accomplish this, the two instances
     * are converted to strings and the strings compared to produce a
     * result.
     *
     ***********************************************************************
     */
    public static final Comparator<StyledDocument> DocComp =
        new Comparator<StyledDocument>()
        {
            @Override
            public int compare(StyledDocument o1, StyledDocument o2)
            {
                int result = 0;
                if (!o1.equals(o2))
                {
                    result = o1.toString().compareTo(o2.toString());
                }
                return result;
            }
        }; /* DocComp */

    /**
     * Compares null {@link StyledDocument} members considering null less
     * than any value.
     ***********************************************************************
     */
    public static final Comparator<StyledDocument> DocMemberComp =
        Comparator.nullsFirst(DocComp);

    /**
     * Comparator for {@link URL} instances.
     *
     * Since there is no easy method to accomplish this, the two instances
     * are converted to strings and the strings compared to produce a
     * result.
     *
     ***********************************************************************
     */
    public static final Comparator<URL> UrlComp =
        new Comparator<URL>()
        {
            @Override
            public int compare(URL o1, URL o2)
            {
                int result = 0;
                if (!o1.equals(o2))
                {
                    result = o1.toString().compareTo(o2.toString());
                }
                return result;
            }
        }; /* UrlComp */

    /**
     * Compares null {@link URL} members considering null less than any
     * value.
     ***********************************************************************
     */
    public static final Comparator<URL> UrlMemberComp =
        Comparator.nullsFirst(UrlComp);
}
