package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A class representing a quadratic curve.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   30/06/2007
 */
public class QuadraticCurve extends Curve implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private IPoint3d pIni;
	private IPoint3d pEnd;
	private IPoint3d ctrl;
	
//  ***************************************************************************
	
	/**  The default constructor. */
	public QuadraticCurve() {}

//  ****************************************************************************
	
	/** This constructor receives three points. */
	public QuadraticCurve(IPoint3d p1, IPoint3d ctrl, IPoint3d p2) 
	{
		this.pIni = p1;
		this.ctrl = ctrl;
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
	
	/** Return the control point of the curve. */
	public IPoint3d getControlPoint() {
		return ctrl;
	}

//  ****************************************************************************
}

