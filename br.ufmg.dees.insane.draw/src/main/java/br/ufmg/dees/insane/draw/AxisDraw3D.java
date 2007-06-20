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
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.util.Vector;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since June 2004
 */
public class AxisDraw3D extends Draw {
    
    private String label1 = "";
	private String label2 = "";
	private String label3 = "";
	private double position = 0;
    
//*****************************************************************************
	
	public AxisDraw3D() {
		this(new Point(0, 0));
	}
	
//*****************************************************************************
	
	public AxisDraw3D(Point loc) {
		this(loc, 0);
	}
	
//*****************************************************************************
	
	public AxisDraw3D(Point loc, double theta) {
		this(loc, theta, " ", " ");
	}
	
//*****************************************************************************
	
	public AxisDraw3D(Point loc, double theta, String label1, String label2) {
		this(loc, theta, label1, label2, null);
	}
	
//*****************************************************************************
	
	public AxisDraw3D(Point loc, double theta, String label1, String label2, Object represents) {
		this.setLocation(loc);
		this.setAngle(theta);
		this.setLabel1(label1);
		this.setLabel2(label2);
		this.setRepresents(represents);
		this.setSize(new Dimension(18, 4));
	}
	
//*****************************************************************************
	
    public void setLabel1(String label) {
        this.label1 = label;
    }
    
//*****************************************************************************
	
    public String getLabel1() {
        return label1;
    }
	
//*****************************************************************************
	
    public void setLabel2(String label) {
        this.label2 = label;
    }
    
//*****************************************************************************
	
    public String getLabel2() {
        return label2;
    }
	
//*****************************************************************************
	
	public void setPosition(double position) {
		this.position = position;
	}
	
//*****************************************************************************
	
	public double getPosition() {
		return this.position;
	}
    
//*****************************************************************************
	
	public boolean equals(Object obj) {
		if (super.equals(obj) && obj instanceof AxisDraw3D) {
			return true;
		}
		return false;
	}
	
//*****************************************************************************
	
	public Vector<Object> getShapes() {return null;}
	
//*****************************************************************************
	
	public void draw(Graphics2D g2) {
		
		int x = this.getLocation().x;
		int y = this.getLocation().y;
		
		int MOD = 20;
		
		g2.setFont(new Font("Arial", Font.BOLD, 10));
		AffineTransform saved = g2.getTransform();
		AffineTransform rotate = AffineTransform.getRotateInstance(this.getAngle()*-1, x, y);
		g2.transform(rotate);
		
       
		//"X" axis
		g2.setColor(new Color(0,100,255));
		g2.drawLine(x, y, x+MOD, y);
		
		//"Y" axis
        g2.setColor(Color.red);
		g2.drawLine(x, y, x, y+MOD);

		
		//"Z" axis
        g2.setColor(Color.green);
		g2.drawLine(x, y, x-MOD+10, y+MOD-10);
         

		g2.setTransform(saved);
	}
	
//*****************************************************************************
	
	/**
	* Returns the draw bounds in device units.
	*
	* @return the draw bounds
	*/
	public Rectangle getBounds() {
		
		int x = this.getLocation().x;
		int y = this.getLocation().y;
		
		int W = 10;
		int H = (int)(W/7);
		return new Rectangle(x, (int)(y - H/2), W, H);
	}

	public String getLabel3() {
		return label3;
	}

	public void setLabel3(String label3) {
		this.label3 = label3;
	}
	
//*****************************************************************************
}
