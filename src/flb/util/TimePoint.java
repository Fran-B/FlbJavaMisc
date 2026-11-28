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

/**
 * Object to manage a point in time.
 *
 * This object represents a "point in time" reference that can be used
 * when measuring execution durations independent of date and
 * time-of-day.  It has no relation to time-of-day and therefore has
 * no such string representation.
 *
 ***************************************************************************
 */
public class TimePoint
{
    private long mNanoSecVal = 0;

    /**
     * Default constructor for class TimePoint
     *
     * Captures the point in time when it is created.
     *
     ***********************************************************************
     */
    public TimePoint()
    {
        setNow();
    } /* TimePoint */

    /**
     * Determines the difference between this time point and the current
     * point in time.
     *
     * @return The equivalent of (now - this)
     *
     ***********************************************************************
     */
    public DeltaNanoSecs getElapsedTime()
    {
        return new DeltaNanoSecs(System.nanoTime() - mNanoSecVal);
    } /* getElapsedTime */

    /**
     * Updates this TimePoint to the current point in time.
     *
     ***********************************************************************
     */
    public void setNow()
    {
        mNanoSecVal = System.nanoTime();
    } /* setNow */

    /**
     * Obtains this value as a long number of nano-seconds converted to string
     *
     * @return String containing this value as a long number of nano-seconds
     *
     ***********************************************************************
     */
    public String toString()
    {
        return Long.toString(mNanoSecVal);
    } /* toString */

    /**
     * Obtains this value as a long number of nano-seconds converted to string
     * and right-justified within a minimum column width.
     *
     * @param minWidth Minimum number of characters in returned string.
     *
     * @return String containing this value as a long number of nano-seconds
     *
     ***********************************************************************
     */
    public String toString(int minWidth)
    {
        String result = this.toString();
        if (result.length() < minWidth)
        {
            StringBuilder buff = new StringBuilder();
            int delta = minWidth - result.length();
            for (int i = 0; i < delta; ++i)
            {
                buff.append(' ');
            }
            buff.append(result);
            result = buff.toString();
        }
        return result;
    } /* toString */

    /**
     * Obtains this value in string form formatted as HH:MM:SS.s
     *
     * @return String containing this value in HMS format.
     *
     * @see DurationStrings#toHmsString(long) DurationStrings.toHmsString(long) for details
     *
     ***********************************************************************
     */
    public String toHmsString()
    {
        return DurationStrings.nanosToHmsString(mNanoSecVal);
    } /* toString */
}
