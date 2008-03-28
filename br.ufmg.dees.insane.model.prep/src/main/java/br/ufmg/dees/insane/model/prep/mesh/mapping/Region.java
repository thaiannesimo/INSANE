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

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class representing a region.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   03/12/2007
 * @version 10/12/2007
 */
public class Region {
	
	private Face faceMap;
	private ArrayList<Boundary> boundaryList; 
	private IPoint3d firstPoint;
	private IPoint3d centerPoint;
	
//  ****************************************************************************
	
	/** The default constructor. */
	public Region() {
		this.boundaryList = new ArrayList<Boundary>(4);
	}

//  ****************************************************************************
	
	/**
	 * @return the faceMap
	 */
	public Face getFaceMap() {
		return faceMap;
	}

	/**
	 * @param faceMap the faceMap to set
	 */
	public void setFaceMap(Face faceMap) {
		this.faceMap = faceMap;
	}

//  ****************************************************************************
	
	/**
	 * @return the boundaryList
	 */
	public ArrayList<Boundary> getBoundaryList() {
		return boundaryList;
	}
	
	/**
	 * @param b the boundary to be add.
	 */
	public void addBoundary(Boundary b) {
		this.boundaryList.add(b);
	}	

	/**
	 * @param boundaryList the boundaryList to set
	 */
	public void setBoundaryList(ArrayList<Boundary> boundaryList) {
		this.boundaryList = boundaryList;
	}	
	
//  ****************************************************************************	

	/**
	 * @return the firstPoint
	 */
	public IPoint3d getFirstPoint() {
		return firstPoint;
	}

	/**
	 * @param firstPoint the firstPoint to set
	 */
	public void setFirstPoint(IPoint3d firstPoint) {
		this.firstPoint = firstPoint;
	}
	
//  ****************************************************************************
	
	/**
	 * @return the centerPoint
	 */
	public IPoint3d getCenterPoint() {
		return centerPoint;
	}

	/**
	 * @param centerPoint the centerPoint to set
	 */
	public void setCenterPoint(IPoint3d centerPoint) {
		this.centerPoint = centerPoint;
	}	
	
//  ****************************************************************************
	
	/**
	 * This method returns an integer to indicate the plane of this region.
	 * @return 1= XY Plane or 2= XZ Plane or 3= YZ Plane or 4= slopped plane.
	 */
    /** {@inheritDoc} */
	public int getWorkPlane(Boundary boundary) {
		int plane = 4;
		
		IPoint3d p0 = boundary.getPoints().get(0);
		double deltaX = p0.getX() - this.centerPoint.getX();
		double deltaY = p0.getY() - this.centerPoint.getY();
		double deltaZ = p0.getZ() - this.centerPoint.getZ();
		
		if (deltaZ == 0) {
			plane = 1; // XY plane
		} else if (deltaY == 0) {
			plane = 2; // XZ pnale
		} else if (deltaX == 0) {
			plane = 3; // YZ plane
		} else {
			plane = 4; // slopped plane
		}

		return plane;
	}

//  ****************************************************************************
}
