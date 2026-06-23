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
package flb.doc;

import flb.data.StringRepresentedEnum;

/**
 * Enumeration of table-specific document preference items.
 *
 *
 ***************************************************************************
 */
public enum TableDocPrefsEnum implements StringRepresentedEnum
{
    /** Identifies list of column widths to use for display purposes. */
    DisplayColumnWidths ("DCW"),
    /** Identifies list of column widths to use when printing. */
    PrintColumnWidths   ("PCW"),
    /** Indicates column headings should be repeater at the top of each page */
    RepeatColumnHeadings ("RCH"),
    /** Indicates page width overflow is printed before length overflow. */
    PrintWidthFirst     ("PWF"),
    ;
    private final String mIdStr;

    /**
     * Constructor for class TableDocPrefsEnum
     *
     * @param idStr String to use for an encoding identifier.
     *
     ***********************************************************************
     */
    TableDocPrefsEnum(String idStr)
    {
        mIdStr = idStr;
    } /* TableDocPrefsEnum */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public String getRepresentationString()
    {
        return mIdStr;
    } /* getRepresentationString */

    /**
     * Method to "look-up" the enum member with a given representation
     * string.
     *
     * @param repStr Representation-String to search for among the values.
     *
     * @return Enum member with the given repStr or null when no matching
     *      instance exists.
     *
     ***********************************************************************
     */
    public static TableDocPrefsEnum lookup(String repStr)
    {
        return StringRepresentedEnum.lookupEnumValue(repStr, values());
    } /* lookup */
}
