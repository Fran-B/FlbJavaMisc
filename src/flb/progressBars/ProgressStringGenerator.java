/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author FLB
 * @since 20260705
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

import java.util.function.Function;
import java.util.Objects;

import flb.util.Formatting;

/**
 * Interface for an object that generates a string based on "progress"
 * information.
 *
 * A {@link javax.swing.JProgressBar} provides the ability for a string to
 * be overlayed on the progress bar.  A {@link javax.swing.ProgressMonitor}
 * supports a "note" that can be changed over time.  This package also has a
 * {@link ProgressIndicator} that supports both of those capabilities.
 *
 * <p>
 *
 * This interface allows for automatically generating a string based on the
 * current progress value and the allowed range of values.  It is a
 *
 * {@link FunctionalInterface functional interface} whose functional method
 * is {@link #genString}.
 *
 * </p>
 ***************************************************************************
 */
@FunctionalInterface
public interface ProgressStringGenerator
{
    /**
     * Returns a composed function that first applies this function to its
     * input, and then applies the {@code after} function to the result.
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param after The function to apply after this function is applied.
     *
     * @return A composed function that first applies this function and then
     *      applies the {@code after} function.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public default ProgressStringGenerator andThen(
        Function<String, String> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return (a,b,c) -> after.apply(genString(a,b,c));
    } /* andThen */

    /**
     * Generates a string based on current progress within a range.
     *
     * @param min Minimum value of the progress range.
     * @param max Maximum value of the progress range.
     * @param prog Current progress value within the progress range.
     *
     * @return String generated from the given parameters.
     *
     ***********************************************************************
     */
    public String genString(int min, int max, int prog);

    /*
     * Note that extra-large values overflow int so care is needed.
     */
    /**
     * {@link ProgressStringGenerator} that generates a string containing an
     * integer percent complete.
     *
     ***********************************************************************
     */
    public static ProgressStringGenerator PercentInt =
        (a,b,c)->Long.toString(
            (((long)100) * ((long)(c - a))) / ((long)(b - a))) + '%';

    /**
     * {@link ProgressStringGenerator} that generates a string containing
     * percent complete with one decimal place.
     *
     ***********************************************************************
     */
    public static ProgressStringGenerator Percent1 =
        (a,b,c)->Formatting.formatDbl(
            Math.abs( (100.0 * ((double)(c - a))) / ((double)(b - a)) ),
            1) + '%';

    /**
     * {@link ProgressStringGenerator} that generates a string containing
     * percent complete with two decimal places.
     *
     ***********************************************************************
     */
    public static ProgressStringGenerator Percent2 =
        (a,b,c)->Formatting.formatDbl(
            Math.abs( (100.0 * ((double)(c - a))) / ((double)(b - a)) ),
            2) + '%';

    /**
     * {@link ProgressStringGenerator} that generates a string containing
     * only the remaining number of progress steps.
     *
     * A likely use for this would be to extend it using something like:
     *
     * <pre>{@code     (a,b,c)->RemProgress(a,b,c).andThen((t)->t + " remaining.");}</pre>
     *
     ***********************************************************************
     */
    public static ProgressStringGenerator RemProgress =
        (a,b,c)->Integer.toString(b - c);
}
