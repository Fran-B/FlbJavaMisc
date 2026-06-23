/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251221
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

import flb.data.GenericDataAccessorEnum;
import flb.data.GenericDataContainer;
//import flb.data.GenericDataValue;
//import flb.data.GenericDataValue;
import javax.print.attribute.Attribute;

import flb.data.StringRepresentedEnum;

/**
 * Object for accessing an enumerated print preference and
 * attribute-producer in a {@link GenericDataContainer}.
 *
 * @param <T> Type of {@link Enum} that this "print preference"
 *      {@link Attribute} contains.
 *
 ***************************************************************************
 */
public class PrintPrefAccessorEnum
    <T extends Enum<?> & StringRepresentedEnum & PrintAttributeProducer>
    extends GenericDataAccessorEnum<T>
    implements PrintPrefAccessor
{
    /**
     * Basic constructor for class PrintPrefAccessorEnum
     *
     * @param keyStr String to use as key for accessing data value.
     *
     * @param values Array of {@link StringRepresentedEnum} values to
     *      search when converting stored values from string.
     *
     ***********************************************************************
     */
    public PrintPrefAccessorEnum(String keyStr, T[] values)
    {
        super(keyStr, values);
    } /* PrintPrefAccessorEnum */

    /**
     * Constructor for class PrintPrefAccessorEnum
     *
     * @param key {@link PrintPrefsEnum} whose representation
     *      string should be used as the data key.
     *
     * @param values Array of {@link StringRepresentedEnum} values to
     *      search when converting stored values from string.
     *
     ***********************************************************************
     */
    public PrintPrefAccessorEnum(PrintPrefsEnum key, T[] values)
    {
        this(key.getRepresentationString(), values);
    } /* PrintPrefAccessorEnum */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public Attribute getAttribute(GenericDataContainer container)
    {
        Attribute result = null;
        T enumVal = getEnumValue(container);

        if (null != enumVal)
        {
            result = enumVal.getPrintAttribute();
        }
        return result;
    } /* getAttribute*/
}
