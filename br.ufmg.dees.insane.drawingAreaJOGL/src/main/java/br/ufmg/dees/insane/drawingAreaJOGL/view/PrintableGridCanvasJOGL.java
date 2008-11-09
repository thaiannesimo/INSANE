/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
 */

package br.ufmg.dees.insane.drawingAreaJOGL.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;

import javax.media.opengl.GLAutoDrawable;
import javax.media.opengl.GLCapabilities;
import javax.media.opengl.GLEventListener;
import javax.media.opengl.GLJPanel;

/**
 * @author Samuel Penna, Roque Pitangueira.
 * @since October 2008.
 */
public abstract class PrintableGridCanvasJOGL extends GLJPanel implements Printable, MouseListener, MouseMotionListener, GLEventListener {

	private static final long serialVersionUID = 1L;

	private TransformJOGL transform = new TransformJOGL();
	private Point viewPoint = new Point();
	private boolean isGridOn = false;
	private Color gridColor = Color.black;
	private double gridIncX = 1;
	private double gridIncY = 1;
	private double gridIncZ = 1;
	private boolean isSnapOn = true;
	private double[] zoom = new double[32];
	private boolean firstZoom = true;
	private boolean drawRect = false;
	private IViewJOGL view;

	/**
	 * The constructor of this class.
	 * @param caps the jogl capabilities.
	 * @param view the view.
	 */
	public PrintableGridCanvasJOGL(GLCapabilities caps, IViewJOGL view) {
		//super(caps);
		this.view = view;
		this.addMouseListener(this);
		this.addMouseMotionListener(this);
		this.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
		setupJOGL();
	}

	/**
	 * Set up the jogl configurations.
	 */
	private void setupJOGL() {
		this.addGLEventListener(this);
		this.addMouseListener(this);
		this.addMouseMotionListener(this);
	}

	/**
	 * This method will be executed on any trasform change, it must be implemented by inherited
	 * classes in order to adjust its drawing to the new trasform.
	 */
	public abstract void recompose();

	/**
	 * @param rec the area of canvas.
	 */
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

	/**
	 * @return the current zoom.
	 */
	public Rectangle2D getCurrentZoom() {
		return transform.getLimits();
	}

	/**
	 * The last zoom.
	 */
	public void lastZoom() {
		for (int i = 0; i < 28; i++) {
			zoom[i] = zoom[i + 4];
		}
		Rectangle2D rec = new Rectangle2D.Double(zoom[0], zoom[1], zoom[2], zoom[3]);
		transform.setLimits(rec);
		this.recompose();
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		transform.setView(this.getBounds());
		this.view.getControllerJOGL().display(dr);
	}

	/** {@inheritDoc} */
	public int print(Graphics arg0, PageFormat arg1, int arg2) throws PrinterException {
		// TODO Auto-generated method stub
		return 0;
	}

	/**
	 * @return  Returns the current mouse position in device coordinates.
	 */
	public Point getViewPoint() {
		return viewPoint;
	}

	/**
	 * Snaps point to Grid.
	 * @param po the view point.
	 * @return the point.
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

	/**
	 * Return the TransformJOGL.
	 * @return the transform the TransformJOGL.
	 */
	public TransformJOGL getTransform() {
		return transform;
	}

	/**
	 * Set the TransformJOGL to transform.
	 * @param transform the transform to set
	 */
	public void setTransform(TransformJOGL transform) {
		this.transform = transform;
	}

	/**
	 * Return the boolean.
	 * @return the isGridOn the boolean.
	 */
	public boolean isGridOn() {
		return isGridOn;
	}

	/**
	 * Set the boolean to isGridOn.
	 * @param isGridOn the isGridOn to set
	 */
	public void setGridOn(boolean isGridOn) {
		this.isGridOn = isGridOn;
	}

	/**
	 * Return the Color.
	 * @return the gridColor the Color.
	 */
	public Color getGridColor() {
		return gridColor;
	}

	/**
	 * Set the Color to gridColor.
	 * @param gridColor the gridColor to set
	 */
	public void setGridColor(Color gridColor) {
		this.gridColor = gridColor;
	}

	/**
	 * Return the double.
	 * @return the gridIncX the double.
	 */
	public double getGridIncX() {
		return gridIncX;
	}

	/**
	 * Set the double to gridIncX.
	 * @param gridIncX the gridIncX to set
	 */
	public void setGridIncX(double gridIncX) {
		this.gridIncX = gridIncX;
	}

	/**
	 * Return the double.
	 * @return the gridIncY the double.
	 */
	public double getGridIncY() {
		return gridIncY;
	}

	/**
	 * Set the double to gridIncY.
	 * @param gridIncY the gridIncY to set
	 */
	public void setGridIncY(double gridIncY) {
		this.gridIncY = gridIncY;
	}

	/**
	 * Return the double.
	 * @return the gridIncZ the double.
	 */
	public double getGridIncZ() {
		return gridIncZ;
	}

	/**
	 * Set the double to gridIncZ.
	 * @param gridIncZ the gridIncZ to set
	 */
	public void setGridIncZ(double gridIncZ) {
		this.gridIncZ = gridIncZ;
	}

	/**
	 * Return the boolean.
	 * @return the isSnapOn the boolean.
	 */
	public boolean isSnapOn() {
		return isSnapOn;
	}

	/**
	 * Set the boolean to isSnapOn.
	 * @param isSnapOn the isSnapOn to set
	 */
	public void setSnapOn(boolean isSnapOn) {
		this.isSnapOn = isSnapOn;
	}

	/**
	 * Return the double[].
	 * @return the zoom the double[].
	 */
	public double[] getZoom() {
		return zoom;
	}

	/**
	 * Set the double[] to zoom.
	 * @param zoom the zoom to set
	 */
	public void setZoom(double[] zoom) {
		this.zoom = zoom;
	}

	/**
	 * Return the boolean.
	 * @return the firstZoom the boolean.
	 */
	public boolean isFirstZoom() {
		return firstZoom;
	}

	/**
	 * Set the boolean to firstZoom.
	 * @param firstZoom the firstZoom to set
	 */
	public void setFirstZoom(boolean firstZoom) {
		this.firstZoom = firstZoom;
	}

	/**
	 * Return the boolean.
	 * @return the drawRect the boolean.
	 */
	public boolean isDrawRect() {
		return drawRect;
	}

	/**
	 * Set the boolean to drawRect.
	 * @param drawRect the drawRect to set
	 */
	public void setDrawRect(boolean drawRect) {
		this.drawRect = drawRect;
	}

	/**
	 * Return the IViewJOGL.
	 * @return the view the IViewJOGL.
	 */
	public IViewJOGL getView() {
		return view;
	}

	/**
	 * Set the IViewJOGL to view.
	 * @param view the view to set
	 */
	public void setView(IViewJOGL view) {
		this.view = view;
	}

	/**
	 * Set the Point to viewPoint.
	 * @param viewPoint the viewPoint to set
	 */
	public void setViewPoint(Point viewPoint) {
		this.viewPoint = viewPoint;
	}

}
