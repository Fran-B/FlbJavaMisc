/**
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20241231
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
package flb.util;

import java.time.Duration;

/**
 * Container for a TimePoint difference in nano-seconds.
 *
 * The TimePint class exists to mark points in time and determine
 * "elapsed time" between two time points.  Instances of this class
 * exist to contain a signed "elapsed time" difference along with some
 * useful conversion methods.
 *
 * Maximum supported value is more than 292 years.
 *
 ***************************************************************************
 */
public class DeltaNanoSecs implements DurationStrings
{
    private long mNanoDelta;

    /**
     * Constructor for class DeltaNanoSecs
     *
     * @param nanoSecs Number of nano-seconds that represents the delta.
     *
     ***********************************************************************
     */
    public DeltaNanoSecs(long nanoSecs)
    {
        mNanoDelta = nanoSecs;
    } /* DeltaNanoSecs */

    /**
     * Constructor for class DeltaNanoSecs
     *
     * @param secs Double number of seconds that represents the delta.
     *
     ***********************************************************************
     */
    public DeltaNanoSecs(double secs)
    {
        double dblNanos = secs * NANO_SECONDS_PER_SECOND;

        if (isOutOfNanosRange(dblNanos))
        {
            throw new IllegalArgumentException(
                "Seconds value "
                + Double.toString(secs)
                + " is outside allowed range for DeltaNanoSecs");
        }
        mNanoDelta = Double.valueOf(dblNanos).longValue();
    } /* DeltaNanoSecs */

    /**
     * Converts the value held by this instance into a {@link Duration}
     * instance.
     *
     * @return {@link Duration} instance representing the value held by
     *      this instance.
     *
     ***********************************************************************
     */
    public Duration durationValue()
    {
        long wholeSecs = mNanoDelta / NANO_SECONDS_PER_SECOND;
        long wholeNanos = mNanoDelta - (wholeSecs * NANO_SECONDS_PER_SECOND);
        return Duration.ofSeconds(wholeSecs, wholeNanos);
    }

    /**
     * Algebraically adds another delta to this one altering this delta.
     *
     * @param other {@link DeltaNanoSecs} value to add to this one.
     *
     * @throws ArithmeticException If the result overflows a long
     *
     ***********************************************************************
     */
    public void add(DeltaNanoSecs other) throws ArithmeticException
    {
        this.add(other.mNanoDelta);
    }

    /**
     * Algebraically subtracts another delta to this one altering this delta.
     *
     * @param other {@link DeltaNanoSecs} value to subtract from this one.
     *
     * @throws ArithmeticException If the result overflows a long
     *
     ***********************************************************************
     */
    public void subtract(DeltaNanoSecs other) throws ArithmeticException
    {
        mNanoDelta = Math.subtractExact(mNanoDelta, other.mNanoDelta);
    }

    /**
     * Algebraically adds a number of nano-seconds to this delta altering
     * it value.
     *
     * @param nanos Long number of nano-seconds to add to this one.
     *
     * @throws ArithmeticException If the result overflows a long
     *
     ***********************************************************************
     */
    public void add(long nanos) throws ArithmeticException
    {
        mNanoDelta = Math.addExact(mNanoDelta, nanos);
    }

    /**
     * Obtains the value as a floating-point number of seconds.
     *
     * @return double containing this delta in seconds.
     *
     ***********************************************************************
     */
    public double getSeconds()
    {
        return ((double)mNanoDelta) / ((double)NANO_SECONDS_PER_SECOND);
    }

    /**
     * Obtains the value as a long number of micro-seconds.
     *
     * @return Truncated long containing this delta in micro-seconds.
     *
     ***********************************************************************
     */
    public long getMicroSeconds()
    {
        return (mNanoDelta / NANO_SECONDS_PER_MICRO_SECOND);
    }

    /**
     * Obtains the value as a long number of milli-seconds.
     *
     * @return Truncated long containing this delta in milli-seconds.
     *
     ***********************************************************************
     */
    public long getMilliSeconds()
    {
        return (mNanoDelta / NANO_SECONDS_PER_MILLI_SECOND);
    }

    /**
     * Obtains the value as a long number of nano-seconds.
     *
     * @return Long containing this delta in nano-seconds.
     *
     ***********************************************************************
     */
    public long getNanoSeconds()
    {
        return mNanoDelta;
    }

    /**
     * Static method to determine if a given number of floating-point
     * seconds is in range of the values supported by a {@link
     * DeltaNanoSecs} instance.
     *
     * @param secs Double number of seconds to check.
     *
     * @return True if the given value is in range allowed for a
     *      DeltaNanoSecs instance.
     *
     ***********************************************************************
     */
    public static boolean isOutOfSecsRange(double secs)
    {
        double dblNanos = secs * NANO_SECONDS_PER_SECOND;

        return isOutOfNanosRange(dblNanos);

    } /* isOutOfSecsRange */

    /**
     * Static method to determine if a given number of floating-point
     * nano-seconds is in range of the values supported by a
     *
     * {@link DeltaNanoSecs} instance.
     *
     * @param nanoSecs Double number of nano-seconds to check.
     *
     * @return True if the given value is in range allowed for a
     *      DeltaNanoSecs instance.
     *
     ***********************************************************************
     */
    public static boolean isOutOfNanosRange(double nanoSecs)
    {
        return ((Long.MAX_VALUE < nanoSecs)
                || (Long.MIN_VALUE > nanoSecs)
                || (!Double.isFinite(nanoSecs))
                );
    } /* isOutOfNanosRange */

    /**
     * Sets this delta to zero.
     *
     ***********************************************************************
     */
    public void setZero()
    {
        mNanoDelta = 0;
    }

    /**
     * Method that produces a "duration" string representation of in
     * terms of a floating-point value with appropriate units.
     *
     * This always returns a float representation with appropriate units by
     * calling {@link DurationStrings#secsToString(double)}
     *
     * @return String containing this delta-time period formatted in
     *      a manner for easy hunman understanding.
     *
     ***********************************************************************
     */
    public String toDurationString()
    {
        return DurationStrings.secsToString(this.getSeconds());
    } /* toDurationString */

    /**
     * Obtains the total nano-seconds value in string form.
     *
     * @return Value converted to string.
     *
     ***********************************************************************
     */
    public String toString()
    {
        return Long.toString(mNanoDelta);
    }

    /**
     * Obtains the value, converted to floating-point seconds, in string form.
     *
     * @return String form of value converted to seconds.
     *
     ***********************************************************************
     */
    public String toSecsString()
    {
        return Double.toString(getSeconds());
    }

    /**
     * Obtains the value in HH:MM:SS.ss string format.
     *
     * @see #nanosToHmsString(long)
     *
     * @return String form of value converted to HH:MM:SS.ss format.
     *
     ***********************************************************************
     */
    public String toHmsString()
    {
        return DurationStrings.nanosToHmsString(mNanoDelta);
    } /* toHmsString */

    /*
     * @deprecated by DurationStrings.nanosToHmsString(long)
     ***********************************************************************
     * /
    @Deprecated
    public static String toHmsString(long nanoSecs)
    {
        //return toHmsString(0, nanoSecs);
        return DurationStrings.nanosToHmsString(nanoSecs);
    } /* toHmsString */

    /*
     * @deprecated by DurationStrings.toHmsString(long,long)
     ***********************************************************************
     * /
    @Deprecated
    public static String toHmsString(long secs, long nanoSecs)
    {
    } /* toHmsString */
}
