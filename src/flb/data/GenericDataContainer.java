/**
 *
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
 *
 ***************************************************************************
 */
package flb.data;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

/**
 * Container for generic data items.
 *
 * This functions like a pair of maps, one for data values, or lists, and
 * one for sub-containers.  The implemented map-key is string, but objects
 * that implement the {@link StringRepresentedEnum} interface are also
 * supported using their "representation string" as the key.
 *
 * <p>
 *
 * There are a number of use-cases for "generic data".  Some include:
 * </p>
 * <ul>
 *   <li>Application configuration items</li>
 *   <li>Document or object properties</li>
 * </ul>
 * <p>
 *
 * Both property and configuration items are mostly simple values, but
 * configuration information may also need lists and/or structure.  The
 * implementation uses a key-value pairing for value access.
 *
 * </p><p>
 *
 * Since a simple value can also be represented by a list with a single
 * member, all items are stored as a list, and interface methods exist to
 * treat a value either way with minimal restrictions.
 *
 * </p><p>
 * 
 * Structure is handled by separate interfaces that simply map to another
 * {@link GenericDataContainer} instance.  This results in the possibility
 * that a given key string can be associated with both a value and a
 * sub-container without conflict.
 *
 * </p><p>
 *
 * The rules associated with this specialized container are:
 * </p>
 * <ul>
 *   <li>Value access key cannot be null or empty string.</li>
 *   <li>Values and/or list members cannot be null.</li>
 *   <li>
 *      A key associated with a list with multiple values is not a valid
 *      "single value".  However, a list is allowed to contain only one value.
 *   </li>
 * </ul>
 *
 * See {@link GenericDataValue} for further details.
 *
 ***************************************************************************
 */
public class GenericDataContainer
{
    private final TreeMap<String, List<GenericDataValue>> mDataMap =
        new TreeMap<>();
    private final TreeMap<String, GenericDataContainer> mContainerMap =
        new TreeMap<>();

    /**
     * Constructs an empty GenericDataContainer.
     *
     ***********************************************************************
     */
    public GenericDataContainer()
    {
        // nothing needed here.
    } /* GenericDataContainer */

    /**
     * Appends the given values to the list associated with a given key.
     * The values become the only content when the key currently has no
     * value(s) associated with it.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @param values Collection of {@link GenericDataValue} instances to
     *      append to the list associated with the given key in order of the
     *      collection iterator.
     *
     * @throws IllegalArgumentException when {@link #assertValidContent}
     *      does.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public void appendAll(
        StringRepresentedEnum key, Collection<GenericDataValue> values)
        throws IllegalArgumentException, NullPointerException
    {
        appendAll(key.getRepresentationString(), values);
    } /* appendAll */

    /**
     * Appends the given values to the list associated with a given key.
     * The values become the only content when the key currently has no
     * value(s) associated with it.
     *
     * @param keyStr String to use as the access key.
     *
     * @param values Collection of {@link GenericDataValue} instances to
     *      append to the list associated with the given key in order of the
     *      collection iterator.
     *
     * @throws IllegalArgumentException when either {@link #assertValidKey}
     *      or {@link #assertValidContent} does.
     *
     ***********************************************************************
     */
    public void appendAll(String keyStr, Collection<GenericDataValue> values)
        throws IllegalArgumentException
    {
        assertValidKey(keyStr);

        if (hasList(keyStr))
        {
            assertValidContent(values);
            mDataMap.get(keyStr).addAll(values);
        }
        else
        {
            setList(keyStr, values);
        }
    } /* appendAll */

    /**
     * Appends a value to the list associated with a given key.  The given
     * value silently becomes the only value when the given key currently
     * has no value(s) associated with it.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @param value {@link GenericDataValue} instance to associate with the
     *      given key.
     *
     * @throws IllegalArgumentException when the given value is null.
     *
     ***********************************************************************
     */
    public void appendValue(StringRepresentedEnum key, GenericDataValue value)
        throws IllegalArgumentException, NullPointerException
    {
        appendValue(key.getRepresentationString(), value);
    } /* appendValue */

    /**
     * Appends a value to the list associated with a given key.  The given
     * value silently becomes the only value when the given key currently
     * has no value(s) associated with it.
     *
     * @param keyStr String to use as the access key.
     *
     * @param value {@link GenericDataValue} instance to associate with the
     *      given key.
     *
     * @throws IllegalArgumentException when either {@link #assertValidKey}
     *      or the given value is null.
     *
     ***********************************************************************
     */
    public void appendValue(String keyStr, GenericDataValue value)
        throws IllegalArgumentException
    {
        assertValidKey(keyStr);
        if (null == value)
        {
            throw new IllegalArgumentException(
                "Cannot append null value.");
        }
        if (hasList(keyStr))
        {
            mDataMap.get(keyStr).add(value);
        }
        else
        {
            setValue(keyStr, value);
        }
    } /* appendValue */

    /**
     * Ensures that the given key is valid.  An invalid key is defined as
     * one that is null, or empty.  Untrimmed, or blank, strings are
     * considered acceptable, but are not recommended.
     *
     * @param keyStr The access key string to check.
     *
     * @throws IllegalArgumentException when key is not valid.
     *
     ***********************************************************************
     */
    public static void assertValidKey(String keyStr)
        throws IllegalArgumentException
    {
        if (null == keyStr)
        {
            throw new IllegalArgumentException(
                "Null Generic Data key not allowed.");
        }
        if (keyStr.isEmpty())
        {
            throw new IllegalArgumentException(
                "Empty Generic Data key not allowed.");
        }
    } /* assertValidKey */

    /**
     * Ensure that the given content is valid as data values.  Invalid
     * content is defined as a null object, or one containing a null
     * instance.
     *
     * @param content Collection of {@link GenericDataValue} instances to
     *      associate with the given key in order of the collection iterator.
     *
     * @throws IllegalArgumentException when content is not valid.
     *
     ***********************************************************************
     */
    public static void assertValidContent(Collection<GenericDataValue> content)
        throws IllegalArgumentException
    {
        if (null == content)
        {
            throw new IllegalArgumentException(
                "Generic-Data does not allow null content.");
        }
        else if (content.isEmpty())
        {
            throw new IllegalArgumentException(
                "Generic-Data does not accept empty content.");
        }
        else
        {
            for (GenericDataValue thisVal : content)
            {
                if (null == thisVal)
                {
                    throw new IllegalArgumentException(
                        "Generic-Data does not allow null content entry.");
                }
            }
        }
    } /* assertValidContent */

    /**
     * Clears all items held by this container.
     *
     ***********************************************************************
     */
    public void clear()
    {
        mDataMap.clear();
        mContainerMap.clear();
    } /* clear */

    /**
     * Determines if this container is empty.
     *
     * @return True if this container is empty, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isEmpty()
    {
        return mDataMap.isEmpty() && mContainerMap.isEmpty();
    } /* isEmpty */

    /**
     * Determines if this container contains data for a given key.
     *
     * @param keyStr String to use as the access key.
     *
     * @return True if this container is contains data for the given
     *      {@code keyStr}, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isSet(String keyStr)
    {
        return mDataMap.containsKey(keyStr);
    } /* isSet */

    /**
     * Gets the set of key-strings that have associated containers.
     *
     * @return Set of strings containing the keys in use for container access.
     *
     ***********************************************************************
     */
    public Set<String> containerKeySet()
    {
        return mContainerMap.keySet();
    } /* containerKeySet */

    /**
     * Gets the set of key-strings that have associated data values.
     *
     * Note that all keys returned can be passed to {@link getList(String)}.
     * However, only those that map to a single value can be passed to
     * {@link getSingleValue(String)}.  The {@link hasSingleValue(String)}
     * method exists to make the necessary distinction.
     *
     * @return Set of strings containing the keys currently associated with
     *      data values.
     *
     ***********************************************************************
     */
    public Set<String> dataKeySet()
    {
        return mDataMap.keySet();
    } /* dataKeySet */

    /**
     * Gets the {@link GenericDataContainer} associated with a given key.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @return {@link GenericDataContainer} instance associated with
     *      the given key; null when there is none.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public GenericDataContainer getContainer(StringRepresentedEnum key)
        throws NullPointerException
    {
        return mContainerMap.get(key.getRepresentationString());
    } /* getContainer */

    /**
     * Gets the {@link GenericDataContainer} associated with a given key.
     *
     * @param keyStr String to use as the access key.
     *
     * @return {@link GenericDataContainer} instance associated with
     *      the given key; null when there is none.
     *
     ***********************************************************************
     */
    public GenericDataContainer getContainer(String keyStr)
    {
        return mContainerMap.get(keyStr);
    } /* getContainer */

    /**
     * Gets the list of values associated with a given key.  This will be a
     * list of one when only one value is associated with the key, or null
     * when no value is associated with the key.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @return List of {@link GenericDataValue} instances associated with
     *      the given key; null when there is none.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public List<GenericDataValue> getList(StringRepresentedEnum key)
        throws NullPointerException
    {
        return getList(key.getRepresentationString());
    } /* getList */

    /**
     * Gets the list of values associated with a given key.  This will be a
     * list of one when only one value is associated with the key, or null
     * when no value is associated with the key.
     *
     * @param keyStr String to use as the access key.
     *
     * @return List of {@link GenericDataValue} instances associated with
     *      the given key; null when there is none.
     *
     ***********************************************************************
     */
    public List<GenericDataValue> getList(String keyStr)
    {
        return mDataMap.get(keyStr);
    } /* getList */

    /**
     * Gets the single value associated with a given key.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @return {@link GenericDataValue} instance associated with the given
     *      key; null when there is none.
     *
     * @throws NullPointerException when key is null.
     *
     * @throws RuntimeException When key is associated with more than one 
     *      value.
     *
     ***********************************************************************
     */
    public GenericDataValue getSingleValue(StringRepresentedEnum key)
        throws RuntimeException, NullPointerException
    {
        return getSingleValue(key.getRepresentationString());
    } /* getSingleValue */

    /**
     * Gets the single value associated with a given key.
     *
     * @param keyStr String to use as the access key.
     *
     * @return {@link GenericDataValue} instance associated with the given
     *      key; null when there is none.
     *
     * @throws RuntimeException When key is associated with more than one 
     *      value.
     *
     ***********************************************************************
     */
    public GenericDataValue getSingleValue(String keyStr)
        throws RuntimeException
    {
        GenericDataValue result = null;
        List<GenericDataValue> valueList = getList(keyStr);

        if (null != valueList)
        {
            if (valueList.size() != 1)
            {
                throw new RuntimeException(
                    keyStr + " is associated with multiple values.");
            }
            result = valueList.get(0);
        }
        return result;
    } /* getSingleValue */

    /**
     * Determines if this container has a sub-container associated with a
     * given key.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @return True if a sub-container is associated with the given key,
     *      false otherwise.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public boolean hasContainer(StringRepresentedEnum key)
        throws NullPointerException
    {
        return hasContainer(key.getRepresentationString());
    } /* hasContainer */

    /**
     * Determines if this container has a sub-container associated with a
     * given key.
     *
     * @param keyStr String to use as the access key.
     *
     * @return True if a sub-container is associated with the given key,
     *      false otherwise.
     *
     ***********************************************************************
     */
    public boolean hasContainer(String keyStr)
    {
        return mContainerMap.containsKey(keyStr);
    } /* hasContainer */

    /**
     * Determines if any values are associated with a given key.  Having a
     * list is defined as there being at least one value associated with the
     * key.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @return True if the given key is associated with a list of more than
     *      one value.  False is the key is associated with a single value
     *      or none at all.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public boolean hasList(StringRepresentedEnum key)
        throws NullPointerException
    {
        return hasList(key.getRepresentationString());
    } /* hasList */

    /**
     * Determines if any values are associated with a given key.  Having a
     * list is defined as there being at least one value associated with the
     * key.
     *
     * @param keyStr String to use as the access key.
     *
     * @return True if the given key is associated with a list of more than
     *      one value.  False is the key is associated with a single value
     *      or none at all.
     *
     ***********************************************************************
     */
    public boolean hasList(String keyStr)
    {
        return mDataMap.containsKey(keyStr);
    } /* hasList */

    /**
     * Determines if this container has a single value associated with a given
     * key.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @return True if exactly one value is associated with the given key,
     *      false otherwise.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public boolean hasSingleValue(StringRepresentedEnum key)
        throws NullPointerException
    {
        return hasSingleValue(key.getRepresentationString());
    } /* hasSingleValue */

    /**
     * Determines if this container has a single value associated with a given
     * key.
     *
     * @param keyStr String to use as the access key.
     *
     * @return True if exactly one value is associated with the given key,
     *      false otherwise.
     *
     ***********************************************************************
     */
    public boolean hasSingleValue(String keyStr)
    {
        boolean result = false;

        if (hasList(keyStr))
        {
            result = (1 == mDataMap.get(keyStr).size());
        }
        return result;

    } /* hasSingleValue */

    /**
     * Removes any sub-container associated with a given key from this
     * container.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public void removeContainer(StringRepresentedEnum key)
        throws NullPointerException
    {
        removeContainer(key.getRepresentationString());
    } /* removeContainer */

    /**
     * Removes any sub-container associated with a given key from this
     * container.
     *
     * @param keyStr String to use as the identifying access key.
     *
     ***********************************************************************
     */
    public void removeContainer(String keyStr)
    {
        if (hasContainer(keyStr))
        {
            mContainerMap.remove(keyStr);
        }
    } /* removeContainer */

    /**
     * Removes any values associated with a given key from this container.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public void removeValues(StringRepresentedEnum key)
        throws NullPointerException
    {
        removeValues(key.getRepresentationString());
    } /* removeValues */

    /**
     * Removes any values associated with a given key from this container.
     *
     * @param keyStr String to use as the access key.
     *
     ***********************************************************************
     */
    public void removeValues(String keyStr)
    {
        if (hasList(keyStr))
        {
            mDataMap.remove(keyStr);
        }
    } /* removeValues */

    /**
     * Sets the sub-container associated with a given key replacing any that
     * may currently exist.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @param container {@link GenericDataContainer} to associate with the
     *      given key.
     *
     * @throws IllegalArgumentException when the given container is null.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public void setContainer(
        StringRepresentedEnum key, GenericDataContainer container)
        throws IllegalArgumentException, NullPointerException
    {
        setContainer(key.getRepresentationString(), container);

    } /* setContainer */

    /**
     * Sets the sub-container associated with a given key replacing any that
     * may currently exist.
     *
     * @param keyStr String to use as the access key.
     *
     * @param container {@link GenericDataContainer} to associate with the
     *      given key.
     *
     * @throws IllegalArgumentException when either {@link #assertValidKey}
     *      does, or the given container is null.
     *
     ***********************************************************************
     */
    public void setContainer(String keyStr, GenericDataContainer container)
        throws IllegalArgumentException
    {
        assertValidKey(keyStr);

        if (null == container)
        {
            throw new IllegalArgumentException(
                "Cannot set container to null.");
        }
        mContainerMap.put(keyStr, container);

    } /* setContainer */

    /**
     * Sets the list of values associated with a given key.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @param values Collection of {@link GenericDataValue} instances to
     *      associate with the given key in order of the collection iterator.
     *
     * @throws IllegalArgumentException when {@link #assertValidContent}
     *      does.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public void setList(
        StringRepresentedEnum key, Collection<GenericDataValue> values)
        throws IllegalArgumentException, NullPointerException
    {
        setList(key.getRepresentationString(), new LinkedList<>(values));

    } /* setList */

    /**
     * Sets the list of values associated with a given key.
     *
     * @param keyStr String to use as the access key.
     *
     * @param values Collection of {@link GenericDataValue} instances to
     *      associate with the given key in order of the collection iterator.
     *
     * @throws IllegalArgumentException when either {@link #assertValidKey}
     *      or {@link #assertValidContent} does.
     *
     ***********************************************************************
     */
    public void setList(String keyStr, Collection<GenericDataValue> values)
        throws IllegalArgumentException
    {
        assertValidKey(keyStr);
        assertValidContent(values);

        mDataMap.put(keyStr, new LinkedList<>(values));

    } /* setList */

    /**
     * Sets the value associated with a given key.
     *
     * Note that if the key is currently associated with multiple values,
     * that list will be replaced with the given single value.
     *
     * @param key {@link StringRepresentedEnum} whose "representation
     *      string" should be used as the access key.
     *
     * @param value {@link GenericDataValue} instance to associate with the
     *      given key.
     *
     * @throws IllegalArgumentException when the given value is null.
     *
     * @throws NullPointerException when key is null.
     *
     ***********************************************************************
     */
    public void setValue(StringRepresentedEnum key, GenericDataValue value)
        throws IllegalArgumentException, NullPointerException
    {
        setValue(key.getRepresentationString(), value);

    } /* setValue */

    /**
     * Sets the value associated with a given key.
     *
     * Note that if the key is currently associated with multiple values,
     * that list will be replaced with the given single value.
     *
     * @param keyStr String to use as the access key.
     *
     * @param value {@link GenericDataValue} instance to associate with the
     *      given key.
     *
     * @throws IllegalArgumentException when either {@link #assertValidKey}
     *      or the given value is null.
     *
     ***********************************************************************
     */
    public void setValue(String keyStr, GenericDataValue value)
        throws IllegalArgumentException
    {
        assertValidKey(keyStr);
        if (null == value)
        {
            throw new IllegalArgumentException(
                "Cannot set value to null.");
        }
        mDataMap.put(keyStr, new LinkedList<>());
        mDataMap.get(keyStr).add(value);

    } /* setValue */
}
