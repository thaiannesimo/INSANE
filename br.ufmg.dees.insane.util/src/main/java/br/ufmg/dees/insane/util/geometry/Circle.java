package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A class representing a circle.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   03/07/2007
 * @version 04/07/2007
 */
public class Circle extends Curve implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private IPoint3d pCenter;
	private IPoint3d pStart;
	
//  ****************************************************************************
	
	/**  The default constructor. */
	public Circle() {}
	
	/**
	 * @param pcenter
	 * @param pStart
	 */
	public Circle(IPoint3d center, IPoint3d pStart) {
		this.pCenter = center;
		this.pStart = pStart;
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
}
