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
import javax.media.opengl.glu.GLU;
import javax.media.opengl.glu.GLUquadric;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author Debora Cordeiro
 * @since September 2009
 */
public abstract class ReleaseDraw extends Draw {

	private Edge e;
	private IMatrix m;
	private double[] angles;

	/**
	 * Inner class DX.
	 */
	public static class DX extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e edge
		 * @param view view
		 * @param represents represents
		 */
		public DX(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
		
		}

	}

	/**
	 * Inner class DY.
	 */
	public static class DY extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public DY(IPoint3d vo, IView view, Object represents) {
			
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
		}

	}

	/**
	 * Inner class DZ.
	 */
	public static class DZ extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e edge
		 * @param view view
		 * @param represents represents
		 */
		public DZ(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
		
		}

	}

	/**
	 * Inner class RX.
	 */
	public static class RXI extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RXI(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			IPoint3d vo = this.getE().getVStart().getCoords();

			// computing the points of this draw

			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plist2 = new ArrayList<IPoint3d>();
			
			double d;
			if (vo.getX() < this.getE().getVEnd().getCoords().getX()) {
				d = delta / 3.0;
			} else {
				d = -delta / 3.0;
			}	
			
			for (double i = 0; i < 10; i += delta) {
				double z = -delta / 3.0 * Math.cos(i) + vo.getZ();
				double y = delta / 3.0 * Math.sin(i) + vo.getY();
				IPoint3d p;
				p = new IPoint3d(vo.getX(), y, z);
				plist.add(this.toGlobalI(p));
				plist2.add(this.toGlobalI(new IPoint3d(vo.getX() + 2 * d, y, z)));

			}
						
			Color color = new Color(0.0f, 0.0f, 1.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
						
			gl.glLineWidth(0.5f);
			
			// circles
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist2.size(); i++) {
				gl.glVertex3d(plist2.get(i).getX(), plist2.get(i).getY(), plist2.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();

			// Cylinder
			gl.glPushMatrix();

			IPoint3d aux = new IPoint3d(this.getE().getVStart().getCoords().getX(), this.getE().getVStart().getCoords().getY(), this.getE().getVStart().getCoords().getZ());
			IPoint3d aux2 = this.toGlobalI(new IPoint3d(this.getE().getVStart().getCoords().getX() - 2 * delta / 3.0, this.getE().getVStart().getCoords().getY(), this.getE().getVStart().getCoords().getZ()));
			gl.glTranslated(aux.getX(), aux.getY(), aux.getZ());
			if ((vo.getX() >= this.getE().getVEnd().getCoords().getX())) {
				gl.glTranslated(aux2.getX() - aux.getX(), aux2.getY() - aux.getY(), aux2.getZ() - aux.getZ());
			} else {
				gl.glTranslated(aux.getX() - aux2.getX(), aux.getY() - aux2.getY(), aux.getZ() - aux2.getZ());
			}
			
			gl.glRotated(270.0, 0.0, 1.0, 0.0);
			gl.glRotated(this.getAngles()[2] * 180 / Math.PI, 1.0, 0.0, 0.0);

			glu.gluCylinder(quadric, delta / 3.0, delta / 3.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();

		}

	}
	
	/**
	 * Inner class RX.
	 */
	public static class RXF extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RXF(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			IPoint3d vo = this.getE().getVEnd().getCoords();

			// computing the points of this draw

			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
			
			double d;
			if (vo.getX() < this.getE().getVStart().getCoords().getX()) {
				d = delta / 3.0;
			} else {
				d = -delta / 3.0;
			}	
			
			for (double i = 0; i < 10; i += delta) {
				double z = -delta / 3.0 * Math.cos(i) + vo.getZ();
				double y = delta / 3.0 * Math.sin(i) + vo.getY();
				IPoint3d p;
				p = new IPoint3d(vo.getX() , y, z);
				plist.add(this.toGlobalF(p));

			}
						
			Color color = new Color(1.0f, 0.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
						
			gl.glLineWidth(0.5f);
			
			// circles
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX() + d * 2, plist.get(i).getY(), plist.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();	
			
			//Cylinder
			gl.glPushMatrix();
				
			IPoint3d aux = new IPoint3d(this.getE().getVEnd().getCoords().getX(), this.getE().getVEnd().getCoords().getY(), this.getE().getVEnd().getCoords().getZ());
			IPoint3d aux2 = this.toGlobalI(new IPoint3d(this.getE().getVEnd().getCoords().getX() - 2 * delta / 3.0, this.getE().getVEnd().getCoords().getY(), this.getE().getVEnd().getCoords().getZ()));
			gl.glTranslated(aux.getX(), aux.getY(), aux.getZ());
			if ((vo.getX() < this.getE().getVEnd().getCoords().getX())) {
				gl.glTranslated(aux2.getX() - aux.getX(), aux2.getY() - aux.getY(), aux2.getZ() - aux.getZ());
			} else {
				gl.glTranslated(aux.getX() - aux2.getX(), aux.getY() - aux2.getY(), aux.getZ() - aux2.getZ());
			}
			
			if (d < 0) {
				gl.glRotated(270.0, 0.0, 1.0, 0.0);
			} else {
				gl.glRotated(90.0, 0.0, 1.0, 0.0);
			}		
		
			gl.glRotated(this.getAngles()[2] * 180 / Math.PI, 1.0, 0.0, 0.0);
							
			glu.gluCylinder(quadric, delta / 3.0, delta / 3.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
		}

	}

	/**
	 * Inner class RY.
	 */
	public static class RYI extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 */
		public RYI(Edge e, IView view) {	
			this.setE(e);
			this.setView(view);
		
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			double d;
			if (vo.getX() < this.getE().getVEnd().getCoords().getX()) {
				d = delta / 3.0;
			} else {
				d = -delta / 3.0;
			}	
			
			// computing the points of this draw
						
			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

			for (double i = 0; i < 2 * Math.PI; i += delta) {
				double x = delta / 3.0 * Math.cos(i) + vo.getX();
				double z = delta / 3.0 * Math.sin(i) + vo.getZ();
				IPoint3d p;
				p = new IPoint3d(x + d, vo.getY(), -z);
				plist.add(this.toGlobalI(p));

			}
										
			Color color = new Color(1.0f, 0.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			
			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
						
			gl.glLineWidth(0.5f);
			
			// circles
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY() + delta / 3.0, plist.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY() - delta / 3.0, plist.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();	
			
			// Cylinder
			gl.glPushMatrix();

			IPoint3d aux = new IPoint3d(this.getE().getVStart().getCoords().getX() + d, this.getE().getVStart().getCoords().getY(), this.getE().getVStart().getCoords().getZ());
			gl.glTranslated(this.toGlobalI(aux).getX(), this.toGlobalI(aux).getY() - delta / 3.0, this.toGlobalI(aux).getZ());

			gl.glRotated(270.0, 1.0, 0.0, 0.0);
			glu.gluCylinder(quadric, delta / 3.0, delta / 3.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();

	}
	}
	
	/**
	 * Inner class RY.
	 */
	public static class RYF extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 */
		public RYF(Edge e, IView view) {	
			this.setE(e);
			this.setView(view);
		
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			IPoint3d vo = this.getE().getVEnd().getCoords();
			
			double d;
			if (vo.getX() < this.getE().getVStart().getCoords().getX()) {
				d = delta / 3.0;
			} else {
				d = -delta / 3.0;
			}	
			
			// computing the points of this draw
						
			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

			for (double i = 0; i < 2 * Math.PI; i += delta) {
				double x = delta / 3.0 * Math.cos(i) + vo.getX();
				double z = delta / 3.0 * Math.sin(i) + vo.getZ();
				IPoint3d p;
				p = new IPoint3d(x + d, vo.getY(), -z);
				plist.add(this.toGlobalF(p));

			}
										
			Color color = new Color(1.0f, 0.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			
			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
						
			gl.glLineWidth(0.5f);
			
			// circles
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY() + delta / 3.0, plist.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY() - delta / 3.0, plist.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();	
			
			//Cylinder
			gl.glPushMatrix();
			IPoint3d aux = new IPoint3d(this.getE().getVEnd().getCoords().getX() + d, this.getE().getVEnd().getCoords().getY(), this.getE().getVEnd().getCoords().getZ());
			gl.glTranslated(this.toGlobalF(aux).getX(), this.toGlobalF(aux).getY() - delta / 3.0, this.toGlobalF(aux).getZ());
			gl.glRotated(270.0, 1.0, 0.0, 0.0);
			glu.gluCylinder(quadric, delta / 3.0, delta / 3.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
		}

	}

	/**
	 * Inner class RZ.
	 */
	public static class RZI extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RZI(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			// computing the points of this draw
			double d;
			if (vo.getX() < this.getE().getVEnd().getCoords().getX()) {
				d = delta / 3.0;
			} else {
				d = -delta / 3.0;
			}			
			
			ArrayList<IPoint3d> plist1 = new ArrayList<IPoint3d>();
		
			for (double i = 0; i < 2 * Math.PI; i += delta) {
				double x = delta / 3.0 * Math.cos(i) + vo.getX();
				double y = delta / 3.0 * Math.sin(i) + vo.getY();
				IPoint3d p;
				p = new IPoint3d(x + d, y, vo.getZ());
				plist1.add(this.toGlobalI(p));
			}

			Color color = new Color(0.0f, 1.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			
			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
						
			gl.glLineWidth(0.5f);
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist1.size(); i++) {
				gl.glVertex3d(plist1.get(i).getX(), plist1.get(i).getY(), plist1.get(i).getZ() + delta / 3.0);
			}
			
			gl.glEnd();
			gl.glFlush();
			

			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist1.size(); i++) {
				gl.glVertex3d(plist1.get(i).getX(), plist1.get(i).getY(), plist1.get(i).getZ() - delta / 3.0);
			}
			
			gl.glEnd();
			gl.glFlush();	

			gl.glPushMatrix();
			IPoint3d aux = new IPoint3d(this.getE().getVStart().getCoords().getX() + d, this.getE().getVStart().getCoords().getY(), this.getE().getVStart().getCoords().getZ());
			gl.glTranslated(this.toGlobalI(aux).getX(), this.toGlobalI(aux).getY(), this.toGlobalI(aux).getZ() - delta / 3.0); 
			glu.gluCylinder(quadric, delta / 3.0, delta / 3.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
					
		}
		
		

	}
	
	/**
	 * Inner class RZ.
	 */
	public static class RZF extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RZF(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			IPoint3d vo = this.getE().getVEnd().getCoords();
			
		
			// computing the points of this draw
			double d;
			if (vo.getX() < this.getE().getVStart().getCoords().getX()) {
				d = delta / 3.0;
			} else {
				d = -delta / 3.0;
			}		

			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();

			for (double i = 0; i < 2 * Math.PI; i += delta) {
				double x = delta / 3.0 * Math.cos(i) + vo.getX();
				double y = delta / 3.0 * Math.sin(i) + vo.getY();
				IPoint3d p;
				p = new IPoint3d(x + d, y, vo.getZ());
				plist.add(this.toGlobalF(p));
			}
							
			Color color = new Color(0.0f, 1.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			
			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
						
			gl.glLineWidth(0.5f);
			
			//circles					
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ() + delta / 3.0);
			}
			
			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ() - delta / 3.0);
			}

			gl.glEnd();
			gl.glFlush();	

			// Cylinder
			gl.glPushMatrix();
			IPoint3d aux = new IPoint3d(this.getE().getVEnd().getCoords().getX() + d, this.getE().getVEnd().getCoords().getY(), this.getE().getVEnd().getCoords().getZ());
			gl.glTranslated(this.toGlobalF(aux).getX(), this.toGlobalF(aux).getY(), this.toGlobalF(aux).getZ() - delta / 3.0); 
			glu.gluCylinder(quadric, delta / 3.0, delta / 3.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
		}
			
		}
		
		

	
	
	/**
	 * @return the e
	 */
	public Edge getE() {
		return e;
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
		
	/** Transforms a point from local to global coordinate system.
	 * @param point A point in local coordinate system
	 * @return The point in global coordinate system.
	 */
	public IPoint3d toGlobalI(IPoint3d point) {
			
		IPoint3d p = new IPoint3d(point.getX(), point.getY() , point.getZ());
		IVector pVector = p.toVector();
		
		IPoint3d ini = new IPoint3d(e.getVStart().getCoords());
		IVector iniVector = ini.toVector();
		
		pVector.add(iniVector.scaleVector(-1));
		
		IMatrix rot = new IMatrix(this.getM());
		
		if (this.getE().getVEnd().getCoords().getX() <= this.getE().getVStart().getCoords().getX()) {
			rot.scale(-1);
		} 
		rot.transpose();
		
		IVector temp = new IVector(pVector.getSize()); 
		temp.mul(rot, pVector);
		
		temp.add(e.getVStart().getCoords().toVector());
		
		return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
	}
	
	/** Transforms a point from local to global coordinate system.
	 * @param point A point in local coordinate system
	 * @return The point in global coordinate system.
	 */
	public IPoint3d toGlobalF(IPoint3d point) {
			
		IPoint3d p = new IPoint3d(point.getX(), point.getY() , point.getZ());
		IVector pVector = p.toVector();
		
		IPoint3d fin = new IPoint3d(e.getVEnd().getCoords());
		IVector finVector = fin.toVector();
		
		pVector.add(finVector.scaleVector(-1));
		
		IMatrix rot = new IMatrix(this.getM());
		if (this.getE().getVEnd().getCoords().getX() < this.getE().getVStart().getCoords().getX()) {
			rot.scale(-1);
		} 
		rot.transpose();
		
		IVector temp = new IVector(pVector.getSize()); 
		temp.mul(rot, pVector);
		
		temp.add(e.getVEnd().getCoords().toVector());
		
		return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
	}
	
}
