/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250409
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
package flb.data;

/**
 * Enumeration for types of {@link GenericDataValue}.
 *
 * Note that ENUM_STRING is actually a sub-type of string.
 *
 ***************************************************************************
 */
public enum GenericDataValueTypeEnum implements StringRepresentedEnum
{
    /** Indicates value is a boolean */
    BOOLEAN('b'),
    /** Indicates value is a double */
    DOUBLE('d'),
    /** Indicates value is an integer */
    INTEGER('i'),
    /** Indicates value is a string */
    STRING('s'),
    /** Indicates value is a string enumeration */
    ENUM_STRING('e'),
    ;
    private final char mIdChar;

    /**
     * Constructor for class GenericDataValueTypeEnum
     *
     * @param idChar Character to use as identity for this "data value type".
     *
     ***********************************************************************
     */
    GenericDataValueTypeEnum(char idChar)
    {
        mIdChar = idChar;

    } /* GenericDataValueTypeEnum */

    /**
     * Gets the ID-Char associated with this enumeration member.
     *
     * @return Char to use for encoding/decoding this "value type".
     *
     ***********************************************************************
     */
    public char getIdChar()
    {
        return mIdChar;
    } /* getIdChar */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public String getRepresentationString()
    {
        return String.valueOf(mIdChar);
    } /* getRepresentationString */

    /**
     * Decodes a given ID-Char into its associated enumeration member.
     *
     * @param ch Char to be decoded.
     * @return Enumeration member associated with the given char.
     *      Null when none exists.
     *
     ***********************************************************************
     */
    public static GenericDataValueTypeEnum decode(char ch)
    {
        GenericDataValueTypeEnum result = null;

        for (GenericDataValueTypeEnum thisEnum
                 : GenericDataValueTypeEnum.values())
        {
            if (thisEnum.getIdChar() == ch)
            {
                result = thisEnum;
                break;
            }
        }
        return result;
    } /* decode */

    /**
     * Method to "look-up" the enum member with a given representation
     * string.
     *
     * @param repStr Representation-String to look-up.
     *
     * @return Matching enumeration or null when no match is found.
     *
     ***********************************************************************
     */
    public static GenericDataValueTypeEnum lookupEnumValue(String repStr)
    {
        return StringRepresentedEnum.lookupEnumValue(
            repStr, GenericDataValueTypeEnum.values());
    }
}
