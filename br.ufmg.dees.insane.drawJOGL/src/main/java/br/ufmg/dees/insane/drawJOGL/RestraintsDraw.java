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
package br.ufmg.dees.insane.drawJOGL;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Flavio Fonseca, Roque Pitangueira, Samuel Penna
 * @since April 2004
 */
public abstract class RestraintsDraw extends Draw {

	private IPoint3d vo;

	/**
	 * Inner class DX.
	 */
	public static class DX extends RestraintsDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public DX(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// computing delta value;
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = ((IViewJOGL) this.getView()).getDrawingAreaJOGL().getViewPoint(aux);
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(((IViewJOGL) this.getView()).getDrawingAreaJOGL().getWorldPoint(auxView2));
			double delta = aux2.distance(aux);

			// computing the points of this draw
			IPoint3d bp = this.getBasePoint();
			double x = bp.getX();
			double y = bp.getY();
			double z = bp.getZ();
			IPoint3d p0 = new IPoint3d(this.getVo().getX() - x, this.getVo().getY() - y, this.getVo().getZ() - z);
			IPoint3d p1 = new IPoint3d(this.getVo().getX() - delta - x, this.getVo().getY() - ((delta / 2.0)) - y, this.getVo().getZ() + (delta / 2.0) - z);
			IPoint3d p2 = new IPoint3d(this.getVo().getX() - delta - x, this.getVo().getY() + ((delta / 2.0)) - y, this.getVo().getZ() + (delta / 2.0) - z);
			IPoint3d p3 = new IPoint3d(this.getVo().getX() - delta - x, this.getVo().getY() + ((delta / 2.0)) - y, this.getVo().getZ() - (delta / 2.0) - z);
			IPoint3d p4 = new IPoint3d(this.getVo().getX() - delta - x, this.getVo().getY() - ((delta / 2.0)) - y, this.getVo().getZ() - (delta / 2.0) - z);

			Color color1 = new Color(0.0f, 0.0f, 1.0f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);
			
//			Color color2 = new Color(0.0f, 0.0f, 0.5f);
//			float[] colors2 = new float[3];
//			color2.getRGBColorComponents(colors2);

			gl.glLineWidth(0.5f);
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();

			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

			// side 3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			// botton
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.3f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

		}

	}

	/**
	 * Inner class DY.
	 */
	public static class DY extends RestraintsDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public DY(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// computing delta value;
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = ((IViewJOGL) this.getView()).getDrawingAreaJOGL().getViewPoint(aux);
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(((IViewJOGL) this.getView()).getDrawingAreaJOGL().getWorldPoint(auxView2));
			double delta = aux2.distance(aux);

			// computing the points of this draw
			IPoint3d bp = this.getBasePoint();
			double x = bp.getX();
			double y = bp.getY();
			double z = bp.getZ();
			IPoint3d p0 = new IPoint3d(this.getVo().getX() - x, this.getVo().getY() - y, this.getVo().getZ() - z);
			IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0) - x, this.getVo().getY() - delta - y, this.getVo().getZ() + (delta / 2.0) - z);
			IPoint3d p2 = new IPoint3d(this.getVo().getX() + (delta / 2.0) - x, this.getVo().getY() - delta - y, this.getVo().getZ() + (delta / 2.0) - z);
			IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0) - x, this.getVo().getY() - delta - y, this.getVo().getZ() - (delta / 2.0) - z);
			IPoint3d p4 = new IPoint3d(this.getVo().getX() - (delta / 2.0) - x, this.getVo().getY() - delta - y, this.getVo().getZ() - (delta / 2.0) - z);

			Color color = new Color(1.0f, 0.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();

			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

			// side 3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			// botton
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

		}

	}

	/**
	 * Inner class DZ.
	 */
	public static class DZ extends RestraintsDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public DZ(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// computing delta value;
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = ((IViewJOGL) this.getView()).getDrawingAreaJOGL().getViewPoint(aux);
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(((IViewJOGL) this.getView()).getDrawingAreaJOGL().getWorldPoint(auxView2));
			double delta = aux2.distance(aux);

			// computing the points of this draw
			IPoint3d bp = this.getBasePoint();
			double x = bp.getX();
			double y = bp.getY();
			double z = bp.getZ();
			IPoint3d p0 = new IPoint3d(this.getVo().getX() - x, this.getVo().getY() - y, this.getVo().getZ() - z);
			IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0) - x, this.getVo().getY() - (delta / 2.0) - y, this.getVo().getZ() - delta - z);
			IPoint3d p2 = new IPoint3d(this.getVo().getX() + (delta / 2.0) - x, this.getVo().getY() - (delta / 2.0) - y, this.getVo().getZ() - delta - z);
			IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0) - x, this.getVo().getY() + (delta / 2.0) - y, this.getVo().getZ() - delta - z);
			IPoint3d p4 = new IPoint3d(this.getVo().getX() - (delta / 2.0) - x, this.getVo().getY() + (delta / 2.0) - y, this.getVo().getZ() - delta - z);

			Color color = new Color(0.0f, 1.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();

			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

			// side 3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			// botton
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

		}

	}

	/**
	 * Inner class RX.
	 */
	public static class RX extends RestraintsDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public RX(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// computing delta value;
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = ((IViewJOGL) this.getView()).getDrawingAreaJOGL().getViewPoint(aux);
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(((IViewJOGL) this.getView()).getDrawingAreaJOGL().getWorldPoint(auxView2));
			double delta = aux2.distance(aux);

			// computing the points of this draw
			IPoint3d bp = this.getBasePoint();
			double x = bp.getX();
			double y = bp.getY();
			double z = bp.getZ();
			IPoint3d p0 = new IPoint3d(this.getVo().getX() - x, this.getVo().getY() - (delta / 2.0) - y, this.getVo().getZ() + (delta / 2.0) - z);
			IPoint3d p1 = new IPoint3d(this.getVo().getX() - x, this.getVo().getY() + (delta / 2.0) - y, this.getVo().getZ() + (delta / 2.0) - z);
			IPoint3d p2 = new IPoint3d(this.getVo().getX() - x, this.getVo().getY() + (delta / 2.0) - y, this.getVo().getZ() - (delta / 2.0) - z);
			IPoint3d p3 = new IPoint3d(this.getVo().getX() - x, this.getVo().getY() - (delta / 2.0) - y, this.getVo().getZ() - (delta / 2.0) - z);

			Color color = new Color(0.0f, 0.0f, 1.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

		}

	}

	/**
	 * Inner class RY.
	 */
	public static class RY extends RestraintsDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public RY(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// computing delta value;
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = ((IViewJOGL) this.getView()).getDrawingAreaJOGL().getViewPoint(aux);
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(((IViewJOGL) this.getView()).getDrawingAreaJOGL().getWorldPoint(auxView2));
			double delta = aux2.distance(aux);

			// computing the points of this draw
			IPoint3d bp = this.getBasePoint();
			double x = bp.getX();
			double y = bp.getY();
			double z = bp.getZ();
			IPoint3d p0 = new IPoint3d(this.getVo().getX() + (delta / 2.0) - x, this.getVo().getY() - y, this.getVo().getZ() + (delta / 2.0) - z);
			IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0) - x, this.getVo().getY() - y, this.getVo().getZ() + (delta / 2.0) - z);
			IPoint3d p2 = new IPoint3d(this.getVo().getX() - (delta / 2.0) - x, this.getVo().getY() - y, this.getVo().getZ() - (delta / 2.0) - z);
			IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0) - x, this.getVo().getY() - y, this.getVo().getZ() - (delta / 2.0) - z);

			Color color = new Color(1.0f, 0.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
		}

	}

	/**
	 * Inner class RZ.
	 */
	public static class RZ extends RestraintsDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public RZ(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// computing delta value;
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = ((IViewJOGL) this.getView()).getDrawingAreaJOGL().getViewPoint(aux);
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(((IViewJOGL) this.getView()).getDrawingAreaJOGL().getWorldPoint(auxView2));
			double delta = aux2.distance(aux);

			// computing the points of this draw
			IPoint3d bp = this.getBasePoint();
			double x = bp.getX();
			double y = bp.getY();
			double z = bp.getZ();
			IPoint3d p0 = new IPoint3d(this.getVo().getX() + (delta / 2.0) - x, this.getVo().getY() + (delta / 2.0) - y, this.getVo().getZ() - z);
			IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0) - x, this.getVo().getY() + (delta / 2.0) - y, this.getVo().getZ() - z);
			IPoint3d p2 = new IPoint3d(this.getVo().getX() - (delta / 2.0) - x, this.getVo().getY() - (delta / 2.0) - y, this.getVo().getZ() - z);
			IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0) - x, this.getVo().getY() - (delta / 2.0) - y, this.getVo().getZ() - z);

			Color color = new Color(0.0f, 1.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glEnable(GL.GL_BLEND);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.3f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();

		}

	}

	/**
	 * @return the vo
	 */
	public IPoint3d getVo() {
		return vo;
	}

	/**
	 * @param vo the vo to set
	 */
	public void setVo(IPoint3d vo) {
		this.vo = vo;
	}

	/** {@inheritDoc} */
	public Rectangle getBounds() {
		return null;
	}

	/** {@inheritDoc} */
	public Point getLocation() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public int getOrientation() {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	public Shape getRotatedBounds() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setLocation(Point loc) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public void setOrientation(int orient) {
		// TODO Auto-generated method stub

	}

}
