/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260117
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
import java.util.Objects;

/*
Interface BiFunction<T,U,R>

Type Parameters:
T - the type of the first argument to the function
U - the type of the second argument to the function
R - the type of the result of the function

Methods:
    default <V> BiFunction<T,U,V> andThen(
        Function<? super R,? extends V> after)
 
        Returns a composed function that first applies this function
        to its input, and then applies the after function to the
        result.

    R apply(T t, U u)
        Applies this function to the given arguments.

----------------------------------------------------------------
public interface BinaryOperator<T> extends BiFunction<T,T,T>
----------------------------------------------------------------

public interface DoubleBinaryOperator
    double applyAsDouble(double left, double right)
        Applies this operator to the given operands.

----------------------------------------------------------------
Want Bi-Function with andThen(R,V) but which argument profile?

    byte applyAsByte(byte, byte) // binary?
    R apply(byte, byte); // almost binary

    // but how to deal with either of?

    R apply(byte, T);
    R apply(T, byte);

Expanding ByteFunction<R> = Function<T,R> with T=byte

requires:

    default <V> Function<T,V> andThen(Function<? super R,? extends V> after)
        Returns a composed function that first applies this function
        to its input, and then applies the after function to the
        result.

    ?default <V> Function<byte,V> andThen(Function<? super R,? extends V> after)
        basically returns:
        ByteFunction{ V apply(byte);
        so
    default <V> ByteFunction<V> andThen(Function<? super R,? extends V> after)


    R apply(T t)
        Applies this function to the given argument.

    R apply(byte t)


    default <V> Function<V,R> compose(Function<? super V,? extends T> before)
        Returns a composed function that first applies the before
        function to its input, and then applies this function to the
        result.

    ?default <V> Function<V,R> compose(Function<? super V,? extends byte> before)
        requires:
        byte before(V);
        therefore define:
        interface ByteTransformFunction<T> { byte apply(T); }
        so
    default <V> Function<V,R> compose(ByteTransformFunction<? super V> before)
        
        

    static <T> Function<T,T> identity()
        Returns a function that always returns its input argument.

    ?static byte identity()


 */

/**
 * Represents a function that accepts two primitive byte arguments and
 * produces a result. This is the two-arity specialization of
 *
 * {@link java.util.function.Function}.  
 *
 * <p>
 *
 * This is a {@link FunctionalInterface} whose functional method is 
 * {@link #apply}.  
 * 
 * @param <R> The type of the result of the function.
 *
 * @see java.util.function.BiFunction
 * @see ByteFunction
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface ByteBiFunction<R>
{
    /**
     * Returns a composed function that first applies this function to its
     * input, and then applies the {@code after} function to the result.
     *
     * @param <V> The type of output of the after function, and of the
     *      composed function.
     *
     * @param after The {@link Function} to apply after this function is
     *      applied.
     *
     * @return A composed {@link ByteBiFunction} that first applies this
     *      function and then applies the {@code after} function.
     *
     * @throws NullPointerException When {@code after} is null
     *
     ***********************************************************************
     */
    public default <V> ByteBiFunction<V> andThen(
        Function<? super R,? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return (t,u) -> after.apply(apply(t,u));
    } /* andThen */

    /**
     * Applies this function to the given argument.
     *
     * @param left The first function argument
     *
     * @param right The second function argument
     *
     * @return The function result.
     *
     ***********************************************************************
     */
    public R apply(byte left, byte right);
}
