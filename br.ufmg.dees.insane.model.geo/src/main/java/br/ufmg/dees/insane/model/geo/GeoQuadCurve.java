/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
* 
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or any later version.
* 
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
* 
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*/
package br.ufmg.dees.insane.model.geo;

import java.awt.geom.QuadCurve2D;
import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

public class GeoQuadCurve extends QuadCurve2D.Double implements Serializable {
	

	private static final long serialVersionUID = 1L;
	private IPoint3d pIni;
	private IPoint3d pEnd;
	private GeoControlPoint ctrl;
	private int nParts = 1;
	private IPoint3d[] discrete;
	private boolean isFrame = true;
	
//*****************************************************************************
	
	public GeoQuadCurve() {}

	
//*****************************************************************************
	
	public GeoQuadCurve(IPoint3d p1, GeoControlPoint ctrl, IPoint3d p2) 
	{
		this.pIni = p1;
		this.ctrl = ctrl;
		this.pEnd = p2;
		this.discrete();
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
	
	public GeoControlPoint getGeoControlPoint() {
		return ctrl;
	}

//*****************************************************************************
	
	public void setNParts(int np) {
		this.nParts = np;
		this.discrete();
	}
	
//*****************************************************************************
	
	public int getNParts( ) {
		return nParts;
	}
	
//*****************************************************************************
	
	public void setDiscrete(IPoint3d[] discret) {
		this.discrete = (IPoint3d[])discret.clone();
	}
	
//*****************************************************************************
	
	private void discrete( ) 
	{
		double nx, ny, t, n;
		double p1x, p1y, p2x, p2y, ctrlx, ctrly;
		p1x = pIni.getX();
		p1y = pIni.getY();
		p2x = pEnd.getX();
		p2y = pEnd.getY();
		ctrlx = ctrl.getCPCoords().getX();
		ctrly = ctrl.getCPCoords().getY();
		discrete = new IPoint3d[nParts+1];
		for (int count = 0; count <= nParts; count++) 
		{
			t = (double)count/nParts;
			n = 2;
			nx = -p1x*Math.pow(t,2)+p1x+Math.pow(t,2)*p2x-n*Math.pow(t,2)*(ctrlx-p1x)+n*t*(ctrlx-p1x);
			ny = -p1y*Math.pow(t,2)+p1y+Math.pow(t,2)*p2y-n*Math.pow(t,2)*(ctrly-p1y)+n*t*(ctrly-p1y);
		
		discrete[count] = new IPoint3d(new IPoint3d(nx,ny,0));
		}
	}	

//*****************************************************************************
	
	public IPoint3d[] getDiscrete( ) {
		return discrete;
	}
	

//*****************************************************************************
	
	public void setIsFrame(boolean a){
		isFrame = a;
	}
	
//*****************************************************************************
	
	public boolean isFrame(){
		return isFrame;
	}
	
//*****************************************************************************
}
