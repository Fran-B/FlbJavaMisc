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

/**
 * Object to contain an XML Element Attribute.
 *
 * The methods of this class all expect the caller to take responsibility
 * for the validity of the character content in the strings provided.
 *
 ***************************************************************************
 */
public class XmlAttribute
{
    private String mName;
    private String mValue;

    /**
     * Constructor for class XmlAttribute
     *
     * @param name String containing the name for this attribute.
     * @param value String containing the value for this attribute.
     *
     ***********************************************************************
     */
    public XmlAttribute(String name, String value)
    {
        mName = new String(name);
        mValue = new String(value);
    } /* XmlAttribute */

    /**
     * Copy constructor for class XmlAttribute
     *
     * @param other XmlAttribute to copy.
     *
     ***********************************************************************
     */
    public XmlAttribute(XmlAttribute other)
    {
        this(other.mName, other.mValue);

    } /* XmlAttribute */

    /**
     * Appends given string to the current value of this attribute.
     * <p>
     *
     * Some attributes have complex content that requires logic for
     * determining the entire content.  This method is useful when it is
     * difficult to determine the entire content at construction time.  The
     * caller is entirely responsible for supplying any punctuation or
     * delimiters required by the specific attribute.
     *
     * </p><p>
     *
     * One good example is the HTML 'style' attribute that actually contains
     * a number of formatting characteristics in a single attribute.
     *
     * </p>
     * @param sfx String containing the content to append.
     *
     ***********************************************************************
     */
    public void appendValueString(String sfx)
    {
        mValue += sfx;
    } /* appendValueString */

    /**
     * Obtains this attribute in XML string form.
     *
     * @return XML String form of this attribute.
     *
     ***********************************************************************
     */
    public String toString()
    {
        StringBuilder result = new StringBuilder();
        result.append(mName);
        result.append("=\"");
        result.append(mValue);
        result.append('"');

        return result.toString();
    } /* toString */
}
