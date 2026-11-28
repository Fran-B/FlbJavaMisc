/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20261014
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
import java.util.Objects;

/**
 * Object class for building HTML content.  This extends {@link XmlBuilder}
 * in order to simplify specifying common element attributes.
 *
 * Any preamble information can be entered using the {@link append(String)}
 * method or its {@link Collection} sibling.
 *
 ***************************************************************************
 */
public class HtmlBuilder extends XmlBuilder
{
    /**
     * Default constructor for class HtmlBuilder.  Creates empty builder
     * with zero initial indent.
     *
     ***********************************************************************
     */
    public HtmlBuilder()
    {
        this("");
    } /* HtmlBuilder */

    /**
     * Constructor for class HtmlBuilder with initial indent.  Creates empty
     * builder with a given initial indent.
     *
     * @param initIndent String containing the indentation prefix to start
     *      with.
     *
     ***********************************************************************
     */
    public HtmlBuilder(String initIndent)
    {
        super(initIndent);
    } /* HtmlBuilder */

    /**
     * Adds an empty link element specifying the file to load CSS style
     * information from.
     *
     * @param fileUrlStr String containing the URL to use for the file.
     *
     * @throws NullPointerException when {@code fileUrlStr} is null.
     *
     ***********************************************************************
     */
    public void addCssFileLink(String fileUrlStr)
        throws NullPointerException
    {
        this.addEmptyElement(
            "link",
            new XmlAttribute("rel", "stylesheet"),
            requireNonNullAttributeVal("href", fileUrlStr, "fileUrlStr"));
    } /* addCssFileLink */

    /**
     * Adds a CSS style element with the given lines of text as content.
     *
     * @param lines Collection of strings representing the lines of text to
     *      use as content.
     *
     ***********************************************************************
     */
    public void addCssStyleElement(Collection<String> lines)
    {
        this.addWholeElement(
            "style", lines, new XmlAttribute("type", "text/css"));
    } /* addCssStyleElement */

    /**
     * Adds a CSS style element with the given lines of text as content.
     *
     * @param lines Array of strings representing the lines of text to
     *      use as content.
     *
     ***********************************************************************
     */
    public void addCssStyleElement(String[] lines)
    {
        this.addWholeElement(
            "style", lines, new XmlAttribute("type", "text/css"));
    } /* addCssStyleElement */

    /**
     * Adds an empty "meta" element with the given attributes.
     *
     * @param attributes Array of attributes for the element.
     *
     * @throws IllegalArgumentException when no attributes are specified.
     *
     ***********************************************************************
     */
    public void addMeta(XmlAttribute... attributes)
        throws IllegalArgumentException
    {
        if ((null == attributes) || (1 > attributes.length))
        {
            throw new IllegalArgumentException(
                "meta element requires at least one attribute.");
        }
        this.addEmptyElement("meta", attributes);
    } /* addMeta */

    /**
     * Adds a "meta" element specifying the given character set.
     *
     * @param charset String identifying the character set to specify;
     *      must not be null.
     *
     * @throws NullPointerException when {@code charset} is null.
     *
     ***********************************************************************
     */
    public void addMetaCharset(String charset)
        throws NullPointerException
    {
        this.addMeta(
            new XmlAttribute(
                "charset",
                Objects.requireNonNull(
                    charset, "'charset' must not be null")));
    } /* addMetaCharset */

    /**
     * Adds a "meta" element specifying the UTF-8 character set is being used.
     *
     ***********************************************************************
     */
    public void addMetaCharsetUtf8()
    {
        this.addMetaCharset("UTF-8");
    } /* addMetaCharsetUtf8 */

    /**
     * Adds a "meta" element specifying the content-type as HTML.
     *
     ***********************************************************************
     */
    public void addMetaHtmlContentType()
    {
        this.addMeta(
            new XmlAttribute("http-equiv", "Content-Type"),
            new XmlAttribute("content", "text/html;"));
    } /* addMetaHtmlContentType */

    /**
     * Adds an empty "meta" element with "name" and "content" attributes
     * with the given values.
     *
     * @param nameVal String containing the value for the "name" attribute;
     *      must not be null.
     * @param contentVal String containing the value for the "content"
     *      attribute; must not be null.
     *
     * @throws NullPointerException when either {@code nameVal} or
     *      {@code contentVal} is null.
     *
     ***********************************************************************
     */
    public void addMetaVal(String nameVal, String contentVal)
        throws NullPointerException
    {
        this.addMeta(
            new XmlAttribute(
                "name",
                Objects.requireNonNull(
                    nameVal, "'nameVal' must not be null.")),
            new XmlAttribute(
                "content",
                Objects.requireNonNull(
                    contentVal, "'contentVal' must not be null.")));
    } /* addMetaVal */

    /**
     * Adds a script element with the given lines of text as content and
     * optional attributes.
     *
     * @param lines Collection of strings representing the lines of text to
     *      use as content.
     * @param attributes Array of attributes for the element.
     *
     ***********************************************************************
     */
    public void addScriptElement(
        Collection<String> lines, XmlAttribute... attributes)
    {
        this.addWholeElement("script", lines, attributes);
    } /* addScriptElement */

    /**
     * Adds a script element with the given lines of text as content and
     * optional attributes.
     *
     * @param lines Array of strings representing the lines of text to
     *      use as content.
     * @param attributes Array of attributes for the element.
     *
     ***********************************************************************
     */
    public void addScriptElement(
        String[] lines, XmlAttribute... attributes)
    {
        this.addWholeElement("script", lines, attributes);
    } /* addScriptElement */

    /**
     * Adds a script element with the given lines of text as content and
     * optional attributes.
     *
     * @param lines Collection of strings representing the lines of text to
     *      use as content.
     * @param attributes Collection of attributes for the element.
     *
     ***********************************************************************
     */
    public void addScriptElement(
        Collection<String> lines, Collection<XmlAttribute> attributes)
    {
        this.addWholeElement("script", lines, attributes);
    } /* addScriptElement */

    /**
     * Adds a script element with the given lines of text as content and
     * optional attributes.
     *
     * @param lines Array of strings representing the lines of text to
     *      use as content.
     * @param attributes Collection of attributes for the element.
     *
     ***********************************************************************
     */
    public void addScriptElement(
        String[] lines, Collection<XmlAttribute> attributes)
    {
        this.addWholeElement("script", lines, attributes);
    } /* addScriptElement */

    /**
     * Adds "script" element specifying the file to load script information
     * from.
     *
     * @param fileUrlStr String containing the URL to use for the file.
     * @param withDefer Set true to include a "defer" attribute, false to
     *      omit it.
     *
     * @throws NullPointerException when {@code fileUrlStr} is null.
     *
     ***********************************************************************
     */
    public void addScriptFileRef(String fileUrlStr, boolean withDefer)
        throws NullPointerException
    {
        LinkedList<XmlAttribute> atts = new LinkedList<>();

        atts.add(requireNonNullAttributeVal("src", fileUrlStr, "fileUrlStr"));

        if (withDefer)
        {
            atts.add(new XmlAttribute("defer", null));
        }
        this.addWholeElement("script", "", atts);

    } /* addScriptFileRef */

    /**
     * Adds an empty image (img) element with optional "alt" attribute.
     *
     * @param fileUrlStr String containing the URL to use for the file.
     *
     * @param altStr String containing the "alt" text to display when the
     *      image cannot be loaded. Use null to omit this attribute.
     *
     * @throws NullPointerException when {@code fileUrlStr} is null.
     *
     ***********************************************************************
     */
    public void addImageElement(String fileUrlStr, String altStr)
        throws NullPointerException
    {
        this.addImageElement(fileUrlStr, altStr, null, null);
    } /* addImageElement */

    /**
     * Adds an empty image (img) element with optional normal attributes.
     *
     * @param fileUrlStr String containing the URL to use for the file.
     *
     * @param altStr String containing the "alt" text to display when the
     *      image cannot be loaded. Use null to omit this attribute.
     *
     * @param width Integer to use for the optional width attribute.
     *      Use null to omit this attribute.
     *
     * @param height Integer to use for the optional height attribute.
     *      Use null to omit this attribute.
     *
     * @throws NullPointerException when {@code fileUrlStr} is null.
     *
     ***********************************************************************
     */
    public void addImageElement(
        String fileUrlStr, String altStr, Integer width, Integer height)
        throws NullPointerException
    {
        LinkedList<XmlAttribute> atts = new LinkedList<>();

        atts.add(requireNonNullAttributeVal("src", fileUrlStr, "fileUrlStr"));
        addNonNullAttributeVal(atts, "alt", altStr);
        addNonNullAttributeVal(atts, "width", width);
        addNonNullAttributeVal(atts, "height", height);

        this.addWholeElement("script", "", atts);
    } /* addImageElement */

    /**
     * Pushes an open "html" element with optional language attribute.
     *
     * @param langStr String specifying the language attribute value.
     *      Set null to omit attribute.
     *
     ***********************************************************************
     */
    public void pushOpenHtmlElement(String langStr)
    {
        this.pushOpenElement(
            "html", optionalNonNullAttributeVal("lang", langStr));
    } /* pushOpenHtmlElement */

    /**
     * Pushes an open "html" element with language attribute specified as
     * english.
     *
     ***********************************************************************
     */
    public void pushOpenHtmlEnglishElement()
    {
        this.pushOpenHtmlElement("en");
    } /* pushOpenHtmlEnglishElement */
}
