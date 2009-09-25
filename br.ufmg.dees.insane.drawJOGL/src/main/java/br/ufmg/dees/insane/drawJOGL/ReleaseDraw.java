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

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Debora Cordeiro
 * @since September 2009
 */
public abstract class ReleaseDraw extends Draw {

	private Edge e;

	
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
	public static class RX extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param e e
		 * @param view view
		 * @param represents represents
		 */
		public RX(Edge e, IView view, Object represents) {
			this.setE(e);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			// delta value;
			double delta = ((IViewJOGL) this.getView()).getViewStateJOGL().getGeneralVisualizable().getDrawUnit();
			
			// computing the points of this draw
			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
			


			IPoint3d pLast = plist.get(plist.size() - 1);

			IPoint3d pf = new IPoint3d(pLast.getX(), pLast.getY(), pLast.getZ() + delta / 6.0);
			plist.add(pf);

			IPoint3d p9 = new IPoint3d(pf.getX() + delta / 3.0, pf.getY() - delta / 3.0, pf.getZ());
			IPoint3d p10 = new IPoint3d(pf.getX() + delta / 3.0, pf.getY() + delta / 3.0, pf.getZ());
			IPoint3d p11 = new IPoint3d(pf.getX() - delta / 3.0, pf.getY() + delta / 3.0, pf.getZ());
			IPoint3d p12 = new IPoint3d(pf.getX() - delta / 3.0, pf.getY() - delta / 3.0, pf.getZ());

			IPoint3d p13 = new IPoint3d(pf.getX() + delta / 3.0, pf.getY() - delta / 3.0, pf.getZ() + 0.5 * delta / 3.0);
			IPoint3d p14 = new IPoint3d(pf.getX() + delta / 3., pf.getY() + delta / 3.0, pf.getZ() + 0.5 * delta / 3.00);
			IPoint3d p15 = new IPoint3d(pf.getX() - delta / 3.0, pf.getY() + delta / 3.0, pf.getZ() + 0.5 * delta / 3.0);
			IPoint3d p16 = new IPoint3d(pf.getX() - delta / 3.0, pf.getY() - delta / 3.0, pf.getZ() + 0.5 * delta / 3.0);

			Color color = new Color(0.0f, 1.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			gl.glLineWidth(0.5f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
						
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}
						
			gl.glEnd();
			gl.glFlush();
			
			// bottom
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0] + 0.25f, colors[1] + 0.25f, colors[2], 1.0f);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// bottom
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0], colors[1], colors[2], 1.0f);
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p16.getX(), p16.getY(), p16.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p16.getX(), p16.getY(), p16.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 1
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0] + 0.25f, colors[1] + 0.25f, colors[2], 1.0f);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 2
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0] + 0.25f, colors[1] + 0.25f, colors[2], 1.0f);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p10.getX(), p10.getY(), p10.getZ());
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glVertex3d(p14.getX(), p14.getY(), p14.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side3
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0] + 0.25f, colors[1] + 0.25f, colors[2], 1.0f);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p16.getX(), p16.getY(), p16.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p11.getX(), p11.getY(), p11.getZ());
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p16.getX(), p16.getY(), p16.getZ());
			gl.glVertex3d(p15.getX(), p15.getY(), p15.getZ());
			gl.glEnd();
			gl.glFlush();
			
			// side 4
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0] + 0.25f, colors[1] + 0.25f, colors[2], 1.0f);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p16.getX(), p16.getY(), p16.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glBegin(GL.GL_LINE_LOOP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			gl.glVertex3d(p12.getX(), p12.getY(), p12.getZ());
			gl.glVertex3d(p9.getX(), p9.getY(), p9.getZ());
			gl.glVertex3d(p13.getX(), p13.getY(), p13.getZ());
			gl.glVertex3d(p16.getX(), p16.getY(), p16.getZ());
			gl.glEnd();
			gl.glFlush();
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

	}

	/**
	 * Inner class RY.
	 */
	public static class RY extends ReleaseDraw {

		/**
		 * Constructor.
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public RY(IPoint3d vo, IView view, Object represents) {
		
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(GL gl) {
			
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
						
			ArrayList<IPoint3d> plist = new ArrayList<IPoint3d>();
			
			for (double i = 0; i < 10; i += delta) {
				double x = delta / 3.0 * Math.cos(i) + vo.getX();
				double y = delta / 3.0 * Math.sin(i) + vo.getY();
				IPoint3d p;
				if (vo.getX() < this.getE().getVEnd().getCoords().getX()) {
					p = new IPoint3d(x + delta / 3.0, y, vo.getZ());
				} else {
					p = new IPoint3d(x - delta / 3.0, y, vo.getZ());
				}

				plist.add(p);

			}
						
			Color color = new Color(0.0f, 1.0f, 0.0f);
			float[] colors = new float[3];
			color.getRGBColorComponents(colors);

			gl.glLineWidth(0.5f);
			
			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
						
			gl.glBegin(GL.GL_LINE_STRIP);
			gl.glColor3f(colors[0], colors[1], colors[2]);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}
						
			gl.glEnd();
			gl.glFlush();
			
			// bottom
			gl.glBegin(GL.GL_POLYGON);
			gl.glColor4f(colors[0] - 0.1f, colors[1] - 0.1f, colors[2], 1.0f);
			for (int i = 0; i < plist.size(); i++) {
				gl.glVertex3d(plist.get(i).getX(), plist.get(i).getY(), plist.get(i).getZ());
			}
			gl.glEnd();
			gl.glFlush();
		
	
			
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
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

}
