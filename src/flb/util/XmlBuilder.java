/**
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
 ***************************************************************************
 */
package flb.util;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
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
        mIndentMgr.popAll();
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

    //private static int mDbgCnt = 2;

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
        /*
        boolean debug = false;
        if (0 < mDbgCnt)
        {
            debug = true;
            --mDbgCnt;
            System.out.printf("xml.beginEle(" + name + "): %d\n", mDbgCnt);
        } //*/
        mContent.append(mIndentMgr.getIndentPfx());
        mContent.append("<");
        mContent.append(name);
        if ((null != attributes) && (0 != attributes.length))
        {
            for (XmlAttribute thisAtt : attributes)
            {
                /*
                if (debug)
                {
                    System.out.println("   ...att: " + thisAtt);
                } //*/
                if (null != thisAtt)
                {
                    mContent.append(" ");
                    mContent.append(thisAtt.toString());
                }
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
     * Adds an entire element, with given multi-line content and
     * attributes, to the content.
     *
     * @param name String containing the name for the new element.
     *
     * @param lines Collection of string instances containing the
     *      lines of content for the element.
     *
     * @param attributes Collection of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    public void addWholeElement(
        String name, Collection<String> lines,
        Collection<XmlAttribute> attributes)
    {
        addWholeElement(name, lines, toAttributeArray(attributes));
    } /* addWholeElement */

    /**
     * Adds an entire element, with given multi-line content and
     * attributes, to the content.
     *
     * @param name String containing the name for the new element.
     *
     * @param lines Array of string instances containing the lines of
     *      content for the element.
     *
     * @param attributes Collection of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    public void addWholeElement(
        String name, String[] lines, Collection<XmlAttribute> attributes)
    {
        addWholeElement(name, lines, toAttributeArray(attributes));
    } /* addWholeElement */

    /**
     * Adds an entire element, with given multi-line content and
     * attributes, to the content.
     *
     * @param name String containing the name for the new element.
     *
     * @param lines Collection of string instances containing the
     *      lines of content for the element.
     *
     * @param attributes Array of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    public void addWholeElement(
        String name, Collection<String> lines, XmlAttribute... attributes)
    {
        beginElement(name, attributes);
        mContent.append(">\n");
        mIndentMgr.push();
        this.append(lines);
        mIndentMgr.pop();
        mContent.append("</");
        mContent.append(name);
        mContent.append(">\n");
    } /* addWholeElement */

    /**
     * Adds an entire element, with given multi-line content and
     * attributes, to the content.
     *
     * @param name String containing the name for the new element.
     *
     * @param lines Array of string instances containing the lines of
     *      content for the element.
     *
     * @param attributes Array of XmlAttribute instances for the element.
     *      This may be null when none exist.
     *
     ***********************************************************************
     */
    public void addWholeElement(
        String name, String[] lines, XmlAttribute... attributes)
    {
        beginElement(name, attributes);
        mContent.append(">\n");
        mIndentMgr.push();
        this.append(lines);
        mIndentMgr.pop();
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
     * Appends each string in the given array to the current content prefixed
     * by the current indent without modification, except a newline is
     * appended.
     *
     * @param strs Array of strings to append.
     *
     ***********************************************************************
     */
    public void append(String... strs)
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
     * Determines if a given string contains any characters that make it not
     * XML compatible.
     *
     * This is useful where one may not want to make a string XML compatible
     * but requires that it not contain any incompatible content.  This will
     * return true if a properly escaped character sequence exsts within
     * the given content.
     *
     * @param str String to be checked.
     *
     * @return True if the given string doen not contain any incompatible
     *      XML characters.
     *
     ***********************************************************************
     */
    public static boolean isXmlCompatible(String str)
    {
        boolean result = true; // until proven otherwise
        int index = 0;

        for (char ch : str.toCharArray())
        {
            if (CHAR_REPLACE_MAP.containsKey(ch))
            {
                result = false;
                if ('&' == ch)
                {
                    // check if pre-escaped chars exists
                    index = str.indexOf(ch, index);
                    for (String thisRep : CHAR_REPLACE_MAP.values())
                    {
                        if (str.startsWith(thisRep, index))
                        {
                            result = true;
                            break;
                        }
                    }
                }
                if (!result)
                {
                    break; // no need to continue
                }
            }
        }
        return result;
    } /* isXmlCompatible */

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

    /**
     * Adds a new attribute to a given list when the attribute value is not
     * specified as null.
     *
     * @param attList List of attributes where any new instance should be
     *      added.
     *
     * @param attName Name of attribute to create.
     * @param intVal Integer value for the attribute.
     *
     ***********************************************************************
     */
    public static void addNonNullAttributeVal(
        List<XmlAttribute>attList, String attName, Integer intVal)
    {
        if (null != intVal)
        {
            attList.add(new XmlAttribute(attName, Integer.toString(intVal)));
        }
    } /* addNonNullAttributeVal */

    /**
     * Adds a new attribute to a given list when the attribute value is not
     * specified as null.
     *
     * @param attList List of attributes where any new instance should be
     *      added.
     *
     * @param attName Name of attribute to create.
     * @param attVal String value for the attribute.
     *
     ***********************************************************************
     */
    public static void addNonNullAttributeVal(
        List<XmlAttribute>attList, String attName, String attVal)
    {
        XmlAttribute att = optionalNonNullAttributeVal(attName, attVal);
        if (null != att)
        {
            attList.add(att);
        }
    } /* addNonNullAttributeVal */

    /**
     * Creates a new attribute when value is not specified as null.
     *
     * This is useful when creating elements with a single optional
     * attribute value.
     *
     * @param attName Name of attribute to create.
     * @param attVal String value for the attribute.
     *
     * @return XmlAttribute with the given name and value; null when
     *      {@code attVal} is null.
     *
     * @throws NullPointerException when attName or attVal is null.
     *
     ***********************************************************************
     */
    public static XmlAttribute optionalNonNullAttributeVal(
        String attName, String attVal)
    {
        XmlAttribute result = null;
        if (null != attVal)
        {
            result = new XmlAttribute(attName, attVal);
        }
        return result;
    } /* optionalNonNullAttVal */

    /**
     * Creates a new attribute whose value is required to be non-null.
     *
     * @param attName Name of attribute to create.
     * @param attVal String value for the attribute.
     *
     * @param valId String identifying the value that is required to not be
     *      null.
     *
     * @return XmlAttribute with the given name and value.
     * @throws NullPointerException when attName or attVal is null.
     *
     ***********************************************************************
     */
    public static XmlAttribute requireNonNullAttributeVal(
        String attName, String attVal, String valId)
        throws NullPointerException
    {
        if (null == attVal)
        {
            throw new NullPointerException("'" + valId + "' must not be null.");
        }
        return new XmlAttribute(attName, attVal);
    } /* requireNonNullAttVal */
}
