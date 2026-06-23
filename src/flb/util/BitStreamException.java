/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260204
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
 * Exception thrown by Bit-Stream object operations.
 *
 ***************************************************************************
 */
public class BitStreamException extends RuntimeException
{
    /**
     * Constructor for class BitStreamException
     *
     * Constructs a new exception with the specified detail message. The
     * cause is not initialized, and may subsequently be initialized by a
     * call to {@link Throwable#initCause}.
     *
     * @param msg The detail message to save for later retrieval by the
     *      {@link Throwable#getMessage} method.
     *
     ***********************************************************************
     */
    public BitStreamException(String msg)
    {
        super(msg);
    } /* BitStreamException */

    /**
     * Constructs a new BitStreamException with the specified detail message
     * and cause.
     *
     * <p>
     *
     * Note that the detail message associated with cause is not
     * automatically incorporated in this exception's detail message.
     *
     * </p>
     *
     * @param msg The detail message to save for later retrieval by the
     *      {@link Throwable#getMessage} method.
     *
     * @param cause The "cause" (which is saved for later retrieval by the
     *      {@link Throwable#getCause} method).
     *      A null value is permitted, and indicates that the cause is
     *      nonexistent or unknown.
     *
     ***********************************************************************
     */
    public BitStreamException(String msg, Throwable cause)
    {
        super(msg, cause);
    } /* BitStreamException */

}
