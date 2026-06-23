/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251223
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
package flb.print;

import javax.print.attribute.Attribute;

import flb.data.GenericDataAccessorBool;
import flb.data.GenericDataContainer;

/**
 * Object for accessing a boolean print preference in a 
 * {@link GenericDataContainer} and producing the appropriate attribute
 * eumeration member.
 *
 * @param <T> Enumerated {@link Attribute} type to be returned by the
 *      {@link PrintPrefAccessor} implementation.
 *
 ***************************************************************************
 */
public class PrintPrefAccessorBoolEnum<T extends Attribute>
    extends GenericDataAccessorBool
    implements PrintPrefAccessor
{
    private final T mTrueAtt;
    private final T mFalseAtt;

    /**
     * Basic constructor for class PrintPrefAccessorBoolEnum
     *
     * @param keyStr String to use as key for accessing data value.
     *
     * @param trueAtt Attribute enumeration member to return when preference
     *      is true.
     *
     * @param falseAtt Attribute enumeration member to return when preference
     *      is false.
     *
     ***********************************************************************
     */
    public PrintPrefAccessorBoolEnum(String keyStr, T trueAtt, T falseAtt)
    {
        super(keyStr, true);
        mTrueAtt = trueAtt;
        mFalseAtt = falseAtt;

    } /* PrintPrefAccessorBoolEnum */

    /**
     * Constructor for class PrintPrefAccessorBoolEnum
     *
     * @param key {@link PrintPrefsEnum} whose representation
     *      string should be used as the data key.
     *
     * @param trueAtt Attribute enumeration member to return when preference
     *      is true.
     *
     * @param falseAtt Attribute enumeration member to return when preference
     *      is false.
     *
     ***********************************************************************
     */
    public PrintPrefAccessorBoolEnum(PrintPrefsEnum key, T trueAtt, T falseAtt)
    {
        this(key.getRepresentationString(), trueAtt, falseAtt);

    } /* PrintPrefAccessorBoolEnum */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public T getAttribute(GenericDataContainer container)
    {
        T result = null;

        if (this.isValueSet(container))
        {
            if (this.isTrue(container))
            {
                result = mTrueAtt;
            }
            else
            {
                result = mFalseAtt;
            }
        }
        return result;
    } /* getAttribute */
}
