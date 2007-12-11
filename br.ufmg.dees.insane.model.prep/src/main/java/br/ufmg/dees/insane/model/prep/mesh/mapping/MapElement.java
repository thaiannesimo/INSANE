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

import java.util.ArrayList;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A class to represents a map element.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/12/2007
 * @version 07/12/2007
 */
public class MapElement {

    private IPoint3d[] allPoints;
    private IPoint3d[] boundaryPoints;
    private char elemType;
    private char elemFamily;
    private ArrayList<IPoint3d> ccwBoundaryPoints;
    private ArrayList<IPoint3d> internalPoints;
    
//  ****************************************************************************
	
	/**
	 * @param connectivite The points in the interior of the element.
	 * @param boundary The points on the element's boundary.
	 * @param elemType The type Q or T.
	 * @param elemFamily The family S or L.
	 */
	public MapElement(IPoint3d[] connectivite, IPoint3d[] boundary, char elemType, char elemFamily) {
		this.allPoints = connectivite;
		this.boundaryPoints = boundary;
		this.elemType = elemType;
		this.elemFamily = elemFamily;
		
		this.makeCCWBoundaryPoints();
		this.makeInternalPointsList();
	}

//  ****************************************************************************

	/**
	 * @return the allPoints
	 */
	public IPoint3d[] getAllPoints() {
		return allPoints;
	}

	/**
	 * @return the boundaryPoints
	 */
	public IPoint3d[] getBoundaryPoints() {
		return boundaryPoints;
	}

//  ****************************************************************************
	
	/**
	 * @return the elemType
	 */
	public char getElemType() {
		return elemType;
	}

	/**
	 * @param elemType the elemType to set (Q or T).
	 */
	public void setElemType(char elemType) {
		this.elemType = elemType;
	}

//  ****************************************************************************
	
	/**
	 * @return the elemFamily
	 */
	public char getElemFamily() {
		return elemFamily;
	}

	/**
	 * @param elemFamily the elemFamily to set (S or L).
	 */
	public void setElemFamily(char elemFamily) {
		this.elemFamily = elemFamily;
	}
	
//  ****************************************************************************	
	
	/**
	 * Returns the element's boundary points organized 
	 * at a counter clock wise orientation list.
	 * @return the ccwBoundaryPoints
	 */
	public ArrayList<IPoint3d> getCcwBoundaryPoints() {
		return ccwBoundaryPoints;
	}
	
	/**
	 * @return the internalPoints
	 */
	public ArrayList<IPoint3d> getInternalPoints() {
		return internalPoints;
	}	

//  ****************************************************************************
	
	/**
	 * Makes a counter clock wise orientation list 
	 * with the points on the element's boundary.
	 */
	private void makeCCWBoundaryPoints() {
		
		//System.out.println();
		//System.out.println("Pontos no contorno [ccw]:");
		ccwBoundaryPoints = new ArrayList<IPoint3d>();
		for (int i = (this.getBoundaryPoints().length - 1); i >= 0; i--) {
			IPoint3d p3d = this.getBoundaryPoints()[i];
			ccwBoundaryPoints.add(p3d);
			//System.out.println("P[" + i + "]= " + "(" + p3d.x + " , " + p3d.y + " , " + p3d.z + ")");
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Makes a list with the element's internal points.
	 */
	private void makeInternalPointsList() {
		//System.out.println();
		//System.out.println("Pontos internos:");
		
		internalPoints = new ArrayList<IPoint3d>();
		for (int i = 0; i < this.allPoints.length; i++) {
			IPoint3d p3d = allPoints[i];
			if (!ccwBoundaryPoints.contains(p3d)) {
				internalPoints.add(p3d);
				//System.out.println("P[" + i + "]= " + "(" + p3d.x + " , " + p3d.y + " , " + p3d.z + ")");
			}
		}
	}

//  ****************************************************************************
}
