/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260106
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
package flb.compression.old;

/**
 * Specialized class for use by LZW compression implementations that use
 * variable sized value in the output stream.
 *
 * <p>
 *
 * The LZW compression scheme starts with input values containing a
 * pre-determined number of significant bits, and creates an initial
 * dictionary for those possibilities.  Typically, the starting size would
 * be eight bits per byte.  However, pure ASCII input would only need to use
 * seven bits in each byte and there it is possible that other choices may
 * make sense.  Integer compression schemes could also conceivably start
 * with more than eight bits per input value.
 *
 * </p><p>
 *
 * Then, as input values are processed, new "codes" are added to the
 * dictionary to represent value sequences found in the input sequence.
 *
 * Therefore, the initial output "codes" must be at least one bit larger
 * than the input values.  Then when all codes of that "size" have been
 * assigned, codes with one more bit start getting used.  That process
 * continues until the number of bits being used reaches a maxium value.
 * Then everything is reinitialized and the process starts over.
 *
 * </p>
 * <p>
 *
 * Without outputting varying sized codes, the first few values output
 * represent an expansion, rather than compression.  The typical LZW
 * compression scheme assumes 8-bit bytes for input and a maximum of 12-bit
 * value codes.  Consider what happens when the first four bytes in the
 * sequence are unique.  That causes those four 8-bit values to become four
 * 12-bit values.  Thus the first four bytes of input occupy six bytes in
 * the output because they each become represented by 12-bit code values.
 * The expectation is that at some point a pair of values is repeated in the
 * sequence allowing those sixteen bits to be represented by twelve bits.
 * With enough repeated sequences, of potentially large length, the end
 * result is fewer bytes of output.
 *
 * </p><p>
 *
 * However, when the number of bytes being compressed is small, or when few
 * repeated sequences are found, compression becomes expansion.  If the
 * output stream can use a variable number of bits in the output codes, the
 * compression becomes more efficient.  For example, with the first four
 * bytes being unique, if they get represented by 9-bit values rather than
 * 12-bit values, so only 4.5 bytes get output rather than six.
 *
 * </p><p>
 *
 * This class exists to help the compression algorithm track when the
 * bit-count needs to increase and reset.  It requires an "input bit count",
 * and a "maximum bit count" during instantiation.  It can then...
 *
 * </p>
 *
 * <b><u>Encoding Usage</u>:</b>
 *   <pre>{@code    // List<Integer> output = ...
 *   // When must create new code
 *   int nextCodeVal = dictionary.peekNextCodeVal();
 *   if (sizeIncAccum.isStepCode(nextCodeVal))
 *   {
 *       // Signal change
 *       output.add(sizeIncAccum.getStepCode());
 *
 *       if (sizeIncAccum.isAtMaxStepCode())
 *       {
 *           // No more codes allowed, reset things
 *           dictionary.reset();
 *           sizeIncAccum.reset();
 *       }
 *       else
 *       {
 *           // Increment to next size
 *           sizeIncAccum.increment();
 *       }
 *   }
 *   ...
 *   // After output is complete, pack into bit-stream
 *   sizeIncAccum.reset();
 *   SmallIntPacker packer =
 *       new SmallIntPacker(sizeIncAccum.getCodeBitCount());
 *   for (int thisCode : output)
 *   {
 *      packer.add(thisCode);
 *      if (sizeIncAccum.isStepCode(thisCode))
 *      {
 *          if (sizeIncAccum.isAtMaxStepCode())
 *          {
 *              sizeIncAccum.reset();
 *          }
 *          else
 *          {
 *              sizeIncAccum.increment();
 *          }
 *          packer.setSigBitCount(sizeIncAccum.getCodeBitCount());
 *      }
 *   }
 *   packer.flush();
 *   return packer.getOutputList();
 *   }</pre>
 *
 * <b><u>Int-To-Bytes Usage</u>:</b>
 *   <pre>{@code    // When must create new code
 *
 *   }</pre>
 *
 * @todo Change description to allow starting with only input bit count.
 *
 *
 ***************************************************************************
 */
public class LzwSizeIncAccum
{
    /** Default number of bits per input value ({@value}). */
    public static final int DEFAULT_INPUT_BIT_COUNT = 8;
    /** Maximum number of bits allowed for a code value ({@value}). */
    public static final int MAX_CODE_BIT_COUNT = Integer.SIZE - 1;

    private final int mInitCodeBitCount;
    private final int mMaxCodeBitCount;
    private final int mDictResetCode;
    private int mCodeBitCount = 0;
    private int mStepDictCode = 0;

    /* *
     * Default constructor for class LzwSizeIncAccum.
     *
     * Uses the {@link DEFAULT_INPUT_BIT_COUNT} and a "maximum code bit
     * count" that is 50% larger than the input bit count.
     *
     ***********************************************************************
     * /
    public LzwSizeIncAccum()
        throws IllegalArgumentException
    {
        this(DEFAULT_INPUT_BIT_COUNT);
        
    } /* LzwSizeIncAccum */

    /* *
     * Minimal constructor for class LzwSizeIncAccum.
     *
     * Uses a "maximum code bit count" that is 50% larger than the input bit
     * count.
     *
     * @param inputBitCount Number of bits in each input value.
     * @param maxCodeBitCount maximum number of bits in an output code.
     *
     * @throws IllegalArgumentException When inputBitCount or
     *      maxCodeBitCount is too small.
     *
     ***********************************************************************
     * /
    public LzwSizeIncAccum(int inputBitCount)
        throws IllegalArgumentException
    {
        this(inputBitCount, inputBitCount + (inputBitCount / 2));
        
    } /* LzwSizeIncAccum */

    /**
     * Constructor for class LzwSizeIncAccum.
     *
     * Sets the initial code bit count to one more than the inputBitCount.
     *
     * @param inputBitCount Number of bits in each input value.
     * @param maxCodeBitCount maximum number of bits in an output code.
     *
     * @throws IllegalArgumentException When inputBitCount or
     *      maxCodeBitCount is too small.
     *
     ***********************************************************************
     */
    public LzwSizeIncAccum(int inputBitCount, int maxCodeBitCount)
        throws IllegalArgumentException
    {
        this(inputBitCount, maxCodeBitCount, false);
    } /* LzwSizeIncAccum */

    /**
     * Constructor for class LzwSizeIncAccum.
     *
     * Sets the initial code bit count to one more than the inputBitCount.
     *
     * @param inputBitCount Number of bits in each input value.
     * @param maxCodeBitCount maximum number of bits in an output code.
     * @param isStartAtInputBitCount Set true to have initial output match
     *      {@code inputBitCount} rather than one more than that.
     *
     * @throws IllegalArgumentException When inputBitCount or
     *      maxCodeBitCount is too small.
     *
     ***********************************************************************
     */
    public LzwSizeIncAccum(
        int inputBitCount, int maxCodeBitCount, boolean isStartAtInputBitCount)
        throws IllegalArgumentException
    {
        mInitCodeBitCount = inputBitCount + (isStartAtInputBitCount ? 0 : 1);
        mMaxCodeBitCount = maxCodeBitCount;
        mDictResetCode = getStepDictCode(mMaxCodeBitCount);

        if (1 > inputBitCount)
        {
            throw new IllegalArgumentException(
                "Illegal input bit count "
                + Integer.toString(inputBitCount)
                + "; 1 minimum required.");
        }
        if (MAX_CODE_BIT_COUNT < maxCodeBitCount)
        {
            throw new IllegalArgumentException(
                "Illegal maximum code bit count "
                + Integer.toString(maxCodeBitCount)
                + " exceeds allowed maximum of "
                + Integer.toString(MAX_CODE_BIT_COUNT));
        }
        if (inputBitCount >= mMaxCodeBitCount)
        {
            throw new IllegalArgumentException(
                "Illegal setup: input bit count of "
                + Integer.toString(inputBitCount)
                + " must be less than requested maximum code bit count of "
                + Integer.toString(mMaxCodeBitCount));
        }
        reset();

    } /* LzwSizeIncAccum */

    /**
     * Gets the initial/minimum number of bits in a compression code.
     *
     * @return The initial/minimum number of bits in a compression code.
     *
     ***********************************************************************
     */
    public int getInitCodeBitCount()
    {
        return mInitCodeBitCount;
    }

    /**
     * Determines if a given value is equal to, or greater than, the current
     * code to use for signalling an increase in bit count.
     *
     * @param val Value to check.
     *
     * @return True if the given value matches the current "step code".
     *
     * @deprecated by {@link #isMaxStepCode} and {@link #isStepRequiredForCode}
     *
     ***********************************************************************
     */
    @Deprecated
    public boolean isStepCode(int val)
    {
        return (val >= mStepDictCode);
    } /* isStepCode */

    /**
     * Determines if a given value is greater than or equal to the maximum
     * step code.
     *
     * @param val Value to check.
     *
     * @return True if {@code val} is greater than or equal to the maximum
     *      step code.
     *
     ***********************************************************************
     */
    public boolean isMaxStepCode(int val)
    {
        return (val >= mDictResetCode);
    } /* isMaxStepCode */

    /**
     * Determines if a given value is greater than or equal to the maximum
     * value currently allowed for a compression code.
     *
     * @param val Value to check.
     *
     * @return True if {@code val} is greater than or equal to the maximum
     *      value currently allowed for a compression code.
     *
     ***********************************************************************
     */
    public boolean isStepRequiredForCode(int val)
    {
        return (val >= mStepDictCode);
    } /* isStepRequiredForCode */

    /**
     * Determines if the current code to use for signalling an increase in
     * bit count is that for the maximum bit count.
     *
     * @return True if the "maximum code" matches the current "step code".
     *
     ***********************************************************************
     */
    public boolean isAtMaxStepCode()
    {
        return (mCodeBitCount >= mMaxCodeBitCount);
    }

    /**
     * Gets the current number of significant bits in a "compression code".
     *
     * @return The current number of significant bits in a "compression code"
     *
     ***********************************************************************
     */
    public int getCodeBitCount()
    {
        return mCodeBitCount;
    } /* getStepCode */

    /**
     * Gets the current code for signalling an increase in bit count.
     *
     * @return The current code for signalling an increase in bit count.
     *
     ***********************************************************************
     */
    public int getStepCode()
    {
        return mStepDictCode;
    } /* getStepCode */

    /* *
     * Gets the code for signalling a need to reset th dictionary.
     * This is the same as the "Max Step Code".
     *
     *
     * @return The code for signalling a need to reset th dictionary.
     *
     ***********************************************************************
     * /
    public int getResetStepCode()
    {
        return getStepDictCode(mMaxCodeBitCount);
    } /* getResetStepCode */

    /**
     * Increments the number of significant bits in a "compression code" and
     * updates the "step code" accordingly.
     *
     ***********************************************************************
     */
    public void increment()
    {
        mCodeBitCount++;
        mStepDictCode = 1 | (mStepDictCode << 1);
    } /* increment */

    /**
     * Resets the state to minimum bode bit count, etc.
     *
     ***********************************************************************
     */
    public void reset()
    {
        mCodeBitCount = mInitCodeBitCount;
        mStepDictCode = getStepDictCode(mInitCodeBitCount);
    } /* reset */

    /**
     * Gets the code value indicator for code size change.
     *
     * This is the maximum value that can be represented by the given number
     * of bits.  A minimum of 2 is required.
     *
     * @param bitCount Number of bits in the code.
     *
     * @return Integer code value to use for indicating a code value size
     *      change.
     *
     * @throws IllegalArgumentException When bitCount is too small or large.
     *
     ***********************************************************************
     */
    public static int getStepDictCode(int bitCount)
        throws IllegalArgumentException
    {
        if (2 > bitCount)
        {
            throw new IllegalArgumentException(
                "Illegal bit count "
                + Integer.toString(bitCount)
                + "; 2 minimum required.");
        }
        if (Integer.SIZE <= bitCount)
        {
            throw new IllegalArgumentException(
                "Illegal bit count "
                + Integer.toString(bitCount)
                + "; "
                + Integer.toString(Integer.SIZE - 1)
                + " maximum allowed required.");
        }
        return ~((~0) << bitCount);
    }
}
