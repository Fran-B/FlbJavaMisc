/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251218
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

import flb.data.StringRepresentedEnum;

/**
 * Enumeration of Print Preferences for documents.
 * <p>
 *
 * These represent the {@link javax.print.attribute.PrintRequestAttribute}
 * implementations that are likely to be stored as "preference settings" for
 * a given document.  Most of these are also
 *
 * {@link javax.print.attribute.DocAttribute} implementations, but those
 * that are not are expected to be identified as such.
 *
 * </p><p>
 *
 * Short, upper-case single-character, identifiers are provided to reduce
 * space required for container encoding.  Less general identifiers are
 * expected to use more than one character to prevent problems.
 *
 * </p><p>
 *
 * Other than {@link javax.print.attribute.standard.MediaName} redundant with 
 * {@link javax.print.attribute.standard.MediaSizeName},
 *
 * the available attribute.standards that are not included in this enumerated list
 * fall into the following categories:
 *
 * </p>
 * <div style="margin-left: 1em;">
 * <h2>Specialized Commercial Attributes</h2>
 * <div style="margin-left: 1em;">
 *
 * <p>These are:</p>
 * <ul>
 *  <li>{@link javax.print.attribute.standard.Finishings}
 *    such as staple, bind, cover, etc.</li>
 *  <li>
 *    {@link javax.print.attribute.standard.PrinterResolution}
 *    specifying feed and cross-feed resolutions.
 *    It is not clear why this would be important for ordinary documents.
 *  </li>
 *  <!--li>{@link javax.print.attribute.standard.}</li-->
 * </ul>
 * </div>
 *
 * <h2>Likely Application/Job Specific Attributes</h2>
 * <div style="margin-left: 1em;">
 *
 * <p>These are:</p>
 * <ul>
 *  <li>{@link javax.print.attribute.standard.DialogTypeSelection}
 *    is used to select a type of "Printer Dialog" of which the
 *    {@link flb.print} {@link PrinterDialog} is not included.
 *    Therefore, this requires specialized application support so it should
 *    not be included in the generic print preferences list.
 *  </li>
 *  <li>{@link javax.print.attribute.standard.Fidelity}</li>
 *  <li>{@link javax.print.attribute.standard.JobHoldUntil}</li>
 *  <li>{@link javax.print.attribute.standard.JobImpressions}</li>
 *  <li>{@link javax.print.attribute.standard.JobKOctets}</li>
 *  <li>{@link javax.print.attribute.standard.JobMediaSheets}</li>
 *  <li>{@link javax.print.attribute.standard.JobName}</li>
 *  <li>{@link javax.print.attribute.standard.JobPriority}</li>
 *  <li>{@link javax.print.attribute.standard.JobSheets}</li>
 *  <li>{@link javax.print.attribute.standard.MultipleDocumentHandling}</li>
 *  <li>{@link javax.print.attribute.standard.RequestingUserName}</li>
 *  <!--li>{@link javax.print.attribute.standard.}</li-->
 * </ul>
 * </div>
 *
 * <h2>Likely Non-persistent Runtime Attributes</h2>
 * <div style="margin-left: 1em;">
 *
 * <p>These are:</p>
 * <ul>
 *  <li>{@link javax.print.attribute.standard.Copies}
 *    is typically set per print request.</li>
 *  <li>{@link javax.print.attribute.standard.Destination} is typically "Print Service" specific.</li>
 *  <li>{@link javax.print.attribute.standard.PageRanges}
 *    is typically set per print request.  However, it is conceivable that
 *    a document might contain information that is not wanted in a typical
 *    printing.
 *  </li>
 *  <!--li>{@link javax.print.attribute.standard.}</li-->
 * </ul>
 * </div>
 *
 * </div>
 *
 * @todo Add implementation for {@link javax.print.attribute.standard.PageRanges}
 *
 ***************************************************************************
 */
public enum PrintPrefsEnum implements StringRepresentedEnum
{
    /** Specifies {@link javax.print.attribute.standard.Chromaticity} */
    UseColor('C'),
    /** Specifies {@link javax.print.attribute.standard.Sides} */
    DoubleSided('S'),
    /** Specifies {@link javax.print.attribute.standard.OrientationRequested} */
    Orientation('O'),
    /** Specifies {@link javax.print.attribute.standard.NumberUp} */
    PagesPerSheet('N'),

    // implement later
    //** Specifies {@link javax.print.attribute.standard.PageRanges} */
    //PageRanges('R'),

    /** Specifies {@link javax.print.attribute.standard.MediaSizeName} */
    PaperSize('P'),
    /** Specifies {@link javax.print.attribute.standard.MediaTray} */
    PaperSource('F'),
    /** Specifies print-only
     * {@link javax.print.attribute.standard.PresentationDirection} */
    PresentationDirection('D', true), // print only
    /** Specifies {@link javax.print.attribute.standard.PrintQuality} */
    PrintQuality('Q'),
    /** Specifies {@link javax.print.attribute.standard.SheetCollate} */
    CollateSheets('?')
    ;
    private final char mIdChar;
    private final boolean mIsPrintOnly;

    /**
     * Constructor for class PrintDocPrefsEnum
     *
     * @param idChar Character to use as identity for this item.
     *
     ***********************************************************************
     */
    PrintPrefsEnum(char idChar)
    {
        this(idChar, false);
    } /* PrintDocPrefsEnum */

    /**
     * Constructor for class PrintDocPrefsEnum
     *
     * @param idChar Character to use as identity for this item.
     *
     ***********************************************************************
     */
    PrintPrefsEnum(char idChar, boolean isPrintOnly)
    {
        mIdChar = idChar;
        mIsPrintOnly = isPrintOnly;
    } /* PrintDocPrefsEnum */

    /**
     * Determines if this preference represents an attribute that is only a
     * "print" attribute.
     *
     * @return True if this preference represents an attribute that is
     *      only a "print" attribute; false if "doc" also.
     *
     ***********************************************************************
     */
    public boolean isPrintOnly()
    {
        return mIsPrintOnly;
    } /* isPrintOnly */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public String getRepresentationString()
    {
        return Character.toString(mIdChar);
    } /* getRepresentationString */

    /**
     * Method to look-up a {@link PrintPrefsEnum} member using its
     * "representation string".
     *
     * @param repStr {@link String} to match with a member's "representation
     *      string".
     *
     * @return {@link PrintPrefsEnum} member with matching "representation
     *      string".  n/ull when no match is found.
     *
     ***********************************************************************
     */
    public static PrintPrefsEnum lookup(String repStr)
    {
        return StringRepresentedEnum.lookupEnumValue(repStr, values());
    } /* lookup */
}
