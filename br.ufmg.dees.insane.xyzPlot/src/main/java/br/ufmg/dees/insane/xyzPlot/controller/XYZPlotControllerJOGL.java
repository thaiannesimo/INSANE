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
package br.ufmg.dees.insane.xyzPlot.controller;

import java.awt.Color;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.draw.MarkDraw;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.plotModel.PlotModel;
import br.ufmg.dees.insane.xyzPlot.view.ColorSelection;

/**
 * The geometric controller for this application.
 * @author Samuel Penna, Roque Pitangueira, Flavio Fonseca
 * @since April 2005, last modified October 2007
 */
public class XYZPlotControllerJOGL extends ControllerJOGL {

	private PlotModel xyzPlotModel;
	private IViewJOGL view;

	private GLUT glut = new GLUT();

	// World max and min coords ;
	private double xMin = -100.0;
	private double xMax = 100.0;
	private double yMin = -100.0;
	private double yMax = 100.0;
	private double zMin = -100.0;
	private double zMax = 100.0;
	// World max and min coords ;
	private double xLimMin = -100.0;
	private double xLimMax = 100.0;
	private double yLimMin = -100.0;
	private double yLimMax = 100.0;
	private double zLimMin = -100.0;
	private double zLimMax = 100.0;

	private double scaleX = 1.0;
	private double scaleY = 1.0;

	/**
	 * The constructor of this class.
	 * @param view view.
	 */
	public XYZPlotControllerJOGL(IViewJOGL view) {
		this.view = view;
	}

	/**
	 * Creates all drawings necessary to display the model.
	 */
	public synchronized void compose() {

	}

	/**
	 * Draw the composed model - The draws list.
	 * @param dr The JOGL Graphics.
	 */
	public synchronized void display(GLAutoDrawable dr) {
		GL2 gl = dr.getGL().getGL2();
			
		gl.glNewList(1, GL2.GL_COMPILE); 
		drawBackground(dr);
		drawSecondaryGrid(dr);
		drawPrimaryGrid(dr);
		drawSequences(dr);
		drawPoints(dr);
		drawMainMarks(dr);
		drawSeondaryMarks(dr);
		drawData(dr);
		gl.glEndList();
			
		gl.glCallList(1);
	}

	@Override
	public Rectangle2D.Double findMinMax() {
		PlotModel model = xyzPlotModel;
		double xmn = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getX();
		double xmx = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getX();
		double ymn = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getY();
		double ymx = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getY();
		double zmn = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getZ();
		double zmx = ((ISequence) model.getSequencesList().get(0)).getPoint(0).getZ();

		ArrayList<ISequence> sequences = model.getSequencesList();
		for (int i = 0; i < sequences.size(); i++) {
			ISequence seq = sequences.get(i);
			List<IPoint3d> points = seq.getPointsList();
			for (int j = 0; j < points.size(); j++) {
				IPoint3d p = points.get(j);
				if (p.getX() >= xmx) {
					xmx = p.getX();
				}
				if (p.getY() >= ymx) {
					ymx = p.getY();
				}
				if (p.getZ() >= zmx) {
					zmx = p.getZ();
				}
				if (p.getX() <= xmn) {
					xmn = p.getX();
				}
				if (p.getY() <= ymn) {
					ymn = p.getY();
				}
				if (p.getZ() <= zmn) {
					zmn = p.getZ();
				}
			}
		}

		this.xMin = xmn;
		this.xMax = xmx;
		this.yMin = ymn;
		this.yMax = ymx;
		this.zMin = zmn;
		this.zMax = zmx;

		double dx = Math.abs(xmx - xmn) / 8.0;
		double dy = Math.abs(ymx - ymn) / 8.0;
		double dz = Math.abs(zmx - zmn) / 8.0;

		if (dx == 0) {
			dx = 0.0001;
		}
		if (dy == 0) {
			dy = 0.0001;
		}
		if (dz == 0) {
			dz = 0.0001;
		}

		this.xLimMin = xmn - dx;
		this.xLimMax = xmx + dx;
		this.yLimMin = ymn - dy;
		this.yLimMax = ymx + dy;
		this.zLimMin = zmn - dz;
		this.zLimMax = zmx + dz;

		IPoint3d pMin = toView(new IPoint3d(this.xLimMin, this.yLimMin, this.zLimMin));
		IPoint3d pMax = toView(new IPoint3d(this.xLimMax, this.yLimMax, this.zLimMax));

		double[] limits = new double[6];
		limits[0] = pMin.getX();
		limits[1] = pMax.getX();
		limits[2] = pMin.getY();
		limits[3] = pMax.getY();
		limits[4] = -1.0;
		limits[5] = 1.0;

		this.getView().getDrawingAreaJOGL().setLimits(limits);

		return new Rectangle2D.Double(limits[0], limits[2], limits[1], limits[3]);
	}

	/** to view.
	 * @param wp wp
	 * @return vp
	 */
	public IPoint3d toView(IPoint3d wp) {
		double w = (double) this.getView().getDrawingAreaJOGL().getWidth();
		double h = (double) this.getView().getDrawingAreaJOGL().getHeight();
		if (w > h) {
			scaleX = h / w;
			scaleY = 1.0;
		} else {
			scaleX = 1.0;
			scaleY = w / h;
		}
		double x = (wp.getX() - this.xLimMin) * ((1.0 - (-1.0)) / (this.xLimMax - this.xLimMin)) + this.xLimMin;
		double y = (wp.getY() - this.yLimMin) * ((1.0 - (-1.0)) / (this.yLimMax - this.yLimMin)) + this.yLimMin;
		double z = (wp.getZ() - this.zLimMin) * ((1.0 - (-1.0)) / (this.zLimMax - this.zLimMin)) + this.zLimMin;
		return new IPoint3d(x, y, z);
	}

	/**
	 * @param dr dr gl
	 */
	public void drawBackground(GLAutoDrawable dr) {
		GL2 gl = dr.getGL().getGL2();

		gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
		gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
		gl.glPolygonOffset(1f, 1f);

		IPoint3d pMin = toView(new IPoint3d(xMin, yMin, zMin));
		IPoint3d pMax = toView(new IPoint3d(xMax, yMax, zMax));

		Color color = new Color(31, 31, 31);
		
		float[] colors = new float[3];
		color.getRGBColorComponents(colors);
		gl.glBegin(GL2.GL_POLYGON);

		gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);

		gl.glVertex3d(pMin.getX(), pMin.getY(), pMin.getZ());
		gl.glVertex3d(pMax.getX(), pMin.getY(), pMin.getZ());
		gl.glVertex3d(pMax.getX(), pMax.getY(), pMin.getZ());
		gl.glVertex3d(pMin.getX(), pMax.getY(), pMin.getZ());
		gl.glEnd();

		gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);

	}

	/**
	 * @param dr gl.
	 */
	public void drawPrimaryGrid(GLAutoDrawable dr) {
		GL2 gl = dr.getGL().getGL2();

		gl.glEnable(GL2.GL_BLEND);
		gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
		gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
		gl.glLineWidth(0.1f);

		Color color = new Color(200, 200, 200);

		double xGridInc = Math.abs(xMax - xMin) / 20.0;
		double yGridInc = Math.abs(yMax - yMin) / 20.0;
		// double zGridInc = Math.abs(zMax - zMin) / 20.0;

		// Desenhando o grid X
		gl.glBegin(GL2.GL_LINES);
		float[] colors = new float[3];
		color.getRGBColorComponents(colors);
		gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);
		int cont = 0;
		for (double xmn = this.xMin; (xmn + xGridInc * cont) < this.xMax; xmn = xmn + xGridInc) {
			double xi = xmn + xGridInc * cont;
			double yi = this.yMin;
			double zi = 0.0;
			IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
			gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

			double xf = xmn + xGridInc * cont;
			double yf = this.yMax;
			double zf = 0.0;
			IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
			gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

			cont++;
		}
		// fechando gridX
		IPoint3d p1 = toView(new IPoint3d(this.xMax, this.yMin, 0.0));
		IPoint3d p2 = toView(new IPoint3d(this.xMax, this.yMax, 0.0));
		gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
		gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
		gl.glEnd();

		// Desenhando o grid Y
		gl.glBegin(GL2.GL_LINES);
		colors = new float[3];
		color.getRGBColorComponents(colors);
		gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);
		cont = 0;
		for (double ymn = this.yMin; (ymn + yGridInc * cont) < this.yMax; ymn = ymn + yGridInc) {
			double xi = this.xMin;
			double yi = ymn + yGridInc * cont;
			double zi = 0.0;
			IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
			gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

			double xf = this.xMax;
			double yf = ymn + yGridInc * cont;
			double zf = 0.0;
			IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
			gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

			cont++;
		}
		// fechando gridY
		p1 = toView(new IPoint3d(this.xMin, this.yMax, 0.0));
		p2 = toView(new IPoint3d(this.xMax, this.yMax, 0.0));
		gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
		gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
		gl.glEnd();
		gl.glDisable(GL2.GL_BLEND);

	}

	/**
	 * @param dr gl.
	 */
	public void drawSecondaryGrid(GLAutoDrawable dr) {
		GL2 gl = dr.getGL().getGL2();

		gl.glEnable(GL2.GL_BLEND);
		gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
		gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
		gl.glLineWidth(0.1f);

		Color color = new Color(175, 0, 0);

		double xGridInc = Math.abs(xMax - xMin) / 20.0;
		double yGridInc = Math.abs(yMax - yMin) / 20.0;
		// double zGridInc = Math.abs(zMax - zMin) / 20.0;

		// Desenhando o grid X
		gl.glBegin(GL2.GL_LINES);
		float[] colors = new float[3];
		color.getRGBColorComponents(colors);
		gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);
		int cont = 0;
		for (double xmn = this.xMin + xGridInc; (xmn + xGridInc * cont) < this.xMax; xmn = xmn + xGridInc) {
			double xi = xmn + xGridInc * cont;
			double yi = this.yMin;
			double zi = 0.0;
			IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
			gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

			double xf = xmn + xGridInc * cont;
			double yf = this.yMax;
			double zf = 0.0;
			IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
			gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

			cont++;
		}
		// //fechando gridX
		// IPoint3d p1 = toView(new IPoint3d(this.xMax, this.yMin,0.0));
		// IPoint3d p2 = toView(new IPoint3d(this.xMax, this.yMax,0.0));
		// gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
		// gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
		gl.glEnd();

		// Desenhando o grid Y
		gl.glBegin(GL2.GL_LINES);
		colors = new float[3];
		color.getRGBColorComponents(colors);
		gl.glColor4f(colors[0], colors[1], colors[2], 0.25f);
		cont = 0;
		for (double ymn = this.yMin + yGridInc; (ymn + yGridInc * cont) < this.yMax; ymn = ymn + yGridInc) {
			double xi = this.xMin;
			double yi = ymn + yGridInc * cont;
			double zi = 0.0;
			IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
			gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

			double xf = this.xMax;
			double yf = ymn + yGridInc * cont;
			double zf = 0.0;
			IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
			gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

			cont++;
		}
		// //fechando gridY
		// p1 = toView(new IPoint3d(this.xMin, this.yMax,0.0));
		// p2 = toView(new IPoint3d(this.xMax, this.yMax,0.0));
		// gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
		// gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
		gl.glEnd();
		gl.glDisable(GL2.GL_BLEND);

	}

	/**
	 * @param dr gl.
	 */
	public void drawMainMarks(GLAutoDrawable dr) {
		GL2 gl = dr.getGL().getGL2();

		gl.glEnable(GL2.GL_BLEND);
		gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
		gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
		gl.glLineWidth(1.0f);

		Color color = new Color(30, 30, 30);
		color = Color.lightGray;
		
		double xGridInc = Math.abs(xMax - xMin) / 20.0;
		double yGridInc = Math.abs(yMax - yMin) / 20.0;
		// double zGridInc = Math.abs(zMax - zMin) / 20.0;

		double dx = Math.abs(xMax - xMin) / 200.0;
		double dy = Math.abs(yMax - yMin) / 200.0;
		// double dz = Math.abs(zMax - zMin) / 200.0;

		// Desenhando o grid X
		gl.glBegin(GL2.GL_LINES);
		float[] colors = new float[3];
		color.getRGBColorComponents(colors);
		gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
		int cont = 1;
		for (double xmn = this.xMin + xGridInc; (xmn + xGridInc * cont) < this.xMax; xmn = xmn + xGridInc) {
			double xi = xmn + xGridInc * cont;
			double yi = this.yMin - dy;
			double zi = 0.0;
			IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
			gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

			double xf = xmn + xGridInc * cont;
			double yf = this.yMin + dy;
			double zf = 0.0;
			IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
			gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());
			cont++;
		}
		// fechando gridX
		IPoint3d p1 = toView(new IPoint3d(this.xMax, this.yMin - dy, 0.0));
		IPoint3d p2 = toView(new IPoint3d(this.xMax, this.yMin + dy, 0.0));
		gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
		gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
		gl.glEnd();

		// Desenhando o grid Y
		gl.glBegin(GL2.GL_LINES);
		colors = new float[3];
		(Color.lightGray).getRGBColorComponents(colors);
		gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
		cont = 1;
		for (double ymn = this.yMin + yGridInc; (ymn + yGridInc * cont) < this.yMax; ymn = ymn + yGridInc) {
			double xi = this.xMin - dx;
			double yi = ymn + yGridInc * cont;
			double zi = 0.0;
			IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
			gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

			double xf = this.xMin + dx;
			double yf = ymn + yGridInc * cont;
			double zf = 0.0;
			IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
			gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());
			cont++;
		}
		// fechando gridY
		p1 = toView(new IPoint3d(this.xMin - dx, this.yMax, 0.0));
		p2 = toView(new IPoint3d(this.xMin + dx, this.yMax, 0.0));
		gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
		gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
		gl.glEnd();
		gl.glDisable(GL2.GL_BLEND);

	}

	/**
	 * @param dr gl.
	 */
	public void drawSeondaryMarks(GLAutoDrawable dr) {
		GL2 gl = dr.getGL().getGL2();

		gl.glEnable(GL2.GL_BLEND);
		gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);
		gl.glHint(GL2.GL_LINE_SMOOTH_HINT, GL2.GL_DONT_CARE);
		gl.glLineWidth(0.1f);

		Color color = new Color(205, 0, 0);
		color = Color.lightGray;
		
		double xGridInc = Math.abs(xMax - xMin) / 20.0;
		double yGridInc = Math.abs(yMax - yMin) / 20.0;
		// double zGridInc = Math.abs(zMax - zMin) / 20.0;

		double dx = Math.abs(xMax - xMin) / 150.0;
		double dy = Math.abs(yMax - yMin) / 150.0;
		// double dz = Math.abs(zMax - zMin) / 150.0;

		// Desenhando o grid X
		gl.glBegin(GL2.GL_LINES);
		float[] colors = new float[3];
		color.getRGBColorComponents(colors);
		gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
		int cont = 0;
		for (double xmn = this.xMin + xGridInc; (xmn + xGridInc * cont) < this.xMax; xmn = xmn + xGridInc) {
			double xi = xmn + xGridInc * cont;
			double yi = this.yMin;
			double zi = 0.0;
			IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
			gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

			double xf = xmn + xGridInc * cont;
			double yf = this.yMin + dy;
			double zf = 0.0;
			IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
			gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

			cont++;
		}
		gl.glEnd();

		// Desenhando o grid Y
		
		gl.glBegin(GL2.GL_LINES);
		colors = new float[3];
		color.getRGBColorComponents(colors);
		gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
		cont = 0;
		for (double ymn = this.yMin + yGridInc; (ymn + yGridInc * cont) < this.yMax; ymn = ymn + yGridInc) {
			double xi = this.xMin;
			double yi = ymn + yGridInc * cont;
			double zi = 0.0;
			IPoint3d pi = toView(new IPoint3d(xi, yi, zi));
			gl.glVertex3d(pi.getX(), pi.getY(), pi.getZ());

			double xf = this.xMin + dx;
			double yf = ymn + yGridInc * cont;
			double zf = 0.0;
			IPoint3d pf = toView(new IPoint3d(xf, yf, zf));
			gl.glVertex3d(pf.getX(), pf.getY(), pf.getZ());

			cont++;
		}
		gl.glEnd();
		gl.glDisable(GL2.GL_BLEND);

	}

	/**
	 * @param dr gl.
	 */
	public void drawSequences(GLAutoDrawable dr) {
		PlotModel model = xyzPlotModel;
		GL2 gl = dr.getGL().getGL2();
		int cont = 0;
		gl.glLineWidth(1.5f);
		for (int i = 0; i < model.getSequencesList().size(); i++) {
			ISequence seq = model.getSequencesList().get(i);

			gl.glBegin(GL2.GL_LINES);
			float[] colors = new float[3];

			if (cont > ColorSelection.colorList().length) {
				cont = 0;
			}
			(ColorSelection.colorList()[cont]).getRGBColorComponents(colors);
			gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
			List<IPoint3d> points = seq.getPointsList();
			for (int j = 0; j < points.size() - 1; j++) {
				IPoint3d pi = toView(points.get(j));
				IPoint3d pf = toView(points.get(j + 1));

				double xi = pi.getX();
				double yi = pi.getY();
				double zi = pi.getZ();
				gl.glVertex3d(xi, yi, zi);

				double xf = pf.getX();
				double yf = pf.getY();
				double zf = pf.getZ();
				gl.glVertex3d(xf, yf, zf);
			}
			gl.glEnd();
			cont++;
		}
	}

	/**
	 * @param dr gl.
	 */
	public void drawPoints(GLAutoDrawable dr) {
		PlotModel model = xyzPlotModel;
		GL2 gl = dr.getGL().getGL2();
		int cont = 0;
		int mark = 0;
		gl.glLineWidth(1.5f);
		for (int i = 0; i < model.getSequencesList().size(); i++) {
			ISequence seq = model.getSequencesList().get(i);
			float[] colors = new float[3];
			if (cont > ColorSelection.colorList().length) {
				cont = 0;
			}
			if (mark > 10) {
				mark = 0;
			}
			(ColorSelection.colorList()[cont]).getRGBColorComponents(colors);
			gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
			List<IPoint3d> points = seq.getPointsList();
			for (int j = 0; j < points.size(); j++) {
				IPoint3d pi = toView(points.get(j));
				MarkDraw draw = new MarkDraw(pi, scaleX, scaleY, (byte) mark, view, pi);
				draw.setSize(5.0);
				draw.setColor(ColorSelection.colorList()[cont]);
				draw.draw(gl);
			}
			cont++;
			mark++;
		}
	}

	/**
	 * @param dr gl.
	 */
	public void drawData(GLAutoDrawable dr) {
		GL2 gl = dr.getGL().getGL2();

		
		Color color = new Color(0, 0, 0);
		color = Color.lightGray;
		float[] colors = new float[3];
		color.getRGBColorComponents(colors);
		gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
		
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);
		fmt.applyPattern("0.00000E00");
		
		double xGridInc = Math.abs(xMax - xMin) / 20.0;
		double yGridInc = Math.abs(yMax - yMin) / 20.0;
		// double zGridInc = Math.abs(zMax - zMin) / 20.0;

		double dx = Math.abs(xMax - xMin) / 200.0;
		double dy = Math.abs(yMax - yMin) / 200.0;

		int cont = 0;
		for (double xmn = this.xMin; (xmn + xGridInc * cont) < (this.xMax + dx / 2.0); xmn = xmn + xGridInc) {
			double xi = xmn + xGridInc * cont;
			double yi = this.yMin - 5.0 * dy;
			IPoint3d position = toView(new IPoint3d(xi - 3.0 * dx, yi, 0.0));

			//gl.glLoadIdentity();
			gl.glRasterPos3d(position.getX(), position.getY(), position.getZ());
			String o = fmt.format((xmn + xGridInc * cont));
			glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, o);
			cont++;
		}

		cont = 0;
		for (double ymn = this.yMin; (ymn + yGridInc * cont) < (this.yMax + dy / 2.0); ymn = ymn + yGridInc) {
			double xi = this.xMin - 12.5 * dx;
			double yi = ymn + yGridInc * cont;
			IPoint3d position = toView(new IPoint3d(xi - 2 * dx, yi - dy / 1.5, 0.0));

			gl.glRasterPos3d(position.getX(), position.getY(), position.getZ());
			String o = fmt.format((ymn + yGridInc * cont));
			glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, o);
			cont++;
		}

	}

	@Override
	public void add(Object obj) {
		// TODO Auto-generated method stub
	}

	@Override
	public Object get(Point2D po) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void init() {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean isSelected() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Point pick(Point p) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void remove(Object obj) {
		// TODO Auto-generated method stub

	}

	@Override
	public void removeAll() {
		// TODO Auto-generated method stub

	}

	@Override
	public List<ArrayList<Object>> removeSelection() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Vertex computeBarycenter() {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * @return the xyPlotModel
	 */
	public PlotModel getXyPlotModel() {
		return xyzPlotModel;
	}

	/**
	 * @param xyzPlotModel the xyPlotModel to set.
	 */
	public void setPlotModel(PlotModel xyzPlotModel) {
		this.xyzPlotModel = xyzPlotModel;
	}

	/**
	 * @return the view
	 */
	public IViewJOGL getView() {
		return view;
	}

	/**
	 * @param view the view to set
	 */
	public void setView(IViewJOGL view) {
		this.view = view;
	}

}
