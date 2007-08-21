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

	public static class F extends NodalLoadDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point paux;
		
		public F(ArrayList<Point> points) {
			this(points.get(1));
			this.p0 = points.get(0);
			this.p1 = points.get(1);
			this.p2 = points.get(2);
			this.p3 = points.get(3);
			this.p4 = points.get(4);
			this.p5 = points.get(5);
			this.paux = points.get(6);
		}
		
		public F(Point loc) {
			this(loc, null);
		}
		
		public F(Point loc, Object represents) {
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
			Color green = new Color(0.0f,0.4f,0.0f,0.4f);
			g2.setColor(green);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);
			green = new Color(0.0f,0.7f,0.0f);
			g2.setColor(green);
			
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

	public static class M extends NodalLoadDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point p6;
		Point p7;
		Point p8;
		Point p9;
		Point p10;
		Point paux;
		
		public M(ArrayList<Point> points) {
			this(points.get(1));
			this.p0 = points.get(0);
			this.p1 = points.get(1);
			this.p2 = points.get(2);
			this.p3 = points.get(3);
			this.p4 = points.get(4);
			this.p5 = points.get(5);
			this.p6 = points.get(6);
			this.p7 = points.get(7);
			this.p8 = points.get(8);
			this.p9 = points.get(9);
			this.p10 = points.get(10);
			this.paux = points.get(11);
		}
		
		public M(Point loc) {
			this(loc, null);
		}
		
		public M(Point loc, Object represents) {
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
			int[] x5 = {p6.x,p7.x,p9.x};
			int[] y5 = {p6.y,p7.y,p9.y};
			int[] x6 = {p6.x,p9.x,p8.x};
			int[] y6 = {p6.y,p9.y,p8.y};
			int[] x7 = {p6.x,p8.x,p10.x};
			int[] y7 = {p6.y,p8.y,p10.y};
			int[] x8 = {p6.x,p10.x,p7.x};
			int[] y8 = {p6.y,p10.y,p7.y};
			int[] xb1 = {p2.x,p4.x,p3.x,p5.x};
			int[] yb1 = {p2.y,p4.y,p3.y,p5.y};
			int[] xb2 = {p7.x,p9.x,p8.x,p10.x};
			int[] yb2 = {p7.y,p9.y,p8.y,p10.y};
			
			Shape s1 = new Polygon(x1,y1,3);
			Shape s2 = new Polygon(x2,y2,3);
			Shape s3 = new Polygon(x3,y3,3);
			Shape s4 = new Polygon(x4,y4,3);
			Shape s5 = new Polygon(x5,y5,3);
			Shape s6 = new Polygon(x6,y6,3);
			Shape s7 = new Polygon(x7,y7,3);
			Shape s8 = new Polygon(x8,y8,3);
			Shape sb1 = new Polygon(xb1,yb1,4);
			Shape sb2 = new Polygon(xb2,yb2,4);
			
			Color temp = g2.getColor();
			Color green = new Color(0.0f,0.4f,0.0f,0.4f);
			g2.setColor(green);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);
			g2.fill(s6);
			g2.fill(s7);
			g2.fill(s8);
			g2.fill(sb1);
			g2.fill(sb2);
			
			green = new Color(0.0f,0.7f,0.0f);
			g2.setColor(green);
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
			g2.drawLine(p6.x,p6.y,p7.x,p7.y);
			g2.drawLine(p6.x,p6.y,p8.x,p8.y);
			g2.drawLine(p6.x,p6.y,p9.x,p9.y);
			g2.drawLine(p6.x,p6.y,p10.x,p10.y);
			g2.drawLine(p9.x,p9.y,p7.x,p7.y);
			g2.drawLine(p7.x,p7.y,p10.x,p10.y);
			g2.drawLine(p10.x,p10.y,p8.x,p8.y);
			g2.drawLine(p8.x,p8.y,p9.x,p9.y);
			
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

//****************************************************************************************************
}
