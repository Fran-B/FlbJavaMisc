/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250405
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
package flb.print;

import javax.print.attribute.standard.MediaTray;
import flb.data.StringRepresentedEnum;

/**
 * Enumeration of potential paper feed source values.
 *
 * The expectation is that this contains a full set of values that map
 * to a standard javax.print {@link MediaTray} attribute.
 *
 * <p>
 *
 * Some names do not map well to expected user names.  Therefore, the
 * members of this enum have the ability to modify the attribute value in
 * order to allow remapping them from printer configuration information.
 *
 * </p>
 ***************************************************************************
 */
public enum PaperSourceEnum
    implements StringRepresentedEnum, PrintAttributeProducer
{
    /** Selector for the "default" paper source */
    DEFAULT(null),
    /** Selector for the bottom tray paper source */
    BOTTOM(MediaTray.BOTTOM),
    /** Selector for the envelope paper source */
    ENVELOPE(MediaTray.ENVELOPE),
    /** Selector for the large capacity paper source */
    LARGE_CAPACITY(MediaTray.LARGE_CAPACITY),
    /** Selector for the main paper source */
    MAIN(MediaTray.MAIN),
    /** Selector for the manual feed paper source */
    MANUAL(MediaTray.MANUAL),
    /** Selector for the middle paper source */
    MIDDLE(MediaTray.MIDDLE),
    /** Selector for the side tray paper source */
    SIDE(MediaTray.SIDE),
    /** Selector for the top tray paper source */
    TOP(MediaTray.TOP),
    /** Selector for the rear tray paper source */
    REAR(null)
    ;

    private final MediaTray mDefaultTray;
    private MediaTray mMediaTray;
    private String mName = null;

    /**
     * Constructor for class PaperSourceEnum
     *
     *
     ***********************************************************************
     */
    PaperSourceEnum(MediaTray trayValue)
    {
        mDefaultTray = trayValue;
        mMediaTray = trayValue;

    } /* PaperSourceEnum */

    /**
     * Gets the customized name for this enumeration; null when not
     * customized.  This is different from the {@link #name} method in
     * that this returns a name that has been set by the applicaiton.
     * <p>
     *
     * Use {@link #toString} to obtain a non-null name string.
     *
     * </p>
     * @return String containing the custom name for this enumeration.
     *
     ***********************************************************************
     */
    public String getName()
    {
        return mName;
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public String getRepresentationString()
    {
        return this.name();
    } /* getRepresentationString */

    /**
     * Sets a customized name for this enumeration.
     * This allows enumeration values to be customized based on printer
     * specifics.
     *
     * @param newName String to use for the name; may be null.
     *
     ***********************************************************************
     */
    public void setName(String newName)
    {
        mName = newName;
    }

    /**
     * Resets a tray-value to its compile-time default.
     * This undoes changes made by previous call to {@link #setTrayValue}.
     *
     ***********************************************************************
     */
    public void resetTrayValue()
    {
        mMediaTray = mDefaultTray;
    }

    /**
     * Sets a tray-value to use for this enumeration.
     * This allows an enumeration to become a synonym for anyther ans may
     * be necessary for a specific printer.
     *
     * @param trayValue {@link MediaTray} value to associate with this enum.
     *
     ***********************************************************************
     */
    public void setTrayValue(MediaTray trayValue)
    {
        mMediaTray = trayValue;
    }

    /**
     * Gets the tray-value associated with this enumeration.
     * This will return null when {@link hasValue} returns false.
     *
     * @return {@link MediaTray} value associated with this enumeration.
     *
     ***********************************************************************
     */
    public MediaTray getTrayValue()
    {
        return mMediaTray;
    }

    /**
     * {@inheritDoc}
     * @see getTrayValue
     ***********************************************************************
     */
    @Override
    public MediaTray getPrintAttribute()
    {
        return mMediaTray;
    } /* getPrintAttribute */

    /**
     * Determines if this enumeration is currently associated with a
     * {@link MediaTray}.
     *
     * @return True if this has an associated {@link MediaTray} value.
     *
     ***********************************************************************
     */
    public boolean hasValue()
    {
        return (null != mMediaTray);
    }

    /**
     * {@inheritDoc}
     *
     * @return The custom name from {@link #getName} when not null or the
     *      result of {@link #name} otherwise.
     */
    @Override
    public String toString()
    {
        String result = mName;

        if (null == result)
        {
            result = this.name();
        }
        return result;
    }
}
