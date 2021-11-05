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

package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a Timoshenko beam for the smoothing point
 * interpolation method (SPIM)
 * @author Felipe Pereira
 * @since april 2021
 * @version april 2021
 */
public class TimoshenkoBeamSPIM extends Beam {

	private static final long serialVersionUID = 1L;

	/**
	 * Construct a new Timoshenko (SPIM) beam 
	 */
	public TimoshenkoBeamSPIM() {

	}

	// This method returns the label of this class (TimoshenkoBeamSPIM)
	@Override
	public String getLabel() {

		return "TimoshenkoBeamSPIM";
	}

	@Override
	public int getDominion() {
		return 1;
	}

	/**
	 * Defining the matrix B. This matrix is used to create the stiffness matrix
	 * of a smoothing domain
	 */
	@Override
	public IMatrix getSmoothedInternalVariablesOperator(IMatrix shape, IMatrix smoothedShapes, IMatrix coords) {

		// Initialization of the internal variables operator
		IMatrix b = new IMatrix(2, 2 * smoothedShapes.getNumCol());

		for (int i = 0; i < smoothedShapes.getNumCol(); i++) {

			b.setElement(0, (2 * i) + 1, smoothedShapes.getElement(0, i));
			b.setElement(1, (2 * i), smoothedShapes.getElement(0, i));
			b.setElement(1, (2 * i) + 1, -shape.getElement(0, i));
	}
		
		return b;
		
	}
  @Override
  public double getMeshfreeIntegrationFactor(IMatrix shape, IMatrix cartesianNodalCoordsMatrix, GeometricProperties gps) {
    return (1.0);
  }
    
  
  /**
   * Getting the labels of the degrees of freedom of this model
   * @return spv degrees of freedom of the model
   */
  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dy");
    spv.addPointValue("Rz");
    return spv;
  }


	//This method receives the GlobalCartesianNodalCoords matrix and returns
	//the LocalCartesianNodalCoords
	@Override
	public IMatrix getLocalCartesianNodalCoordsMatrix(IMatrix cn) {
		return cn;
	}

	//Returning the terms of the constitutive matrix
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(2, 2);
		d.setIdentity();
		d.setElement(0, 0, e.getElement(3, 3)); //Getting the shear modulus (G)
		d.setElement(1, 1, e.getElement(0, 0)); //Getting the Young modulus (E)
		return d;
	}

	//Returning the terms of the constitutive matrix modified by the geometric properties
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		IMatrix eAux = new IMatrix(2, 2);
		eAux.setIdentity();
		eAux.setElement(0, 0, e.getElement(1, 1) * gps.getInertiaZ()); //E*Iz product 
		eAux.setElement(1, 1, e.getElement(0, 0) * (gps.getArea()*gps.getFormFactorY())); //G*A*shearfactor product
		return eAux;
	}

	@Override
	public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords, 
			IVector nodalFieldVariables) {
		return this.getSmoothedInternalVariablesOperator(shapes, smoothedShapes, coords);
	}

	@Override
	public IMatrix getStateVariablesOperator(IMatrix n2, IVector n1, IMatrix c) {
		IMatrix n = new IMatrix(2 * n1.getSize(), 2 * n1.getSize());
		
		for (int i = 0; i < n1.getSize(); i++) {
			n.setElement(i * 2, i * 2, n1.getElement(i));
			n.setElement(i * 2 + 1, i * 2 + 1, n1.getElement(i));
		}
		
		return n;
	}


}