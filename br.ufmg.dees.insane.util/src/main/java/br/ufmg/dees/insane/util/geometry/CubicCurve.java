package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A class representing a cubic curve.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   30/06/2007
 * @version 16/08/2007
 */
public class CubicCurve extends Curve implements Serializable {

	
	private static final long serialVersionUID = 1L;
	private IPoint3d pIni;
	private IPoint3d pEnd;
	private IPoint3d ctrl1;
	private IPoint3d ctrl2;
	
//  ****************************************************************************
	
	/** The default constructor. */
	public CubicCurve() {}

	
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
		double nx, ny, t;
		double p1x, p1y, p2x, p2y, ctrl1x, ctrl1y, ctrl2x, ctrl2y;
		p1x = pIni.getX();
		p1y = pIni.getY();
		p2x = pEnd.getX();
		p2y = pEnd.getY();
		ctrl1x = ctrl1.getX();
		ctrl1y = ctrl1.getY();
		ctrl2x = ctrl2.getX();
		ctrl2y = ctrl2.getY();
		IPoint3d[] mapping = new IPoint3d[this.getNParts()+1];
		for (int count = 0; count <= this.getNParts(); count++) 
		{
			t = (double)count/this.getNParts();
			nx = -p1x*Math.pow(t,3)+3*p1x*Math.pow(t,2)+p1x+p2x*Math.pow(t,3)+3*Math.pow(t,3)*ctrl1x-6*Math.pow(t,2)*ctrl1x-3*t*p1x+3*t*ctrl1x-3*Math.pow(t,3)*ctrl2x+3*Math.pow(t,2)*ctrl2x;
			ny = -p1y*Math.pow(t,3)+3*p1y*Math.pow(t,2)+p1y+p2y*Math.pow(t,3)+3*Math.pow(t,3)*ctrl1y-6*Math.pow(t,2)*ctrl1y-3*t*p1y+3*t*ctrl1y-3*Math.pow(t,3)*ctrl2y+3*Math.pow(t,2)*ctrl2y;
			mapping[count] = new IPoint3d(nx,ny, pIni.getZ());
		}
		this.setDiscrete(mapping);
	}	
	
//  ****************************************************************************
}
