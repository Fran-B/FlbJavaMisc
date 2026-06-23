/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251206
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

import javax.print.attribute.standard.DialogTypeSelection;
import flb.data.StringRepresentedEnum;

/**
 * Enumeration of possible print dialog choices.
 *
 * Java has two build-in interfaces: COMMON and NATIVE.  The package
 * containing this enumberation also has a CUSTOM dialog that can be used.
 * This enumeration supports all three for use a document property or
 * application print action choice.  The possibility of "none" is also
 * supported as a property choice in order to force a prompt for selection at
 * print time.
 *
 ***************************************************************************
 */
public enum PrinterDialogTypeEnum implements StringRepresentedEnum
{
    /** Represents choice of no dialog type. */
    NONE('0', null),
    /** Represents choice of "custom" dialog type. */
    CUSTOM('P', null),
    /** Represents choice of {@link DialogTypeSelection#COMMON} dialog type. */
    COMMON('C', DialogTypeSelection.COMMON),
    /** Represents choice of {@link DialogTypeSelection#NATIVE} dialog type. */
    NATIVE('N', DialogTypeSelection.NATIVE)
    ;
    private final char mValChar;
    private final DialogTypeSelection mPrinterDialogTypeAtt;

    /**
     * Constructor for class PrinterDialogTypeEnum
     *
     * @param valChar Character to use as value for this meta-data item.
     *
     * @param dialogTypeAtt {@link DialogTypeSelection} associated with this 
     *      member; null when not applicable.
     *
     ***********************************************************************
     */
    PrinterDialogTypeEnum(char valChar, DialogTypeSelection dialogTypeAtt)
    {
        mValChar = valChar;
        mPrinterDialogTypeAtt = dialogTypeAtt;
    } /* PrinterDialogTypeEnum */

    /**
     * Gets the {@link DialogTypeSelection} attribute associated with this
     * member.
     *
     * @return {@link DialogTypeSelection} attribute associated with this
     *      member.
     *
     ***********************************************************************
     */
    public DialogTypeSelection getPrinterDialogTypeAttribute()
    {
        return mPrinterDialogTypeAtt;
    } /* getPrinterDialogTypeAtt */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public String getRepresentationString()
    {
        return Character.toString(mValChar);
    } /* getRepresentationString */

    /**
     * Looks-up a given String to find the matching enumeration instance.
     *
     * @param repStr String containing the representation-string to look-up.
     * @return Enumeration member represented by the given repStr.
     *      Null when none exists.
     *
     ***********************************************************************
     */
    public static PrinterDialogTypeEnum lookup(String repStr)
    {
        return StringRepresentedEnum.lookupEnumValue(
            repStr, PrinterDialogTypeEnum.values());

    } /* lookup */
}
