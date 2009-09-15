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
package br.ufmg.dees.insane.ui.rich.postpJOGL.controller;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.text.NumberFormat;
import java.util.LinkedList;
import java.util.Locale;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpJOGLView;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.ScaleColorsVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.sun.opengl.util.GLUT;

/**
 * The class compose the faces.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class ScaleColorsComposer implements Composable {

	private PostpJOGLView view;
	private ScaleColorsVisualizable scaleColorsVisualizable;
	private GLUT glut = new GLUT();

	public static final String SCALE_COLORS_COMPOSER = "SCALE_COLORS_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public ScaleColorsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param model The model
	 */
	public ScaleColorsComposer(PostpJOGLView view, HalfEdgeDataStructure model) {
		this.view = view;
		this.scaleColorsVisualizable = ((PostpViewStateJOGL) ((IViewJOGL) view).getViewStateJOGL()).getScaleColorsViewState();
	}

	/** {@inheritDoc} */
	public synchronized void compose() {

	}

	/** {@inheritDoc} */
	public synchronized void draw(Graphics2D g) {

	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		gl.glDisable(GL.GL_DEPTH_TEST);
		
		// drawing the values of contour range scale
		NumberFormat f;
		f = NumberFormat.getNumberInstance(Locale.UK);
		f.setMaximumFractionDigits(((PostpViewStateJOGL) this.view.getViewStateJOGL()).getFracDigits());
		
		// getting delta value
		IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
		Point auxView = this.view.getDrawingAreaJOGL().getViewUnity(aux);
		Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
		IPoint3d aux2 = new IPoint3d(this.view.getDrawingAreaJOGL().getWorldUnity(auxView2));
		double deltaY = 35.0 * aux2.distance(aux);
		double deltaX = 1.5 * deltaY / 35.0;

		// getting delta value
		aux = new IPoint3d(this.view.getDrawingAreaJOGL().getWidth(), 0.0, 0.0);
		auxView = this.view.getDrawingAreaJOGL().getViewUnity(aux);
		auxView2 = new Point(0, 0);
		aux2 = new IPoint3d(this.view.getDrawingAreaJOGL().getWorldUnity(auxView2));
		double width = aux2.getX();

		// getting delta value
		aux = new IPoint3d(0.0, this.view.getDrawingAreaJOGL().getHeight(), 0.0);
		auxView = this.view.getDrawingAreaJOGL().getViewUnity(aux);
		auxView2 = new Point(0, 0);
		aux2 = new IPoint3d(this.view.getDrawingAreaJOGL().getWorldUnity(auxView2));
		double heigth = aux2.getY();

		double positionX = 0.99 * width;
		double positionY = -0.5 * heigth;
		double positionZ = this.view.getDrawingAreaJOGL().getLimits()[4];

		LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
		LinkedList<Double> resLimits = ((PostpJOGLController) this.view.getControllerJOGL()).getResLimits();

		gl.glPushMatrix();
		gl.glLoadIdentity();
				
		for (int i = 0; i < palette.size(); i++) {
			Color color = palette.get(i);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			gl.glColor3f(colors[0], colors[1], colors[2]);

			double lx = deltaX;
			double ly = (double) (deltaY / ((double) palette.size()));
			double oy = (ly * (double) i);

			double t1x = positionX;
			double t1y = positionY + oy;

			double t2x = positionX;
			double t2y = positionY + oy + ly;

			double t3x = positionX + lx;
			double t3y = positionY + oy + ly;

			double t4x = positionX + lx;
			double t4y = positionY + oy;

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(t1x, t1y, positionZ);
			gl.glVertex3d(t2x, t2y, positionZ);
			gl.glVertex3d(t3x, t3y, positionZ);
			gl.glVertex3d(t4x, t4y, positionZ);
			gl.glEnd();
			
						
			if (!this.view.getViewStateJOGL().getBgcolor().equals(Color.BLACK)) {
				gl.glColor3f(0.0f, 0.0f, 0.0f);
			} else {
				gl.glColor3f(1.0f, 1.0f, 1.0f);
			}
			
			gl.glBegin(GL.GL_LINES);
			gl.glVertex3d(t1x, t1y, positionZ);
			gl.glVertex3d(t3x + 0.25 * lx, t1y, positionZ);
			gl.glEnd();
			
			gl.glRasterPos3d(t3x + 0.4 * lx, t1y, positionZ);
			
			String value = "";
			if (resLimits.get(i) > 0) {
				value = "+" + f.format(resLimits.get(i));
			} else {
				value = f.format(resLimits.get(i));
			}
			
			glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, value);	
			
		}
		
		if (this.view.getViewStateJOGL().getBgcolor().equals(Color.BLACK)) {
			gl.glColor3f(1.0f, 1.0f, 1.0f);
		} else {
			gl.glColor3f(0.0f, 0.0f, 0.0f);
		}
		gl.glBegin(GL.GL_LINE_LOOP);
		gl.glVertex3d(positionX				 , positionY				, positionZ);
		gl.glVertex3d(positionX				 , positionY + deltaY , positionZ);
		gl.glVertex3d(positionX + deltaX, positionY + deltaY , positionZ);
		gl.glVertex3d(positionX + deltaX, positionY				, positionZ);
		gl.glEnd();
		
		gl.glPopMatrix();
		gl.glEnable(GL.GL_DEPTH_TEST);
	}

	/** {@inheritDoc} */
	public void select(Point p) {

	}

	/** {@inheritDoc} */

	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */

	public String getLabel() {
		return ScaleColorsComposer.SCALE_COLORS_COMPOSER;
	}

	/** {@inheritDoc} */

	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */

	public void deSelectAll() {

	}

	/** {@inheritDoc} */

	public Visualizable getVisualizable() {
		return this.scaleColorsVisualizable;
	}

	/** {@inheritDoc} */

	public void setVisualizable(Visualizable visualizable) {
		this.scaleColorsVisualizable = (ScaleColorsVisualizable) visualizable;
	}

	/** {@inheritDoc} */
	public HalfEdgeDataStructure getDataStructure() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	public void removeAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub

	}
}
