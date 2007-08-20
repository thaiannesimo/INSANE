package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

/** A class representing a quadratic curve.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   30/06/2007
 * @version 20/08/2007
 */
public class QuadraticCurve extends Curve implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private IPoint3d pIni;
	private IPoint3d pEnd;
	private IPoint3d ctrl;
	
//  ****************************************************************************
	
	/**  The default constructor. */
	public QuadraticCurve() {}

	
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
	
	/** Sets the number of parts to discrete this curve. */
	public void setNParts(int np) 
	{
		super.setNParts(np);
		this.discrete();
	}
	
//  ****************************************************************************
	
	/** Its discretize this curve. */
	private void discrete() 
	{
		double nx, ny, t, n;
		double p1x, p1y, p2x, p2y, ctrlx, ctrly;
		p1x = pIni.getX();
		p1y = pIni.getY();
		p2x = pEnd.getX();
		p2y = pEnd.getY();
		ctrlx = ctrl.getX();
		ctrly = ctrl.getY();
		IPoint3d[] mapping = new IPoint3d[this.getNParts()+1];
		for (int count = 0; count <= this.getNParts(); count++) 
		{
			t = (double)count/this.getNParts();
			n = 2;
			nx = -p1x*Math.pow(t,2)+p1x+Math.pow(t,2)*p2x-n*Math.pow(t,2)*(ctrlx-p1x)+n*t*(ctrlx-p1x);
			ny = -p1y*Math.pow(t,2)+p1y+Math.pow(t,2)*p2y-n*Math.pow(t,2)*(ctrly-p1y)+n*t*(ctrly-p1y);
			mapping[count] = new IPoint3d(nx,ny, pIni.getZ());
		}
		this.setDiscrete(mapping);
	}
	
//  ****************************************************************************
}

