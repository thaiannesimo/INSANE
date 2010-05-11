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

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;

import javax.media.opengl.GL;
import javax.media.opengl.glu.GLU;
import javax.media.opengl.glu.GLUquadric;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Flavio Fonseca, Roque Pitangueira, Samuel Penna
 * @since April 2004
 */
public abstract class NodalLoadDraw extends Draw {

	private IPoint3d vo;
//	private double height = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
	
	/**
	 * Inner class DX.
	 */
	public static class DX extends NodalLoadDraw {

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
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();

			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
			gl.glColor3d(0.25, 0.25, 1.0);

			if (this.getOrientation() > 0.0) {
				// draw Cone
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX() - delta, this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(90.0, 0.0, 1.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				//gl.glTranslated(0.0, 0.0, 0.0);
			//	gl.glRotated(90, 1, 0, 1);
				gl.glPopMatrix();

				
				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX() - 2 * delta, this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(90.0, 0.0, 1.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			} else {
				// draw Cone
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX() + delta, this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(-90.0, 0.0, 1.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();

				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX() + 2 * delta, this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(-90.0, 0.0, 1.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			}
			gl.glDisable(GL.GL_LIGHT0); // Enable Default Light
			gl.glDisable(GL.GL_LIGHTING); // Enable Lighting
		}

	}

	/**
	 * Inner class DY.
	 */
	public static class DY extends NodalLoadDraw {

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
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			
			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
			gl.glColor3d(1.0, 0.25, 0.25);
			if (this.getOrientation() > 0.0) {
				// draw Cone
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY() - delta, this.getVo().getZ());
				gl.glRotated(-90.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();
				
				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY() - 2 * delta, this.getVo().getZ());
				gl.glRotated(-90.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			} else {
				// draw Cone
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY() + delta, this.getVo().getZ());
				gl.glRotated(90.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();
				
				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY() + 2 * delta, this.getVo().getZ());
				gl.glRotated(90.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			}
			
			
			gl.glDisable(GL.GL_LIGHT0); // Enable Default Light
			gl.glDisable(GL.GL_LIGHTING); // Enable Lighting
		}

	}

	/**
	 * Inner class DZ.
	 */
	public static class DZ extends NodalLoadDraw {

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
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
			gl.glColor3d(0.25, 1.0, 0.25);

			if (this.getOrientation() > 0.0) {
				// draw Cone
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - delta);
				gl.glRotated(0.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();

				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - 2 * delta);
				gl.glRotated(0.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			} else {
				// draw Cone
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + delta);
				gl.glRotated(180.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();

				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + 2 * delta);
				gl.glRotated(180.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			}
			gl.glDisable(GL.GL_LIGHT0); // Enable Default Light
			gl.glDisable(GL.GL_LIGHTING); // Enable Lighting
		}

	}

	/**
	 * Inner class RX.
	 */
	public static class RX extends NodalLoadDraw {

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
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
			gl.glColor3d(0.25, 0.25, 1.0);

			if (this.getOrientation() > 0.0) {
				// draw Cone 1
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX() + 1.5 * delta, this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(90.0, 0.0, 1.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();

				// draw Cone 2
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX() + 0.75 * delta, this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(90.0, 0.0, 1.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();

				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(90.0, 0.0, 1.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			} else {
				// draw Cone 1
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX() - 1.5 * delta, this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(-90.0, 0.0, 1.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();

				// draw Cone 2
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX() - 0.75 * delta, this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(-90.0, 0.0, 1.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();

				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(-90.0, 0.0, 1.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			}
			gl.glDisable(GL.GL_LIGHT0); // Enable Default Light
			gl.glDisable(GL.GL_LIGHTING); // Enable Lighting
		}

	}

	/**
	 * Inner class RY.
	 */
	public static class RY extends NodalLoadDraw {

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
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
			gl.glColor3d(1.0, 0.25, 0.25);

			if (this.getOrientation() > 0.0) {
				// draw Cone 1
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY() + 1.5 * delta, this.getVo().getZ());
				gl.glRotated(-90.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();
				
				// draw Cone 2
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY() + 0.75 * delta, this.getVo().getZ());
				gl.glRotated(-90.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();
				
				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(-90.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			} else {
				// draw Cone 1
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY() - 1.5 * delta, this.getVo().getZ());
				gl.glRotated(90.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();
				
				// draw Cone 2
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY() - 0.75 * delta, this.getVo().getZ());
				gl.glRotated(90.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();
				
				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(90.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			}
			gl.glDisable(GL.GL_LIGHT0); // Enable Default Light
			gl.glDisable(GL.GL_LIGHTING); // Enable Lighting
		}

	}

	/**
	 * Inner class RZ.
	 */
	public static class RZ extends NodalLoadDraw {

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
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
			gl.glColor3d(0.25, 1.0, 0.25);
			
			if (this.getOrientation() > 0.0) {
				// draw Cone 1
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + 1.5 * delta);
				gl.glRotated(0.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();
				
				// draw Cone 2
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + 0.75 * delta);
				gl.glRotated(0.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();
				
				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(0.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			} else {
				// draw Cone 1
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - 1.5 * delta);
				gl.glRotated(180.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();
				
				// draw Cone 2
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() - 0.75 * delta);
				gl.glRotated(180.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.25 * delta, 0.0, delta, 12, 3);
				gl.glPopMatrix();
				
				// draw Cylinder
				gl.glPushMatrix();
				gl.glTranslated(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glRotated(180.0, 1.0, 0.0, 0.0);
				glu.gluCylinder(quadric, 0.075 * delta, 0.075 * delta, delta, 12, 3);
				gl.glPopMatrix();
			}
			
			gl.glDisable(GL.GL_LIGHT0); // Enable Default Light
			gl.glDisable(GL.GL_LIGHTING); // Enable Lighting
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
	public Shape getRotatedBounds() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setLocation(Point loc) {
		// TODO Auto-generated method stub

	}



}
