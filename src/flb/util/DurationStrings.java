/**
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20261113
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

/**
 * Interface collection of static methods for dealing with "duration"
 * strings.
 *
 ***************************************************************************
 */
public interface DurationStrings extends DurationConstants
{

    /**
     * Static method to obtain the value in HH:MM:SS.ss string format.
     *
     * @see #toHmsString(long, long)
     *
     * @param secs Double number of seconds to convert.
     * @return String form of value converted to formatted string.
     *
     ***********************************************************************
     */
    public static String secsToHmsString(double secs)
    {
        double wholeSecs = Math.floor(secs);
        double nanoSecs = (secs - wholeSecs) * NANO_SECONDS_PER_SECOND;

        return toHmsString(
            Double.valueOf(wholeSecs).longValue(),
            Double.valueOf(nanoSecs).longValue());
    } /* secsToHmsString */

    /**
     * Method that produces a floating-point string representation of a
     * time-span in seconds with appropriate units.
     *
     * This always returns a float representation with appropriate units by
     * calling {@link #secsToString(double,boolean)} with second
     * parameter false.
     *
     * @param secs Number of seconds to format.
     *
     * @return String containing the given number of seconds formatted in
     *      a manner for easy hunman understanding.
     *
     ***********************************************************************
     */
    public static String secsToString(double secs)
    {
        return secsToString(secs, false);
    } /* secsToString */

    /**
     * Method that produces a floating-point string representation of a
     * time-span in seconds either in HH:MM:SS.s format or with appropriate
     * units.
     *
     * When requested, an HH:MM:SS.ss format will be used for values between
     * one minute and two days.  Otherwise a floating-point representation
     * will be used followed by the appropriate units.
     *
     * @param secs Number of seconds to format.
     * @param useHms Set true to have values between one minute and two days
     *      formatted as HH:MM:SS.ss without units.
     *
     * @return String containing the given number of seconds formatted in
     *      a manner for easy hunman understanding.
     *
     ***********************************************************************
     */
    public static String secsToString(double secs, boolean useHms)
    {
        String result = null;
        double posSecs = Math.abs(secs);
        if (useHms
            && ((SECONDS_PER_DAY * 2.0) > posSecs) // <two days
            && (DurationConstants.SECONDS_PER_MINUTE < posSecs) // >one min
            )
        {
            result = secsToHmsString(secs);
        }
        else if ((DurationConstants.SECONDS_PER_DAY * 10.0) < posSecs)
        {
            // Use weeks or years because too many days
            if ((SECONDS_PER_WEEK * WEEKS_PER_AVERAGE_YEAR * 1.5) < posSecs)
            {
                // Use years
                result =
                    Formatting.formatDbl(secs / SECONDS_PER_AVERAGE_YEAR, 2)
                    + " years";
            }
            else
            {
                // Use weeks
                result =
                    Formatting.formatDbl(
                        secs / DurationConstants.SECONDS_PER_WEEK, 2)
                    + " weeks";
            }
        }
        else if ((DurationConstants.SECONDS_PER_DAY * 1.5) < posSecs)
        {
            // use days because too many hours
            result =
                Formatting.formatDbl(
                    secs / DurationConstants.SECONDS_PER_DAY, 2)
                + " days";
        }
        else if ((DurationConstants.SECONDS_PER_HOUR * 1.5) < posSecs)
        {
            // use hours because too many minutes
            result =
                Formatting.formatDbl(
                    secs / DurationConstants.SECONDS_PER_HOUR, 2)
                + " hrs";
        }
        else if ((DurationConstants.SECONDS_PER_MINUTE * 1.5) < posSecs)
        {
            // use minutes because too many seconds
            result =
                Formatting.formatDbl(
                    secs / DurationConstants.SECONDS_PER_MINUTE, 2)
                + " min";
        }
        else if (0.999 <= posSecs) // avoid 1000.000 mSec
        {
            // use seconds because too many for fractional units
            result = Formatting.formatDbl(secs, 3) + " sec";
        }
        else
        {
            // smaller than one seconds; determine part
            double posNanos = posSecs * NANO_SECONDS_PER_SECOND;

            if (DurationConstants.NANO_SECONDS_PER_MILLI_SECOND <= posNanos)
            {
                // use milli-seconds
                result =
                    Formatting.formatDbl(
                        secs * DurationConstants.MILLI_SECONDS_PER_SECOND, 3)
                    + " mSec";
            }
            else if (DurationConstants.NANO_SECONDS_PER_MICRO_SECOND <= posNanos)
            {
                // use micro-seconds
                result =
                    Formatting.formatDbl(
                        secs * DurationConstants.MICRO_SECONDS_PER_SECOND, 3)
                    + " uSec";
            }
            else
            {
                // use nano-seconds
                result =
                    Long.toString(Double.valueOf(
                        secs * DurationConstants.NANO_SECONDS_PER_SECOND)
                                  .longValue())
                    + " nSec";
            }
        }
        return result;

    } /* secsToString */

    /**
     * Static method to convertts a number of nano-seconds into an
     * HH:MM:SS.ss string format.
     *
     * @see #toHmsString(long, long)
     *
     * @param nanoSecs Number of nano-seconds to convert.
     * @return String form of value converted to formatted string.
     *
     ***********************************************************************
     */
    public static String nanosToHmsString(long nanoSecs)
    {
        return toHmsString(0, nanoSecs);
    } /* nanosToHmsString */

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

        buff.append(Formatting.zeroPfxNumStr(2, hours));
        buff.append(":");
        buff.append(Formatting.zeroPfxNumStr(2, mins));
        buff.append(":");
        buff.append(Formatting.zeroPfxNumStr(2, rem));

        if (0 < nanoSecs)
        {
            String fracStr = Formatting.zeroPfxNumStr(9, nanoSecs);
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
}
