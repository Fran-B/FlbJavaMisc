/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250126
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
 * Interface of Duration conversion constants.
 *
 * This is simply a list of public constants.  An int is used for all but
 * small values, less than 100.
 *
 * Working in milli-seconds, a positive integer value (31 bits) can contain
 * a slightly more than 596 hours, or 24 days.
 *
 * Working in micro-seconds, a positive integer value cannot hold much more
 * than 35 minutes.
 *
 * Therefore, integers are not used to hold more than "milli-seconds per
 * week" or "micro-seconds per minute".
 *
 * Working in nano-seconds a "long integer" can contain more than a year.
 * Therefore, a long is used for MICRO_SECONDS_PER_HOUR and greater, as
 * well as NANO_SECONDS_PER_MILLI_SECOND and greater.
 *
 * <p>
 *
 * <b>Note</b> that when is comes to representing a year, a double is used
 * since the average year contains 365.25 days.
 *
 * </p>
 **************************************************************************
 */
public interface DurationConstants
{
    /* *
     * @name Base_Constants
     *
     ***********************************************************************
     *@{
     */
    /** Number of nano-seconds i a micro-second */
    public static int NANO_SECONDS_PER_MICRO_SECOND  = 1000;
    /** Number of micro-seconds in a milli-second */
    public static int MICRO_SECONDS_PER_MILLI_SECOND = 1000;
    /** Number of milli-seconds in a second */
    public static int MILLI_SECONDS_PER_SECOND       = 1000;

    /** Number of seconds in a minute */
    public static byte SECONDS_PER_MINUTE = 60;
    /** Number of minutes in an hour */
    public static byte MINUTES_PER_HOUR   = 60;
    /** Number of hours in a day */
    public static byte HOURS_PER_DAY      = 24;
    /** Number of days in a week */
    public static byte DAYS_PER_WEEK      = 7;
    /*
     ***********************************************************************
     */ ///@}

    /* *
     * @name Simple_Int_Constants
     *
     * Working in milli-seconds, a positive integer value (31 bits)
     * can contain a bit more than 596 hours, or 24 days.
     *
     * Working in micro-seconds, a positive integer value cannot hold
     * much more than 35 minutes.
     *
     * Therefore, integers are not used to hold more than
     * "milli-seconds per week" or "micro-seconds per minute".
     *
     ***********************************************************************
     *@{
     */
    /** Number of seconds in an hour */
    public static int SECONDS_PER_HOUR = SECONDS_PER_MINUTE * MINUTES_PER_HOUR;
    /** Number of seconds in a day */
    public static int SECONDS_PER_DAY  = SECONDS_PER_HOUR * HOURS_PER_DAY;
    /** Number of sceonds in a week */
    public static int SECONDS_PER_WEEK = SECONDS_PER_DAY * DAYS_PER_WEEK;

    /** Number of minutes in a day */
    public static int MINUTES_PER_DAY  = MINUTES_PER_HOUR * HOURS_PER_DAY;
    /** Number of minutes in a week */
    public static int MINUTES_PER_WEEK = MINUTES_PER_DAY * DAYS_PER_WEEK;

    /** Number of hours in a week */
    public static int HOURS_PER_WEEK = HOURS_PER_DAY * DAYS_PER_WEEK;

    /** Number of milli-seconds in a minute */
    public static int MILLI_SECONDS_PER_MINUTE =
        MILLI_SECONDS_PER_SECOND * SECONDS_PER_MINUTE;
    /** Number of milli-seconds in an hour */
    public static int MILLI_SECONDS_PER_HOUR =
        MILLI_SECONDS_PER_MINUTE * MINUTES_PER_HOUR;
    /** Number of milli-seconds in a day */
    public static int MILLI_SECONDS_PER_DAY  =
        MILLI_SECONDS_PER_HOUR * HOURS_PER_DAY;
    /** Number of milli-seconds in a week */
    public static int MILLI_SECONDS_PER_WEEK =
        MILLI_SECONDS_PER_DAY * DAYS_PER_WEEK;

    /** Number of micro-seconds in a second */
    public static int MICRO_SECONDS_PER_SECOND =
        MICRO_SECONDS_PER_MILLI_SECOND * MILLI_SECONDS_PER_SECOND;
    /** Number of micro-seconds in a minute */
    public static int MICRO_SECONDS_PER_MINUTE =
        MICRO_SECONDS_PER_SECOND * SECONDS_PER_MINUTE;

    /*
     ***********************************************************************
     */ ///@}

    /* *
     * @name Long_Constants
     *
     * Working in nano-seconds a "long integer" can hold more than a years
     * worth so all should be good enough.
     *
     ***********************************************************************
     *@{
     */
    /** Number of micro-seconds in an hour */
    public static long MICRO_SECONDS_PER_HOUR =
        MICRO_SECONDS_PER_MINUTE * MINUTES_PER_HOUR;
    /** Number of micro-seconds in a day */
    public static long MICRO_SECONDS_PER_DAY  =
        MICRO_SECONDS_PER_HOUR * HOURS_PER_DAY;
    /** Number of micro-seconds in a week */
    public static long MICRO_SECONDS_PER_WEEK =
        MICRO_SECONDS_PER_DAY * DAYS_PER_WEEK;

    /** Number of nano-seconds in a milli-second */
    public static long NANO_SECONDS_PER_MILLI_SECOND =
        ((long)NANO_SECONDS_PER_MICRO_SECOND)
        * ((long)MICRO_SECONDS_PER_MILLI_SECOND);
    /** Number of nano-seconds in a second */
    public static long NANO_SECONDS_PER_SECOND =
        NANO_SECONDS_PER_MILLI_SECOND * MILLI_SECONDS_PER_SECOND;

    /** Number of nano-seconds in a minute */
    public static long NANO_SECONDS_PER_MINUTE =
        NANO_SECONDS_PER_SECOND * SECONDS_PER_MINUTE;
    /** Number of nano-seconds in an hour */
    public static long NANO_SECONDS_PER_HOUR =
        NANO_SECONDS_PER_MINUTE * MINUTES_PER_HOUR;
    /** Number of nano-seconds in a day */
    public static long NANO_SECONDS_PER_DAY =
        NANO_SECONDS_PER_HOUR * HOURS_PER_DAY;
    /** Number of nano-seconds in a week */
    public static long NANO_SECONDS_PER_WEEK =
        NANO_SECONDS_PER_DAY * DAYS_PER_WEEK;

    /*
     ***********************************************************************
     */ ///@}

    /* *
     * @name Double_Constants
     *
     * Working in years requires the concept of an "average year" in order
     * to cleanly account for leap-years.  Therefore, double values are
     * used.
     *
     * <p>
     *
     * <b><u>Note</u>:</b> These constants should not be used for
     * manipulating dates. They are intended to be used only when
     * approximating a duration in terms of a number of weeks or years.
     *
     * </p>
     ***********************************************************************
     *@{
     */
    /** Average number of days in a year */
    public static double DAYS_PER_AVERAGE_YEAR = 365.25;

    /** Average number of weeks in a year */
    public static double WEEKS_PER_AVERAGE_YEAR =
        DAYS_PER_AVERAGE_YEAR / DAYS_PER_WEEK;

    /** Average number seconds in a year */
    public static double SECONDS_PER_AVERAGE_YEAR  =
        SECONDS_PER_DAY * DAYS_PER_AVERAGE_YEAR;

    /*
     ***********************************************************************
     */ ///@}
}
