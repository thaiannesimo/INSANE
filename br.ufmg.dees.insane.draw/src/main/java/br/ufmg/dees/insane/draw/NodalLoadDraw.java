/*
 * INSANE - Interactive Structural Analysis Environment
 * 
 * Copyright (C) 2003-2006 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's Website : http://www.dees.ufmg.br/insane
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 * 
 */

package br.ufmg.dees.insane.draw;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.Stroke;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque & Penna, Samuel
 * @since April 2004
 */
public abstract class NodalLoadDraw extends Draw{

	protected boolean 	labelOn = false;
	protected String 	label;
	protected byte 		labelPlace;
	protected int 		labelSize;
	protected byte  	labelStyle;
	protected String 	labelFont;
	protected Color 	labelColor = Color.RED;
	protected Color 	loadColor = Color.GREEN;

//  *******************************************************************************

    public static class FX extends NodalLoadDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public FX(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public FX(Point loc){
            this(loc, null);
        }

        public FX(Point loc, Object represents){
            this.setLocation(loc);
            this.setRepresents(represents);
        }

        @Override
        public Vector<Object> getShapes(){
            return null;
        }

        /**
         * Draws in a given Graphics.
         * 
         * @see java.awt.Graphics
         */
        @Override
        public void draw(Graphics2D g2){
            IMatrix m = geoTransform.getMatrix();

            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = 3 * aux2.distance(aux);

            IPoint3d pw0 = new IPoint3d(vo.x - delta, vo.y, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x - delta / 3, vo.y + delta / 10, vo.z);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / 3, vo.y - delta / 10, vo.z);
            IPoint3d pw4 = new IPoint3d(vo.x - delta / 3, vo.y, vo.z + delta / 10);
            IPoint3d pw5 = new IPoint3d(vo.x - delta / 3, vo.y, vo.z - delta / 10);
            IPoint3d pw6 = new IPoint3d(vo.x - delta / 3, vo.y, vo.z);

            IMatrix pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw0.x);
            pt.setElement(0, 1, pw0.y);
            pt.setElement(0, 2, pw0.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            double x = pt.getElement(0, 0);
            double y = pt.getElement(0, 1);
            Point p0 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw1.x);
            pt.setElement(0, 1, pw1.y);
            pt.setElement(0, 2, pw1.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p1 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw2.x);
            pt.setElement(0, 1, pw2.y);
            pt.setElement(0, 2, pw2.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p2 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw3.x);
            pt.setElement(0, 1, pw3.y);
            pt.setElement(0, 2, pw3.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p3 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw4.x);
            pt.setElement(0, 1, pw4.y);
            pt.setElement(0, 2, pw4.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p4 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw5.x);
            pt.setElement(0, 1, pw5.y);
            pt.setElement(0, 2, pw5.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p5 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw6.x);
            pt.setElement(0, 1, pw6.y);
            pt.setElement(0, 2, pw6.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p6 = new Point(view.getDrawingArea().getViewPoint(x, y));

            g2.rotate(this.getAngle(), p1.x, p1.y);

            int[] x1 = {p1.x, p2.x, p4.x};
            int[] y1 = {p1.y, p2.y, p4.y};
            int[] x2 = {p1.x, p4.x, p3.x};
            int[] y2 = {p1.y, p4.y, p3.y};
            int[] x3 = {p1.x, p3.x, p5.x};
            int[] y3 = {p1.y, p3.y, p5.y};
            int[] x4 = {p1.x, p5.x, p2.x};
            int[] y4 = {p1.y, p5.y, p2.y};
            int[] x5 = {p2.x, p4.x, p3.x, p5.x};
            int[] y5 = {p2.y, p4.y, p3.y, p5.y};
            Shape s1 = new Polygon(x1, y1, 3);
            Shape s2 = new Polygon(x2, y2, 3);
            Shape s3 = new Polygon(x3, y3, 3);
            Shape s4 = new Polygon(x4, y4, 3);
            Shape s5 = new Polygon(x5, y5, 4);

            Color temp = g2.getColor();
            Color green = new Color(loadColor.getRed()/255f, loadColor.getGreen()/255f, loadColor.getBlue()/255f, 0.4f);
            g2.setColor(green);
            g2.fill(s1);
            g2.fill(s2);
            g2.fill(s3);
            g2.fill(s4);
            g2.fill(s5);
            
            g2.setColor(loadColor);

            Stroke stk = g2.getStroke();

            g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(p0.x, p0.y, p6.x, p6.y);

            g2.setStroke(stk);

            g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            g2.drawLine(p1.x, p1.y, p3.x, p3.y);
            g2.drawLine(p1.x, p1.y, p4.x, p4.y);
            g2.drawLine(p1.x, p1.y, p5.x, p5.y);
            g2.drawLine(p4.x, p4.y, p2.x, p2.y);
            g2.drawLine(p2.x, p2.y, p5.x, p5.y);
            g2.drawLine(p5.x, p5.y, p3.x, p3.y);
            g2.drawLine(p3.x, p3.y, p4.x, p4.y);

            g2.setColor(temp);

            g2.rotate(-this.getAngle(), p1.x, p1.y);
            
            drawLabel(g2, p0);
        }

        /**
         * Returns the draw bounds in device units.
         * 
         * @return the draw bounds
         */
        @Override
        public Rectangle getBounds(){
            return null;
        }

    }// end of this class

//  *****************************************************************************

    public static class FY extends NodalLoadDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public FY(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public FY(Point loc){
            this(loc, null);
        }

        public FY(Point loc, Object represents){
            this.setLocation(loc);
            this.setRepresents(represents);
        }

        @Override
        public Vector<Object> getShapes(){
            return null;
        }

        /**
         * Draws in a given Graphics.
         * 
         * @see java.awt.Graphics
         */
        @Override
        public void draw(Graphics2D g2){
            IMatrix m = geoTransform.getMatrix();

            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = 3 * aux2.distance(aux);

            IPoint3d pw0 = new IPoint3d(vo.x, vo.y - delta, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x + delta / 10, vo.y - delta / 3, vo.z);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / 10, vo.y - delta / 3, vo.z);
            IPoint3d pw4 = new IPoint3d(vo.x, vo.y - delta / 3, vo.z + delta / 10);
            IPoint3d pw5 = new IPoint3d(vo.x, vo.y - delta / 3, vo.z - delta / 10);
            IPoint3d pw6 = new IPoint3d(vo.x, vo.y - delta / 3, vo.z);

            IMatrix pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw0.x);
            pt.setElement(0, 1, pw0.y);
            pt.setElement(0, 2, pw0.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            double x = pt.getElement(0, 0);
            double y = pt.getElement(0, 1);
            Point p0 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw1.x);
            pt.setElement(0, 1, pw1.y);
            pt.setElement(0, 2, pw1.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p1 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw2.x);
            pt.setElement(0, 1, pw2.y);
            pt.setElement(0, 2, pw2.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p2 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw3.x);
            pt.setElement(0, 1, pw3.y);
            pt.setElement(0, 2, pw3.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p3 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw4.x);
            pt.setElement(0, 1, pw4.y);
            pt.setElement(0, 2, pw4.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p4 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw5.x);
            pt.setElement(0, 1, pw5.y);
            pt.setElement(0, 2, pw5.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p5 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw6.x);
            pt.setElement(0, 1, pw6.y);
            pt.setElement(0, 2, pw6.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p6 = new Point(view.getDrawingArea().getViewPoint(x, y));

            g2.rotate(this.getAngle(), p1.x, p1.y);

            int[] x1 = {p1.x, p2.x, p4.x};
            int[] y1 = {p1.y, p2.y, p4.y};
            int[] x2 = {p1.x, p4.x, p3.x};
            int[] y2 = {p1.y, p4.y, p3.y};
            int[] x3 = {p1.x, p3.x, p5.x};
            int[] y3 = {p1.y, p3.y, p5.y};
            int[] x4 = {p1.x, p5.x, p2.x};
            int[] y4 = {p1.y, p5.y, p2.y};
            int[] x5 = {p2.x, p4.x, p3.x, p5.x};
            int[] y5 = {p2.y, p4.y, p3.y, p5.y};
            Shape s1 = new Polygon(x1, y1, 3);
            Shape s2 = new Polygon(x2, y2, 3);
            Shape s3 = new Polygon(x3, y3, 3);
            Shape s4 = new Polygon(x4, y4, 3);
            Shape s5 = new Polygon(x5, y5, 4);

            Color temp = g2.getColor();
            Color green = new Color(loadColor.getRed()/255f, loadColor.getGreen()/255f, loadColor.getBlue()/255f, 0.4f);
            g2.setColor(green);
            g2.fill(s1);
            g2.fill(s2);
            g2.fill(s3);
            g2.fill(s4);
            g2.fill(s5);
            
            g2.setColor(loadColor);

            Stroke stk = g2.getStroke();

            g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(p0.x, p0.y, p6.x, p6.y);

            g2.setStroke(stk);

            g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            g2.drawLine(p1.x, p1.y, p3.x, p3.y);
            g2.drawLine(p1.x, p1.y, p4.x, p4.y);
            g2.drawLine(p1.x, p1.y, p5.x, p5.y);
            g2.drawLine(p4.x, p4.y, p2.x, p2.y);
            g2.drawLine(p2.x, p2.y, p5.x, p5.y);
            g2.drawLine(p5.x, p5.y, p3.x, p3.y);
            g2.drawLine(p3.x, p3.y, p4.x, p4.y);

            g2.setColor(temp);

            g2.rotate(-this.getAngle(), p1.x, p1.y);
            
            drawLabel(g2, p0);
        }

        /**
         * Returns the draw bounds in device units.
         * 
         * @return the draw bounds
         */
        @Override
        public Rectangle getBounds(){
            return null;
        }

    }// end of this class

//  *****************************************************************************

    public static class FZ extends NodalLoadDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public FZ(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public FZ(Point loc){
            this(loc, null);
        }

        public FZ(Point loc, Object represents){
            this.setLocation(loc);
            this.setRepresents(represents);
        }

        @Override
        public Vector<Object> getShapes(){
            return null;
        }

        /**
         * Draws in a given Graphics.
         * 
         * @see java.awt.Graphics
         */
        @Override
        public void draw(Graphics2D g2){
            IMatrix m = geoTransform.getMatrix();

            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = 3 * aux2.distance(aux);

            IPoint3d pw0 = new IPoint3d(vo.x, vo.y, vo.z - delta);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x + delta / 10, vo.y, vo.z - delta / 3);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / 10, vo.y, vo.z - delta / 3);
            IPoint3d pw4 = new IPoint3d(vo.x, vo.y + delta / 10, vo.z - delta / 3);
            IPoint3d pw5 = new IPoint3d(vo.x, vo.y - delta / 10, vo.z - delta / 3);
            IPoint3d pw6 = new IPoint3d(vo.x, vo.y, vo.z - delta / 3);

            IMatrix pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw0.x);
            pt.setElement(0, 1, pw0.y);
            pt.setElement(0, 2, pw0.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            double x = pt.getElement(0, 0);
            double y = pt.getElement(0, 1);
            Point p0 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw1.x);
            pt.setElement(0, 1, pw1.y);
            pt.setElement(0, 2, pw1.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p1 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw2.x);
            pt.setElement(0, 1, pw2.y);
            pt.setElement(0, 2, pw2.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p2 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw3.x);
            pt.setElement(0, 1, pw3.y);
            pt.setElement(0, 2, pw3.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p3 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw4.x);
            pt.setElement(0, 1, pw4.y);
            pt.setElement(0, 2, pw4.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p4 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw5.x);
            pt.setElement(0, 1, pw5.y);
            pt.setElement(0, 2, pw5.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p5 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw6.x);
            pt.setElement(0, 1, pw6.y);
            pt.setElement(0, 2, pw6.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p6 = new Point(view.getDrawingArea().getViewPoint(x, y));

            g2.rotate(this.getAngle(), p1.x, p1.y);

            int[] x1 = {p1.x, p2.x, p4.x};
            int[] y1 = {p1.y, p2.y, p4.y};
            int[] x2 = {p1.x, p4.x, p3.x};
            int[] y2 = {p1.y, p4.y, p3.y};
            int[] x3 = {p1.x, p3.x, p5.x};
            int[] y3 = {p1.y, p3.y, p5.y};
            int[] x4 = {p1.x, p5.x, p2.x};
            int[] y4 = {p1.y, p5.y, p2.y};
            int[] x5 = {p2.x, p4.x, p3.x, p5.x};
            int[] y5 = {p2.y, p4.y, p3.y, p5.y};
            Shape s1 = new Polygon(x1, y1, 3);
            Shape s2 = new Polygon(x2, y2, 3);
            Shape s3 = new Polygon(x3, y3, 3);
            Shape s4 = new Polygon(x4, y4, 3);
            Shape s5 = new Polygon(x5, y5, 4);

            Color temp = g2.getColor();
            Color green = new Color(loadColor.getRed()/255f, loadColor.getGreen()/255f, loadColor.getBlue()/255f, 0.4f);
            g2.setColor(green);
            g2.fill(s1);
            g2.fill(s2);
            g2.fill(s3);
            g2.fill(s4);
            g2.fill(s5);
            
            g2.setColor(loadColor);

            Stroke stk = g2.getStroke();

            g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(p0.x, p0.y, p6.x, p6.y);

            g2.setStroke(stk);

            g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            g2.drawLine(p1.x, p1.y, p3.x, p3.y);
            g2.drawLine(p1.x, p1.y, p4.x, p4.y);
            g2.drawLine(p1.x, p1.y, p5.x, p5.y);
            g2.drawLine(p4.x, p4.y, p2.x, p2.y);
            g2.drawLine(p2.x, p2.y, p5.x, p5.y);
            g2.drawLine(p5.x, p5.y, p3.x, p3.y);
            g2.drawLine(p3.x, p3.y, p4.x, p4.y);

            g2.setColor(temp);

            g2.rotate(-this.getAngle(), p1.x, p1.y);
            
            drawLabel(g2, p0);
        }

        /**
         * Returns the draw bounds in device units.
         * 
         * @return the draw bounds
         */
        @Override
        public Rectangle getBounds(){
            return null;
        }

    }// end of this class

//  *****************************************************************************

    public static class MX extends NodalLoadDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public MX(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public MX(Point loc){
            this(loc, null);
        }

        public MX(Point loc, Object represents){
            this.setLocation(loc);
            this.setRepresents(represents);
        }

        @Override
        public Vector<Object> getShapes(){
            return null;
        }

        /**
         * Draws in a given Graphics.
         * 
         * @see java.awt.Graphics
         */
        @Override
        public void draw(Graphics2D g2){
            IMatrix m = geoTransform.getMatrix();

            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = 3 * aux2.distance(aux);

            IPoint3d pw0 = new IPoint3d(vo.x - delta, vo.y, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x - delta / 3, vo.y + delta / 10, vo.z);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / 3, vo.y - delta / 10, vo.z);
            IPoint3d pw4 = new IPoint3d(vo.x - delta / 3, vo.y, vo.z + delta / 10);
            IPoint3d pw5 = new IPoint3d(vo.x - delta / 3, vo.y, vo.z - delta / 10);
            IPoint3d pw6 = new IPoint3d(vo.x - delta / 3, vo.y, vo.z);
            IPoint3d pw7 = new IPoint3d(vo.x - 2 * delta / 3, vo.y + delta / 10, vo.z);
            IPoint3d pw8 = new IPoint3d(vo.x - 2 * delta / 3, vo.y - delta / 10, vo.z);
            IPoint3d pw9 = new IPoint3d(vo.x - 2 * delta / 3, vo.y, vo.z + delta / 10);
            IPoint3d pw10 = new IPoint3d(vo.x - 2 * delta / 3, vo.y, vo.z - delta / 10);
            IPoint3d pw11 = new IPoint3d(vo.x - 2 * delta / 3, vo.y, vo.z);

            IMatrix pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw0.x);
            pt.setElement(0, 1, pw0.y);
            pt.setElement(0, 2, pw0.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            double x = pt.getElement(0, 0);
            double y = pt.getElement(0, 1);
            Point p0 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw1.x);
            pt.setElement(0, 1, pw1.y);
            pt.setElement(0, 2, pw1.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p1 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw2.x);
            pt.setElement(0, 1, pw2.y);
            pt.setElement(0, 2, pw2.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p2 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw3.x);
            pt.setElement(0, 1, pw3.y);
            pt.setElement(0, 2, pw3.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p3 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw4.x);
            pt.setElement(0, 1, pw4.y);
            pt.setElement(0, 2, pw4.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p4 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw5.x);
            pt.setElement(0, 1, pw5.y);
            pt.setElement(0, 2, pw5.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p5 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw6.x);
            pt.setElement(0, 1, pw6.y);
            pt.setElement(0, 2, pw6.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p6 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw7.x);
            pt.setElement(0, 1, pw7.y);
            pt.setElement(0, 2, pw7.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p7 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw8.x);
            pt.setElement(0, 1, pw8.y);
            pt.setElement(0, 2, pw8.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p8 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw9.x);
            pt.setElement(0, 1, pw9.y);
            pt.setElement(0, 2, pw9.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p9 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw10.x);
            pt.setElement(0, 1, pw10.y);
            pt.setElement(0, 2, pw10.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p10 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw11.x);
            pt.setElement(0, 1, pw11.y);
            pt.setElement(0, 2, pw11.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p11 = new Point(view.getDrawingArea().getViewPoint(x, y));

            g2.rotate(this.getAngle(), p1.x, p1.y);

            int[] x1 = {p1.x, p2.x, p4.x};
            int[] y1 = {p1.y, p2.y, p4.y};
            int[] x2 = {p1.x, p4.x, p3.x};
            int[] y2 = {p1.y, p4.y, p3.y};
            int[] x3 = {p1.x, p3.x, p5.x};
            int[] y3 = {p1.y, p3.y, p5.y};
            int[] x4 = {p1.x, p5.x, p2.x};
            int[] y4 = {p1.y, p5.y, p2.y};
            int[] x5 = {p6.x, p7.x, p9.x};
            int[] y5 = {p6.y, p7.y, p9.y};
            int[] x6 = {p6.x, p9.x, p8.x};
            int[] y6 = {p6.y, p9.y, p8.y};
            int[] x7 = {p6.x, p8.x, p10.x};
            int[] y7 = {p6.y, p8.y, p10.y};
            int[] x8 = {p6.x, p10.x, p7.x};
            int[] y8 = {p6.y, p10.y, p7.y};
            int[] xb1 = {p2.x, p4.x, p3.x, p5.x};
            int[] yb1 = {p2.y, p4.y, p3.y, p5.y};
            int[] xb2 = {p7.x, p9.x, p8.x, p10.x};
            int[] yb2 = {p7.y, p9.y, p8.y, p10.y};

            Shape s1 = new Polygon(x1, y1, 3);
            Shape s2 = new Polygon(x2, y2, 3);
            Shape s3 = new Polygon(x3, y3, 3);
            Shape s4 = new Polygon(x4, y4, 3);
            Shape s5 = new Polygon(x5, y5, 3);
            Shape s6 = new Polygon(x6, y6, 3);
            Shape s7 = new Polygon(x7, y7, 3);
            Shape s8 = new Polygon(x8, y8, 3);
            Shape sb1 = new Polygon(xb1, yb1, 4);
            Shape sb2 = new Polygon(xb2, yb2, 4);

            Color temp = g2.getColor();
            Color green = new Color(loadColor.getRed()/255f, loadColor.getGreen()/255f, loadColor.getBlue()/255f, 0.4f);
            g2.setColor(green);
            g2.fill(s1);
            g2.fill(s2);
            g2.fill(s3);
            g2.fill(s4);
            g2.fill(s5);
            g2.fill(s6);
            g2.fill(s7);
            g2.fill(s8);
            g2.fill(sb1);
            g2.fill(sb2);

            g2.setColor(loadColor);
            
            Stroke stk = g2.getStroke();
            
            g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.drawLine(p0.x, p0.y, p11.x, p11.y);

            g2.setStroke(stk);
            g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            g2.drawLine(p1.x, p1.y, p3.x, p3.y);
            g2.drawLine(p1.x, p1.y, p4.x, p4.y);
            g2.drawLine(p1.x, p1.y, p5.x, p5.y);
            g2.drawLine(p4.x, p4.y, p2.x, p2.y);
            g2.drawLine(p2.x, p2.y, p5.x, p5.y);
            g2.drawLine(p5.x, p5.y, p3.x, p3.y);
            g2.drawLine(p3.x, p3.y, p4.x, p4.y);
            g2.drawLine(p6.x, p6.y, p7.x, p7.y);
            g2.drawLine(p6.x, p6.y, p8.x, p8.y);
            g2.drawLine(p6.x, p6.y, p9.x, p9.y);
            g2.drawLine(p6.x, p6.y, p10.x, p10.y);
            g2.drawLine(p9.x, p9.y, p7.x, p7.y);
            g2.drawLine(p7.x, p7.y, p10.x, p10.y);
            g2.drawLine(p10.x, p10.y, p8.x, p8.y);
            g2.drawLine(p8.x, p8.y, p9.x, p9.y);

            g2.setColor(temp);

            g2.rotate(-this.getAngle(), p1.x, p1.y);
            
            drawLabel(g2, p0);
        }

        /**
         * Returns the draw bounds in device units.
         * 
         * @return the draw bounds
         */
        @Override
        public Rectangle getBounds(){
            return null;
        }

    }// end of this class

//  ****************************************************************************************************

    public static class MY extends NodalLoadDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public MY(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public MY(Point loc){
            this(loc, null);
        }

        public MY(Point loc, Object represents){
            this.setLocation(loc);
            this.setRepresents(represents);
        }

        @Override
        public Vector<Object> getShapes(){
            return null;
        }

        /**
         * Draws in a given Graphics.
         * 
         * @see java.awt.Graphics
         */
        @Override
        public void draw(Graphics2D g2){
            IMatrix m = geoTransform.getMatrix();

            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = 3 * aux2.distance(aux);

            IPoint3d pw0 = new IPoint3d(vo.x, vo.y - delta, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x + delta / 10, vo.y - delta / 3, vo.z);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / 10, vo.y - delta / 3, vo.z);
            IPoint3d pw4 = new IPoint3d(vo.x, vo.y - delta / 3, vo.z + delta / 10);
            IPoint3d pw5 = new IPoint3d(vo.x, vo.y - delta / 3, vo.z - delta / 10);
            IPoint3d pw6 = new IPoint3d(vo.x, vo.y - delta / 3, vo.z);
            IPoint3d pw7 = new IPoint3d(vo.x + delta / 10, vo.y - 2 * delta / 3, vo.z);
            IPoint3d pw8 = new IPoint3d(vo.x - delta / 10, vo.y - 2 * delta / 3, vo.z);
            IPoint3d pw9 = new IPoint3d(vo.x, vo.y - 2 * delta / 3, vo.z + delta / 10);
            IPoint3d pw10 = new IPoint3d(vo.x, vo.y - 2 * delta / 3, vo.z - delta / 10);
            IPoint3d pw11 = new IPoint3d(vo.x, vo.y - 2 * delta / 3, vo.z);

            IMatrix pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw0.x);
            pt.setElement(0, 1, pw0.y);
            pt.setElement(0, 2, pw0.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            double x = pt.getElement(0, 0);
            double y = pt.getElement(0, 1);
            Point p0 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw1.x);
            pt.setElement(0, 1, pw1.y);
            pt.setElement(0, 2, pw1.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p1 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw2.x);
            pt.setElement(0, 1, pw2.y);
            pt.setElement(0, 2, pw2.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p2 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw3.x);
            pt.setElement(0, 1, pw3.y);
            pt.setElement(0, 2, pw3.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p3 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw4.x);
            pt.setElement(0, 1, pw4.y);
            pt.setElement(0, 2, pw4.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p4 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw5.x);
            pt.setElement(0, 1, pw5.y);
            pt.setElement(0, 2, pw5.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p5 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw6.x);
            pt.setElement(0, 1, pw6.y);
            pt.setElement(0, 2, pw6.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p6 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw7.x);
            pt.setElement(0, 1, pw7.y);
            pt.setElement(0, 2, pw7.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p7 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw8.x);
            pt.setElement(0, 1, pw8.y);
            pt.setElement(0, 2, pw8.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p8 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw9.x);
            pt.setElement(0, 1, pw9.y);
            pt.setElement(0, 2, pw9.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p9 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw10.x);
            pt.setElement(0, 1, pw10.y);
            pt.setElement(0, 2, pw10.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p10 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw11.x);
            pt.setElement(0, 1, pw11.y);
            pt.setElement(0, 2, pw11.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p11 = new Point(view.getDrawingArea().getViewPoint(x, y));

            g2.rotate(this.getAngle(), p1.x, p1.y);

            int[] x1 = {p1.x, p2.x, p4.x};
            int[] y1 = {p1.y, p2.y, p4.y};
            int[] x2 = {p1.x, p4.x, p3.x};
            int[] y2 = {p1.y, p4.y, p3.y};
            int[] x3 = {p1.x, p3.x, p5.x};
            int[] y3 = {p1.y, p3.y, p5.y};
            int[] x4 = {p1.x, p5.x, p2.x};
            int[] y4 = {p1.y, p5.y, p2.y};
            int[] x5 = {p6.x, p7.x, p9.x};
            int[] y5 = {p6.y, p7.y, p9.y};
            int[] x6 = {p6.x, p9.x, p8.x};
            int[] y6 = {p6.y, p9.y, p8.y};
            int[] x7 = {p6.x, p8.x, p10.x};
            int[] y7 = {p6.y, p8.y, p10.y};
            int[] x8 = {p6.x, p10.x, p7.x};
            int[] y8 = {p6.y, p10.y, p7.y};
            int[] xb1 = {p2.x, p4.x, p3.x, p5.x};
            int[] yb1 = {p2.y, p4.y, p3.y, p5.y};
            int[] xb2 = {p7.x, p9.x, p8.x, p10.x};
            int[] yb2 = {p7.y, p9.y, p8.y, p10.y};

            Shape s1 = new Polygon(x1, y1, 3);
            Shape s2 = new Polygon(x2, y2, 3);
            Shape s3 = new Polygon(x3, y3, 3);
            Shape s4 = new Polygon(x4, y4, 3);
            Shape s5 = new Polygon(x5, y5, 3);
            Shape s6 = new Polygon(x6, y6, 3);
            Shape s7 = new Polygon(x7, y7, 3);
            Shape s8 = new Polygon(x8, y8, 3);
            Shape sb1 = new Polygon(xb1, yb1, 4);
            Shape sb2 = new Polygon(xb2, yb2, 4);

            Color temp = g2.getColor();
            Color green = new Color(loadColor.getRed()/255f, loadColor.getGreen()/255f, loadColor.getBlue()/255f, 0.4f);
            g2.setColor(green);
            g2.fill(s1);
            g2.fill(s2);
            g2.fill(s3);
            g2.fill(s4);
            g2.fill(s5);
            g2.fill(s6);
            g2.fill(s7);
            g2.fill(s8);
            g2.fill(sb1);
            g2.fill(sb2);

            g2.setColor(loadColor);
            
            Stroke stk = g2.getStroke();
            g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.drawLine(p0.x, p0.y, p11.x, p11.y);

            g2.setStroke(stk);
            g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            g2.drawLine(p1.x, p1.y, p3.x, p3.y);
            g2.drawLine(p1.x, p1.y, p4.x, p4.y);
            g2.drawLine(p1.x, p1.y, p5.x, p5.y);
            g2.drawLine(p4.x, p4.y, p2.x, p2.y);
            g2.drawLine(p2.x, p2.y, p5.x, p5.y);
            g2.drawLine(p5.x, p5.y, p3.x, p3.y);
            g2.drawLine(p3.x, p3.y, p4.x, p4.y);
            g2.drawLine(p6.x, p6.y, p7.x, p7.y);
            g2.drawLine(p6.x, p6.y, p8.x, p8.y);
            g2.drawLine(p6.x, p6.y, p9.x, p9.y);
            g2.drawLine(p6.x, p6.y, p10.x, p10.y);
            g2.drawLine(p9.x, p9.y, p7.x, p7.y);
            g2.drawLine(p7.x, p7.y, p10.x, p10.y);
            g2.drawLine(p10.x, p10.y, p8.x, p8.y);
            g2.drawLine(p8.x, p8.y, p9.x, p9.y);

            g2.setColor(temp);

            g2.rotate(-this.getAngle(), p1.x, p1.y);
            
            drawLabel(g2, p0);
        }

        /**
         * Returns the draw bounds in device units.
         * 
         * @return the draw bounds
         */
        @Override
        public Rectangle getBounds(){
            return null;
        }

    }// end of this class

//  ****************************************************************************************************

    public static class MZ extends NodalLoadDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public MZ(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public MZ(Point loc){
            this(loc, null);
        }

        public MZ(Point loc, Object represents){
            this.setLocation(loc);
            this.setRepresents(represents);
        }

        @Override
        public Vector<Object> getShapes(){
            return null;
        }

        /**
         * Draws in a given Graphics.
         * 
         * @see java.awt.Graphics
         */
        @Override
        public void draw(Graphics2D g2){
            IMatrix m = geoTransform.getMatrix();

            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = 3 * aux2.distance(aux);

            IPoint3d pw0 = new IPoint3d(vo.x, vo.y, vo.z - delta);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x + delta / 10, vo.y, vo.z - delta / 3);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / 10, vo.y, vo.z - delta / 3);
            IPoint3d pw4 = new IPoint3d(vo.x, vo.y + delta / 10, vo.z - delta / 3);
            IPoint3d pw5 = new IPoint3d(vo.x, vo.y - delta / 10, vo.z - delta / 3);
            IPoint3d pw6 = new IPoint3d(vo.x, vo.y, vo.z - delta / 3);
            IPoint3d pw7 = new IPoint3d(vo.x + delta / 10, vo.y, vo.z - 2 * delta / 3);
            IPoint3d pw8 = new IPoint3d(vo.x - delta / 10, vo.y, vo.z - 2 * delta / 3);
            IPoint3d pw9 = new IPoint3d(vo.x, vo.y + delta / 10, vo.z - 2 * delta / 3);
            IPoint3d pw10 = new IPoint3d(vo.x, vo.y - delta / 10, vo.z - 2 * delta / 3);
            IPoint3d pw11 = new IPoint3d(vo.x, vo.y, vo.z - 2 * delta / 3);

            IMatrix pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw0.x);
            pt.setElement(0, 1, pw0.y);
            pt.setElement(0, 2, pw0.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            double x = pt.getElement(0, 0);
            double y = pt.getElement(0, 1);
            Point p0 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw1.x);
            pt.setElement(0, 1, pw1.y);
            pt.setElement(0, 2, pw1.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p1 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw2.x);
            pt.setElement(0, 1, pw2.y);
            pt.setElement(0, 2, pw2.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p2 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw3.x);
            pt.setElement(0, 1, pw3.y);
            pt.setElement(0, 2, pw3.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p3 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw4.x);
            pt.setElement(0, 1, pw4.y);
            pt.setElement(0, 2, pw4.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p4 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw5.x);
            pt.setElement(0, 1, pw5.y);
            pt.setElement(0, 2, pw5.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p5 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw6.x);
            pt.setElement(0, 1, pw6.y);
            pt.setElement(0, 2, pw6.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p6 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw7.x);
            pt.setElement(0, 1, pw7.y);
            pt.setElement(0, 2, pw7.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p7 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw8.x);
            pt.setElement(0, 1, pw8.y);
            pt.setElement(0, 2, pw8.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p8 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw9.x);
            pt.setElement(0, 1, pw9.y);
            pt.setElement(0, 2, pw9.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p9 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw10.x);
            pt.setElement(0, 1, pw10.y);
            pt.setElement(0, 2, pw10.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p10 = new Point(view.getDrawingArea().getViewPoint(x, y));

            pt = new IMatrix(1, 4);
            pt.setElement(0, 0, pw11.x);
            pt.setElement(0, 1, pw11.y);
            pt.setElement(0, 2, pw11.z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x = pt.getElement(0, 0);
            y = pt.getElement(0, 1);
            Point p11 = new Point(view.getDrawingArea().getViewPoint(x, y));

            g2.rotate(this.getAngle(), p1.x, p1.y);

            int[] x1 = {p1.x, p2.x, p4.x};
            int[] y1 = {p1.y, p2.y, p4.y};
            int[] x2 = {p1.x, p4.x, p3.x};
            int[] y2 = {p1.y, p4.y, p3.y};
            int[] x3 = {p1.x, p3.x, p5.x};
            int[] y3 = {p1.y, p3.y, p5.y};
            int[] x4 = {p1.x, p5.x, p2.x};
            int[] y4 = {p1.y, p5.y, p2.y};
            int[] x5 = {p6.x, p7.x, p9.x};
            int[] y5 = {p6.y, p7.y, p9.y};
            int[] x6 = {p6.x, p9.x, p8.x};
            int[] y6 = {p6.y, p9.y, p8.y};
            int[] x7 = {p6.x, p8.x, p10.x};
            int[] y7 = {p6.y, p8.y, p10.y};
            int[] x8 = {p6.x, p10.x, p7.x};
            int[] y8 = {p6.y, p10.y, p7.y};
            int[] xb1 = {p2.x, p4.x, p3.x, p5.x};
            int[] yb1 = {p2.y, p4.y, p3.y, p5.y};
            int[] xb2 = {p7.x, p9.x, p8.x, p10.x};
            int[] yb2 = {p7.y, p9.y, p8.y, p10.y};

            Shape s1 = new Polygon(x1, y1, 3);
            Shape s2 = new Polygon(x2, y2, 3);
            Shape s3 = new Polygon(x3, y3, 3);
            Shape s4 = new Polygon(x4, y4, 3);
            Shape s5 = new Polygon(x5, y5, 3);
            Shape s6 = new Polygon(x6, y6, 3);
            Shape s7 = new Polygon(x7, y7, 3);
            Shape s8 = new Polygon(x8, y8, 3);
            Shape sb1 = new Polygon(xb1, yb1, 4);
            Shape sb2 = new Polygon(xb2, yb2, 4);

            Color temp = g2.getColor();
            Color green = new Color(loadColor.getRed()/255f, loadColor.getGreen()/255f, loadColor.getBlue()/255f, 0.4f);
            g2.setColor(green);
            g2.fill(s1);
            g2.fill(s2);
            g2.fill(s3);
            g2.fill(s4);
            g2.fill(s5);
            g2.fill(s6);
            g2.fill(s7);
            g2.fill(s8);
            g2.fill(sb1);
            g2.fill(sb2);

            g2.setColor(loadColor);
            
            Stroke stk = g2.getStroke();
            g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.drawLine(p0.x, p0.y, p11.x, p11.y);

            g2.setStroke(stk);
            g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            g2.drawLine(p1.x, p1.y, p3.x, p3.y);
            g2.drawLine(p1.x, p1.y, p4.x, p4.y);
            g2.drawLine(p1.x, p1.y, p5.x, p5.y);
            g2.drawLine(p4.x, p4.y, p2.x, p2.y);
            g2.drawLine(p2.x, p2.y, p5.x, p5.y);
            g2.drawLine(p5.x, p5.y, p3.x, p3.y);
            g2.drawLine(p3.x, p3.y, p4.x, p4.y);
            g2.drawLine(p6.x, p6.y, p7.x, p7.y);
            g2.drawLine(p6.x, p6.y, p8.x, p8.y);
            g2.drawLine(p6.x, p6.y, p9.x, p9.y);
            g2.drawLine(p6.x, p6.y, p10.x, p10.y);
            g2.drawLine(p9.x, p9.y, p7.x, p7.y);
            g2.drawLine(p7.x, p7.y, p10.x, p10.y);
            g2.drawLine(p10.x, p10.y, p8.x, p8.y);
            g2.drawLine(p8.x, p8.y, p9.x, p9.y);

            g2.setColor(temp);

            g2.rotate(-this.getAngle(), p1.x, p1.y);
            
            drawLabel(g2, p0);
        }

        /**
         * Returns the draw bounds in device units.
         * @return the draw bounds
         */
        @Override
        public Rectangle getBounds(){
            return null;
        }

    }//end of this class

	public byte getLabelPlace() {
		return labelPlace;
	}

	public void setLabelPlace(byte labelPlace) {
		this.labelPlace = labelPlace;
	}

	public int getLabelSize() {
		return labelSize;
	}

	public void setLabelSize(int labelSize) {
		this.labelSize = labelSize;
	}

	public byte getLabelStyle() {
		return labelStyle;
	}

	public void setLabelStyle(byte labelStyle) {
		this.labelStyle = labelStyle;
	}

	public String getLabelFont() {
		return labelFont;
	}

	public void setLabelFont(String labelFont) {
		this.labelFont = labelFont;
	}

	public Color getLabelColor() {
		return labelColor;
	}

	public void setLabelColor(Color labelColor) {
		this.labelColor = labelColor;
	}
	
	@Override
	public String getLabel() {
		return label;
	}

	@Override
	public void setLabel(String label) {
		this.label = label;
	}

	public boolean isLabelOn() {
		return labelOn;
	}

	public void setLabelOn(boolean labelOn) {
		this.labelOn = labelOn;
	}
	
	public Color getLoadColor() {
		return loadColor;
	}

	public void setLoadColor(Color loadColor) {
		this.loadColor = loadColor;
	}
	
	//drawing the label
	protected void drawLabel(Graphics g2, Point p){
		if(this.labelOn){
			int x = p.x;
			int y = p.y;
			int width = this.getSize().width/2;
			int height = this.getSize().height/2;
			
			g2.setColor(labelColor);
			g2.setFont(new Font(this.labelFont, this.labelStyle, this.labelSize));
			FontMetrics metrics = g2.getFontMetrics();
			int txtWidth = metrics.stringWidth(this.label);
			int txtHeight = metrics.getHeight();
			switch (this.labelPlace){
			case 1:{
				g2.drawString(label, x+txtWidth/2, y-3*height);
				break;
			}
			case 2:{
				g2.drawString(label, x-txtWidth/2, y+height+txtHeight);
				break;
			}
			case 3:{
				g2.drawString(label, x+width, y);
				break;
			}
			case 4:{
				g2.drawString(label, x-width-txtWidth, y);
				break;
			}
			}
		}
	}

//  ****************************************************************************************************

}
