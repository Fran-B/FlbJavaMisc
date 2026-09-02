/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260212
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

import java.io.Closeable;
import java.io.Flushable;
import java.io.PrintWriter;
import java.util.Objects;

/**
 * Object to manage debug output.
 *
 * <p>
 *
 * At its most basic level, "debug output" is simply a "print" statement
 * within a logic sequence being debugged.  Normally debug output is removed
 * once debugging has completed.  However, it can be useful to keep such
 * output in place for future use.  Conditional output is useful for that,
 * but adds clutter to the statement.
 *
 * </p><p>
 *
 * Other useful characteristics are:
 * </p>
 * <ul>
 *   <li>
 *     Runtime control over conditional debug output.
 *   </li>
 *   <li>
 *     Indentation control over output to help debug a call chain.
 *   </li>
 *   <li>
 *      A potential desire to have output sent somewhere other than STDOUT.
 *   </li>
 *   <li>
 *     Potential to share debuging across multiple objects.
 *   </li>
 * </ul>
 * <p>
 *
 * This object provides such output control.  This includes attempting to
 * track when a line has been terminated in order to determine when an
 * indentation string should be prefixed to the requested output.  Such
 * identation can be controlled by methods that include "Indent" in their
 * names.  Every attempt is made to terminate any unterminated line when the
 * intentation level is changed.
 *
 * <p><b><u>Notes</u>:</b></p>
 * <ul>
 *   <li>
 *     Newlines embedded within strings are not tracked.  Therefore, it is
 *     up to the caller to manage those cases.
 *   </li>
 *   <li>
 *     Every attempt is made to terminate the current line whenever the
 *     indentation level is modified, or output is disabled.  This may cause
 *     problems after
 *
 *     {@link close} is called.
 *   </li>
 *   <li>
 *     Furthermore, the {@link #checkError}, {@link Closeable} and
 *
 *     {@link Flushable} implementations simply call those interface
 *     implementations for the {@code writer} in use.
 *   </li>
 * </ul>
 * <p>
 *
 * See {@link PrintWriter} for the details of equivalent methods for all
 * conditional methods that produce output, such as {@code print()} and
 * {@code println()}, as well as {@link #checkError}, {@link #close} and
 * {@link #flush}.
 *
 * </p>
 *
 * @see IndentationMgr IndentationMgr
 *
 ***************************************************************************
 */
public class DebugOutMgr implements Closeable, Flushable
{
    private final IndentationMgr mIndentMgr;
    private final PrintWriter mWriter;
    private boolean mIsEnabled = false;
    private boolean mIsTerminated = true;

    /**
     * Default constructor for class DebugOutMgr
     *
     * Creates a STDOUT manager with output disabled and default indentation
     * control.
     *
     ***********************************************************************
     */
    public DebugOutMgr()
    {
        this(getStdoutWriter());
    } /* DebugOutMgr */

    /**
     * Constructor for class DebugOutMgr using a specified {@link PrintWriter}
     *
     * Creates a manager that uses a given writer with output disabled and
     * default indentation control.
     *
     * @param destWriter {@link PrintWriter} to use as output destination.
     *
     ***********************************************************************
     */
    public DebugOutMgr(PrintWriter destWriter)
    {
        this(destWriter, false);
    } /* DebugOutMgr */

    /**
     * Constructor for class DebugOutMgr with output specifically enabled or
     * not.
     *
     * Creates a STDOUT manager with output disabled/enables as sepcified
     * and default indentation control.
     *
     * @param enabled Set true to start with output enabled, false for
     *      disabled.
     *
     ***********************************************************************
     */
    public DebugOutMgr(boolean enabled)
    {
        this(enabled, "");
    } /* DebugOutMgr */

    /**
     * Constructor for class DebugOutMgr with output specifically enabled or
     * not and a given initial intentation prefix.
     *
     * Creates a STDOUT manager with output disabled/enables as sepcified
     * and default indentation control.
     *
     * @param enabled Set true to start with output enabled, false for
     *      disabled.
     *
     * @param initIndentStr String containing the desired initial indentation
     *      prefix.
     *
     ***********************************************************************
     */
    public DebugOutMgr(boolean enabled, String initIndentStr)
    {
        this(getStdoutWriter(), enabled, initIndentStr);
    } /* DebugOutMgr */

    /**
     * Constructor for class DebugOutMgr using a specified
     *
     * {@link  PrintWriter}  with output  specifically  enabled  or not  and
     * default indentation control.
     *
     * @param destWriter {@link PrintWriter} to use as output destination.
     * @param enabled Set true to start with output enabled, false for
     *      disabled.
     *
     ***********************************************************************
     */
    public DebugOutMgr(PrintWriter destWriter, boolean enabled)
    {
        this(destWriter, enabled, "");
    } /* DebugOutMgr */

    /**
     * Constructor for class DebugOutMgr using a specified
     *
     * {@link  PrintWriter}  with output  specifically  enabled  or not  and
     * initial indentation prefix.
     *
     * @param destWriter {@link PrintWriter} to use as output destination.
     * @param enabled Set true to start with output enabled, false for
     *      disabled.
     *
     * @param initIndentStr String containing the desired initial indentation
     *      prefix.
     *
     ***********************************************************************
     */
    public DebugOutMgr(
        PrintWriter destWriter, boolean enabled, String initIndentStr)
    {
        this(destWriter, enabled, new IndentationMgr("  ", initIndentStr));
    } /* DebugOutMgr */

    /**
     * Constructor for class DebugOutMgr using a specified
     *
     * {@link PrintWriter} with output specifically enabled or not, and
     * specified indentation control.
     *
     * @param destWriter {@link PrintWriter} to use as output destination.
     * @param enabled Set true to start with output enabled, false for
     *      disabled.
     * @param indentMgr {@link IndentationMgr} to use for indentation control.
     *
     ***********************************************************************
     */
    public DebugOutMgr(
        PrintWriter destWriter, boolean enabled, IndentationMgr indentMgr)
    {
        mWriter =
            Objects.requireNonNull(
                destWriter, "'destWriter' not allowed to be null");
        mIndentMgr =
            Objects.requireNonNull(
                indentMgr, "'indentMgr' not allowed to be null");
        mIsEnabled = enabled;
    } /* DebugOutMgr */

    /**
     * Outputs the current indentation prefix when at start of a line and
     * changes the output state to mid-line.
     *
     * <br/><b>Note</b> that this is an internal method that does not check
     * {@link #isEnabled} so that must always be checked before calling this
     * method.
     *
     ***********************************************************************
     */
    protected void beginLine()
    {
        if (mIsTerminated)
        {
            mWriter.print(mIndentMgr.getIndentPfx());
            setUnterminated();
        }
    } /* beginLine */

    /**
     * Unconditionally flushes the writer, if it's not closed, and checks its
     * error state.
     *
     * @return True if and only if the writer has encountered an
     *      {@link java.io.IOException}, or its setError(() method has been
     *      invoked.
     *
     ***********************************************************************
     */
    public boolean checkError()
    {
        return mWriter.checkError();
    } /* checkError */

    /**
     * {@inheritDoc}
     *
     ***********************************************************************
     */
    @Override
    public void close()
    {
        mWriter.close();
    } /* close */

    /**
     * {@inheritDoc}
     *
     ***********************************************************************
     */
    @Override
    public void flush()
    {
        mWriter.flush();
    } /* flush */

    /**
     * Gets a {@link PrintWriter} to {@link System#out}
     *
     * @return A {@link PrintWriter} to STDOUT.
     *
     ***********************************************************************
     */
    public static PrintWriter getStdoutWriter()
    {
        return new PrintWriter(System.out, true);
    }

    /**
     * Determines if output is enabled.
     *
     * @return True if output is enabled, false if not.
     *
     ***********************************************************************
     */
    public boolean isEnabled()
    {
        return mIsEnabled;
    } /* isEnabled */

    /**
     * Provides the ability to enable and/or disable output.
     *
     * This returns the enabled state before the call to simplify state
     * capture and restoration when desred.
     *
     * <br/><b>Note</b> that when an attempt will automatically be made to
     * ensure that output is terminated before disabling output.
     *
     * @param enabled Set true to enable output, false to disable.
     *
     * @return Value of {@link #isEnabled} before the call.
     *
     ***********************************************************************
     */
    public boolean setEnabled(boolean enabled)
    {
        boolean result = mIsEnabled;
        ensureLineIsTerminated();
        mIsEnabled = enabled;
        return result;
    } /* setEnabled */

    /**
     * Indentation control method that
     *
     ***********************************************************************
     */
    public void clearIndent()
    {
        ensureLineIsTerminated();
        mIndentMgr.popAll();
    } /* clearIndent */

    /**
     * Indentation control method that obtains the string in use as an
     * indentation prefix for use when embedding newlines in ouput strings.
     *
     * @return String containing the prefix currently in use at the start of
     *      a new line of output.
     *
     ***********************************************************************
     */
    public String getIndentPfx()
    {
        return mIndentMgr.getIndentPfx();
    } /* getIndentPfx */

    /**
     * Indentation control method that pops the indentation one level.
     *
     * @see pushIndent
     *
     ***********************************************************************
     */
    public void popIndent()
    {
        ensureLineIsTerminated();
        mIndentMgr.pop();
    } /* popIndent */

    /**
     * Indentation control method that pops the indentation a number of
     * levels.
     *
     * @param count Number of levels to pop.
     *
     * @see popIndent
     * @see pushIndent
     *
     ***********************************************************************
     */
    public void popIndentLevels(int count)
    {
        ensureLineIsTerminated();
        mIndentMgr.popLevels(count);
    } /* popIndentLevels */

    /**
     * Indentation control method that pushes the indentation one level.
     *
     * @see popIndent
     *
     ***********************************************************************
     */
    public void pushIndent()
    {
        ensureLineIsTerminated();
        mIndentMgr.push();
    } /* pushIndent */

    /**
     * Conditionally prints a boolean value.
     *
     * @param b Value to print.
     *
     ***********************************************************************
     */
    public void print(boolean b)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.print(b);
        }
    } /* print */

    /**
     * Conditionally prints a character.
     *
     * @param c Character to print.
     *
     ***********************************************************************
     */
    public void print(char c)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.print(c);
        }
    } /* print */

    /**
     * Conditionally prints a double value.
     *
     * @param d Value to print.
     *
     ***********************************************************************
     */
    public void print(double d)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.print(d);
        }
    } /* print */

    /**
     * Conditionally prints a float value.
     *
     * @param f Value to print.
     *
     ***********************************************************************
     */
    public void print(float f)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.print(f);
        }
    } /* print */

    /**
     * Conditionally prints an int value.
     *
     * @param i Value to print.
     *
     ***********************************************************************
     */
    public void print(int i)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.print(i);
        }
    } /* print */

    /**
     * Conditionally prints a long value.
     *
     * @param l Value to print.
     *
     ***********************************************************************
     */
    public void print(long l)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.print(l);
        }
    } /* print */

    /**
     * Conditionally prints an object.
     *
     * @param obj Object to print.
     *
     ***********************************************************************
     */
    public void print(Object obj)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.print(obj);
        }
    } /* print */

    /**
     * Conditionally prints the given string.
     *
     * @param msg String containin the message to print.
     *
     ***********************************************************************
     */
    public void print(String msg)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.print(msg);
            setTerminated(msg);
        }
    } /* print */

    /**
     * Conditionally writes a formatted string to this output stream using
     * the specified format string and arguments.
     *
     * @param format A format string as described in the "Format String
     *      Syntax" section of the {@link java.util.Formatter} description.
     *
     * @param args Arguments referenced by the format specifiers in the
     *      format string. If there are more arguments than format
     *      specifiers, the extra arguments are ignored. The number of
     *      arguments is variable and may be zero. The maximum number of
     *      arguments is limited by the maximum dimension of a Java array as
     *      defined by The <i>Java Virtual Machine Specification</i>. The
     *      behaviour on a null argument depends on the conversion.
     *
     * @see java.util.Formatter
     *
     ***********************************************************************
     */
    public void printf(String format, Object... args)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.printf(format, args);
            setTerminated(format);
        }
    }

    /**
     * Conditionally prints a line terminator.
     *
     ***********************************************************************
     */
    public void println()
    {
        if (isEnabled())
        {
            mWriter.println();
            setTerminated();
        }
    } /* println */

    /**
     * Conditionally prints a boolean value followed by a line terminator.
     *
     * @param b Value to print.
     *
     ***********************************************************************
     */
    public void println(boolean b)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.println(b);
            setTerminated();
        }
    } /* println */

    /**
     * Conditionally prints a character followed by a line terminator.
     *
     * @param c Character to print.
     *
     ***********************************************************************
     */
    public void println(char c)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.println(c);
            setTerminated();
        }
    } /* println */

    /**
     * Conditionally prints a double value followed by a line terminator.
     *
     * @param d Value to print.
     *
     ***********************************************************************
     */
    public void println(double d)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.println(d);
            setTerminated();
        }
    } /* println */

    /**
     * Conditionally prints a float value followed by a line terminator.
     *
     * @param f Value to print.
     *
     ***********************************************************************
     */
    public void println(float f)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.println(f);
            setTerminated();
        }
    } /* println */

    /**
     * Conditionally prints an int value followed by a line terminator.
     *
     * @param i Value to print.
     *
     ***********************************************************************
     */
    public void println(int i)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.println(i);
            setTerminated();
        }
    } /* println */

    /**
     * Conditionally prints a long value followed by a line terminator.
     *
     * @param l Value to print.
     *
     ***********************************************************************
     */
    public void println(long l)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.println(l);
            setTerminated();
        }
    } /* println */

    /**
     * Conditionally prints an object followed by a line terminator.
     *
     * @param obj Object to print.
     *
     ***********************************************************************
     */
    public void println(Object obj)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.println(obj);
            setTerminated();
        }
    } /* println */

    /**
     * Conditionally prints the given string followed by a line terminator.
     *
     * @param msg String containin the message to print.
     *
     ***********************************************************************
     */
    public void println(String msg)
    {
        if (isEnabled())
        {
            beginLine();
            mWriter.println(msg);
            setTerminated();
        }
    } /* println */

    /**
     * Sets the flag indicating that the current line of output is not
     * terminated.
     *
     ***********************************************************************
     */
    protected void setUnterminated()
    {
        mIsTerminated = false;
    } /* setUnterminated */

    /**
     * Sets the flag indicating that the current line of output is
     * terminated.
     *
     ***********************************************************************
     */
    protected void setTerminated()
    {
        mIsTerminated = true;
    } /* setTerminated */

    /**
     * Sets the flag indicating that the current line of output is
     * terminated based on the last character in the given string.
     *
     * The current line will be set to the terminated state if the given
     * string ends with a newline character.  Otherwise it will be set to
     * unterminated.
     *
     * @param str String to check for line terminator.
     *
     ***********************************************************************
     */
    protected void setTerminated(String str)
    {
        mIsTerminated = str.endsWith("\n");
    } /* setTerminated */

    /**
     * If the current line is not terminated, a line terminator is written
     * in order to terminate the current line.  This ignores the state of
     * {@link #isEnabled} because it is used in places where termination is
     * required and an unterminated line can only occur when 'true' would
     * have been returned.
     *
     ***********************************************************************
     */
    protected void ensureLineIsTerminated()
    {
        if (!mIsTerminated)
        {
            this.println();
        }
    } /* ensureLineIsTerminated */
}
