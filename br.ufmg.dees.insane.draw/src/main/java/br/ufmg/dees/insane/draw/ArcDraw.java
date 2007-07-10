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
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.util.Vector;

import br.ufmg.dees.insane.util.IVector;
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
	private Point pEnd;;
	
//  ****************************************************************************
	
	/** The default constructor. */
	public ArcDraw() {}
 
    public ArcDraw(Point c, Point ps, Point pe, Object represents) 
    {
        this.setLocation(c);
        this.pCenter = c;
        this.pStart = ps;
        this.pEnd = pe;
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
    	Shape arcShape = this.getArcShape(pCenter, pStart, pEnd, g2);
    	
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
    	Shape arcShape = ArcTools.getPreviousArcShape(pCenter, pStart, pEnd);
    	return arcShape.getBounds();
    }
    
//  ****************************************************************************
	
    public boolean contains(Point p) 
    {
    	Arc2D arc2d = (Arc2D)ArcTools.getPreviousArcShape(pCenter, pStart, pEnd);
    	return arc2d.intersects(p.x - 10, p.y -10, 20, 20);
    }
    
//  ****************************************************************************
    
    
    public Shape getArcShape(Point center, Point start, Point end, Graphics2D g2)
    {
    	double w, h, ang1, ang2, a, b;

    	double angStart = 0;

    	double[] vector0 = new double[2];
    	vector0[0] = 1;
    	vector0[1] = 0;
    	IVector Iv0 = new IVector(vector0);

    	double[] vector1 = new double[2];
    	vector1[0] = end.getX() - center.getX();
    	vector1[1] = end.getY() - center.getY();
    	IVector Iv1 = new IVector(vector1);

    	double[] vector2 = new double[2];
    	vector2[0] = start.getX() - center.getX();
    	vector2[1] = start.getY() - center.getY();
    	IVector Iv2 = new IVector(vector2);

    	ang1 = getAngleBetweenVectors(Iv2, Iv0);
    	ang2 = getAngleBetweenVectors(Iv1, Iv2);

    	if (start.getY() < center.getY())
    	{ angStart = ang1;}
    	else
    	{ angStart = 360 - ang1;}
    	
    	a = Math.pow((start.getX() - center.getX()), 2);
    	b = Math.pow((start.getY() - center.getY()), 2);
    	w = Math.sqrt(a+b) * 2;
    	
    	a = Math.pow((end.getX() - center.getX()), 2);
    	b = Math.pow((end.getY() - center.getY()), 2);
    	h = Math.sqrt(a+b) * 2;
    	
    	AffineTransform saved = g2.getTransform();
		AffineTransform rotate = AffineTransform.getRotateInstance(angStart*-1, center.x, center.y);
		g2.transform(rotate);
		
    	double x = center.getX() - w/2;
    	double y = center.getY() - h/2;
    	

//    	if ( (end.getY() > center.getY()) || (end.getX() > center.getX()) )
//    	{
//    		ang2*=-1;
//    	}
    	
    	Arc2D arcShape = new Arc2D.Double(x, y, w, h, angStart, ang2, 0);
    	
		g2.setTransform(saved);
		g2.drawRect((int)x,(int)y, (int)w, (int)h);
		
    	return arcShape;
    }
    	
    	
//      ****************************************************************************    
    	
        /** Returns the angle between two vectors. */
        public static double getAngleBetweenVectors(IVector v1,IVector v2)
    	{
    		double dot = v1.dot(v2);
    		double normV1 = v1.norm();
    		double normV2 = v2.norm();
    		double angle = Math.toDegrees(Math.acos(dot/(normV1*normV2)));
    		return angle;    
    	}     
    
}
