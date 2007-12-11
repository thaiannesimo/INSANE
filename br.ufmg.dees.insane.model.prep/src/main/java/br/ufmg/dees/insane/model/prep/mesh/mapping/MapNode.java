/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
package br.ufmg.dees.insane.model.prep.mesh.mapping;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A class to represents a map node.
 * @author Brugiolo, Marcos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since January, 2005
 * @version 06/12/2007
 */
public class MapNode {
	
	private IPoint3d p3d;

//  ****************************************************************************
	
	/**
	 * The default constructor.
	 * @param p The new 3d point.
	 */
	public MapNode(IPoint3d p) {
		this.p3d = p;
	}

//  ****************************************************************************
	
	/**
	 * @return the p3d
	 */
	public IPoint3d getP3d() {
		return p3d;
	}


	/**
	 * @param p3d the p3d to set
	 */
	public void setP3d(IPoint3d p3d) {
		this.p3d = p3d;
	}
	

//  ****************************************************************************
}
