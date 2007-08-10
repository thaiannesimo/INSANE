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
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Vector;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 20/06/2007
 * @version 22/06/2007
 */
public class AxisDraw3D extends Draw {
    
	private Point p1, p2, p3; 
	private float penWidth;
    
//*****************************************************************************
	
	/** This constructor receives 4 points. 
	 * @param pc: the central point of the axis.
	 * @param p1: the point from center on X axis.
	 * @param p2: the point from center on Y axis.
	 * @param p3: the point from center on Z axis.
	 * */
	public AxisDraw3D(Point pc, Point p1, Point p2, Point p3) 
	{
		this.setLocation(pc);
		this.p1 = p1;
		this.p2 = p2;
		this.p3 = p3;
	}
	

//  ****************************************************************************
	
	/**
	 * @return the penWidth
	 */
	public float getPenWidth() {
		return penWidth;
	}

//  ****************************************************************************

	/**
	 * @param penWidth the penWidth to set
	 */
	public void setPenWidth(float penWidth) {
		this.penWidth = penWidth;
	}

//  ****************************************************************************

	@Override
	public boolean equals(Object obj) {
		if (super.equals(obj) && obj instanceof AxisDraw3D) {
			return true;
		}
		return false;
	}
	
//  ****************************************************************************
	
	@Override
	public Vector<Object> getShapes() {return null;}
	
//  ****************************************************************************
	
	@Override
	public void draw(Graphics2D g2)
	{
       Point pc = this.getLocation();
       g2.setStroke(new BasicStroke(penWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		
       g2.setFont(new Font("Arial", Font.BOLD, 10));
	   //FontMetrics metrics = g2.getFontMetrics();
		
	   //int dx = (p1.x - pc.x)/3;
	   //int dy = (p1.y - pc.y)/3;
       
       //"X" axis
       g2.setColor(new Color(0,100,255));
       //g2.drawLine(p1.x, p1.y, p1.x - dx, p1.y + dy);
       //g2.drawLine(p1.x, p1.y, p1.x - dx, p1.y - dy);
       g2.drawLine(pc.x, pc.y, p1.x, p1.y);
	   //int centreX = p1.x + dx;
	   //int centreY = p1.y;
	   //g2.drawString("X", centreX, centreY);

	   
       //"Y" axis
       g2.setColor(Color.red);
       //g2.drawLine(p2.x, p2.y, p2.x - dx, p2.y - dy);
       //g2.drawLine(p2.x, p2.y, p1.x + dx, p2.y - dy);
       g2.drawLine(pc.x, pc.y, p2.x, p2.y);

       //"Z" axis
       g2.setColor(Color.green);
       g2.drawLine(pc.x, pc.y, p3.x, p3.y);
	}
	
//  ****************************************************************************
	
	/**
	* Returns the draw bounds in device units.
	*
	* @return the draw bounds
	*/
	@Override
	public Rectangle getBounds() {
		
		int x = this.getLocation().x;
		int y = this.getLocation().y;
		
		int W = 10;
		int H = (W/7);
		return new Rectangle(x, (y - H/2), W, H);
	}

//  ****************************************************************************
}
