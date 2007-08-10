/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.draw;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D;
import java.util.Vector;


/**
 * @author Penna, Samuel & Pitangueira, Roque
 * @since	April 2004
 */
public class XYPlotAxisDraw extends Draw {
	
//*****************************************************************************
	
    public XYPlotAxisDraw(int x1, int y1, int x2, int y2 ) {
        this(new Point(x1, y1), new Point(x2, y2));
    }
	
//*****************************************************************************
	
    public XYPlotAxisDraw(Point p1, Point p2) {
        this(p1, p2, null);
    }
	
//*****************************************************************************
    
    public XYPlotAxisDraw(Point p1, Point p2, Object represents) {
        this.setLocation(p1);
        this.setSize(new Dimension(p2.x, p2.y));
        this.setRepresents(represents);
    }
	
//*****************************************************************************
	
    @Override
	public boolean equals(Object obj) {
        if (super.equals(obj) && obj instanceof XYPlotAxisDraw) {
            XYPlotAxisDraw d = (XYPlotAxisDraw)obj;
            if (d.getP2().equals(getP2())){
                return true;
            }
        }
        return false;
    }
	
//*****************************************************************************
	
    public Point getP1() {
        return this.getLocation();
    }
	
//*****************************************************************************
	
    public Point getP2() {
        Point po = new Point(this.getSize().width, this.getSize().height);
        return po;
    }
	
//*****************************************************************************
	
	public double getLength() {
    	double dx = this.getX2() - this.getX1();
		double dy = this.getY2() - this.getY1();
 		double l = Math.sqrt(Math.pow(dx, 2) + Math.pow(dy, 2));
		return l;
	}
	
//*****************************************************************************
	
    public double getX1() {
        return getLocation().x;
    }
	
//*****************************************************************************
	
    public double getY1() {
        return getLocation().y;
    }
	
//*****************************************************************************
	
    public double getX2() {
        return getSize().width;
    }
	
//*****************************************************************************
	
    public double getY2() {
        return getSize().height;
    }
	
//*****************************************************************************
	
    @Override
	public Vector<Object> getShapes() {
        return null;
    }
	
//*****************************************************************************
	
	@Override
	public double getAngle() {
		double theta;
		double dx = getX2() - getX1();
		double dy = getY2() - getY1();
		theta = Math.atan2(dy, dx);
		return theta;
	}
    
	
//*****************************************************************************
	
    /**
     * Draws in a given Graphics.
     * @see   java.awt.Graphics
     */
    @Override
	public void draw(Graphics2D g2) {
        
        int x1 = this.getLocation().x;
        int y1 = this.getLocation().y;
        int x2 = this.getSize().width;
        int y2 = this.getSize().height;     
 
        g2.draw(new Line2D.Double(x1, y1, x2, y2));
        
        //drawing the axis arrow 
        int x = this.getP1().x;
		int y = this.getP1().y;
		
		AffineTransform saved = g2.getTransform();
		AffineTransform rotate = AffineTransform.getRotateInstance(this.getAngle(), x, y);
		g2.transform(rotate);
		
		// drawing arow
		//g2.drawLine(x+(int)this.getLength(), y, x+(int)this.getLength()-ARROW, y+(ARROW/2));
		//g2.drawLine(x+(int)this.getLength(), y, x+(int)this.getLength()-ARROW, y-(ARROW/2));
		
		g2.setTransform(saved);
        
        Color currentColor = g2.getColor();
        if (isSelected()) {
            g2.setColor(new Color(255, 0, 0));
            g2.draw(new Line2D.Double(x1, y1, x2, y2));
        }
        g2.setColor(currentColor);
    } 
    
//*****************************************************************************
	
    /**
     * Returns the draw bounds in device units.
     *
     * @return the draw bounds
     */
    @Override
	public Rectangle getBounds() {
        
        int x1 = this.getLocation().x;
        int y1 = this.getLocation().y;
        int x2 = this.getSize().width;
        int y2 = this.getSize().height;
        Rectangle rect = new Rectangle(x1, y1, x2 - x1, y2 - y1);
        
        return rect;
    }
    
//*****************************************************************************
	
    @Override
	public boolean contains(Point p) {
        int x1 = this.getLocation().x;
        int y1 = this.getLocation().y;
        int x2 = this.getSize().width;
        int y2 = this.getSize().height;
        
        Line2D.Double line = new Line2D.Double(x1, y1, x2, y2);
        
        return line.intersects(p.x - 3, p.y -3, 6, 6);
    }
	
//*****************************************************************************
}
