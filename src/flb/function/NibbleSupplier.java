/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260213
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
package flb.function;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.LinkedList;
import java.util.Objects;

/**
 * Function that takes numeric input from a {@link Supplier} and divides
 * each value into a sequence of nibbles, most significant nibble first,
 * thus converting it into a nibble-supplier that returns a Byte.
 *
 * <p>
 *
 * This takes a value from a given numeric {@link Supplier}, on demand, and
 * divides it into the chosen number of nibbles, then stores those in a list
 * of byte values that is uses for output.
 *
 * </p><p>
 *
 * <b>Note</b> that when the given {@link Supplier} returns null, this
 * function returns a single null, not a null for each nibble said null is
 * supposed to be divided into.  That is because null is not expected to be
 * a normal supply value, but rather a signal that the supply has been
 * exhausted.
 *
 * </p>
 *
 * @todo Add constructor flag to cause null to produce multiple null values.
 *
 * @param <T> Type of {@link Number} the given {@link Supplier} provides.
 *
 ***************************************************************************
 */
public class NibbleSupplier<T extends Number> implements Supplier<Byte>
{
    private final Supplier<T> mInput;
    private final LinkedList<Byte> mNibbleList = new LinkedList<>();
    private final int mNibbleCount;

    /**
     * Constructor for class NibbleSupplier
     *
     * @param input {@link Supplier} of input to this supplier.
     *
     * @param nibbleCount Number of nibbles to extract from each value
     *      gotten from {@code input}.
     *
     * @throws IllegalArgumentException When {@code input} is null.
     * @throws NullPointerException When {@code nibbleCount} is zero or
     *      negative.
     *
     ***********************************************************************
     */
    public NibbleSupplier(Supplier<T> input, int nibbleCount)
        throws IllegalArgumentException, NullPointerException
    {
        mInput = Objects.requireNonNull(input, "'input' must not be null.");

        if (0 >= nibbleCount)
        {
            throw new IllegalArgumentException(
                "'nibbleCount' must be greater than zero; not "
                + Integer.toString(nibbleCount));
        }
        mNibbleCount = nibbleCount;
    } /* NibbleSupplier */

    /**
     * Returns a composed {@link Supplier} function that passes the output
     * of this function as input to the {@code after} function then returns
     * its result.
     *
     * Note that when this function returns {@code null} that is what it
     * passes to {@code after}, so the {@code after} function needs to be
     * able to handle that.
     *
     * <p>
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param <V> The type of output of the {@code after} function, and of
     *      the composed function.
     *
     * @param after The function to apply after this function is applied.
     *
     * @return A composed {@link Supplier} function that first applies this
     *      function and then applies the {@code after} function.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public <V> Supplier<V> andThen(
        Function<? super Byte, ? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return () -> after.apply(get());
    } /* andThen */

    /**
     * Returns a composed {@link Supplier} function that passes the output
     * of this function, when it is not null, as input to the {@code after}
     * function then returns its result.
     *
     * Note that when this function returns {@code null}, the composed
     * function will also return {@code null}.
     *
     * <p>
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param <V> The type of output of the {@code after} function, and of
     *      the composed function.
     *
     * @param after The function to apply after this function is applied.
     *
     * @return A composed {@link Supplier} function that first applies this
     *      function and then applies the {@code after} function.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public <V> Supplier<V> andThenWhenNotNull(
        Function<? super Byte, ? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return () -> {
            V result = null;
            Byte val = get();
            if (null != val)
            {
                result = after.apply(val);
            }
            return result;
        };
    } /* andThenWhenNotNull */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public Byte get()
    {
        Byte result = null;

        if (mNibbleList.isEmpty())
        {
            T inVal = mInput.get();
            if (null != inVal)
            {
                long val = inVal.longValue();
                for (int i = 0; i < mNibbleCount; ++i)
                {
                    /*
                     * List started empty so add low-order nibble(s) as first
                     * so high-order (lasr added) nibble ends up at front.
                     */
                    mNibbleList.addFirst((byte)(val & 0x000F));
                    val = val >>> 4;  // move next nibble to low-end
                }
            }
        }
        if (!mNibbleList.isEmpty())
        {
            result = mNibbleList.removeFirst();
        }
        return result;
    } /* get */
}
