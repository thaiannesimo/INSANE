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

import br.ufmg.dees.insane.util.IVector;

/**
 * This class represents a draw of an arc.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 04/07/2007
 * @version 11/07/2007
 */
public class ArcDraw extends Draw {
	
	private Point pCenter;
	private Point pStart;
	private Point pEnd;
	private Point pAux;
	private Shape arcShape;
	
//  ****************************************************************************
	
	/** The default constructor. */
	public ArcDraw() {}
	
	
	/** This constructor receives three parameters:
	 * @param c: the pCenter of the circle;
	 * @param r: the radius of the circle;  
	 * @param obj: the object that this class represents. 
	 * */
    public ArcDraw(Point c, Point ps, Point pe, Point aux, Object represents) {
        this.setLocation(c);
        this.pCenter = c;
        this.pStart = ps;
        this.pEnd = pe;
        this.pAux = aux;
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
    	this.arcShape = this.getArcShape(pCenter, pStart, pEnd, pAux, g2);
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
    	Shape arcShape = this.arcShape;
    	return arcShape.getBounds();
    }
    
//  ****************************************************************************
	
    public boolean contains(Point p) 
    {
    	Arc2D arc2d = (Arc2D)this.arcShape;
    	return arc2d.intersects(p.x - 10, p.y -10, 20, 20);
    }
    
//  ****************************************************************************    
    
    public Shape getArcShape(Point center, Point start, Point end, Point aux, Graphics2D g2)
    {
    	double x, y, w, h, a, b;

    	a = Math.pow((start.getX() - center.getX()), 2);
    	b = Math.pow((start.getY() - center.getY()), 2);
    	w = Math.sqrt(a+b) * 2;

    	a = Math.pow((end.getX() - center.getX()), 2);
    	b = Math.pow((end.getY() - center.getY()), 2);
    	h = Math.sqrt(a+b) * 2;
    	   	
    	x = center.getX() - w/2;
    	y = center.getY() - h/2;

    	double distortedStartAngle
    		= Math.toDegrees(Math.atan2(-(start.getY() - center.getY()) * w, (start.getX() - center.getX()) * h));
    	//double angS = distortedStartAngle;
    	
    	double distortedEndAngle 
    		= Math.toDegrees(Math.atan2(-(end.getY() - center.getY()) * w, (end.getX() - center.getX()) * h));
    	//double angE = distortedEndAngle;
    	
    	
    	double distortedAngleDifference = distortedEndAngle - distortedStartAngle;
    	
    	//double angSmod = -1;
    	if (distortedStartAngle < 0)
    	{ 
    	  distortedStartAngle += 360; 
    	  //angSmod = distortedStartAngle; 
    	}
    	
    	if (distortedAngleDifference < 0) { distortedAngleDifference += 360;}
    	
    	
    	//System.out.println("S: " + angS + " Smod: " + angSmod + "  E: " + angE + "  Difer: " + distortedAngleDifference);

    	Shape arcShape = new Arc2D.Double(x, y, w, h, distortedStartAngle, distortedAngleDifference, Arc2D.OPEN);
    	
    	// retângulo temporário
    	//g2.drawRect((int)x,(int)y, (int)w, (int)h);
 
		return arcShape;
    }
    
    
//  ****************************************************************************    
    
    // < < <   T E S T E   > > >
    
    public Shape getArcShape2(Point center, Point start, Point end, Point aux, Graphics2D g2)
    {
    	
    	double dsc, dec, ang1, ang2, a, b;

    	double angStart = 0;

    	double[] vector0 = new double[2];
    	vector0[0] = aux.getX() - center.getX();
    	vector0[1] = aux.getY() - center.getY();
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

    	//if (start.getY() < center.getY())
    	{ angStart = ang1;}
    	//else
    	//{ angStart = 360 - ang1;}
    	
    	a = Math.pow((start.getX() - center.getX()), 2);
    	b = Math.pow((start.getY() - center.getY()), 2);
    	dsc = Math.sqrt(a+b) * 2;
    	
    	a = Math.pow((end.getX() - center.getX()), 2);
    	b = Math.pow((end.getY() - center.getY()), 2);
    	dec = Math.sqrt(a+b) * 2;
    	
    	double w = dec;
    	double h = dsc; 
    	
    	if (dsc < dec)
    	{
    		w = dec;
    		h = dsc;
    	}

    	double x = center.getX() - w/2;
    	double y = center.getY() - h/2;

    	Arc2D shape = new Arc2D.Double(x, y, w, h, angStart, ang2, 0);
    	
    	g2.drawRect((int)x,(int)y, (int)w, (int)h);
		
    	double angFinal = angStart + ang2;
		System.out.println("ang1: " + ang1 +  "  ang2: " + ang2 + "  angStart: " + angStart + "  angFinal: " + angFinal);
		
		return shape;
    }    
    
    
    
//  ****************************************************************************    
	
    /** Returns the angle between two vectors. */
    public static double getAngleBetweenVectors(IVector v1,IVector v2)
	{
		double dot = v1.dot(v2);
		double normV1 = v1.norm();
		double normV2 = v2.norm();
		double angle = Math.toDegrees(Math.acos(dot/(normV1*normV2)));
		return angle;    
	}     
//  ****************************************************************************
}
