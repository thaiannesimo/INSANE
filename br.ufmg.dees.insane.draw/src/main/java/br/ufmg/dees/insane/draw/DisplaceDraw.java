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

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.Vector;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since	April 2004
 */
public abstract class DisplaceDraw extends Draw {
	
	private double value = 0;
	
//*****************************************************************************
	
	public void setValue(double value) {
		this.value = value;
	}
	
//*****************************************************************************
	
	public double getValue() {
		return value;
	}
	
//*****************************************************************************
//*****************************************************************************
	
	public static class Linear extends DisplaceDraw {
	
	//*****************************************************************************
		
		public Linear() {
			this( new Point(0, 0) );
		}
		
	//*****************************************************************************
		
		public Linear(Point loc) {
			this(loc, 0);
		}
		
	//*****************************************************************************
		
		public Linear(Point loc, double theta) {
			this(loc, theta, null);
		}
		
	//*****************************************************************************
		
		public Linear(Point loc, double theta, Object represents) {
			this.setLocation(loc);
			this.setAngle(theta);
			this.setRepresents(represents);
			this.setSize(new Dimension(18, 10));
		}
		
	//*****************************************************************************
		
		@Override
		public Vector<Object> getShapes() {
			
			Vector<Object> shapes = new Vector<Object>();
			
			int x = this.getLocation().x;
			int y = this.getLocation().y;
			int width = this.getSize().width;
			int height = this.getSize().height;
			if (height<10) height=10;
			double scale = this.getScale();
			double h = 2*height/5 * scale;
			if (h<3) h=3;
			//if (h>6) h=6;
			
			double MOD = width * scale;
			//if (MOD<18) MOD=18;
			double ARROW = 6*scale;
			
			if (this.getValue() > 0) {
				shapes.add(new Line2D.Double(x + MOD, y+height*scale, x + MOD - ARROW, y+height*scale + (ARROW/2)));
				shapes.add(new Line2D.Double(x + MOD, y+height*scale, x + MOD - ARROW, y+height*scale - (ARROW/2)));
				shapes.add(new Line2D.Double(x, y+height*scale, x + MOD, y+height*scale));
				shapes.add(new Line2D.Double(x, y, x, y+1.5*height*scale));
				shapes.add(new Line2D.Double(x + MOD, y+h/2, x + MOD, y+1.5*height*scale));
				shapes.add(new Ellipse2D.Double(x + MOD - (0.5*h), y-h/2, h, h) );
			}
			if (this.getValue() < 0) {
				shapes.add(new Line2D.Double(x - MOD, y+height*scale, x - MOD + ARROW, y+height*scale + (ARROW/2)));
				shapes.add(new Line2D.Double(x - MOD, y+height*scale, x - MOD + ARROW, y+height*scale - (ARROW/2)));
				shapes.add(new Line2D.Double(x, y+height*scale, x - MOD, y+height*scale));
				shapes.add(new Line2D.Double(x, y, x, y+1.5*height*scale));
				shapes.add(new Line2D.Double(x - MOD, y+h/2, x - MOD, y+1.5*height*scale));
				shapes.add(new Ellipse2D.Double(x - MOD - (0.5*h), y-h/2, h, h) );
				
			}
			
			return shapes;
		}
		
		//*****************************************************************************
		
		/**
		 * Returns the draw bounds in device units.
		 *
		 * @return the draw bounds
		 */
		@Override
		public Rectangle getBounds() {
			
			int x = this.getLocation().x;
			int y = this.getLocation().y;
			int width = this.getSize().width;
			int height = this.getSize().height;
			double scale = this.getScale();
			
			int W = (int)(width * scale);
			int H = (int)(height * scale);
			return new Rectangle(x - W - 1, y - H/2 - 1, W + 1, H + 1);
		}
		
	//*****************************************************************************
		
	}
	
//*****************************************************************************
//*****************************************************************************
	
	public static class Angular extends DisplaceDraw {
		
	//*****************************************************************************
		
		public Angular() {
			this(new Point(0, 0));
		}
		
	//*****************************************************************************
		
		public Angular(Point loc) {
			this(loc, 0);
		}
		
	//*****************************************************************************
		
		public Angular(Point loc, double theta) {
			this(loc, theta, 0);
		}
		
	//*****************************************************************************
		
		public Angular(Point loc, double theta, double value) {
			this(loc, theta, value, null);
		}
		
	//*****************************************************************************
		
		public Angular(Point loc, double theta, double value, Object represents) {
			this.setLocation(loc);
			this.setAngle(theta);
			this.setValue(value);
			this.setRepresents(represents);
			this.setSize(new Dimension(8, 8));
		}
		
	//*****************************************************************************
		
		@Override
		public boolean equals(Object obj) {
			if (super.equals(obj) && obj instanceof DisplaceDraw.Angular) {
				DisplaceDraw.Angular d = (DisplaceDraw.Angular)obj;
				if (d.getValue() == getValue()){
					return true;
				}
			}
			return false;
		}
		
	//*****************************************************************************
		
		@Override
		public Vector<Object> getShapes() {
			
			Vector<Object> shapes = new Vector<Object>();
			
			int x = this.getLocation().x;
			int y = this.getLocation().y;
			int width = this.getSize().width;
			int height = this.getSize().height;
			
			double sc = this.getScale();
			double W = width * 9 * sc; //or width * 4 * sc;
			double H = height * 9 * sc; //or width * 4 * sc;
			
			if (this.getValue() > 0) {
				shapes.add( new Line2D.Double( x + 0.1294*W, y - 0.483*H, x + 0.3492*W, y - 0.4918*H ) );
				shapes.add( new Line2D.Double( x + 0.1294*W, y - 0.483*H, x + 0.2469*W, y - 0.297*H ) );
				shapes.add( new Arc2D.Double( x - W/2, y - H/2, W, H, 0, 75, 0 ) );
				shapes.add( new Line2D.Double( x + 0.5796*W, y, x, y ) );
				shapes.add( new Line2D.Double( x + 0.1553*W, y - 0.5796*H, x, y ) );
			}else if (this.getValue() < 0) {
				shapes.add( new Line2D.Double( x + 0.1294*W, y + 0.483*H, x + 0.3492*W, y + 0.4918*H ) );
				shapes.add( new Line2D.Double( x + 0.1294*W, y + 0.483*H, x + 0.2469*W, y + 0.297*H ) );
				shapes.add( new Arc2D.Double( x - W/2, y - H/2, W, H, -75, 75, 0 ) );
				shapes.add( new Line2D.Double( x + 0.5796*W, y, x, y ) );
				shapes.add( new Line2D.Double( x + 0.1553*W, y + 0.5796*H, x, y ) );
			}
			
			return shapes;
		}
		
		//*****************************************************************************
		
		/**
		 * Returns the draw bounds in device units.
		 *
		 * @return the draw bounds
		 */
		@Override
		public Rectangle getBounds() {
			
			int x = this.getLocation().x;
			int y = this.getLocation().y;
			int W = this.getSize().width * 4;
			int H = this.getSize().height * 4;
			
			return new Rectangle((x - W/2), (y - H/2), W, H);
		}
		
	//*****************************************************************************
		
	}
	
//*****************************************************************************
//*****************************************************************************
}
