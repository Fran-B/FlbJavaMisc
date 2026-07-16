/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20251215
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

import java.util.Objects;
import java.util.function.Predicate;

import flb.util.ArraysExt;

/**
 * Enum-string implementation for {@link GenericDataValue}.
 *
 * Extension of {@link GenericDataValueString} that actually contains an
 * {@link Enum} or a {@link StringRepresentedEnum} member value.
 *
 * The "representation string" stored in this value is the
 * {@code getRepStr()} result when the enum is a
 *
 * {@link StringRepresentedEnum} or the {@code toString()} result when it is
 * not. Thus is it possible to control the string that is actually used to
 * represent the enum value.
 *
 * @param <T> Enumerated data value type that may, or may not, implement the
 *      {@link StringRepresentedEnum} interface.
 *
 ***************************************************************************
 */
public class GenericDataValueEnum<T extends Enum<?>>
    extends GenericDataValueString
{
    private T mEnumVal;

    /**
     * Constructor for class GenericDataValueEnum using default quote-char.
     *
     * @param enumVal Enumeration member to use as the value.
     *
     * @throws NullPointerException When enumVal is null.
     *
     ***********************************************************************
     */
    public GenericDataValueEnum(T enumVal)
        throws NullPointerException
    {
        this(enumVal, DEFAULT_QUOTE_CHAR);

    } /* GenericDataValueEnum */

    /**
     * Constructor for class GenericDataValueEnum using custom quote-char.
     *
     * @param enumVal Enumeration member to use as the value.
     * @param quoteChar Character to use when quoting the string-value.
     *
     * @throws NullPointerException When enumVal is null.
     *
     ***********************************************************************
     */
    public GenericDataValueEnum(T enumVal, char quoteChar)
    {
        this(getRepStr(enumVal), enumVal, quoteChar);

    } /* GenericDataValueEnum */

    private GenericDataValueEnum(String valStr, T enumVal, char quoteChar)
    {
        super(valStr, quoteChar, GenericDataValueTypeEnum.ENUM_STRING);
        mEnumVal = enumVal;
    } /* GenericDataValueEnum */

    /**
     * Obtains the value of this instance as an enumeration member.
     *
     * @return The value of this instance as an enumeration member.
     *
     ***********************************************************************
     */
    public T getEnumValue()
    {
        return mEnumVal;
    } /* getEnumClass */

    /**
     * Obtains the enumeration class of the value of this instance.
     *
     * @return The value of this instance as an enumeration member.
     *
     ***********************************************************************
     */
    public Class<?> getEnumClass()
    {
        return mEnumVal.getClass();
    } /* getEnumClass */

    /**
     * Creates a {@link GenericDataValueEnum} for a given string
     * found in an array of enum values with default quote character.
     *
     * The case of the string value must exactly match the representation
     * string of one of the given enumeration members.
     *
     * <br/>
     * Calls {@link createFromStr(String, Enum[], char)}
     * passing {@link #DEFAULT_QUOTE_CHAR}
     *
     * @param <T> Type of {@link Enum} passed in {@code enumValues}.
     *
     * @param repStr String to match with one of the {@code enumValues}.
     * @param enumValues Array of enumeration values to search.
     *
     * @return {@link GenericDataValueEnum} for the given representation
     *      string found in the {@code enumValues}.
     *
     * @throws IllegalArgumentException When {@code repStr} is not found as
     *      a representation string among the {@code enumValues}.
     *
     * @throws NullPointerException When either {@code repStr} or
     *      {@code enumValues} is null.
     *
     ***********************************************************************
     */
    public static <T extends Enum<?>>
        GenericDataValueEnum<T> createFromStr(String repStr, T[] enumValues)
        throws IllegalArgumentException, NullPointerException
    {
        return createFromStr(repStr, enumValues, DEFAULT_QUOTE_CHAR);
    } /* createFromStr */

    /**
     * Creates a {@link GenericDataValueEnum} for a given string
     * found in an array of enum values with default quote character
     * and case-match control.
     *
     * The case of the string value in the returned instance will exactly
     * match the enumeration member's representation string even when
     * ignoreCase is set true.
     *
     * <br/>
     * Calls {@link createFromStr(String, Enum[], boolean, char)}
     * passing {@link #DEFAULT_QUOTE_CHAR}
     *
     * @param <T> Type of {@link Enum} passed in {@code enumValues}.
     *
     * @param repStr String to match with one of the {@code enumValues}.
     * @param enumValues Array of enumeration values to search.
     *
     * @param ignoreCase Set true to search ignoring the case of
     *      {@code repStr}, false to require exact match.
     *
     * @return {@link GenericDataValueEnum} for the given representation
     *      string found in the {@code enumValues}.
     *
     * @throws IllegalArgumentException When {@code repStr} is not found as
     *      a representation string among the {@code enumValues}.
     *
     * @throws NullPointerException When either {@code repStr} or
     *      {@code enumValues} is null.
     *
     ***********************************************************************
     */
    public static <T extends Enum<?>>
        GenericDataValueEnum<T> createFromStr(
            String repStr, T[] enumValues, boolean ignoreCase)
        throws IllegalArgumentException, NullPointerException
    {
        return createFromStr(repStr, enumValues, ignoreCase, DEFAULT_QUOTE_CHAR);
    } /* createFromStr */

    /**
     * Creates a {@link GenericDataValueEnum} for a given string
     * found in an array of enum values with a given quote character
     * and case-match control.
     *
     * The case of the string value in the returned instance will exactly
     * match the enumeration member's representation string even when
     * ignoreCase is set true.
     *
     * <br/>
     * Calls {@link createInstance(String, Enum[], boolean, boolean, char)}
     * passing 'true' for repair-case.
     *
     * @param <T> Type of {@link Enum} passed in {@code enumValues}.
     *
     * @param repStr String to match with one of the {@code enumValues}.
     * @param enumValues Array of enumeration values to search.
     *
     * @param ignoreCase Set true to search ignoring the case of
     *      {@code repStr}, false to require exact match.
     *
     * @param quoteChar Character to use when quoting the string-value.
     *
     * @return {@link GenericDataValueEnum} for the given representation
     *      string found in the {@code enumValues}.
     *
     * @throws IllegalArgumentException When {@code repStr} is not found as
     *      a representation string among the {@code enumValues}.
     *
     * @throws NullPointerException When either {@code repStr} or
     *      {@code enumValues} is null.
     *
     ***********************************************************************
     */
    public static <T extends Enum<?>>
        GenericDataValueEnum<T> createFromStr(
            String repStr, T[] enumValues, boolean ignoreCase, char quoteChar)
        throws IllegalArgumentException, NullPointerException
    {
        return createInstance(repStr, enumValues, ignoreCase, true, quoteChar);
    } /* createFromStr */

    /**
     * Creates a {@link GenericDataValueEnum} for a given string
     * found in an array of enum values with a given quote character.
     *
     * The case of the string value must exactly match the representation
     * string of one of the given enumeration members.
     *
     * <br/>
     * Calls {@link createFromStr(String, Enum[], boolean, char)}
     * passing "false" for ignoreCase.
     *
     * @param <T> Type of {@link Enum} passed in {@code enumValues}.
     *
     * @param repStr String to match with one of the {@code enumValues}.
     * @param enumValues Array of enumeration values to search.
     * @param quoteChar Character to use when quoting the string-value.
     *
     * @return {@link GenericDataValueEnum} for the given representation
     *      string found in the {@code enumValues}.
     *
     * @throws IllegalArgumentException When {@code repStr} is not found as
     *      a representation string among the {@code enumValues}.
     *
     * @throws NullPointerException When either {@code repStr} or
     *      {@code enumValues} is null.
     *
     ***********************************************************************
     */
    public static <T extends Enum<?>>
        GenericDataValueEnum<T> createFromStr(
            String repStr, T[] enumValues, char quoteChar)
        throws IllegalArgumentException, NullPointerException
    {
        return createFromStr(repStr, enumValues, false, quoteChar);
    } /* createFromStr */

    /**
     * Creates a {@link GenericDataValueEnum} from a given
     * {@link GenericDataValueString} using a list of enum values with
     * case-matching and repair control.
     *
     * <br/>
     * This calls {@link #createInstance}
     * with the string and quote char from the given string-value.
     *
     * @param <T> Type of {@link Enum} passed in {@code enumValues}.
     *
     * @param repVal {@link GenericDataValueString} to convert into one of
     *      the {@code enumValues}.
     *
     * @param enumValues Array of enumeration values to search.
     * @param ignoreCase Set true to search ignoring the case of
     *      {@code repVal}.
     *
     * @param repairCase Set true to have the "string value" stored using
     *      the same case as the enum representation, false to store the
     *      given {@code repStr}.
     *
     * @return {@link GenericDataValueEnum} for the given string found
     *      in the {@code enumValues}.
     *
     * @throws IllegalArgumentException When string is not found as a
     *      representation string among the {@code enumValues}.
     *
     * @throws NullPointerException When either {@code repVal} or
     *      {@code enumValues} is null.
     *
     ***********************************************************************
     */
    public static <T extends Enum<?>> GenericDataValueEnum<T> createFromVal(
            GenericDataValueString repVal,
            T[] enumValues,
            boolean ignoreCase,
            boolean repairCase)
        throws IllegalArgumentException, NullPointerException
    {
        return createInstance(
            repVal.mVal, enumValues,
            ignoreCase, repairCase,
            repVal.mQuoteChar);
    } /* createFromVal */

    /**
     * Creates a {@link GenericDataValueEnum} from a given string and quote
     * char, using an array of enum values with control over case-matching
     * and repair.
     *
     * @param <T> Type of {@link Enum} passed in {@code enumValues}.
     *
     * @param repStr String to convert match with one of the {@code enumValues}
     * @param enumValues Array of enumeration values to search.
     * @param ignoreCase Set true to search ignoring the case of
     *      {@code repVal}.
     *
     * @param repairCase Set true to have the "string value" stored using
     *      the same case as the enum representation, false to store the
     *      given {@code repStr}.
     *
     * @param quoteChar Character to use when quoting the string-value.
     *
     * @return {@link GenericDataValueEnum} for the given representation
     *      string found in the {@code enumValues}.
     *
     * @throws IllegalArgumentException When {@code repStr} is not found as
     *      a representation string among the {@code enumValues}.
     *
     * @throws NullPointerException When either {@code repStr} or
     *      {@code enumValues} is null.
     *
     ***********************************************************************
     */
    public static <T extends Enum<?>>
        GenericDataValueEnum<T> createInstance(
            String repStr, T[] enumValues,
            boolean ignoreCase, boolean repairCase, char quoteChar)
        throws IllegalArgumentException, NullPointerException
    {
        Objects.requireNonNull(repStr, "'repStr' must not be null.");
        Objects.requireNonNull(enumValues, "'enumValues' must not be null.");

        @SuppressWarnings("unchecked")
        T enumMember =
            (enumValues instanceof StringRepresentedEnum[] a)
            ? (T)(lookupRepEnumValue(repStr, a, ignoreCase))
            : lookupStdEnumValue(repStr, enumValues, ignoreCase)
            ;
        if (null == enumMember)
        {
            throw new IllegalArgumentException(
                "'" + repStr + "' is not a representation string of a "
                + enumValues[0].getClass().toString() + " member");
        }
        String valStr = repairCase ? getRepStr(enumMember) : repStr;

        return new GenericDataValueEnum<>(valStr, enumMember, quoteChar);
    } /* createInstance */

    /**
     * Obtains the "string representation" for a given enum value.
     *
     * When the enum implements the {@link StringRepresentedEnum} interface,
     * its {@link StringRepresentedEnum#getRepresentationString()
     * getRepresentationString()}
     *
     * result is used as the value.  Otherwise, the {@link Enum#toString}
     * result is used.
     *
     * @param enumVal {@link Enum} whose "string representation" is desired.
     *
     * @return String containing representation of the given {@code enumVal}.
     *
     ***********************************************************************
     */
    public static String getRepStr(Enum enumVal)
        throws NullPointerException
    {
        Objects.requireNonNull(enumVal, "'enumVal' must not be null.");
        String result =
            (enumVal instanceof StringRepresentedEnum s)
            ? s.getRepresentationString()
            : enumVal.toString();
        return result;
    } /* getRepStr */

    /**
     * Method to look-up an enum value, using its
     * {@link StringRepresentedEnum#getRepresentationString}
     * representation.
     *
     * @param repStr {@link String} representing the enum to look up.
     *
     * @param enumValues {@link StringRepresentedEnum} values to search.
     *
     * @param ignoreCase Set true to "ignore case" when comparing
     *      {@code repStr} to {@code enumValues} members.
     *
     * @return Instance of first match between {@code repStr} and a member
     *      of {@code enumValues}.
     *
     ***********************************************************************
     */
    public static StringRepresentedEnum lookupRepEnumValue(
            String repStr,
            StringRepresentedEnum[] enumValues,
            boolean ignoreCase)
    {
        return (ignoreCase
                ? StringRepresentedEnum.lookupEnumValueIgnoreCase(
                    repStr, enumValues)
                : StringRepresentedEnum.lookupEnumValue(
                    repStr, enumValues)
                );
    } /* lookupRepEnumValue */

    /**
     * Method to look-up an enum value, using its {@code toString()}
     * representation.
     *
     * @param <T> Type of {@link Enum} passed in {@code enumValues}.
     *
     * @param repStr {@link String} representing the enum to look up.
     *
     * @param enumValues {@link Enum} values to search.
     *
     * @param ignoreCase Set true to "ignore case" when comparing
     *      {@code repStr} to {@code enumValues} members.
     *
     * @return Instance of first match between {@code repStr} and a member
     *      of {@code enumValues}.
     *
     ***********************************************************************
     */
    public static <T extends Enum<?>> T lookupStdEnumValue(
        String repStr, T[] enumValues, boolean ignoreCase)
    {
        Predicate<T> p =
            (ignoreCase
             ? (t)->repStr.equalsIgnoreCase(t.toString())
             : (t)->repStr.equals(t.toString()));
        return ArraysExt.firstMatch(p, enumValues);
    } /* lookupStdEnumValue */
}
