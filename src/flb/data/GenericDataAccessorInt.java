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

import java.util.Collection;
import java.util.function.Function;
import java.util.List;

/**
 * Generic data access object for {@link GenericDataValueInt} instances
 * that performs automatic value transformations to/from {@link Integer}.
 *
 ***************************************************************************
 */
public class GenericDataAccessorInt extends GenericDataAccessor
{
    private static final Function<Integer, GenericDataValue> mIntToValFunc =
        (t) -> new GenericDataValueInt(t);
    private final Function<GenericDataValue, Integer> mValToIntFunc;
    private final boolean mBeStrict;

    /**
     * Single-value constructor for class GenericDataAccessorInt using
     * enum key.
     *
     * @param key {@link StringRepresentedEnum} whose representation
     *      string should be used as the data key.
     *
     * @param beStrict Set true to use "strict" data value conversion,
     *      false otherwise.
     *
     * @see GenericDataValueInt#getInt for details regarding the concept of
     *      "strict" data value conversion.
     *
     ***********************************************************************
     */
    public GenericDataAccessorInt(StringRepresentedEnum key, boolean beStrict)
    {
        this(key.getRepresentationString(), beStrict);
    } /* GenericDataAccessorInt */

    /**
     * Constructor for class GenericDataAccessorInt using enum key that
     * potentially supports only a list value.
     *
     * @param key {@link StringRepresentedEnum} whose representation
     *      string should be used as the data key.
     *
     * @param beStrict Set true to use "strict" data value conversion,
     *      false otherwise.
     *
     * @param isList Set true for value that is a list, false for single
     *      value.
     *
     * @see GenericDataValue for details regarding the concept of
     *      "strict" data value conversion.
     *
     ***********************************************************************
     */
    public GenericDataAccessorInt(
        StringRepresentedEnum key, boolean beStrict, boolean isList)
    {
        this(key.getRepresentationString(), beStrict, isList);
    } /* GenericDataAccessorInt */

    /**
     * Constructor for class GenericDataAccessorInt creates an accessor that
     * supports only a single value.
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
    public GenericDataAccessorInt(String keyStr, boolean beStrict)
    {
        this(keyStr, beStrict, false);

    } /* GenericDataAccessorInt */

    /**
     * Constructor for class GenericDataAccessorInt creates an accessor that
     * potentially supports only a list value.
     *
     * @param keyStr String to use as key for accessing data value.
     *
     * @param beStrict Set true to use "strict" data value conversion,
     *      false otherwise.
     *
     * @param isList Set true for value that is a list, false for single
     *      value.
     *
     * @see GenericDataValue for details regarding the concept of
     *      "strict" data value conversion.
     *
     ***********************************************************************
     */
    public GenericDataAccessorInt(
        String keyStr, boolean beStrict, boolean isList)
    {
        super(keyStr, isList);
        mBeStrict = beStrict;
        mValToIntFunc = (t) -> t.getInt(mBeStrict);

    } /* GenericDataAccessorInt */

    /**
     * Gets the {@link List} of {@link GenericDataValue} instances stored in
     * the given container and returns a {@link List} containing the result
     * the {@link GenericDataValue#getInt} method called for each.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return The {@link List} of integers that the values stored in the
     *      given container successfully convert to.
     *
     * @throws RuntimeException When a stored value fails the conversion.
     *
     * @throws NullPointerException When container does not have a value
     *      associated with this access key.  Use {@link isValueSet} to
     *      prevent this.
     *
     ***********************************************************************
     */
    public List<Integer> getIntList(GenericDataContainer container)
    {
        return GenericDataAccessor.convertFromGenericList(
            getList(container), mValToIntFunc);
    } /* getIntList */

    /**
     * Sets the {@link List} of integer values stored in the given container
     * using {@link GenericDataAccessor#setList}.
     *
     * @param theList {@link Collection} of Integer values to set as the
     *      list value.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     ***********************************************************************
     */
    public void setIntList(
        Collection<Integer> theList, GenericDataContainer container)
    {
        setList(
            GenericDataAccessor.convertToGenericList(theList, mIntToValFunc),
            container);
    } /* setIntList */

    /**
     * Gets the {@link GenericDataValue} stored in the given container
     * and returns the result of its {@link GenericDataValue#getInt} method.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return The integer that the value stored in the given container
     *      successfully converts to.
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
    public int getIntValue(GenericDataContainer container)
        throws RuntimeException, NullPointerException
    {
        return getGenericValue(container).getInt(mBeStrict);
    } /* getIntValue */

    /**
     * Sets the integer value stored in the given container using
     * {@link GenericDataAccessor#setValue}.
     *
     * @param intVal Integer value to set.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     ***********************************************************************
     */
    public void setIntValue(
        int intVal, GenericDataContainer container)
    {
        this.setValue(new GenericDataValueInt(intVal), container);
    } /* setIntValue */
}
