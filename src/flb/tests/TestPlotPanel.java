/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240224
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
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

/**
 * Application for testing PlotPanel.
 *
 *
 ***************************************************************************
 */
public class TestPlotPanel extends JFrame
{
    private static final int TEXT_COLUMNS = 5;
    private final JComboBox<ColorOptions> mColorCombo =
        new JComboBox<ColorOptions>(ColorOptions.values());
    private final JComboBox<PlotTestActionEnum> mActionCombo =
        new JComboBox<PlotTestActionEnum>(PlotTestActionEnum.values());
    private final JTextField mPosX = new JTextField("0", TEXT_COLUMNS);
    private final JTextField mPosY = new JTextField("0", TEXT_COLUMNS);
    private final JTextField mDimW = new JTextField("9", TEXT_COLUMNS);
    private final JTextField mDimH = new JTextField("9", TEXT_COLUMNS);

    private final PlotTestDialog mDialog;
    
    /**
     * Default constructor for class TestPlotPanel
     *
     *
     ***********************************************************************
     */
    public TestPlotPanel()
    {
        super("Plot Panel Test");
        mDialog = new PlotTestDialog(this, true);

        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.setLayout(new BorderLayout());

        this.add(createControlPanel(), BorderLayout.CENTER);
        this.add(createButtonPanel(), BorderLayout.SOUTH);

        this.validate();
        this.pack();
        //this.repaint();

    } /* TestPlotPanel */

    /**
     * Creates the panel with the main data controls.
     *
     ***********************************************************************
     */
    private JPanel createControlPanel()
    {
        JPanel result = new JPanel();
        Box mainBox = Box.createVerticalBox();
        Box thisBox = Box.createHorizontalBox();

        thisBox.add(new JLabel("Action: "));
        thisBox.add(mActionCombo);
        mainBox.add(thisBox);

        thisBox = Box.createHorizontalBox();
        thisBox.add(new JLabel("Color: "));
        thisBox.add(mColorCombo);
        mainBox.add(thisBox);

        thisBox = Box.createHorizontalBox();
        thisBox.add(new JLabel("Dimensions: "));
        thisBox.add(new JLabel("Width: "));
        thisBox.add(mDimW);
        //thisBox.add();
        thisBox.add(new JLabel("Height: "));
        thisBox.add(mDimH);
        mainBox.add(thisBox);

        thisBox = Box.createHorizontalBox();
        thisBox.add(new JLabel("Position: "));
        thisBox.add(new JLabel("X "));
        thisBox.add(mPosX);
        thisBox.add(new JLabel("Y "));
        thisBox.add(mPosY);
        mainBox.add(thisBox);

        result.add(mainBox);
        return result;

    } /* createControlPanel */

    /**
     * Creates the panel of control buttons
     *
     ***********************************************************************
     */
    private Box createButtonPanel()
    {
        Box result = Box.createHorizontalBox();

        JButton thisButton = new JButton("Apply");
        thisButton.addActionListener(new ApplyListener(this));

        //result.add(Box.createHorizontalGlue());
        result.add(thisButton);
        //result.add(Box.createHorizontalGlue());

        return result;

    } /* createButtonPanel */

    /**
     * Handles thr "Apply" button action.
     *
     ***********************************************************************
     */
    private class ApplyListener implements ActionListener
    {
        private final JFrame mParent;

        public ApplyListener(JFrame parent)
        {
            mParent = parent;
        }
        public void actionPerformed(ActionEvent e)
        {
            try {
                int posX = getInt(mPosX, "Pos-X", 0);
                int posY = getInt(mPosY, "Pos-Y", 0);
                int dimW = getDim(mDimW, "Width");
                int dimH = getDim(mDimH, "Height");
            mDialog.show(
                (PlotTestActionEnum)mActionCombo.getSelectedItem(),
                ((ColorOptions)(mColorCombo.getSelectedItem())).getColor(),
                new Point(posX, posY),
                new Dimension(dimW, dimH)
                );
            }
            catch (Exception ex){
                JOptionPane.showMessageDialog(
                    mParent,
                    ex.getLocalizedMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                    );
            }
        }
    } /* class ApplyListener */

    int getInt(String text, String label, int min)
    {
        int result = -1;

        try {
            result = Integer.parseInt(text);
            if (min > result){
                throw new RuntimeException(
                    label
                    + " value must be greater than "
                    + Integer.toString(min));
            }
        }
        catch (NumberFormatException ex){
            throw new RuntimeException(label + " " + ex.getLocalizedMessage());
        }
        return result;

    } /* getInt */

    int getInt(JTextField field, String label, int min)
    {
        return getInt(field.getText(), label, min);
    } /* getInt */

    int getDim(JTextField field, String name)
    {
        String text = field.getText();
        String label = "Dimension " + name;

        return getInt(field, label, 1);

    } /* getDim */
        
    /**
     * Application main entry point.
     *
     * @param args Array of argument strings supplied to the application.
     *
     ***********************************************************************
     */
    public static void main(String[] args)
    {
        TestPlotPanel theFrame = new TestPlotPanel();
        theFrame.setVisible(true);

    } /* main */
}
