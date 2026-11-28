/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20251020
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
package flb.progressBars;

import java.util.TreeMap;
import javax.swing.SwingWorker;

/**
 * {@link SwingWorker} that can set progress values outside the default
 * 0..100 range and provides simplified support for setting properties such
 * as those defined by
 *
 * {@link ProgressPropertyNames} as well as any custom property identified
 * by a unique string.
 *
 * The {@link SwingWorker#setProgress} method will not accept an integer
 * value outside the {@link javax.swing.JProgressBar} 0..100 default range.
 * When an implementation requires a progress range outside that default,
 * the method throws an exception.  This class extends the swing
 * implementation with methods that support any integer value.
 *
 * <br/>Furthermore, it supplies a {@link #fireIndexedPropertyChange}
 * method, as an extension the {@link SwingWorker#firePropertyChange}
 * method, to simplify firing indexed properties as might be needed when
 * using a {@link MultiProgressIndicator}.
 *
 * <p>
 *
 * It is important to note that any action that "modifies" the current
 * value, like {@link #incrementProgress}, needs to know what the current
 * value is in order to "modify" it correctly; otherwise it must assume an
 * initial value.  This worker stores the last property setting internally
 * so that any read-modify-write operation can be created by using one of
 * the {@code getPropertyValue()} methods to obtain the value to be
 * modified.
 *
 * </p>
 * @see ProgressIndicator
 * @see AbstractProgressListener
 *
 * @param <T> the result type returned by this SwingWorker's doInBackground
 *      and get methods.
 *
 * @param <V> the type used for carrying out intermediate results by this
 *      SwingWorker's publish and process methods.
 *
 *
 ***************************************************************************
 */
public abstract class ProgressWorker<T,V> extends SwingWorker<T,V>
    implements ProgressIncrementer
{
    private final TreeMap<String, Object> mPropertyMap = new TreeMap<>();
    private final TreeMap<String, TreeMap<Integer, Object>> mIndexPropertyMap=
        new TreeMap<>();
    //private Integer mProgress = null;

    /**
     * Default constructor for class ProgressWorker
     *
     ***********************************************************************
     */
    public ProgressWorker()
    {
        super();
    } /* ProgressWorker */

    /**
     * Reports a bound indexed property update to any registered
     * listeners. No event is fired if old and new are equal and non-null.
     *
     * <p>
     * This SwingWorker will be the source for any generated events.
     * </p><p>
     *
     * When called off the Event Dispatch Thread PropertyChangeListeners are
     * notified asynchronously on the Event Dispatch Thread.
     *
     * </p><p>
     *
     * <b>Note:</b> This is merely a convenience wrapper. All work is
     * delegated to {@link java.beans.PropertyChangeSupport} from
     *
     * {@link #getPropertyChangeSupport}.
     *
     * The implementation is required to keep track of the {@code oldValue}
     * for this purpose.
     *
     * </p>
     *
     * @param propertyName The programmatic name of the property that was
     *      changed.
     *
     * @param index The index of the property element that was changed
     *
     * @param oldValue The old value of the property
     *
     * @param newValue The new value of the property
     *
     ***********************************************************************
     */
    public final void fireIndexedPropertyChange(
        String propertyName, int index, Object oldValue, Object newValue)
    {
        synchronized(mIndexPropertyMap)
        {
            this.getPropertyChangeSupport()
                .fireIndexedPropertyChange(
                    propertyName, index, oldValue, newValue);
            TreeMap<Integer, Object> propMap =
                mIndexPropertyMap.get(propertyName);

            if (null == propMap)
            {
                propMap = new TreeMap<>();
                mIndexPropertyMap.put(propertyName, propMap);
            }
            propMap.put(index, newValue);
        }
    } /* fireIndexedPropertyChange */

    /**
     * Gets the last "progress value" passed to the
     *
     * {@link #setProgressValue} method.
     *
     * When progress has not yet been set, the last set "progress minimum"
     * will be returned and if that has not been set, zero will be returned.
     *
     * @return Last known progress value or zero when none.
     *
     ***********************************************************************
     */
    public int getProgressValue()
    {
        synchronized(mPropertyMap)
        {
            Integer val =
                (Integer)this.getPropertyValue(ProgressPropertyNames.progress);

            if (null == val)
            {
                val =
                    (Integer)this.getPropertyValue(ProgressPropertyNames.minimum);
            }
            return (null == val) ? 0 : val;
        }
    } /* getProgressValue */

    /**
     * Delegation for the {@link #getPropertyValue(String)} method.
     *
     * @param name {@link ProgressPropertyNames} member identifying the
     *      property to access.
     *
     * @return Last known property value for the property or null when none.
     *
     ***********************************************************************
     */
    public final Object getPropertyValue(ProgressPropertyNames name)
    {
        return getPropertyValue(name.toString());
    } /* getPropertyValue */

    /**
     * Delegation for the {@link #getPropertyValue(String,int)} method.
     *
     * @param name {@link ProgressPropertyNames} member identifying the
     *      property to access.
     *
     * @param index Index into indexed property value array whose value is
     *      desired.
     *
     * @return Last known property value for the property or null when none.
     *
     ***********************************************************************
     */
    public final Object getPropertyValue(
        ProgressPropertyNames name, int index)
    {
        return getPropertyValue(name.toString(), index);
    } /* getPropertyValue */

    /**
     * Gets the last value passed to the
     *
     * {@link #setPropertyValue(String,Object)} method for the named
     * property.
     *
     * @param propertyName {@link String} containing the name of the
     *      property to access.
     *
     * @return Last known property value for the property or null when none.
     *
     ***********************************************************************
     */
    public final Object getPropertyValue(String propertyName)
    {
        synchronized(mPropertyMap)
        {
            return mPropertyMap.get(propertyName);
        }
    } /* getPropertyValue */

    /**
     * Gets the last value passed to the
     *
     * {@link #fireIndexedPropertyChange} method for the named property and
     * index.
     *
     * @param propertyName {@link String} containing the name of the
     *      property to access.
     *
     * @param index Index into indexed property value array whose value is
     *      desired.
     *
     * @return Last known property value for the property or null when none.
     *
     ***********************************************************************
     */
    public final Object getPropertyValue(String propertyName, int index)
    {
        Object result = null;

        // synchronize "get then set"
        synchronized(mIndexPropertyMap)
        {
            TreeMap<Integer, Object> propMap =
                mIndexPropertyMap.get(propertyName);

            if (null != propMap)
            {
                result = propMap.get(index);
            }
        }
        return result;
    } /* getPropertyValue */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void increaseProgressBy(int amount)
    {
        // conditionally synchronize "get then set"
        if (0 < amount) synchronized(mPropertyMap)
        {
            this.setProgressValue(this.getProgressValue() + amount);
        }
    } /* increaseProgressBy */

    /**
     * Calls {@link #setProgressValue} with a value that is one more than
     * the value returned by the {@link #getProgressValue} method.
     *
     * <b>Note</b> that this should not be used until
     *
     * {@link #setProgressValue} has been called at least once.
     *
     ***********************************************************************
     */
    @Override
    public void incrementProgress()
    {
        this.increaseProgressBy(1);

    } /* incrementProgressValue */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setProgressMax(int maxVal)
    {
        setPropertyValue(ProgressPropertyNames.maximum, maxVal);
    } /* setProgressMax */

    /**
     * Sets the minimum value progress is based upon.
     *
     * @param minVal Minimum value progress is based upon.
     *
     ***********************************************************************
     */
    public void setProgressMin(int minVal)
    {
        setPropertyValue(ProgressPropertyNames.minimum, minVal);
    } /* setProgressMin */

    /**
     * Replacement for the {@link SwingWorker#setProgress} method that
     * accepts any integer progress value.
     *
     * A different method name is used here because the
     * {@link SwingWorker#setProgress} and {@link SwingWorker#getProgress}
     * methods are declared final and therefore cannot be overridden.
     *
     * If there is a need to use {@link SwingWorker#getProgress}, then the
     * new progress value needs to be reduced into the 0..100 range before
     * passing it to {@link SwingWorker#setProgress}.  If the functionality
     * of this method is also required, then this method should be called
     * after calling {@link SwingWorker#setProgress}.  Otherwise, only
     * calling this method should work fine.
     *
     * @see #getProgressValue
     *
     * @param progress Integer value to set as the current progress amount.
     *
     ***********************************************************************
     */
    public void setProgressValue(int progress)
    {
        setPropertyValue(ProgressPropertyNames.progress, progress);
    } /* setProgressValue */

    /**
     * Delegation for the {@link #setPropertyValue(String,Object)} method.
     *
     * @param name {@link ProgressPropertyNames} identifying the property to
     *      set.
     *
     * @param newValue Object to set as the new value for the property.
     *
     ***********************************************************************
     */
    public final void setPropertyValue(
        ProgressPropertyNames name, Object newValue)
    {
        setPropertyValue(name.toString(), newValue);
    } /* setPropertyValue */

    /**
     * Delegation for the {@link #setPropertyValue(String,int,Object)} method.
     *
     * @param name {@link ProgressPropertyNames} identifying the property to
     *      set.
     *
     * @param index Integer index for the property being set.
     *
     * @param newValue Object to set as the new value for the property.
     *
     ***********************************************************************
     */
    protected final void setPropertyValue(
        ProgressPropertyNames name, int index, Object newValue)
    {
        setPropertyValue(name.toString(), index, newValue);
    } /* setPropertyValue */

    /**
     * Reports a bound indexed property update to any registered
     * listeners. No event is fired if current and new values are equal and
     * non-null.
     *
     * <p>
     * This SwingWorker will be the source for any generated events.
     * </p><p>
     *
     * When called off the Event Dispatch Thread PropertyChangeListeners are
     * notified asynchronously on the Event Dispatch Thread.
     *
     * </p>
     *
     * <p><b>Notes:</b></p>
     * <ul>
     *   <li>
     *     This is more than just a convenience wrapper in that it also
     *     stores the given value locally for future use.
     *   </li>
     *   <li>
     *     The actual property change work is delegated to
     *
     *     {@link #firePropertyChange}.
     *   </li>
     * </ul>
     *
     * @param propertyName The programmatic name of the property to set.
     *
     * @param newValue Object to set as the new value for the property.
     *
     ***********************************************************************
     */
    public final void setPropertyValue(String propertyName, Object newValue)
    {
        // synchronize "get then set"
        synchronized(mPropertyMap)
        {
            this.firePropertyChange(
                    propertyName, getPropertyValue(propertyName), newValue);
            mPropertyMap.put(propertyName, newValue);
        }
    } /* setPropertyValue */

    /**
     * Delegation for the {@link #fireIndexedPropertyChange} method.
     *
     * @param propertyName String containing the name of the property to set.
     *
     * @param index Integer index for the property being set.
     *
     * @param newValue Object to set as the new value for the property.
     *
     ***********************************************************************
     */
    protected final void setPropertyValue(
        String propertyName, int index, Object newValue)
    {
        // synchronize "get then set"
        synchronized(mIndexPropertyMap)
        {
            this.fireIndexedPropertyChange(
                    propertyName,
                    index,
                    getPropertyValue(propertyName, index),
                    newValue);
        }
    } /* setPropertyValue */
}
