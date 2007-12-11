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
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.text.NumberFormat;
import java.util.ArrayList;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.AxisVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.draw.XYPlotAxisDraw;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.xyplot.model.Axis;
import br.ufmg.dees.insane.xyplot.view.XYPlotView;
import br.ufmg.dees.insane.xyplot.view.XYPlotViewState;

public class AxisComposer implements Composable{

    private final IView view;
    private ArrayList<Axis> axis = new ArrayList<Axis>();
    private XYPlotAxisDraw xAxis;
    private XYPlotAxisDraw yAxis;
    //private final ArrayList<ArrayList<MarkDraw>> axisDraw = new ArrayList<ArrayList<MarkDraw>>();
    public static final String AXIS_COMPOSER = "AXIS_COMPOSER";
    private AxisVisualizable axisVisualizable;
    
    public AxisComposer(IView view, ArrayList<Axis> axis){
        this.view = view;
        this.axis = axis;
        this.axisVisualizable = view.getViewState().getAxisVisualizable();
    }

    public synchronized void compose(){
        Point p1;
        Point p2;

        // X Axis
        p1 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(((axis.get(0))).getP1().getX(), ((axis.get(0))).getP1().getY());
        p2 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(((axis.get(0))).getP2().getX(), ((axis.get(0))).getP2().getY());
        this.xAxis = new XYPlotAxisDraw(p1, p2, axis.get(0));

        // Y Axis
        p1 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(((axis.get(1))).getP1().getX(), ((axis.get(1))).getP1().getY());
        p2 = ((XYPlotView)this.view).getDrawingArea().getViewPoint(((axis.get(1))).getP2().getX(), ((axis.get(1))).getP2().getY());
        this.yAxis = new XYPlotAxisDraw(p1, p2, axis.get(1));

    }

    public boolean contains(Point2D arg0){
        // TODO Auto-generated method stub
        return false;
    }

    public synchronized void draw(Graphics2D g){
        Draw draw;
      //*********** Draws the X axis ***********************************************
        MarkDraw md = new MarkDraw();
       //Rectangle2D lim = ((XYPlotViewState)this.view.getViewState()).getLimits();
        g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));  
        if(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().isAxisOn()){
            g.setColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
            xAxis.draw(g);

            // Draw the X axis marks //
            if(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().isMarksOn()){
                NumberFormat nf = NumberFormat.getNumberInstance();
                nf.setMaximumFractionDigits(((XYPlotViewState)this.view.getViewState()).getPrecision());
                double stepX = this.axis.get(0).getMainMark();
                double x = this.axis.get(0).getP1().getX();
                double y = this.axis.get(0).getP1().getY();
                if(stepX==0){
                    stepX=Math.abs((this.axis.get(0).getP2().getX()-this.axis.get(0).getP1().getX())/10);
                }
                if(this.axis.get(0).getP1().getX()<0){
                    if(x > this.axis.get(0).getP2().getX()){
                        while (x > this.axis.get(0).getP2().getX()){
                            g.setColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                            md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            md.setLocation(loca);
                            md.setType(MarkDraw.VLINE);
                            md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize()));
                            String lb = "" + nf.format(x);
                            md.setLabel(lb);
                            md.setLabelOn(true);
                            md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextFont());
                            md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextPlace()));
                            md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextStyle());
                            md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextSize());
                            md.setMarkColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            md.draw(g);
                            x -= stepX;
                        }
                    }else if(x < this.axis.get(0).getP2().getX()){
                        while (x < this.axis.get(0).getP2().getX()){
                            g.setColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                            md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            md.setLocation(loca);
                            md.setType(MarkDraw.VLINE);
                            md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize()));
                            String lb = "" + nf.format(x);
                            md.setLabel(lb);
                            md.setLabelOn(true);
                            md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextFont());
                            md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextPlace()));
                            md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextStyle());
                            md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextSize());
                            md.setMarkColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            md.draw(g);
                            x += stepX;
                        }
                    }
                }else if(this.axis.get(0).getP1().getX()>0){
                    while (x < this.axis.get(0).getP2().getX()){
                        g.setColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                        Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                        md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                        md.setLocation(loca);
                        md.setType(MarkDraw.VLINE);
                        md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize()));
                        String lb = "" + nf.format(x);
                        md.setLabel(lb);
                        md.setLabelOn(true);
                        md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextFont());
                        md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextPlace()));
                        md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextStyle());
                        md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextSize());
                        md.setMarkColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                        md.draw(g);
                        x += stepX;
                    }
                }

                if(this.axis.get(0).getP1().getX()==0){
                    if(this.axis.get(0).getP2().getX()>0){
                        while (x < this.axis.get(0).getP2().getX()){
                            g.setColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                            md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            md.setLocation(loca);
                            md.setType(MarkDraw.VLINE);
                            md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize()));
                            String lb = "" + nf.format(x);
                            md.setLabel(lb);
                            md.setLabelOn(true);
                            md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextFont());
                            md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextPlace()));
                            md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextStyle());
                            md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextSize());
                            md.setMarkColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            md.draw(g);
                            x += stepX;
                        }
                    }
                    if(this.axis.get(0).getP2().getX()<0){
                        while (x > this.axis.get(0).getP2().getX()){
                            g.setColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                            md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            md.setLocation(loca);
                            md.setType(MarkDraw.VLINE);
                            md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize()));
                            String lb = "" + nf.format(x);
                            md.setLabel(lb);
                            md.setLabelOn(true);
                            md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextFont());
                            md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextPlace()));
                            md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextStyle());
                            md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextSize());
                            md.setMarkColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                            md.draw(g);
                            x -= stepX;
                        }
                    }
                }

                if(x>0&&this.axis.get(0).getP2().getX()<0){
                    while (x > this.axis.get(0).getP2().getX()){
                        g.setColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                        Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                        md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                        md.setLocation(loca);
                        md.setType(MarkDraw.VLINE);
                        md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize()));
                        String lb = "" + nf.format(x);
                        md.setLabel(lb);
                        md.setLabelOn(true);
                        md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextFont());
                        md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextPlace()));
                        md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextStyle());
                        md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextSize());
                        md.setMarkColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                        md.draw(g);
                        x -= stepX;
                    }
                }

                if(x<0&&this.axis.get(0).getP2().getX()>0){
                    while (x < this.axis.get(0).getP2().getX()){
                        g.setColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                        Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                        md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                        md.setLocation(loca);
                        md.setType(MarkDraw.VLINE);
                        md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize()));
                        String lb = "" + nf.format(x);
                        md.setLabel(lb);
                        md.setLabelOn(true);
                        md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextFont());
                        md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextPlace()));
                        md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextStyle());
                        md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextSize());
                        md.setMarkColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                        md.draw(g);
                        x += stepX;
                    }
                }

                double xe = this.axis.get(0).getP2().getX();
                double ye = this.axis.get(0).getP2().getY();
                g.setColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(xe, ye);
                md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                md.setLocation(loca);
                md.setType(MarkDraw.VLINE);
                md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkSize()));
                String lb = "" + nf.format(xe);
                md.setLabel(lb);
                md.setLabelOn(true);
                md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextFont());
                md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextPlace()));
                md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextStyle());
                md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getMarkTextSize());
                md.setMarkColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisColor());
                md.draw(g);

            }

            // drawing the X axis title //

            if(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().isTitleOn())
            {
                g.setColor(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getAxisTitleColor());
                double xCentreX = ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getTitleXCenter();
                double xCentreY = ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getTitleYCenter();
                Point locX = ((XYPlotView)this.view).getDrawingArea().getViewPoint(xCentreX, xCentreY);
                StringDraw strX = new StringDraw(locX);
                strX.setString(this.axis.get(0).getLabel());
                strX.setAngle(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getTitleTextAngle());
                strX.setCentre(locX);
                strX.setLocation(locX);
                strX.setFont(((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getTitleTextFont(), ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getTitleTextSize(), ((XYPlotViewState)this.view.getViewState()).getXAxisViewState().getTitleTextStyle());
                draw = strX;
                draw.draw(g);
            }
        }

//      ************** Draws the plot Y axis *************************************************

        if(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().isAxisOn())
        {
            g.setColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
            yAxis.draw(g);

            // Draw Y axis marks//

            if(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().isMarksOn())
            {
                NumberFormat nf = NumberFormat.getNumberInstance();
                nf.setMaximumFractionDigits(((XYPlotViewState)this.view.getViewState()).getPrecision());
                double stepY = this.axis.get(1).getMainMark();
                double x = this.axis.get(1).getP1().getX();
                double y = this.axis.get(1).getP1().getY();
                if(stepY==0){
                    stepY=Math.abs((this.axis.get(1).getP2().getY()-this.axis.get(1).getP1().getY())/10);
                }

                if(this.axis.get(1).getP1().getY()<0){
                    if(y > this.axis.get(1).getP2().getY()){
                        while (y > this.axis.get(1).getP2().getY()){
                            g.setColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                            Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                            md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                            md.setLocation(loca);
                            md.setType(MarkDraw.HLINE);
                            md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize()));
                            String lb = "" + nf.format(y);
                            md.setLabel(lb);
                            md.setLabelOn(true);
                            md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextFont());
                            md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextPlace()));
                            md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextStyle());
                            md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextSize());
                            md.draw(g);
                            y -= stepY;
                        }
                    }else if(y < this.axis.get(1).getP2().getY()){
                        while (y < this.axis.get(1).getP2().getY()){
                            g.setColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                            Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                            md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                            md.setLocation(loca);
                            md.setType(MarkDraw.HLINE);
                            md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize()));
                            String lb = "" + nf.format(y);
                            md.setLabel(lb);
                            md.setLabelOn(true);
                            md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextFont());
                            md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextPlace()));
                            md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextStyle());
                            md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextSize());
                            md.draw(g);
                            y += stepY;
                        }
                    }
                }else if(this.axis.get(1).getP1().getY()>0){
                    while (y < this.axis.get(1).getP2().getY()){
                        g.setColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                        Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                        md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                        md.setLocation(loca);
                        md.setType(MarkDraw.HLINE);
                        md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize()));
                        String lb = "" + nf.format(y);
                        md.setLabel(lb);
                        md.setLabelOn(true);
                        md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextFont());
                        md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextPlace()));
                        md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextStyle());
                        md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextSize());
                        md.draw(g);
                        y += stepY;
                    }
                }

                if(this.axis.get(1).getP1().getY()==0){
                    if(this.axis.get(1).getP2().getY()>0){
                        while (y < this.axis.get(1).getP2().getY()){
                            g.setColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                            Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                            md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                            md.setLocation(loca);
                            md.setType(MarkDraw.HLINE);
                            md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize()));
                            String lb = "" + nf.format(y);
                            md.setLabel(lb);
                            md.setLabelOn(true);
                            md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextFont());
                            md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextPlace()));
                            md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextStyle());
                            md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextSize());
                            md.draw(g);
                            y += stepY;
                        }
                    }
                    if(this.axis.get(1).getP2().getY()<0){
                        while (y > this.axis.get(1).getP2().getY()){
                            g.setColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                            Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                            md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                            md.setLocation(loca);
                            md.setType(MarkDraw.HLINE);
                            md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize()));
                            String lb = "" + nf.format(y);
                            md.setLabel(lb);
                            md.setLabelOn(true);
                            md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextFont());
                            md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextPlace()));
                            md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextStyle());
                            md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextSize());
                            md.draw(g);
                            y -= stepY;
                        }
                    }
                }

                if(y>0&&this.axis.get(1).getP2().getY()<0){
                    while (y > this.axis.get(1).getP2().getY()){
                        g.setColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                        Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                        md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                        md.setLocation(loca);
                        md.setType(MarkDraw.HLINE);
                        md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize()));
                        String lb = "" + nf.format(y);
                        md.setLabel(lb);
                        md.setLabelOn(true);
                        md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextFont());
                        md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextPlace()));
                        md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextStyle());
                        md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextSize());
                        md.draw(g);
                        y -= stepY;
                    }
                }

                if(y<0&&this.axis.get(1).getP2().getY()>0){
                    while (y < this.axis.get(1).getP2().getY()){
                        g.setColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                        Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(x, y);
                        md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                        md.setLocation(loca);
                        md.setType(MarkDraw.HLINE);
                        md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize()));
                        String lb = "" + nf.format(y);
                        md.setLabel(lb);
                        md.setLabelOn(true);
                        md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextFont());
                        md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextPlace()));
                        md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextStyle());
                        md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextSize());
                        md.draw(g);
                        y += stepY;
                    }
                }

                double xe = this.axis.get(1).getP2().getX();
                double ye = this.axis.get(1).getP2().getY();
                g.setColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                Point loca = ((XYPlotView)this.view).getDrawingArea().getViewPoint(xe, ye);
                md.setLabelColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisColor());
                md.setLocation(loca);
                md.setType(MarkDraw.HLINE);
                md.setSize(new Dimension(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize(), ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkSize()));
                String lb = "" + nf.format(ye);
                md.setLabel(lb);
                md.setLabelOn(true);
                md.setLabelFont(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextFont());
                md.setLabelPlace((((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextPlace()));
                md.setLabelStyle(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextStyle());
                md.setLabelSize(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getMarkTextSize());
                md.draw(g);

            }

            // drawing the Y axis title //

            if(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().isTitleOn())
            {
                g.setColor(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getAxisTitleColor());
                double yCentreX = ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getTitleXCenter();
                double yCentreY = ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getTitleYCenter();
                Point locY = ((XYPlotView)this.view).getDrawingArea().getViewPoint(yCentreX, yCentreY);
                StringDraw strY = new StringDraw(locY);
                strY.setString(this.axis.get(1).getLabel());
                strY.setAngle(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getTitleTextAngle());
                strY.setCentre(locY);
                strY.setLocation(locY);
                strY.setFont(((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getTitleTextFont(), ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getTitleTextSize(), ((XYPlotViewState)this.view.getViewState()).getYAxisViewState().getTitleTextStyle());
                draw = strY;
                draw.draw(g);
            }
        }

    }

    public void select(Point p){
    }

    public void selectAll(){
        // TODO Auto-generated method stub
    }

    public String getLabel(){
        return AxisComposer.AXIS_COMPOSER;
    }

    @Override
    public boolean contains(IPoint3d arg0){
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public void unSelectAll(){
        // TODO Auto-generated method stub

    }

    public boolean isSelected(){
        return false;
    }

	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return axisVisualizable;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.axisVisualizable = (AxisVisualizable) visualizable;
		
	}

}// end of this class
