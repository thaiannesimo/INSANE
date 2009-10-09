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
 * @author Debora Cordeiro, Carlos Belem
 * @since September 2009
 */
public abstract class ReleaseDraw extends Draw {

	private Edge e;
	private IMatrix m;
	private double[] angles;

	/**
	 * Inner class DXI - initial node.
	 */
	public static class DXI extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e edge
		 * @param view view
		 * @param represents represents
		 */
		public DXI(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			// computing the points of the circles
			ArrayList<IPoint3d> plistLeft1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistLeft2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistRight1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistRight2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < (2.0 * Math.PI); i += delta) {
				double x = vo.getX() + (delta / 9.0) * Math.cos(i);
				double y = vo.getY() + (delta / 9.0) * Math.sin(i);
				
				IPoint3d pLeft1 = new IPoint3d(x + (delta / 9.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() + delta / 3.0);
				IPoint3d pLeft2 = new IPoint3d(x + (delta / 9.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() - delta / 3.0);
				IPoint3d pCenter1 = new IPoint3d(x + (delta / 3.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() + delta / 3.0);
				IPoint3d pCenter2 = new IPoint3d(x + (delta / 3.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() - delta / 3.0);
				IPoint3d pRight1 = new IPoint3d(x + (5.0 * delta / 9.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() + delta / 3.0);
				IPoint3d pRight2 = new IPoint3d(x + (5.0 * delta / 9.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() - delta / 3.0);
					
				plistLeft1.add(this.toGlobalI(pLeft1, false));
				plistLeft2.add(this.toGlobalI(pLeft2, false));
				plistCenter1.add(this.toGlobalI(pCenter1, false));
				plistCenter2.add(this.toGlobalI(pCenter2, false));
				plistRight1.add(this.toGlobalI(pRight1, false));
				plistRight2.add(this.toGlobalI(pRight2, false));
			}
			
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 20.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 3.0), vo.getY() - delta / 20.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 3.0), vo.getY() - delta / 20.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 20.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() + delta / 3.0), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 3.0), vo.getY(), vo.getZ() + delta / 3.0), false);
			IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 3.0), vo.getY(), vo.getZ() - delta / 3.0), false);
			IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() - delta / 3.0), false);
			
			IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - (delta / 10.0) - (2.0 * delta / 9.0), vo.getZ() + delta / 3.0), false);
			IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 3.0), vo.getY() - (delta / 10.0) - (2.0 * delta / 9.0), vo.getZ() + delta / 3.0), false);
			IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 3.0), vo.getY() - (delta / 10.0) - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0), false);
			IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - (delta / 10.0) - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0), false);
			
			IPoint3d p12 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - (delta / 20.0) - (2.0 * delta / 9.0), vo.getZ() + delta / 3.0), false);
			IPoint3d p13 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 3.0), vo.getY() - (delta / 20.0) - (2.0 * delta / 9.0), vo.getZ() + delta / 3.0), false);
			IPoint3d p14 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 3.0), vo.getY() - (delta / 20.0) - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0), false);
			IPoint3d p15 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - (delta / 20.0) - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0), false);
			
			// drawing
			Color color1 = new Color(0.25f, 0.25f, 1.0f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);
			
			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);

			gl.glLineWidth(1.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// BOTTOM PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (left) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistLeft1.size(); i++) {
				gl.glVertex3d(plistLeft1.get(i).getX(), plistLeft1.get(i).getY(), plistLeft1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (left) - middle
			gl.glPushMatrix();
			IPoint3d aux1 = new IPoint3d(vo.getX() + (delta / 9.0), vo.getY() - (delta / 9.0) - (delta / 20.0), vo.getZ() - (delta / 3.0));
			gl.glTranslated(this.toGlobalI(aux1, false).getX(), this.toGlobalI(aux1, false).getY(), this.toGlobalI(aux1, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 1 (left) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistLeft2.size(); i++) {
				gl.glVertex3d(plistLeft2.get(i).getX(), plistLeft2.get(i).getY(), plistLeft2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 2 (center) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter1.size(); i++) {
				gl.glVertex3d(plistCenter1.get(i).getX(), plistCenter1.get(i).getY(), plistCenter1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();

			// cylinder 2 (center) - middle
			gl.glPushMatrix();
			IPoint3d aux2 = new IPoint3d(vo.getX() + (delta / 3.0), vo.getY() - (delta / 9.0) - (delta / 20.0), vo.getZ() - (delta / 3.0));
			gl.glTranslated(this.toGlobalI(aux2, false).getX(), this.toGlobalI(aux2, false).getY(), this.toGlobalI(aux2, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 2 (center) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter2.size(); i++) {
				gl.glVertex3d(plistCenter2.get(i).getX(), plistCenter2.get(i).getY(), plistCenter2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (right) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistRight1.size(); i++) {
				gl.glVertex3d(plistRight1.get(i).getX(), plistRight1.get(i).getY(), plistRight1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (right) - middle
			gl.glPushMatrix();
			IPoint3d aux3 = new IPoint3d(vo.getX() + (5.0 * delta / 9.0), vo.getY() - (delta / 9.0) - (delta / 20.0), vo.getZ() - (delta / 3.0));
			gl.glTranslated(this.toGlobalI(aux3, false).getX(), this.toGlobalI(aux3, false).getY(), this.toGlobalI(aux3, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 3 (right) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistRight2.size(); i++) {
				gl.glVertex3d(plistRight2.get(i).getX(), plistRight2.get(i).getY(), plistRight2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// TOP PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

	}

	/**
	 * Inner class DXF - final node.
	 */
	public static class DXF extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e edge
		 * @param view view
		 * @param represents represents
		 */
		public DXF(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			
			// origin point
			IPoint3d vo = this.getE().getVEnd().getCoords();
			
			// computing the points of this draw
			ArrayList<IPoint3d> plistLeft1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistLeft2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistRight1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistRight2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < (2.0 * Math.PI); i += delta) {
				double x = vo.getX() + (delta / 9.0) * Math.cos(i);
				double y = vo.getY() + (delta / 9.0) * Math.sin(i);
				
				IPoint3d pLeft1 = new IPoint3d(x - (delta / 9.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() + delta / 3.0);
				IPoint3d pLeft2 = new IPoint3d(x - (delta / 9.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() - delta / 3.0);
				IPoint3d pCenter1 = new IPoint3d(x - (delta / 3.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() + delta / 3.0);
				IPoint3d pCenter2 = new IPoint3d(x - (delta / 3.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() - delta / 3.0);
				IPoint3d pRight1 = new IPoint3d(x - (5.0 * delta / 9.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() + delta / 3.0);
				IPoint3d pRight2 = new IPoint3d(x - (5.0 * delta / 9.0), y - (delta / 9.0) - (delta / 20.0), vo.getZ() - delta / 3.0);
					
				plistLeft1.add(this.toGlobalF(pLeft1, false));
				plistLeft2.add(this.toGlobalF(pLeft2, false));
				plistCenter1.add(this.toGlobalF(pCenter1, false));
				plistCenter2.add(this.toGlobalF(pCenter2, false));
				plistRight1.add(this.toGlobalF(pRight1, false));
				plistRight2.add(this.toGlobalF(pRight2, false));
			}
			
			IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 20.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 3.0), vo.getY() - delta / 20.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 3.0), vo.getY() - delta / 20.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 20.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() + delta / 3.0), false);
			IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 3.0), vo.getY(), vo.getZ() + delta / 3.0), false);
			IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 3.0), vo.getY(), vo.getZ() - delta / 3.0), false);
			IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY(), vo.getZ() - delta / 3.0), false);
			
			IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - (delta / 10.0) - (2.0 * delta / 9.0), vo.getZ() + delta / 3.0), false);
			IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 3.0), vo.getY() - (delta / 10.0) - (2.0 * delta / 9.0), vo.getZ() + delta / 3.0), false);
			IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 3.0), vo.getY() - (delta / 10.0) - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0), false);
			IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - (delta / 10.0) - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0), false);
			
			IPoint3d p12 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - (delta / 20.0) - (2.0 * delta / 9.0), vo.getZ() + delta / 3.0), false);
			IPoint3d p13 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 3.0), vo.getY() - (delta / 20.0) - (2.0 * delta / 9.0), vo.getZ() + delta / 3.0), false);
			IPoint3d p14 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 3.0), vo.getY() - (delta / 20.0) - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0), false);
			IPoint3d p15 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - (delta / 20.0) - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0), false);
			
			// drawing
			Color color1 = new Color(0.25f, 0.25f, 1.0f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);
			
			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);
			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);

			gl.glLineWidth(1.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// BOTTOM PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (left) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistLeft1.size(); i++) {
				gl.glVertex3d(plistLeft1.get(i).getX(), plistLeft1.get(i).getY(), plistLeft1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (left) - middle
			gl.glPushMatrix();
			IPoint3d aux1 = new IPoint3d(vo.getX() - (delta / 9.0), vo.getY() - (delta / 9.0) - (delta / 20.0), vo.getZ() - (delta / 3.0));
			gl.glTranslated(this.toGlobalF(aux1, false).getX(), this.toGlobalF(aux1, false).getY(), this.toGlobalF(aux1, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 1 (left) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistLeft2.size(); i++) {
				gl.glVertex3d(plistLeft2.get(i).getX(), plistLeft2.get(i).getY(), plistLeft2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 2 (center) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter1.size(); i++) {
				gl.glVertex3d(plistCenter1.get(i).getX(), plistCenter1.get(i).getY(), plistCenter1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();

			// cylinder 2 (center) - middle
			gl.glPushMatrix();
			IPoint3d aux2 = new IPoint3d(vo.getX() - (delta / 3.0), vo.getY() - (delta / 9.0) - (delta / 20.0), vo.getZ() - (delta / 3.0));
			gl.glTranslated(this.toGlobalF(aux2, false).getX(), this.toGlobalF(aux2, false).getY(), this.toGlobalF(aux2, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 2 (center) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter2.size(); i++) {
				gl.glVertex3d(plistCenter2.get(i).getX(), plistCenter2.get(i).getY(), plistCenter2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (right) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistRight1.size(); i++) {
				gl.glVertex3d(plistRight1.get(i).getX(), plistRight1.get(i).getY(), plistRight1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (right) - middle
			gl.glPushMatrix();
			IPoint3d aux3 = new IPoint3d(vo.getX() - (5.0 * delta / 9.0), vo.getY() - (delta / 9.0) - (delta / 20.0), vo.getZ() - (delta / 3.0));
			gl.glTranslated(this.toGlobalF(aux3, false).getX(), this.toGlobalF(aux3, false).getY(), this.toGlobalF(aux3, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 3 (right) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistRight2.size(); i++) {
				gl.glVertex3d(plistRight2.get(i).getX(), plistRight2.get(i).getY(), plistRight2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// TOP PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

	}
	
	/**
	 * Inner class DYI - initial node.
	 */
	public static class DYI extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e edge
		 * @param view view
		 * @param represents represents
		 */
		public DYI(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			// computing the points of this draw
			ArrayList<IPoint3d> plistUp1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistUp2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistDown1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistDown2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < (2.0 * Math.PI); i += delta) {
				double x = (delta / 9.0) * Math.cos(i) + vo.getX();
				double y = (delta / 9.0) * Math.sin(i) + vo.getY();
				
				IPoint3d pUp1 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), y + (2.0 * delta / 9.0), vo.getZ() + delta / 3.0);
				IPoint3d pUp2 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), y + (2.0 * delta / 9.0), vo.getZ() - delta / 3.0);
				IPoint3d pCenter1 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), y, vo.getZ() + delta / 3.0);
				IPoint3d pCenter2 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), y, vo.getZ() - delta / 3.0);
				IPoint3d pDown1 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), y - (2.0 * delta / 9.0), vo.getZ() + delta / 3.0);
				IPoint3d pDown2 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), y - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0);
					
				plistUp1.add(this.toGlobalI(pUp1, false));
				plistUp2.add(this.toGlobalI(pUp2, false));
				plistCenter1.add(this.toGlobalI(pCenter1, false));
				plistCenter2.add(this.toGlobalI(pCenter2, false));
				plistDown1.add(this.toGlobalI(pDown1, false));
				plistDown2.add(this.toGlobalI(pDown2, false));
			}
			
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 10.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 10.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 10.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 10.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p12 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p13 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p14 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p15 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			// drawing
			Color color1 = new Color(1.0f, 0.25f, 0.25f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);
			
			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);

			gl.glLineWidth(1.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// BOTTOM PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (up) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistUp1.size(); i++) {
				gl.glVertex3d(plistUp1.get(i).getX(), plistUp1.get(i).getY(), plistUp1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (up) - middle
			gl.glPushMatrix();
			IPoint3d aux1 = new IPoint3d(vo.getX() + (delta / 9.0) + (delta / 20.0), vo.getY() + (2.0 * delta / 9.0), vo.getZ() - delta / 3.0);
			gl.glTranslated(this.toGlobalI(aux1, false).getX(), this.toGlobalI(aux1, false).getY(), this.toGlobalI(aux1, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 1 (up) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistUp2.size(); i++) {
				gl.glVertex3d(plistUp2.get(i).getX(), plistUp2.get(i).getY(), plistUp2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 2 (center) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter1.size(); i++) {
				gl.glVertex3d(plistCenter1.get(i).getX(), plistCenter1.get(i).getY(), plistCenter1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();

			// cylinder 2 (center) - middle
			gl.glPushMatrix();
			IPoint3d aux2 = new IPoint3d(vo.getX() + (delta / 9.0) + (delta / 20.0), vo.getY(), vo.getZ() - delta / 3.0);
			gl.glTranslated(this.toGlobalI(aux2, false).getX(), this.toGlobalI(aux2, false).getY(), this.toGlobalI(aux2, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 2 (center) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter2.size(); i++) {
				gl.glVertex3d(plistCenter2.get(i).getX(), plistCenter2.get(i).getY(), plistCenter2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (down) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistDown1.size(); i++) {
				gl.glVertex3d(plistDown1.get(i).getX(), plistDown1.get(i).getY(), plistDown1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (down) - middle
			gl.glPushMatrix();
			IPoint3d aux3 = new IPoint3d(vo.getX() + (delta / 9.0) + (delta / 20.0), vo.getY() - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0);
			gl.glTranslated(this.toGlobalI(aux3, false).getX(), this.toGlobalI(aux3, false).getY(), this.toGlobalI(aux3, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 3 (down) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistDown2.size(); i++) {
				gl.glVertex3d(plistDown2.get(i).getX(), plistDown2.get(i).getY(), plistDown2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// TOP PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

	}
	
	/**
	 * Inner class DYF - final node.
	 */
	public static class DYF extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e edge
		 * @param view view
		 * @param represents represents
		 */
		public DYF(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			
			// origin point
			IPoint3d vo = this.getE().getVEnd().getCoords();
			
			// computing the points of this draw
			ArrayList<IPoint3d> plistUp1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistUp2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistDown1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistDown2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < (2.0 * Math.PI); i += delta) {
				double x = (delta / 9.0) * Math.cos(i) + vo.getX();
				double y = (delta / 9.0) * Math.sin(i) + vo.getY();
				
				IPoint3d pUp1 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), y + (2.0 * delta / 9.0), vo.getZ() + delta / 3.0);
				IPoint3d pUp2 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), y + (2.0 * delta / 9.0), vo.getZ() - delta / 3.0);
				IPoint3d pCenter1 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), y, vo.getZ() + delta / 3.0);
				IPoint3d pCenter2 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), y, vo.getZ() - delta / 3.0);
				IPoint3d pDown1 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), y - (2.0 * delta / 9.0), vo.getZ() + delta / 3.0);
				IPoint3d pDown2 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), y - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0);
					
				plistUp1.add(this.toGlobalF(pUp1, false));
				plistUp2.add(this.toGlobalF(pUp2, false));
				plistCenter1.add(this.toGlobalF(pCenter1, false));
				plistCenter2.add(this.toGlobalF(pCenter2, false));
				plistDown1.add(this.toGlobalF(pDown1, false));
				plistDown2.add(this.toGlobalF(pDown2, false));
			}
			
			IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 10.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 10.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 10.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 10.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p12 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p13 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p14 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p15 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			// drawing
			Color color1 = new Color(1.0f, 0.25f, 0.25f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);
			
			GLU glu = new GLU();
			gl.glEnable(GL.GL_LIGHT0);
			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);

			gl.glLineWidth(1.0f);
			
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);
			// BOTTOM PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (up) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistUp1.size(); i++) {
				gl.glVertex3d(plistUp1.get(i).getX(), plistUp1.get(i).getY(), plistUp1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (up) - middle
			gl.glPushMatrix();
			IPoint3d aux1 = new IPoint3d(vo.getX() - (delta / 9.0) - (delta / 20.0), vo.getY() + (2.0 * delta / 9.0), vo.getZ() - delta / 3.0);
			gl.glTranslated(this.toGlobalF(aux1, false).getX(), this.toGlobalF(aux1, false).getY(), this.toGlobalF(aux1, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 1 (up) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistUp2.size(); i++) {
				gl.glVertex3d(plistUp2.get(i).getX(), plistUp2.get(i).getY(), plistUp2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 2 (center) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter1.size(); i++) {
				gl.glVertex3d(plistCenter1.get(i).getX(), plistCenter1.get(i).getY(), plistCenter1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();

			// cylinder 2 (center) - middle
			gl.glPushMatrix();
			IPoint3d aux2 = new IPoint3d(vo.getX() - (delta / 9.0) - (delta / 20.0), vo.getY(), vo.getZ() - delta / 3.0);
			gl.glTranslated(this.toGlobalF(aux2, false).getX(), this.toGlobalF(aux2, false).getY(), this.toGlobalF(aux2, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 2 (center) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter2.size(); i++) {
				gl.glVertex3d(plistCenter2.get(i).getX(), plistCenter2.get(i).getY(), plistCenter2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (down) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistDown1.size(); i++) {
				gl.glVertex3d(plistDown1.get(i).getX(), plistDown1.get(i).getY(), plistDown1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (down) - middle
			gl.glPushMatrix();
			IPoint3d aux3 = new IPoint3d(vo.getX() - (delta / 9.0) - (delta / 20.0), vo.getY() - (2.0 * delta / 9.0), vo.getZ() - delta / 3.0);
			gl.glTranslated(this.toGlobalF(aux3, false).getX(), this.toGlobalF(aux3, false).getY(), this.toGlobalF(aux3, false).getZ());
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 3 (down) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistDown2.size(); i++) {
				gl.glVertex3d(plistDown2.get(i).getX(), plistDown2.get(i).getY(), plistDown2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// TOP PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

	}

	/**
	 * Inner class DZI - initial node.
	 */
	public static class DZI extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e edge
		 * @param view view
		 * @param represents represents
		 */
		public DZI(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			
			// origin point
			IPoint3d vo = this.getE().getVStart().getCoords();
			
			// computing the points of this draw
			ArrayList<IPoint3d> plistFront1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistFront2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistBack1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistBack2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < (2.0 * Math.PI); i += delta) {
				double x = (delta / 9.0) * Math.cos(i) + vo.getX();
				double z = (delta / 9.0) * Math.sin(i) + vo.getZ();
				
				IPoint3d pFront1 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), vo.getY() + (delta / 3.0), z + (2.0 * delta / 9.0));
				IPoint3d pFront2 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), vo.getY() - (delta / 3.0), z + (2.0 * delta / 9.0));
				IPoint3d pCenter1 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), vo.getY() + (delta / 3.0), z);
				IPoint3d pCenter2 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), vo.getY() - (delta / 3.0), z);
				IPoint3d pBack1 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), vo.getY() + (delta / 3.0), z - (2.0 * delta / 9.0));
				IPoint3d pBack2 = new IPoint3d(x + (delta / 9.0) + (delta / 20.0), vo.getY() - (delta / 3.0), z - (2.0 * delta / 9.0));
					
				plistFront1.add(this.toGlobalI(pFront1, false));
				plistFront2.add(this.toGlobalI(pFront2, false));
				plistCenter1.add(this.toGlobalI(pCenter1, false));
				plistCenter2.add(this.toGlobalI(pCenter2, false));
				plistBack1.add(this.toGlobalI(pBack1, false));
				plistBack2.add(this.toGlobalI(pBack2, false));
			}
			
			IPoint3d p0 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p1 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p2 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p3 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p4 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 10.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p5 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 10.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p6 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 10.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p7 = this.toGlobalI(new IPoint3d(vo.getX() + (2.0 * delta / 9.0) + delta / 10.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p8 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p9 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p10 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p11 = this.toGlobalI(new IPoint3d(vo.getX(), vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p12 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p13 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p14 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p15 = this.toGlobalI(new IPoint3d(vo.getX() + delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			// drawing
			Color color1 = new Color(0.25f, 1.0f, 0.25f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);
			
			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);

			gl.glLineWidth(1.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// BOTTOM PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (front) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistFront1.size(); i++) {
				gl.glVertex3d(plistFront1.get(i).getX(), plistFront1.get(i).getY(), plistFront1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (front) - middle
			gl.glPushMatrix();
			IPoint3d aux1 = new IPoint3d(vo.getX() + (delta / 9.0) + (delta / 20.0), vo.getY() - (delta / 3.0), vo.getZ() + (2.0 * delta / 9.0));
			gl.glTranslated(this.toGlobalI(aux1, false).getX(), this.toGlobalI(aux1, false).getY(), this.toGlobalI(aux1, false).getZ());
			gl.glRotated(90.0, -1.0, 0.0, 0.0);
			gl.glRotated((this.getAngles()[2] * 180) / (Math.PI), 0.0, -1.0, 0.0);
			if ((this.getAngles()[2] == 0) && (this.getE().getVStart().getCoords().getX() > this.getE().getVEnd().getCoords().getX())) {
				gl.glRotated(180, 0.0, 1.0, 0.0);
			}
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 1 (front) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistFront2.size(); i++) {
				gl.glVertex3d(plistFront2.get(i).getX(), plistFront2.get(i).getY(), plistFront2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 2 (center) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter1.size(); i++) {
				gl.glVertex3d(plistCenter1.get(i).getX(), plistCenter1.get(i).getY(), plistCenter1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();

			// cylinder 2 (center) - middle
			gl.glPushMatrix();
			IPoint3d aux2 = new IPoint3d(vo.getX() + (delta / 9.0) + (delta / 20.0), vo.getY() - (delta / 3.0), vo.getZ());
			gl.glTranslated(this.toGlobalI(aux2, false).getX(), this.toGlobalI(aux2, false).getY(), this.toGlobalI(aux2, false).getZ());
			gl.glRotated(90.0, -1.0, 0.0, 0.0);
			gl.glRotated((this.getAngles()[2] * 180) / (Math.PI), 0.0, -1.0, 0.0);
			if ((this.getAngles()[2] == 0) && (this.getE().getVStart().getCoords().getX() > this.getE().getVEnd().getCoords().getX())) {
				gl.glRotated(180, 0.0, 1.0, 0.0);
			}
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 2 (center) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter2.size(); i++) {
				gl.glVertex3d(plistCenter2.get(i).getX(), plistCenter2.get(i).getY(), plistCenter2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (back) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistBack1.size(); i++) {
				gl.glVertex3d(plistBack1.get(i).getX(), plistBack1.get(i).getY(), plistBack1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (back) - middle
			gl.glPushMatrix();
			IPoint3d aux3 = new IPoint3d(vo.getX() + (delta / 9.0) + (delta / 20.0), vo.getY() - (delta / 3.0), vo.getZ() - (2.0 * delta / 9.0));
			gl.glTranslated(this.toGlobalI(aux3, false).getX(), this.toGlobalI(aux3, false).getY(), this.toGlobalI(aux3, false).getZ());
			gl.glRotated(90.0, -1.0, 0.0, 0.0);
			gl.glRotated((this.getAngles()[2] * 180) / (Math.PI), 0.0, -1.0, 0.0);
			if ((this.getAngles()[2] == 0) && (this.getE().getVStart().getCoords().getX() > this.getE().getVEnd().getCoords().getX())) {
				gl.glRotated(180, 0.0, 1.0, 0.0);
			}
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 3 (back) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistBack2.size(); i++) {
				gl.glVertex3d(plistBack2.get(i).getX(), plistBack2.get(i).getY(), plistBack2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// TOP PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

	}
	
	/**
	 * Inner class DZF - final node.
	 */
	public static class DZF extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e edge
		 * @param view view
		 * @param represents represents
		 */
		public DZF(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			
			// origin point
			IPoint3d vo = this.getE().getVEnd().getCoords();
			
			// computing the points of this draw
			ArrayList<IPoint3d> plistFront1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistFront2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistCenter2 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistBack1 = new ArrayList<IPoint3d>();
			ArrayList<IPoint3d> plistBack2 = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < (2.0 * Math.PI); i += delta) {
				double x = (delta / 9.0) * Math.cos(i) + vo.getX();
				double z = (delta / 9.0) * Math.sin(i) + vo.getZ();
				
				IPoint3d pFront1 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), vo.getY() + (delta / 3.0), z + (2.0 * delta / 9.0));
				IPoint3d pFront2 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), vo.getY() - (delta / 3.0), z + (2.0 * delta / 9.0));
				IPoint3d pCenter1 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), vo.getY() + (delta / 3.0), z);
				IPoint3d pCenter2 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), vo.getY() - (delta / 3.0), z);
				IPoint3d pBack1 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), vo.getY() + (delta / 3.0), z - (2.0 * delta / 9.0));
				IPoint3d pBack2 = new IPoint3d(x - (delta / 9.0) - (delta / 20.0), vo.getY() - (delta / 3.0), z - (2.0 * delta / 9.0));
					
				plistFront1.add(this.toGlobalF(pFront1, false));
				plistFront2.add(this.toGlobalF(pFront2, false));
				plistCenter1.add(this.toGlobalF(pCenter1, false));
				plistCenter2.add(this.toGlobalF(pCenter2, false));
				plistBack1.add(this.toGlobalF(pBack1, false));
				plistBack2.add(this.toGlobalF(pBack2, false));
			}
			
			IPoint3d p0 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p1 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p2 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p3 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p4 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 10.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p5 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 10.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p6 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 10.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p7 = this.toGlobalF(new IPoint3d(vo.getX() - (2.0 * delta / 9.0) - delta / 10.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p8 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p9 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p10 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p11 = this.toGlobalF(new IPoint3d(vo.getX(), vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			IPoint3d p12 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p13 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() + delta / 3.0), false);
			IPoint3d p14 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 20.0, vo.getY() - delta / 3.0, vo.getZ() - delta / 3.0), false);
			IPoint3d p15 = this.toGlobalF(new IPoint3d(vo.getX() - delta / 20.0, vo.getY() + delta / 3.0, vo.getZ() - delta / 3.0), false);
			
			// drawing
			Color color1 = new Color(0.25f, 1.0f, 0.25f);
			float[] colors1 = new float[3];
			color1.getRGBColorComponents(colors1);
			
			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);

			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);

			gl.glLineWidth(1.0f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			
			// BOTTOM PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p8.getX(), p8.getY(), p8.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (front) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistFront1.size(); i++) {
				gl.glVertex3d(plistFront1.get(i).getX(), plistFront1.get(i).getY(), plistFront1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 1 (front) - middle
			gl.glPushMatrix();
			IPoint3d aux1 = new IPoint3d(vo.getX() - (delta / 9.0) - (delta / 20.0), vo.getY() - (delta / 3.0), vo.getZ() + (2.0 * delta / 9.0));
			gl.glTranslated(this.toGlobalF(aux1, false).getX(), this.toGlobalF(aux1, false).getY(), this.toGlobalF(aux1, false).getZ());
			gl.glRotated(90.0, -1.0, 0.0, 0.0);
			gl.glRotated((this.getAngles()[2] * 180) / (Math.PI), 0.0, -1.0, 0.0);
			if ((this.getAngles()[2] == 0) && (this.getE().getVStart().getCoords().getX() > this.getE().getVEnd().getCoords().getX())) {
				gl.glRotated(180, 0.0, 1.0, 0.0);
			}
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 1 (front) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistFront2.size(); i++) {
				gl.glVertex3d(plistFront2.get(i).getX(), plistFront2.get(i).getY(), plistFront2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 2 (center) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter1.size(); i++) {
				gl.glVertex3d(plistCenter1.get(i).getX(), plistCenter1.get(i).getY(), plistCenter1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();

			// cylinder 2 (center) - middle
			gl.glPushMatrix();
			IPoint3d aux2 = new IPoint3d(vo.getX() - (delta / 9.0) - (delta / 20.0), vo.getY() - (delta / 3.0), vo.getZ());
			gl.glTranslated(this.toGlobalF(aux2, false).getX(), this.toGlobalF(aux2, false).getY(), this.toGlobalF(aux2, false).getZ());
			gl.glRotated(90.0, -1.0, 0.0, 0.0);
			gl.glRotated((this.getAngles()[2] * 180) / (Math.PI), 0.0, -1.0, 0.0);
			if ((this.getAngles()[2] == 0) && (this.getE().getVStart().getCoords().getX() > this.getE().getVEnd().getCoords().getX())) {
				gl.glRotated(180, 0.0, 1.0, 0.0);
			}
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 2 (center) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistCenter2.size(); i++) {
				gl.glVertex3d(plistCenter2.get(i).getX(), plistCenter2.get(i).getY(), plistCenter2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (back) - cap 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistBack1.size(); i++) {
				gl.glVertex3d(plistBack1.get(i).getX(), plistBack1.get(i).getY(), plistBack1.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// cylinder 3 (back) - middle
			gl.glPushMatrix();
			IPoint3d aux3 = new IPoint3d(vo.getX() - (delta / 9.0) - (delta / 20.0), vo.getY() - (delta / 3.0), vo.getZ() - (2.0 * delta / 9.0));
			gl.glTranslated(this.toGlobalF(aux3, false).getX(), this.toGlobalF(aux3, false).getY(), this.toGlobalF(aux3, false).getZ());
			gl.glRotated(90.0, -1.0, 0.0, 0.0);
			gl.glRotated((this.getAngles()[2] * 180) / (Math.PI), 0.0, -1.0, 0.0);
			if ((this.getAngles()[2] == 0) && (this.getE().getVStart().getCoords().getX() > this.getE().getVEnd().getCoords().getX())) {
				gl.glRotated(180, 0.0, 1.0, 0.0);
			}
			glu.gluCylinder(quadric, delta / 9.0, delta / 9.0, 2.0 * delta / 3.0, 12, 3);
			gl.glPopMatrix();
			
			// cylinder 3 (back) - cap 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			for (int i = 0; i < plistBack2.size(); i++) {
				gl.glVertex3d(plistBack2.get(i).getX(), plistBack2.get(i).getY(), plistBack2.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
			
			// TOP PLANE
			// base 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// base 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0], colors1[1], colors1[2], 1.0f);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p1.getX(), p1.getY(), p1.getZ());
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glVertex3d(p5.getX(), p5.getY(), p5.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p2.getX(), p2.getY(), p2.getZ());
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glVertex3d(p6.getX(), p6.getY(), p6.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors1[0] + 0.25f, colors1[1] + 0.25f, colors1[2], 1.0f);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors1[0], colors1[1], colors1[2]);
			gl.glVertex3d(p3.getX(), p3.getY(), p3.getZ());
			gl.glVertex3d(p0.getX(), p0.getY(), p0.getZ());
			gl.glVertex3d(p4.getX(), p4.getY(), p4.getZ());
			gl.glVertex3d(p7.getX(), p7.getY(), p7.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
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
				plist.add(this.toGlobalI(p, true));
				plist2.add(this.toGlobalI(new IPoint3d(vo.getX() + 2 * d, y, z), true));

			}
						
			Color color = new Color(0.0f, 0.0f, 1.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);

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
			IPoint3d aux2 = this.toGlobalI(new IPoint3d(this.getE().getVStart().getCoords().getX() - 2 * delta / 3.0, this.getE().getVStart().getCoords().getY(), this.getE().getVStart().getCoords().getZ()), true);
			gl.glTranslated(aux.getX(), aux.getY(), aux.getZ());

	
			if ((vo.getX() >= this.getE().getVEnd().getCoords().getX())) {
				gl.glTranslated(aux2.getX() - aux.getX(), aux2.getY() - aux.getY(), aux2.getZ() - aux.getZ());
			} else {
				gl.glTranslated(aux.getX() - aux2.getX(), aux.getY() - aux2.getY(), aux.getZ() - aux2.getZ());
			}

			if ((this.getAngles()[2] == 0.0) && ((vo.getX() > this.getE().getVEnd().getCoords().getX()))) {
				gl.glRotated(90.0, 0.0, 1.0, 0.0);
			} else {
				gl.glRotated(270.0, 0.0, 1.0, 0.0);
			}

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
			ArrayList<IPoint3d> plist2 = new ArrayList<IPoint3d>();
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
				plist.add(this.toGlobalF(p, true));
				plist2.add(this.toGlobalF(new IPoint3d(vo.getX() + 2 * d, y, z), true));
			}
						
			Color color = new Color(0.0f, 0.0f, 1.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);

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
				gl.glVertex3d(plist2.get(i).getX(), plist2.get(i).getY(), plist2.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();	
			
			//Cylinder
			gl.glPushMatrix();
			IPoint3d aux = new IPoint3d(this.getE().getVEnd().getCoords().getX(), this.getE().getVEnd().getCoords().getY(), this.getE().getVEnd().getCoords().getZ());
			gl.glTranslated(aux.getX(), aux.getY(), aux.getZ());
			
			if (this.getAngles()[2] == 0.0) {
				if (d > 0.0) {
					gl.glRotated(90.0, 0.0, 1.0, 0.0);
				} else {
					gl.glRotated(270.0, 0.0, 1.0, 0.0);
				}
				
			} else {
				gl.glRotated(270.0, 0.0, 1.0, 0.0);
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
			ArrayList<IPoint3d> plist2 = new ArrayList<IPoint3d>();
			for (double i = 0; i < 2 * Math.PI; i += delta) {
				double x = delta / 3.0 * Math.cos(i) + vo.getX();
				double z = delta / 3.0 * Math.sin(i) + vo.getZ();
				IPoint3d p;
				p = new IPoint3d(x + d, vo.getY() + delta / 3.0, -z);
				plist.add(this.toGlobalI(p, true));
				plist2.add(this.toGlobalI(new IPoint3d(x + d, vo.getY() - delta / 3.0, -z), true));
			}

			Color color = new Color(1.0f, 0.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);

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
				gl.glVertex3d(plist2.get(i).getX(), plist2.get(i).getY(), plist2.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();

			// Cylinder
			gl.glPushMatrix();
			IPoint3d aux;

			if ((this.getAngles()[2] == 0.0) && (d < 0.0)) {
				aux = new IPoint3d(this.getE().getVStart().getCoords().getX() + d, this.getE().getVStart().getCoords().getY() + d, this.getE().getVStart().getCoords().getZ());
			} else {
				aux = new IPoint3d(this.getE().getVStart().getCoords().getX() + d, this.getE().getVStart().getCoords().getY() - d, this.getE().getVStart().getCoords().getZ());
			}
			gl.glTranslated(this.toGlobalI(aux, true).getX(), this.toGlobalI(aux, true).getY(), this.toGlobalI(aux, true).getZ());
			gl.glRotated(270.0, 1.0, 0.0, 0.0);
			gl.glRotated(-this.getAngles()[2] * 180 / Math.PI, 0.0, 1.0, 0.0);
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
			ArrayList<IPoint3d> plist2 = new ArrayList<IPoint3d>();
			for (double i = 0; i < 2 * Math.PI; i += delta) {
				double x = delta / 3.0 * Math.cos(i) + vo.getX();
				double z = delta / 3.0 * Math.sin(i) + vo.getZ();
				plist.add(this.toGlobalF(new IPoint3d(x + d, vo.getY() + delta / 3.0, -z), true));
				plist2.add(this.toGlobalF(new IPoint3d(x + d, vo.getY() - delta / 3.0, -z), true));

			}

			Color color = new Color(1.0f, 0.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);
			GLUquadric quadric = glu.gluNewQuadric();
			glu.gluQuadricTexture(quadric, true);
						
			gl.glLineWidth(0.5f);
			
			// circles
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY() , plist.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();

			gl.glBegin(GL.GL_POLYGON);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist2.get(i).getX(), plist2.get(i).getY(), plist2.get(i).getZ());
			}

			gl.glEnd();
			gl.glFlush();	
			
			//Cylinder
			gl.glPushMatrix();
			IPoint3d aux;
			if ((this.getAngles()[2] == 0.0) && (d > 0.0)) {
				aux = new IPoint3d(this.getE().getVEnd().getCoords().getX() + d, this.getE().getVEnd().getCoords().getY() - d, this.getE().getVEnd().getCoords().getZ());
			} else {
				aux = new IPoint3d(this.getE().getVEnd().getCoords().getX() + d, this.getE().getVEnd().getCoords().getY() + d, this.getE().getVEnd().getCoords().getZ());
			}
			
			gl.glTranslated(this.toGlobalF(aux, true).getX(), this.toGlobalF(aux, true).getY() , this.toGlobalF(aux, true).getZ());
			gl.glRotated(270.0, 1.0, 0.0, 0.0);
			gl.glRotated(-this.getAngles()[2] * 180 / Math.PI, 0.0, 1.0, 0.0);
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
				plist1.add(this.toGlobalI(p, true));
			}

			Color color = new Color(0.0f, 1.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			
			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);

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
			gl.glTranslated(this.toGlobalI(aux, true).getX(), this.toGlobalI(aux, true).getY(), this.toGlobalI(aux, true).getZ() - delta / 3.0); 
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
				plist.add(this.toGlobalF(p, true));
			}
							
			Color color = new Color(0.0f, 1.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);
			
			GLU glu = new GLU();
//			gl.glEnable(GL.GL_LIGHT0);
//			gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//			gl.glEnable(GL.GL_COLOR_MATERIAL);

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
			gl.glTranslated(this.toGlobalF(aux, true).getX(), this.toGlobalF(aux, true).getY(), this.toGlobalF(aux, true).getZ() - delta / 3.0); 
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
	 * @param r A boolean to an extra rotation
	 * @return The point in global coordinate system.
	 */
	public IPoint3d toGlobalI(IPoint3d point, boolean r) {
			
		IPoint3d p = new IPoint3d(point.getX(), point.getY() , point.getZ());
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
	
	/** Transforms a point from local to global coordinate system.
	 * @param point A point in local coordinate system
	 * @param r A boolean to an extra rotation
	 * @return The point in global coordinate system.
	 */
	public IPoint3d toGlobalF(IPoint3d point, boolean r) {
			
		IPoint3d p = new IPoint3d(point.getX(), point.getY() , point.getZ());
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
	
}
