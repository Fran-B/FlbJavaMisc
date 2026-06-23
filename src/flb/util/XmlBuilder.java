/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250214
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
package flb.util;

import java.util.Collection;
import java.util.LinkedList;
import java.util.TreeMap;

/**
 * Object for building XML content.
 *
 * Note that in order to avoid confusion regarding when it is appropriate,
 * the methods in this class do not replace invalid XML characters with
 * replacement entities.  However, a static method is provided to accomplish
 * that when it is needed.
 *
 ***************************************************************************
 */
public class XmlBuilder
{
    /*
     * Special XML character entities.
     *
     * XML defines a number of characters as "special" in that they cannot
     * appear in element content.  The group of "static final Strings" below
     * provide the XML equivalents that ate allowed in XML element content.
     * Note that although there are actually oinly three illegal XML
     * characters. The additional definitions help make code more
     * consistantly readable.
     */
    /** String to use in place of the ampersand '&amp;' symbol. */
    public static final String AMPERSAND_STR = "&amp;";

    // Note that &apos; is not handled correctly by JTextPane
    /** String to use in place of the apostrophe "'" symbol. */
    public static final String APOSTROPHE_STR = "&#39;";//"&apos;";
    /** String to use in place of the single-quote "'" symbol. */
    public static final String SGL_QUOTE_STR = APOSTROPHE_STR;
    /** String to use in place of the double-quote '"' symbol. */
    public static final String DBL_QUOTE_STR = "&quot;";
    /** String to use in place of the greater-than '&gt;' symbol. */
    public static final String GT_STR = "&gt;";
    /** String to for the greater-than-or-equal-to '&gt;=' string. */
    public static final String GE_STR = GT_STR + "=";
    /** String to use in place of the less-than '&lt;' symbol. */
    public static final String LT_STR = "&lt;";
    /** String to use for the less-than-or-equal-to '&lt;=' string. */
    public static final String LE_STR = LT_STR + "=";
    /** String to use for the the equal-to "==" string. */
    public static final String EQ_STR = "==";
    /** String to use for the not-equal-to "!=" string. */
    public static final String NE_STR = "!=";

    /**
     * String used as default prefix to add/remove when the indentation
     * level is changed.
     */
    public static final String DEFAULT_INDENT_LVL_STR = "  ";

    private final IndentationMgr mIndentMgr;
    private final StringBuilder mContent = new StringBuilder();
    private final LinkedList<String> mElementStack = new LinkedList<String>();

    /**
     * Default constructor for class XmlBuilder.  Creates empty builder with
     * zero initial indent.
     *
     ***********************************************************************
     */
    public XmlBuilder()
    {
        this("");
    } /* XmlBuilder */

    /**
     * Constructor for class XmlBuilder with initial indent.  Creates empty
     * builder with a given initial indent.
     *
     * @param initIndent String containing the indentation prefix to start
     *      with.
     *
     ***********************************************************************
     */
    public XmlBuilder(String initIndent)
    {
        mIndentMgr = new IndentationMgr(DEFAULT_INDENT_LVL_STR, initIndent);
    } /* XmlBuilder */

    /**
     * Determines if this object contains content or not.
     *
     * @return True when this object contains no content, false when content
     *      exists.
     *
     ***********************************************************************
     */
    public boolean isEmpty()
    {
        return mContent.isEmpty();
    }

    /**
     * Clears all content held by this object.
     *
     ***********************************************************************
     */
    public void clear()
    {
        mContent.delete(0, mContent.length());
        mIndentMgr.clear();
    }

    /**
     * Gets the indentation string currently in use by this object.
     *
     * @return String containing the indentation string currently in use by
     *      this object.
     *
     ***********************************************************************
     */
    public String getCurrentIndent()
    {
        return mIndentMgr.getIndentPfx();
    }

    /**
     * Appends the start of an element with its attributes.
     *
     * This will require the closing of the element to be handled by the
     * calling method since it may be either a less-than or slash followed
     * by a less-than.
     *
     * @param name String containing the name for the new element.
     * @param attributes Array of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    private void beginElement(
        String name, XmlAttribute... attributes)
    {
        mContent.append(mIndentMgr.getIndentPfx());
        mContent.append("<");
        mContent.append(name);
        if ((null != attributes) && (0 != attributes.length))
        {
            for (XmlAttribute thisAtt : attributes)
            {
                mContent.append(" ");
                mContent.append(thisAtt.toString());
            }
        }
    } /* beginElement */

    private static XmlAttribute[] toAttributeArray(
        Collection<XmlAttribute> attributes)
    {
        XmlAttribute result[] = null;
        if (null != attributes)
        {
            result = attributes.toArray(new XmlAttribute[0]);
        }
        return result;

    } /* toAttributeArray */

    /**
     * Adds an empty element, with any supplied attributes, to the content.
     *
     * @param name String containing the name for the new element.
     * @param attributes Collection of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    public void addEmptyElement(
        String name, Collection<XmlAttribute> attributes)
    {
        addEmptyElement(name, toAttributeArray(attributes));
        
    } /* addEmptyElement */

    /**
     * Adds an empty element, with any supplied attributes, to the content.
     *
     * @param name String containing the name for the new element.
     * @param attributes Array of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    public void addEmptyElement(String name, XmlAttribute... attributes)
    {
        beginElement(name, attributes);
        mContent.append("/>\n");

    } /* addEmptyElement */

    /**
     * Adds an entire element, with given content and attributes, to the
     * content.
     *
     * @param name String containing the name for the new element.
     * @param content String containint the content for the element.
     * @param attributes Collection of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    public void addWholeElement(
        String name, String content, Collection<XmlAttribute> attributes)
    {
        addWholeElement(name, content, toAttributeArray(attributes));
    } /* addWholeElement */

    /**
     * Adds an entire element, with given content and attributes, to the
     * content.
     *
     * @param name String containing the name for the new element.
     * @param content String containing the content for the element.
     * @param attributes Array of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    public void addWholeElement(
        String name, String content, XmlAttribute... attributes)
    {
        beginElement(name, attributes);
        mContent.append(">");
        mContent.append(content);
        mContent.append("</");
        mContent.append(name);
        mContent.append(">\n");
    } /* addWholeElement */

    /**
     * Adds a new "open" element that is awaiting content with a given
     * collection of attributes.
     *
     * <p>
     * This must later be closed using a {@link #popCurrentElement()}, or 
     * {@link #popElements(int)}, method call.
     * </p>
     * @param name String containing the name for the new element.
     * @param attributes Collection of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    public void pushOpenElement(
        String name, Collection<XmlAttribute> attributes)
    {
        pushOpenElement(name, toAttributeArray(attributes));

    } /* pushOpenElement */

    /**
     * Adds a new "open" element that is awaiting content with the given
     * attributes.
     *
     * <p>
     * This must later be closed using a {@link #popCurrentElement()}, or 
     * {@link #popElements(int)}, method call.
     * </p>
     * @param name String containing the name for the new element.
     * @param attributes Array of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    public void pushOpenElement(String name, XmlAttribute... attributes)
    {
        beginElement(name, attributes);
        mContent.append(">\n");
        mIndentMgr.push();
        mElementStack.push(name);
    } /* pushOpenElement */

    /**
     * Appends a given string to the current content prefixed by the current
     * indent without modification.  No newline is appended.
     *
     * @param str String to append.
     *
     ***********************************************************************
     */
    public void append(String str)
    {
        mContent.append(mIndentMgr.getIndentPfx());
        mContent.append(str);
    } /* append */

    /**
     * Appends each string in the collection to the current content prefixed
     * by the current indent without modification, except a newline is
     * appended.
     *
     * @param strs Collection of strings to append.
     *
     ***********************************************************************
     */
    public void append(Collection<String> strs)
    {
        for (String thisStr : strs)
        {
            this.append(thisStr);
            mContent.append("\n");
        }
    } /* append */

    /**
     * Simply appends the content of another builder without modification.
     * No indentation is applied and no newline is appended.
     * However, all open elements in the given builder will be closed first.
     *
     * @param otherContent XmlBuilder to obtain content from.
     *
     ***********************************************************************
     */
    public void append(XmlBuilder otherContent)
    {
        mContent.append(otherContent.toString());
    } /* append */

    /**
     * Pops the current element and closes it in the content.
     * <p>
     * This is safe to call even when no elements have been pushed.
     * </p>
     *
     ***********************************************************************
     */
    public void popCurrentElement()
    {
        if (!mElementStack.isEmpty())
        {
            String name = mElementStack.pop();

            mIndentMgr.pop();
            mContent.append(mIndentMgr.getIndentPfx());
            mContent.append("</");
            mContent.append(name);
            mContent.append(">\n");
        }
    } /* popCurrentElement */

    /**
     * Pops the given number of elements and closes them in the content.
     *
     * @param count Number of pushed elements to pop.
     *
     ***********************************************************************
     */
    public void popElements(int count)
    {
        for (int i = 0; i < count; ++i)
        {
            this.popCurrentElement();
        }
    } /* popElements */

    /**
     * Pops the given number of elements and closes them in the content.
     *
     ***********************************************************************
     */
    public void popAllElements()
    {
        while (!mElementStack.isEmpty())
        {
            this.popCurrentElement();
        }
    } /* popElements */

    /**
     * 
     *
     ***********************************************************************
     */
    public String toString()
    {
        this.popAllElements();
        return mContent.toString();
        
    } /* toString */

    /* *
     * 
     *
     ***********************************************************************
     * /
    public static String createPreambleVersionEncodingString()
    {
    } /* createPreambleVersionEncodingring * /

    /* *
     * 
     *
     ***********************************************************************
     * /
    public static String createPreambleStylesheetString()
    {
    } /* createPreambleStylesheetString */

    private static final TreeMap<Character, String> CHAR_REPLACE_MAP =
        new TreeMap<Character, String>();
    {
        CHAR_REPLACE_MAP.put('<', LT_STR);
        CHAR_REPLACE_MAP.put('>', GT_STR);
        CHAR_REPLACE_MAP.put('&', AMPERSAND_STR);
        CHAR_REPLACE_MAP.put('\'', APOSTROPHE_STR);
        CHAR_REPLACE_MAP.put('"', DBL_QUOTE_STR);
    }
    /**
     * Replaces any characters that could interfere with the XML interpreter
     * with their appropriate entity reference.
     *
     * @param str String to be repaired.
     *
     * @return New string containing the given string with any appropriate
     *      content replaced with the equivalent XML entity.
     *
     ***********************************************************************
     */
    public static String makeXmlCompatible(final String str)
    {
        StringBuilder result = new StringBuilder();

        for (char ch : str.toCharArray())
        {
            if (CHAR_REPLACE_MAP.containsKey(ch))
            {
                result.append(CHAR_REPLACE_MAP.get(ch));
            }
            else
            {
                result.append(ch);
            }
        }
        return result.toString();
    } /* StringmakeXmlCompatible */

    /* *
     * 
     *
     ***********************************************************************
     * /
    public static boolean isValidNameStart()
    {
    } /* isValidNameStart * /

    /* *
     * 
     *
     ***********************************************************************
     * /
    public static boolean isValidNameChar()
    {
    } /* isValidNameChar */
}
