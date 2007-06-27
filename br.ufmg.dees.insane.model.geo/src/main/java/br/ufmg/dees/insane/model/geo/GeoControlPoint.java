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

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The Geometric Control Point used to draw de curves.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 25/06/2007
 * @version 26/06/2007
 */
public class GeoControlPoint implements Serializable {
 
	private static final long serialVersionUID = 1L;
    private int nParts = 1;
	private IPoint3d[] discrete;
	private IPoint3d ctrl;
	
	
//  ****************************************************************************
	
	public GeoControlPoint(IPoint3d p3d)
	{
		this.ctrl = p3d;
	}
	
//  ****************************************************************************
	
	public void setNParts(int np) {
		this.nParts = np;
		this.discrete();
	}
	
//  ****************************************************************************
	
	public int getNParts( ) {
		return nParts;
	}
	
//  ****************************************************************************
	
	public void setDiscrete(IPoint3d[] discret) {
		discrete = new IPoint3d[discret.length];
		for (int count = 0; count < discret.length; count++) {
			this.discrete[count] = discret[count];
		}
	}
	
//  ****************************************************************************
	
	public IPoint3d[] getDiscrete( ) {
		return discrete;
	}
	
//  ****************************************************************************
	
	private void discrete( ) 
	{
		discrete = new IPoint3d[1];
		discrete[0] = this.ctrl;
	}

	
//	****************************************************************************	
	
	/**
	 * @return the ctrl
	 */
	public IPoint3d getCPCoords() {
		return ctrl;
	}

	/**
	 * @param ctrl the ctrl to set
	 */
	public void setCPCoords(IPoint3d ctrl) {
		this.ctrl = ctrl;
	}
	
//  ****************************************************************************
}

