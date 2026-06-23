/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250622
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
package flb.data;

/**
 * String implementation for {@link GenericDataValue}.
 *
 ***************************************************************************
 */
public class GenericDataValueString extends GenericDataValue
{
    /** Default character to use when quoting the string. */
    public static final char DEFAULT_QUOTE_CHAR = '"';
    /** String value of this instance. */
    protected final String mVal;
    /** Character to use when quoting this string. */
    protected final char mQuoteChar;

    /**
     * Constructor for class GenericDataValueString using double-quote
     * character for quoted string.
     *
     * @param val String containing the data value.
     *
     ***********************************************************************
     */
    public GenericDataValueString(String val)
    {
        this(val, DEFAULT_QUOTE_CHAR);

    } /* GenericDataValueString */

    /**
     * Constructor for class GenericDataValueString that accepts alternate
     * "quote char".
     *
     * @param val String containing the data value.
     * @param quoteChar Character to use when quoting this string.
     *
     ***********************************************************************
     */
    public GenericDataValueString(String val, char quoteChar)
    {
        this(val, quoteChar, GenericDataValueTypeEnum.STRING);

    } /* GenericDataValueString */

    /**
     * Sub-type constructor for class GenericDataValueString that
     * allows for alternate value-type.
     *
     * @param val String containing the data value.
     * @param quoteChar Character to use when quoting this string.
     *
     * @param valType {@link GenericDataValueTypeEnum} identifying the
     *      "type" of this data value.
     *
     ***********************************************************************
     */
    protected GenericDataValueString(
        String val, char quoteChar, GenericDataValueTypeEnum valType)
    {
        super(valType);
        mVal = val;
        mQuoteChar = quoteChar;

    } /* GenericDataValueString */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public boolean getBool(boolean isStrict)
        throws RuntimeException
    {
        throw new RuntimeException(
            "Generic value is string, not boolean.");
    } /* getBool */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public double getDbl(boolean isStrict)
        throws RuntimeException
    {
        throw new RuntimeException(
            "Generic value is string, not double.");
    } /* getDbl */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public int getInt(boolean isStrict)
        throws RuntimeException
    {
        throw new RuntimeException(
            "Generic value is string, not integer.");
    } /* getInt */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public String getString()
    {
        return new String(mVal);
    } /* getString */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public String toString()
    {
        return mQuoteChar + getString() + mQuoteChar;
    } /* toString */
}
