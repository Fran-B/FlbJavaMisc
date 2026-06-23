/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251221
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
 * Generic data access object for a single {@link GenericDataValueEnum}.
 *
 * This does not support a list because it is possible for a list to
 * contain different types of generic values and there has yet to be a
 * need for such an enum accessor.  It is entirely possible for this
 * implementation to be expanded in order to support a list of values
 * from the same value set, but that has been left for the future.
 *
 * @param <T> Type of {@link Enum} value that this
 *      {@link GenericDataAccessor} returns.
 *
 ***************************************************************************
 */
public class GenericDataAccessorEnum
    <T extends Enum<?> & StringRepresentedEnum>
    extends GenericDataAccessor
{
    private final T[] mValues;
    private final Class<?> mGenDataValEnumClass;

    /**
     * Basic constructor for class GenericDataAccessorEnum
     *
     * @param keyStr String to use as key for accessing data value.
     *
     * @param values Array of {@link StringRepresentedEnum} values to
     *      search when converting values from string.
     *
     * @throws IllegalArgumentException When "values" array is null or empty.
     *
     ***********************************************************************
     */
    public GenericDataAccessorEnum(
        String keyStr, T[] values)
        throws IllegalArgumentException
    {
        super(keyStr, false);
        mValues = values;
        if (null == values)
        {
            throw new IllegalArgumentException(
                "Enum values array cannot be null.");
        }
        else if (0 == values.length)
        {
            throw new IllegalArgumentException(
                "Enum values array cannot be empty.");
        }
        mGenDataValEnumClass =
            new GenericDataValueEnum<>(values[0]).getClass();
    } /* GenericDataAccessorEnum */

    /**
     * Constructor for class GenericDataAccessorEnum using enum key.
     *
     * @param key {@link StringRepresentedEnum} whose representation
     *      string should be used as the data key.
     *
     * @param values Array of {@link StringRepresentedEnum} values to
     *      search when converting values from string.
     *
     * @throws IllegalArgumentException When "values" array is null or empty.
     *
     ***********************************************************************
     */
    public GenericDataAccessorEnum(
        StringRepresentedEnum key, T[] values)
        throws IllegalArgumentException
    {
        this(key.getRepresentationString(), values);
    } /* GenericDataAccessorEnum */

    /**
     * Gets the {@link GenericDataValueEnum} stored in the given container.
     *
     * This method will create a {@link GenericDataValueEnum} from a
     * {@link GenericDataValueString} stored in the given container if
     * necessary.  The created enum will have matching case. Another
     * method exists to request that the container be updated when is
     * contains a string rather than an enum.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return The {@link GenericDataValueEnum} stored in the given
     *      container or null when there is none.
     *
     * @throws RuntimeException When the container contains a list of
     *      values, or a single value that is neither string or enum.
     *
     ***********************************************************************
     */
    public GenericDataValueEnum<T> getDataValue(
        GenericDataContainer container)
    {
        return this.getDataValue(container, false);
    } /* getDataValue */

    /**
     * Gets the {@link GenericDataValueEnum} stored in the given container
     * and optionally updates the container when it contains only a string.
     *
     * This method will create a {@link GenericDataValueEnum} from a
     * {@link GenericDataValueString} stored in the given container if
     * necessary.
     * 
     * The created enum will have matching case. Container will be
     * obdated to contain the new enum value when the doUpdate
     * parameter is set true.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @param doUpdate Set true to have the container value updated when it
     *      only contains a string rather than an enum.
     *
     * @return The {@link GenericDataValueEnum} stored in the given
     *      container or null when there is none.
     *
     * @throws RuntimeException When the container contains a list of
     *      values, or a single value that is neither string or enum.
     *
     ***********************************************************************
     */
    @SuppressWarnings("unchecked")
    public GenericDataValueEnum<T> getDataValue(
        GenericDataContainer container, boolean doUpdate)
        throws RuntimeException
    {
        GenericDataValueEnum<T> result = null;
        GenericDataValue genVal = getGenericValue(container);
        boolean isEnum = false;
        
        if (null != genVal)
        {
            GenericDataValueTypeEnum valType = genVal.getType();

            switch (valType)
            {
            case GenericDataValueTypeEnum.ENUM_STRING:
                isEnum = true;
                // fall thru
            case GenericDataValueTypeEnum.STRING:
                GenericDataValueEnum<T> enumVal =
                    GenericDataValueEnum.createFromVal(
                        (GenericDataValueString)genVal, mValues, true, true);
                if (isEnum)
                {
                    // Correct enum type guaranteed by createFromVal()
                    result = (GenericDataValueEnum<T>)genVal;
                    //result = mGenDataValEnumClass.cast(genVal);
                }
                else
                {
                    result = enumVal;
                    if (doUpdate)
                    {
                        container.setValue(mKeyStr, result);
                    }
                }
                break;
            default:
                throw new RuntimeException(
                    "Value type '"
                    + valType.name()
                    + "' cannot be converted to enum.");
            }
        }
        return result;
    } /* getDataValue */

    /**
     * Gets the {@link StringRepresentedEnum} member from the value stored
     * in the given container without modifying the container content.
     *
     * <p>
     *
     * See {@link #getDataValue(GenericDataContainer, boolean)} for further
     *      details
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return The {@link GenericDataValueEnum} stored in the given
     *      container or null when there is none.
     *
     ***********************************************************************
     */
    public T getEnumValue(GenericDataContainer container)
    {
        return this.getEnumValue(container, false);
    } /* getEnumValue */

    /**
     * Gets the {@link StringRepresentedEnum} member from the value
     * stored in the given container and optionally updates the
     * container when it contains only a string.
     *
     * <p>
     *
     * See {@link #getDataValue(GenericDataContainer, boolean)} for
     *      further details
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @param doUpdate Set true to have the container value updated when it
     *      only contains a string rather than an enum.
     *
     * @return The {@link GenericDataValueEnum} stored in the given
     *      container or null when there is none.
     *
     ***********************************************************************
     */
    public T getEnumValue(
        GenericDataContainer container, boolean doUpdate)
    {
        T result = null;
        GenericDataValueEnum<T> genVal = getDataValue(container, doUpdate);

        if (null != genVal)
        {
            result = genVal.getEnumValue();
        }
        return result;
    } /* getEnumValue */

    /**
     * Sets the enum member value stored in the given container.
     *
     * @param enumVal Enum member to set as the new value.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     ***********************************************************************
     */
    public void setEnumValue(T enumVal, GenericDataContainer container)
    {
        this.setValue(new GenericDataValueEnum<T>(enumVal), container);
    } /* setEnumValue */
}
