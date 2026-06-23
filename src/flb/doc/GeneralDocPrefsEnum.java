/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250722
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
 * Enumeration of general document preference items.
 *
 * Short identifiers are provided to reduce space required for value
 * encoding.  Other identifiers are expected to use something other than two
 * characters to prevent problems.
 *
 * @see GeneralDocPrefsMgr
 *
 ***************************************************************************
 */
public enum GeneralDocPrefsEnum implements StringRepresentedEnum
{
    /** String containing specialized format string for footer */
    FooterFormat("FFmt"),
    /** String containing specialized format string for header */
    HeaderFormat("HFmt"),
    /**
     * String containing space-separated list of margin values.
     *
     * Units are specific to type of document.
     */
    Margins("Mv")
    ;
    private final String mIdStr;

    /**
     * Constructor for class DocPrefsEnum
     *
     * @param idStr String to use for an encoding identifier.
     *
     ***********************************************************************
     */
    GeneralDocPrefsEnum(String idStr)
    {
        mIdStr = idStr;
    } /* DocPrefsEnum */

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
    public static GeneralDocPrefsEnum lookup(String repStr)
    {
        return StringRepresentedEnum.lookupEnumValue(repStr, values());
    } /* lookup */
}
