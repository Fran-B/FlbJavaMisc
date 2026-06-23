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

import javax.print.attribute.standard.PrintQuality;
import flb.data.StringRepresentedEnum;

/**
 * Enumeration of print-quality choices.
 *
 *
 * The expectation is that this contains a full set of values that map
 * to a standard javax.print {@link PrintQuality} attribute.
 *
 *
 ***************************************************************************
 */
public enum PrintQualityEnum
    implements StringRepresentedEnum, PrintAttributeProducer
{
    /** Selects normal print quality */
    NORMAL("norm", PrintQuality.NORMAL),
    /** Selects high print quality */
    HIGH ("high",  PrintQuality.HIGH),
    /** Selects draft print quality */
    DRAFT ("dft",  PrintQuality.DRAFT),
    ;

    private final String mRepStr;
    private final PrintQuality mAttributeValue;

    /**
     * Default constructor for class PrintQualityEnum
     *
     * @param repStr String to use as Representation String.
     *
     * @param attVal {@link PrintQuality} attribute value equivalent.
     *
     ***********************************************************************
     */
    PrintQualityEnum(String repStr, PrintQuality attVal)
    {
        mRepStr = repStr;
        mAttributeValue = attVal;
    } /* PrintQualityEnum */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public PrintQuality getPrintAttribute()
    {
        return mAttributeValue;
    } /* getPrintAttribute */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public String getRepresentationString()
    {
        return mRepStr;
    } /* getRepresentationString */
}
