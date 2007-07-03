package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

public class Circle extends Curve implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private IPoint3d center;
	private double radius;
	
	
	/**  The default constructor. */
	public Circle() {}
	
	/**
	 * @param center
	 * @param radius
	 */
	public Circle(IPoint3d center, double radius) {
		this.center = center;
		this.radius = radius;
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
	 * @return the radius
	 */
	public double getRadius() {
		return radius;
	}
	/**
	 * @param radius the radius to set
	 */
	public void setRadius(double radius) {
		this.radius = radius;
	}
	
	

}
