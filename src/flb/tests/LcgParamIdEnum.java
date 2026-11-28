/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260917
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
package flb.tests;

/**
 * Enumeration of parameters needed to instantiate various types of
 *
 * {@link flb.seq.LinearCongruentialGen} (LCG) instances.
 *
 * This enumeration allows for manipulating parameter values in an abstract
 * manner.
 *
 ***************************************************************************
 */
public enum LcgParamIdEnum
{
    /** Parameter {@code P1}; the multiplier. */
    P1,
    /** Parameter {@code P2}; the increment. */
    P2,
    /** The "range" for computed values. */
    Range,
    /** The initial seed for the generator. */
    X0(false),
    /** The offset to apply to generated values. */
    Offset(false),
    /**
     * The "minimum distance" parameter for a
     * {@link flb.seq.LinCongGenMinDist} generator.
     */
    MinDist(LcgTypeEnum.MinDist),
    /**
     * The "minimum distance" parameter for a
     * {@link flb.seq.LinCongGenSubRanged} generator.
     */
    SubRange(LcgTypeEnum.SubRanged)
    ;

    private final boolean mIsRequired;
    private final LcgTypeEnum mChildType;

    /**
     * Default constructor for class LcgParamIdEnum assumes parameter is
     * required for all types.
     *
     ***********************************************************************
     */
    LcgParamIdEnum()
    {
        this(true);
    } /* LcgParamIdEnum */

    /**
     * Simple constructor for class LcgParamIdEnum assumes parameter is
     * needed for all types, but not necesarily required.
     *
     * @param isRequired Set true when no constructor exists to provide a
     *      default value for this parameter.
     *
     ***********************************************************************
     */
    LcgParamIdEnum(boolean isRequired)
    {
        this(null, isRequired);
    } /* LcgParamIdEnum */

    /**
     * Constructor for class LcgParamIdEnum parameter needed only for
     * a specific child-type.
     *
     * <p><b>Note</b> that parameter is considered required when this constructor
     * is used.</p>
     *
     * @param lcgChildType {@link LcgTypeEnum} identifying LCG child type
     *      that this parameter is required for.
     *
     ***********************************************************************
     */
    LcgParamIdEnum(LcgTypeEnum lcgChildType)
    {
        this(lcgChildType, true);
    } /* LcgParamIdEnum */

    /**
     * Full parameter constructor for class LcgParamIdEnum allowing control
     * over "child type" and "is required" properties.
     *
     * @param lcgChildType {@link LcgTypeEnum} identifying LCG child type
     *      that this parameter is required for.
     *
     * @param isRequired Set true when no constructor exists to provide a
     *      default value for this parameter.
     *
     ***********************************************************************
     */
    LcgParamIdEnum(LcgTypeEnum lcgChildType, boolean isRequired)
    {
        mChildType = lcgChildType;
        mIsRequired = isRequired;
    } /* LcgParamIdEnum */

    /**
     * Gets a string containing the default value for this parameter.
     *
     * <p><b>Note</b> that this will return an empty string for required
     * parameters.  Therefore, this cannot be relied upon to return a valid
     * value unless parameter is not required.</p>
     *
     * @return {@link String} containing the default value for this
     *      parameter.
     *
     ***********************************************************************
     */
    public String getDefaultValueString()
    {
        String result = "";
        if (!mIsRequired)
        {
            result = "0";
        }
        return result;
    } /* getDefaultValueString */

    /**
     * Determines if this parameter is needed for instantiating a given
     * "LCG type".
     *
     * <p><b>Note</b> that this will return true even if
     *
     * {@link isRequiredParam} returns false so both must be checked when the
     * difference matters.
     *
     * @param lcgType {@link LcgTypeEnum} to check this parameter for.
     *
     * @return True if this parameter is needed for the given LDC type.
     *
     ***********************************************************************
     */
    public boolean isNeededFor(LcgTypeEnum lcgType)
    {
        return ((null == mChildType) || (mChildType == lcgType));
    } /* isNeededFor */

    /**
     * Determines if this parameter is required or the implementation has a
     * constructor that will supply a default value.
     *
     * @return True if this parameter is required; false when the
     *      implementation has a constructor that will supply a default value.
     *
     ***********************************************************************
     */
    public boolean isRequiredParam()
    {
        return mIsRequired;
    } /* isRequiredParam */

    /**
     * Determines if a given integer value is a valid value for this
     * parameter.
     *
     * <p>
     *
     * <b>Note</b> that this is simply shortcut for
     *
     * {@code (null!=getInvalidReason(val)} so it is a waste of time
     * whenever the "reason" is also needed.
     *
     * </p>
     *
     * @see getInvalidReason
     *
     * @param val Value to check.
     *
     * @return True if the {@code val} is a valid value for this parameter;
     *      false otherwise.
     *
     ***********************************************************************
     */
    public boolean isValidValue(int val)
    {
        return (null != getInvalidReason(val));
    } /* isValidValue */

    /**
     * Determines if a given integer value is a valid value for this
     * parameter and returns the reason for not valid when that is the case.
     *
     * <p><b><u>Notes</u>:</b></p>
     * <ul>
     *   <li>
     *     The returned strings are a complete sentence generally beginning
     *     with "Value must be" and ending with a period.  They do not
     *     mention the parameter, or the supplied {@code val}.  Therefore,
     *     when multiple parameters are being checked, a non-null result
     *     should be transformed before being shown to the user.  Such
     *     transformation might look something like:<br/>
     *
     *     <pre>{@code   (paramId.toString() + " is invalid: " + reason})</pre>
     *   </li>
     *   <li>
     *     Although {@code P1} should be a prime number, this considers
     *     non-prime numbers as valid because the generator will accept
     *     them.  However, even values are not accepted for either
     *
     *     {@code P1} or {@code P2} because they are guaranteed to not
     *     function properly.
     *   </li>
     * </ul>
     *
     * @param val Value to check.
     *
     * @return {@link String} containing reason {@code val} is not a valid
     *      value for this parameter; null when it is a valid value.
     *
     ***********************************************************************
     */
    public String getInvalidReason(int val)
    {
        String result = null;

        switch (this)
        {
        case P1:
        case P2:
            if (0 == (val & 1))
            {
                result = "Value must be odd.";
            }
            else if (3 >= val)
            {
                result = "Value must be greater than 3.";
            }
            break;
        case Range:
        case SubRange:
            if (0 >= val)
            {
                result = "Value must be greater than 0.";
            }
            break;
        case X0:
            if (0 > val)
            {
                result = "Value must not be negative.";
            }
            break;
        case Offset:
            break; // anything is allowed
        case MinDist:
            if (1 >= val)
            {
                result = "Value must be greater than 1.";
            }
            break;
        default:
            result = "Validity is not defined.";
            break;
        }
        return result;
    } /* getInvalidReason */
}
