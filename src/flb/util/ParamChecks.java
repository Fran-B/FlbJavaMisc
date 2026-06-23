/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260225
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
 * Provider of utilty methods for checking parameters.
 *
 * This interface consists of static utility methods for operating on
 * checking parameter values before operation.
 *
 ***************************************************************************
 */
public interface ParamChecks
{
    /**
     * Checks that a given integer argument is not negative throwing an
     * exception when it is negative.
     *
     * The message in the exception will be of the form:
     * <pre>{@code     "'valId' must not be negative"}</pre>
     * Where the given {@code valId} is substituted where indicated.
     *
     * <p>
     *
     * This method is designed primarily for doing parameter validation in
     * methods and constructors, as demonstrated below:
     *
     * </p>
     * <pre>{@code     public Foo(int count) {
     *        this.count = Objects.requireNonNegative(count, 'count');
     *        }}</pre>
     *
     * @param val Integer value to check.
     * @param valId String used to identify the value in the exception.
     *
     * @return The value checked.
     *
     * @throws IllegalArgumentException when {@code val} is not negative.
     *
     ***********************************************************************
     */
    public static int requireNonNegative(int val, String valId)
        throws IllegalArgumentException
    {
        if (0 > val)
        {
            throw new IllegalArgumentException(
                "'"
                + valId
                + "' must not be negative.");
        }
        return val;
    } /* requireNonNegative */

    /**
     * Checks that a given integer argument is greater than zero throwing an
     * exception when it is not.
     *
     * The message in the exception will be of the form:
     * <pre>{@code     "'valId' must be greater than zero."}</pre>
     * Where the given {@code valId} is substituted where indicated.
     *
     * <p>
     *
     * This method is designed primarily for doing parameter validation in
     * methods and constructors, as demonstrated below:
     *
     * </p>
     * <pre>{@code     public Foo(int count) {
     *        this.count = Objects.requireGTZero(count, 'count');
     *        }}</pre>
     *
     * @param val Integer value to check.
     * @param valId String used to identify the value in the exception.
     *
     * @return The value checked.
     *
     * @throws IllegalArgumentException when {@code val} is not greater than
     *      zero.
     *
     ***********************************************************************
     */
    public static int requireGTZero(int val, String valId)
    {
        if (0 >= val)
        {
            throw new IllegalArgumentException(
                "'"
                + valId
                + "' must be greater than zero.");
        }
        return val;
    } /* requireGEZero */

}
