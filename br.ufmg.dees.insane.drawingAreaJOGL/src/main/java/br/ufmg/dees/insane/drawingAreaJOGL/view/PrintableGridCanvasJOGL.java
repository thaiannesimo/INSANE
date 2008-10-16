/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */

package br.ufmg.dees.insane.drawingAreaJOGL.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.print.Printable;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;
import javax.media.opengl.GLCapabilities;
import javax.media.opengl.GLEventListener;
import javax.media.opengl.GLJPanel;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public abstract class PrintableGridCanvasJOGL extends GLJPanel implements
        Printable, MouseListener, MouseMotionListener, GLEventListener {

    private TransformJOGL transform = new TransformJOGL();

    private Point viewPoint = new Point();

    @SuppressWarnings("unused")
	private Point2D worldPoint = new Point2D.Double();
    @SuppressWarnings("unused")
    private Point2D lastWorldPoint = new Point2D.Double();

    protected boolean grid = false;

    private Color gridColor = Color.black;

    protected double gridIncX = 1;

    protected double gridIncY = 1;

    private boolean snap = true;

   // private boolean set = true;

    private double[] zoom = new double[32];

    private boolean firstZoom = true;

    protected boolean drawRect = false;
    protected IViewJOGL view;
    
    // *****************************************************************************

    /** The constructor method */
    public PrintableGridCanvasJOGL(GLCapabilities caps,IViewJOGL view) {
    	this.view = view;
    	this.addMouseListener(this);
        this.addMouseMotionListener(this);
        this.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
        setupJOGL();
    }
    
    private void setupJOGL(){
        this.addGLEventListener(this);
        this.addMouseListener(this);
        this.addMouseMotionListener(this);
    }

    // *****************************************************************************

    public void setPrecision(int precision) {
        transform.setPrecision(precision);
        this.recompose();
    }

    // *****************************************************************************

    public int getPrecision() {
        return transform.getPrecision();
    }

    // *****************************************************************************

    /**
     * This method will be executed on any trasform change, it must be
     * implemented by inherited classes in order to adjust its drawing to the
     * new trasform.
     */
    public abstract void recompose();

    // *****************************************************************************

    public void setZoom(Rectangle2D rec) {

        if (firstZoom) {
            zoom[0] = rec.getX();
            zoom[1] = rec.getY();
            zoom[2] = rec.getWidth();
            zoom[3] = rec.getHeight();
            for (int i = 1; i < 9; i++) {
                for (int j = 31; j > 3; j--) {
                    zoom[j] = zoom[j - 4];
                }
            }
            firstZoom = false;
        }

        for (int i = 31; i > 3; i--) {
            zoom[i] = zoom[i - 4];
        }
        zoom[0] = rec.getX();
        zoom[1] = rec.getY();
        zoom[2] = rec.getWidth();
        zoom[3] = rec.getHeight();

        transform.setLimits(rec);

        this.recompose();

    }

    // *****************************************************************************

    public Rectangle2D getCurrentZoom() {
        return transform.getLimits();
    }

    // *****************************************************************************

    public void lastZoom() {
        for (int i = 0; i < 28; i++) {
            zoom[i] = zoom[i + 4];
        }
        Rectangle2D rec = new Rectangle2D.Double(zoom[0], zoom[1], zoom[2],
                zoom[3]);
        transform.setLimits(rec);
        this.recompose();
    }

    // *****************************************************************************

    public void setGrid(boolean gd) {
        grid = gd;
        this.repaint();
    }

    // *****************************************************************************

    public boolean isGridOn() {
        return grid;
    }

    // *****************************************************************************

    public void setGridColor(Color c) {
        gridColor = c;
    }

    // *****************************************************************************

    public Color getGridColor() {
        return gridColor;
    }

    // *****************************************************************************

    public void setGridIncs(double x, double y) {
        gridIncX = x;
        gridIncY = y;
    }

    // *****************************************************************************

    public void setSnap(boolean snap) {
        this.snap = snap;
    }

    // *****************************************************************************

    public boolean isSnapOn() {
        return snap;
    }

    // *****************************************************************************

    public BufferedImage getImage() {
        return null;
    }

    // *****************************************************************************

//    public int print(Graphics g, PageFormat pf, int pageIndex) {
//
//    	this.view.getControllerJOGL().draw(g);
//    	
//    	
//        return 0;
//    }

    // *****************************************************************************
    
    public void display(GLAutoDrawable dr) {
    	 GL gl = dr.getGL();
    	 gl.glClear(GL.GL_COLOR_BUFFER_BIT);
    	 
    	 gl.glMatrixMode(GL.GL_MODELVIEW);
    	 gl.glLoadIdentity();
    	 
		 transform.setView(this.getBounds());
		 this.view.getControllerJOGL().display(dr);
	}

    // *****************************************************************************

    /**
     * Returns the current mouse position in device coordinates.
     */
    public Point getViewPoint() {
        return viewPoint;
    }

    // *****************************************************************************

//    /**
//     * Returns the device coordinates of a given user point
//     */
//    public Point getViewPoint(Point2D p) {
//        return transform.toView(p);
//    }
//
//    // *****************************************************************************
//
//    /**
//     * Returns the device coordinates of a given user point
//     */
//    public Point getViewPoint(double x, double y) {
//        Point2D.Double p = new Point2D.Double(x, y);
//        return transform.toView(p);
//    }
//
//    // *****************************************************************************
//
//    /**
//     * Returns the mouse current position in user coordinates.
//     */
//    public Point2D getWorldPoint() {
//        return worldPoint;
//    }
//
//    // *****************************************************************************
//
//    /**
//     * Returns the user coordinates of a given device point.
//     */
//    public Point2D getWorldPoint(Point p) {
//        return transform.toWorld(p);
//    }

    // *****************************************************************************

//    private void setPoints(Point p) {
//        viewPoint = p;
//        worldPoint = transform.toWorld(p);
//        if (snap) {
//            worldPoint = snap(worldPoint);
//            viewPoint = getViewPoint(worldPoint);
//            if (!worldPoint.equals(lastWorldPoint)) {
//                this.repaint();
//            }
//            lastWorldPoint = worldPoint;
//        }
//    }

    // *****************************************************************************

    /**
     * Snaps point to Grid
     */
    protected Point2D snap(Point2D po) {

        Point2D.Double p = (Point2D.Double) po;
        Point2D.Double inc = new Point2D.Double(gridIncX, gridIncY);

        double x = p.x / inc.x;
        double y = p.y / inc.y;

        x = Math.round(x);
        y = Math.round(y);

        p.x = x * inc.x;
        p.y = y * inc.y;

        return p;
    }

    // *****************************************************************************

//    /**
//     * Gets the mouse coords, transform and sets the message field on Interface
//     * (The parent) status bar according to that.
//     * 
//     * @param e
//     *            The mouse event.
//     */
//    public void mouseMoved(MouseEvent e) {
//        Point mouse = new Point(e.getX(), e.getY());
//        this.setPoints(mouse);
//    }
    
   
//*****************************************************************************

    public Rectangle getView(){
    	return this.transform.getView();
    }
    
    
//  *****************************************************************************
}
