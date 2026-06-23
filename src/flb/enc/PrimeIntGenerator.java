/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240105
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
package flb.enc;

import java.util.LinkedList;
import java.util.List;

import flb.util.Recorder;

/**
 * Prime Number Generator
 *
 * This will generate a list of prime numbers greater that 2 and less than a
 * given limit.
 *
 ***************************************************************************
 */
public interface PrimeIntGenerator
{
    /** Largest value alowed to use as a limit. */
    public static final int MAX_LIMIT = ((int) -1) >>> 1;

    /**
     * Generates a list of prime numbers less than or equal to a given limit
     * value.
     *
     * @param limit Maximum value that the returned list is allowed to
     *      contain.
     *
     * @return List of prime integers starting with 3.
     *
     * @throws IllegalArgumentException when limit is less than 3 or greater
     *      than MAX_LIMIT.
     *
     ***********************************************************************
     */
    public static List<Integer> generatePrimes(int limit)
        throws IllegalArgumentException
    {
        List<Integer> result = new LinkedList<Integer>();
        boolean verbose = false;

        if ((3 > limit) || (MAX_LIMIT < limit))
        {
            throw new IllegalArgumentException(
                "Max prime limit of "
                + Integer.toString(limit)
                + " is not allowed");
        }
        result.add(3);

        for (int i = 5; (i <= limit) && (0 < i); i += 2)
        {
            int maxFactor = (int)(Math.sqrt(i) + 0.5);
            boolean notFound = true;

            for (int j = 0; notFound && (result.get(j) <= maxFactor); ++j)
            {
                if (0 == (i % result.get(j)))
                {
                    notFound = false;
                }
            }
            if (notFound)
            {
                result.add(i);
            }
            if (verbose)
            {
                if (1 == (i % 1048576))
                {
                    System.out.println("; " + Integer.toString(i));
                }
                else if (1 == (i % 16384))
                {
                    System.out.print(".");
                }

            }
        }
        if (verbose)
        {
            System.out.println("");
        }
        return result;

    } /* generatePrimes */

    /**
     * Generates a list of prime numbers less than or equal to a given limit
     * value while allowing for reporting detected prime numbers as they are
     * found.
     *
     * This allows the detected prime numbers to be reported to a progress
     * bar or other external object.
     *
     * @param limit Maximum value that the returned list is allowed to
     *      contain.
     *
     * @param recorder Recorder to use for reporting integers determined to
     *      be prime.
     *
     * @return List of prime integers starting with 3.
     *
     * @throws IllegalArgumentException when limit is less than 3 or greater
     *      than MAX_LIMIT.
     *
     * @param <T> Type of value returned by the given {@link Recorder}.
     *
     ***********************************************************************
     */
    public static <T> List<Integer> generatePrimes(
        int limit, Recorder<T,Integer> recorder)
        throws IllegalArgumentException
    {
        List<Integer> result = new LinkedList<Integer>();
        result.add(3); // first known useful prime

        Recorder<T,Integer> updater =
            new Recorder<>()
            {
                private final Recorder<T,Integer> mForwarder = recorder;

                @Override
                public T record(Integer val)
                {
                    result.add(val);
                    return mForwarder.record(val);
                }
            };
        // Next known prime is 5 so start with that for extension
        generateMorePrimes(5, limit, result, updater, false);

        return result;

    } /* generatePrimes */

    /**
     * Generates prime numbers beyond a given value and less than or equal
     * to a given limit value.
     *
     * <br/><b>Note</b> that the provided {@code primeList} must be ordered
     * lowest to highest, starting with {@code 3}, and the highest value in
     * the list must be greater than or equal to the square-root of the
     * given {@code limit} value.
     *
     * @param first Minimum value that the returned list is allowed to
     *      contain.
     *
     * @param limit Maximum value that the returned list is allowed to
     *      contain.
     *
     * @param primeList {@link List} or {@link Integer} prime numbers
     *      previously generated.
     *
     * @param recorder Recorder to use for reporting integers tested or
     *      determined to be prime as chosen by the "recordAll" parameter.
     *
     * @param recordAll Set true to have all tested values to be recorded,
     *      false to record only prime numbers found.
     *
     * @return List of prime integers starting with first prime value found
     *      greater than, or equal to, first.
     *
     * @throws IllegalArgumentException when limit is less than 3 or greater
     *      than MAX_LIMIT.
     *
     * @param <T> Type of value returned by the given {@link Recorder}.
     *
     ***********************************************************************
     */
    public static <T> List<Integer> generateMorePrimes(
        int first, int limit, List<Integer> primeList,
        Recorder<T,Integer> recorder, boolean recordAll)
        throws IllegalArgumentException
    {
        List<Integer> result = new LinkedList<Integer>();
        int start = first;

        if ((3 > limit) || (MAX_LIMIT < limit))
        {
            throw new IllegalArgumentException(
                "Max prime limit of "
                + Integer.toString(limit)
                + " is not allowed");
        }
        if (0 == (start % 2))
        {
            ++start;
        }
        for (int i = start; (i <= limit) && (0 < i); i += 2)
        {
            if (isPrime(i, primeList))
            {
                result.add(i);
                recorder.record(i);
            }
            else if (recordAll)
            {
                recorder.record(i);
            }
        }
        return result;

    } /* generateMorePrimes */

    /**
     * Determines if the given value it a prime number.
     *
     * @param val Value to check.
     *
     * @param primeList List of prime numbers, sorted smallet to largest, to
     *      use as divisors then checking the given value.
     *
     * @return True if the given value is a prime number, false if not.
     *
     * @throws NullPointerException when primeList is null.
     * @throws IndexOutOfBoundsException when primeList is empty.
     *
     * @throws IllegalArgumentException when the prime list does not contain
     *      a value greater than, or equal to, the square-root of the value
     *      being checked.
     *
     ***********************************************************************
     */
    public static boolean isPrime(int val, List<Integer> primeList)
    {
        int maxFactor = (int)(Math.sqrt(val) + 0.1);
        /*
         * Odd values must start true because loop only detects false
         */
        boolean looksPrime = (0 != (val % 2));
        //System.out.print("ip(" + Integer.toString(val) + "), mf=" + Integer.toString(maxFactor));

        if (primeList.get(primeList.size() - 1) < maxFactor)
        {
            throw new IllegalArgumentException(
                "Last member of prime-list is less than "
                + Integer.toString(maxFactor));
        }
        for (int j = 0; looksPrime && (primeList.get(j) <= maxFactor); ++j)
        {
            if (0 == (val % primeList.get(j)))
            {
                looksPrime = false;
            }
            /* ***
            if (looksPrime)
            {
                System.out.print(".");
            }
            else
            {
                System.out.print(":");
            }// *** */
        }
        //System.out.println("->" + (looksPrime ? "T" : "F"));
        return looksPrime;

    } /* isPrime */
}
