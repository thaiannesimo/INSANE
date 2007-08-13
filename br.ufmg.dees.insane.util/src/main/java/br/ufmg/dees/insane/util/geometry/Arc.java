package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class representing an arc.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   03/07/2007
 * @version 02/08/2007
 */
public class Arc extends Curve implements Serializable {

	private static final long serialVersionUID = 1L;
	private IPoint3d center;
	private IPoint3d start;
	private IPoint3d end;
	private IPoint3d aux;
	private IPoint3d [] auxiliarPoints;
	private double angStart;
	private double angArc;
	
//  ****************************************************************************	
	/**  The default constructor. */
	public Arc() {}
	
	/**
	 * @param center
	 * @param start
	 * @param end
	 */
	public Arc(IPoint3d center, IPoint3d start, IPoint3d end, IPoint3d aux) 
	{
		this.center = center;
		this.start = start;
		this.end = end;
		this.aux = aux;
		this.makeAuxiliarPoints();
	}
	
	
//  ****************************************************************************	
	/**
	 * @return the center
	 */
	public IPoint3d getCenter() {
		return center;
	}
	/**
	 * @param center the center to set
	 */
	public void setCenter(IPoint3d center) {
		this.center = center;
	}
	
//  ****************************************************************************	
	/**
	 * @return the end
	 */
	public IPoint3d getEnd() {
		return end;
	}
	/**
	 * @param end the end to set
	 */
	public void setEnd(IPoint3d end) {
		this.end = end;
	}
	
//  ****************************************************************************	
	
	/**
	 * @return the start
	 */
	public IPoint3d getStart() {
		return start;
	}
	/**
	 * @param start the start to set
	 */
	public void setStart(IPoint3d start) {
		this.start = start;
	}


//  ****************************************************************************
	
	/**
	 * @return the auxiliar point
	 */
	public IPoint3d getAuxiliarPoint() {
		return aux;
	}

	/**
	 * @param aux the auxiliar point to set
	 */
	public void setAuxiliarPoint(IPoint3d aux) {
		this.aux = aux;
	}
	
//  ****************************************************************************
	
	/**
	 * @return the radius
	 */
	public double getRadius() 
	{
		double r = this.center.distance(this.start);
		return r;
	}	
	
//  ****************************************************************************
	
	/** Returns the auxiliarPoints variable. */
	public IPoint3d[] getAuxiliarPoints()
	{
		return this.auxiliarPoints;
	}	
	
//  ****************************************************************************
	
	/** Sets the auxiliarPoints variable. */
	public void setAuxiliarPoints(IPoint3d [] auxPoints)
	{
		this.auxiliarPoints = auxPoints;
	}	
	
//  ****************************************************************************	
	/**
	 * @return the angArc
	 */
	public double getAngArc() {
		return angArc;
	}

	/**
	 * @param angArc the angArc to set
	 */
	public void setAngArc(double angArc) {
		this.angArc = angArc;
	}

//  ****************************************************************************
	
	/**
	 * @return the angStart
	 */
	public double getAngStart() {
		return angStart;
	}

	/**
	 * @param angStart the angStart to set
	 */
	public void setAngStart(double angStart) {
		this.angStart = angStart;
	}	

//  ****************************************************************************


	/** Makes an array of 3d points to mapping the arc. */
	private void makeAuxiliarPoints()
	{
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
    	
    	angStart = getAngleBetweenVectors(Iv2, Iv0);
    	angArc   = getAngleBetweenVectors(Iv1, Iv2);
    	
    	//double angStart1 = angStart;
    	
    	//double diferY = start.getY() - center.getY();
    	if (start.getY() <= center.getY())
    		{ angStart = 360 - angStart;}
    	
    	if (angStart == 360.0) { angStart = 0.0;}
    	
    	//System.out.println("psY: " +  start.getY() + "  pcY: " + center.getY() + "  diferY( psY - pcY): " + diferY);
    	//System.out.println("angStart1: " + angStart1 + "  angleStart: " + angStart + "  angleArc: " + angArc);
    	
		double angleIncr = 5.0;
		if (angArc < 5.0) {angArc = 5.0; }
		int np = (int)Math.round(angArc / angleIncr);
		double x, y, angle;
		double z = this.start.z;
		double r = this.getRadius();
		
		this.auxiliarPoints = new IPoint3d[np];
		
		for (int i=0; i<np; i++)
		{
			angle = angStart + (angleIncr * (i + 1));
			x = (r * Math.cos(angle*Math.PI/180)) + this.getCenter().x;
			y = (r * Math.sin(angle*Math.PI/180)) + this.getCenter().y;
			auxiliarPoints[i] = new IPoint3d(x,y,z);
		}
		
		if (np >=1) { this.setEnd(auxiliarPoints[np-1]); }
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
}
