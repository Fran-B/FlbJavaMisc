/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250619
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
 ***************************************************************************
 */
package flb.data;

/**
 * Top-level abstraction for a generic data item value.
 * <p>
 *
 * An abstract data value is a value that may be of any supported primative
 * value type as defined by {@link GenericDataValueTypeEnum}.  This
 * abstraction defines required methods that allow for controlled type
 * conversion between types where appropriate.
 *
 * </p><p>
 *
 * The concept of "controlled type conversion" is handled by a boolean
 * argument to the primitive value getter methods; called beStrict.  Said
 * argument is used to determine if say a numeric value is allowed to be
 * converted to, or from, a boolean.  Said argument is ignored when
 * converting between integer and floating-point as described by those
 * specific methods.
 *
 * </p>
 ***************************************************************************
 */
public abstract class GenericDataValue
{
    private final GenericDataValueTypeEnum mValType;

    /**
     * Constructor for class GenericDataValue sets its immutable type.
     *
     * @param valType {@link GenericDataValueTypeEnum} identifying the
     *      "type" of this data value.
     *
     * @throws NullPointerException when valType is null.
     *
     ***********************************************************************
     */
    protected GenericDataValue(GenericDataValueTypeEnum valType)
        throws NullPointerException
    {
        mValType = valType;
        if (null == mValType)
        {
            throw new NullPointerException(
                "Null GenericDataValueTypeEnum not allowed");
        }
    } /* GenericDataValue */

    /**
     * Obtains the specific "type" of this value.
     *
     * @return The {@link GenericDataValueTypeEnum} value identifying the
     *      actual "type" of this value.
     *
     ***********************************************************************
     */
    public GenericDataValueTypeEnum getType()
    {
        return mValType;
    }

    /**
     * Obtains the value of this instance as a boolean.  When allowed,
     * numeric types are converted to true when not zero.
     *
     * @param isStrict set true to prevent conversion from a numeric value.
     *
     * @return The value of this instance as a boolean.
     *
     * @throws RuntimeException when type is string or isStrict
     *      prevents conversion from a numeric type.
     *
     ***********************************************************************
     */
    public abstract boolean getBool(boolean isStrict)
        throws RuntimeException;

    /**
     * Obtains the value of this instance as a double.  This method will
     * always silently convert an integer value into a double since that
     * will not cause any loss of precision.
     *
     * @param isStrict set true to prevent conversion from a boolean value.
     *
     * @return The value of this instance as a double.
     *
     * @throws RuntimeException when type is string or isStrict
     *      prevents conversion from boolean.
     *
     ***********************************************************************
     */
    public abstract double getDbl(boolean isStrict)
        throws RuntimeException;

    /**
     * Obtains the value of this instance as an integer.  This method will
     * never convert a double value to integer because that may cause loss
     * of precision.
     *
     * @param isStrict set true to prevent conversion from a boolean value.
     *
     * @return The value of this instance as an integer.
     *
     * @throws RuntimeException when type is double or string or isStrict
     *      prevents conversion from boolean.
     *
     ***********************************************************************
     */
    public abstract int getInt(boolean isStrict)
        throws RuntimeException;

    /**
     * Obtains the value of this instance as an unquoted string.
     *
     * @return The value of this instance as a string.
     *
     ***********************************************************************
     */
    public abstract String getString();

    /**
     * Obtains this value in string form.
     *
     * This differs from {@link getString} only for values of type STRING
     * in that values of type STRING will be enclosed in quotes but other
     * value types will not.
     *
     * @return This value in string form.
     *
     ***********************************************************************
     */
    public String toString()
    {
        return getString();
    }

    /**
     * Obtains a string containing the "type identifier" followed by the
     * value as returned by the {@link #toString} method.
     *
     * <b>Note</b> that a {@link GenericDataValueEnum} will encode correctly.
     * However, if the "case" of the "string value" does not match the case
     * of the "representation string" a NumberFormatException will be thrown
     * when {@link parseTypeEncodedValue(str, Enum[])} is called because the
     * string "lookup" will fail.  When a wrong-case enum encoding is passed
     * to the {@link parseTypeEncodedValue} method, not failure will occur
     * because without being supplied a set of enumerations to search, the
     * value will be returned as a {@link GenericDataValueString} rather
     * than a {@link GenericDataValueEnum}.
     *
     * @return String containing the "type encoded" value as expected to be
     *      parsed by the {@link parseTypeEncodedValue} method.
     *
     ***********************************************************************
     */
    public String getTypeEncodedValue()
    {
        return getType().getIdChar() + this.toString();
    } /* getTypeEncodedValue */

    /**
     * Obtains the {@link GenericDataValue} as identified by the given
     * "type-encoded" string.
     *
     * <b>Note</b> that when the encoded type is "enum", this method will
     * silently convert it into a "string type". Use the method that accepts
     * an array of potential enum values to prevent this from occurring.
     *
     * @param str String to parse/decode.
     *
     * @return {@link GenericDataValue} encoded in {@code str}
     *
     * @throws NullPointerException when str is null.
     *
     * @throws NumberFormatException when str is blank or does not conform
     *      to a properly formatted value of the indicated type.
     *
     ***********************************************************************
     */
    public static GenericDataValue parseTypeEncodedValue(String str)
        throws NullPointerException, NumberFormatException
    {
        return parseTypeEncodedValue(str, null);

    } /* parseTypeEncodedValue */

    /**
     * Obtains the {@link GenericDataValue} as identified by the given
     * "type-encoded" string.
     *
     * <p><b>Notes:</b></p>
     * <ul>
     *   <li>
     *     When null is supplied for {@code enumValues}, an "enum
     *     type" parameter will silently be converted into a "string
     *     type".
     *   </li>
     *   <li>
     *     When {@code enumValues} is supplied, a
     *     {@link NumberFormatException} will be thrown if {@code str} does
     *     not match the "representation" of any of those values.
     *   </li>
     *   <li>
     *     See {@link GenericDataValueEnum} for details regarding the
     *     "representation" string of an enum.
     *   </li>
     * </ul>
     *
     * @param <T> Type of {@link Enum} values being supplied when not null.
     *
     * @param str String to parse/decode.
     *
     * @param enumValues Array of enumeration values to search when type
     *      identifier is enum.  Passing null will cause enum to be returned
     *      as STRING.
     *
     * @return {@link GenericDataValue} encoded in {@code str}
     *
     * @throws NullPointerException when str is null.
     *
     * @throws NumberFormatException when str is blank or does not conform
     *      to a properly formated value of the indicated type.
     *
     ***********************************************************************
     */
    public static <T extends Enum<?>>
        GenericDataValue parseTypeEncodedValue(String str, T[] enumValues)
        throws NullPointerException, NumberFormatException
    {
        if (null == str)
        {
            throw new NullPointerException(
                "GenericDataValue.parseTypeEncodedValue() was passed null.");
        }
        else if (str.isEmpty())
        {
            throw new NumberFormatException(
                "GenericDataValue.parseTypeEncodedValue() empty string invalid");
        }
        else if (2 > str.length())
        {
            throw new NumberFormatException(
                "GenericDataValue.parseTypeEncodedValue() string too short"
                + "; 2 chars minimum required.");
        }

        char typeChar = str.charAt(0);
        GenericDataValueTypeEnum valType =
            GenericDataValueTypeEnum.decode(typeChar);
        if (null == valType)
        {
            throw new NumberFormatException(
                "Unknown type identifier char '" + typeChar + "'");
        }
        return parseValue(str.substring(1), valType, enumValues);

    } /* parseTypeEncodedValue */

    /**
     * Obtains the {@link GenericDataValue} whose type is identified by the
     * given valType.
     *
     * <b>Note</b> that this will return a "string value" for enum
     * since there is no way to know how to translate the value. Use
     * the method that accepts an array of potential enum values to
     * prevent this from occurring.
     *
     * @param str String to parse/decode.
     * @param valType {@link GenericDataValueTypeEnum} instance indicating
     *      the "type" of value to parse.
     *
     * @return {@link GenericDataValue} of proper type.
     *
     * @throws NullPointerException when str, or valType, is null.
     *
     * @throws NumberFormatException when str is blank or does not conform
     *      to a properly formated value of the indicated type.
     *
     ***********************************************************************
     */
    public static GenericDataValue parseValue(
        String str, GenericDataValueTypeEnum valType)
        throws NullPointerException, NumberFormatException
    {
        return parseValue(str, valType, null);
    } /* parseValue */

    /**
     * Obtains the {@link GenericDataValue} whose type is identified by the
     * given valType with potential transform to enum.
     *
     * <p><b>Notes:</b></p>
     * <ul>
     *   <li>
     *     When null is supplied for {@code enumValues}, an "enum
     *     type" parameter will silently be converted into a "string
     *     type".
     *   </li>
     *   <li>
     *     When {@code enumValues} is supplied, a
     *     {@link NumberFormatException} will be thrown if {@code str} does
     *     not match the "representation" of any of those values.
     *   </li>
     *   <li>
     *     See {@link GenericDataValueEnum} for details regarding the
     *     "representation" string of an enum.
     *   </li>
     * </ul>
     *
     * @param <T> Type of {@link Enum} values being supplied when not null.
     *
     * @param str String to parse/decode.
     * @param valType {@link GenericDataValueTypeEnum} instance indicating
     *      the "type" of value to parse.
     *
     * @param enumValues Array of enumeration values to search when type
     *      identifier is enum.  Passing null will cause enum to be returned
     *      as STRING.
     *
     * @return {@link GenericDataValue} of proper type.
     *
     * @throws NullPointerException when str, or valType, is null.
     *
     * @throws NumberFormatException when str is blank or does not conform
     *      to a properly formated value of the indicated type.
     *
     ***********************************************************************
     */
    public static <T extends Enum<?>>
        GenericDataValue parseValue(
            String str, GenericDataValueTypeEnum valType, T[] enumValues)
        throws NullPointerException, NumberFormatException
    {
        GenericDataValue result = null;
        /*
        System.out.println(
            "  GDV.pV(" + str
            + ", " + valType.toString()
            + ", "
            + ((null == enumValues)
               ? "enums=null"
               : "enums[" + Integer.toString(enumValues.length) + "]")
            + ")");
        //*/
        switch(valType)
        {
        case null:
            throw new NullPointerException(
                "GenericDataValue.parseTypeEncodedValue() was passed null");
        case GenericDataValueTypeEnum.BOOLEAN:
            result = new GenericDataValueBool(parseBoolVal(str));
            break;
        case GenericDataValueTypeEnum.DOUBLE:
            result = new GenericDataValueDbl(Double.valueOf(str));
            break;
        case GenericDataValueTypeEnum.INTEGER:
            result = new GenericDataValueInt(Integer.valueOf(str));
            break;
        case GenericDataValueTypeEnum.ENUM_STRING:
        case GenericDataValueTypeEnum.STRING:
            result =
                parseStringVal(
                    str,
                    (GenericDataValueTypeEnum.ENUM_STRING == valType)
                    ? enumValues : null);
            break;
        default:
            throw new RuntimeException(
                "GenericDataValue.parseTypeEncodedValue() does not support"
                + " value type " + valType.name());
        }
        return result;
    } /* parseValue */

    /**
     * Parses a string to obtain the indicated boolean value.
     *
     * This method exists to be a bit more strick than the Boolean.valueOf()
     * implementation in that the string must exactly match either "true" or
     * "false" rather than just comparing to "true".  Furthermore, the
     * comparison is done ignoring case.
     *
     * @param str String to parse
     * @return boolean value represented by the string.
     *
     * @throws NullPointerException when str is null.
     *
     * @throws NumberFormatException when str is blank or does not match
     *      an acceptable boolean value name.
     *
     ***********************************************************************
     */
    protected static boolean parseBoolVal(String str)
    {
        boolean result = false;

        if (str.equalsIgnoreCase("true"))
        {
            result = true;
        }
        else if (str.equalsIgnoreCase("false"))
        {
            result = false;
        }
        else
        {
            throw new NumberFormatException(
                "String '" + str + "' does not represent a boolean value.");
        }
        return result;
    } /* parseBoolVal */

    /**
     * Parses a string to obtain the indicated value.
     *
     * This method exists in order to preserve enclosing quotes when they
     * exist in the given string.
     *
     * @param <T> Type of {@link Enum} contained in {@code enumValues}
     *
     * @param str String to parse
     *
     * @param enumValues Array of enumeration values to search when type is
     *      actually enum.
     *
     * @return {@link GenericDataValue} of either type STRING or ENUM_STRING
     *
     * @throws NullPointerException when str is null.
     *
     * @throws NumberFormatException when str is empty or does not conform
     *      to a properly formated value of the indicated type.
     *
     ***********************************************************************
     */
    protected static <T extends Enum<?>>
        GenericDataValue parseStringVal(String str, T[] enumValues)
        throws NumberFormatException, NullPointerException
    {
        if (null == str)
        {
            throw new NullPointerException(
                "GenericDataValue.parseStringVal() was passed null");
        }
        else if (str.isEmpty())
        {
            throw new NumberFormatException(
                "GenericDataValue.parseStringVal() empty string invalid");
        }
        char qChar = GenericDataValueString.DEFAULT_QUOTE_CHAR;
        String valStr = str; // default value

        if (2 < str.length())
        {
            // possibly quoted string
            int last = str.length() - 1;
            char chFirst = str.charAt(0);
            char chLast = str.charAt(last);

            if (!Character.isLetterOrDigit(chFirst))
            {
                // Allowable quote char
                if (chFirst == chLast)
                {
                    // assume quoted string
                    qChar = chFirst;
                    valStr = str.substring(1, last);
                }
            }
        }
        GenericDataValue result = null;
        /*
        System.out.println(
            "  GDV.psv(" + str + ", "
            + ((null == enumValues)
               ? "enums=null"
               : "enums[" + Integer.toString(enumValues.length) + "]")
            + ")");
        //*/
        if (null != enumValues)
        {
            result =
                GenericDataValueEnum.createFromStr(valStr, enumValues, qChar);
        }
        else
        {
            result = new GenericDataValueString(valStr, qChar);
        }
        //*/
        return result;

    } /* parseStringVal */
}
