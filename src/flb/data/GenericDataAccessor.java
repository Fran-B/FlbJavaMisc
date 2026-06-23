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

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Function;
import java.util.List;

/**
 * Generic data access object for a kind (list or single-value) of
 * {@link GenericDataValue}.
 *
 * <p>
 *
 * This is a top-level class intended to be extended to provide specialized
 * methods for a specific "type" of data.  Specific child implementations
 * can then exist to provide access methods specific to their type while
 * allowing for more general management of accessors.
 *
 * </p>
 ***************************************************************************
 */
public class GenericDataAccessor
{
    /** Key-string for data being accessed */
    protected final String mKeyStr;
    /**
     * Property indicating that only a list, versus single value, should be
     * supported.
     */
    protected final boolean mIsList;

    /**
     * Base constructor for class GenericDataAccessor
     *
     * @param keyStr String to use as key for accessing data value.
     *
     * @param isList Set true for value that is a list, false for single
     *      value.
     *
     ***********************************************************************
     */
    public GenericDataAccessor(String keyStr, boolean isList)
    {
        GenericDataContainer.assertValidKey(keyStr);
        mKeyStr = keyStr;
        mIsList = isList;

    } /* GenericDataAccessor */

    /**
     * Enum-key constructor for class GenericDataAccessor
     *
     * @param key {@link StringRepresentedEnum} whose representation
     *      string should be used as the data key.
     *
     * @param isList Set true for value that is a list, false for single
     *      value.
     *
     ***********************************************************************
     */
    public GenericDataAccessor(StringRepresentedEnum key, boolean isList)
    {
        this(key.getRepresentationString(), isList);
    } /* GenericDataAccessor */

    /**
     * Determines if this accessor key has a value stored in a given
     * container.  This will return false when this accessor expects a
     * single value but there is a list in the container.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      checked.
     *
     * @return True if the correct kind of value is stored in the given
     *      container.
     *
     ***********************************************************************
     */
    public boolean isValueSet(GenericDataContainer container)
    {
        return mIsList
            ? container.hasList(mKeyStr) : container.hasSingleValue(mKeyStr);
    } /* isValueSet */

    /**
     * Obtains the single value, associated with this accessor key, stored
     * in a given container.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return {@link GenericDataValue} from the given container associated
     *      with accessor key; null when there is none.
     *
     * @throws RuntimeException When this accessor expects a list, or the
     *      container contains a list.
     *
     ***********************************************************************
     */
    public GenericDataValue getGenericValue(GenericDataContainer container)
        throws RuntimeException
    {
        if (mIsList)
        {
            throw new RuntimeException(
                "List accessor cannot get single value.");
        }
        return container.getSingleValue(mKeyStr);
    } /* getGenericValue */

    /**
     * Obtains the list of values, associated with this accessor key, stored
     * in a given container.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return {@link List} of {@link GenericDataValue} instances from the
     *      given container associated with accessor key; null when there is
     *      none.
     *
     * @throws RuntimeException When this accessor expects a single-value.
     *
     ***********************************************************************
     */
    public List<GenericDataValue> getList(GenericDataContainer container)
        throws RuntimeException
    {
        if (!mIsList)
        {
            throw new RuntimeException("Value accessor cannot get list.");
        }
        return container.getList(mKeyStr);
    } /* getList */

    /**
     * Removes all values associated with this accessor key from the given
     * container.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     ***********************************************************************
     */
    public void removeFrom(GenericDataContainer container)
    {
        container.removeValues(mKeyStr);
    } /* removeFrom */

    /**
     * Sets the given list of values as that associated with this
     * accessor key in the given container.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @param theList {@link List} of {@link GenericDataValue}
     *      instances to associate with this accessor key, in the
     *      given container.
     *
     * @throws RuntimeException When this accessor expects a single-value.
     *
     ***********************************************************************
     */
    public void setList(
        List<GenericDataValue> theList, GenericDataContainer container)
    {
        if (!mIsList)
        {
            throw new RuntimeException("Value accessor cannot set list.");
        }
        container.setList(mKeyStr, theList);
    } /* setList */

    /**
     * Sets the given value as that associated with this accessor key
     * in the given container.
     *
     * <br/><b>Note</b> that unlike other generic accessors, this does not
     * throw an exception when the value is expected to be a list.  That is
     * because the generic container will support it a a list containing a
     * single element.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @param val {@link GenericDataValue} instance to associate with
     *      this accessor key, in the given container.
     *
     ***********************************************************************
     */
    public void setValue(GenericDataValue val, GenericDataContainer container)
    {
        container.setValue(mKeyStr, val);
    } /* setList */

    /**
     * Converts a {@link Collection} (list) of {@link GenericDataValue}
     * instances into a {@link List} of another object type.
     *
     * @param theList {@link Collection} of {@link GenericDataValue} instances
     *      to convert into a list of desired type instances.
     *
     * @param convFunc {@link Function} to use for converting a
     *      {@link GenericDataValue} instance into an instance of the desired
     *      object type.
     *
     * @param <T> Type of object to convert values into.
     *
     * @return {@link List} of instances converted from {@code theList}.
     *
     ***********************************************************************
     */
    public static <T> List<T> convertFromGenericList(
        Collection<GenericDataValue> theList,
        Function<GenericDataValue, T> convFunc)
    {
        ArrayList<T> result = null;

        if (null != theList)
        {
            result = new ArrayList<>(theList.size());
            for (GenericDataValue thisVal : theList)
            {
                result.add(convFunc.apply(thisVal));
            }
        }
        return result;
    } /* convertFromGeneric */

    /**
     * Converts a {@link Collection} (list) of object instances into a
     * {@link List} of {@link GenericDataValue} instances.
     *
     * @param theList {@link Collection} of object instances to convert into
     *      a list of {@link GenericDataValue} instances.
     *
     * @param convFunc {@link Function} to use for converting an object
     *      instance into a {@link GenericDataValue} instance.
     *
     * @param <T> Type of object to convert values from.
     *
     * @return {@link List} of {@link GenericDataValue} instances converted
     *      from {@code theList}.
     *
     ***********************************************************************
     */
    public static <T> List<GenericDataValue> convertToGenericList(
        Collection<T> theList, Function<T, GenericDataValue> convFunc)
    {
        ArrayList<GenericDataValue> result = null;

        if (null != theList)
        {
            result = new ArrayList<>(theList.size());
            for (T thisVal : theList)
            {
                result.add(convFunc.apply(thisVal));
            }
        }
        return result;
    } /* convertToGenericList */
}
