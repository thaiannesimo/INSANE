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
import java.awt.Rectangle;
import java.awt.geom.GeneralPath;
import java.util.Vector;

/**
 * This class represents a draw of an arc.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 04/07/2007
 * @version 03/10/2007
 */
public class ArcDraw extends Draw {
	
	private Point pCenter;
	private Point pStart;
	private Point pEnd;
	private Point[] drawPoints;
	private GeneralPath gPath;
    private Color color;
    private float width;	

	
//  ****************************************************************************
	
	/** The default constructor. */
	public ArcDraw() {}
	
	
	
	/** This constructor receives five parameters:
	 * @param c: the pCenter of the circle;
	 * */
    public ArcDraw(Point c, Point ps, Point pe, Object represents) {
        this.setLocation(c);
        this.pCenter = c;
        this.pStart = ps;
        this.pEnd = pe;
        this.setRepresents(represents);
    }
    
    
    
	/** This constructor receives six parameters:
	 * @param c: the center of the circle; 
	 */
    public ArcDraw(Point c, Point ps, Point pe, Point[] auxPoints , Object represents) {
        this.setLocation(c);
        this.pCenter = c;
        this.pStart = ps;
        this.pEnd = pe;
        drawPoints = new Point[auxPoints.length];
        this.drawPoints = auxPoints;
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
	
//  ****************************************************************************
	
    /** Returns the end point of the circle. */
	public Point getEnd()
	{
		return this.pEnd;
	}	
	
//  ****************************************************************************
	
    /** Returns the drawPoints variable. */
	public Point[] getDrawPoints()
	{
		return this.drawPoints;
	}	
	
//  ****************************************************************************
	
	/** Returns the shape. */
    @Override
	public Vector<Object> getShapes() {
        return null;
    }
    
//  ****************************************************************************
	
    /**
     * Draws in a given Graphics.
     * @see   java.awt.Graphics
     */
    @Override
	public void draw(Graphics2D g2)
    {
    	this.drawArc(g2);
        
    	Color currentColor = g2.getColor();
        
        if (isSelected()) 
        {
        	g2.setStroke(new BasicStroke(this.width+2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            this.setColor(new Color(255, 0, 0));
            this.drawArc(g2);
        }
        
        g2.setColor(currentColor);
    }    
    
//  ****************************************************************************
    
    /** Draw a circle with line segments. */
    private void drawArc(Graphics2D g2)
    {
    	gPath = new GeneralPath();
    	gPath.moveTo(pStart.x, pStart.y);
    	gPath.lineTo(drawPoints[0].x, drawPoints[0].y);
    	
    	for(int i=0;i<drawPoints.length;i++)
    	{
    		if(i != drawPoints.length-1)
    		{ gPath.lineTo(drawPoints[i+1].x, drawPoints[i+1].y); }
    	}
        g2.setStroke(new BasicStroke(this.width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(color);
    	g2.draw(gPath);
    }   
	
//  ****************************************************************************
	
    /**
     * Returns the draw bounds in device units.
     * @return the draw bounds
     */
    @Override
	public Rectangle getBounds() 
    {
		double a = Math.pow(pStart.x - pCenter.x, 2);
		double b = Math.pow(pStart.y - pCenter.y, 2);
		double sum = a + b;
		int w = (int)Math.sqrt(sum);
    	int h = w;
    	int x = this.pCenter.x - w/2;
    	int y = this.pCenter.y - h/2;
    	
    	Rectangle rect = new Rectangle(x, y, w, h);
		
    	return rect.getBounds();
    }
    
//  ****************************************************************************
	
    @Override
	public boolean contains(Point p) 
    {
    	return gPath.intersects(p.x - 10, p.y -10, 20, 20);
        
    }
    
//  ****************************************************************************	
    
	public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }
    
//  ****************************************************************************
}
