/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2006
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.dees.ufmg.br/insane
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
 *
 */

package br.ufmg.dees.insane.draw;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.Vector;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since	April 2004
 */
public abstract class NodalLoadDraw extends Draw{
	
//	*******************************************************************************	

	public static class X extends NodalLoadDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point paux;
		
		public X(ArrayList<Point> points) {
			this(points.get(0));
			this.p0 = points.get(0);
			this.p1 = points.get(1);
			this.p2 = points.get(2);
			this.p3 = points.get(3);
			this.p4 = points.get(4);
			this.p5 = points.get(5);
			this.paux = points.get(6);
		}
		
		public X(Point loc) {
			this(loc, null);
		}
		
		public X(Point loc, Object represents) {
			this.setLocation(loc);
			this.setRepresents(represents);
		}        
		
		@Override
		public Vector<Object> getShapes() {
			return null;
		}
		
		
		/**
		 * Draws in a given Graphics.
		 * @see   java.awt.Graphics
		 */
		@Override
		public void draw(Graphics2D g2) {
			int[] x1 = {p1.x,p2.x,p4.x};
			int[] y1 = {p1.y,p2.y,p4.y};
			int[] x2 = {p1.x,p4.x,p3.x};
			int[] y2 = {p1.y,p4.y,p3.y};
			int[] x3 = {p1.x,p3.x,p5.x};
			int[] y3 = {p1.y,p3.y,p5.y};
			int[] x4 = {p1.x,p5.x,p2.x};
			int[] y4 = {p1.y,p5.y,p2.y};
			int[] x5 = {p2.x,p4.x,p3.x,p5.x};
			int[] y5 = {p2.y,p4.y,p3.y,p5.y};
			Shape s1 = new Polygon(x1,y1,3);
			Shape s2 = new Polygon(x2,y2,3);
			Shape s3 = new Polygon(x3,y3,3);
			Shape s4 = new Polygon(x4,y4,3);
			Shape s5 = new Polygon(x5,y5,4);
			
			Color temp = g2.getColor();
			Color blue = new Color(0.0f,0.0f,0.4f,0.4f);
			g2.setColor(blue);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);
			blue = new Color(0.0f,0.0f,0.7f);
			g2.setColor(blue);
			
			Stroke stk = g2.getStroke();
			
			g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.drawLine(p0.x,p0.y,paux.x,paux.y);
			
			g2.setStroke(stk);
			
			g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			
			g2.drawLine(p1.x,p1.y,p2.x,p2.y);
			g2.drawLine(p1.x,p1.y,p3.x,p3.y);
			g2.drawLine(p1.x,p1.y,p4.x,p4.y);
			g2.drawLine(p1.x,p1.y,p5.x,p5.y);
			g2.drawLine(p4.x,p4.y,p2.x,p2.y);
			g2.drawLine(p2.x,p2.y,p5.x,p5.y);
			g2.drawLine(p5.x,p5.y,p3.x,p3.y);
			g2.drawLine(p3.x,p3.y,p4.x,p4.y);
			
			g2.setColor(temp);
		} 
		
		/**
		 * Returns the draw bounds in device units.
		 * @return the draw bounds
		 */
		@Override
		public Rectangle getBounds() {
			return null;
		}
		
	}//end of this class
	
//	*****************************************************************************		    
	
	public static class Y extends NodalLoadDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point paux;
		
		public Y(ArrayList<Point> points) {
			this(points.get(0));
			this.p0 = points.get(0);
			this.p1 = points.get(1);
			this.p2 = points.get(2);
			this.p3 = points.get(3);
			this.p4 = points.get(4);
			this.p5 = points.get(5);
			this.paux = points.get(6);
		}
		
		public Y(Point loc) {
			this(loc, null);
		}
		
		public Y(Point loc, Object represents) {
			this.setLocation(loc);
			this.setRepresents(represents);
		}        
		
		@Override
		public Vector<Object> getShapes() {
			return null;
		}
		
		
		/**
		 * Draws in a given Graphics.
		 * @see   java.awt.Graphics
		 */
		@Override
		public void draw(Graphics2D g2) {
			int[] x1 = {p1.x,p2.x,p4.x};
			int[] y1 = {p1.y,p2.y,p4.y};
			int[] x2 = {p1.x,p4.x,p3.x};
			int[] y2 = {p1.y,p4.y,p3.y};
			int[] x3 = {p1.x,p3.x,p5.x};
			int[] y3 = {p1.y,p3.y,p5.y};
			int[] x4 = {p1.x,p5.x,p2.x};
			int[] y4 = {p1.y,p5.y,p2.y};
			int[] x5 = {p2.x,p4.x,p3.x,p5.x};
			int[] y5 = {p2.y,p4.y,p3.y,p5.y};
			Shape s1 = new Polygon(x1,y1,3);
			Shape s2 = new Polygon(x2,y2,3);
			Shape s3 = new Polygon(x3,y3,3);
			Shape s4 = new Polygon(x4,y4,3);
			Shape s5 = new Polygon(x5,y5,4);
			
			Color temp = g2.getColor();
			Color blue = new Color(0.0f,0.0f,0.4f,0.25f);
			g2.setColor(blue);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);
			blue = new Color(0.0f,0.0f,0.7f);
			g2.setColor(blue);
			
			Stroke stk = g2.getStroke();
			
			g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.drawLine(p0.x,p0.y,paux.x,paux.y);
			
			g2.setStroke(stk);
			
			g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			
			g2.drawLine(p1.x,p1.y,p2.x,p2.y);
			g2.drawLine(p1.x,p1.y,p3.x,p3.y);
			g2.drawLine(p1.x,p1.y,p4.x,p4.y);
			g2.drawLine(p1.x,p1.y,p5.x,p5.y);
			g2.drawLine(p4.x,p4.y,p2.x,p2.y);
			g2.drawLine(p2.x,p2.y,p5.x,p5.y);
			g2.drawLine(p5.x,p5.y,p3.x,p3.y);
			g2.drawLine(p3.x,p3.y,p4.x,p4.y);
			
			g2.setColor(temp);
		} 
		
		/**
		 * Returns the draw bounds in device units.
		 * @return the draw bounds
		 */
		@Override
		public Rectangle getBounds() {
			return null;
		}
		
	}//end of this class
	
//	*****************************************************************************	
	
	public static class Z extends NodalLoadDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point paux;
		
		public Z(ArrayList<Point> points) {
			this(points.get(0));
			this.p0 = points.get(0);
			this.p1 = points.get(1);
			this.p2 = points.get(2);
			this.p3 = points.get(3);
			this.p4 = points.get(4);
			this.p5 = points.get(5);
			this.paux = points.get(6);
		}
		
		public Z(Point loc) {
			this(loc, null);
		}
		
		public Z(Point loc, Object represents) {
			this.setLocation(loc);
			this.setRepresents(represents);
		}        
		
		@Override
		public Vector<Object> getShapes() {
			return null;
		}
		
		
		/**
		 * Draws in a given Graphics.
		 * @see   java.awt.Graphics
		 */
		@Override
		public void draw(Graphics2D g2) {
			int[] x1 = {p1.x,p2.x,p4.x};
			int[] y1 = {p1.y,p2.y,p4.y};
			int[] x2 = {p1.x,p4.x,p3.x};
			int[] y2 = {p1.y,p4.y,p3.y};
			int[] x3 = {p1.x,p3.x,p5.x};
			int[] y3 = {p1.y,p3.y,p5.y};
			int[] x4 = {p1.x,p5.x,p2.x};
			int[] y4 = {p1.y,p5.y,p2.y};
			int[] x5 = {p2.x,p4.x,p3.x,p5.x};
			int[] y5 = {p2.y,p4.y,p3.y,p5.y};
			Shape s1 = new Polygon(x1,y1,3);
			Shape s2 = new Polygon(x2,y2,3);
			Shape s3 = new Polygon(x3,y3,3);
			Shape s4 = new Polygon(x4,y4,3);
			Shape s5 = new Polygon(x5,y5,4);
			
			Color temp = g2.getColor();
			Color blue = new Color(0.0f,0.0f,0.4f,0.25f);
			g2.setColor(blue);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);
			blue = new Color(0.0f,0.0f,0.7f);
			g2.setColor(blue);
			
			Stroke stk = g2.getStroke();
			
			g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.drawLine(p0.x,p0.y,paux.x,paux.y);
			
			g2.setStroke(stk);
			
			g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			
			g2.drawLine(p1.x,p1.y,p2.x,p2.y);
			g2.drawLine(p1.x,p1.y,p3.x,p3.y);
			g2.drawLine(p1.x,p1.y,p4.x,p4.y);
			g2.drawLine(p1.x,p1.y,p5.x,p5.y);
			g2.drawLine(p4.x,p4.y,p2.x,p2.y);
			g2.drawLine(p2.x,p2.y,p5.x,p5.y);
			g2.drawLine(p5.x,p5.y,p3.x,p3.y);
			g2.drawLine(p3.x,p3.y,p4.x,p4.y);
			
			g2.setColor(temp);
		} 
		
		/**
		 * Returns the draw bounds in device units.
		 * @return the draw bounds
		 */
		@Override
		public Rectangle getBounds() {
			return null;
		}
	}//end of this class

//	*****************************************************************************	
	

	public static class MX extends NodalLoadDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point p6;
		
		public MX(Point[] pd) {
			this(pd[0]);
			this.p0 = pd[0];
			this.p1 = pd[1];
			this.p2 = pd[2];
			this.p3 = pd[3];
			this.p4 = pd[4];
			this.p5 = pd[5];
			this.p6 = pd[6];
		}
		
		public MX(Point loc) {
			this(loc, null);
		}
		
		public MX(Point loc, Object represents) {
			this.setLocation(loc);
			this.setRepresents(represents);
		}        
		
		@Override
		public Vector<Object> getShapes() {
			return null;
		}
		
		/**
		 * Draws in a given Graphics.
		 * @see   java.awt.Graphics
		 */
		@Override
		public void draw(Graphics2D g2) {
			Color green = new Color(0.0f,1.0f,0.0f);
			g2.setColor(green);
			g2.drawLine(p0.x,p0.y,p6.x,p6.y);
			g2.drawLine(p0.x,p0.y,p1.x,p1.y);
			g2.drawLine(p0.x,p0.y,p2.x,p2.y);
			g2.drawLine(p3.x,p3.y,p4.x,p4.y);
			g2.drawLine(p3.x,p3.y,p5.x,p5.y);
		} 
		
		/**
		 * Returns the draw bounds in device units.
		 * @return the draw bounds
		 */
		@Override
		public Rectangle getBounds() {
			return null;
		}
		
	}//end of this class

//	*****************************************************************************	
	
	public static class MY extends NodalLoadDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point p6;
		
		public MY(Point[] pd) {
			this(pd[0]);
			this.p0 = pd[0];
			this.p1 = pd[1];
			this.p2 = pd[2];
			this.p3 = pd[3];
			this.p4 = pd[4];
			this.p5 = pd[5];
			this.p6 = pd[6];
		}
		
		public MY(Point loc) {
			this(loc, null);
		}
		
		public MY(Point loc, Object represents) {
			this.setLocation(loc);
			this.setRepresents(represents);
		}        
		
		@Override
		public Vector<Object> getShapes() {
			return null;
		}
		
		/**
		 * Draws in a given Graphics.
		 * @see   java.awt.Graphics
		 */
		@Override
		public void draw(Graphics2D g2) {
			Color green = new Color(0.0f,1.0f,0.0f);
			g2.setColor(green);
			g2.drawLine(p0.x,p0.y,p6.x,p6.y);
			g2.drawLine(p0.x,p0.y,p1.x,p1.y);
			g2.drawLine(p0.x,p0.y,p2.x,p2.y);
			g2.drawLine(p3.x,p3.y,p4.x,p4.y);
			g2.drawLine(p3.x,p3.y,p5.x,p5.y);
		} 
		
		/**
		 * Returns the draw bounds in device units.
		 * @return the draw bounds
		 */
		@Override
		public Rectangle getBounds() {
			return null;
		}
		
	}//end of this class

//	*****************************************************************************	
	
	public static class MZ extends NodalLoadDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point p6;
		
		public MZ(Point[] pd) {
			this(pd[0]);
			this.p0 = pd[0];
			this.p1 = pd[1];
			this.p2 = pd[2];
			this.p3 = pd[3];
			this.p4 = pd[4];
			this.p5 = pd[5];
			this.p6 = pd[6];
		}
		
		public MZ(Point loc) {
			this(loc, null);
		}
		
		public MZ(Point loc, Object represents) {
			this.setLocation(loc);
			this.setRepresents(represents);
		}        
		
		@Override
		public Vector<Object> getShapes() {
			return null;
		}
		
		/**
		 * Draws in a given Graphics.
		 * @see   java.awt.Graphics
		 */
		@Override
		public void draw(Graphics2D g2) {
			Color green = new Color(0.0f,1.0f,0.0f);
			g2.setColor(green);
			g2.drawLine(p0.x,p0.y,p6.x,p6.y);
			g2.drawLine(p0.x,p0.y,p1.x,p1.y);
			g2.drawLine(p0.x,p0.y,p2.x,p2.y);
			g2.drawLine(p3.x,p3.y,p4.x,p4.y);
			g2.drawLine(p3.x,p3.y,p5.x,p5.y);
		} 
		
		/**
		 * Returns the draw bounds in device units.
		 * @return the draw bounds
		 */
		@Override
		public Rectangle getBounds() {
			return null;
		}
	}//end of this class

//	*****************************************************************************	
}
