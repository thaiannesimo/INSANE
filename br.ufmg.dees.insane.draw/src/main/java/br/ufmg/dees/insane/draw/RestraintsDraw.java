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

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Flavio Fonseca, Roque Pitangueira & Penna, Samuel
 * @since April 2004
 */
public abstract class RestraintsDraw extends Draw{

// *******************************************************************************
    public static class DX extends RestraintsDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public DX(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public DX(Point loc){
            this(loc, null);
        }

        public DX(Point loc, Object represents){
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

            // computing delta value;
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = aux2.distance(aux);

            // computing the points of this draw
            IPoint3d pw0 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x - delta, vo.y - delta / 2, vo.z + delta / 2);
            IPoint3d pw2 = new IPoint3d(vo.x - delta, vo.y + delta / 2, vo.z + delta / 2);
            IPoint3d pw3 = new IPoint3d(vo.x - delta, vo.y + delta / 2, vo.z - delta / 2);
            IPoint3d pw4 = new IPoint3d(vo.x - delta, vo.y - delta / 2, vo.z - delta / 2);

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

            // starting draw the restraints
            int[] x1 = {p0.x, p1.x, p2.x};
            int[] y1 = {p0.y, p1.y, p2.y};
            int[] x2 = {p0.x, p2.x, p3.x};
            int[] y2 = {p0.y, p2.y, p3.y};
            int[] x3 = {p0.x, p3.x, p4.x};
            int[] y3 = {p0.y, p3.y, p4.y};
            int[] x4 = {p0.x, p1.x, p4.x};
            int[] y4 = {p0.y, p1.y, p4.y};
            int[] x5 = {p1.x, p2.x, p3.x, p4.x};
            int[] y5 = {p1.y, p2.y, p3.y, p4.y};
            Shape s1 = new Polygon(x1, y1, 3);
            Shape s2 = new Polygon(x2, y2, 3);
            Shape s3 = new Polygon(x3, y3, 3);
            Shape s4 = new Polygon(x4, y4, 3);
            Shape s5 = new Polygon(x5, y5, 4);

            Color temp = g2.getColor();
            Color blue = new Color(0.0f, 0.0f, 1.0f, 0.3f);
            g2.setColor(blue);
            g2.fill(s1);
            g2.fill(s2);
            g2.fill(s3);
            g2.fill(s4);
            g2.fill(s5);
            blue = new Color(0.0f, 0.0f, 1.0f);
            g2.setColor(blue);
            g2.draw(s1);
            g2.draw(s2);
            g2.draw(s3);
            g2.draw(s4);
            g2.draw(s5);
            g2.setColor(temp);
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

// *******************************************************************************

    public static class DY extends RestraintsDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public DY(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public DY(Point loc){
            this(loc, null);
        }

        public DY(Point loc, Object represents){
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

            // computing delta value;
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = aux2.distance(aux);

            // computing the points of this draw
            IPoint3d pw0 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x - delta / 2, vo.y - delta, vo.z + delta / 2);
            IPoint3d pw2 = new IPoint3d(vo.x + delta / 2, vo.y - delta, vo.z + delta / 2);
            IPoint3d pw3 = new IPoint3d(vo.x + delta / 2, vo.y - delta, vo.z - delta / 2);
            IPoint3d pw4 = new IPoint3d(vo.x - delta / 2, vo.y - delta, vo.z - delta / 2);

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

            // starting draw the restraint
            int[] x1 = {p0.x, p1.x, p2.x};
            int[] y1 = {p0.y, p1.y, p2.y};
            int[] x2 = {p0.x, p2.x, p3.x};
            int[] y2 = {p0.y, p2.y, p3.y};
            int[] x3 = {p0.x, p3.x, p4.x};
            int[] y3 = {p0.y, p3.y, p4.y};
            int[] x4 = {p0.x, p1.x, p4.x};
            int[] y4 = {p0.y, p1.y, p4.y};
            int[] x5 = {p1.x, p2.x, p3.x, p4.x};
            int[] y5 = {p1.y, p2.y, p3.y, p4.y};
            Shape s1 = new Polygon(x1, y1, 3);
            Shape s2 = new Polygon(x2, y2, 3);
            Shape s3 = new Polygon(x3, y3, 3);
            Shape s4 = new Polygon(x4, y4, 3);
            Shape s5 = new Polygon(x5, y5, 4);

            Color temp = g2.getColor();
            Color red = new Color(1.0f, 0.0f, 0.0f, 0.3f);
            g2.setColor(red);
            g2.fill(s1);
            g2.fill(s2);
            g2.fill(s3);
            g2.fill(s4);
            g2.fill(s5);
            red = new Color(1.0f, 0.0f, 0.0f);
            g2.setColor(red);
            g2.draw(s1);
            g2.draw(s2);
            g2.draw(s3);
            g2.draw(s4);
            g2.draw(s5);
            g2.setColor(temp);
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

// *****************************************************************************
    public static class DZ extends RestraintsDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public DZ(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public DZ(Point loc){
            this(loc, null);
        }

        public DZ(Point loc, Object represents){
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

            // computing delta value;
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = aux2.distance(aux);

            // computing the points of this draw
            IPoint3d pw0 = new IPoint3d(vo.x, vo.y, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x - delta / 2, vo.y - delta / 2, vo.z - delta);
            IPoint3d pw2 = new IPoint3d(vo.x + delta / 2, vo.y - delta / 2, vo.z - delta);
            IPoint3d pw3 = new IPoint3d(vo.x + delta / 2, vo.y + delta / 2, vo.z - delta);
            IPoint3d pw4 = new IPoint3d(vo.x - delta / 2, vo.y + delta / 2, vo.z - delta);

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

            // starting draw the restraint
            int[] x1 = {p0.x, p1.x, p2.x};
            int[] y1 = {p0.y, p1.y, p2.y};
            int[] x2 = {p0.x, p2.x, p3.x};
            int[] y2 = {p0.y, p2.y, p3.y};
            int[] x3 = {p0.x, p3.x, p4.x};
            int[] y3 = {p0.y, p3.y, p4.y};
            int[] x4 = {p0.x, p1.x, p4.x};
            int[] y4 = {p0.y, p1.y, p4.y};
            int[] x5 = {p1.x, p2.x, p3.x, p4.x};
            int[] y5 = {p1.y, p2.y, p3.y, p4.y};
            Shape s1 = new Polygon(x1, y1, 3);
            Shape s2 = new Polygon(x2, y2, 3);
            Shape s3 = new Polygon(x3, y3, 3);
            Shape s4 = new Polygon(x4, y4, 3);
            Shape s5 = new Polygon(x5, y5, 4);

            Color temp = g2.getColor();
            Color green = new Color(0.0f, 1.0f, 0.0f, 0.3f);
            // Color green = new Color(0.6f,0.0f,0.6f,0.3f);
            g2.setColor(green);
            g2.fill(s1);
            g2.fill(s2);
            g2.fill(s3);
            g2.fill(s4);
            g2.fill(s5);
            green = new Color(0.0f, 1.0f, 0.0f);
            g2.setColor(green);
            g2.draw(s1);
            g2.draw(s2);
            g2.draw(s3);
            g2.draw(s4);
            g2.draw(s5);
            g2.setColor(temp);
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

// *****************************************************************************

    public static class RX extends RestraintsDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public RX(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public RX(Point loc){
            this(loc, null);
        }

        public RX(Point loc, Object represents){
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

            // computing delta value;
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = aux2.distance(aux);

            // computing the points of this draw
            IPoint3d pw0 = new IPoint3d(vo.x, vo.y - delta / 2, vo.z + delta / 2);
            IPoint3d pw1 = new IPoint3d(vo.x, vo.y + delta / 2, vo.z + delta / 2);
            IPoint3d pw2 = new IPoint3d(vo.x, vo.y + delta / 2, vo.z - delta / 2);
            IPoint3d pw3 = new IPoint3d(vo.x, vo.y - delta / 2, vo.z - delta / 2);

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

            // starting draw the restraint
            int[] xd = {p0.x, p1.x, p2.x, p3.x};
            int[] yd = {p0.y, p1.y, p2.y, p3.y};

            Shape s = new Polygon(xd, yd, 4);

            Color temp = g2.getColor();
            Color blue = new Color(0.0f, 0.0f, 1.0f, 0.3f);
            g2.setColor(blue);
            g2.fill(s);
            blue = new Color(0.0f, 0.0f, 1.0f);
            g2.setColor(blue);
            g2.draw(s);
            g2.setColor(temp);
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
// *****************************************************************************

    public static class RY extends RestraintsDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public RY(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public RY(Point loc){
            this(loc, null);
        }

        public RY(Point loc, Object represents){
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

            // computing delta value;
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = aux2.distance(aux);

            // computing the points of this draw
            IPoint3d pw0 = new IPoint3d(vo.x + delta / 2, vo.y, vo.z + delta / 2);
            IPoint3d pw1 = new IPoint3d(vo.x - delta / 2, vo.y, vo.z + delta / 2);
            IPoint3d pw2 = new IPoint3d(vo.x - delta / 2, vo.y, vo.z - delta / 2);
            IPoint3d pw3 = new IPoint3d(vo.x + delta / 2, vo.y, vo.z - delta / 2);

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

            // starting draw the restraint
            int[] xd = {p0.x, p1.x, p2.x, p3.x};
            int[] yd = {p0.y, p1.y, p2.y, p3.y};

            Shape s = new Polygon(xd, yd, 4);

            Color temp = g2.getColor();
            Color red = new Color(0.8f, 0.0f, 0.0f, 0.3f);
            g2.setColor(red);
            g2.fill(s);
            red = new Color(0.8f, 0.0f, 0.0f);
            g2.setColor(red);
            g2.draw(s);

            g2.setColor(temp);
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
// *****************************************************************************

    public static class RZ extends RestraintsDraw{

        IView view;
        GeometricTransformation geoTransform;
        IPoint3d vo;

        public RZ(IPoint3d vo, IView view, GeometricTransformation geoTransform){
            this.vo = vo;
            this.view = view;
            this.geoTransform = geoTransform;
        }

        public RZ(Point loc){
            this(loc, null);
        }

        public RZ(Point loc, Object represents){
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

            // computing delta value;
            IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
            Point auxView = view.getDrawingArea().getViewPoint(aux.x, aux.y);
            Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
            IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
            double delta = aux2.distance(aux);

            IPoint3d pw0 = new IPoint3d(vo.x + delta / 2, vo.y + delta / 2, vo.z);
            IPoint3d pw1 = new IPoint3d(vo.x - delta / 2, vo.y + delta / 2, vo.z);
            IPoint3d pw2 = new IPoint3d(vo.x - delta / 2, vo.y - delta / 2, vo.z);
            IPoint3d pw3 = new IPoint3d(vo.x + delta / 2, vo.y - delta / 2, vo.z);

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

            // starting draw the restraint
            int[] xd = {p0.x, p1.x, p2.x, p3.x};
            int[] yd = {p0.y, p1.y, p2.y, p3.y};

            Shape s = new Polygon(xd, yd, 4);

            Color temp = g2.getColor();
            Color green = new Color(0.0f, 0.8f, 0.0f, 0.3f);
            g2.setColor(green);
            g2.fill(s);
            green = new Color(0.0f, 0.8f, 0.0f);
            g2.setColor(green);
            g2.draw(s);

            g2.setColor(temp);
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

// *****************************************************************************
}
