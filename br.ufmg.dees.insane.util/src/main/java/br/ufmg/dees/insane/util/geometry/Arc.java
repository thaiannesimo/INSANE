package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

public class Arc extends Curve implements Serializable {


	private static final long serialVersionUID = 1L;
	
	private IPoint3d center;
	private IPoint3d start;
	private IPoint3d end;
	
	
	/**  The default constructor. */
	public Arc() {}
	
	/**
	 * @param center
	 * @param start
	 * @param end
	 */
	public Arc(IPoint3d center, IPoint3d start, IPoint3d end) 
	{
		this.center = center;
		this.start = start;
		this.end = end;
	}
	
	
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
	
	
	
	
	

}
