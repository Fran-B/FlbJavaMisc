/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251222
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

import flb.data.GenericDataAccessorInt;
import flb.data.GenericDataContainer;

/**
 * Object for accessing an integer print preference in a 
 * {@link GenericDataContainer} and producing the appropriate attribute.
 *
 * @param <T> Type of javax-print {@link Attribute} that this "print
 *      preference" returns.
 *
 ***************************************************************************
 */
public abstract class PrintPrefAccessorInt<T extends Attribute>
    extends GenericDataAccessorInt
    implements PrintPrefAccessor
{
    /**
     * Basic constructor for class PrintPrefAccessorInt
     *
     * @param keyStr String to use as key for accessing data value.
     *
     ***********************************************************************
     */
    public PrintPrefAccessorInt(String keyStr)
    {
        super(keyStr, true);
    } /* PrintPrefAccessorInt */

    /**
     * Constructor for class PrintPrefAccessorInt
     *
     * @param key {@link PrintPrefsEnum} whose representation
     *      string should be used as the data key.
     *
     ***********************************************************************
     */
    public PrintPrefAccessorInt(PrintPrefsEnum key)
    {
        this(key.getRepresentationString());
    } /* PrintPrefAccessorInt */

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
            result = createAttribute(this.getIntValue(container));
        }
        return result;
    } /* getAttribute */

    /**
     * Method used to create the needed attribute from an integer value.
     *
     * Note that this method will only be called if the preference value has
     * been set.
     *
     * @param val Integer value for the generated attribute to hold.
     *
     * @return Attribute of correct type containing a give integer value.
     *
     ***********************************************************************
     */
    protected abstract T createAttribute(int val);
}
