/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250517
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

import java.util.LinkedList;
import java.util.List;

/**
 * Class capable of collecting a series of errors from a process.
 * <p>
 *
 * Processes that take a list of external information, such as application
 * arguments, or file content to be processed, often want to collect all
 * detected errors into a single report.  This class provides the tools to
 * accomplist that task, along with the ability to obtain the information.
 *
 * </p><p>
 *
 * Although the existance of errors is separated from the existance of other
 * messages, the error messages are not managed separately; one can only
 * obtain all messages.  Typical usage would be something like:
 *
 * </p>
 * <ul>
 *   <li>Call a process method that can collect errors.</li>
 *   <li>
 *     if (collector.{@link #hasMessages}()){
 *     <ul>
 *       <li>
 *         report(collector.{@link #getMessages}();
 *       </li>
 *       <li>
 *         collector.{@link #clear}();
 *       </li>
 *       <li>
 *         }
 *       </li>
 *    </ul>
 *   </li>
 *   <li>
 *     if (!collector.{@link #hasErrors}()) exit();
 *   </li>
 *   <li>Continue with normal processing</li>
 * </ul>
 *
 ***************************************************************************
 */
public class ErrorCollector
{
    private final List<String> mMessages = new LinkedList<>();
    private int mErrorCnt = 0;

    /**
     * Default constructor for class ErrorCollector.
     *
     * Initializes the instance with no collected content.
     *
     ***********************************************************************
     */
    public ErrorCollector()
    {
        // nothing needed here.
    } /* ErrorCollector */

    /**
     * Adds an error message.
     * <p>
     *
     * Prefixes the given message with "Error: " and adds it to this
     * collection as an error.
     *
     * </p>
     * @param message String containing the message to add.
     *
     ***********************************************************************
     */
    public void addError(String message)
    {
        ++mErrorCnt;
        addMessage("Error: " + message);
    } /* addError */

    /**
     * Adds a simple message to this collection.
     * <p>
     *
     * The given message string is added to this collection without
     * alteration.
     *
     * </p>
     * @param message String containing the message to add.
     *
     ***********************************************************************
     */
    public void addMessage(String message)
    {
        mMessages.add(message);
    } /* addMessage */

    /**
     * Clears all content from this collection.
     *
     ***********************************************************************
     */
    public void clear()
    {
        mMessages.clear();
        mErrorCnt = 0;
    } /* getMessages */

    /**
     * Obtains the list of collected messages.
     *
     * @return List of collected message strings.
     *
     ***********************************************************************
     */
    public List<String> getMessages()
    {
        return mMessages;
    } /* getMessages */

    /**
     * Determines is any errors have been collected.
     *
     * @return True if any errors have been collected.
     *
     ***********************************************************************
     */
    public boolean hasErrors()
    {
        return (0 != mErrorCnt);
    } /* hasErrors */

    /**
     * Determines if any messages have been collected.
     *
     * @return True if any messages have been collected.
     *
     ***********************************************************************
     */
    public boolean hasMessages()
    {
        return !mMessages.isEmpty();
    } /* hasMessages */
}
