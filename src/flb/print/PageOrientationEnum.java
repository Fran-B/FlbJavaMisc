/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251219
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

import javax.print.attribute.standard.OrientationRequested;
import flb.data.StringRepresentedEnum;

/**
 * Enumeration of potential document page orientation values.
 *
 * The expectation is that this contains a full set of values that map
 * to a standard javax.print {@link OrientationRequested} attribute.
 * Boolean methods exist to help with rendering process implementations.
 *
 ***************************************************************************
 */
public enum PageOrientationEnum
    implements StringRepresentedEnum, PrintAttributeProducer
{
    /** Selector for the portrait page orientation */
    Portrait(true, false, OrientationRequested.PORTRAIT),
    /** Selector for the landscape page orientation */
    Landscape(false, false, OrientationRequested.LANDSCAPE),
    /** Selector for the {@link OrientationRequested#REVERSE_PORTRAIT} page orientation */
    ReversePortrait(true, true, OrientationRequested.REVERSE_PORTRAIT),
    /** Selector for the {@link OrientationRequested#REVERSE_LANDSCAPE} page orientation */
    ReverseLandscape(false, true, OrientationRequested.REVERSE_LANDSCAPE),
    ;
    private final boolean mIsPortrait;
    private final boolean mIsReverse;
    private final OrientationRequested mAttribute;
    private final String mRepStr;

    /**
     * Constructor for class PageOrientationEnum
     *
     * @param isPortrait Set true for portrait orientation, false for 
     *      landscape.
     * @param isReverse Set true for "reverse" output rendering, false for 
     *      normal.
     * @param attVal {@link OrientationRequested} attribute value.
     *
     ***********************************************************************
     */
    PageOrientationEnum(
        boolean isPortrait, boolean isReverse, OrientationRequested attVal)
    {
        mIsPortrait = isPortrait;
        mIsReverse = isReverse;
        mAttribute = attVal;
        mRepStr = createRepStr(this);

    } /* PageOrientationEnum */

    /**
     * Obtains the javax.print.attrbute {@link OrientationRequested}
     * attribute associated with this enumeration member.
     *
     * @return The {@link OrientationRequested} attribute associated with
     *      this enumeration member.
     *
     ***********************************************************************
     */
    @Override
    public OrientationRequested getPrintAttribute()
    {
        return mAttribute;
    } /* getAttribute */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public String getRepresentationString()
    {
        return mRepStr;
    } /* getRepresentationString */

    /**
     * Determines if this orientation is Portrait
     *
     * @return True if this orientaiton is Portrait, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isPortrait()
    {
        return mIsPortrait;
    } /* isPortrait */

    /**
     * Determines if this orientation is Reverse
     *
     * @return True if this orientaiton is Reverse, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isReverse()
    {
        return mIsReverse;
    } /* isReverse */

    /**
     * Obtains a short "representation" string for a given instance.
     *
     * @return String containing a short "representation" string for
     *      the given instance.
     *
     ***********************************************************************
     */
    private static String createRepStr(PageOrientationEnum theEnum)
    {
        StringBuilder buff = new StringBuilder();
        if (theEnum.mIsReverse)
        {
            buff.append("rev");
        }
        if (theEnum.mIsPortrait)
        {
            buff.append("Portrait");
        }
        else
        {
            buff.append("Landscape");
        }
        return buff.toString();
        
    } /* createRepStr */
}
