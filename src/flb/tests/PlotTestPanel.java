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

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import flb.gui.PlotPanel;

/**
 * Panel for testing PlotPanel.
 *
 *
 ***************************************************************************
 */
public class PlotTestPanel extends PlotPanel
{
    private Color mColor = null;
    private Dimension mDimension = new Dimension(0, 0);
    private Dimension mExtent = new Dimension(0, 0);
    private Point mPos = new Point(0, 0);
    private PlotTestActionEnum mNextAction = PlotTestActionEnum.None;
    private List<Integer> mValList = null;
    private int mMaxListVal = 0;
    private int mValScale = 2;

    /**
     * Default constructor for class PlotTestPanel
     *
     *
     ***********************************************************************
     */
    public PlotTestPanel()
    {
        this.setMinimumSize(new Dimension(20, 20));
        this.setPreferredSize(new Dimension(150,150));
        
    } /* PlotTestPanel */

    /**
     * Sets the action to take next time the area is painted.
     *
     * @param action PlotTestAction to take.
     * @param color Color to use when painting.
     * @param pos Point identifying the upper left cornet of object to paint.
     * @param dim Dimension for the shape to be painted.
     *
     ***********************************************************************
     */
    public void setAction(
        PlotTestActionEnum action, Color color, Point pos, Dimension dim)
    {
        mNextAction = action;
        if (null != color) {
            mColor = new Color(color.getRGB());
        }
        mPos = new Point(pos);
        mDimension = new Dimension(dim);
        if (PlotTestActionEnum.ClearAll == mNextAction){
            clearPlots();
        }
        if (PlotTestActionEnum.ValList == mNextAction){
            genPlotVals();
            setValPlotSize();
        }
    } /* setAction */

    /*
     ***********************************************************************
     * Methods implementations required by parents
     ***********************************************************************
     */
    protected void clearPlotArea(Graphics g)
    {
        announce("Clearing Plot Area");
        g.clearRect(0, 0, (int)mExtent.getWidth(), (int)mExtent.getHeight());
        mExtent.width = 0;
        mExtent.height = 0;

    } /* clearPlotArea */

    protected void paintPlotArea(Graphics g)
    {
        boolean needUpdate = true;

        //announce("Painting Plot Area");
        if (null != mColor){
            g.setColor(mColor);
        }

        switch(mNextAction){
        case None:
        case ClearAll:
            // nothing to do here
            needUpdate = false;
            break;
        case ClearSection:
            g.clearRect(
                (int)mPos.getX(),
                (int)mPos.getY(),
                (int)mDimension.getWidth(),
                (int)mDimension.getHeight());
            needUpdate = false;
            break;
        case Circle:
            g.fillOval(
                (int)mPos.getX(),
                (int)mPos.getY(),
                (int)mDimension.getWidth(),
                (int)mDimension.getWidth()
                );
            break;
        case Oval:
            g.fillOval(
                (int)mPos.getX(),
                (int)mPos.getY(),
                (int)mDimension.getWidth(),
                (int)mDimension.getHeight()
                );
            break;
        case Rectangle:
            g.fillRect(
                (int)mPos.getX(),
                (int)mPos.getY(),
                (int)mDimension.getWidth(),
                (int)mDimension.getHeight()
                );
            break;
        case RoundRect:
            int corner = getCornerSize();
            g.fillRoundRect(
                (int)mPos.getX(),
                (int)mPos.getY(),
                (int)mDimension.getWidth(),
                (int)mDimension.getHeight(),
                corner,
                corner
                );
            break;
        case ValList:
            addValuesPlot(g);
            break;
        default:
            announce("Unknown action identifier " + mNextAction.toString());
            needUpdate = false;
            break;
        }
        if (needUpdate){
            updateExtent();
        }
    } /* paintPlotArea */

    private void updateExtent()
    {
        boolean needUpdate = false;
        int extW = (int)(mPos.getX() + mDimension.getWidth());
        int extH = (int)(mPos.getY() + mDimension.getHeight());

        if (mExtent.getWidth() > extW){
            extW = (int)mExtent.getWidth();
        }
        else {
            needUpdate = true;
        }
        
        if (mExtent.getHeight() > extH){
            extH = (int)mExtent.getHeight();
        }
        else {
            needUpdate = true;
        }
        if (needUpdate){
            mExtent.setSize(extW, extH);
        }
    } /* updateExtent */

    private int getCornerSize()
    {
        int result = (int)mDimension.getWidth();

        if (mDimension.getHeight() < result) {
            result = (int)mDimension.getHeight();
        }
        if (3 < result){
            result /= 4;
        }
        else{
            result = 1;
        }
        return result;
    }

    private void announce(String msg)
    {
        System.out.println(msg);
    }

    /*
     * Point plotting stuff
     *****************************************************************
     */
    private static final int MARGIN_X = 2;
    private static final int MARGIN_Y = 2;
    private static final int POINT_D = 1;

    private void genPlotVals()
    {
        mMaxListVal = (int)mDimension.getWidth();
        int valCnt = 2 * mMaxListVal;
        int val = 0;
        int delta = 1;
        ArrayList<Integer> valList = new ArrayList<Integer>(valCnt);

        for (int i = 0; i < valCnt; ++i, val += delta){
            valList.add(val);
            if (val >= mMaxListVal) {
                delta = -1;
            }
        }
        mValList = valList;
    }

    private void setValPlotSize()
    {
        List<Integer> mValues = mValList;
        int mMaxVal = mMaxListVal;
        int mScale = mValScale;

        int mgnXDimVal = 2 * MARGIN_X;
        int mgnYDimVal = 2 * MARGIN_Y;
        int nDimVal = mScale * mValues.size();
        int xnDimVal = mScale * mMaxVal;
        
        Dimension nVsDim =
            new Dimension(mgnXDimVal + nDimVal, mgnYDimVal + xnDimVal);
        Dimension xnVsDim =
            new Dimension(mgnXDimVal + xnDimVal, mgnYDimVal + 2 * xnDimVal);

        announce("  listSize " + Integer.toString(mValues.size()));
        announce("    maxVal " + Integer.toString(mMaxVal));
        announce("     scale " + Integer.toString(mScale));
        announce("mgnXDimVal " + Integer.toString(mgnXDimVal));
        announce("mgnYDimVal " + Integer.toString(mgnYDimVal));
        announce("   nDimVal " + Integer.toString(nDimVal));
        announce("  xnDimVal " + Integer.toString(xnDimVal));

        this.setMinimumSize(nVsDim);
        this.setPreferredSize(nVsDim);
    }

    private void addValuesPlot(Graphics g)
    {
        final int mMaxVal = mMaxListVal;
        final int valCnt = mValList.size();
        for (int i = 0; valCnt > i; ++i)
        {
            drawPoint(g, i, mValList.get(i), mMaxListVal);
        }
        g.setColor(Color.RED);
        g.drawLine(transformX(0, mMaxVal), transformY(mMaxVal, mMaxVal),
                   transformX(valCnt, mMaxVal), transformY(mMaxVal, mMaxVal));
        g.drawLine(transformX(0, mMaxVal), transformY(0, mMaxVal),
                   transformX(valCnt, mMaxVal), transformY(0, mMaxVal));
    } /* addPlotXvsXnp2 */

    private void drawPoint(Graphics g, int x, int y, int maxVal)
    {
        int side = mValScale * POINT_D;
        g.fillRect(
            transformX(x, maxVal), transformY(y, maxVal), side, side);
    }
    
    private int transformX(int x, int max)
    {
        return (MARGIN_X + (mValScale * x));
    }
    private int transformY(int y, int max)
    {
        return (MARGIN_Y + (mValScale * (max - y)));
    }
}
