/**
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
 ***************************************************************************
 */
package flb.seq;

/**
 * Object that implements a general Linear Congruential Generator (LCG) for
 * positive Integer values.
 *
 * <p>
 *
 * A Linear Congruential Generator implements the equation:<br/>
 * <code>&nbsp;&nbsp;&nbsp;&nbsp;
 *
 *     X[n+1] = ((P1*X[n]) + P2) mod Rng
 *
 * </code><br/>
 *
 * The intended use is to produce a sequence of pseudo-random values.
 * Thus it would be expected to generate a sequence of values between
 * zero and (Rng-1) inclusive.
 *
 * </p><p>
 *
 * The implementation requires that at least P1, P2 and Rng be specified.
 * However, normally X[0] would also be accepted as an initial seed value.
 * The value of X[n] is the "seed" value for the [n+1] calculation.
 *
 * </p><p>
 *
 * Choice of parameters is important.  Close inspction of the equation
 * reveals that both P1 and P2 should be odd values.  Otherwise, when X[n]
 * becomes even, only even values will be input to the "mod" operation.
 *
 * </p><p>
 *
 * This generator uses all integers and provides for redefining X[n] after
 * instantiation or at any point during its use.  It also allows for an
 * optional "offset" to be applied to the returned result.  The "offset" can
 * be used to alter the generated sequence to provide values between
 * "offset" and (offset+Rng-1) inclusive.  This is useful when one wants to
 * generate negative values.  However, the effect of a non-zero offset must
 * be carefully considered when there is a need to apply a sub-range.
 *
 * </p><p>
 *
 * It is important to note that if generated "base" value is zero, then the
 * next X[n] will equal P2.  Therefore, if P2 is zero, then this generator
 * will stop generating new values at that point.  Applying a non-zero
 * offset will not solve this problem since the offset is applied after the
 * X[n]=X[n+1] assignment has occurred.
 *
 * </p><p>
 *
 * Another thing to consider is "value spacing" in that you want to use a P2
 * value that is also not too close to zero. That is because P2 is the value
 * that will follow a zero result.
 *
 * </p><p>
 *
 * <b>Note</b> that the SequenceBoundable-Integer implementation depends on
 * the parameter choices.  It will only function perfectly in the following
 * cases:
 *
 * </p>
 * <ul>
 *  <li>Choice of P2 and P2 generates every value in Range,</li>
 *  <li>or the starting "seed" is inside the sequence being generated.</li>
 * </ul>
 * <p>
 *
 * Otherwise, the end of the sequence will be defined "range" values have
 * been obtained since the start.
 *
 * </p><p>
 *
 * Thus the implementation will function even if P2 is zero.  When
 * that is the case, the iteration will just return a lot of zeros.
 *
 * </p><p>
 *
 * This implementation also allows the seed to be modified along the way
 * without altering the end-point of such an iteration.  Doing that will
 * also interfere with the definition of when the end-of-sequence has been
 * reached.  It would therefore be best to call {@link #setBoundary} after
 * calling {@link #reseed} when {@link SequenceBoundable} is being relied
 * upon.
 *
 * </p>
 ***************************************************************************
 */
public class LinearCongruentialGen
    implements Cloneable, SequenceBoundable<Integer>
{
    private final long mP1;
    private final long mP2;
    private final int mRng;
    private int mX;
    private int mOffset;
    private int mGenCount;
    private int mSeqEnd;
    private boolean mHaveNext = true;

    /**
     * Short constructor for class LinearCongruentialGen
     *
     * This "seeds" the generator with Zero and uses zero offset.
     *
     * @param p1 First equation parameter.  Normally a prime number.
     * @param p2 Second equation parameter.  Recommended to be an odd number.
     * @param rng Range parameter used in the equation.
     *
     * @throws IllegalArgumentException when inappropriate negative values
     *      are provided.
     *
     ***********************************************************************
     */
    public LinearCongruentialGen(
        int p1, int p2, int rng)
        throws IllegalArgumentException
    {
        this(p1, p2, rng, 0);

    } /* LinearCongruentialGen */

    /**
     * Full constructor for class LinearCongruentialGen with zero offset.
     *
     * @param p1 First equation parameter.  Normally a prime number.
     * @param p2 Second equation parameter.  Recommended to be an odd number.
     * @param rng Range parameter used in the equation.
     * @param x0 Initial value to use for X in the equation.
     *
     * @throws IllegalArgumentException when inappropriate negative values
     *      are provided.
     *
     ***********************************************************************
     */
    public LinearCongruentialGen(
        int p1, int p2, int rng, int x0)
        throws IllegalArgumentException
    {
        this(p1, p2, rng, x0, 0);

    } /* LinearCongruentialGen */

    /**
     * Full constructor for class LinearCongruentialGen
     *
     * @param p1 First equation parameter.  Normally a prime number.
     * @param p2 Second equation parameter.  Recommended to be an odd number.
     * @param rng Range parameter used in the equation.
     * @param x0 Initial value to use for X in the equation.
     * @param offset Value added to the LCG result by the {@link next} method.
     *      This is the only parameter that is allowed to be negative.
     *
     * @throws IllegalArgumentException when inappropriate negative values
     *      are provided.
     *
     ***********************************************************************
     */
    public LinearCongruentialGen(
        int p1, int p2, int rng, int x0, int offset)
        throws IllegalArgumentException
    {
        mP1 = p1;
        mP2 = p2;
        mRng = rng;
        mX = x0;
        mOffset = offset;
        mGenCount = 0;
        mSeqEnd = mX;

        if (0 >= mP1)
        {
            throw new IllegalArgumentException(
                "LCG P1 must be greater than zero.");
        }
        if (0 > mP2)
        {
            throw new IllegalArgumentException("LCG P2 cannot be negative.");
        }
        if (0 >= mRng)
        {
            throw new IllegalArgumentException(
                "LCG Range must be greated than zero.");
        }
        if (0 > mX)
        {
            throw new IllegalArgumentException("LCG X0 cannot be negative.");
        }

    } /* LinearCongruentialGen */

    /**
     * Copy constructor for class LinearCongruentialGen.
     *
     * @param other LinearCongruentualGen to copy.
     *
     ***********************************************************************
     */
    public LinearCongruentialGen(
        LinearCongruentialGen other)
    {
        mP1  = other.mP1;
        mP2  = other.mP2;
        mRng = other.mRng;
        mX   = other.mX;
        mOffset   = other.mOffset;
        mGenCount = other.mGenCount;
        mSeqEnd = other.mSeqEnd;
        mHaveNext = other.mHaveNext;

    } /* LinearCongruentialGen */

    /**
     * Obtains a new copy of this generator in its curent state.
     *
     * @return A newLinearCongruentialGen whose "next" opertions will all
     *      return the same value as this one.
     *
     ***********************************************************************
     */
    public LinearCongruentialGen clone()
    {
        LinearCongruentialGen result =
            new LinearCongruentialGen(
                (int)mP1, (int)mP2, (int)mRng, mX, mOffset);
        result.mGenCount = mGenCount;
        result.mSeqEnd = mSeqEnd;
        result.mHaveNext = mHaveNext;

        return result;
    }

    /**
     * Obtains a new copy of this generator in its curent state, but
     * with a new range.
     *
     * Note that the new instance will be set to the beginning of iteration
     * at the current point in the sequence.
     *
     * @param newRange New value to use for the generator range.
     *
     * @return A newLinearCongruentialGen whose "next" opertions would
     *      all return the same value as this one if the range coiuld
     *      be changed first.
     *
     ***********************************************************************
     */
    public LinearCongruentialGen cloneNewRange(int newRange)
    {
        LinearCongruentialGen result =
            new LinearCongruentialGen(
                (int)mP1, (int)mP2, newRange, mX, mOffset);
        result.mGenCount = newRange;
        result.mSeqEnd = mSeqEnd;
        result.mHaveNext = mHaveNext;

        return result;
    }

    /**
     * Gets the current value of X[n]
     *
     * This allows an implementation to determine when an LCG returns to the
     * current point in its generated sequence.
     *
     * @return Value to currently be used as the "seed" for the next
     *      value to be generated.
     *
     ***********************************************************************
     */
    public int getSeed()
    {
        return mX;

    } /* getSeed */

    /**
     * Allows for redefining the value of X[n]
     *
     * This allows X[n] to be set to a value larger than Rng.
     *
     * @param newSeed New integer to use for X[n] in the next calculation.
     *
     * @throws RuntimeException when newSeed is less than zero.
     *
     ***********************************************************************
     */
    public void reseed(int newSeed)
    {
        mX = newSeed;

    } /* reseed */

    /**
     * Gets the "range" being use.
     *
     * @return The "range" being use.
     *
     ***********************************************************************
     */
    public int getRange()
    {
        return (int)mRng;

    } /* getRange */

    /**
     * Gets the "offset" currently being applied.
     *
     * @return The "offset" currently being applied.
     *
     ***********************************************************************
     */
    public int getOffset()
    {
        return mOffset;

    } /* getOffset */

    /**
     * Sets the "offset" to be applied during all future "next" calls.
     *
     * @param val The new "offset" value to be applied.
     *
     ***********************************************************************
     */
    public void setOffset(int val)
    {
        mOffset = val;

    } /* getOffset */

    /**
     * Gets the next value of ((P1 * X[n]) + P2)
     *
     * @return Next value to use as input to the "mod" operation as a long
     *      to help reduce loss of precision.
     *
     ***********************************************************************
     */
    protected long nextBaseVal()
    {
        long result = ((mX * mP1) + mP2);

        return result;

    } /* nextBaseVal */

    /**
     * Gets the next value in the sequence without offset.
     *
     * Protected method available to child instances that overload next().
     * This is where support for iteration is applied.
     *
     * @return Next integer value in the sequence without the offset.
     *
     ***********************************************************************
     */
    protected Integer nextLcgValue()
    {
        mX = getX(nextBaseVal(), mRng);
        ++mGenCount;
        mHaveNext = (mSeqEnd == mX) || (mGenCount < mRng);

        //return mX + mOffset;
        return mX;

    } /* nextValue */

    /**
     * Gets the next value in the sequence with offset.
     *
     * Protected method available to child instances that overload next().
     *
     * @return Next integer value in the sequence with the offset applied.
     *
     ***********************************************************************
     */
    protected Integer nextOffsetValue()
    {
        return nextLcgValue() + mOffset;

    } /* nextOffsetValue */

    /**
     * Gets the next value in the sequence.
     *
     * Interface method required by Sequence.  This just returns
     * {@link nextOffsetValue}
     *
     * @return Next integer value in the sequence plus the offset.
     *
     ***********************************************************************
     */
    public Integer next()
    {
        return nextOffsetValue();

    } /* next */

    /**
     * Determines if iteration has completed.
     *
     * Interface method required by Iterator.
     *
     * Once true is returned, {@link #next} will continue to function, but
     * this method will continue to return true until {@link #setBoundary}
     * has been called.
     *
     * @return True if iteration has not yet reached the set boundary.
     *
     ***********************************************************************
     */
    public boolean hasNext()
    {
        return mHaveNext;

    } /* hasNext */

    /**
     * Sets the end-point for iteration.
     *
     * Interface method required by SequenceBoundable
     *
     * Sets the iteration end-point to last returned base value.
     *
     ***********************************************************************
     */
    public void setBoundary()
    {
        mGenCount = 0;
        mSeqEnd = mX;

    } /* setBoundary */

    /**
     * Gets the next value in the sequence and apply new range to it.
     * <p>
     *
     * Supplying a value larger than the current range will have no
     * effect on the result.  The intent here is to supply a smaller
     * range value in order to reduce the range of returned values
     * without modifying the sequence of values being produced.  This
     * is equivalent to:
     *
     * <br/><pre>
     *       {@link nextLcgValue} % subRng</pre>
     *
     * Offset is then added after the modulo operation.  Therefore, the
     * result differs from {@link next} % subRange when a non-zero offset
     * is being used.
     *
     * @param subRng Integer sub-range to apply to the next value in the
     *      sequence before adding offset.
     *
     * @return Next integer value in the pre-offset sequence, modulo
     *      sub-range, plus the offset.
     *
     ***********************************************************************
     */
    public int nextVal(int subRng)
    {
        int result = nextLcgValue() % subRng;

        return result + mOffset;

    } /* nextVal */

    /**
     * Gets the next value in the sequence as if a new range was applied.
     * Note that using this method bypasses logic used to support the
     *
     * {@link #hasNext} method, potentially causing iteration problems.
     *
     * Therefore, this method should not be called during iteration.
     * <p>
     *
     * This will not modify the Rng value of the sequence being generated,
     * but it will apply the newly given range for the returned value even
     * though the current X value is updated using the original range.
     *
     * </p><p>
     *
     * This differs from the {@link nextVal(int)} that applies a subRange,
     * because it performs the modulo operation as if the range was changed
     * rather than performing a double modulo operation.  Thus you get
     * (v%newRange) rather than ((v%range)%newRange) where
     *
     * v={@link #nextBaseVal}
     *
     * </p><p>
     *
     * Offset is then added after the modulo operation.
     *
     * </p>
     * @param newRng New range to use when generating the next value in the
     *      sequence.
     *
     * @return Next integer value in the sequence as if from a new
     *      range, plus the offset.
     *
     ***********************************************************************
     */
    public int nextValNewRange(int newRng)
    {
        long baseVal = nextBaseVal();
        mX = getX(baseVal, mRng);
        ++mGenCount;

        return getX(baseVal, newRng) + mOffset;

    } /* nextValNewRange */

    private int getX(long baseVal, int range)
    {
        return ((int)(baseVal % ((long)range))) & (~((int)0) >>> 1);
    } /* getX */

}
