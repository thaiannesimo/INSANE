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
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.util.Vector;

import br.ufmg.dees.insane.util.geometry.ArcTools;

/**
 * This class represents a draw of an arc.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 04/07/2007
 * @version 07/07/2007
 */
public class ArcDraw extends Draw {
	
	private Point pCenter;
	private Point pStart;
	private Point pEnd;
	private Point pAxis;
	
//  ****************************************************************************
	
	/** The default constructor. */
	public ArcDraw() {}
	
	
	/** This constructor receives three parameters:
	 * @param c: the pCenter of the circle;
	 * @param r: the radius of the circle;  
	 * @param obj: the object that this class represents. 
	 * */
    public ArcDraw(Point c, Point ps, Point pe, Point pAxis, Object represents) {
        this.setLocation(c);
        this.pCenter = c;
        this.pStart = ps;
        this.pEnd = pe;
        this.pAxis = pAxis;
        this.setRepresents(represents);
    }
	

//  ****************************************************************************
	
    /** Returns the center point of the circle. */
    public Point getCenter() 
    {
        return this.pCenter;
    }
	
//*****************************************************************************
	
    /** Returns the start point of the circle. */
	public Point getStart()
	{
		return this.pStart;
	}
	
//*****************************************************************************
	
    /** Returns the end point of the circle. */
	public Point getEnd()
	{
		return this.pEnd;
	}	
	
//  ****************************************************************************
	
	/** Returns the shape. */
    public Vector<Object> getShapes() {
        return null;
    }
	
//  ****************************************************************************
	
    /**
     * Draws in a given Graphics.
     * @see   java.awt.Graphics
     */
    public void draw(Graphics2D g2)
    {
    	Shape arcShape = ArcTools.getArcShape(pCenter, pStart, pEnd, pAxis);
    	g2.draw(arcShape);
    	
        Color currentColor = g2.getColor();
        
        if (isSelected()) 
        {
            g2.setColor(new Color(255, 0, 0));
        	g2.draw(arcShape);
        }
        
        g2.setColor(currentColor);
    } 
    
//  ****************************************************************************
	
    /**
     * Returns the draw bounds in device units.
     * @return the draw bounds
     */
    public Rectangle getBounds() 
    {
    	Shape arcShape = ArcTools.getArcShape(pCenter, pStart, pEnd, pAxis);
    	return arcShape.getBounds();
    }
    
//  ****************************************************************************
	
    public boolean contains(Point p) 
    {
    	Arc2D.Double arc2d = (Arc2D.Double)ArcTools.getArcShape(pCenter, pStart, pEnd, pAxis);
    	return arc2d.intersects(p.x - 10, p.y -10, 20, 20);
    }
    
//  ****************************************************************************
}
