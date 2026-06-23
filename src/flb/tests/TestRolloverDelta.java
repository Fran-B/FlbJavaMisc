/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250305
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
package flb.tests;

import java.awt.BorderLayout;
import java.awt.Dimension;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.awt.Font;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
//import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;

import flb.gui.LabeledInputField;

/**
 * Application to prove rollover math works.
 *
 *
 ***************************************************************************
 */
public class TestRolloverDelta extends JFrame
{
    private final JTextArea mTextPanel = new JTextArea();
    private final JComboBox<Integer> mComboCounterBitCount =
        new JComboBox<>(createIntArray(1, 16));
    private final JComboBox<Integer> mComboTruncateBitCount =
        new JComboBox<>(createIntArray(3, 16));
    private final JComboBox<Integer> mComboStartValDelta =
        new JComboBox<>(createIntArray(1, 8));
    private final JComboBox<Integer> mComboIncrementVal =
        new JComboBox<>(createIntArray(1, 16));

    /**
     * Default constructor for class TestRolloverDelta
     *
     ***********************************************************************
     */
    public TestRolloverDelta()
    {
        super("Rollover Math Test");

        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.setLayout(new BorderLayout());

        this.add(createControlPanel(), BorderLayout.NORTH);
        this.add(createScrollPanel(), BorderLayout.CENTER);

        this.setSize(1600, 10100);
        this.validate();
        this.pack();
        
    } /* TestRolloverDelta */

    /**
     * Creates the panel with the main data controls.
     *
     ***********************************************************************
     */
    private JPanel createControlPanel()
    {
        JPanel result = new JPanel();
        Box mainBox = Box.createVerticalBox();

        mainBox.add(
            labeledComboBox("Counter Bit Count", mComboCounterBitCount, 8));
        mainBox.add(
            labeledComboBox("Truncate Bit Count", mComboTruncateBitCount, 4));
        mainBox.add(
            labeledComboBox("Ticks Before Rollover", mComboStartValDelta, 4));
        mainBox.add(
            labeledComboBox("Ticks Between Readings", mComboIncrementVal, 3));

        JButton goBtn = new JButton("Go");
        goBtn.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    runTest();
                }
            });

        mainBox.add(Box.createVerticalStrut(2));
        mainBox.add(goBtn);

        result.add(mainBox);
        return result;

    } /* createControlPanel */

    /**
     * Creates the panel containing the scrollable text area.
     *
     ***********************************************************************
     */
    private JComponent createScrollPanel()
    {
        Font origTextFont = mTextPanel.getFont();
        int fontSize = origTextFont.getSize();
        if (11 < fontSize)
        {
            //System.out.println("Orig font size = " + Integer.toString(fontSize));
            fontSize = 11;
        }
        mTextPanel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, fontSize));

        JScrollPane result = new JScrollPane(mTextPanel);
        Dimension dim = new Dimension(100, 100);
        result.setMinimumSize(new Dimension(100, 100));
        result.setPreferredSize(new Dimension(200, 200));

        // Scroll to top
        result.getVerticalScrollBar().setValue(0);

        return result;

    } /* createScrollPanel */

    private void runTest()
    {
        StringBuilder buff = new StringBuilder();

        Integer counterBitCnt =
            mComboCounterBitCount.getItemAt(
                mComboCounterBitCount.getSelectedIndex());
        Integer counterRolloverVal = maxVal(counterBitCnt);
        Integer counterMask = maskVal(counterBitCnt);

        Integer truncateBitCnt =
            mComboTruncateBitCount.getItemAt(
                mComboTruncateBitCount.getSelectedIndex());
        Integer valueRollover = maxVal(truncateBitCnt);
        Integer valueMask = maskVal(truncateBitCnt);

        Integer startValDelta =
            mComboStartValDelta.getItemAt(
                mComboStartValDelta.getSelectedIndex());

        Integer incVal =
            mComboIncrementVal.getItemAt(
                mComboIncrementVal.getSelectedIndex());

        Integer readCnt = (startValDelta / incVal) + 2;

        buff.append(
            bitCntReport("  Counter:", counterBitCnt, counterRolloverVal));
        buff.append(
            bitCntReport("Trunc-Val:", truncateBitCnt, valueRollover));
        buff.append(intValStr(" Val-Mask:", valueMask, "\n"));

        Integer counterVal_1 = counterRolloverVal - startValDelta;
        Integer counterVal_2 = valueRollover - startValDelta;

        buff.append(intValStr("Start-Dif:", startValDelta));

        Integer prev_1 = counterVal_1 & valueMask;
        Integer prev_2 = counterVal_2 & valueMask;

        buff.append("Start:\n");
        buff.append(intValStr("      Cnt_1:", counterVal_1));
        buff.append(intValStr("      Cnt_2:", counterVal_2));
        buff.append(readInfoStr("  ReadVal_1:", prev_1, null));
        buff.append(readInfoStr("  ReadVal_2:", prev_2, null));

        for (int i = 0; i < readCnt; ++i)
        {
            for (int j = 0; j < incVal; ++j)
            {
                counterVal_1 = (counterVal_1 + 1) & counterMask;
                counterVal_2 = (counterVal_2 + 1) & valueMask;
                buff.append("tick:\n");
                buff.append(intValStr("      Cnt_1:", counterVal_1));
                buff.append(intValStr("      Cnt_2:", counterVal_2));
            }
            Integer read_1 = counterVal_1 & valueMask;
            Integer read_2 = counterVal_2 & valueMask;
            Integer delta_1 = (read_1 - prev_1) & valueMask;
            Integer delta_2 = (read_2 - prev_2) & valueMask;
            buff.append(readInfoStr("  ReadVal_1:", read_1, delta_1));
            buff.append(readInfoStr("  ReadVal_2:", read_2, delta_2));
            prev_1 = read_1;
            prev_2 = read_2;
        }
        mTextPanel.setText(buff.toString());
        
    } /* runTest */

    private Integer maxVal(int bitCnt)
    {
        return ((1 << bitCnt) - 1);
    }

    private Integer maskVal(int bitCnt)
    {
        return ~(~0 << bitCnt);
    }

    private String intValStr(
        String pfx, Integer val)
    {
        return intValStr(pfx, val, "\n");
    }

    private String readInfoStr(
        String pfx, Integer readVal, Integer delta)
    {
        StringBuilder result = new StringBuilder();

        result.append(intValStr(pfx, readVal, ""));

        if (null != delta)
        {
            result.append(intValStr(", delta =", delta, ""));
        }
        result.append("\n");
        return result.toString();
    }

    private String intValStr(
        String pfx, Integer val, String sfx)
    {
        StringBuilder result = new StringBuilder();

        result.append(pfx);
        result.append(" ");
        result.append(val);
        result.append(" = 0x");
        result.append(Integer.toHexString(val));
        result.append(sfx);

        return result.toString();
    }

    private String bitCntReport(
        String label, Integer bitCnt, Integer rolloverVal)
    {
        StringBuilder result = new StringBuilder();

        result.append(label);
        result.append(" ");
        result.append(bitCnt);
        result.append(intValStr(" rolls over at", rolloverVal));

        return result.toString();
    }

    private Integer[] createIntArray(int first, int last)
    {
        int count = 1 + (last - first);
        Integer[] result = new Integer[count];

        for (int i = 0; i < count; ++i)
        {
            result[i] = Integer.valueOf(i + first);
        }
        return result;
    }

    private JPanel labeledComboBox(
        String label, JComboBox<Integer> combo, int defaultVal)
    {
        JPanel result = new JPanel();
        Box mainBox = Box.createHorizontalBox();

        mainBox.add(Box.createHorizontalGlue());
        mainBox.add(new JLabel(label));
        mainBox.add(combo);
        combo.setSelectedItem(defaultVal);

        result.add(mainBox);
        return result;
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
        TestRolloverDelta theFrame = new TestRolloverDelta();
        theFrame.setVisible(true);

    } /* main */
}
