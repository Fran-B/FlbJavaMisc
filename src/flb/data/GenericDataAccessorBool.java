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
 * Generic data access object for a single {@link GenericDataValueBool}
 *
 * This does not support a list because it is possible for a list to contain
 * different types of generic values and there has yet to be a need for such
 * a boolean accessor.  It is entirely possible for this implementation to
 * be expanded in order to support a list of bollean values, but that has
 * been left for the future.
 *
 ***************************************************************************
 */
public class GenericDataAccessorBool extends GenericDataAccessor
{
    private final boolean mBeStrict;

    /**
     * Basic constructor for class GenericDataAccessorBool
     *
     * @param keyStr String to use as key for accessing data value.
     *
     * @param beStrict Set true to use "strict" data value conversion,
     *      false otherwise.
     *
     * @see GenericDataValue for details regarding the concept of
     *      "strict" data value conversion.
     *
     ***********************************************************************
     */
    public GenericDataAccessorBool(String keyStr, boolean beStrict)
    {
        super(keyStr, false);
        mBeStrict = beStrict;

    } /* GenericDataAccessorBool */

    /**
     * Constructor for class GenericDataAccessorBool using enum key.
     *
     * @param key {@link StringRepresentedEnum} whose representation
     *      string should be used as the data key.
     *
     * @param beStrict Set true to use "strict" data value conversion,
     *      false otherwise.
     *
     * @see GenericDataValue for details regarding the concept of
     *      "strict" data value conversion.
     *
     ***********************************************************************
     */
    public GenericDataAccessorBool(StringRepresentedEnum key, boolean beStrict)
    {
        this(key.getRepresentationString(), beStrict);
    } /* GenericDataAccessorBool */

    /**
     * Gets the {@link GenericDataValue} stored in the given container
     * and returns the result of its {@link GenericDataValue#getBool} method.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return True if the value stored in the given container successfully
     *      converts to a boolean true, false if it converts to false.
     *
     * @throws RuntimeException When the container contains a list of
     *      values or the stored value fails the conversion.
     *
     * @throws NullPointerException When container does not have a value
     *      associated with this access key.  Use {@link isValueSet} to
     *      prevent this.
     *
     ***********************************************************************
     */
    public boolean isTrue(GenericDataContainer container)
        throws RuntimeException, NullPointerException
    {
        return getGenericValue(container).getBool(mBeStrict);
    } /* isTrue */

    /**
     * Gets the {@link GenericDataValue} stored in the given container
     * and returns the result of its {@link GenericDataValue#getBool} method,
     * or returns default value when one is not stored.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @param defaultVal Default value to return when the container does not
     *      have a value stored for the associated key.
     *
     * @return True if the value stored in the given container successfully
     *      converts to a boolean true, false if it converts to false.
     *
     * @throws RuntimeException When the container contains a list of
     *      values or the stored value fails the conversion.
     *
     ***********************************************************************
     */
    public boolean getBoolValue(
        GenericDataContainer container, boolean defaultVal)
        throws RuntimeException, NullPointerException
    {
        boolean result = defaultVal;

        if (isValueSet(container))
        {
            result = this.isTrue(container);
        }
        return result;
    } /* getBoolValue */

    /**
     * Sets the boolean value stored in the given container.
     *
     * @param newVal Boolean value to set.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     ***********************************************************************
     */
    public void setBoolValue(boolean newVal, GenericDataContainer container)
    {
        this.setValue(new GenericDataValueBool(newVal), container);
    } /* setBoolValue */
}
