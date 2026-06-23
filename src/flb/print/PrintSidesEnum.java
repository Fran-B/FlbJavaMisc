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

import javax.print.attribute.standard.Sides;
import flb.data.StringRepresentedEnum;

/**
 * Enumeration of print-sides (duplex) choices.
 *
 * The expectation is that this contains a set of useful values that map
 * to a standard javax.print {@link Sides} attribute.
 *
 * <p>
 *
 * The standard attribute names can be confusing and they contain what
 * are effectively duplicates choices.  This reduces the available set
 * to the minimum to be presented to the user.
 *
 * </p><p>
 *
 * A method to obtian a plain-text help doclet is also provided to
 * help guide the user when these names must be selected from a
 * pull-down menu.
 *
 * </p>
 ***************************************************************************
 */
public enum PrintSidesEnum
    implements StringRepresentedEnum, PrintAttributeProducer
{
    /** Selects normal two-sided printing. */
    Duplex           ("DPLX", Sides.DUPLEX),
    /** Selects single-sided printing. */
    OneSided         ("SS",   Sides.ONE_SIDED),
    /** Selects short-edge two-sided printing. */
    TwoSidedShortEdge("TSSE", Sides.TWO_SIDED_SHORT_EDGE),
    ;

    private final String mRepStr;
    private final Sides  mAttributeValue;

    /**
     * Constructor for class PrintSidesEnum
     *
     * @param repStr String to use as Representation String.
     *
     * @param attVal {@link Sides} attribute value equivalent.
     *
     ***********************************************************************
     */
    PrintSidesEnum(String repStr, Sides attVal)
    {
        mRepStr = repStr;
        mAttributeValue = attVal;
    } /* PrintSidesEnum */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public Sides getPrintAttribute()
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
