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
import java.util.ArrayList;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author Debora Cordeiro, Tulio Antunes
 * @since March 2013
 */
public abstract class PreStrainDraw extends Draw {

	private Edge e;
	private IMatrix m;
	private double[] angles;
	/**
	 * Inner class DXP.
	 */
	public static class DXP extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public DXP(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
						IPoint3d vo = this.getE().getVStart().getCoords();
			
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			// delta = 1;
			// computing the points of this draw
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

			IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 30.0, vo.getZ()), false);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 6.0, vo.getZ()), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 3.0, vo.getZ()), false);

			IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 - delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);
			IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 - delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
			IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 + delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
			IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 + delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);

			IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 - delta / 16.0, vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ()), false);
			IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 2 - delta / 16.0, vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ()), false);

			Color color1 = new Color(0.25f, 0.25f, 0.70f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);

			gl.glLineWidth(2.0f);

			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);

			// line 1
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			// gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();

			// line 2
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			// gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();

			// square
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glEnd();
			gl.glFlush();

			// arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glLineWidth(1.0f);
		}

	}

	/**
	 * Inner class DX.
	 */
	public static class DXN extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public DXN(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			// delta = 1;
			// computing the points of this draw
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

			IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 30.0, vo.getZ()), false);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 6.0, vo.getZ()), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 3.0, vo.getZ()), false);

			IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 - delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);
			IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 - delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
			IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 + delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
			IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 + delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);

			IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 + delta / 16.0, vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ()), false);
			IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 2 + delta / 16.0, vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ()), false);

			Color color1 = new Color(0.25f, 0.25f, 0.70f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);

			gl.glLineWidth(2.0f);

			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);

			// line 1
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			// gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();

			// line 2
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			// gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();

			// square
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glEnd();
			gl.glFlush();

			// arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glLineWidth(1.0f);
		}

	}

	/**
	 * Inner class DY.
	 */
	public static class DYP extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public DYP(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			// delta = 1;
			// computing the points of this draw
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0, vo.getY(), vo.getZ()), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 3.0, vo.getY(), vo.getZ()), false);

			IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2, vo.getZ()), false);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0, vo.getY() + delta / 2, vo.getZ()), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 3.0, vo.getY() + delta / 2, vo.getZ()), false);

			IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2 - delta / 30.0, vo.getZ()), false);
			IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() + delta / 2 - delta / 30.0, vo.getZ()), false);
			IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() + delta / 2 + delta / 30.0, vo.getZ()), false);
			IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2 + delta / 30.0, vo.getZ()), false);

			IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0 + delta / 20.0, vo.getY() + delta / 2 - delta / 16.0, vo.getZ()), false);
			IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0 - delta / 20.0, vo.getY() + delta / 2 - delta / 16.0, vo.getZ()), false);

			Color color1 = new Color(0.70f, 0.25f, 0.25f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);

			gl.glLineWidth(2.0f);

			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);

			// line 1
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			// gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();

			// line 2
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			// gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();

			// square
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glEnd();
			gl.glFlush();

			// arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glLineWidth(1.0f);
		}

	}

	/**
	 * Inner class DY.
	 */
	public static class DYN extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public DYN(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			// delta = 1;
			// computing the points of this draw
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0, vo.getY(), vo.getZ()), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 3.0, vo.getY(), vo.getZ()), false);

			IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2, vo.getZ()), false);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0, vo.getY() - delta / 2, vo.getZ()), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 3.0, vo.getY() - delta / 2, vo.getZ()), false);

			IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2 + delta / 30.0, vo.getZ()), false);
			IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() - delta / 2 + delta / 30.0, vo.getZ()), false);
			IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() - delta / 2 - delta / 30.0, vo.getZ()), false);
			IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2 - delta / 30.0, vo.getZ()), false);

			IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0 + delta / 20.0, vo.getY() - delta / 2 + delta / 16.0, vo.getZ()), false);
			IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX() - delta / 6.0 - delta / 20.0, vo.getY() - delta / 2 + delta / 16.0, vo.getZ()), false);

			Color color1 = new Color(0.70f, 0.25f, 0.25f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);

			gl.glLineWidth(2.0f);

			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);

			// line 1
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			// gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();

			// line 2
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			// gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();

			// square
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glEnd();
			gl.glFlush();

			// arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glLineWidth(1.0f);
		}

	}

	/**
	 * Inner class DZ.
	 */
	public static class DZP extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public DZP(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			// delta = 1;
			// computing the points of this draw
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

			IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2), false);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ() + delta / 2), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() + delta / 2), false);

			IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2 + delta / 30.0), false);
			IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() + delta / 2 + delta / 30.0), false);
			IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() + delta / 2 - delta / 30.0), false);
			IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2 - delta / 30.0), false);

			IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ() + delta / 2 - delta / 16.0), false);
			IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ() + delta / 2 - delta / 16.0), false);

			Color color1 = new Color(0.25f, 0.70f, 0.25f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);

			gl.glLineWidth(2.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// line 1
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			//gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// line 2
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			//gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			//square
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glLineWidth(1.0f);
		}

	}
	
	/**
	 * Inner class DZ.
	 */
	public static class DZN extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public DZN(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			// delta = 1;
			// computing the points of this draw
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

			IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2), false);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ() - delta / 2), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() - delta / 2), false);

			IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2 - delta / 30.0), false);
			IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() - delta / 2 - delta / 30.0), false);
			IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() - delta / 2 + delta / 30.0), false);
			IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2 + delta / 30.0), false);

			IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ() - delta / 2 + delta / 16.0), false);
			IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ() - delta / 2 + delta / 16.0), false);

			Color color1 = new Color(0.25f, 0.70f, 0.25f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);

			gl.glLineWidth(2.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// line 1
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			//gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// line 2
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			//gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			//square
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glLineWidth(1.0f);
		}

	}

	/**
	 * Inner class RX.
	 */
	public static class RXP extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RXP(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

			for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
				double z = -1.0 * delta / 2 * Math.cos(i);
				double y = 1.0 * delta / 2 * Math.sin(i);
				IPoint3d p = new IPoint3d(vo.getX(), vo.getY() + y, vo.getZ() + z);
				plist.add(p);
			}

			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() - 1.5 * delta / 2), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0)), false);

			IPoint3d p3 = plist.get(plist.size() - 1);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(p3.getX(), p3.getY() - delta / 20.0, p3.getZ()  - delta / 20.0), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(p3.getX(), p3.getY() - delta / 15.0, p3.getZ() + delta / 1200.0), false);

			Color color = new Color(0.25f, 0.25f, 0.70f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			
			gl.glLineWidth(2.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();
			
			//angular arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}
						
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			gl.glLineWidth(1.0f);
			
		}

	}
	
	/**
	 * Inner class RX.
	 */
	public static class RXN extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RXN(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

			for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
				double z = 1.0 * delta / 2 * Math.cos(i);
				double y = 1.0 * delta / 2 * Math.sin(i);
				IPoint3d p = new IPoint3d(vo.getX(), vo.getY() + y, vo.getZ() + z);
				plist.add(p);
			}

			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() + 1.5 * delta / 2), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0)), false);

			IPoint3d p3 = plist.get(plist.size() - 1);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(p3.getX(), p3.getY() - delta / 20.0, p3.getZ()  + delta / 20.0), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(p3.getX(), p3.getY() - delta / 15.0, p3.getZ() - delta / 1200.0), false);

			Color color = new Color(0.25f, 0.25f, 0.70f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			gl.glLineWidth(2.0f);

			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();
			
			//angular arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}
						
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			gl.glLineWidth(1.0f);	
		}

	}

	/**
	 * Inner class RY.
	 */
	public static class RYN extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RYN(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

			for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
				double x = 1.0 * delta / 2 * Math.cos(i);
				double z = 1.0 * delta / 2 * Math.sin(i);
				IPoint3d p = new IPoint3d(vo.getX() - x, vo.getY(), vo.getZ() - z);
				plist.add(p);
			}

			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() - 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY(), vo.getZ() - 1.5 * delta / 2 * Math.sin(Math.PI / 8.0)), false);

			IPoint3d p3 = plist.get(plist.size() - 1);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(p3.getX() - delta / 20.0, p3.getY() , p3.getZ() + delta / 20.0), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(p3.getX() + delta / 1200.0, p3.getY(), p3.getZ() + delta / 15.0), false);
			
			Color color = new Color(0.70f, 0.25f, 0.25f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			gl.glLineWidth(2.0f);

			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);

			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();
			
			//angular arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}
						
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			gl.glLineWidth(1.0f);
		}

	}
	
	/**
	 * Inner class RY.
	 */
	public static class RYP extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RYP(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
		
			for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
				double x = 1.0 * delta / 2 * Math.cos(i);
				double z = 1.0 * delta / 2 * Math.sin(i);
				IPoint3d p = new IPoint3d(vo.getX() + x, vo.getY(), vo.getZ() - z);
				plist.add(p);
			}
						
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() + 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY() , vo.getZ() - 1.5 * delta / 2 * Math.sin(Math.PI / 8.0)), false);

			IPoint3d p3 = plist.get(plist.size() - 1);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(p3.getX() + delta / 20.0, p3.getY() , p3.getZ() + delta / 20.0), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(p3.getX() - delta / 1200.0, p3.getY(), p3.getZ() + delta / 15.0), false);
						
			Color color = new Color(0.70f, 0.25f, 0.25f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			
			gl.glLineWidth(2.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();
			
			//angular arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}
						
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			gl.glLineWidth(1.0f);
			
		}

	}

	/**
	 * Inner class RZ.
	 */
	public static class RZP extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RZP(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
		
			for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
				double x = 1.0 * delta / 2 * Math.cos(i);
				double y = 1.0 * delta / 2 * Math.sin(i);
				IPoint3d p = this.toGlobalI(new IPoint3d(vo.getX() + x, vo.getY() + y, vo.getZ()), false);
				plist.add(p);
			}
						
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() + 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ()), false);

			IPoint3d p3 = plist.get(plist.size() - 1);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(p3.getX() + delta / 20.0, p3.getY() - delta / 20.0, vo.getZ()), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(p3.getX() - delta / 1200.0, p3.getY() - delta / 15.0, vo.getZ()), false);
					
						
			Color color = new Color(0.25f, 0.70f, 0.25f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			
			gl.glLineWidth(2.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();
			
			//angular arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}
						
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			gl.glLineWidth(1.0f);
			
		}

	}
	
	/**
	 * Inner class RZ.
	 */
	public static class RZN extends PreStrainDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RZN(Edge e, IViewJOGL view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
		
			for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
				double x = 1.0 * delta / 2 * Math.cos(i);
				double y = 1.0 * delta / 2 * Math.sin(i);
				IPoint3d p = new IPoint3d(vo.getX() - x, vo.getY() + y, vo.getZ());
				plist.add(p);
			}
						
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() - 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ()), false);

			IPoint3d p3 = plist.get(plist.size() - 1);
			IPoint3d p4 = this.toGlobalI(new IPoint3d(p3.getX() - delta / 20.0, p3.getY() - delta / 20.0, vo.getZ()), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(p3.getX() + delta / 1200.0, p3.getY() - delta / 15.0, vo.getZ()), false);
						
			Color color = new Color(0.25f, 0.70f, 0.25f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			
			gl.glLineWidth(2.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glEnd();
			gl.glFlush();
			
			//angular arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}
						
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glLineWidth(1.0f);
		}
	}
		
		/**
		 * Inner class DXP.
		 */
		public static class DXPF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public DXPF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
							IPoint3d vo = this.getE().getVEnd().getCoords();
				
				// delta value;
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				// delta = 1;
				// computing the points of this draw
				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

				IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 30.0, vo.getZ()), false);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 6.0, vo.getZ()), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2, vo.getY() - delta / 3.0, vo.getZ()), false);

				IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 - delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);
				IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 - delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
				IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 + delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
				IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 + delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);

				IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 - delta / 16.0, vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ()), false);
				IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 2 - delta / 16.0, vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ()), false);

				Color color1 = new Color(0.25f, 0.25f, 0.70f);
				float[] colors1 = new float[3];
				color1.getRGBColorComponents(colors1);

				gl.glLineWidth(2.0f);

				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);

				// line 1
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				// gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();

				// line 2
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				// gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();

				// square
				gl.glBegin(GL.GL_LINE_LOOP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
				gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
				gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
				gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
				gl.glEnd();
				gl.glFlush();

				// arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glEnd();
				gl.glFlush();

				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
				gl.glEnd();
				gl.glFlush();

				gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glLineWidth(1.0f);
			}

		}

		/**
		 * Inner class DX.
		 */
		public static class DXNF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public DXNF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				// delta value;
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				// delta = 1;
				// computing the points of this draw
				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

				IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 30.0, vo.getZ()), false);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 6.0, vo.getZ()), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2, vo.getY() - delta / 3.0, vo.getZ()), false);

				IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 - delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);
				IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 - delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
				IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 + delta / 30.0, vo.getY() + delta / 30.0, vo.getZ()), false);
				IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 + delta / 30.0, vo.getY() - delta / 30.0, vo.getZ()), false);

				IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 + delta / 16.0, vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ()), false);
				IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 2 + delta / 16.0, vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ()), false);

				Color color1 = new Color(0.25f, 0.25f, 0.70f);
				float[] colors1 = new float[3];
				color1.getRGBColorComponents(colors1);

				gl.glLineWidth(2.0f);

				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);

				// line 1
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				// gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();

				// line 2
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				// gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();

				// square
				gl.glBegin(GL.GL_LINE_LOOP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
				gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
				gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
				gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
				gl.glEnd();
				gl.glFlush();

				// arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glEnd();
				gl.glFlush();

				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
				gl.glEnd();
				gl.glFlush();

				gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glLineWidth(1.0f);
			}

		}

		/**
		 * Inner class DY.
		 */
		public static class DYPF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public DYPF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				// delta value;
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				// delta = 1;
				// computing the points of this draw
				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0, vo.getY(), vo.getZ()), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 3.0, vo.getY(), vo.getZ()), false);

				IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2, vo.getZ()), false);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0, vo.getY() + delta / 2, vo.getZ()), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 3.0, vo.getY() + delta / 2, vo.getZ()), false);

				IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2 - delta / 30.0, vo.getZ()), false);
				IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() + delta / 2 - delta / 30.0, vo.getZ()), false);
				IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() + delta / 2 + delta / 30.0, vo.getZ()), false);
				IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() + delta / 2 + delta / 30.0, vo.getZ()), false);

				IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0 + delta / 20.0, vo.getY() + delta / 2 - delta / 16.0, vo.getZ()), false);
				IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0 - delta / 20.0, vo.getY() + delta / 2 - delta / 16.0, vo.getZ()), false);

				Color color1 = new Color(0.70f, 0.25f, 0.25f);
				float[] colors1 = new float[3];
				color1.getRGBColorComponents(colors1);

				gl.glLineWidth(2.0f);

				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);

				// line 1
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				// gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();

				// line 2
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				// gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();

				// square
				gl.glBegin(GL.GL_LINE_LOOP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
				gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
				gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
				gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
				gl.glEnd();
				gl.glFlush();

				// arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glEnd();
				gl.glFlush();

				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
				gl.glEnd();
				gl.glFlush();

				gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glLineWidth(1.0f);
			}

		}

		/**
		 * Inner class DY.
		 */
		public static class DYNF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public DYNF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				// delta value;
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				// delta = 1;
				// computing the points of this draw
				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0, vo.getY(), vo.getZ()), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 3.0, vo.getY(), vo.getZ()), false);

				IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2, vo.getZ()), false);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0, vo.getY() - delta / 2, vo.getZ()), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 3.0, vo.getY() - delta / 2, vo.getZ()), false);

				IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2 + delta / 30.0, vo.getZ()), false);
				IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() - delta / 2 + delta / 30.0, vo.getZ()), false);
				IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX() + delta / 30.0, vo.getY() - delta / 2 - delta / 30.0, vo.getZ()), false);
				IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 30.0, vo.getY() - delta / 2 - delta / 30.0, vo.getZ()), false);

				IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0 + delta / 20.0, vo.getY() - delta / 2 + delta / 16.0, vo.getZ()), false);
				IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 6.0 - delta / 20.0, vo.getY() - delta / 2 + delta / 16.0, vo.getZ()), false);

				Color color1 = new Color(0.70f, 0.25f, 0.25f);
				float[] colors1 = new float[3];
				color1.getRGBColorComponents(colors1);

				gl.glLineWidth(2.0f);

				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);

				// line 1
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				// gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();

				// line 2
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				// gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();

				// square
				gl.glBegin(GL.GL_LINE_LOOP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
				gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
				gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
				gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
				gl.glEnd();
				gl.glFlush();

				// arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glEnd();
				gl.glFlush();

				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
				gl.glEnd();
				gl.glFlush();

				gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glLineWidth(1.0f);
			}

		}

		/**
		 * Inner class DZ.
		 */
		public static class DZPF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public DZPF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				// delta value;
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				// delta = 1;
				// computing the points of this draw
				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

				IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2), false);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ() + delta / 2), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() + delta / 2), false);

				IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2 + delta / 30.0), false);
				IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() + delta / 2 + delta / 30.0), false);
				IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() + delta / 2 - delta / 30.0), false);
				IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() + delta / 2 - delta / 30.0), false);

				IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ() + delta / 2 - delta / 16.0), false);
				IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ() + delta / 2 - delta / 16.0), false);

				Color color1 = new Color(0.25f, 0.70f, 0.25f);
				float[] colors1 = new float[3];
				color1.getRGBColorComponents(colors1);

				gl.glLineWidth(2.0f);
				
				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);
				
				// line 1
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				//gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();
				
				// line 2
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				//gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();
				
				//square
				gl.glBegin(GL.GL_LINE_LOOP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
				gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
				gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
				gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
				gl.glEnd();
				gl.glFlush();
				
				// arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glEnd();
				gl.glFlush();
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
				gl.glEnd();
				gl.glFlush();
				
				gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glLineWidth(1.0f);
			}

		}
		
		/**
		 * Inner class DZ.
		 */
		public static class DZNF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public DZNF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				// delta value;
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				// delta = 1;
				// computing the points of this draw
				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ()), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ()), false);

				IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2), false);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0, vo.getZ() - delta / 2), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() - delta / 2), false);

				IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2 - delta / 30.0), false);
				IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() - delta / 2 - delta / 30.0), false);
				IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 30.0, vo.getZ() - delta / 2 + delta / 30.0), false);
				IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 30.0, vo.getZ() - delta / 2 + delta / 30.0), false);

				IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 + delta / 20.0, vo.getZ() - delta / 2 + delta / 16.0), false);
				IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 6.0 - delta / 20.0, vo.getZ() - delta / 2 + delta / 16.0), false);

				Color color1 = new Color(0.25f, 0.70f, 0.25f);
				float[] colors1 = new float[3];
				color1.getRGBColorComponents(colors1);

				gl.glLineWidth(2.0f);
				
				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);
				
				// line 1
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				//gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();
				
				// line 2
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				//gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();
				
				//square
				gl.glBegin(GL.GL_LINE_LOOP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
				gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
				gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
				gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
				gl.glEnd();
				gl.glFlush();
				
				// arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glEnd();
				gl.glFlush();
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
				gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
				gl.glEnd();
				gl.glFlush();
				
				gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glLineWidth(1.0f);
			}

		}

		/**
		 * Inner class RX.
		 */
		public static class RXPF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public RXPF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

				for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
					double z = -1.0 * delta / 2 * Math.cos(i);
					double y = 1.0 * delta / 2 * Math.sin(i);
					IPoint3d p = new IPoint3d(vo.getX(), vo.getY() + y, vo.getZ() + z);
					plist.add(p);
				}

				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() - 1.5 * delta / 2), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0)), false);

				IPoint3d p3 = plist.get(plist.size() - 1);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(p3.getX(), p3.getY() - delta / 20.0, p3.getZ()  - delta / 20.0), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(p3.getX(), p3.getY() - delta / 15.0, p3.getZ() + delta / 1200.0), false);

				Color color = new Color(0.25f, 0.25f, 0.70f);
				float[] colors = new float[3];
				color.getRGBColorComponents(colors);
				
				gl.glLineWidth(2.0f);
				
				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();
				
				//angular arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor3f(colors[0], colors[1], colors[2]);
				for (int i = 0; i < plist.size(); i++) {
					gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
				}
							
				gl.glEnd();
				gl.glFlush();
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();
				gl.glLineWidth(1.0f);
				
			}

		}
		
		/**
		 * Inner class RX.
		 */
		public static class RXNF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public RXNF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

				for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
					double z = 1.0 * delta / 2 * Math.cos(i);
					double y = 1.0 * delta / 2 * Math.sin(i);
					IPoint3d p = new IPoint3d(vo.getX(), vo.getY() + y, vo.getZ() + z);
					plist.add(p);
				}

				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() + 1.5 * delta / 2), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0)), false);

				IPoint3d p3 = plist.get(plist.size() - 1);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(p3.getX(), p3.getY() - delta / 20.0, p3.getZ()  + delta / 20.0), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(p3.getX(), p3.getY() - delta / 15.0, p3.getZ() - delta / 1200.0), false);

				Color color = new Color(0.25f, 0.25f, 0.70f);
				float[] colors = new float[3];
				color.getRGBColorComponents(colors);

				gl.glLineWidth(2.0f);

				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();
				
				//angular arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor3f(colors[0], colors[1], colors[2]);
				for (int i = 0; i < plist.size(); i++) {
					gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
				}
							
				gl.glEnd();
				gl.glFlush();
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();
				gl.glLineWidth(1.0f);	
			}

		}

		/**
		 * Inner class RY.
		 */
		public static class RYNF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public RYNF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

				for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
					double x = 1.0 * delta / 2 * Math.cos(i);
					double z = 1.0 * delta / 2 * Math.sin(i);
					IPoint3d p = new IPoint3d(vo.getX() - x, vo.getY(), vo.getZ() - z);
					plist.add(p);
				}

				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY(), vo.getZ() - 1.5 * delta / 2 * Math.sin(Math.PI / 8.0)), false);

				IPoint3d p3 = plist.get(plist.size() - 1);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(p3.getX() - delta / 20.0, p3.getY() , p3.getZ() + delta / 20.0), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(p3.getX() + delta / 1200.0, p3.getY(), p3.getZ() + delta / 15.0), false);
				
				Color color = new Color(0.70f, 0.25f, 0.25f);
				float[] colors = new float[3];
				color.getRGBColorComponents(colors);

				gl.glLineWidth(2.0f);

				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);

				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();
				
				//angular arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor3f(colors[0], colors[1], colors[2]);
				for (int i = 0; i < plist.size(); i++) {
					gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
				}
							
				gl.glEnd();
				gl.glFlush();
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();
				gl.glLineWidth(1.0f);
			}

		}
		
		/**
		 * Inner class RY.
		 */
		public static class RYPF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public RYPF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
			
				for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
					double x = 1.0 * delta / 2 * Math.cos(i);
					double z = 1.0 * delta / 2 * Math.sin(i);
					IPoint3d p = new IPoint3d(vo.getX() + x, vo.getY(), vo.getZ() - z);
					plist.add(p);
				}
							
				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() + 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY() , vo.getZ() - 1.5 * delta / 2 * Math.sin(Math.PI / 8.0)), false);

				IPoint3d p3 = plist.get(plist.size() - 1);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(p3.getX() + delta / 20.0, p3.getY() , p3.getZ() + delta / 20.0), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(p3.getX() - delta / 1200.0, p3.getY(), p3.getZ() + delta / 15.0), false);
							
				Color color = new Color(0.70f, 0.25f, 0.25f);
				float[] colors = new float[3];
				color.getRGBColorComponents(colors);
				
				gl.glLineWidth(2.0f);
				
				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();
				
				//angular arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor3f(colors[0], colors[1], colors[2]);
				for (int i = 0; i < plist.size(); i++) {
					gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
				}
							
				gl.glEnd();
				gl.glFlush();
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();
				gl.glLineWidth(1.0f);
				
			}

		}

		/**
		 * Inner class RZ.
		 */
		public static class RZPF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public RZPF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
			
				for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
					double x = 1.0 * delta / 2 * Math.cos(i);
					double y = 1.0 * delta / 2 * Math.sin(i);
					IPoint3d p = this.toGlobalF(new IPoint3d(vo.getX() + x, vo.getY() + y, vo.getZ()), false);
					plist.add(p);
				}
							
				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() + 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() + 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ()), false);

				IPoint3d p3 = plist.get(plist.size() - 1);
				IPoint3d p4 = new IPoint3d(p3.getX() + delta / 20.0, p3.getY() - delta / 20.0, vo.getZ());
				IPoint3d p5 = new IPoint3d(p3.getX() - delta / 1200.0, p3.getY() - delta / 15.0, vo.getZ());
						
							
				Color color = new Color(0.25f, 0.70f, 0.25f);
				float[] colors = new float[3];
				color.getRGBColorComponents(colors);
				
				gl.glLineWidth(2.0f);
				
				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();
				
				//angular arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor3f(colors[0], colors[1], colors[2]);
				for (int i = 0; i < plist.size(); i++) {
					gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
				}
							
				gl.glEnd();
				gl.glFlush();
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();
				gl.glLineWidth(1.0f);
				
			}

		}
		
		/**
		 * Inner class RZ.
		 */
		public static class RZNF extends PreStrainDraw {

			/**
			 * Constructor.
			 * @param e e
			 * @param view view
			 * @param represents represents
			 */
			public RZNF(Edge e, IViewJOGL view, Object represents) {
				this.setE(e);
				this.setView(view);
				this.setRepresents(represents);
			}

			/** {@inheritDoc} */
			@Override
			public void draw(GL gl) {
				
				// origin point
				IPoint3d vo = this.getE().getVEnd().getCoords();
				
				double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
				ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
			
				for (double i = 0.0; i < Math.PI / 8.0; i += delta / 50) {
					double x = 1.0 * delta / 2 * Math.cos(i);
					double y = 1.0 * delta / 2 * Math.sin(i);
					IPoint3d p = new IPoint3d(vo.getX() - x, vo.getY() + y, vo.getZ());
					plist.add(p);
				}
							
				IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ()), false);
				IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - 1.5 * delta / 2, vo.getY(), vo.getZ()), false);
				IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - 1.5 * delta / 2 * Math.cos(Math.PI / 8.0), vo.getY() + 1.5 * delta / 2 * Math.sin(Math.PI / 8.0), vo.getZ()), false);

				IPoint3d p3 = plist.get(plist.size() - 1);
				IPoint3d p4 = this.toGlobalF(new IPoint3d(p3.getX() - delta / 20.0, p3.getY() - delta / 20.0, vo.getZ()), false);
				IPoint3d p5 = this.toGlobalF(new IPoint3d(p3.getX() + delta / 1200.0, p3.getY() - delta / 15.0, vo.getZ()), false);
							
				Color color = new Color(0.25f, 0.70f, 0.25f);
				float[] colors = new float[3];
				color.getRGBColorComponents(colors);
				
				gl.glLineWidth(2.0f);
				
				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(0.5f, 0.5f);
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
				gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
				gl.glEnd();
				gl.glFlush();
				
				//angular arrow
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor3f(colors[0], colors[1], colors[2]);
				for (int i = 0; i < plist.size(); i++) {
					gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
				}
							
				gl.glEnd();
				gl.glFlush();
				
				gl.glBegin(GL.GL_LINE_STRIP);
				gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
				gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
				gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
				gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
				gl.glEnd();
				gl.glFlush();
				
				gl.glLineWidth(1.0f);
			}

	}
		
		/**
		 * @return the angles
		 */
		public double[] getAngles() {
			return angles;
		}

		/**
		 * @param angles the angles to set
		 */
		public void setAngles(double[] angles) {
			this.angles = angles;
		}

	/**
	 * @return the e
	 */
	public Edge getE() {
		return e;
	}
	
	/**
	 * @return the m
	 */
	public IMatrix getM() {
		return m;
	}

	/**
	 * @param m the m to set
	 */
	public void setM(IMatrix m) {
		this.m = m;
	}

	/**
	 * @param e the e to set
	 */
	public void setE(Edge e) {
		this.e = e;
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
	
	/**
	 * Transforms a point from local to global coordinate system.
	 * 
	 * @param point A point in local coordinate system
	 * @param r A boolean to an extra rotation
	 * @return The point in global coordinate system.
	 */
	public IPoint3d toGlobalI(IPoint3d point, boolean r) {

		IPoint3d p = new IPoint3d(point.getX(), point.getY(), point.getZ());
		IVector pVector = p.toVector();

		IPoint3d ini = new IPoint3d(e.getVStart().getCoords());
		IVector iniVector = ini.toVector();

		pVector.add(iniVector.scaleVector(-1));

		IMatrix rot = new IMatrix(this.getM());
		if (r) {
			if (this.getE().getVEnd().getCoords().getX() <= this.getE().getVStart().getCoords().getX()) {
				rot.scale(-1);
			}
		}

		rot.transpose();

		IVector temp = new IVector(pVector.getSize());
		temp.mul(rot, pVector);

		temp.add(e.getVStart().getCoords().toVector());

		return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
	}
	
	/**
	 * Transforms a point from local to global coordinate system.
	 * 
	 * @param point A point in local coordinate system
	 * @param r A boolean to an extra rotation
	 * @return The point in global coordinate system.
	 */
	public IPoint3d toGlobalF(IPoint3d point, boolean r) {

		IPoint3d p = new IPoint3d(point.getX(), point.getY(), point.getZ());
		IVector pVector = p.toVector();

		IPoint3d fin = new IPoint3d(e.getVEnd().getCoords());
		IVector finVector = fin.toVector();

		pVector.add(finVector.scaleVector(-1));

		IMatrix rot = new IMatrix(this.getM());
		if (r) {
			if (this.getE().getVEnd().getCoords().getX() < this.getE().getVStart().getCoords().getX()) {
				rot.scale(-1);
			}
		}

		rot.transpose();

		IVector temp = new IVector(pVector.getSize());
		temp.mul(rot, pVector);

		temp.add(e.getVEnd().getCoords().toVector());

		return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
	}
	
	/**
	 * Transforms a point from local to global coordinate system.
	 * 
	 * @param p A point in local coordinate system
	 * @param rot local rotation matrix
	 * @param edge edge
	 * @return The point in global coordinate system.
	 */
	public IPoint3d toGlobal(IPoint3d p, IMatrix rot, Edge edge) {
		IVector pVector = p.toVector();
		IPoint3d initialNode = edge.getVStart().getCoords();
		IMatrix rotation = new IMatrix(rot.getMatrix());
		rotation.transpose();
		IVector temp = new IVector(pVector.getSize());
		temp.mul(rotation, pVector);
		temp.add(initialNode.toVector());
		return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
	}

	
	
	
}