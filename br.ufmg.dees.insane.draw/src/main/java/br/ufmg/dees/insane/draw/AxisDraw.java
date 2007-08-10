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
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.util.Vector;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since June 2004
 */
public class AxisDraw extends Draw {
    
    private String label1 = "";
	private String label2 = "";
	private double position = 0;
    
//*****************************************************************************
	
	public AxisDraw() {
		this(new Point(0, 0));
	}
	
//*****************************************************************************
	
	public AxisDraw(Point loc) {
		this(loc, 0);
	}
	
//*****************************************************************************
	
	public AxisDraw(Point loc, double theta) {
		this(loc, theta, " ", " ");
	}
	
//*****************************************************************************
	
	public AxisDraw(Point loc, double theta, String label1, String label2) {
		this(loc, theta, label1, label2, null);
	}
	
//*****************************************************************************
	
	public AxisDraw(Point loc, double theta, String label1, String label2, Object represents) {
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
	
	@Override
	public boolean equals(Object obj) {
		if (super.equals(obj) && obj instanceof AxisDraw) {
			return true;
		}
		return false;
	}
	
//*****************************************************************************
	
	@Override
	public Vector<Object> getShapes() {return null;}
	
//*****************************************************************************
	
	@Override
	public void draw(Graphics2D g2) {
		
		int x = this.getLocation().x;
		int y = this.getLocation().y;
		
		int MOD = 20;
		int ARROW = 6;
		
		g2.setFont(new Font("Arial", Font.BOLD, 10));
		FontMetrics metrics = g2.getFontMetrics();
		AffineTransform saved = g2.getTransform();
		AffineTransform rotate = AffineTransform.getRotateInstance(this.getAngle()*-1, x, y);
		g2.transform(rotate);
		
		//"X" axis
		g2.drawLine(x+MOD, y, x+MOD-ARROW, y+(ARROW/2));
		g2.drawLine(x+MOD, y, x+MOD-ARROW, y-(ARROW/2));
		g2.drawLine(x, y, x+MOD, y);
		int txtWidth = metrics.stringWidth(label1);
		int txtHeight = metrics.getHeight();
		int centreX = x+MOD - txtWidth / 2;
		int centreY = y + 4;
		g2.drawString(label1, x+MOD+5, centreY);
		
		//"Y" axis
		g2.drawLine(x, y-MOD, x-(ARROW/2), y-MOD+ARROW);
		g2.drawLine(x, y-MOD, x+(ARROW/2), y-MOD+ARROW);
		g2.drawLine(x, y, x, y-MOD);
		txtWidth = metrics.stringWidth(label2);
		txtHeight = metrics.getHeight();
		centreX = x - txtWidth / 2;
		centreY = y-MOD - (txtHeight/2);
		g2.drawString(label2, centreX, y-MOD-5);
		
		g2.setTransform(saved);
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
		
		int W = 10;
		int H = (W/7);
		return new Rectangle(x, (y - H/2), W, H);
	}
	
//*****************************************************************************
}
