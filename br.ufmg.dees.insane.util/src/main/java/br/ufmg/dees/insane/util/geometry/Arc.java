package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A class representing an arc.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   03/07/2007
 * @version 05/07/2007
 */
public class Arc extends Curve implements Serializable {

	private static final long serialVersionUID = 1L;
	private IPoint3d center;
	private IPoint3d start;
	private IPoint3d end;
	private IPoint3d aux;
	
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
}
