package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A class representing a cubic curve.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   30/06/2007
 */
public class CubicCurve extends Curve implements Serializable {

	
	private static final long serialVersionUID = 1L;
	private IPoint3d pIni;
	private IPoint3d pEnd;
	private IPoint3d ctrl1;
	private IPoint3d ctrl2;
	
//  ***************************************************************************
	
	/** The default constructor. */
	public CubicCurve() {}

//  ****************************************************************************
	
	/** This constructor receives four points. */
	public CubicCurve(IPoint3d p1, IPoint3d ctrl1, IPoint3d ctrl2, IPoint3d p2) 
	{
		this.pIni = p1;
		this.ctrl1 = ctrl1;
		this.ctrl2 = ctrl2;
		this.pEnd = p2;
	}	
	
//  ****************************************************************************
	
	/** Return the initial point of the curve. */
	public IPoint3d getPIni() {
		return pIni;
	}
	
//  ****************************************************************************
	
	/** Return the end point of the curve. */
	public IPoint3d getPEnd() {
		return pEnd;
	}

//  ****************************************************************************
	
	/** Return the first control point of the curve. */
	public IPoint3d getControlPoint1()
	{
		return ctrl1;
	}	
	
	
//  ****************************************************************************
	
	/** Return the second control point of the curve. */
	public IPoint3d getControlPoint2()
	{
		return ctrl2;
	}		
	
//  ****************************************************************************
}
