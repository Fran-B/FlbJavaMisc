/**
 *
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
 *
 ***************************************************************************
 */
package flb.util;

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
public class DeltaNanoSecs implements DurationConstants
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
     * Sets this delta to zero.
     *
     ***********************************************************************
     */
    public void setZero()
    {
        mNanoDelta = 0;
    }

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
     * @see #toHmsString(long, long)
     *
     * @return String form of value converted to HH:MM:SS.ss format.
     *
     ***********************************************************************
     */
    public String toHmsString()
    {
        return toHmsString(mNanoDelta);
    } /* toHmsString */

    /**
     * Static method to obtain the value in HH:MM:SS.ss string format.
     *
     * @see #toHmsString(long, long)
     *
     * @param nanoSecs Number of nano-seconds to convert.
     * @return String form of value converted to seconds.
     *
     ***********************************************************************
     */
    public static String toHmsString(long nanoSecs)
    {
        return toHmsString(0, nanoSecs);
    } /* toHmsString */

    /**
     * Static method to convert a combination seconds plus nano-seconds
     * into an HH:MM:SS.ss string format.
     *
     * <ul>
     *   <li>The ".ss" will not be shown when not needed.</li>
     *   <li>The HH value will expand as needed and may not be understandable
     *       for values larger than a couple of days (48 hours).</li>
     *   <li>A dash '-' prefix will appear if the total value is negative.</li>
     * </ul>
     *
     * Since both values are signed, the expectation is that the value
     * to be represented is (secs + nanoSecs).  This is natural when
     * both are either positive or negative.  However, when the signs
     * differ, with neither equal to zero, the result my not be be as
     * expected.
     *
     * <p>
     *
     * Note that this is useful for representing {@link java.time.Duration}
     * values by passing (duration.getSeconds(), duration.getNanos())
     *
     * </p>
     * @param secs Number of seconds to convert.
     * @param nanoSecs Number of nano-seconds to convert.
     * @return String form of total.
     *
     ***********************************************************************
     */
    public static String toHmsString(long secs, long nanoSecs)
    {
        StringBuilder buff = new StringBuilder();

        // adjust the magnitude of nanoSecs if needed
        if (NANO_SECONDS_PER_SECOND < Math.abs(nanoSecs))
        {
            // The following creates a sum with correct sign.
            // Must keep in mind that possibly abs(deltaSecs) > abs(secs)
            long deltaSecs = nanoSecs / NANO_SECONDS_PER_SECOND;

            secs += deltaSecs;
            nanoSecs -= deltaSecs * NANO_SECONDS_PER_SECOND;
        }
        // Now abs(nanoSecs) < NANO_SECONDS_PER_SECOND

        if ((0 < secs) && (0 > nanoSecs))
        {
            // positive secs and negative nanos
            secs -= 1;
            nanoSecs += NANO_SECONDS_PER_SECOND; // now positive
            // even if seconds is zero, overall sign is positive
        }
        else if ((0 > secs) && (0 < nanoSecs))
        {
            // negative secs and positive nanos
            secs += 1;
            nanoSecs = NANO_SECONDS_PER_SECOND - nanoSecs;
            // positive nanoSecs is guaranteed at this point

            if (0 > secs)
            {
                secs = -secs;
                buff.append("-");
            }
        }
        else if ((0 > nanoSecs) || (0 > secs)) // different signs caught above
        {
            // consider both negative, so output sign and invert.
            buff.append("-");
            secs = -secs;
            nanoSecs = -nanoSecs;
        }

        long rem = secs;
        long hours = rem / SECONDS_PER_HOUR;
        rem = rem - (hours *  SECONDS_PER_HOUR);

        long mins = rem / SECONDS_PER_MINUTE;
        rem -= (mins * SECONDS_PER_MINUTE);

        buff.append(zeroPadStr(2, hours));
        buff.append(":");
        buff.append(zeroPadStr(2, mins));
        buff.append(":");
        buff.append(zeroPadStr(2, rem));

        if (0 < nanoSecs)
        {
            String fracStr = zeroPadStr(9, nanoSecs);
            int lastLoc = fracStr.length();
            char ch = '0';

            // remove trailing zeros
            do
            {
                --lastLoc;
                ch = fracStr.charAt(lastLoc);
            } while ('0' == ch);

            // lastLoc was decremented once too many times
            ++lastLoc;

            buff.append(".");
            buff.append(fracStr.substring(0, lastLoc));
        }
        return buff.toString();
    } /* toHmsString */

    /*
    public String toVerboseString()
    {
    } /* toVerboseString */

    /**
     * Produces a string representing a given long value with leading zeros
     * to a minimum length.
     *
     * @param minWidth Minimum number of digits needed in the result.
     * @param val Value to convert to padded string.
     *
     * @return Resulting string with any needed padding.
     *
     ***********************************************************************
     */
    private static  String zeroPadStr(int minWidth, long val)
    {
        String valStr =
            ((0 > val) ? Long.toString(-val) : Long.toString(val));
        int padCnt = minWidth - valStr.length();
        StringBuilder buff = new StringBuilder();

        if (0 > val)
        {
            --padCnt;
            buff.append("-");
        }
        if (0 < padCnt)
        {
            for (int i = 0; i < padCnt; ++i)
            {
                buff.append("0");
            }
        }
        buff.append(valStr);
        return buff.toString();
    } /* zeroPad */
}
