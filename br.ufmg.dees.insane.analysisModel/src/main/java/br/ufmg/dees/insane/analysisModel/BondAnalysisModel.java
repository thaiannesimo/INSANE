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
package br.ufmg.dees.insane.analysisModel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.PointValueArray;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.scalarFunction.Increment;

/**
 * A class representing an analysis model of a LinkElement.
 * @author Saulo Silvestre de Castro
 * @since June 2012
 */
public abstract class BondAnalysisModel extends AnalysisModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Returns the local stiffness matrix for the type of LinkAnalysisModel.
	 * @param properties The properties array for the element.
	 * @return The local stiffness matrix for the type of FrameAnalysisModel.
	 */
	public abstract IMatrix getLocalStiffnessMatrix(double[] properties);

	
	/**
	 * Returns the local internal force for the type of BondAnalysisModel.
	 * @param properties The properties array for the element.
	 * @param prevU  nodal displacements in global coordinates in previous iteration.
	 * @param u A vector containing nodal displacements in global coordinates.
	 * @param f A vector containing actions at extremities.
	 * @param prevF A vector containing actions at extremities at previous iteration.
	 * @return The local internal force vector for the type of BondAnalysisModel.
	 */
	public IVector getLocalInternalForceVector(IVector prevU, IVector u, IVector prevF, IVector f) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/**
	 * Returns the transformation matrix for the type of BondAnalysisModel.
	 * @param teta Orientation of the local axis.
	 * @return The local stiffness matrix for the type of BondAnalysisModel.
	 */
	public abstract IMatrix getTransformationMatrix(double teta);

		
	/** 
	 * Returns a list of points in it's final position.
	 * @param displacementDiagrams The displacements of a set of points.
	 * @return A list of points in it's final position.
	 */
	public abstract Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams);
	
}
