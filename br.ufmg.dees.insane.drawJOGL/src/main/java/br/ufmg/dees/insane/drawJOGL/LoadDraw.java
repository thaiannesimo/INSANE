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
import java.util.ArrayList;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author Debora Cordeiro
 * @since March 2010
 */
public abstract class LoadDraw extends Draw {

	private IPoint3d vo;

	private IMatrix m;
	private double heightCylinder;
	private double heightCone;
	/**
	 * Inner class DX.
	 */
	public static class DX extends LoadDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 * @param m the matrix
		 */
		public DX(IPoint3d vo, IView view, Object represents, IMatrix m) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
			this.setM(m);
			this.setHeightCone(0.7 * ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
			this.setHeightCylinder(((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
		}
		
		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			double heightCone = this.getHeightCone();
			double heightCylinder = this.getHeightCylinder();
			double ray = 0.25 * delta;
			double precision = 10;

			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glColor3d(0.25, 0.25, 1.0);
			
			//cone
			ArrayList<IPoint3d> list = new ArrayList<IPoint3d>();
			
			if (this.getOrientation() > 0.0) {
				heightCone = -heightCone;
				heightCylinder = -heightCylinder;
			} 

			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				IPoint3d p = new IPoint3d(this.getVo().getX() + heightCone, this.getVo().getY() + Math.cos(i) * ray, this.getVo().getZ() + Math.sin(i) * ray);
				p = this.translate(p);
				p = this.rotate(p);
				p = this.translateBack(p);
				
				list.add(p);

			//	System.out.println("p:" + " x: " + list.get(list.size() - 1).getX() + " y : " + list.get(list.size() - 1).getY() + " z : " + list.get(list.size() - 1).getZ());
			}

			gl.glRenderMode(GL.GL_RENDER);
			
			gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glPushMatrix();
			gl.glPointSize(5);
			gl.glColor3d(0.25, 0.25, 1.0);

			for (int i = 0; i < (list.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					 v3 = new Vertex("", this.getVo());
					 v1 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
										
				} else {
					 v3 = new Vertex("", this.getVo());
					 v2 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v1 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));		
					 
				}
								
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				
				gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glVertex3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ());
				gl.glVertex3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ());
				gl.glEnd();

				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
			gl.glVertex3d(list.get(list.size() - 1).getX(), list.get(list.size() - 1).getY(), list.get(list.size() - 1).getZ());
			gl.glVertex3d(list.get(0).getX(), list.get(0).getY(), list.get(0).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			
			//cylinder
			ArrayList<IPoint3d> list1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> list2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				
				IPoint3d p1 = new IPoint3d(this.getVo().getX() + heightCone, this.getVo().getY() + Math.cos(i) * ray / 2.0, this.getVo().getZ() + Math.sin(i) * ray / 2.0);
				p1 = this.translate(p1);
				p1 = this.rotate(p1);
				p1 = this.translateBack(p1);

				IPoint3d p2 = new IPoint3d(this.getVo().getX() + heightCone + heightCylinder, this.getVo().getY() + Math.cos(i) * ray / 2.0, this.getVo().getZ() + Math.sin(i) * ray / 2.0);
				p2 = this.translate(p2);
				p2 = this.rotate(p2);
				p2 = this.translateBack(p2);

				list1.add(p1);
				list2.add(p2);
				
			}
					
			gl.glPushMatrix();
			gl.glPointSize(5);
						
			gl.glColor3d(0.25, 0.25, 1.0);

			for (int i = 0; i < (list1.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
			
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					v1 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					v3 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					v2 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
										
				} else {
					v1 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					v2 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					v3 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
					 
				}
				
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				
				gl.glVertex3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ());
				gl.glVertex3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i).getX(), list2.get(i).getY(), list2.get(i).getZ());
							
				gl.glEnd();
						
				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(list2.get(list2.size() - 1).getX(), list2.get(list2.size() - 1).getY(), list2.get(list2.size() - 1).getZ());
			gl.glVertex3d(list2.get(0).getX(), list2.get(0).getY(), list2.get(0).getZ());
			gl.glVertex3d(list1.get(0).getX(), list1.get(0).getY(), list1.get(0).getZ());
			gl.glVertex3d(list1.get(list1.size() - 1).getX(), list1.get(list1.size() - 1).getY(), list1.get(list1.size() - 1).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			
			gl.glDisable(GL.GL_LIGHT0);      	// Enable Default Light
	        gl.glDisable(GL.GL_LIGHTING);		// Enable Lighting
	        gl.glDisable(GL.GL_COLOR_MATERIAL); 
		}

	}
	
	/**
	 * Inner class DY.
	 */
	public static class DY extends LoadDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 * @param m the matrix
		 */
		public DY(IPoint3d vo, IView view, Object represents, IMatrix m) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
			this.setM(m);	
			this.setHeightCone(0.7 * ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
			this.setHeightCylinder(((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
		}
		
		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			double heightCone = this.getHeightCone();
			double heightCylinder = this.getHeightCylinder();
			double ray = 0.25 * delta;
			double precision = 10;

			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
				
			//cone
			ArrayList<IPoint3d> list = new ArrayList<IPoint3d>();
			
			if (this.getOrientation() > 0.0) {
				heightCone = -heightCone;
				heightCylinder = -heightCylinder;
			} 

			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				IPoint3d p = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray, this.getVo().getY() + heightCone, this.getVo().getZ() + Math.sin(i) * ray);
				p = this.translate(p);
				p = this.rotate(p);
				p = this.translateBack(p);
				
				list.add(p);

			//	System.out.println("p:" + " x: " + list.get(list.size() - 1).getX() + " y : " + list.get(list.size() - 1).getY() + " z : " + list.get(list.size() - 1).getZ());
			}

			gl.glRenderMode(GL.GL_RENDER);
			
			gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glPushMatrix();
			gl.glPointSize(5);
//			float[] colorsB = new float[3];
//			this.getColor().getRGBColorComponents(colorsB);
			gl.glColor3d(1.0, 0.25, 0.25);

			for (int i = 0; i < (list.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					 v1 = new Vertex("", this.getVo());
					 v3 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
					 
					
				} else {
					 v3 = new Vertex("", this.getVo());
					 v1 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
					
					 
				}
				
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
							
				gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glVertex3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ());
				gl.glVertex3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ());
				gl.glEnd();

				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
			gl.glVertex3d(list.get(list.size() - 1).getX(), list.get(list.size() - 1).getY(), list.get(list.size() - 1).getZ());
			gl.glVertex3d(list.get(0).getX(), list.get(0).getY(), list.get(0).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			
			//cylinder
			ArrayList<IPoint3d> list1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> list2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				
				IPoint3d p1 = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray / 2.0, this.getVo().getY() + heightCone, this.getVo().getZ() + Math.sin(i) * ray / 2.0);
				p1 = this.translate(p1);
				p1 = this.rotate(p1);
				p1 = this.translateBack(p1);

				IPoint3d p2 = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray / 2.0, this.getVo().getY() + heightCone + heightCylinder, this.getVo().getZ() + Math.sin(i) * ray / 2.0);
				p2 = this.translate(p2);
				p2 = this.rotate(p2);
				p2 = this.translateBack(p2);

				list1.add(p1);
				list2.add(p2);
				
			}
					
			gl.glPushMatrix();
			gl.glPointSize(5);
			
//			this.getColor().getRGBColorComponents(colorsB);
//			gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
			gl.glColor3d(1.0, 0.25, 0.25);
			
			for (int i = 0; i < (list1.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					v3 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					v1 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					v2 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
										
				} else {
					v1 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					v3 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					v2 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
					 
				}
				
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				gl.glVertex3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ());
				gl.glVertex3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i).getX(), list2.get(i).getY(), list2.get(i).getZ());
							
				gl.glEnd();
						
				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(list2.get(list2.size() - 1).getX(), list2.get(list2.size() - 1).getY(), list2.get(list2.size() - 1).getZ());
			gl.glVertex3d(list2.get(0).getX(), list2.get(0).getY(), list2.get(0).getZ());
			gl.glVertex3d(list1.get(0).getX(), list1.get(0).getY(), list1.get(0).getZ());
			gl.glVertex3d(list1.get(list1.size() - 1).getX(), list1.get(list1.size() - 1).getY(), list1.get(list1.size() - 1).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			
			gl.glDisable(GL.GL_LIGHT0);      	// Enable Default Light
	        gl.glDisable(GL.GL_LIGHTING);		// Enable Lighting
	        gl.glDisable(GL.GL_COLOR_MATERIAL); 

			
			gl.glDisable(GL.GL_LIGHT0); // Enable Default Light
			gl.glDisable(GL.GL_LIGHTING); // Enable Lighting
		}

	}



	/**
	 * Inner class DZ.
	 */
	public static class DZ extends LoadDraw {


		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 * @param m the matrix
		 */
		public DZ(IPoint3d vo, IView view, Object represents, IMatrix m) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
			this.setM(m);	
			this.setHeightCone(0.7 * ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
			this.setHeightCylinder(((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			double heightCone = this.getHeightCone();
			double heightCylinder = this.getHeightCylinder();
			double ray = 0.25 * delta;
			double precision = 10;

			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glColor3d(0.25, 0.25, 1.0);
			
			//cone
			ArrayList<IPoint3d> list = new ArrayList<IPoint3d>();
			
			if (this.getOrientation() > 0.0) {
				heightCone = -heightCone;
				heightCylinder = -heightCylinder;
			} 

			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				IPoint3d p = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray,  this.getVo().getY() + Math.sin(i) * ray, this.getVo().getZ() + heightCone);
				p = this.translate(p);
				p = this.rotate(p);
				p = this.translateBack(p);
				
				list.add(p);

			//	System.out.println("p:" + " x: " + list.get(list.size() - 1).getX() + " y : " + list.get(list.size() - 1).getY() + " z : " + list.get(list.size() - 1).getZ());
			}

			gl.glRenderMode(GL.GL_RENDER);
			
			gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glPushMatrix();
			gl.glPointSize(5);
//			float[] colorsB = new float[3];
//			this.getColor().getRGBColorComponents(colorsB);
			gl.glColor3d(0.25, 1.0, 0.25);

			for (int i = 0; i < (list.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					 v3 = new Vertex("", this.getVo());
					 v1 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
				} else {
					 v3 = new Vertex("", this.getVo());
					 v2 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v1 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
				}
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				
				gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glVertex3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ());
				gl.glVertex3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ());
				gl.glEnd();

				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
			gl.glVertex3d(list.get(list.size() - 1).getX(), list.get(list.size() - 1).getY(), list.get(list.size() - 1).getZ());
			gl.glVertex3d(list.get(0).getX(), list.get(0).getY(), list.get(0).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			
			//cylinder
			ArrayList<IPoint3d> list1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> list2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				
				IPoint3d p1 = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray / 2.0, this.getVo().getY() + Math.sin(i) * ray / 2.0, this.getVo().getZ() + heightCone);
				p1 = this.translate(p1);
				p1 = this.rotate(p1);
				p1 = this.translateBack(p1);

				IPoint3d p2 = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray / 2.0, this.getVo().getY() + Math.sin(i) * ray / 2.0, this.getVo().getZ() + heightCone + heightCylinder);
				p2 = this.translate(p2);
				p2 = this.rotate(p2);
				p2 = this.translateBack(p2);

				list1.add(p1);
				list2.add(p2);
				
			}
					
			gl.glPushMatrix();
			gl.glPointSize(5);
			
//			this.getColor().getRGBColorComponents(colorsB);
//			gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
			gl.glColor3d(0.25, 1.0, 0.25);
			
			for (int i = 0; i < (list1.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					v3 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					v2 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					v1 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
										
				} else {
					 v1 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					 v3 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
				}
				
				
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				gl.glVertex3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ());
				gl.glVertex3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i).getX(), list2.get(i).getY(), list2.get(i).getZ());
							
				gl.glEnd();
						
				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(list2.get(list2.size() - 1).getX(), list2.get(list2.size() - 1).getY(), list2.get(list2.size() - 1).getZ());
			gl.glVertex3d(list2.get(0).getX(), list2.get(0).getY(), list2.get(0).getZ());
			gl.glVertex3d(list1.get(0).getX(), list1.get(0).getY(), list1.get(0).getZ());
			gl.glVertex3d(list1.get(list1.size() - 1).getX(), list1.get(list1.size() - 1).getY(), list1.get(list1.size() - 1).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			
			gl.glDisable(GL.GL_LIGHT0);      	// Enable Default Light
	        gl.glDisable(GL.GL_LIGHTING);		// Enable Lighting
	        gl.glDisable(GL.GL_COLOR_MATERIAL); 
		}

	}

	/**
	 * Inner class RX.
	 */
	public static class RX extends LoadDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 * @param m the matrix
		 */
		public RX(IPoint3d vo, IView view, Object represents, IMatrix m) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
			this.setM(m);	
			this.setHeightCone(0.7 * ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
			this.setHeightCylinder(((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			double heightCone = this.getHeightCone();
			double heightCylinder = this.getHeightCylinder();
			double ray = 0.25 * delta;
			double precision = 10;

			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glColor3d(0.25, 0.25, 1.0);
			
			//cone1
			ArrayList<IPoint3d> list = new ArrayList<IPoint3d>();
//			
			if (this.getOrientation() > 0.0) {
				heightCone = -heightCone;
				heightCylinder = -heightCylinder;
			} 

			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				IPoint3d p = new IPoint3d(this.getVo().getX() + heightCone, this.getVo().getY() + Math.cos(i) * ray, this.getVo().getZ() + Math.sin(i) * ray);
				p = this.translate(p);
				p = this.rotate(p);
				p = this.translateBack(p);
				
				list.add(p);

			//	System.out.println("p:" + " x: " + list.get(list.size() - 1).getX() + " y : " + list.get(list.size() - 1).getY() + " z : " + list.get(list.size() - 1).getZ());
			}

			gl.glRenderMode(GL.GL_RENDER);
			
			gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glPushMatrix();
			gl.glPointSize(5);
//			float[] colorsB = new float[3];
//			this.getColor().getRGBColorComponents(colorsB);
			gl.glColor3d(0.25, 0.25, 1.0);

			for (int i = 0; i < (list.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					 v3 = new Vertex("", this.getVo());
					 v1 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
										
				} else {
					 v3 = new Vertex("", this.getVo());
					 v2 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v1 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));		
					 
				}
								
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				
				gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glVertex3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ());
				gl.glVertex3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ());
				gl.glEnd();

				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
			gl.glVertex3d(list.get(list.size() - 1).getX(), list.get(list.size() - 1).getY(), list.get(list.size() - 1).getZ());
			gl.glVertex3d(list.get(0).getX(), list.get(0).getY(), list.get(0).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			//cone2
			ArrayList<IPoint3d> list3 = new ArrayList<IPoint3d>();
						
			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				IPoint3d p = new IPoint3d(this.getVo().getX() + 1.8*heightCone, this.getVo().getY() + Math.cos(i) * ray, this.getVo().getZ() + Math.sin(i) * ray);
				p = this.translate(p);
				p = this.rotate(p);
				p = this.translateBack(p);
				
				list3.add(p);

			//	System.out.println("p:" + " x: " + list.get(list.size() - 1).getX() + " y : " + list.get(list.size() - 1).getY() + " z : " + list.get(list.size() - 1).getZ());
			}

			gl.glRenderMode(GL.GL_RENDER);
			
			gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glPushMatrix();
			gl.glPointSize(5);
//			float[] colorsB = new float[3];
//			this.getColor().getRGBColorComponents(colorsB);
			gl.glColor3d(0.25, 0.25, 1.0);
			
			IPoint3d p1 = new IPoint3d(this.getVo().getX() + 0.8 * heightCone, this.getVo().getY(), this.getVo().getZ());
			p1 = this.translate(p1);
			p1 = this.rotate(p1);
			p1 = this.translateBack(p1);
			
			for (int i = 0; i < (list3.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					 v3 = new Vertex("", new IPoint3d(this.getVo().getX() + heightCone, this.getVo().getY(), this.getVo().getZ()));
					 v1 = new Vertex("", new IPoint3d(list3.get(i).getX(), list3.get(i).getY(), list3.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list3.get(i + 1).getX(), list3.get(i + 1).getY(), list3.get(i + 1).getZ()));
										
				} else {
					v3 = new Vertex("", new IPoint3d(this.getVo().getX() + heightCone, this.getVo().getY(), this.getVo().getZ()));
					 v2 = new Vertex("", new IPoint3d(list3.get(i).getX(), list3.get(i).getY(), list3.get(i).getZ()));
					 v1 = new Vertex("", new IPoint3d(list3.get(i + 1).getX(), list3.get(i + 1).getY(), list3.get(i + 1).getZ()));		
					 
				}
								
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				
				gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
				gl.glVertex3d(list3.get(i).getX(), list3.get(i).getY(), list3.get(i).getZ());
				gl.glVertex3d(list3.get(i + 1).getX(), list3.get(i + 1).getY(), list3.get(i + 1).getZ());
				gl.glEnd();

				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(list3.get(list3.size() - 1).getX(), list3.get(list3.size() - 1).getY(), list3.get(list3.size() - 1).getZ());
			gl.glVertex3d(list3.get(0).getX(), list3.get(0).getY(), list3.get(0).getZ());
			gl.glEnd();

			gl.glPopMatrix();
						
			//cylinder
			ArrayList<IPoint3d> list1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> list2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {

				IPoint3d p = new IPoint3d(this.getVo().getX() + 1.8 * heightCone, this.getVo().getY() + Math.cos(i) * ray / 2.0, this.getVo().getZ() + Math.sin(i) * ray / 2.0);
				p = this.translate(p);
				p = this.rotate(p);
				p = this.translateBack(p);

				IPoint3d p2 = new IPoint3d(this.getVo().getX() + 2.0 * heightCone + heightCylinder, this.getVo().getY() + Math.cos(i) * ray / 2.0, this.getVo().getZ() + Math.sin(i) * ray / 2.0);
				p2 = this.translate(p2);
				p2 = this.rotate(p2);
				p2 = this.translateBack(p2);

				list1.add(p);
				list2.add(p2);				
			}
					
			gl.glPushMatrix();
			gl.glPointSize(5);
						
			gl.glColor3d(0.25, 0.25, 1.0);

			for (int i = 0; i < (list1.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
			
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					v1 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					v3 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					v2 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
										
				} else {
					v1 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					v2 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					v3 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
					 
				}
				
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				
				gl.glVertex3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ());
				gl.glVertex3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i).getX(), list2.get(i).getY(), list2.get(i).getZ());
							
				gl.glEnd();
						
				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(list2.get(list2.size() - 1).getX(), list2.get(list2.size() - 1).getY(), list2.get(list2.size() - 1).getZ());
			gl.glVertex3d(list2.get(0).getX(), list2.get(0).getY(), list2.get(0).getZ());
			gl.glVertex3d(list1.get(0).getX(), list1.get(0).getY(), list1.get(0).getZ());
			gl.glVertex3d(list1.get(list1.size() - 1).getX(), list1.get(list1.size() - 1).getY(), list1.get(list1.size() - 1).getZ());
			gl.glEnd();

			gl.glPopMatrix();
						
			gl.glDisable(GL.GL_LIGHT0);      	// Enable Default Light
	        gl.glDisable(GL.GL_LIGHTING);		// Enable Lighting
	        gl.glDisable(GL.GL_COLOR_MATERIAL); 
		}

	}

	/**
	 * Inner class RY.
	 */
	public static class RY extends LoadDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 * @param m the matrix
		 */
		public RY(IPoint3d vo, IView view, Object represents, IMatrix m) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
			this.setM(m);
			this.setHeightCone(0.7 * ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
			this.setHeightCylinder(((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			double heightCone = this.getHeightCone();
			double heightCylinder = this.getHeightCylinder();
			double ray = 0.25 * delta;
			double precision = 10;

			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
				
			//cone
			ArrayList<IPoint3d> list = new ArrayList<IPoint3d>();
			
			if (this.getOrientation() > 0.0) {
				heightCone = -heightCone;
				heightCylinder = -heightCylinder;
			} 

			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				IPoint3d p = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray, this.getVo().getY() + heightCone, this.getVo().getZ() + Math.sin(i) * ray);
				p = this.translate(p);
				p = this.rotate(p);
				p = this.translateBack(p);
				list.add(p);
			//	System.out.println("p:" + " x: " + list.get(list.size() - 1).getX() + " y : " + list.get(list.size() - 1).getY() + " z : " + list.get(list.size() - 1).getZ());
			}

			gl.glRenderMode(GL.GL_RENDER);
			
			gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glPushMatrix();
			gl.glPointSize(5);
//			float[] colorsB = new float[3];
//			this.getColor().getRGBColorComponents(colorsB);
			gl.glColor3d(1.0, 0.25, 0.25);

			for (int i = 0; i < (list.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					
					 v3 = new Vertex("", this.getVo());
					 v2 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v1 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
					
				} else {
					
					 v1 = new Vertex("", this.getVo());
					 v3 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
					 
				}
				
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
							
				gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glVertex3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ());
				gl.glVertex3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ());
				gl.glEnd();

				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
			gl.glVertex3d(list.get(list.size() - 1).getX(), list.get(list.size() - 1).getY(), list.get(list.size() - 1).getZ());
			gl.glVertex3d(list.get(0).getX(), list.get(0).getY(), list.get(0).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			
			//cone2
			ArrayList<IPoint3d> list3 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				IPoint3d p1 = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray , this.getVo().getY() + 1.8 * heightCone, this.getVo().getZ() + Math.sin(i) * ray);
				p1 = this.translate(p1);
				p1 = this.rotate(p1);
				p1 = this.translateBack(p1);
				list3.add(p1);
			}

			gl.glRenderMode(GL.GL_RENDER);
			
			gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glPushMatrix();
			gl.glPointSize(5);
			gl.glColor3d(1.0, 0.25, 0.25);
			
			IPoint3d p = new IPoint3d(this.getVo().getX(), this.getVo().getY() + 0.8 * heightCone, this.getVo().getZ());
			p = this.translate(p);
			p = this.rotate(p);
			p = this.translateBack(p);
			
			for (int i = 0; i < (list3.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					 v1 = new Vertex("", this.getVo());
					 v3 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
					 
					
				} else {
					 v3 = new Vertex("", this.getVo());
					 v1 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
					
					 
				}
				
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
							
				gl.glVertex3d(p.getX(), p.getY(), p.getZ());
				gl.glVertex3d(list3.get(i).getX(), list3.get(i).getY(), list3.get(i).getZ());
				gl.glVertex3d(list3.get(i + 1).getX(), list3.get(i + 1).getY(), list3.get(i + 1).getZ());
				gl.glEnd();

				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(p.getX(), p.getY(), p.getZ());
			gl.glVertex3d(list3.get(list3.size() - 1).getX(), list3.get(list3.size() - 1).getY(), list3.get(list3.size() - 1).getZ());
			gl.glVertex3d(list3.get(0).getX(), list3.get(0).getY(), list3.get(0).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			
			//cylinder
			ArrayList<IPoint3d> list1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> list2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				
				IPoint3d p1 = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray / 2.0, this.getVo().getY() + 1.8 * heightCone, this.getVo().getZ() + Math.sin(i) * ray / 2.0);
				p1 = this.translate(p1);
				p1 = this.rotate(p1);
				p1 = this.translateBack(p1);

				IPoint3d p2 = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray / 2.0, this.getVo().getY() + 2.0 * heightCone + heightCylinder, this.getVo().getZ() + Math.sin(i) * ray / 2.0);
				p2 = this.translate(p2);
				p2 = this.rotate(p2);
				p2 = this.translateBack(p2);

				list1.add(p1);
				list2.add(p2);
				
			}
					
			gl.glPushMatrix();
			gl.glPointSize(5);
			
//			this.getColor().getRGBColorComponents(colorsB);
//			gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
			gl.glColor3d(1.0, 0.25, 0.25);
			
			for (int i = 0; i < (list1.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					v3 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					v1 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					v2 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
										
				} else {
					v1 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					v2 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					v3 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
					 
				}
				
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				gl.glVertex3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ());
				gl.glVertex3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i).getX(), list2.get(i).getY(), list2.get(i).getZ());
							
				gl.glEnd();
						
				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(list2.get(list2.size() - 1).getX(), list2.get(list2.size() - 1).getY(), list2.get(list2.size() - 1).getZ());
			gl.glVertex3d(list2.get(0).getX(), list2.get(0).getY(), list2.get(0).getZ());
			gl.glVertex3d(list1.get(0).getX(), list1.get(0).getY(), list1.get(0).getZ());
			gl.glVertex3d(list1.get(list1.size() - 1).getX(), list1.get(list1.size() - 1).getY(), list1.get(list1.size() - 1).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			
			gl.glDisable(GL.GL_LIGHT0);      	// Enable Default Light
	        gl.glDisable(GL.GL_LIGHTING);		// Enable Lighting
	        gl.glDisable(GL.GL_COLOR_MATERIAL); 
		}

	}

	/**
	 * Inner class RZ.
	 */
	public static class RZ extends LoadDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 * @param m the matrix
		 */
		public RZ(IPoint3d vo, IView view, Object represents, IMatrix m) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
			this.setM(m);	
			this.setHeightCone(0.7 * ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
			this.setHeightCylinder(((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit());
		}


		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			double heightCone = this.getHeightCone();
			double heightCylinder = this.getHeightCylinder();
			double ray = 0.25 * delta;
			double precision = 10;

			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glColor3d(0.25, 0.25, 1.0);
			
			//cone
			ArrayList<IPoint3d> list = new ArrayList<IPoint3d>();
			
			if (this.getOrientation() > 0.0) {
				heightCone = -heightCone;
				heightCylinder = -heightCylinder;
			} 

			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				IPoint3d p = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray,  this.getVo().getY() + Math.sin(i) * ray, this.getVo().getZ() + heightCone);
				p = this.translate(p);
				p = this.rotate(p);
				p = this.translateBack(p);
				
				list.add(p);
			//	System.out.println("p:" + " x: " + list.get(list.size() - 1).getX() + " y : " + list.get(list.size() - 1).getY() + " z : " + list.get(list.size() - 1).getZ());
			}

			gl.glRenderMode(GL.GL_RENDER);
			
			gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glPushMatrix();
			gl.glPointSize(5);
			gl.glColor3d(0.25, 1.0, 0.25);

			for (int i = 0; i < (list.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					 v3 = new Vertex("", this.getVo());
					 v1 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
				} else {
					 v3 = new Vertex("", this.getVo());
					 v2 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ()));
					 v1 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ()));
				}
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				
				gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
				gl.glVertex3d(list.get(i).getX(), list.get(i).getY(), list.get(i).getZ());
				gl.glVertex3d(list.get(i + 1).getX(), list.get(i + 1).getY(), list.get(i + 1).getZ());
				gl.glEnd();

				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ());
			gl.glVertex3d(list.get(list.size() - 1).getX(), list.get(list.size() - 1).getY(), list.get(list.size() - 1).getZ());
			gl.glVertex3d(list.get(0).getX(), list.get(0).getY(), list.get(0).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			//cone2
			ArrayList<IPoint3d> list3 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				IPoint3d p = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray,  this.getVo().getY() + Math.sin(i) * ray, this.getVo().getZ() + 1.8 * heightCone);
				p = this.translate(p);
				p = this.rotate(p);
				p = this.translateBack(p);
				
				list3.add(p);
			//	System.out.println("p:" + " x: " + list.get(list.size() - 1).getX() + " y : " + list.get(list.size() - 1).getY() + " z : " + list.get(list.size() - 1).getZ());
			}
			
			IPoint3d p = new IPoint3d(this.getVo().getX(), this.getVo().getY(), this.getVo().getZ() + 0.8 * heightCone);
			p = this.translate(p);
			p = this.rotate(p);
			p = this.translateBack(p);
			
			gl.glRenderMode(GL.GL_RENDER);
			
			gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);
			
			gl.glPushMatrix();
			gl.glPointSize(5);
			gl.glColor3d(0.25, 1.0, 0.25);
			
			for (int i = 0; i < (list3.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					 v3 = new Vertex("", p);
					 v1 = new Vertex("", new IPoint3d(list3.get(i).getX(), list3.get(i).getY(), list3.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list3.get(i + 1).getX(), list3.get(i + 1).getY(), list3.get(i + 1).getZ()));
				} else {
					 v3 = new Vertex("", p);
					 v2 = new Vertex("", new IPoint3d(list3.get(i).getX(), list3.get(i).getY(), list3.get(i).getZ()));
					 v1 = new Vertex("", new IPoint3d(list3.get(i + 1).getX(), list3.get(i + 1).getY(), list3.get(i + 1).getZ()));
				}
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				
				gl.glVertex3d(p.getX(), p.getY(), p.getZ());
				gl.glVertex3d(list3.get(i).getX(), list3.get(i).getY(), list3.get(i).getZ());
				gl.glVertex3d(list3.get(i + 1).getX(), list3.get(i + 1).getY(), list3.get(i + 1).getZ());
				gl.glEnd();

				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(p.getX(), p.getY(), p.getZ());
			gl.glVertex3d(list3.get(list3.size() - 1).getX(), list3.get(list3.size() - 1).getY(), list3.get(list3.size() - 1).getZ());
			gl.glVertex3d(list3.get(0).getX(), list3.get(0).getY(), list3.get(0).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			//cylinder
			ArrayList<IPoint3d> list1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> list2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
				
				IPoint3d p1 = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray / 2.0, this.getVo().getY() + Math.sin(i) * ray / 2.0, this.getVo().getZ() + 1.8 * heightCone);
				p1 = this.translate(p1);
				p1 = this.rotate(p1);
				p1 = this.translateBack(p1);

				IPoint3d p2 = new IPoint3d(this.getVo().getX() + Math.cos(i) * ray / 2.0, this.getVo().getY() + Math.sin(i) * ray / 2.0, this.getVo().getZ() + 2.0 * heightCone + heightCylinder);
				p2 = this.translate(p2);
				p2 = this.rotate(p2);
				p2 = this.translateBack(p2);

				list1.add(p1);
				list2.add(p2);
				
			}
					
			gl.glPushMatrix();
			gl.glPointSize(5);
			gl.glColor3d(0.25, 1.0, 0.25);
			
			for (int i = 0; i < (list1.size() - 1); i++) {
				gl.glBegin(GL.GL_POLYGON);
				
				Vertex v1;
				Vertex v2;
				Vertex v3;
				
				if (this.getOrientation() > 0.0) {
					v3 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					v2 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					v1 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
										
				} else {
					 v1 = new Vertex("", new IPoint3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ()));
					 v2 = new Vertex("", new IPoint3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ()));
					 v3 = new Vertex("", new IPoint3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ()));
				}
				
				
				double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
				gl.glNormal3d(normal[0], normal[1], normal[2]);
				gl.glVertex3d(list1.get(i).getX(), list1.get(i).getY(), list1.get(i).getZ());
				gl.glVertex3d(list1.get(i + 1).getX(), list1.get(i + 1).getY(), list1.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i + 1).getX(), list2.get(i + 1).getY(), list2.get(i + 1).getZ());
				gl.glVertex3d(list2.get(i).getX(), list2.get(i).getY(), list2.get(i).getZ());
							
				gl.glEnd();
						
				gl.glFlush();
			}

			gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(list2.get(list2.size() - 1).getX(), list2.get(list2.size() - 1).getY(), list2.get(list2.size() - 1).getZ());
			gl.glVertex3d(list2.get(0).getX(), list2.get(0).getY(), list2.get(0).getZ());
			gl.glVertex3d(list1.get(0).getX(), list1.get(0).getY(), list1.get(0).getZ());
			gl.glVertex3d(list1.get(list1.size() - 1).getX(), list1.get(list1.size() - 1).getY(), list1.get(list1.size() - 1).getZ());
			gl.glEnd();

			gl.glPopMatrix();
			
			
			gl.glDisable(GL.GL_LIGHT0);      	// Enable Default Light
	        gl.glDisable(GL.GL_LIGHTING);		// Enable Lighting
	        gl.glDisable(GL.GL_COLOR_MATERIAL); 
		}
			

	}
	
	/** Transforms a point from global to local coordinate system.
	 * @param point A point in global coordinate system
	 * @return The point in global coordinate system.
	 */
	public IPoint3d rotate(IPoint3d point) {
		
		//System.out.println("p:" + " x: " + point.getX() + " y : " + point.getY() + " z : " + point.getZ());
		
		IPoint3d p = new IPoint3d(point.getX(), point.getY() , point.getZ());
		IVector pVector = p.toVector();
				
		IMatrix rot = new IMatrix(this.getM());
		rot.transpose();
		IVector temp = rot.mul(pVector);
				
		return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
	}
	
	/**
	 * Translates.
	 * 
	 * @param p p
	 * @return translated point
	 */
	protected IPoint3d translate(IPoint3d p) {
		IPoint3d pt = new IPoint3d(p.getX() - this.vo.getX(), p.getY() - this.vo.getY(), p.getZ() - this.vo.getZ());
		return pt;
	}

	

	/**
	 * Translates back.
	 * 
	 * @param p p
	 * @return back translated point
	 */
	protected IPoint3d translateBack(IPoint3d p) {
		IPoint3d pt = new IPoint3d(p.getX() + this.vo.getX(), p.getY() + this.vo.getY(), p.getZ() + this.vo.getZ());
		return pt;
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

	/**
	 * @return the heightCylinder
	 */
	public double getHeightCylinder() {
		return heightCylinder;
	}

	/**
	 * @param heightCylinder the heightCylinder to set
	 */
	public void setHeightCylinder(double heightCylinder) {
		this.heightCylinder = heightCylinder;
	}

	/**
	 * @return the heightCone
	 */
	public double getHeightCone() {
		return heightCone;
	}

	/**
	 * @param heightCone the heightCone to set
	 */
	public void setHeightCone(double heightCone) {
		this.heightCone = heightCone;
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
