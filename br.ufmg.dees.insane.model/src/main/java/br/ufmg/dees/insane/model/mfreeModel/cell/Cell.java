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

package br.ufmg.dees.insane.model.mfreeModel.cell;

import java.util.ArrayList;
import java.util.TreeSet;

import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class representing a Mesh Free cell.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since May 2009, last modified October 2009
 **/

public interface Cell {

	/**
	 * @return the mfShape
	 */
	public abstract MfreeShape getMfShape();
	
	/**
	 * @param mfShape the mfShape to set
	 */
	public abstract void setMfShape(MfreeShape mfShape);
	
	/**
	 * Sets cell's support domain, which is comprised of all field nodes whose
	 * influence domains touch the cell's interior or boundaries.
	 * @param nodes The nodes.
	 */
	public abstract void setSupportDomain(ArrayList<MfreeNode> nodes);
	
	/**
	 * Gets cell's support domain.
	 * @return This cell's support domain.
	 */
	public abstract ArrayList<MfreeNode> getSupportDomain();

	/**
	 * Finds this cell's support domain given an ArrayList of mesh free nodes.
	 * @param domainNodes The ArrayList of MfreeNode of the problem domain.
	 * @return An ArrayList containing this cell's support domain.
	 */
	public abstract ArrayList<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode> domainNodes);
	
	/**
	 * Finds a point's support domain given an ArrayList of mesh free nodes. 
	 * @param x The Cartesian Coordinates of the point of interest, i.e., a degeneration.
	 * @param cellSupportNodes The ArrayList of mesh free nodes comprising the support domain of a cell.
	 * @return An ArrayList of mesh free nodes forming its support domain.
	 */
	public abstract ArrayList<MfreeNode> findPointSupportDomain(IPoint3d x, ArrayList<MfreeNode> cellSupportNodes);
	
	/**
	 * Finds a point's support domain given a set of mesh free nodes. 
	 * @param x The Cartesian Coordinates of the point of interest, i.e., a degeneration.
	 * @param cellSupportNodes The set of mesh free nodes comprising the support domain of a cell.
	 * @return A set of mesh free nodes forming its support domain.
	 */
	public abstract TreeSet<MfreeNode> findPointSupportDomain(IPoint3d x, TreeSet<MfreeNode> cellSupportNodes);
	
	/**
	 * Finds this cell's local number of equations.
	 * @param sd The ArrayList containing the mesh free nodes comprising this cell support domain.
	 * @return This cell's local number of equations.
	 */
	public abstract int[] getCellLocalEquationsNumber();
	
	/**
	 * Finds this cell's local number of equations.
	 * @param sd The ArrayList containing the mesh free nodes comprising this cell support domain.
	 * @return This cell's local number of equations.
	 */
	public abstract void setCellLocalEquations();
	
//	/**
//	 * Return the number of degress of freedom of this MfreeCell.
//	 * @return The number of degrees of freedom.
//	 */
//	public abstract int getCellNumberOfDegreesOfFreedom();

}
