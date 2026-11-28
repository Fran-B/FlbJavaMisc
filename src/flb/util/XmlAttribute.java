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

import java.util.Objects;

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
     * Constructor for class XmlAttribute.
     *
     * <p><b>Note</b> that there is a difference between specifying null
     * versus an empty string for the value in that the resulting attribute
     * specification will have ="" appended in the case of the empty string
     * whereas that will be omitted when the value is specified as null.
     *
     * @param name String containing the name for this attribute.
     *
     * @param value String containing the value for this attribute; may be
     *      null.
     *
     * @throws NullPointerException when name is null.
     *
     ***********************************************************************
     */
    public XmlAttribute(String name, String value)
        throws NullPointerException
    {
        mName =
            new String(
                Objects.requireNonNull(name, "'name' must not be null"));
        String valStr = null;
        if (null == value)
        {
            valStr = new String(value);
        }
        mValue = valStr;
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
     * </p><p>
     *
     * <b>Note</b> that when 'null' was supplied for the initial value the
     * new value after this call will be the given {@code sfx}.
     *
     * </p>
     * @param sfx String containing the content to append.
     *
     * @throws NullPointerException when the original value was set to null.
     *
     ***********************************************************************
     */
    public void appendValueString(String sfx)
        throws NullPointerException
    {
        if (null == mValue)
        {
            mValue = "";
        }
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
        if (null != mValue)
        {
            result.append("=\"");
            result.append(mValue);
            result.append('"');
        }
        return result.toString();
    } /* toString */
}
