/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20261015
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
package flb.gui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.TreeMap;


/**
 * Helper class that implements an immutable mapping into a collection
 * of value instances.
 *
 * This has uses elsewhere, but is most useful for mapping the output of a
 *
 * {@link MultiStringFieldContentPanel} or {@link MultiEnumFieldContentPanel}
 *
 * to the array of labels that uses those labels as keys.
 *
 * <p>
 *
 * This is most easily used by creating an enum for the label-keys that
 * overrides the {@code toString()} method in order to return the string to
 * use for the panel labels. A static {@link toStringList} method is
 * provided to convert such enum values into the needed label-list.
 *
 * </p><p>
 *
 * <b>Note</b> that this does not implement the {@link Map} interface in
 * order to allow for easy content replacement.
 *
 * </p>
 *
 * @param <K> Type of key used to access content.
 * @param <V> type of value stored as content.
 *
 ***************************************************************************
 */
public class MultiFieldContentMapper<K,V>
{
    private final TreeMap<K, Integer> mIndexMap = new TreeMap<>();
    private ArrayList<V> mContent = null;

    /**
     * Minimal constructor for class MultiFieldContentMapper accepts array
     * of keys to create an empty map.
     *
     * @param keys Array of enumeration values representing content labels.
     *
     * @throws NullPointerException when {@code keys} is null.
     * @throws IllegalArgumentException when {@code keys} is empty.
     *
     ***********************************************************************
     */
    @SafeVarargs
    public MultiFieldContentMapper(K... keys)
        throws NullPointerException, IllegalArgumentException
    {
        this(keys, null);
    } /* MultiFieldContentMapper */

    /**
     * Constructor for class MultiFieldContentMapper accepts array of keys
     * along with a matching collection of content values.
     *
     * @param keys Array of "key" instances to associate content values with.
     * @param content Collection of content values to associate with the keys.
     *      This may be null to create an empty map.
     *
     * @throws NullPointerException when {@code keys} is null.
     * @throws IllegalArgumentException when {@code keys} is empty.
     *
     ***********************************************************************
     */
    public MultiFieldContentMapper(K[] keys, Collection<V> content)
        throws NullPointerException, IllegalArgumentException
    {
        Objects.requireNonNull(keys, "'keys' must not be null.");

        if (1 > keys.length)
        {
            throw new IllegalArgumentException(
                "At least one key is required.");
        }
        int index = 0;
        for (K thisKey : keys)
        {
            mIndexMap.put(thisKey, index);
            ++index;
        }
        setContent(content);
    } /* MultiFieldContentMapper */

    /**
     * Determines if this mapper contains any content values.
     *
     * @return True if this mapper contains content values.
     *      False if no content has yet been mapped.
     *
     ***********************************************************************
     */
    public boolean isEmpty()
    {
        return ((null == mContent) || (1 > mContent.size()));
    } /* isEmpty */

    /**
     * Gets the content value mapped to a given key.
     *
     * @param key Key that the desired value is associated with.
     * @return Content value mapped to the given {@code key}, null
     *      when key is not associated with a value.
     *
     ***********************************************************************
     */
    public V get(K key)
    {
        V result = null;
        if (null != mContent)
        {
            Integer index = mIndexMap.get(key);
            if ((null != index) && (mContent.size() > index))
            {
                result = mContent.get(index);
            }
        }
        return result;
    } /* get */

    /**
     * Gets a copy of the list of content values stored in this mapper.
     *
     * @return {@link List} of content values stored in this mapper.
     *
     ***********************************************************************
     */
    public List<V> getContent()
    {
        List<V> result = null;
        if (null != mContent)
        {
            result = new ArrayList<>(mContent);
        }
        return result;
    } /* getContent */

    /**
     * Sets the content value mapped to a given key.
     *
     * @param key Key that the desired value is associated with.
     * @param value Content value that the given {@code key} should be
     *      mapped to.
     *
     * @throws IllegalArgumentException When {@code key} not defined in this
     *      mapper.
     *
     ***********************************************************************
     */
    public void set(K key, V value)
        throws IllegalArgumentException
    {
        Integer index = mIndexMap.get(key);
        if (null == index)
        {
            throw new IllegalArgumentException(
                "Cannot set value for undefined key");
        }
        else
        {
            if (null == mContent)
            {
                mContent = new ArrayList<V>(index + 1);
            }
            while (mContent.size() <= index)
            {
                mContent.add(null);
            }
            mContent.set(index, value);
        }
    } /* set */

    /**
     * Sets the content to be mapped. Passing null {@code content} will cause
     * this map to become empty.
     *
     * @param content List of String values containing content to be mapped.
     *
     ***********************************************************************
     */
    public void setContent(Collection<V> content)
    {
        if (null == content)
        {
            mContent = null;
        }
        else
        {
            mContent = new ArrayList<>(content);
        }
    } /* setContent */

    /**
     * Converts an array of object instances into a list of strings using
     * the {@code toString} method.
     *
     * <p>
     *
     * Clearly when one is identifying fields using label strings one could
     * simply use {@link java.util.Arrays#asList} rather than this method.
     * However, this method is more versatile in that it will accept any
     * obects and convert them to string before adding the result to the
     * resulting list.  This method has one additional advantage over the
     * method in {@code Arrays} in that the returned list is not immutable.
     *
     * </p>
     *
     * @param members Array of objects to convert.
     * @param <T> Type of objects being passed.
     *
     * @return {@link List} of {@link String} instances containing the
     *      ordered {@code toString()} results for each "member".
     *
     ***********************************************************************
     */
    @SafeVarargs
    public static <T> List<String> toStringList(T... members)
    {
        List<String> result = new ArrayList<>(members.length);

        for (Object thisMbr : members)
        {
            result.add(thisMbr.toString());
        }
        return result;
    } /* toStringList */
}
