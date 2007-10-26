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

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque & Penna, Samuel
 * @since April 2004
 */
public abstract class NodalLoadDraw extends Draw{

    protected Color loadColor = Color.GREEN;
    protected IPoint3d vo;
    protected double scale = 1.0;
    //arrow height
    public double h = 3;
    //arrow width
    public double o = 10;
    //delta factor
    public double n = 3;
    //arrow length
    public double l = 1;

    protected IMatrix rotationMatrix;
    
    public static class FX extends NodalLoadDraw{

        public FX(IPoint3d vo, IView view, Object represents){
            this.vo = vo;
            this.setView(view);
            this.rotationMatrix = new IMatrix(3,3);
            this.rotationMatrix.setZero();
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
            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = this.getView().getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
            double delta = n * aux2.distance(aux);
            
            IPoint3d pw0 = new IPoint3d(vo.x - delta*scale*l, vo.y, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x - delta / h, vo.y + delta / o, vo.z);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / h, vo.y - delta / o, vo.z);
            IPoint3d pw4 = new IPoint3d(vo.x - delta / h, vo.y, vo.z + delta / o);
            IPoint3d pw5 = new IPoint3d(vo.x - delta / h, vo.y, vo.z - delta / o);
            IPoint3d pw6 = new IPoint3d(vo.x - delta / h, vo.y, vo.z);

//            pw0 = this.rotate(pw0);
//            pw1 = this.rotate(pw1);
//            pw2 = this.rotate(pw2);
//            pw3 = this.rotate(pw3);
//            pw4 = this.rotate(pw4);
//            pw5 = this.rotate(pw5);
//            pw6 = this.rotate(pw6);
            
            Point p0 = this.transform(pw0);
            Point p1 = this.transform(pw1);
            Point p2 = this.transform(pw2);
            Point p3 = this.transform(pw3);
            Point p4 = this.transform(pw4);
            Point p5 = this.transform(pw5);
            Point p6 = this.transform(pw6);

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
            Color green = new Color(loadColor.getRed() / 255f, loadColor.getGreen() / 255f, loadColor.getBlue() / 255f, 0.4f);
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

    public static class FY extends NodalLoadDraw{

        public FY(IPoint3d vo, IView view, Object represents){
            this.vo = vo;
            this.setView(view);
            this.rotationMatrix = new IMatrix(3,3);
            this.rotationMatrix.setZero();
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
            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = this.getView().getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
            double delta = n * aux2.distance(aux);

//            double[] deltaAux = {0,0,delta};
//            IVector vd = new IVector(deltaAux);
//            vd = rotateVector(vd);
//            
//            double vdx = vd.getElement(0);
//            double vdy = vd.getElement(1);
//            double vdz = vd.getElement(2);
//            
//            IPoint3d pw0 = new IPoint3d(vo.x +vdx, vo.y +vdy - delta*scale*l, vo.z +vdz);
//            IPoint3d pw1 = new IPoint3d(vo.x +vdx, vo.y +vdy , vo.z);
//            IPoint3d pw2 = new IPoint3d(vo.x +vdx + delta / o, vo.y +vdy  - delta / h, vo.z +vdz);
//            IPoint3d pw3 = new IPoint3d(vo.x +vdx - delta / o, vo.y +vdy  - delta / h, vo.z +vdz);
//            IPoint3d pw4 = new IPoint3d(vo.x +vdx, vo.y +vdy  - delta / h, vo.z + delta / o +vdz);
//            IPoint3d pw5 = new IPoint3d(vo.x +vdx, vo.y +vdy  - delta / h, vo.z - delta / o +vdz);
//            IPoint3d pw6 = new IPoint3d(vo.x +vdx, vo.y +vdy  - delta / h, vo.z +vdz);
            
            IPoint3d pw0 = new IPoint3d(vo.x, vo.y - delta*scale*l, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x + delta / o, vo.y - delta / h, vo.z);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / o, vo.y - delta / h, vo.z);
            IPoint3d pw4 = new IPoint3d(vo.x, vo.y - delta / h, vo.z + delta / o);
            IPoint3d pw5 = new IPoint3d(vo.x, vo.y - delta / h, vo.z - delta / o);
            IPoint3d pw6 = new IPoint3d(vo.x, vo.y - delta / h, vo.z);

//            pw0 = this.rotate(pw0);
//            pw1 = this.rotate(pw1);
//            pw2 = this.rotate(pw2);
//            pw3 = this.rotate(pw3);
//            pw4 = this.rotate(pw4);
//            pw5 = this.rotate(pw5);
//            pw6 = this.rotate(pw6);

            Point p0 = this.transform(pw0);
            Point p1 = this.transform(pw1);
            Point p2 = this.transform(pw2);
            Point p3 = this.transform(pw3);
            Point p4 = this.transform(pw4);
            Point p5 = this.transform(pw5);
            Point p6 = this.transform(pw6);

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
            Color green = new Color(loadColor.getRed() / 255f, loadColor.getGreen() / 255f, loadColor.getBlue() / 255f, 0.4f);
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

    public static class FZ extends NodalLoadDraw{

        public FZ(IPoint3d vo, IView view, Object represents){
            this.vo = vo;
            this.setView(view);
            this.rotationMatrix = new IMatrix(3,3);
            this.rotationMatrix.setZero();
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
            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = this.getView().getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
            double delta = n * aux2.distance(aux);
            
//            double[] deltaAux = {0,0,delta};
//            
//            IVector vd = new IVector(deltaAux);
//            vd = rotateVector(vd);
//            
//            double vdx = vd.getElement(0);
//            double vdy = vd.getElement(0);
//            double vdz = vd.getElement(0);
//            
//            
//            IPoint3d pw0 = new IPoint3d(vo.x +vdx, vo.y+vdy, vo.z - delta*scale*l +vdz*scale*l);
//            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
//            IPoint3d pw2 = new IPoint3d(vo.x +vdx + delta / o, vo.y+vdy, vo.z - delta / h +vdz);
//            IPoint3d pw3 = new IPoint3d(vo.x +vdx - delta / o, vo.y+vdy, vo.z - delta / h +vdz);
//            IPoint3d pw4 = new IPoint3d(vo.x +vdx, vo.y + delta / o+vdy, vo.z - delta / h +vdz);
//            IPoint3d pw5 = new IPoint3d(vo.x +vdx, vo.y - delta / o+vdy, vo.z - delta / h +vdz);
//            IPoint3d pw6 = new IPoint3d(vo.x +vdx, vo.y +vdy, vo.z - delta / h +vdz);

            IPoint3d pw0 = new IPoint3d(vo.x, vo.y, vo.z - delta*scale*l);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x + delta / o, vo.y, vo.z - delta / h);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / o, vo.y, vo.z - delta / h);
            IPoint3d pw4 = new IPoint3d(vo.x, vo.y + delta / o, vo.z - delta / h);
            IPoint3d pw5 = new IPoint3d(vo.x, vo.y - delta / o, vo.z - delta / h);
            IPoint3d pw6 = new IPoint3d(vo.x, vo.y, vo.z - delta / h);

//            pw0 = this.rotate(pw0);
//            pw1 = this.rotate(pw1);
//            pw2 = this.rotate(pw2);
//            pw3 = this.rotate(pw3);
//            pw4 = this.rotate(pw4);
//            pw5 = this.rotate(pw5);
//            pw6 = this.rotate(pw6);
            
            Point p0 = this.transform(pw0);
            Point p1 = this.transform(pw1);
            Point p2 = this.transform(pw2);
            Point p3 = this.transform(pw3);
            Point p4 = this.transform(pw4);
            Point p5 = this.transform(pw5);
            Point p6 = this.transform(pw6);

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
            Color green = new Color(loadColor.getRed() / 255f, loadColor.getGreen() / 255f, loadColor.getBlue() / 255f, 0.4f);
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

    public static class MX extends NodalLoadDraw{

        public MX(IPoint3d vo, IView view, Object represents){
            this.vo = vo;
            this.setView(view);
            this.rotationMatrix = new IMatrix(3,3);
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
            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = this.getView().getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
            double delta = n * aux2.distance(aux);

            IPoint3d pw0 = new IPoint3d(vo.x - delta*scale*l, vo.y, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x - delta / h, vo.y + delta / o, vo.z);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / h, vo.y - delta / o, vo.z);
            IPoint3d pw4 = new IPoint3d(vo.x - delta / h, vo.y, vo.z + delta / o);
            IPoint3d pw5 = new IPoint3d(vo.x - delta / h, vo.y, vo.z - delta / o);
            IPoint3d pw6 = new IPoint3d(vo.x - delta / h, vo.y, vo.z);
            IPoint3d pw7 = new IPoint3d(vo.x - 2 * delta / h, vo.y + delta / o, vo.z);
            IPoint3d pw8 = new IPoint3d(vo.x - 2 * delta / h, vo.y - delta / o, vo.z);
            IPoint3d pw9 = new IPoint3d(vo.x - 2 * delta / h, vo.y, vo.z + delta / o);
            IPoint3d pw10 = new IPoint3d(vo.x - 2 * delta / h, vo.y, vo.z - delta / o);
            IPoint3d pw11 = new IPoint3d(vo.x - 2 * delta / h, vo.y, vo.z);

//            pw0 = this.rotate(pw0);
//            pw1 = this.rotate(pw1);
//            pw2 = this.rotate(pw2);
//            pw3 = this.rotate(pw3);
//            pw4 = this.rotate(pw4);
//            pw5 = this.rotate(pw5);
//            pw6 = this.rotate(pw6);
//            pw7 = this.rotate(pw7);
//            pw8 = this.rotate(pw8);
//            pw9 = this.rotate(pw9);
//            pw10 = this.rotate(pw10);
//            pw11 = this.rotate(pw11);
            
            Point p0 = this.transform(pw0);
            Point p1 = this.transform(pw1);
            Point p2 = this.transform(pw2);
            Point p3 = this.transform(pw3);
            Point p4 = this.transform(pw4);
            Point p5 = this.transform(pw5);
            Point p6 = this.transform(pw6);
            Point p7 = this.transform(pw7);
            Point p8 = this.transform(pw8);
            Point p9 = this.transform(pw9);
            Point p10 = this.transform(pw10);
            Point p11 = this.transform(pw11);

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
            Color green = new Color(loadColor.getRed() / 255f, loadColor.getGreen() / 255f, loadColor.getBlue() / 255f, 0.4f);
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

    public static class MY extends NodalLoadDraw{

        public MY(IPoint3d vo, IView view, Object represents){
            this.vo = vo;
            this.setView(view);
            this.rotationMatrix = new IMatrix(3,3);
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
            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = this.getView().getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
            double delta = n * aux2.distance(aux);

            IPoint3d pw0 = new IPoint3d(vo.x, vo.y - delta*scale*l, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x + delta / o, vo.y - delta / h, vo.z);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / o, vo.y - delta / h, vo.z);
            IPoint3d pw4 = new IPoint3d(vo.x, vo.y - delta / h, vo.z + delta / o);
            IPoint3d pw5 = new IPoint3d(vo.x, vo.y - delta / h, vo.z - delta / o);
            IPoint3d pw6 = new IPoint3d(vo.x, vo.y - delta / h, vo.z);
            IPoint3d pw7 = new IPoint3d(vo.x + delta / o, vo.y - 2 * delta / h, vo.z);
            IPoint3d pw8 = new IPoint3d(vo.x - delta / o, vo.y - 2 * delta / h, vo.z);
            IPoint3d pw9 = new IPoint3d(vo.x, vo.y - 2 * delta / h, vo.z + delta / o);
            IPoint3d pw10 = new IPoint3d(vo.x, vo.y - 2 * delta / h, vo.z - delta / o);
            IPoint3d pw11 = new IPoint3d(vo.x, vo.y - 2 * delta / h, vo.z);

//            pw0 = this.rotate(pw0);
//            pw1 = this.rotate(pw1);
//            pw2 = this.rotate(pw2);
//            pw3 = this.rotate(pw3);
//            pw4 = this.rotate(pw4);
//            pw5 = this.rotate(pw5);
//            pw6 = this.rotate(pw6);
//            pw7 = this.rotate(pw7);
//            pw8 = this.rotate(pw8);
//            pw9 = this.rotate(pw9);
//            pw10 = this.rotate(pw10);
//            pw11 = this.rotate(pw11);
            
            Point p0 = this.transform(pw0);
            Point p1 = this.transform(pw1);
            Point p2 = this.transform(pw2);
            Point p3 = this.transform(pw3);
            Point p4 = this.transform(pw4);
            Point p5 = this.transform(pw5);
            Point p6 = this.transform(pw6);
            Point p7 = this.transform(pw7);
            Point p8 = this.transform(pw8);
            Point p9 = this.transform(pw9);
            Point p10 = this.transform(pw10);
            Point p11 = this.transform(pw11);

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
            Color green = new Color(loadColor.getRed() / 255f, loadColor.getGreen() / 255f, loadColor.getBlue() / 255f, 0.4f);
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

    public static class MZ extends NodalLoadDraw{

        public MZ(IPoint3d vo, IView view, Object represents){
            this.vo = vo;
            this.setView(view);
            this.rotationMatrix = new IMatrix(3,3);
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
            // compute the delta value
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = this.getView().getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
            double delta = n * aux2.distance(aux);

            IPoint3d pw0 = new IPoint3d(vo.x, vo.y, vo.z - delta*scale*l);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x + delta / o, vo.y, vo.z - delta / h);
            IPoint3d pw3 = new IPoint3d(vo.x - delta / o, vo.y, vo.z - delta / h);
            IPoint3d pw4 = new IPoint3d(vo.x, vo.y + delta / o, vo.z - delta / h);
            IPoint3d pw5 = new IPoint3d(vo.x, vo.y - delta / o, vo.z - delta / h);
            IPoint3d pw6 = new IPoint3d(vo.x, vo.y, vo.z - delta / h);
            IPoint3d pw7 = new IPoint3d(vo.x + delta / o, vo.y, vo.z - 2 * delta / h);
            IPoint3d pw8 = new IPoint3d(vo.x - delta / o, vo.y, vo.z - 2 * delta / h);
            IPoint3d pw9 = new IPoint3d(vo.x, vo.y + delta / o, vo.z - 2 * delta / h);
            IPoint3d pw10 = new IPoint3d(vo.x, vo.y - delta / o, vo.z - 2 * delta / h);
            IPoint3d pw11 = new IPoint3d(vo.x, vo.y, vo.z - 2 * delta / h);

//            pw0 = this.rotate(pw0);
//            pw1 = this.rotate(pw1);
//            pw2 = this.rotate(pw2);
//            pw3 = this.rotate(pw3);
//            pw4 = this.rotate(pw4);
//            pw5 = this.rotate(pw5);
//            pw6 = this.rotate(pw6);
//            pw7 = this.rotate(pw7);
//            pw8 = this.rotate(pw8);
//            pw9 = this.rotate(pw9);
//            pw10 = this.rotate(pw10);
//            pw11 = this.rotate(pw11);
            
            Point p0 = this.transform(pw0);
            Point p1 = this.transform(pw1);
            Point p2 = this.transform(pw2);
            Point p3 = this.transform(pw3);
            Point p4 = this.transform(pw4);
            Point p5 = this.transform(pw5);
            Point p6 = this.transform(pw6);
            Point p7 = this.transform(pw7);
            Point p8 = this.transform(pw8);
            Point p9 = this.transform(pw9);
            Point p10 = this.transform(pw10);
            Point p11 = this.transform(pw11);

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
            Color green = new Color(loadColor.getRed() / 255f, loadColor.getGreen() / 255f, loadColor.getBlue() / 255f, 0.4f);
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

    public Color getLoadColor(){
        return loadColor;
    }

    public void setLoadColor(Color loadColor){
        this.loadColor = loadColor;
    }

    // drawing the label
    protected void drawLabel(Graphics g2, Point p){
        if(this.isLabelOn()){
            int x = p.x;
            int y = p.y;
            int width = this.getSize().width / 2;
            int height = this.getSize().height / 2;

            g2.setColor(this.getLabelColor());
            g2.setFont(new Font(this.getLabelFont(), this.getLabelStyle(), this.getLabelSize()));
            FontMetrics metrics = g2.getFontMetrics();
            int txtWidth = metrics.stringWidth(this.getLabel());
            int txtHeight = metrics.getHeight();
            switch(this.getLabelPlace()){
                case 1: {
                    g2.drawString(this.getLabel(), x + txtWidth / 2, y - 3 * height);
                    break;
                }
                case 2: {
                    g2.drawString(this.getLabel(), x - txtWidth / 2, y + height + txtHeight);
                    break;
                }
                case 3: {
                    g2.drawString(this.getLabel(), x + width, y);
                    break;
                }
                case 4: {
                    g2.drawString(this.getLabel(), x - width - txtWidth, y);
                    break;
                }
            }
        }
    }

    public double getScale() {
        return scale;
    }

    public void setScale(double scale) {
        this.scale = scale;
    }

    protected IPoint3d rotate(IPoint3d p){
	//double[] aux = {p.x, p.y, p.z};
	IMatrix v = new IMatrix(1,3);
	v.setElement(0,0,p.x);
	v.setElement(0,1,p.y);
	v.setElement(0,2,p.z);
	//this.rotationMatrix.transpose();
	
	//this.rotationMatrix.mul(v);
	
	v.mul(this.rotationMatrix);
	//IVector res = v;
	p = new IPoint3d(v.getElement(0,0),v.getElement(0,1),v.getElement(0,2));
	return p;
    }
    
    protected IVector rotateVector(IVector v){
	//double[] aux = {p.x, p.y, p.z};
	//IMatrix v = new IMatrix(1,3);
	//v.setElement(0,0,p.x);
	//v.setElement(0,1,p.y);
	//v.setElement(0,2,p.z);
	//this.rotationMatrix.transpose();
	
	//this.rotationMatrix.mul(v);
	
	v.mul(this.rotationMatrix,v);
	//IVector res = v;
	//p = new IPoint3d(v.getElement(0,0),v.getElement(0,1),v.getElement(0,2));
	return v;
    }
    
    public IMatrix getRotationMatrix() {
        return rotationMatrix;
    }

    public void setRotationMatrix(IMatrix rotationMatrix) {
        this.rotationMatrix = rotationMatrix;
    }


}// end of the NodalLoadDraw class
