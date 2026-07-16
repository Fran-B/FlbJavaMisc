/**
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20240101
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

import java.util.Collection;

/**
 * Centralized information reporting mechanism.
 *
 *
 ***************************************************************************
 */
public abstract class Reporter
{
    /**
     * Enumeration of the different reporting levels.
     *
     ***********************************************************************
     */
    public static enum Level
    {
        /** Identifies message as an error. */
        ERROR,
        /** Identifies message as a warning. */
        WARNING,
        /** Identifies message as general information. */
        INFO,
        /** Identifies message as debug information. */
        DEBUG
    };

    /**
     * Default constructor for class Reporter
     *
     ***********************************************************************
     */
    public Reporter()
    {
        // nothing needed here
    } /* Reporter */

    /**
     * Reports a message as an Error.
     *
     * @param msg String to be reported with "ERROR: " prefix.
     *
     ***********************************************************************
     */
    public void reportError(final String msg)
    {
        report(Level.ERROR, msg);
    } /* reportError */

    /**
     * Reports a message as an Warning.
     *
     * @param msg String to be reported with "WARNING: " prefix.
     *
     ***********************************************************************
     */
    public void reportWarning(final String msg)
    {
        report(Level.WARNING, msg);
    } /* reportWarning */

    /**
     * Reports a message as Info.
     *
     * @param msg String to be reported with "INFO: " prefix.
     *
     ***********************************************************************
     */
    public void reportInfo(final String msg)
    {
        report(Level.INFO, msg);
    } /* reportInfo */

    /**
     * Reports a message as Debug.
     *
     * @param msg String to be reported with "DEBUG: " prefix.
     *
     ***********************************************************************
     */
    public void reportDebug(final String msg)
    {
        report(Level.DEBUG, msg);
    } /* reportDebug */

    /**
     * Reports a multi-line message at a given level.
     *
     * This will report the lines using four spaces as an "indent prefix".
     *
     * @param lvl Level of message being reported.
     *
     * @param lines Collection of strings representating separate lines of
     *      information to be reported.
     *
     ***********************************************************************
     */
    public void report(Level lvl, Collection<String> lines)
    {
        report(lvl, lines, "    ");
    }

    /**
     * Reports a multi-line message at a given level with specified indent.
     *
     * This will concatenate all following entries to the first with a
     * newline plus indentation separator.
     *
     * Then record the result at the given level.
     *
     * @param lvl Level of message being reported.
     *
     * @param lines Collection of strings representating separate lines of
     *      information to be reported.
     *
     * @param indent String to use as an "indentation prefix" for each
     *      line in the message except the first.
     *
     ***********************************************************************
     */
    public void report(Level lvl, Collection<String> lines, String indent)
    {
        StringBuilder buff = new StringBuilder();

        for (String thisLine : lines)
        {
            if (!buff.isEmpty())
            {
                buff.append("\n");
                buff.append(indent);
            }
            buff.append(thisLine);
        }
        record(lvl, buff.toString());
    }

    /**
     * Records an {@link Exception} as an error without a label or prefix
     * because the {@code toString()} always begins with the exception's
     * identity.
     *
     * @param ex {@link Exception} to report.
     *
     ***********************************************************************
     */
    public void report(Exception ex)
    {
        report(null, ex);
    } /* report(Exception) */

    /**
     * Records an {@link Exception} as an error with a given prefix, but
     * without any label because the {@code toString()} always begins with
     * the exception's identity.
     *
     * This will apply the given prefix without any space or separating
     * syntax before the exception message.
     *
     * @param prefix {@link String} to prefix the exception message with.
     *      Use null for no prefix.
     *
     * @param ex {@link Exception} to report.
     *
     ***********************************************************************
     */
    public void report(String prefix, Exception ex)
    {
        StringBuilder buff = new StringBuilder();

        if (null != prefix)
        {
            buff.append(prefix);
        }
        buff.append(ex.toString());
        record(Level.ERROR, buff.toString());

    } /* report(prefix, Exception) */

    /**
     * Reports a message string at a given level.
     *
     * This will prefix the message with the Level identifier followed
     * by a colon ':' and a space, then record the result.
     *
     * @param lvl Level of message being reported.
     * @param msg String to be reported with "DEBUG: " prefix.
     *
     ***********************************************************************
     */
    public void report(Level lvl, String msg)
    {
        StringBuilder buff = new StringBuilder();
        buff.append(lvl.name());
        buff.append(": ");
        buff.append(msg);
        record(lvl, buff.toString());
    }

    /**
     * Method that performs the recording of the message.
     *
     * This method is expected to simply "output" the given message
     * without modification.  The Level is included as a parameter in
     * case the implementation wants to track the number of each kind
     * of reports made, or use the "level" to choose an output destination.
     *
     * @param lvl Level of message being recorded.
     * @param msg String to be reported with "DEBUG: " prefix.
     *
     ***********************************************************************
     */
    protected abstract void record(Level lvl, String msg);

    /**
     * Static implementation that ignores all report requests.
     *
     * This is useful within objects that users may want to ignore errors
     * from.
     *
     ***********************************************************************
     */
    public static final Reporter IGNORE =
        new Reporter()
        {
            @Override
            protected void record(Level lvl, String msg)
            {
                // ignore request
            }
        };
}
