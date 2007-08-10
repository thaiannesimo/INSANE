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

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Vector;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since	April 2004
 */
public abstract class NodalAttributesDraw extends Draw{
	
	protected boolean 	labelOn = true;
	protected String 	label;
	protected Color 	labelColor = Color.RED;
	//private Color 	attributesColor = Color.RED;

	@Override
	public String getLabel() {
		return label;
	}

	@Override
	public void setLabel(String label) {
		this.label = label;
	}

	public boolean isLabelOn() {
		return labelOn;
	}

	public void setLabelOn(boolean labelOn) {
		this.labelOn = labelOn;
	}
	
	//drawing the label
	protected void drawLabel(Graphics g2){
		if(this.labelOn){
			int x = this.getLocation().x;
			int y = this.getLocation().y;
			int height = this.getSize().height/2;
			g2.setColor(labelColor);
			g2.setFont(new Font("Arial", (byte)1 , 15));
			FontMetrics metrics = g2.getFontMetrics();
			int txtWidth = metrics.stringWidth(label);
			g2.drawString(label, x+txtWidth/2, y+height);
		}
	}
	
//	*******************************************************************************	

	public static class X extends NodalAttributesDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		
		public X(Point[] pd, String label) {
			this(pd[3]);
			this.p0 = pd[0];
			this.p1 = pd[1];
			this.p2 = pd[2];
			this.p3 = pd[3];
			this.label = label;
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
			g2.drawLine(p3.x,p3.y,p1.x,p1.y);
			g2.drawLine(p3.x,p3.y,p2.x,p2.y);
			g2.drawLine(p0.x,p0.y,p3.x,p3.y);
			drawLabel(g2);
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
	
	public static class Y extends NodalAttributesDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		
		public Y(Point[] pd, String label) {
			this(pd[3]);
			this.p0 = pd[0];
			this.p1 = pd[1];
			this.p2 = pd[2];
			this.p3 = pd[3];
			this.label = label;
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
			g2.drawLine(p3.x,p3.y,p1.x,p1.y);
			g2.drawLine(p3.x,p3.y,p2.x,p2.y);
			g2.drawLine(p0.x,p0.y,p3.x,p3.y);
			drawLabel(g2);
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
	
	public static class Z extends NodalAttributesDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		
		public Z(Point[] pd, String label) {
			this(pd[3]);
			this.p0 = pd[0];
			this.p1 = pd[1];
			this.p2 = pd[2];
			this.p3 = pd[3];
			this.label = label;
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
			g2.drawLine(p3.x,p3.y,p1.x,p1.y);
			g2.drawLine(p3.x,p3.y,p2.x,p2.y);
			g2.drawLine(p0.x,p0.y,p3.x,p3.y);
			drawLabel(g2);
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
	

	public static class MX extends NodalAttributesDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point p6;
		
		public MX(Point[] pd, String label) {
			this(pd[6]);
			this.p0 = pd[0];
			this.p1 = pd[1];
			this.p2 = pd[2];
			this.p3 = pd[3];
			this.p4 = pd[4];
			this.p5 = pd[5];
			this.p6 = pd[6];
			this.label = label;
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
			g2.drawLine(p0.x,p0.y,p6.x,p6.y);
			g2.drawLine(p0.x,p0.y,p1.x,p1.y);
			g2.drawLine(p0.x,p0.y,p2.x,p2.y);
			g2.drawLine(p3.x,p3.y,p4.x,p4.y);
			g2.drawLine(p3.x,p3.y,p5.x,p5.y);
			drawLabel(g2);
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
	
	public static class MY extends NodalAttributesDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point p6;
		
		public MY(Point[] pd, String label) {
			this(pd[6]);
			this.p0 = pd[0];
			this.p1 = pd[1];
			this.p2 = pd[2];
			this.p3 = pd[3];
			this.p4 = pd[4];
			this.p5 = pd[5];
			this.p6 = pd[6];
			this.label = label;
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
			g2.drawLine(p0.x,p0.y,p6.x,p6.y);
			g2.drawLine(p0.x,p0.y,p1.x,p1.y);
			g2.drawLine(p0.x,p0.y,p2.x,p2.y);
			g2.drawLine(p3.x,p3.y,p4.x,p4.y);
			g2.drawLine(p3.x,p3.y,p5.x,p5.y);
			drawLabel(g2);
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
	
	public static class MZ extends NodalAttributesDraw {
		Point p0;
		Point p1;
		Point p2;
		Point p3;
		Point p4;
		Point p5;
		Point p6;
		
		public MZ(Point[] pd, String label) {
			this(pd[6]);
			this.p0 = pd[0];
			this.p1 = pd[1];
			this.p2 = pd[2];
			this.p3 = pd[3];
			this.p4 = pd[4];
			this.p5 = pd[5];
			this.p6 = pd[6];
			this.label = label;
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
			g2.drawLine(p0.x,p0.y,p6.x,p6.y);
			g2.drawLine(p0.x,p0.y,p1.x,p1.y);
			g2.drawLine(p0.x,p0.y,p2.x,p2.y);
			g2.drawLine(p3.x,p3.y,p4.x,p4.y);
			g2.drawLine(p3.x,p3.y,p5.x,p5.y);
			drawLabel(g2);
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
