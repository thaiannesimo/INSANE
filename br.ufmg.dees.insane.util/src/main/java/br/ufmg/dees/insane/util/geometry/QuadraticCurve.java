package br.ufmg.dees.insane.util.geometry;

import br.ufmg.dees.insane.util.IPoint3d;

public class QuadraticCurve extends Curve {
	
	private static final long serialVersionUID = 1L;
	private IPoint3d pIni;
	private IPoint3d pEnd;
	private IPoint3d ctrl;
	
//*****************************************************************************
	
	public QuadraticCurve() {}

	
//*****************************************************************************
	
	public QuadraticCurve(IPoint3d p1, IPoint3d ctrl, IPoint3d p2) 
	{
		this.pIni = p1;
		this.ctrl = ctrl;
		this.pEnd = p2;
	}
	
//*****************************************************************************
	
	public IPoint3d getPIni() {
		return pIni;
	}
	
//*****************************************************************************
	
	public IPoint3d getPEnd() {
		return pEnd;
	}
	
//*****************************************************************************
	
	public IPoint3d getGeoControlPoint() {
		return ctrl;
	}


//*****************************************************************************
}

