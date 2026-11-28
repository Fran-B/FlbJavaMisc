/**
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20240707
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
package flb.tests;

import java.awt.BorderLayout;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.LinkedList;
import java.util.TreeMap;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.WindowConstants;

import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;

import flb.ascii.AsciiMethods;
import flb.ascii.CompactAscii;
import flb.doc.text.PlainTextPageDimsReportDoc;
import flb.doc.text.PlainTextPageDimsTestDoc;
import flb.function.BooleanConsumer;
import flb.gui.DataReviewDialog;
import flb.gui.LabeledInputField;
import flb.print.PrinterDialog;
import flb.gui.PwdPromptDialog;
import flb.gui.UiGlobals;
import flb.progressBars.ProgressListenerForProgressBar;
import flb.progressBars.ProgressWorker;
import flb.seq.LinearCongruentialGen;

import flb.test.TestCase;
import flb.tests.lzw.LzwStatsCollector;

import flb.util.Bytes;
import flb.util.Formatting;
import flb.util.Reporter;
import flb.util.SmallIntBitPacking;
import flb.util.TimePoint;

// for temp test
import java.util.function.LongFunction;
import java.util.function.Supplier;
import flb.function.SupplyFromIterator;
import flb.seq.SeqCollectionOrd;
import flb.seq.SupplierSequence;
import flb.util.BitGroupSupplier;

import flb.gui.TableCellRendererWordWrap;


/**
 * Application for testing various dialogs and widgits.
 *
 * There are actually two types of tests: Pass/Fail and User-Check.
 *
 ***************************************************************************
 */
public class TestDialogs extends JFrame
{
    private static enum TestCat
    {
        ascii, compression, data, doc, enc, gui, print, prog, seq, util,
        other
        ;
    };

    private static enum DialogSelectEnum
    {
        AsciiContentTest            (TestCat.ascii, true),
        SimplePlainTextDocFormatterTest (TestCat.doc, true),
        PlainTextPageDimsReport     (TestCat.doc,   false),
        PlainTextPrinterTestPage    (TestCat.print, false),
        BinarySearchMinTest         (TestCat.util,  true),
        BitFlagGroupsTest           (TestCat.util,  true),
        TestCrc                     (TestCat.util,  true),
        TestCharHisto               (TestCat.util,  true),
        SmallIntBitPackingTest      (TestCat.util,  true),
        PasswordDialog              (TestCat.gui,   false),
        CheckIntLen                 (TestCat.other, false),
        CheckFormatPara             (TestCat.doc,   true),
        GenPrimes                   (TestCat.enc,   false),
        CheckLcg                    (TestCat.seq, false),
        CheckLcgMinDist             (TestCat.seq, false),
        CheckLcgSubRanged           (TestCat.seq, false),
        TimeRemProgStrTest          (TestCat.prog,  false),
        TableCellRendWordWrapTest   (TestCat.gui,   true),
        TestCharMap                 (TestCat.enc,   true),
        TestCompactAscii            (TestCat.ascii, true),
        TestDeltaNanoSecs           (TestCat.util,  true),
        TestDocEnc                  (TestCat.enc,   false),
        TestLongShift               (TestCat.other, false),
        TestFormatting              (TestCat.util,  true),
        TestLzwBytes                (TestCat.compression,  false),
        TestOldLzwBytes             (TestCat.compression,  false),
        //TestLzwString               (TestCat.compression,  false),
        TestReorder                 (TestCat.enc,   true),
        TestRotations               (TestCat.enc,   true),
        CollectLzwStats             (TestCat.compression, false)
        ,AllPassFail                (TestCat.other, true)
        ,Temp                       (TestCat.other, false)
        ;
        private final TestCat mCategory;
        private final boolean mIsPassFail;

        DialogSelectEnum(TestCat category, boolean isPassFail)
        {
            mCategory = category;
            mIsPassFail = isPassFail;
        }
        public TestCat getCategory()
        {
            return mCategory;
        }
        public boolean isPassFail()
        {
            return mIsPassFail;
        }
        public static DialogSelectEnum[] getSortedValues()
        {
            DialogSelectEnum[] result = values();
            Arrays.sort(
                result,
                new Comparator<DialogSelectEnum>()
                {
                    public int compare(
                        DialogSelectEnum o1, DialogSelectEnum o2)
                    {
                        int result = 0;
                        if (o1.isPassFail() == o2.isPassFail())
                        {
                            result = o1.compareTo(o2);
                        }
                        else if (o1.isPassFail())
                        {
                            result = -1;
                        }
                        else
                        {
                            result = 1;
                        }
                        return result;
                    }
                });
            return result;
        }
    }

    private final LabeledInputField mInput =
        new LabeledInputField("Input: ", "Input Value.");
    private final JComboBox<DialogSelectEnum> mActionCombo =
        new JComboBox<DialogSelectEnum>(DialogSelectEnum.getSortedValues());
    private final JMenu mActionMenu = new JMenu("Action");

    private final JFileChooser mFileChooser = new JFileChooser("./");

    private final DataReviewDialog mDataReviewDialog;
    private final PwdPromptDialog mPwdDialog = new PwdPromptDialog(this);

    private final JCheckBox mUseInput = new JCheckBox("Use Input", false);
    private final JCheckBox mUseFile = new JCheckBox("Use File", false);
    private final JCheckBox mForceBinFile =
        new JCheckBox("Force Bin File", false);
    private final JCheckBox mIsVerbose = new JCheckBox("Be Verbose", false);

    private final JButton mGoBtn = new JButton("Go");
    private final JProgressBar mProgBar = new JProgressBar();

    private final PlainTextPageDimsTestDoc mPageDimsTestDoc =
        new PlainTextPageDimsTestDoc();
    private final PrinterDialog mPrintDialog = new PrinterDialog(this, null);
    private final String mPwd;

    private int mIntLen = 0;

    /**
     * Constructor for class TestDialogs
     *
     * @param pwd String containing working directory where file-chooser
     *      should start browsing.  Use null for user home.
     *
     ***********************************************************************
     */
    public TestDialogs(String pwd)
    {
        super("Dialogs Test");
        mPwd = pwd;
        mDataReviewDialog = new DataReviewDialog(this, mPwd);

        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        if (null != mPwd)
        {
            mFileChooser.setCurrentDirectory(new File(mPwd));
        }

        setupActionMenu();
        JMenuBar menuBar = this.getJMenuBar();
        if (null == menuBar)
        {
            //System.out.println("  adding JMenuBar.");
            menuBar = new JMenuBar();
            this.setJMenuBar(menuBar);
        }
        menuBar.add(mActionMenu);

        this.setLayout(new BorderLayout());
        this.add(createControlPanel(), BorderLayout.CENTER);

        /*
        Box thisBox = Box.createVerticalBox();
        thisBox.add(mProgBar);
        thisBox.add(mGoBtn);
        this.add(thisBox, BorderLayout.SOUTH);
        */
        this.add(mGoBtn, BorderLayout.SOUTH);

        mGoBtn.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    testSelectedDialog();
                }
            });

        this.validate();
        this.pack();
        //this.repaint();

    } /* TestDialogs */

    /**
     * Creates the panel with the main data controls.
     *
     ***********************************************************************
     */
    private JPanel createControlPanel()
    {
        JPanel result = new JPanel();
        Box mainBox = Box.createVerticalBox();

        mainBox.add(mInput);
        mainBox.add(mActionCombo);
        mainBox.add(mUseInput);
        mainBox.add(mUseFile);
        mainBox.add(mForceBinFile);
        mainBox.add(mIsVerbose);

        mainBox.add(mProgBar);

        result.add(mainBox);
        return result;

    } /* createControlPanel */

    protected void setupActionMenu()
    {
        TreeMap<TestCat, JMenu> catMenuMap = new TreeMap<>();

        for (TestCat thisCat : TestCat.values())
        {
            JMenu thisMenu = new JMenu(thisCat.name(), false);
            thisMenu.setEnabled(false);
            catMenuMap.put(thisCat, thisMenu);
            mActionMenu.add(thisMenu);
        }
        for (DialogSelectEnum thisVal : DialogSelectEnum.getSortedValues())
        {
            ActionMenuListener theListener = new ActionMenuListener(thisVal);
            JMenuItem thisItem = new JMenuItem(thisVal.name());
            JMenu thisMenu = catMenuMap.get(thisVal.getCategory());
            thisMenu.add(thisItem);
            thisMenu.setEnabled(true);

            thisItem.addActionListener(theListener);
            thisItem.addItemListener(theListener);
        }
    } /* setupActionMenu */

    protected class ActionMenuListener
        implements ActionListener, ItemListener, MenuListener
    {
        private static final boolean ANNOUNCE_ALL = false;
        private final DialogSelectEnum mSelection;

        /**
         * @param selection {@link DialogSelectEnum} value tht the menu item
         *      represents.
         */
        public ActionMenuListener(DialogSelectEnum selection)
        {
            mSelection = selection;
        }

        protected void announceAction(String actionId)
        {
            if (ANNOUNCE_ALL)
            {
                System.out.println("  " + mSelection.name() + "." + actionId);
            }
        }
        protected void makeSelection()
        {
            announceAction("   makeSelection()");
            mActionCombo.setSelectedItem(mSelection);
        }

        //////////////// ActionListener methods
        /**
         * {@inheritDoc}
         */
        @Override
        public void actionPerformed(ActionEvent e)
        {
            announceAction("actionPerformed(" + e.paramString() + ")");
            // Do nothing else here
            makeSelection();
        }
        //*/
        //////////////// ItemListener methods
        /**
         * {@inheritDoc}
         */
        @Override
        public void itemStateChanged(ItemEvent e)
        {
            String changeId = "?";
            switch (e.getStateChange())
            {
            case ItemEvent.SELECTED:
                makeSelection();
                changeId = "SELECTED";
                break;
            case ItemEvent.DESELECTED:
                changeId = "DESELECTED";
                break;
            default:
                break;
            }
            announceAction("itemStateChanged(" + changeId + ")");
        }
        //*/
        //////////////// MenuListener methods
        /**
         * {@inheritDoc}
         */
        @Override
        public void menuCanceled(MenuEvent e)
        {
            announceAction("menuCanceled");
            // Do nothing else here
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void menuDeselected(MenuEvent e)
        {
            announceAction("menuDeselected");
            // Do nothing else here
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void menuSelected(MenuEvent e)
        {
            announceAction("menuSelected");
            makeSelection();
        }

    } /* class ActionMenuListener */

    protected void testSelectedDialog()
    {
        StringWriter writer = new StringWriter();
        mProgBar.setValue(0);
        runTest((DialogSelectEnum)mActionCombo.getSelectedItem(), writer);
    } /* testSelectedDialog */

    protected boolean runTest(DialogSelectEnum testId, StringWriter writer)
    {
        boolean result = false;
        switch(testId)
        {
        case DialogSelectEnum.AsciiContentTest:
            result = doAsciiContentTest(writer);
            break;
        case DialogSelectEnum.SimplePlainTextDocFormatterTest:
            result = execStdTestCase(
                new SimplePlainTextDocFormatterTest(writer), writer);
            break;
        case DialogSelectEnum.PlainTextPageDimsReport:
            mPrintDialog.promptPrint(
                new PlainTextPageDimsReportDoc(), "PageDimsReport");
            break;
        case DialogSelectEnum.PlainTextPrinterTestPage:
            mPrintDialog.promptPrint(mPageDimsTestDoc, "PrintPageTest");
            break;
        case DialogSelectEnum.BinarySearchMinTest:
            result = execStdTestCase(new BinarySearchMinimumTest(writer), writer);
            break;
        case DialogSelectEnum.BitFlagGroupsTest:
            result = execStdTestCase(new BitFlagGroupMgrTest(writer), writer);
            break;
        case DialogSelectEnum.SmallIntBitPackingTest:
            result = execStdTestCase(
                new TestSmallIntBitPacking(writer), writer);
            break;
        case DialogSelectEnum.TableCellRendWordWrapTest:
            result = doTableCellWWTest(writer);
            break;
        case DialogSelectEnum.TestCrc:
            result = execStdTestCase(new TestCrc(writer), writer);
            break;
        case DialogSelectEnum.TestCharHisto:
            result = execStdTestCase(new TestCharHisto(writer), writer);
            break;
        case DialogSelectEnum.PasswordDialog:
            result = doPwdPrompt();
            break;
        case DialogSelectEnum.CheckIntLen:
            result = doIntLenCheck();
            break;
        case DialogSelectEnum.CheckFormatPara:
            result = execStdTestCase(new CheckFormatParagraph(writer), writer);
            break;
        case DialogSelectEnum.GenPrimes:
            result = doGenPrimes(writer);
            break;
        case DialogSelectEnum.CheckLcg:
            result = doLcgCheck(LcgTypeEnum.Normal, writer);
            break;
        case DialogSelectEnum.CheckLcgMinDist:
            result = doLcgCheck(LcgTypeEnum.MinDist, writer);
            break;
        case DialogSelectEnum.CheckLcgSubRanged:
            result = doLcgCheck(LcgTypeEnum.SubRanged, writer);
            break;
        case DialogSelectEnum.TimeRemProgStrTest:
            result = doTimeRemProgStrTest(writer);
            break;
        case DialogSelectEnum.TestDocEnc:
            result = doDocEncTest(writer);
            break;
        case DialogSelectEnum.TestLongShift:
            result = doLongShiftCheck(writer);
            break;
        case DialogSelectEnum.TestFormatting:
            result = execStdTestCase(new UtilFormattingTests(writer), writer);
            break;
        case DialogSelectEnum.TestLzwBytes:
            result = doTestLzwBytes(writer);
            break;
        case DialogSelectEnum.TestOldLzwBytes:
            result = doTestOldLzwBytes(writer);
            break;
        /*
        case DialogSelectEnum.TestLzwString:
            result = doTestLzwString(writer);
            break;
        */
        case DialogSelectEnum.TestCharMap:
            result = execStdTestCase(new CharMapTest(writer), writer);
            break;
        case DialogSelectEnum.TestCompactAscii:
            result = execStdTestCase(new TestCompactAscii(writer), writer);
            break;
        case DialogSelectEnum.TestDeltaNanoSecs:
            result = execStdTestCase(new TestDeltaNanoSecs(writer), writer);
            break;
        case DialogSelectEnum.TestReorder:
            result = execStdTestCase(new TestReorder(writer), writer);
            break;
        case DialogSelectEnum.TestRotations:
            result = execStdTestCase(new RotTest(writer), writer);
            break;
        case DialogSelectEnum.CollectLzwStats:
            result = doLzwStats(writer);
            break;
        case DialogSelectEnum.AllPassFail:
            result = doAllPassFail(writer);
            break;
        case DialogSelectEnum.Temp:
            result = doTempCheck(writer);
            break;
        default:
            informUser(
                "Test not implemented : "
                + mActionCombo.getSelectedItem().toString(),
                "Result");
            break;
        }
        return result;
    } /* runTest */

    protected void informUser(String msg)
    {
        informUser(msg, null);
    } /* informUser */

    protected void informUser(String msg, String title)
    {
        JOptionPane.showMessageDialog(
            this, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Flag used to aggregate output from multiple tests */
    private boolean mPostponeDataReview = false;

    private void addMultiPassFail(StringWriter writer, boolean isPass)
    {
        if (isPass)
        {
            writer.write("======== Pass ========\n\n");
        }
        else
        {
            writer.write("******** FAIL ********\n\n");
        }
    }

    /**
     * Test method to perform all "standard tests".
     *
     * @param writer Writer to use for user feedback.
     */
    protected boolean doAllPassFail(StringWriter writer)
    {
        mGoBtn.enable(false);
        ProgressWorker<Boolean,Boolean> task =
            new ProgressWorker<>()
            {
                @Override
                protected Boolean doInBackground()
                {
                    return execAllPassFail(writer);
                }
            };
        Reporter reporter =
            new Reporter()
            {
                @Override
                protected void record(Reporter.Level lvl, String msg)
                {
                    writer.write("All Pass/Fail Prog Listener " + msg + "\n");
                }
            };
        ProgressListenerForProgressBar progListener =
            new ProgressListenerForProgressBar(mProgBar, reporter);
        progListener.setEnabler(mBackgroundEnableFunction);
        task.addPropertyChangeListener(progListener);
        task.execute();
        return true;
    } /* doAllPassFail */

    /**
     * Test method to execute all "standard tests".
     *
     * @param writer Writer to use for user feedback.
     */
    protected boolean execAllPassFail(StringWriter writer)
    {
        boolean isFirst = true;
        boolean prevPass = false;
        int passCnt = 0;
        int failCnt = 0;

        mPostponeDataReview = true;
        mProgBar.setMaximum(DialogSelectEnum.values().length);

        for (DialogSelectEnum thisTest : DialogSelectEnum.values())
        {
            try
            {
                if (thisTest.isPassFail()
                    && (DialogSelectEnum.AllPassFail != thisTest))
                {
                    if (isFirst)
                    {
                        isFirst = false;
                    }
                    else
                    {
                        addMultiPassFail(writer, prevPass);
                    }
                    prevPass = runTest(thisTest, writer);
                    if (prevPass)
                    {
                        ++passCnt;
                    }
                    else
                    {
                        ++failCnt;
                    }
                }
            }
            catch (Exception ex)
            {
                writer.write("Exception occurred: " + ex.toString() + "\n");
                ++failCnt;
            }
            mProgBar.setValue(thisTest.ordinal() + 1);
        }
        mPostponeDataReview = false;
        //mGoBtn.enable(true);

        addMultiPassFail(writer, prevPass);
        writer.write(
            "  "
            + Integer.toString(passCnt) + " test(s) passed, "
            + Integer.toString(failCnt) + " test(s) failed.\n");
        //mDataReviewDialog.show(writer.toString());
        mBkgWriter = writer;

        return ((0 == failCnt) && (0 < passCnt));
    } /* execAllPassFail */

    /**
     * Test method for "temporary" tests that exist to help understand
     * functionality.  These are likely to be replaced by others and
     * typically do not provide pass/fail information.
     *
     * "Input Value" integer is used to select from a few tests.
     * Bad integer exception is ignored causing a "default" test to run.
     * The "default" is usually the most recently added test.
     */
    protected boolean doTempCheck(StringWriter writer)
    {
        int selection = 0;
        try
        {
            selection = mInput.getInt();
        }
        catch (Exception ex)
        {
            // ignore
        }
        switch (selection)
        {
        /*
        case 1:
            execTempCheckTableCellRendererWW(writer);
            break;//*/
        case 0:
        default:
            execTempCheckBitGroupSupply(writer);
            break;
        }
        if (!mPostponeDataReview)
        {
            mDataReviewDialog.show(writer.toString());
        }
        return false;
    }

    /**
     * Temp-Check method chosen based upon "Input Value"
     *
     * This populates the given writer, but does not display it.
     *
     * *** Obsolete *** /
    protected void execTempCheckTableCellRendererWW(StringWriter writer)
    {
        writer.write("---- TableCellRendererWordWrap Info ----\n");
        writer.write("    --------------------------------\n");
        writer.write(" --- RequiredWidths ---\n");
        writer.write(TableCellRendererWordWrap.getRequiredWidthsTestInfo());
        writer.write(" --- PrefHeight ---\n");
        writer.write(TableCellRendererWordWrap.getPrefHeightTestInfo());
        writer.write(" --- Sizing ---\n");
        writer.write(TableCellRendererWordWrap.getSizingTestInfo());

        //writer.write(" --- ~ ---\n");
        //writer.write(TableCellRendererWordWrap.get~TestInfo());
    }
    // *** */

    /**
     * Temp-Check method chosen based upon "Input Value"
     *
     * This populates the given writer, but does not display it.
     */
    protected boolean execTempCheckBitGroupSupply(StringWriter writer)
    {
        boolean pass = false;
        List<Integer> srcList = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9);
        byte srcBitCnt = 4;
        byte initGrpSize = 5;
        //
        // 0001 0010 0011 0100 0101 0110 0111 1000 1001
        //      ^     ^     ^     ^      ^     ^     ^
        //      2     8    1A     5      C    1E     4
        // remainder is one bit = 1
        //
        List<Integer> expList =
            Arrays.asList(2, 8, 0x1A, 5, 0xC, 0x1E, 4);
        LongFunction<Integer> longToInt =
            (v)->Integer.valueOf(Long.valueOf(v).intValue());
        int remBitCnt = 1;
        int remBitVal = 1;
        Supplier<Integer> src = null;
        String id = "Short";
        boolean isShort = true;

        for (int j = 0; j < 2; ++j)
        {
            if (isShort)
            {
                src = new SupplyFromIterator<>(srcList.iterator());
            }
            else
            {
                src =
                    new SupplierSequence<Integer>(
                        new SeqCollectionOrd<>(srcList));
            }
            BitGroupSupplier<Integer, Integer> bitSupply =
                new BitGroupSupplier<Integer, Integer>(
                    src, srcBitCnt, longToInt, initGrpSize);

            int i = 0;
            for (Integer thisInt : expList)
            {
                final Integer thisGrp = bitSupply.get();
                if (thisGrp != thisInt)
                {
                    writer.write(
                        "FAIL: Expected value mismatch at group "
                        + Integer.toString(i)
                        + "\n");
                    writer.write(
                        "    Expected 0x"
                        + Integer.toHexString(thisInt)
                        + ", got 0x"
                        + Integer.toHexString(thisGrp)
                        + "\n");
                    break;
                }
                ++i;
            }

            if (expList.size() == i)
            {
                if (bitSupply.isEmpty())
                {
                    writer.write("FAIL: Supply unexpectedly empty.\n");
                }
                else if (bitSupply.isBufferEmpty())
                {
                    writer.write(
                        "FAIL: Supply buffer unexpectedly empty"
                        + " before getting last.\n");
                }
                else
                {
                    Integer thisGrp = bitSupply.get();
                    if (isShort)
                    {
                        if (null != thisGrp)
                        {
                            writer.write(
                                "FAIL: Supply unexpectedly returned 0x"
                                + Integer.toHexString(thisGrp)
                                + " when expected empty source.\n");
                        }
                        else
                        {
                            /*
                            writer.write(
                                "Info: " + bitSupply.getTransformBuff().toString()
                                + "\n");
                            //*/
                            Integer lastGrp = bitSupply.getBitGroup((byte)1);
                            if (null == lastGrp)
                            {
                                writer.write(
                                    "FAIL: Supply returned null for last bit\n");
                            }
                            else
                            {
                                if (1 != lastGrp)
                                {
                                    writer.write(
                                        "FAIL: Unexpected mismatch at last group "
                                        + Integer.toString(i)
                                        + "\n");
                                    writer.write(
                                        "    Expected 1, got 0x"
                                        + Integer.toHexString(lastGrp)
                                        + "\n");
                                }
                                if (bitSupply.isEmpty())
                                {
                                    pass = true;
                                }
                                else
                                {
                                    writer.write(
                                        "FAIL: Supply not empty after last.\n");
                                }
                            }
                        }
                    }
                    else // not isShort
                    {
                        if (null == thisGrp)
                        {
                            writer.write(
                                "FAIL: Unlimited-Supply unexpectedly returned"
                                + " null.\n");
                        }
                        else
                        {
                            int expVal =
                                (remBitVal << (initGrpSize - remBitCnt)) + srcList.get(0);
                            /*
                            writer.write(
                                "Info: " + bitSupply.getTransformBuff().toString()
                                + "\n");
                            //*/
                            if (expVal != thisGrp)
                            {
                                writer.write(
                                    "FAIL: Unexpected mismatch at last group "
                                    + Integer.toString(i)
                                    + "\n");
                                writer.write(
                                    "    Expected 0x"
                                    + Integer.toString(expVal)
                                    + ", got 0x"
                                    + Integer.toHexString(thisGrp)
                                    + "\n");
                            }
                            if (!bitSupply.isEmpty())
                            {
                                pass = true;
                            }
                            else
                            {
                                writer.write(
                                    "FAIL: Supply empty after last src-val.\n");
                            }
                        }
                    } // end if isShort else
                } // end if isEmpty || isBufferEmpty else
            }
            if (pass)
            {
                writer.write(id + "-Test passed!\n");
            }
            else
            {
                //*
                writer.write(
                    "Info: " + bitSupply.getTransformBuff().toString() + "\n");
                //*/
                writer.write(id + "-Test FAILED\n");
            }
            id = "Unlimited";
            isShort = false;
        } // end for j
        return pass;
    } /* execTempCheckBitGroupSupply */

    protected boolean doPwdPrompt()
    {
        if (mUseInput.isSelected())
        {
            mPwdDialog.setPassword(mInput.getText());
        }
        mPwdDialog.showPrompt();

        StringBuilder buff = new StringBuilder();

        buff.append("Curr Pwd = '");
        buff.append(mPwdDialog.getPassword());
        buff.append("'");
        JOptionPane.showMessageDialog(
            this, buff.toString(), "Result", JOptionPane.INFORMATION_MESSAGE);
        return true;

    } /* doPwdPrompt */

    protected void setIntLen()
    {
        int i = 1;
        int len = 0;

        while ((i != 0) && (65 > len))
        {
            i = i << 1;
            ++len;
        }
        mIntLen = len;

    } /* setIntLen */

    protected boolean doIntLenCheck()
    {
        setIntLen();

        JOptionPane.showMessageDialog(
            this, Integer.toString(mIntLen), "Result", JOptionPane.INFORMATION_MESSAGE);
        return true;
    } /* doIntLenCheck */

    /*
    protected boolean doTestLzwString()
    {
        String inputStr = mInput.getText();
        String compStr = LzwString.compress(inputStr);
        String decStr = "";//LzwString.decompress(compStr);
        String successStr = null;
        boolean success = inputStr.equals(decStr);
        StringBuilder result = new StringBuilder();

        result.append("input = '" + inputStr + "'\n");
        result.append("inLen = " + Integer.toString(inputStr.length()) + "\n");

        result.append("comp  = '" + compStr + "'\n");
        result.append("cLen  = " + Integer.toString(compStr.length()) + "\n");

        result.append("deco  = '" + decStr + "'\n");
        result.append("decLn = " + Integer.toString(decStr.length()) + "\n");

        successStr = Boolean.toString(success);

        result.append("\nPass = " + successStr + "\n");

        JOptionPane.showMessageDialog(
            this, result.toString(), "Result", JOptionPane.INFORMATION_MESSAGE);
        return success;
    } /* doTestLzwString */

    protected String dumpBytes(String label, List<Byte> bytes)
    {
        StringBuilder buff = new StringBuilder(label);
        String indent = "    ";
        final int MAX_CNT = 16;
        int curCnt = 0;

        if (bytes.size() > MAX_CNT)
        {
            curCnt = MAX_CNT;
        }

        for (Byte thisByte : bytes)
        {
            if (MAX_CNT <= curCnt)
            {
                buff.append("\n");
                curCnt = 0;
            }
            if (0 == curCnt)
            {
                buff.append(indent);
            }
            else
            {
                buff.append(" ");
            }
            String hexStr = Integer.toHexString(thisByte).toUpperCase();
            if (2 <= hexStr.length())
            {
                buff.append(hexStr.substring(hexStr.length() - 2));
            }
            else
            {
                buff.append("0");
                buff.append(hexStr);
            }
            curCnt++;
        }
        buff.append("\n");
        return buff.toString();

    } /* dumpBytes */

    protected boolean doAsciiContentTest(StringWriter writer)
    {
        boolean result = false;
        AsciiContentTest tc = new AsciiContentTest(writer);

        try
        {
            if (mUseInput.isSelected())
            {
                tc.addTestCase(mInput.getText());
            }
            if (mUseFile.isSelected())
            {
                // browse for file
                int retVal = mFileChooser.showOpenDialog(this);

                if (JFileChooser.APPROVE_OPTION == retVal)
                {
                    File theFile = mFileChooser.getSelectedFile();
                    String fileName = theFile.getName();
                    String tcName = "File: " + fileName;

                    if (isTextFileName(fileName))
                    {
                        String fileContent = getTextFileContent(theFile);
                        tc.addTestCase(fileContent, tcName);
                    }
                    else
                    {
                        List<Byte> fileContent = getBinFileContent(theFile);
                        tc.addTestCase(fileContent, tcName);
                    }
                }
            }
            result = execStdTestCase(tc, writer);
        }
        catch (Exception ex)
        {
            writer.write("\n" + ex.getLocalizedMessage() + "\n");
            if (!mPostponeDataReview)
            {
                mDataReviewDialog.show(writer.toString());
            }
        }
        return result;
    } /* doAsciiContentTest */

    protected boolean doTableCellWWTest(StringWriter writer)
    {
        boolean result = false;
        TableCellRendererWordWrapTest tc =
            new TableCellRendererWordWrapTest(writer);

        try
        {
            if (mUseInput.isSelected())
            {
                tc.addTestCase(mInput.getText(), 0);
            }
            result = execStdTestCase(tc, writer);
        }
        catch (Exception ex)
        {
            writer.write("\n" + ex.getLocalizedMessage() + "\n");
            if (!mPostponeDataReview)
            {
                mDataReviewDialog.show(writer.toString());
            }
        }
        return result;
    } /* doTableCellWWTest */

    protected boolean doLzwStats(StringWriter writer)
    {
        boolean result = false;
        try
        {
            boolean useInput = mUseInput.isSelected();
            boolean useFile = mUseFile.isSelected();
            boolean forceBin = mForceBinFile.isSelected();

            LzwStatsCollector tc = new LzwStatsCollector(writer);

            if (!(useInput || useFile))
            {
                informUser("Must select 'Use Input' or 'Use File', or both");
            }
            else
            {
                if (useInput)
                {
                    tc.addTestCase(mInput.getText());
                }
                if (useFile)
                {
                    // browse for files/directories
                    informUser(
                        "File/Directory selection will continue until Cancelled.");

                    mFileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
                    int retVal = JFileChooser.APPROVE_OPTION;

                    do
                    {
                        retVal = mFileChooser.showOpenDialog(this);
                        if (JFileChooser.APPROVE_OPTION == retVal)
                        {
                            tc.addTestSource(
                                mFileChooser.getSelectedFile(), forceBin);
                        }
                    }
                    while (JFileChooser.APPROVE_OPTION == retVal);
                    mFileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
                }
                result = execStdTestCase(tc, writer);
            }
        }
        catch (Exception ex)
        {
            writer.write("\n" + ex.getLocalizedMessage() + "\n");
            if (!mPostponeDataReview)
            {
                mDataReviewDialog.show(writer.toString());
            }
        }
        return result;
    } /* doAsciiContentTest */

    protected boolean doTestLzwBytes(StringWriter writer)
    {
        boolean result = false;
        LzwBytesTestCase tc = new LzwBytesTestCase(writer);

        try
        {
            if (mUseInput.isSelected())
            {
                tc.addTestCase(mInput.getText());
            }
            if (mUseFile.isSelected())
            {
                // browse for file
                int retVal = mFileChooser.showOpenDialog(this);

                if (JFileChooser.APPROVE_OPTION == retVal)
                {
                    File theFile = mFileChooser.getSelectedFile();
                    String fileName = theFile.getName();
                    String tcName = "File: " + fileName;

                    if (isTextFileName(fileName))
                    {
                        String fileContent = getTextFileContent(theFile);
                        //tc.addTestCase(fileContent, tcName);
                        tc.addTestCase(fileContent);
                    }
                    else
                    {
                        List<Byte> fileContent = getBinFileContent(theFile);
                        tc.addTestCase(tcName, fileContent);
                    }
                }
            }
            result = execStdTestCase(tc, writer);
        }
        catch (Exception ex)
        {
            writer.write("\n" + ex.getLocalizedMessage() + "\n");
            if (!mPostponeDataReview)
            {
                mDataReviewDialog.show(writer.toString());
            }
        }
        return result;
    } /* doTestLzwBytes */

    protected boolean doTestOldLzwBytes(StringWriter writer)
    {
        boolean result = false;
        OldLzwBytesTestCase tc = new OldLzwBytesTestCase(writer);

        try
        {
            if (mUseInput.isSelected())
            {
                tc.addTestCase(mInput.getText());
            }
            if (mUseFile.isSelected())
            {
                // browse for file
                int retVal = mFileChooser.showOpenDialog(this);

                if (JFileChooser.APPROVE_OPTION == retVal)
                {
                    File theFile = mFileChooser.getSelectedFile();
                    String fileName = theFile.getName();
                    String tcName = "File: " + fileName;

                    if (isTextFileName(fileName))
                    {
                        String fileContent = getTextFileContent(theFile);
                        //tc.addTestCase(fileContent, tcName);
                        tc.addTestCase(fileContent);
                    }
                    else
                    {
                        List<Byte> fileContent = getBinFileContent(theFile);
                        tc.addTestCase(tcName, fileContent);
                    }
                }
            }
            result = execStdTestCase(tc, writer);
        }
        catch (Exception ex)
        {
            writer.write("\n" + ex.getLocalizedMessage() + "\n");
            if (!mPostponeDataReview)
            {
                mDataReviewDialog.show(writer.toString());
            }
        }
        return result;
    } /* doTestOldLzwBytes */

    /* Obsolete
    protected void doTestOldLzwFile()
    {
        StringWriter writer = new StringWriter();
        String fileName = "?";
        try
        {
            // browse for file
            int retVal = mFileChooser.showOpenDialog(this);

            if (JFileChooser.APPROVE_OPTION == retVal)
            {
                File theFile = mFileChooser.getSelectedFile();
                fileName = theFile.getName();

                writer.write("file = '" + fileName + "'\n\n");
                byte fileBytes[] = Files.readAllBytes(theFile.toPath());
                List<Byte> bytesIn = new LinkedList<Byte>();

                for (int i = 0; fileBytes.length > i; ++i)
                {
                    bytesIn.add(fileBytes[i]);
                }
                //result.append("input: " + dumpBytes(bytesIn));
                //result.append(
                //    "inLen  = " + Integer.toString(bytesIn.size()) + "\n");

                OldLzwBytesTestCase tc = new OldLzwBytesTestCase(writer);
                tc.addTestCase(fileName, bytesIn);
                if (LzwBytesImplementation.isInputCompatibleList(bytesIn, 7))
                {
                    tc.setupAsciiSizeTests();
                    tc.setupNoexceptByteSizeTests();
                }
                execStdTestCase(tc, writer);
            }
        }
        catch (Exception ex)
        {
            writer.write("\n" + ex.getLocalizedMessage() + "\n");
            if (!mPostponeDataReview)
            {
                mDataReviewDialog.show(writer.toString());
            }
        }
    } /* doTestOldLzwFile */

    private static Set<String> TEXT_FILE_EXTS =
        new TreeSet<>(Arrays.asList(
            "txt", "log", "html", "htm", "xml",
            "h", "cpp", "cc", "py", "java"));

    protected boolean isTextFileName(String fileName)
    {
        String[] parts = fileName.split("\\.");
        String ext = parts[parts.length - 1].toLowerCase();
        return (!mForceBinFile.isSelected()) && TEXT_FILE_EXTS.contains(ext);
    } /* isTextFileName */

    protected static String getTextFileContent(File theFile)
        throws IOException
    {
        return Files.readString(theFile.toPath());
    } /* getTextFileContent */

    protected static List<Byte> getBinFileContent(File theFile)
        throws IOException
    {
        byte fileBytes[] = Files.readAllBytes(theFile.toPath());

        return Bytes.asList(fileBytes);
    } /* getBinFileContent */

    private static class TestDocGen
    {
        private static final int MIN_CHAR_CNT = 10;
        private static final int WORD_LEN_DITHER = 4;
        private static final Set<Character> CTL_CHARS =
            new TreeSet<>(Arrays.asList('\t', '\n'));
        private static final flb.ascii.AsciiCharList ASCII_CHAR_LIST =
            new flb.ascii.AsciiCharList(' ', '\u007E');

        private final java.util.Random mRandGen = new java.util.Random(23);
        private final int mDocSize;
        private final String mDocAscii;

        public TestDocGen(int charCnt)
        {
            mDocSize = (MIN_CHAR_CNT > charCnt) ? MIN_CHAR_CNT : charCnt;
            mDocAscii = genDocStr();
        }

        public Set<Character> getCtlChars()
        {
            return CTL_CHARS;
        }
        public String getCodedAscii()
        {
            return mDocAscii;
        }

        private String genDocStr()
        {
            StringBuilder buff = new StringBuilder(mDocSize);

            int wordSize = 5;
            int colCnt = 4;
            int curCol = 0;
            boolean isEmptyLine = true;

            while (buff.length() < mDocSize)
            {
                if (isEmptyLine)
                {
                    isEmptyLine = false;
                }
                else if (curCol < colCnt)
                {
                    buff.append('\t');
                    curCol++;
                }
                else
                {
                    buff.append('\n');
                    wordSize++;
                    colCnt++;
                    curCol = 0;
                }
                buff.append(
                    genWord(wordSize + mRandGen.nextInt(WORD_LEN_DITHER)));
            }
            return buff.toString();
        }

        private String genWord(int len)
        {
            StringBuilder buff = new StringBuilder(len);

            for (int i = 0; i < len; ++i)
            {
                buff.append(nextChar());
            }
            return buff.toString();
        }
        private Character nextChar()
        {
            int index = mRandGen.nextInt(ASCII_CHAR_LIST.size());
            return ASCII_CHAR_LIST.get(index);
        }
    } /* class TestDocGen */

    protected boolean doDocEncTest(StringWriter writer)
    {
        boolean isVerbose = mIsVerbose.isSelected();
        List<Byte> prevEncDoc = null;
        byte lvl = 0;
        boolean okay = true;
        boolean docLenOkay = true;
        int docLen = 55; // default length

        if (mUseInput.isSelected())
        {
            try
            {
                docLen = mInput.getInt();
            }
            catch (Exception ex)
            {
                docLenOkay = false;
                writer.write(ex.getMessage());
                writer.write("\n\n*** Test Aborted before start ***\n");
            }
        }
        else
        {
            writer.write("Using default doc-length of ");
            writer.write(Integer.toString(docLen));
            writer.write("\n");
        }
        TimePoint startTime = new TimePoint();

        if (docLenOkay) try
        {
            final TestDocGen docGen = new TestDocGen(docLen);
            final String testDoc = docGen.getCodedAscii();
            final Set<Character> ctlChars = docGen.getCtlChars();
            final EncMgrForTest encMgr = new EncMgrForTest();

            writer.write("    Test Doc size is ");
            writer.write(Integer.toString(testDoc.length()));
            writer.write("\n");

            while ((lvl < 22) && okay)
            {
                writer.write("Test level ");
                if (10 > lvl)
                {
                    writer.write(" ");
                }
                writer.write(Integer.toString(lvl));
                writer.write(": ");

                startTime.setNow();

                encMgr.setLevel(lvl);
                List<Byte> encDoc =
                    encMgr.encrypt(
                        testDoc,
                        ctlChars,
                        true,
                        "",
                        null);
                if (isVerbose)
                {
                    writer.write("\n    Enc size is ");
                    writer.write(Integer.toString(encDoc.size()));
                    writer.write("\n");
                }
                String decDoc =
                    encMgr.decrypt(new ArrayList<>(encDoc), "", null);
                String elapsedStr =
                    startTime.getElapsedTime().toSecsString();

                if (isVerbose)
                {
                    writer.write("    Dec size is ");
                    writer.write(Integer.toString(decDoc.length()));
                    writer.write("\n    ");
                }
                //flb.test.TestCase.dumpBytes(System.out, "  encDoc", encDoc, 8);

                if (null != prevEncDoc)
                {
                    if (prevEncDoc.equals(encDoc))
                    {
                        writer.write("Enc not new??? ");
                        System.out.println("Enc not new?");
                        //okay = false;
                    }
                    else
                    {
                        writer.write("Enc diff okay. ");
                    }
                    //writer.write(expectEq(prevEncDoc, encDoc, (8 < lvl)));
                }
                if (testDoc.equals(decDoc))
                {
                    writer.write("Dec pass. ");
                }
                else
                {
                    writer.write("Dec fail.\n");
                    writer.write(decDoc);
                    okay = false;
                }
                writer.write(" elapsed secs = ");
                writer.write(elapsedStr);
                writer.write("\n");
                prevEncDoc = encDoc;
                ++lvl;
            } // end while more levels
        }
        catch (Exception ex)
        {
            writer.write("\n");
            StringWriter stringWriter = new StringWriter();
            PrintWriter stackWriter = new PrintWriter(stringWriter);
            ex.printStackTrace(stackWriter);
            stackWriter.close();
            writer.write(stringWriter.toString());
        }
        if (!mPostponeDataReview)
        {
            mDataReviewDialog.show(writer.toString());
        }
        return okay;
    } /* doDocEncTest */

    protected boolean doLongShiftCheck(StringWriter writer)
    {
        if (0 == mIntLen)
        {
            setIntLen();
        }
        int ival = 1 << (mIntLen - 2);
        long val = (long)ival;
        long pval = val;

        //writer.write("base int:   ");
        //writer.write(Integer.toHexString(ival));
        //writer.write("\n");

        for (int i = 0; i <= 36 && 0 != val; ++i)
        {
            writer.write("[");
            writer.write(Integer.toString(i));
            writer.write("]: ");
            writer.write(Long.toHexString(val));
            writer.write(" << 1 = ");
            pval = val;
            val = val << 1;
            writer.write(Long.toHexString(val));
            writer.write("\n");
        }
        val = pval >> 1;
        writer.write("[xx]: ");
        writer.write(Long.toHexString(pval));
        writer.write(" >> 1 = ");
        writer.write(Long.toHexString(val));
        writer.write("\n");

        val = pval >>> 1;
        writer.write("[,]: ");
        writer.write(Long.toHexString(pval));
        writer.write(" >>> 1 = ");
        writer.write(Long.toHexString(val));
        writer.write("\n");

        if (!mPostponeDataReview)
        {
            mDataReviewDialog.show(writer.toString());
        }
        return true;
    } /* doLongShiftCheck */

    private Integer mPrimeLimit = Integer.valueOf(65600);
    protected boolean doGenPrimes(StringWriter writer)
    {
        boolean result = false;

        try
        {
            String answer =
                JOptionPane.showInputDialog(
                    this, "Enter prime max limit", mPrimeLimit.toString());
            Integer limit = Integer.parseInt(answer);
            PrimeTest thisTest = new PrimeTest(limit, writer);
            mPrimeLimit = limit;
            result = execStdTestCase(thisTest, writer);
        }
        catch (Exception ex)
        {
            writer.write(ex.getLocalizedMessage());
            if (!mPostponeDataReview)
            {
                mDataReviewDialog.show(writer.toString());
            }
        }
        return result;

    } /* doGenPrimes */

    private final LcgParamRequestDialog mLcgParamDlg =
        new LcgParamRequestDialog(this);
    protected boolean doLcgCheck(LcgTypeEnum lcgType, StringWriter writer)
    {
        boolean result = false;
        mLcgParamDlg.setLcgType(lcgType);
        mLcgParamDlg.setVisible(true);

        if (mLcgParamDlg.isSaveNeeded())
        {
            List<Integer> valList = new LinkedList<>();

            try
            {
                //LinearCongruentialGen lcg = mLcgParamDlg.getLcg();
                flb.seq.SequenceBoundable<Integer> lcg = mLcgParamDlg.getLcg();
                int range = mLcgParamDlg.getRange();

                for (int i = 0; i < range; ++i)
                {
                    if ((0 == (i % 10)) && (0 != i))
                    {
                        writer.write("\n");
                    }
                    int val = lcg.next();
                    valList.add(val);
                    writer.write(" ");
                    writer.write(
                        Formatting.prefixToWidth(
                            ' ', 4, Integer.toString(val)));
                }
                // check stats
                result = true;
            }
            catch (Exception ex)
            {
                writer.write("\n" + ex.getLocalizedMessage());
            }
            if (!mPostponeDataReview)
            {
                mDataReviewDialog.show(writer.toString());
            }
            // verbose->show plots
        }
        return result;
    } /* doLcgCheck */

    protected boolean doTimeRemProgStrTest(StringWriter writer)
    {
        boolean result = false;

        try
        {
            ProgStrGenTimeRemTest thisTest =
                new ProgStrGenTimeRemTest(writer);

            result = execStdTestCase(thisTest, writer);
        }
        catch (Exception ex)
        {
            writer.write(ex.getLocalizedMessage());
            if (!mPostponeDataReview)
            {
                mDataReviewDialog.show(writer.toString());
            }
        }
        return result;
    } /* doTimeRemProgStrTest */

    /**
     * Standard test case method using separate StringWriter for user
     * feedback.
     *
     * @param thisTest TestCase to run.
     */
    protected void doTestSeparateWriter(TestCase thisTest)
    {
        execStdTestCase(thisTest,  new StringWriter());

    } /* doStdTestUsingStringWriter */

    /**
     * Executes a standard test case method using a separate
     * StringWriter.
     *
     * Runs the test using a potentially different for the user report
     * rather than the one in use by the TestCase itself.
     *
     * @param thisTest TestCase to run.
     * @param writer Writer to use for user feedback.
     *
     * @return True if test passed, false otherwise
     */
    protected boolean execStdTestCase(TestCase thisTest, Writer writer)
    {
        boolean isPass = true;
        thisTest.setVerbose(mIsVerbose.isSelected());

        try
        {
            if (thisTest instanceof ProgStrGenTimeRemTest)
            {
                mBkgTestCase = (ProgStrGenTimeRemTest)thisTest;
                mGoBtn.enable(false);
                mBkgWriter = writer;
                isPass =
                    mBkgTestCase.execBackgroundTests(
                        mBackgroundEnableFunction, mPostponeDataReview);
            }
            else
            {
                isPass = thisTest.runTests();
                thisTest.announceFinalReport(writer);
                if (!mPostponeDataReview)
                {
                    mDataReviewDialog.show(writer.toString());
                }
            }
        }
        catch (Exception ex)
        {
            informUser(ex.toString());
        }
        return isPass;

    } /* execStdTestCase */

    private ProgStrGenTimeRemTest mBkgTestCase = null;
    private Writer mBkgWriter = null;

    private final BooleanConsumer mBackgroundEnableFunction =
        (t)->{
            /*
            System.out.println(
                "BEF(" + Boolean.toString(t)
                + "): PDR=" + Boolean.toString(mPostponeDataReview)
                + (t ? "\n": "")
                );
            //*/
            mGoBtn.setEnabled(t && !mPostponeDataReview);

            if (t)
            {
                if (null != mBkgTestCase)
                {
                    mBkgTestCase.announceFinalReport(mBkgWriter);
                }
                if (!mPostponeDataReview)
                {
                    if (null != mBkgWriter)
                    {
                        showDataReview(mBkgWriter.toString());
                    }
                }
                mBkgTestCase = null;
                mBkgWriter = null;
            }
        };
    private void showDataReview(String msg)
    {
        mDataReviewDialog.show(msg);
    }

    /**
     * Application main entry point.
     *
     * @param args Array of argument strings supplied to the application.
     *
     ***********************************************************************
     */
    public static void main(String[] args)
    {
        try
        {
            //System.out.println(UiGlobals.largestDim().toString());
            String pwd = null;
            if (0 < args.length)
            {
                pwd = args[0];
                System.out.println("pwd='" + pwd + "'");
            }
            TestDialogs ui = new TestDialogs(pwd);
            ui.setVisible(true);
        }
        catch (Exception ex)
        {
            ex.printStackTrace();
        }

    } /* main */
}
