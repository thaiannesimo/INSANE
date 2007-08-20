package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/** A class representing a circle.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   03/07/2007
 * @version 20/08/2007
 */
public class Circle extends Curve implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private IPoint3d pCenter;
	private IPoint3d pStart;
	private IPoint3d [] auxiliarPoints;
	private int drawPlane = 1;
	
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
	
	
	/**
	 * @param pcenter
	 * @param pStart
	 */
	public Circle(IPoint3d center, IPoint3d pStart, int dp) 
	{
		this.pCenter = center;
		this.pStart = pStart;
		this.drawPlane = dp;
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
	
	/** Sets the number of parts to discrete this curve. */
	public void setNParts(int np) 
	{
		super.setNParts(np);
		this.discrete();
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
    	
    	double diferY = pStart.getY() - pCenter.getY();
    	if (diferY < 0) { angStart = 360 - angStart; }

		double angleIncr = 5.0;
		int np = (int)(360.0 / angleIncr);
		double x = 0;  double y = 0;  double z = 0;
		double c1, c2, angle;
		
		this.auxiliarPoints = new IPoint3d[np];
		
		if (this.getRadius() > 0) 
		{
			for (int i=0; i<np; i++)
			{
				angle = angStart + (angleIncr * (i + 1));
				c1 = this.getRadius() * Math.cos(angle*Math.PI/180);
				c2 = this.getRadius() * Math.sin(angle*Math.PI/180);
				
				switch (drawPlane)
				{
					case 1: // draw plane = XY
					{ x = c1 + pCenter.x;  y = c2 + pCenter.y;  z = pCenter.z;  break; }
					
					case 2: // draw plane = XZ
					{ x = c1 + pCenter.x;  y = pCenter.y;  z = c2 + pCenter.z;  break; }
					
					case 3: // draw plane = YZ
					{ x = pCenter.x;  y = c2 + pCenter.y;  z = c1 + pCenter.z;  break; }
				}
				auxiliarPoints[i] = new IPoint3d(x,y,z);
			}// for
		} // if
	}
	
//  ****************************************************************************
	
	/** Its discretize this curve. */
	private void discrete() 
	{
		double angleIncr = 360.0 / this.getNParts();
		double x = 0;  double y = 0;  double z = 0;
		double c1, c2, angle;
		
		IPoint3d[] mapping = new IPoint3d[this.getNParts()];
		
		if (this.getRadius() > 0) 
		{
			for (int i=0; i<this.getNParts(); i++)
			{
				angle = angleIncr * i;
				c1 = this.getRadius() * Math.cos(angle*Math.PI/180);
				c2 = this.getRadius() * Math.sin(angle*Math.PI/180);
				
				switch (drawPlane)
				{
					case 1: // draw plane = XY
					{ x = c1 + pCenter.x;  y = c2 + pCenter.y;  z = pCenter.z;  break; }
					
					case 2: // draw plane = XZ
					{ x = c1 + pCenter.x;  y = pCenter.y;  z = c2 + pCenter.z;  break; }
					
					case 3: // draw plane = YZ
					{ x = pCenter.x;  y = c2 + pCenter.y;  z = c1 + pCenter.z;  break; }
				}
				mapping[i] = new IPoint3d(x,y,z);
			}// for
		} // if

		this.setDiscrete(mapping);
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
	
	/** Sets the auxiliarPoints variable. */
	public void setAuxiliarPoints(IPoint3d [] auxPoints)
	{
		this.auxiliarPoints = auxPoints;
	}	

//  ****************************************************************************	
	/**
	 * @return the drawPlane
	 */
	public int getDrawPlane() {
		return drawPlane;
	}

//  ****************************************************************************	
	
	/**
	 * @param drawPlane the drawPlane to set
	 */
	public void setDrawPlane(int drawPlane) {
		this.drawPlane = drawPlane;
	}
	
//  ****************************************************************************
}


