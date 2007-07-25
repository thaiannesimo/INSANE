package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class representing a circle.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   03/07/2007
 * @version 25/07/2007
 */
public class Circle extends Curve implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private IPoint3d pCenter;
	private IPoint3d pStart;
	private IPoint3d [] auxiliarPoints;
	
//  ****************************************************************************
	
	/**  The default constructor. */
	public Circle() {}
	
	/**
	 * @param pcenter
	 * @param pStart
	 */
	public Circle(IPoint3d center, IPoint3d pStart) 
	{
		this.pCenter = center;
		this.pStart = pStart;
		this.makeAuxiliarPoints();
	}
	
//  ****************************************************************************
	
	/**
	 * @return the center
	 */
	public IPoint3d getCenter() {
		return pCenter;
	}
	/**
	 * @param center the center to set
	 */
	public void setCenter(IPoint3d center) {
		this.pCenter = center;
	}
	
//  ****************************************************************************
	
	/**
	 * @return the radius
	 */
	public double getRadius() 
	{
		double r = this.pCenter.distance(this.pStart);
		return r;
	}

//  ****************************************************************************
	
	/**
	 * @return the pStart
	 */
	public IPoint3d getPStart() {
		return pStart;
	}

	/**
	 * @param start the pStart to set
	 */
	public void setPStart(IPoint3d start) {
		pStart = start;
	}
	
//  ****************************************************************************
	
	/** Makes an array of 3d points to mapping the circle. */
	private void makeAuxiliarPoints()
	{
		IPoint3d aux = new IPoint3d(pCenter.x + 5.0, pCenter.y, + pCenter.z);
    	
		double[] vector0 = new double[2];
    	vector0[0] = aux.getX() - pCenter.getX();
    	vector0[1] = aux.getY() - pCenter.getY();
    	IVector Iv0 = new IVector(vector0);

    	double[] vector2 = new double[2];
    	vector2[0] = pStart.getX() - pCenter.getX();
    	vector2[1] = pStart.getY() - pCenter.getY();
    	IVector Iv2 = new IVector(vector2);
    	
    	double angStart = getAngleBetweenVectors(Iv2, Iv0);
    	double angStart1 = angStart;
    	
    	double diferY = pCenter.getY() - pStart.getY();
    	if (diferY > 0.001) { angStart = angStart + 180; }
    	
    	System.out.println("pcY: " + pCenter.getY() + "  psY: " + pStart.getY() + "  diferY( pcY - psY): " + diferY);
    	System.out.println("angStart1: " + angStart1 + "  angleStart: " + angStart);
    	
		
		double angleIncr = 5.0;
		int np = (int)(360.0 / angleIncr);
		double x, y, angle;
		double z = this.pStart.z;
		double r = this.getRadius();
		
		this.auxiliarPoints = new IPoint3d[np];
		
		for (int i=0; i<np; i++)
		{
			angle = angStart + (angleIncr * (i + 1));
			x = (r * Math.cos(angle*Math.PI/180)) + this.getCenter().x;
			y = (r * Math.sin(angle*Math.PI/180)) + this.getCenter().y;
			auxiliarPoints[i] = new IPoint3d(x,y,z);
		}
	}
	
//  ****************************************************************************    
	
    /** Returns the angle between two vectors. */
    private double getAngleBetweenVectors(IVector v1,IVector v2)
	{
		double dot = v1.dot(v2);
		double normV1 = v1.norm();
		double normV2 = v2.norm();
		double angle = Math.toDegrees(Math.acos(dot/(normV1*normV2)));
		return angle;    
	} 		
		
//  ****************************************************************************
	
	/** Returns the auxiliarPoints variable. */
	public IPoint3d[] getAuxiliarPoints()
	{
		return this.auxiliarPoints;
	}

//  ****************************************************************************
}
