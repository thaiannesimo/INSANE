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
 * @author Samuel Penna, Debora cordeiro
 * @since September 2009
 */
public abstract class PreDisplacementDraw extends Draw {

	private IPoint3d vo;
	private double displacement;
	
	/**
	 * Inner class DX.
	 */
	public static class DX extends PreDisplacementDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param disp the displacement
		 * @param view view
		 * @param represents represents
		 */
		public DX(IPoint3d vo, double disp, IView view, Object represents) {
			this.setVo(vo);
			this.setDisplacement(disp);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			double disp = this.getDisplacement() * delta;
			//delta = 1;			
			// computing the points of this draw
			IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
			IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - delta / 3.0, this.getVo().getZ());
			IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - 2 * delta / 3.0, this.getVo().getZ());
			
			IPoint3d p3 = new IPoint3d(this.getVo().getX() + disp, this.getVo().getY() - 0.05 * delta, this.getVo().getZ());
			IPoint3d p4 = new IPoint3d(this.getVo().getX() + disp, this.getVo().getY() - delta / 3.0, this.getVo().getZ());
			IPoint3d p5 = new IPoint3d(this.getVo().getX() + disp, this.getVo().getY() - 2 * delta, this.getVo().getZ());
			
			IPoint3d p6 = new IPoint3d(this.getVo().getX() - 3.5 * delta / 3.0, this.getVo().getY() - delta / 3.0, this.getVo().getZ());
			IPoint3d p7 = new IPoint3d(this.getVo().getX() - 4.0 * delta / 3.0, this.getVo().getY(), this.getVo().getZ());
			IPoint3d p8 = new IPoint3d(this.getVo().getX() - 4.5 * delta / 3.0, this.getVo().getY(), this.getVo().getZ());
			IPoint3d p9 = new IPoint3d(this.getVo().getX() - 4.5 * delta / 3.0, this.getVo().getY() - delta / 3.0, this.getVo().getZ() + delta / 3.0);

			IPoint3d p10 = new IPoint3d(this.getVo().getX() - 4.5 * delta / 3.0, this.getVo().getY() + delta / 3.0, this.getVo().getZ() + delta / 3.0);
			IPoint3d p11 = new IPoint3d(this.getVo().getX() - 4.5 * delta / 3.0, this.getVo().getY() + delta / 3.0, this.getVo().getZ() - delta / 3.0);
			

			Color color1 = new Color(0.0f, 0.0f, 1.0f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);
			
//			Color color2 = new Color(0.0f, 0.0f, 0.5f);
//			float[] colors2 = new float[3];
//			color2.getRGBColorComponents(colors2);

			gl.glLineWidth(0.5f);
			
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
			
			// arrow
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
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
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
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
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
//			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);

			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			// botton
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);

		}

	}

	/**
	 * Inner class DY.
	 */
	public static class DY extends PreDisplacementDraw {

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
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			//delta = 1;
			// computing the points of this draw
			IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
			IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() - delta, this.getVo().getZ() + (delta / 2.0));
			IPoint3d p2 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() - delta, this.getVo().getZ() + (delta / 2.0));
			IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() - delta, this.getVo().getZ() - (delta / 2.0));
			IPoint3d p4 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() - delta, this.getVo().getZ() - (delta / 2.0));

			Color color = new Color(1.0f, 0.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			gl.glLineWidth(0.5f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

	}

	/**
	 * Inner class DZ.
	 */
	public static class DZ extends PreDisplacementDraw {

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
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();

			// computing the points of this draw
			IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
			IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() - (delta / 2.0), this.getVo().getZ() - delta);
			IPoint3d p2 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() - (delta / 2.0), this.getVo().getZ() - delta);
			IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() + (delta / 2.0), this.getVo().getZ() - delta);
			IPoint3d p4 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() + (delta / 2.0), this.getVo().getZ() - delta);

			Color color = new Color(0.0f, 1.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			gl.glLineWidth(0.5f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();

			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

	}

	/**
	 * Inner class RX.
	 */
	public static class RX extends PreDisplacementDraw {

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
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			//delta = 1;
			// computing the points of this draw
			IPoint3d p0 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - (delta / 2.0), this.getVo().getZ() + (delta / 2.0));
			IPoint3d p1 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + (delta / 2.0), this.getVo().getZ() + (delta / 2.0));
			IPoint3d p2 = new IPoint3d(this.getVo().getX(), this.getVo().getY() + (delta / 2.0), this.getVo().getZ() - (delta / 2.0));
			IPoint3d p3 = new IPoint3d(this.getVo().getX(), this.getVo().getY() - (delta / 2.0), this.getVo().getZ() - (delta / 2.0));

			Color color = new Color(0.0f, 0.0f, 1.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			gl.glLineWidth(0.5f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

	}

	/**
	 * Inner class RY.
	 */
	public static class RY extends PreDisplacementDraw {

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
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();

			// computing the points of this draw
			IPoint3d p0 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY(), this.getVo().getZ() + (delta / 2.0));
			IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY(), this.getVo().getZ() + (delta / 2.0));
			IPoint3d p2 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY(), this.getVo().getZ() - (delta / 2.0));
			IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY(), this.getVo().getZ() - (delta / 2.0));

			Color color = new Color(1.0f, 0.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			gl.glLineWidth(0.5f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

	}

	/**
	 * Inner class RZ.
	 */
	public static class RZ extends PreDisplacementDraw {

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
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();

			// computing the points of this draw
			IPoint3d p0 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() + (delta / 2.0), this.getVo().getZ());
			IPoint3d p1 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() + (delta / 2.0), this.getVo().getZ());
			IPoint3d p2 = new IPoint3d(this.getVo().getX() - (delta / 2.0), this.getVo().getY() - (delta / 2.0), this.getVo().getZ());
			IPoint3d p3 = new IPoint3d(this.getVo().getX() + (delta / 2.0), this.getVo().getY() - (delta / 2.0), this.getVo().getZ());

			Color color = new Color(0.0f, 1.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			gl.glLineWidth(0.5f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 0.6f);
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
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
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
	
	/**
	 * @return the displacement
	 */
	public double getDisplacement() {
		return displacement;
	}

	/**
	 * @param displacement the displacement to set
	 */
	public void setDisplacement(double displacement) {
		this.displacement = displacement;
	}


}
