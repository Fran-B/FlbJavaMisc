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
 * Boolean implementation for {@link GenericDataValue}.
 *
 ***************************************************************************
 */
public class GenericDataValueBool extends GenericDataValue
{
    private final boolean mVal;

    /**
     * Constructor for class GenericDataValueBool
     *
     * @param val The data value.
     *
     ***********************************************************************
     */
    public GenericDataValueBool(boolean val)
    {
        super(GenericDataValueTypeEnum.BOOLEAN);
        mVal = val;
    } /* GenericDataValueBool */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public boolean getBool(boolean isStrict)
        throws RuntimeException
    {
        return mVal;
    } /* getBool */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public int getInt(boolean isStrict)
        throws RuntimeException
    {
        if (isStrict)
        {
            throw new RuntimeException(
                "Generic value is boolean, not integer.");
        }
        return (mVal ? 1 : 0);
    } /* getInt */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public double getDbl(boolean isStrict)
        throws RuntimeException
    {
        if (isStrict)
        {
            throw new RuntimeException(
                "Generic value is boolean, not double.");
         }
        return (mVal ? 1.0 : 0.0);
    } /* getDbl */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public String getString()
    {
        return Boolean.toString(mVal);
    } /* getString */
}
