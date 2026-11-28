/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250210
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
package flb.enc;

//import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.ProgressMonitor;

import flb.function.BooleanConsumer;
import flb.progressBars.ProgressListenerForProgressMonitor;
import flb.progressBars.ProgressIncrementer;
import flb.progressBars.ProgressPropertyNames;
import flb.progressBars.ProgressStringGenerator;
import flb.progressBars.ProgressStringGenConcat;
import flb.progressBars.ProgressStringGenTimeRemConstProg;
import flb.progressBars.ProgressWorker;
import flb.util.Reporter;

/**
 * Object to manage the encoding and decoding encrypted file content.
 * <p>
 *
 * Password controlled documents need to be encrypted in some manner based
 * on a user-provided password. Implementations of this class are expected
 * convert a document string into its encrypted form, and decrypt that form
 * back into the original string.
 *
 * </p><p>
 *
 * There is a further possibility that different "schemes" may require
 * identification.  Therefore, an additional ID is provided for, in case it
 * is needed.
 *
 * </p><p>
 *
 * There is a further complication when using {@link flb.enc.AsciiSub} in
 * that the list of control characters in use by the document must be known
 * in order to properly configure the instance of that class.  Therefore,
 * those characters are also required as an argument to the {@link #encrypt}
 * method.   It is up to the implementation to decide if that argument is
 * used or not.
 *
 * </p><p>
 *
 * There is a further problem that encryption steps can add up to a lot of
 * processing.  That can make it necessary to provide the user with an
 * indication of "progress" during the execution of both
 *
 * <br/>the {@link #encrypt}
 * <br/>and {@link #decrypt}
 * <br/>methods.  That is the reason for
 * <br/>the {@link #encryptInBackground}
 * <br/>and {@link #decryptInBackground}
 *
 * <br/>methods.  Those methods take care of everything needed to move their
 * processing to a new thread, display progress if needed, and handle the
 * result.
 *
 * </p>
 * <h2>Background Consumers</h2>
 * <div style="margin-left: +2em;">
 *
 * Both the {@link #decryptInBackground}
 * <br/>and {@link #encryptInBackground}
 *
 * <br/>methods require a number of arguments in addition to those required
 * by their abstract "foreground" equivalents. Those are:
 *
 * <ul>
 *   <li>
 *     A {@link Reporter} that is called on the event thread for reporting
 *     issues encountered by the {@link EncProgressListener}.
 *   </li>
 *   <li>
 *     A {@link BooleanConsumer} that is called on the event thread to
 *     disable and enable the control action used to trigger the background
 *     execution at the appropriate points in time.
 *   </li>
 *   <li>
 *     A {@link ProgressMonitor} for displaying the process progress.
 *     Requiring this, rather than an "owner" for the monitor, allows for
 *     application customizations such as:
 *     <ul>
 *       <li>
 *         Control over the "message" parameter so that is can display
 *         something more informative than just "Decrypting" or "Encrypting".
 *       </li>
 *       <li>
 *         Control over the minimum progress value in case something other than
 *         zero might make sense.
 *       </li>
 *       <li>
 *         Control over support for a "note" during processing.
 *       </li>
 *     </ul>
 *   </li>
 *   <li>
 *     A <b>resultProc</b> that is a {@link Consumer}, or
 *
 *     {@link BiConsumer}, of the correct type to process the result
 *     returned by the equivalent "forground" method. See the
 *
 *     "<a href="#process-differences-heading">Process Differences</a>"
 *     section below for details.
 *   </li>
 * </ul>
 * <h3>Process Differences</h3>
 * <div style="margin-left: +2em;">
 *   <p>
 *
 * The <b>resultProc</b> is called differently by the decryption and
 * encryption processes.  Both processes will typically require I/O, but in
 * opposite order.  The application decryption process is typically
 * something like:
 *
 * </p>
 * <pre>{@code   input then decryption then "application operations"}.</pre>
 *
 * Whereas the application encryption process is typically something like:
 *
 * <pre>{@code   "application operations" then encryption then output}.</pre>
 *
 * There is always the potential for I/O to throw an exception indicating
 * failure.  This implementation expects the application to handle that
 * directly before decryption. Since decryption input must be handled within
 * the application, the <b>decryption resultProc</b> is called on the event
 * thread.  Thus it can also safely make UI modifications.
 *
 *   <p>
 *
 * However, the <b>encryption resultProc</b> is called in the background
 * thread.  Doing this consolodates all exception handling in one place, the
 * {@link Reporter} that is called on the event thread.  This also allows
 * for progress reporting during execution of the results processing.  This
 * instance will set the "note" property before calling the
 * <b>resultProc</b>, but that can easily be immediately changed at the
 * start of the process.  That processing can also "increment progress" if
 * the minimum is set to a value less than zero in order to account for the
 * added step increments that the encryption process itself does not know
 * about.
 *
 * <br/><b>Note</b> that in order for setting the "note" property to
 * function, the {@link ProgressMonitor} must be instantiated with a
 * non-null "note" value; an empty string is suggested.
 *
 *   </p><p>
 *
 * Here it must be acknowledged that the encryption process might also need
 * to alter the UI after completion.  The mechanism for that to be safely
 * accomplished is:
 *
 *     </p>
 *     <ul>
 *       <li>
 *         Create a boolean member value {@code mEncryptSuccess=false} before
 *         starting background encryption.
 *       </li>
 *       <li>
 *         Set that same flag true as the last step in the <b>resultProc</b>
 *         thus preventing it from becoming true if an exception occurs.
 *       </li>
 *       <li>
 *         In the {@link BooleanConsumer} used to "enable the control action
 *         used to trigger execution", the "when argument is true" process
 *         can also make any needed UI changes as determined by the state of
 *         the {@code mEncryptSuccess} flag.
 *       </li>
 *     </ul>
 *     <p>
 *
 * The order of execution is guaranteed because the handling of "done" on the
 * event thread will not occur until the background execution has completed
 * one way or another.
 *
 *     </p>
 *   </div>
 *
 * <h3>Progress Display Control</h3>
 * <div style="margin-left: +2em;">
 *   <p>
 *
 * A number of property values are provided to control progress information
 * displayed during background processing. The implementation of this
 * abstraction is given full control over how these are used. It is entirely
 * possible to use different settings for encryption versus decryption.
 * However, it is more likely that such "preferences" would be set only
 * once; likely during construction or shortly thereafter. These are:
 *
 *   </p>
 *   <ul>
 *     <li>
 *       {@link mPercentDoneDisplay} controls if/how a "percent-done" is
 *       presented to the user,
 *     </li>
 *     <li>
 *       {@link mNoteTimeRem} controls if a "time remaining" value is shown
 *       to the user.
 *     </li>
 *     <li>
 *       {@link mProgTimeAveLimit} controls the progress event limit used
 *       when "time remaining" is enabled.
 *     </li>
 *   </ul>
 * </div>
 * </div>
 ***************************************************************************
 */
public abstract class AbstractEncMgr
{
    /**
     * Default value for limiting "time-remaining" progress event averaging
     * is {@value}.
     */
    public static final int DEFAULT_PROG_TIME_REM_AVE_LIMIT = 8;
    /**
     * Implementation identifier.
     */
    private final int mImplementationID;
    /**
     * Implementation identifier associated with decrypted file content.
     */
    protected int mFileImplementationID;
    /**
     * Provides ability to set the Percent-Done as a note. Value must be
     * 0..2 representing the number of decimal places to display; other
     * values cause this to not be shown.
     *
     * <br/>Default is to not include Percent-Done in the note.
     */
    protected int mPercentDoneDisplay = -1;
    /**
     * Provides ability to set the Time-Remaining as a note. This will be
     * included after Percent-Done when both are enabled.
     *
     * <br/>Default is to not include Time-Remaining in the note.
     *
     * @see mProgTimeAveLimit
     */
    protected boolean mNoteTimeRem = false;

    /**
     * Value for limiting "time-remaining" progress event averaging when it
     * is enabled.  See {@link DEFAULT_PROG_TIME_REM_AVE_LIMIT} for default.
     *
     * @see ProgressStringGenTimeRemConstProg
     */
    protected int mProgTimeAveLimit = DEFAULT_PROG_TIME_REM_AVE_LIMIT;

    /**
     * Constructor for class AbstractEncMgr
     *
     * @param id Integer identifier for the "scheme" that this manager
     *      implements.
     *
     ***********************************************************************
     */
    protected AbstractEncMgr(int id)
    {
        mImplementationID = id;
        mFileImplementationID = id;
    } /* AbstractEncMgr */

    /**
     * Implementation method to decrypt file content using the given password.
     *
     * <br/><b>Note</b> that the implementation is expected to call
     * {@code progInc.setProgressMax(stepCount)} as a very early step in
     * order to ensure that any progress indicator knows the expected maximum.
     * However, this is not necessary when an {@link EncScriptMgr} is being
     * used because it takes care of that task automatically.
     *
     * @param fileContent List of bytes read from an encrypted file.
     * @param pwd String containing the password to use to decrypt the file.
     *
     * @param progInc {@link ProgressIncrementer} to use for incrementing
     *      progress as each "process step" is executed.
     *      Use null to ignore progress.
     *
     * @return String containing the decrypted content.
     * @throws EncTransformException when the file fails decryption.
     *
     ***********************************************************************
     */
    public abstract String decrypt(
        List<Byte> fileContent, final String pwd, ProgressIncrementer progInc)
        throws EncTransformException;

    /**
     * Encrypts document content using the given password.
     * <p>
     *
     * When an application improves its encryption scheme over time, it may
     * be required that the original encryption scheme be used when saving
     * an unmodified document in a different file.  Therefore, this method
     * accepts arguments that allow it to determine if either the document
     * or password have been changed in order to allow it to reuse the
     * original scheme when that is expected by the implementation.
     *
     * </p><p>
     *
     * <b>Note</b> that the implementation is expected to call
     *
     * {@code progInc.setProgressMax(stepCount)} as a very early step in
     * order to ensure that any progress indicator knows the expected
     * maximum.  However, this is not necessary when an {@link EncScriptMgr}
     * is being used because it takes care of that task automatically.
     *
     * </p>
     * @param docStr String containing the document to encrypt.
     *
     * @param usedCtlChars Set containing all ASCII control
     *      characters that might be used in the docStr.
     *
     * @param isModified Set true if the document was modified after loading.
     * @param pwd String containing the password to use to encrypt the file.
     *
     * @param progInc {@link ProgressIncrementer} to use for incrementing
     *      progress as each "process step" is executed.
     *      Use null to ignore progress.
     *
     * @return List of bytes representing the encrypted document.
     * @throws EncTransformException if the encryption fails.
     *
     ***********************************************************************
     */
    public abstract List<Byte> encrypt(
        String docStr,
        Set<Character> usedCtlChars,
        boolean isModified,
        final String pwd,
        ProgressIncrementer progInc)
        throws EncTransformException;

    /**
     * Decrypts file content in a background thread using the given password.
     *
     * The result string is then passed to a {@link Consumer} for handling.
     * See <a href="#background-consumers-heading">Background Consumers</a>
     * for details.
     *
     * @param fileContent List of bytes read from an encrypted file.
     * @param pwd String containing the password to use to decrypt the file.
     *
     * @param reporter {@link Reporter} to call when something unexpected
     *      occurs in the property listener.
     *
     * @param actionEnableController {@link BooleanConsumer} used to
     *      disable/enable the application control action that triggered the
     *      background operation.
     *      May be null to do nothing.
     *
     * @param progMon {@link ProgressMonitor} to use for monitoring
     *      progress.
     *
     * @param resultProc {@link Consumer} to call, on the event thread, for
     *      processing the decrypted content upon thread completion.
     *
     * @throws NullPointerException When an argument is null.
     *
     ***********************************************************************
     */
    public void decryptInBackground(
        List<Byte> fileContent,
        final String pwd,
        Reporter reporter,
        BooleanConsumer actionEnableController,
        ProgressMonitor progMon,
        Consumer<String> resultProc)
    {
        int progMin = progMon.getMinimum();
        ProgressWorker<String, String> procThread =
            new ProgressWorker<>()
            {
                private final List<Byte> mInput = fileContent;
                private final String mPwd = pwd;

                @Override
                public String doInBackground() throws Exception
                {
                    this.setProgressValue(progMin);
                    this.setPropertyValue(
                        ProgressPropertyNames.note_prefix, "decrypting ");
                    String result = decrypt(mInput, mPwd, this);
                    this.setPropertyValue(
                        ProgressPropertyNames.note_prefix, "");
                    this.setPropertyValue(
                        ProgressPropertyNames.note, "decrypt complete");
                    return result;
                }
            };
        EncProgressListener<String, String> progListen =
            new EncProgressListener<>(
                progMon, reporter, procThread,
                resultProc, actionEnableController);

        setNoteStringGen(progListen);
        procThread.addPropertyChangeListener(progListen);
        procThread.execute();

    } /* decryptInBackground */

    /**
     * Encrypts document content in a background thread using the given
     * password.
     *
     * The result string is then passed to a {@link BiConsumer} for handling.
     * See <a href="#background-consumers-heading">Background Consumers</a>
     * for details.
     *
     * <p>
     *
     * Also see {@link #encrypt} for other processing details.
     *
     * </p>
     * @param docStr String containing the document to encrypt.
     *
     * @param usedCtlChars Set containing all ASCII control
     *      characters that might be used in the docStr.
     *
     * @param isModified Set true if the document was modified after loading.
     * @param pwd String containing the password to use to encrypt the file.
     *
     * @param reporter {@link Reporter} to call when something unexpected
     *      occurs in the property listener.
     *
     * @param actionEnableController {@link BooleanConsumer} used to
     *      disable/enable the application control action that triggered the
     *      background operation.
     *      May be null to do nothing.
     *
     * @param progMon {@link ProgressMonitor} to use for monitoring
     *      progress.
     *
     * @param resultProc {@link BiConsumer} to call, on the background
     *      thread, for processing the encrypted content after
     *      {@code Encrypt()} completion.
     *
     ***********************************************************************
     */
    public void encryptInBackground(
        String docStr,
        Set<Character> usedCtlChars,
        boolean isModified,
        final String pwd,
        Reporter reporter,
        BooleanConsumer actionEnableController,
        ProgressMonitor progMon,
        BiConsumer<List<Byte>, ProgressWorker<List<Byte>, Byte>> resultProc)
    {
        int progMin = progMon.getMinimum();
        ProgressWorker<List<Byte>, Byte> procThread =
            new ProgressWorker<>()
            {
                //private final String mInput = docStr;
                //private final String mPwd = pwd;

                @Override
                public List<Byte> doInBackground() throws Exception
                {
                    this.setPropertyValue(
                        ProgressPropertyNames.minimum, progMin);
                    this.setProgressValue(progMin);
                    this.setPropertyValue(
                        ProgressPropertyNames.note_prefix, "encrypting ");
                    List<Byte> results =
                        encrypt(docStr, usedCtlChars, isModified, pwd, this);
                    this.setPropertyValue(
                        ProgressPropertyNames.note_prefix,
                        "encrypt complete, processing ");
                    resultProc.accept(results, this);
                    return results;
                }
            };
        EncProgressListener<List<Byte>, Byte> progListen =
            new EncProgressListener<>(
                progMon, reporter, procThread,
                IGNORE_ENCRYPT, actionEnableController);

        setNoteStringGen(progListen);
        procThread.addPropertyChangeListener(progListen);
        procThread.execute();

    } /* encryptInBackground */

    /**
     * Sets the {@link ProgressStringGenerator} that the given "progress
     * listener" should use for generating the "note" string.
     *
     * This is done based on the value of the {@link mPercentDoneDisplay}
     * and {@link mNoteTimeRem} member properties.
     *
     * @param progListen {@link ProgressListenerForProgressMonitor} whose
     *      "note string generator" should be set.
     *
     ***********************************************************************
     */
    protected void setNoteStringGen(
        ProgressListenerForProgressMonitor progListen)
    {
        int genCnt = 2;
        ProgressStringGenerator[] generators =
            new ProgressStringGenerator[genCnt];

        switch (mPercentDoneDisplay)
        {
        case 0:
            generators[0] = ProgressStringGenerator.PercentInt;
            break;
        case 1:
            generators[0] = ProgressStringGenerator.Percent1;
            break;
        case 2:
            generators[0] = ProgressStringGenerator.Percent2;
            break;
        /*
        case 99: // special test
            progListen.setNoteStrGen(
                ProgressStringGenerator.RemProgress.andThen(
                    (t)->t + " remaining"));
            System.out.println("Warning: unsafe note generator in use.");
            break;
        //*/
        default:
            generators[0] = null;
            --genCnt;
            break;
        }
        if (mNoteTimeRem)
        {
            generators[1] =
                new ProgressStringGenTimeRemConstProg(mProgTimeAveLimit);
        }
        else
        {
            generators[1] = null;
            --genCnt;
        }
        if (0 < genCnt)
        {
            progListen.setNoteStrGen(new ProgressStringGenConcat(generators));
        }
    }

    /**Consumer used to ignore backgroung encryption result on evenr thread*/
    private static final Consumer<List<Byte>>IGNORE_ENCRYPT = (t)->{};
}
