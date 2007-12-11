/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 *
 */
package br.ufmg.dees.insane.xyplot.controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.XYTitleDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.xyplot.model.Axis;
import br.ufmg.dees.insane.xyplot.model.ISequence;
import br.ufmg.dees.insane.xyplot.model.XYPlot;
import br.ufmg.dees.insane.xyplot.view.AxisViewState;
import br.ufmg.dees.insane.xyplot.view.CaptionState;
import br.ufmg.dees.insane.xyplot.view.SequenceViewState;
import br.ufmg.dees.insane.xyplot.view.TitleViewState;
import br.ufmg.dees.insane.xyplot.view.XYPlotView;
import br.ufmg.dees.insane.xyplot.view.XYPlotViewState;

/**
 * The geometric controller for this application.
 * 
 * @author Samuel Penna, Roque Pitangueira, Flavio Fonseca
 * @since April 2005, last modified October 2007
 */
public class XYPlotController extends Controller{

    private XYPlot xyPlotModel;
    private ArrayList<ISequence> sequences = new ArrayList<ISequence>();
    private ArrayList<Axis> axis = new ArrayList<Axis>();
    private IView view;
    private final ArrayList<Object> selections = new ArrayList<Object>();
    private XYTitleDraw title;

    private SequenceComposer sequenceComposer;
    private MarkComposer markComposer;
    private AxisComposer axisComposer;

    /**
     * The constructor method xyplot_controller, inicializes IView
     * 
     * @param vs
     *                a IView
     * @see XYPlotInterface
     */
    public XYPlotController(IView vs){
        this.view = vs;
    }

    public XYPlotController(){
    }

    @Override
    public void init() {
        this.clearComposers();

        axisComposer = new AxisComposer(this.view, this.axis);
        axisComposer.getVisualizable().setIsOn(true);
        this.addComposer(axisComposer);

        markComposer = new MarkComposer(this.view, this.sequences);
        markComposer.getVisualizable().setIsOn(true);
        this.addComposer(markComposer);

        sequenceComposer = new SequenceComposer(this.view, this.sequences);
        sequenceComposer.getVisualizable().setIsOn(true);
        this.addComposer(sequenceComposer);

    }

    /**
     * The method set XYPlot model
     * 
     * @param newModel
     *                a new XYPlot model
     */
    public void setModel(XYPlot xyPlotModel) {
        this.xyPlotModel = xyPlotModel;
        this.sequences = xyPlotModel.getSequencesList();
        this.axis = xyPlotModel.getAxisList();
    }

    /**
     * The method set XYPlotView
     * 
     * @param newView
     *                a new XYPlotView
     */
    public void setView(XYPlotView newView) {
        this.view = newView;
    }

    @Override
    public void draw(Graphics2D g) {
        Draw draw;
        g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        // view.getDrawingArea().setBackground(this.view.getViewState().bgcolor);
        // view.getDrawingArea().setGrid(false);

        Rectangle2D.Double lim = this.findMinMax();

        double xmin = lim.x;
        double ymin = lim.y;
        double xmax = lim.x + lim.width;
        double ymax = lim.y + lim.height;

        // ********** Draws the plot title
        // *****************************************************
        double xCentreT = ((XYPlotViewState) this.view.getViewState()).getTitleViewState().getXCenterPosition();
        double yCentreT = ((XYPlotViewState) this.view.getViewState()).getTitleViewState().getYCenterPosition();

        this.title = new XYTitleDraw(((XYPlotView) this.view).getDrawingArea().getViewPoint(xCentreT, yCentreT).x, ((XYPlotView) this.view).getDrawingArea().getViewPoint(xCentreT, yCentreT).y);
        this.title.setString(this.xyPlotModel.getTitle());
        this.title.setAngle(((XYPlotViewState) this.view.getViewState()).getTitleViewState().getAngle());
        this.title.setFontType(((XYPlotViewState) this.view.getViewState()).getTitleViewState().getTitleFont());
        this.title.setFontSize(((XYPlotViewState) this.view.getViewState()).getTitleViewState().getTitleSize());
        this.title.setFontStyle(((XYPlotViewState) this.view.getViewState()).getTitleViewState().getTitleStyle());
        draw = this.title;
        g.setColor(((XYPlotViewState) this.view.getViewState()).getTitleViewState().getColor());
        draw.draw(g);

        // ********* Draws the plot grid
        // ********************************************
        if (((XYPlotViewState) this.view.getViewState()).isGridOn()){
            g.setStroke(new BasicStroke((float) ((XYPlotViewState) this.view.getViewState()).gridLineWidth, BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            lim = ((XYPlotViewState) this.view.getViewState()).getGridLimits();
            g.setColor(((XYPlotViewState) this.view.getViewState()).gridColor);

            // ******* Draw vertical plot grid lines
            // ****************************************
            double stepX = ((XYPlotViewState) this.view.getViewState()).getGridXInc();

            if (stepX == 0) {
                stepX = 0.01;
            }

            double x = xmin;
            while (x < xmax) {
                Point p1 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x,ymin);
                Point p2 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x,ymax);

                g.drawLine(p1.x, p1.y, p2.x, p2.y);

                x += stepX;
            }

            // *********** Draw horizontal plot grid lines
            // ***************************************
            double stepY = ((XYPlotViewState) this.view.getViewState())
            .getGridYInc();

            if (stepY == 0) {
                stepY = 0.01;
            }

            double y = ymin;
            while (y < ymax) {
                Point p1 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(xmin,y);
                Point p2 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(xmax,y);

                g.drawLine(p1.x, p1.y, p2.x, p2.y);

                y += stepY;
            }
        }

        // ********** Draws the plot graphic boundary
        // **************************************
        if (((XYPlotViewState) this.view.getViewState()).isBoundaryOn()) {
            g.setStroke(new BasicStroke((float) ((XYPlotViewState) this.view.getViewState()).boundaryLineWidth, BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.setColor(((XYPlotViewState) this.view.getViewState()).getXAxisViewState().getAxisColor());
           
            Point p1 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(lim.x,lim.y);
            Point p2 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(lim.x+lim.width,lim.y);
            g.drawLine(p1.x, p1.y, p2.x, p2.y);
            
            p1 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(lim.x+lim.width,lim.y);
            p2 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(lim.x+lim.width,lim.y+lim.height);
            g.drawLine(p1.x, p1.y, p2.x, p2.y);
            
            p1 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(lim.x+lim.width,lim.y+lim.height);
            p2 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(lim.x,lim.y+lim.height);
            g.drawLine(p1.x, p1.y, p2.x, p2.y);
            
            p1 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(lim.x,lim.y+lim.height);
            p2 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(lim.x,lim.y);
            g.drawLine(p1.x, p1.y, p2.x, p2.y);
        }

        Composable composable;
        Iterator<Composable> it = this.getComposers().iterator();
        while (it.hasNext()) {
            composable = it.next();
            if (composable.getVisualizable().isOn()) {
                composable.draw(g);
            }
        }

        // // ***************** Draws the caption
        // **********************************************
        // if(((XYPlotViewState)this.view.getViewState()).getCaptionState().isCaptionOn()){
        //
        // String[] labelSequences = new String[this.sequences.size()];
        // String[] labelFont = new String[this.sequences.size()];
        // int[] labelSize = new int[this.sequences.size()];
        // byte[] labelStyle = new byte[this.sequences.size()];
        // // Color titleColor =
        // ((XYPlotViewState)this.view.getViewState()).getCaptionState().getTitleColor();
        // Color[] lineColor = new Color[this.sequences.size()];
        // Color[] markColor = new Color[this.sequences.size()];
        // Color[] seqColor = new Color[this.sequences.size()];
        //
        // for(int i=0;i<this.sequences.size();i++){
        // labelSequences[i] = xyPlotModel.getSequence(i).getLabel();
        // labelSize[i] =
        // ((XYPlotViewState)this.view.getViewState()).getSequenceState(i).getTitleFontSize();
        // labelFont[i] =
        // ((XYPlotViewState)this.view.getViewState()).getSequenceState(i).getMarkTextFont();
        // labelStyle[i] =
        // ((XYPlotViewState)this.view.getViewState()).getSequenceState(i).getTitleStyle();
        // lineColor[i] =
        // ((XYPlotViewState)this.view.getViewState()).getSequenceState(i).getLineColor();
        // markColor[i] =
        // ((XYPlotViewState)this.view.getViewState()).getSequenceState(i).getMarkColor();
        // seqColor[i] =
        // ((XYPlotViewState)this.view.getViewState()).getSequenceState(i).getTitleColor();
        // }
        //
        // Point locC =
        // ((XYPlotView)this.view).getDrawingArea().getViewPoint(((XYPlotViewState)this.view.getViewState()).getCaptionState().getXPosition(),((XYPlotViewState)this.view.getViewState()).getCaptionState().getYPosition());
        // CaptionDraw caption = new
        // CaptionDraw(locC,"",this.sequences.size(),labelSequences,labelSize);
        // caption.labelFont=labelFont;
        // for(int i=0;i<this.sequences.size();i++){
        // //caption.mark[i] = markCaption[i];
        // caption.markSize[i] =
        // ((XYPlotViewState)this.view.getViewState()).getSequenceState(i).getMarkSize();
        // caption.lineWidth[i] =
        // (float)((XYPlotViewState)this.view.getViewState()).getSequenceState(i).getLineWidth();
        // }
        //
        // caption.title =
        // ((XYPlotViewState)this.view.getViewState()).getCaptionState().getTitle();
        // caption.titleFont =
        // ((XYPlotViewState)this.view.getViewState()).getCaptionState().getTitleFont();
        // caption.titleSize =
        // ((XYPlotViewState)this.view.getViewState()).getCaptionState().getTitleSize();
        // caption.titleStyle =
        // ((XYPlotViewState)this.view.getViewState()).getCaptionState().getTitleStyle();
        // caption.titleColor =
        // ((XYPlotViewState)this.view.getViewState()).getCaptionState().getTitleColor();
        // caption.captionOn =
        // ((XYPlotViewState)this.view.getViewState()).getCaptionState().isTitleOn();
        // caption.lineColor = lineColor;
        // caption.markColor = markColor;
        // caption.labelStyle = labelStyle;
        // caption.labelColor = seqColor;
        // //caption.gList = gList;
        // caption.setLocation(locC);
        //
        // // // float[] captionDash = new float[this.sequences.size()];
        // caption.draw(g);
        //
        // }

    }

    @Override
    public void fit() {
        // Calculating bounds
        Rectangle2D.Double limits = findMinMax();

        limits.x = limits.getMinX() - 0.35 * limits.width;
        limits.y = limits.getMinY() - 0.1 * limits.height;
        limits.width = limits.width * 1.35;
        limits.height = limits.height * 1.1;

        ((XYPlotView) this.view).getDrawingArea().setZoom(limits);
    }

    /**
     * @return Returns the model.
     */
    public XYPlot getModel() {
        return xyPlotModel;
    }

    @Override
    public void add(Object obj) {

    }

    public boolean containsControl(Point2D po) {
        return false;
    }

    public boolean contains(Point2D po) {
        return false;
    }

    public boolean contains(Point po) {
        return false;
    }

    @Override
    public boolean contains(IPoint3d po) {
        return false;
    }

    @Override
    public Point pick(Point p) {
        return p;
    }

    @Override
    public void remove(Object obj) {

    }

    @Override
    public List<ArrayList<Object>> removeSelection() {

        return null;
    }

    @Override
    public void removeAll() {

    }

    @Override
    public void select(Point p) {
    }

    @Override
    public void selectAll() {
    }

    @Override
    public void unSelectAll() {
    }

    @Override
    public ArrayList<Object> getSelection() {
        return selections;
    }

    @Override
    public void compose() {
        Iterator<Composable> it = this.getComposers().iterator();
        while (it.hasNext()) {
            Composable composable = it.next();
            if (composable.getVisualizable().isOn()) {
                composable.compose();
            }
        }

        // Title
        double xCentreT = ((XYPlotViewState) this.view.getViewState())
        .getTitleViewState().getXCenterPosition();
        double yCentreT = ((XYPlotViewState) this.view.getViewState())
        .getTitleViewState().getYCenterPosition();
        // Point locT =
        // ((XYPlotView)this.view).getDrawingArea().getViewPoint(xCentreT,
        // yCentreT);
        this.title = new XYTitleDraw(((XYPlotView) this.view).getDrawingArea()
                .getViewPoint(xCentreT, yCentreT).x, ((XYPlotView) this.view)
                .getDrawingArea().getViewPoint(xCentreT, yCentreT).y);
    }

    @Override
    public Object get(Point2D po) {
        return null;
    }

    public String getPointData(Point po) {
        return null;
    }

    public Object get() {
        return null;
    }

    @Override
    public boolean isSelected() {
        return false;
    }

    @Override
    public Rectangle2D.Double findMinMax(){
        double xMin = this.xyPlotModel.getAxis(0).getP1().getX();
        double yMin = this.xyPlotModel.getAxis(0).getP1().getY();
        double xMax = 0;
        double yMax = 0;

        ISequence s;
        ListIterator<ISequence> sq = xyPlotModel.getSequencesList().listIterator();

        while (sq.hasNext()) {
            s = sq.next();
            int np = s.getNumberOfPoints();
            for (int i = 0; i < np; i++) {
                if (s.getPoint(i).getX() <= xMin){
                    xMin = s.getPoint(i).getX();
                }
                if (s.getPoint(i).getY() <= yMin){
                    yMin = s.getPoint(i).getY();
                }
                if (s.getPoint(i).getX() >= xMax){
                    xMax = s.getPoint(i).getX();
                }
                if (s.getPoint(i).getY() >= yMax){
                    yMax = s.getPoint(i).getY();
                }
            }
        }

        if (yMax == yMin) {
            yMin -= 0.1;
            yMax += 0.1;
        }
        if (xMax == xMin) {
            xMin -= 0.1;
            xMax += 0.1;
        }

        Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax,yMax);
        return limits;

    }// Enf of findMinMax()

    /**
     * method to set the default plot view
     */
    public void setDefaultView() {

        // get the plot limits
        Rectangle2D.Double limits = findMinMax();

        // Add some border
        Rectangle2D.Double lim = new Rectangle2D.Double(limits.x, limits.y,
                limits.width, limits.height);
        lim.x = limits.x - 0.2 * limits.width;
        lim.y = limits.y - 0.2 * limits.height;
        lim.width = 1.4 * limits.width;
        lim.height = 1.4 * limits.height;

        // sets the general view
        XYPlotViewState vs = ((XYPlotViewState) this.view.getViewState());
        vs.setLimits(lim);
        vs.setPrecision(4);
        vs.bgcolor = Color.WHITE;
        view.getDrawingArea().setGrid(false);

        // sets the plot grid view
        vs.setGrid(true);
        vs.setGridLimits(new Rectangle2D.Double(this.xyPlotModel.getAxis(0)
                .getP1().getX(), this.xyPlotModel.getAxis(1).getP1().getY(),
                this.xyPlotModel.getAxis(0).getP2().getX()
                - this.xyPlotModel.getAxis(0).getP1().getX(),
                this.xyPlotModel.getAxis(1).getP2().getY()
                - this.xyPlotModel.getAxis(1).getP1().getY()));
        vs.gridColor = Color.lightGray;
        vs.gridLineWidth = 0.5;
        vs.boundaryColor = Color.lightGray;
        vs.boundaryLineWidth = 1.0;
        vs.setGridIncrements(this.xyPlotModel.getAxis(0).getMainMark(),
                this.xyPlotModel.getAxis(1).getMainMark());
        vs.setGridIncrements(vs.getGridXInc(), vs.getGridYInc());

        // ********sets the plot title view
        if (this.xyPlotModel.getAxis(0).getP1().getX() >= 0
                && this.xyPlotModel.getAxis(0).getP2().getX() > 0) {
            ((XYPlotViewState) this.view.getViewState())
            .getTitleViewState()
            .setXCenterPosition(
                    (0.5 * (this.xyPlotModel.getAxis(0).getP2().getX() - this.xyPlotModel
                            .getAxis(0).getP1().getX())));

        } else if (this.xyPlotModel.getAxis(0).getP1().getX() >= 0
                && this.xyPlotModel.getAxis(0).getP2().getX() < 0) {
            ((XYPlotViewState) this.view.getViewState())
            .getTitleViewState()
            .setXCenterPosition(
                    0.5 * (this.xyPlotModel.getAxis(0).getP2().getX() + this.xyPlotModel
                            .getAxis(0).getP1().getX()));
        } else if (this.xyPlotModel.getAxis(0).getP1().getX() <= 0
                && this.xyPlotModel.getAxis(0).getP2().getX() < 0) {
            ((XYPlotViewState) this.view.getViewState())
            .getTitleViewState()
            .setXCenterPosition(
                    0.5 * (this.xyPlotModel.getAxis(0).getP2().getX() + this.xyPlotModel
                            .getAxis(0).getP1().getX()));
        } else if (this.xyPlotModel.getAxis(0).getP1().getX() <= 0
                && this.xyPlotModel.getAxis(0).getP2().getX() > 0) {
            ((XYPlotViewState) this.view.getViewState())
            .getTitleViewState()
            .setXCenterPosition(
                    0.5 * (this.xyPlotModel.getAxis(0).getP2().getX() + this.xyPlotModel
                            .getAxis(0).getP1().getX()));
        }

        if (this.xyPlotModel.getAxis(0).getP1().getX() > 0
                && this.xyPlotModel.getAxis(0).getP2().getX() >= 0) {
            ((XYPlotViewState) this.view.getViewState())
            .getTitleViewState()
            .setXCenterPosition(
                    0.5 * (this.xyPlotModel.getAxis(0).getP2().getX() - this.xyPlotModel
                            .getAxis(0).getP1().getX()));
        } else if (this.xyPlotModel.getAxis(0).getP1().getX() > 0
                && this.xyPlotModel.getAxis(0).getP2().getX() <= 0) {
            ((XYPlotViewState) this.view.getViewState())
            .getTitleViewState()
            .setXCenterPosition(
                    0.5 * (this.xyPlotModel.getAxis(0).getP2().getX() + this.xyPlotModel
                            .getAxis(0).getP1().getX()));
        } else if (this.xyPlotModel.getAxis(0).getP1().getX() < 0
                && this.xyPlotModel.getAxis(0).getP2().getX() <= 0) {
            ((XYPlotViewState) this.view.getViewState())
            .getTitleViewState()
            .setXCenterPosition(
                    0.5 * (this.xyPlotModel.getAxis(0).getP2().getX() + this.xyPlotModel
                            .getAxis(0).getP1().getX()));
        } else if (this.xyPlotModel.getAxis(0).getP1().getX() < 0
                && this.xyPlotModel.getAxis(0).getP2().getX() >= 0) {
            ((XYPlotViewState) this.view.getViewState())
            .getTitleViewState()
            .setXCenterPosition(
                    0.5 * (this.xyPlotModel.getAxis(0).getP2().getX() + this.xyPlotModel
                            .getAxis(0).getP1().getX()));
        }

        if (this.xyPlotModel.getAxis(1).getP1().getY() > this.xyPlotModel.getAxis(1)
                .getP2().getY()) {
            if (this.xyPlotModel.getAxis(1).getP1().getY() == 0) {
                ((XYPlotViewState) this.view.getViewState())
                .getTitleViewState().setYCenterPosition(
                        this.xyPlotModel.getAxis(1).getP1().getY()
                        + 0.1
                        * Math.abs(this.xyPlotModel.getAxis(1)
                                .getP1().getY()
                                - this.xyPlotModel.getAxis(1)
                                .getP2().getY()));
            } else {
                ((XYPlotViewState) this.view.getViewState())
                .getTitleViewState().setYCenterPosition(
                        this.xyPlotModel.getAxis(1).getP1().getY());
            }
        } else if (this.xyPlotModel.getAxis(1).getP2().getY() > this.xyPlotModel
                .getAxis(1).getP1().getY()) {
            if (this.xyPlotModel.getAxis(1).getP2().getY() == 0) {
                ((XYPlotViewState) this.view.getViewState())
                .getTitleViewState().setYCenterPosition(
                        this.xyPlotModel.getAxis(1).getP2().getY()
                        + 0.1
                        * Math.abs(this.xyPlotModel.getAxis(1)
                                .getP2().getY()
                                - this.xyPlotModel.getAxis(1)
                                .getP1().getY()));
            } else {
                ((XYPlotViewState) this.view.getViewState())
                .getTitleViewState().setYCenterPosition(
                        this.xyPlotModel.getAxis(1).getP2().getY());
            }
        }

        double xCentreT = ((XYPlotViewState) this.view.getViewState())
        .getTitleViewState().getXCenterPosition();
        double yCentreT = ((XYPlotViewState) this.view.getViewState())
        .getTitleViewState().getYCenterPosition();

        TitleViewState tvs = ((XYPlotViewState) this.view.getViewState())
        .getTitleViewState();
        tvs.setTitleOn(true);
        tvs.setColor(Color.BLACK);
        tvs.setTitleFont("Arial");
        tvs.setTitleSize(25);
        tvs.setTitleStyle((byte) 1);

        tvs.setXCenterPosition(xCentreT);
        tvs.setYCenterPosition(yCentreT * 1.1);
        // ********************************
        // limits = this.AxisPositions();

        AxisViewState xvs = ((XYPlotViewState) this.view.getViewState())
        .getXAxisViewState();
        xvs.setAxisOn(true);
        xvs.setAxisColor(new Color(153, 153, 153));
        xvs.setAxisTitleColor(Color.BLACK);
        xvs.setTitleTextStyle((byte) 1);
        xvs.setMarkSize(5);
        xvs.setMarksOn(true);
        xvs.setMarkTextFont("Arial");

        if (this.xyPlotModel.getAxis(1).getP1().getX() == 0 & this.xyPlotModel.getAxis(1).getP2().getX() > 0)
            xvs.setMarkTextPlace(MarkDraw.SOUTH);
        if (this.xyPlotModel.getAxis(1).getP1().getX() > 0 & this.xyPlotModel.getAxis(1).getP2().getX() == 0)
            xvs.setMarkTextPlace(MarkDraw.SOUTH);
        if (this.xyPlotModel.getAxis(1).getP1().getX() > 0 & this.xyPlotModel.getAxis(1).getP2().getX() > 0)
            xvs.setMarkTextPlace(MarkDraw.SOUTH);
        if (this.xyPlotModel.getAxis(1).getP1().getX() < 0 & this.xyPlotModel.getAxis(1).getP2().getX() > 0)
            xvs.setMarkTextPlace(MarkDraw.SOUTH);

        if (this.xyPlotModel.getAxis(1).getP1().getX() == 0 & this.xyPlotModel.getAxis(1).getP2().getX() < 0)
            xvs.setMarkTextPlace(MarkDraw.NORTH);
        if (this.xyPlotModel.getAxis(1).getP1().getX() < 0 & this.xyPlotModel.getAxis(1).getP2().getX() == 0)
            xvs.setMarkTextPlace(MarkDraw.NORTH);
        if (this.xyPlotModel.getAxis(1).getP1().getX() > 0 & this.xyPlotModel.getAxis(1).getP2().getX() < 0)
            xvs.setMarkTextPlace(MarkDraw.NORTH);
        if (this.xyPlotModel.getAxis(1).getP1().getX() > 0 & this.xyPlotModel.getAxis(1).getP2().getX() < 0)
            xvs.setMarkTextPlace(MarkDraw.NORTH);

        xvs.setMarkTextSize(10);
        xvs.setMarkTextStyle((byte) 1);
        xvs.setTitleTextAngle(0.0);
        xvs.setTitleXCenter(limits.x + limits.width / 2);
        xvs.setTitleYCenter(limits.y - 0.1 * limits.height);

        // sets the plot Y axis view
        AxisViewState yvs = ((XYPlotViewState) this.view.getViewState())
        .getYAxisViewState();
        yvs.setAxisOn(true);
        yvs.setAxisColor(new Color(153, 153, 153));
        yvs.setAxisTitleColor(Color.BLACK);
        yvs.setTitleTextStyle((byte) 1);
        yvs.setMarkSize(5);
        yvs.setMarksOn(true);
        yvs.setMarkTextFont("Arial");
        yvs.setMarkTextPlace(MarkDraw.WEST);
        yvs.setMarkTextSize(10);
        yvs.setMarkTextStyle((byte) 1);
        yvs.setTitleTextAngle(Math.PI / 2);
        yvs.setTitleYCenter(limits.y + limits.height / 2);
        yvs.setTitleXCenter(limits.x - 0.1 * limits.width);

        // sets the sequences view
        int ns = xyPlotModel.getSequencesList().size();

        for (int i = 0; i < ns; i++) {
            SequenceViewState svs = ((XYPlotViewState) this.view.getViewState())
            .getSequenceState(i);

            if (i == 0) {
                svs.setLineColor(new Color(0, 51, 153));
                svs.setMarkColor(new Color(0, 51, 153));
                svs.setMarkType(MarkDraw.TRIANGLE);
            } else if (i == 1) {
                svs.setLineColor(new Color(255, 0, 255));
                svs.setMarkColor(new Color(255, 0, 255));
                svs.setMarkType(MarkDraw.DIAMOND);
            } else if (i == 2) {
                svs.setLineColor(new Color(0, 255, 51));
                svs.setMarkColor(new Color(0, 255, 51));
                svs.setMarkType(MarkDraw.SQUARE);
            } else if (i == 3) {
                svs.setLineColor(new Color(204, 0, 51));
                svs.setMarkColor(new Color(204, 0, 51));
                svs.setMarkType(MarkDraw.STAR);
            } else if (i == 4) {
                svs.setLineColor(new Color(0, 255, 255));
                svs.setMarkColor(new Color(0, 255, 255));
                svs.setMarkType(MarkDraw.CIRC);
            } else if (i == 5) {
                svs.setLineColor(new Color(255, 255, 0));
                svs.setMarkColor(new Color(255, 255, 0));
                svs.setMarkType(MarkDraw.PLUS);
            } else if (i == 6) {
                svs.setLineColor(new Color(102, 51, 50));
                svs.setMarkColor(new Color(102, 51, 50));
                svs.setMarkType(MarkDraw.POINT);
            } else if (i == 7) {
                svs.setLineColor(new Color(0, 51, 0));
                svs.setMarkColor(new Color(0, 51, 0));
                svs.setMarkType(MarkDraw.TIMES);
            } else if (i == 8) {
                svs.setLineColor(new Color(102, 51, 0));
                svs.setMarkColor(new Color(102, 51, 0));
                svs.setMarkType(MarkDraw.VLINE);
            } else if (((double) i / 2) == 0) {
                svs.setLineColor(new Color(64, 51, 0));
                svs.setMarkColor(new Color(64, 51, 0));
                svs.setMarkType(MarkDraw.HLINE);
            } else if (((double) i / 2) != 0) {
                svs.setLineColor(new Color(51, 64, 51));
                svs.setMarkColor(new Color(51, 64, 51));
                svs.setMarkType(MarkDraw.NONE);
            } else {
                svs.setLineColor(new Color(0, 51, 153));
                svs.setMarkColor(new Color(0, 51, 153));
                svs.setTitleColor(Color.BLACK);
                svs.setMarksOn(false);
                svs.setMarkSize(6);
                svs.setMarkTextOn(true);
                svs.setMarkTextFont("Arial");
                svs.setMarkTextPlace(MarkDraw.NORTH);
                svs.setMarkTextSize(0);
                svs.setMarkTextStyle((byte) 1);
                svs.setMarkType((byte) (0));
            }

            if (((XYPlotViewState) this.view.getViewState())
                    .getNumberOfSequencesViewStates() == 1) {
                svs.setMarkType((MarkDraw.NONE));
            }

            svs.setMarkTextFont("Arial");
            svs.setTitleColor(Color.BLACK);

        }

        CaptionState cptvs = ((XYPlotViewState) this.view.getViewState())
        .getCaptionState();
        // Rectangle2D.Double caplim =
        // ((XYPlotViewState)this.view.getViewState()).getGridLimits();
        /*
         * double xmin = caplim.x this.findGridMinMax().getX() double ymin =
         * caplim.y; double xmax = caplim.x + caplim.width; double ymax =
         * caplim.y + caplim.height;
         */
        // double xmin = this.findGridMinMax().getX();
        // double ymin = this.findGridMinMax().getY();
        double xmax = this.findMinMax().getX() + this.findMinMax().width;
        double ymax = this.findMinMax().getY() + this.findMinMax().height;

        Point locCaption = ((XYPlotView) this.view).getDrawingArea()
        .getViewPoint((int) xmax, (int) ymax);
        cptvs.setXPosition(locCaption.x);
        cptvs.setYPosition(locCaption.y);
        cptvs.setTitleColor(Color.BLACK);
        cptvs.setTitleStyle((byte) 1);
        cptvs.isCaptionOn();
        // this.view.getViewState().setLimits(this.findMinMax());
        // this.fit();

    }

    @Override
    public Vertex computeBarycenter() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Vertex getBarycenter() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void setBarycenter(Vertex barycenter) {
        // TODO Auto-generated method stub
    }

}