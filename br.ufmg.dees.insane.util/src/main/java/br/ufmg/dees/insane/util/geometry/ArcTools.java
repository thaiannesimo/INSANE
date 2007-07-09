package br.ufmg.dees.insane.util.geometry;

import java.awt.Point;
import java.awt.Shape;
import java.awt.geom.Arc2D;

import br.ufmg.dees.insane.util.IVector;

/**
 * This class contains static methods used to genarate arcs.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 25/05/2007
 * @version 06/07/2007
 */

public class ArcTools {

//  ****************************************************************************
    
	/** Return an Arc2D. 
	 * @param pc: the central point os the arc.
	 * @param ps: the start point os the arc.
	 * @param pe: the end point os the arc.
	 * */
    public static Shape getArcShape(Point pc, Point ps, Point pe, Point ax)
    {
    	double w, h, ang1, ang2;
    	Point center = pc;
    	Point start = ps;
    	Point end = pe;
    	Point aux = ax;

    	double angStart = 0;

    	if ( start.getX() != center.getX())
    	{
    		w = Math.abs( ( start.getX() - center.getX() ) ) * 2;
    		h = w;
    	}
    	else
    	{
    		h = Math.abs( ( start.getY() - center.getY() ) ) * 2;
    		w = h;
    	}
    	double x = center.getX() - w/2;
    	double y = center.getY() - h/2;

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

    	if (start.getY() < center.getY())
    	{ angStart = ang1;}
    	else
    	{ angStart = 360 - ang1;}

    	Arc2D arcShape = new Arc2D.Double(x, y, w, h, angStart, ang2, 0);
    	
    	return arcShape;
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
