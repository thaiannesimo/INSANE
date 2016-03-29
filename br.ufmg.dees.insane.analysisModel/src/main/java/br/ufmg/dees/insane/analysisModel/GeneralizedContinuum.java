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

import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing an analysis model for generalized continua.
 * 
 * @author Lapo Gori
 * @since March 2016
 */
public abstract class GeneralizedContinuum extends AnalysisModel {


	private static final long serialVersionUID = 1L;

	/**
	 * Constructs an analysis model for a generalized continuum.
	 */
	public GeneralizedContinuum() {
		// TODO Auto-generated constructor stub
	}
	/** 
	 * Returns the jacobian matrix.
	 * @param dl The matrix of local derivates.
	 * @param cN The matrix of nodal coordinates.
	 * @return dl * cN The jacobian matrix.
	 */
	protected IMatrix getJacobian(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
		jacobian.mul(dl, cN);
		return jacobian;
	}	
	
	
	/** {@inheritDoc} */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
		jacobian.mul(dl, cN);
		double detJ = jacobian.determinantLU();
		return detJ;
	}
	
	/** {@inheritDoc} */
	@Override
	public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
		double[] angles = {0, 0, 0};
		return angles;
	}
	
	/** {@inheritDoc} */
	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		return s;
	}

	/*
	 *  Methods that guarantee the communication with the constitutive models framework
	 */

	//Constitutive Operators
	
	/**
	 * Mounts the generalized constitutive operator for the analysis model type, using the 
	 * informed matrix of material properties. The operator is represented by a fourth-order 
	 * tensor, with dimension dependent on the peculiar generalized continuum considered.
	 * 
	 * @param e The matrix of material properties.
	 * @return The tensor representing the transformation between generalized dual internal 
	 * 			variables tensor and the generalized internal variables tensor.
	 */
	public abstract Tensor getGeneralizedDualInternalVariablesOperatorTensor(IMatrix e);
	
	/**
	 * Mounts one of the constitutive operators for the analysis model type, using the informed 
	 * matrix of material properties. The operator is represented by a fourth-order tensor, 
	 * with dimension dependent on the specific operator of the peculiar generalized continuum 
	 * considered.
	 * 
	 * @param e The matrix of material properties.
	 * @param n The index that identifies the constitutive operator.
	 * @return The tensor representing the transformation between one of the dual internal 
	 *			variables tensors and the correspondent internal variables tensor.
	 */
	public abstract Tensor getGeneralizedDualInternalVariablesOperatorTensor(IMatrix e, int n);
	
	/**
	 * Mounts the generalized compliance constitutive operator for the analysis model type, 
	 * using the informed matrix of material properties. The compliance operator is represented 
	 * by a fourth-order tensor, with dimension dependent on the considered generalized 
	 * continuum.
	 * 
	 * @param e The matrix of material properties.
	 * @return The tensor representing the transformation between the generalized internal 
	 * 			variables tensor and the generalized dual internal variables tensor.
	 */
	public abstract IMatrix getGeneralizedComplianceTensor(IMatrix e);
	
	/**
	 * Mounts one of the compliance constitutive operators for the analysis model type, using the informed 
	 * matrix of material properties. The operator is represented by a fourth-order tensor, 
	 * with dimension dependent on the specific operator of the peculiar generalized continuum 
	 * considered.
	 * 
	 * @param e The matrix of material properties.
	 * @param n The index that identifies the constitutive operator.
	 * @return The tensor representing the transformation between one of the internal 
	 *			variables tensors and the correspondent dual internal variables tensor.
	 */
	public abstract IMatrix getGeneralizedComplianceTensor(IMatrix e, int n);
	
	//Tensors and Vectors of Internal Variables
	/**
	 * Expands the vector containing the active internal variables to a generalized tensor, containing  
	 * only the energetically active variables. The generalized tensor of active internal variables 
	 * is represented by a second-order tensor, with dimension dependent on the considered 
	 * generalized continuum.
	 * @param a The IVector containing the active internal variables.
	 * @return The IMatrix representing the tensor of active internal variables.
	 */
	public abstract IMatrix getGeneralizedActiveInternalVariablesTensor(IVector a);
	
	/**
	 * Expands the vector containing the active internal variables to one of the tensors 
	 * of energetically active internal variables of the considered generalized continuum. 
	 * Such object is represented by a second order tensor with dimension dependent on the 
	 * specific operator of the considered generalized continuum.
	 * 
	 * @param a The IVector containing the active internal variables.
	 * @param n The index that identifies the internal variables tensor.
	 * @return The IMatrix representing one of the tensors of active internal 
	 * 			variables of the considered generalized continuum.
	 */
	public abstract IMatrix getGeneralizedActiveInternalVariablesTensor(IVector a, int n);
	
	/**
	 * Reduces the generalized tensor containing the internal variables to a vector 
	 * containing only the energetically active internal variables, according to the 
	 * analysis model.
	 * 
	 * @param a The IMatrix representing the generalized tensor of internal variables.
	 * @return The IVector containing the energetically active internal 
	 * 			variables of this analysis model.
	 */
	public abstract IVector getGeneralizedActiveInternalVariablesVector(IMatrix a);
	
	/**
	 * Reduces the generalized tensor containing the internal variables to one of the vectors
	 * containing only the energetically active internal variables, according to the 
	 * analysis model.
	 *  
	 * @param a The IMatrix representing the generalized tensor of internal variables.
	 * @param n The index that identifies the considered vector.
	 * @return The IVector containing the energetically active internal 
	 * 			variables of this analysis model.
	 */
	public abstract IVector getGeneralizedActiveInternalVariablesVector(IMatrix a, int n);
	
	/**
	 * Expands the vector containing the internal variables to a generalized tensor, containing  
	 * the internal variables. The generalized tensor of internal variables 
	 * is represented by a second-order tensor, with dimension dependent on the considered 
	 * generalized continuum.
	 * @param a The IVector containing the internal variables.
	 * @param b The IMatrix of the material properties.
	 * @return The IMatrix representing the tensor of internal variables.
	 */
	public abstract IMatrix getGeneralizedInternalVariablesTensor(IVector a , IMatrix b);
	
	/**
	 * Expands the vector containing the internal variables to one of the tensors 
	 * of internal variables. The generalized tensor of internal variables 
	 * is represented by a second-order tensor, with dimension dependent on the considered 
	 * generalized continuum.
	 * @param a The IVector containing the internal variables.
	 * @param b The matrix of material properties.
	 * @param n The index that identifies the internal variables tensor.
	 * @return The IMatrix representing the tensor of internal variables.
	 */
	public abstract IMatrix getGeneralizedInternalVariablesTensor(IVector a, IMatrix b, int n);
	
	/**
	 * Reduces the generalized tensor containing the internal variables to a vector 
	 * containing the internal variables, according to the analysis model.
	 * 
	 * @param a The IMatrix representing the generalized tensor of internal variables.
	 * @param b The matrix of material properties.
	 * @return The IVector containing the internal variables of this analysis model.
	 */
    public abstract IVector getGeneralizedInternalVariablesVector(IMatrix a, IMatrix b);
	
    /**
	 * Reduces the generalized tensor containing the internal variables to one of the vectors
	 * containing the internal variables, according to the analysis model.
	 *  
	 * @param a The IMatrix representing the generalized tensor of internal variables.
	 * @param b The matrix of material properties.
	 * @param n The index that identifies the considered vector.
	 * @return The IVector containing the internal variables of this analysis model.
	 */
	public abstract IVector getGeneralizedInternalVariablesVector(IMatrix a, IMatrix b, int n);
	
	//Tensors and Vectors of Dual Internal Variables
	
	/**
	 * Expands the vector containing the active dual internal variables to a generalized tensor, containing  
	 * only the energetically active dual internal variables. The generalized tensor of active dual internal variables 
	 * is represented by a second-order tensor, with dimension dependent on the considered 
	 * generalized continuum.
	 * @param a The IVector containing the active dual internal variables.
	 * @return The IMatrix representing the tensor of active dual internal variables.
	 */
	public abstract IMatrix getGeneralizedActiveDualInternalVariablesTensor(IVector a);
	
	/**
	 * Expands the vector containing the active dual internal variables to one of the tensors 
	 * of energetically active dual internal variables of the considered generalized continuum. 
	 * Such object is represented by a second order tensor with dimension dependent on the 
	 * specific operator of the considered generalized continuum.
	 * 
	 * @param a The IVector containing the active dual internal variables.
	 * @param n The index that identifies the dual internal variables tensor.
	 * @return The IMatrix representing one of the tensors of active dual internal 
	 * 			variables of the considered generalized continuum.
	 */
	public abstract IMatrix getGeneralizedActiveDualInternalVariablesTensor(IVector a, int n);
	
	/**
	 * Reduces the generalized tensor containing the dual internal variables to a vector 
	 * containing only the energetically active dual internal variables, according to the 
	 * analysis model.
	 * 
	 * @param a The IMatrix representing the generalized tensor of dual internal variables.
	 * @return The IVector containing the energetically active dual internal 
	 * 			variables of this analysis model.
	 */
	public abstract IVector getGeneralizedActiveDualInternalVariablesVector(IMatrix a);
	
	/**
	 * Reduces the generalized tensor containing the dual internal variables to one of the vectors
	 * containing only the energetically active dual internal variables, according to the 
	 * analysis model.
	 *  
	 * @param a The IMatrix representing the generalized tensor of dual internal variables.
	 * @param n The index that identifies the considered vector.
	 * @return The IVector containing the energetically active dual internal 
	 * 			variables of this analysis model.
	 */
	public abstract IVector getGeneralizedActiveDualInternalVariablesVector(IMatrix a, int n);
	
	/**
	 * Expands the vector containing the dual internal variables to a generalized tensor, containing  
	 * the dual internal variables. The generalized tensor of dual internal variables 
	 * is represented by a second-order tensor, with dimension dependent on the considered 
	 * generalized continuum.
	 * @param a The IVector containing the dual internal variables.
	 * @return The IMatrix representing the tensor of dual internal variables.
	 */
	public abstract IMatrix getGeneralizedDualInternalVariablesTensor(IVector a);
	
	/**
	 * Expands the vector containing the dual internal variables to one of the tensors 
	 * of dual internal variables. The generalized tensor of dual internal variables 
	 * is represented by a second-order tensor, with dimension dependent on the considered 
	 * generalized continuum.
	 * @param a The IVector containing the dual internal variables.
	 * @param n The index that identifies the dual internal variables tensor.
	 * @return The IMatrix representing the tensor of dual internal variables.
	 */
	public abstract IMatrix getGeneralizedDualInternalVariablesTensor(IVector a, int n);
	
	/**
	 * Reduces the generalized tensor containing the dual internal variables to a vector 
	 * containing the dual internal variables, according to the analysis model.
	 * 
	 * @param a The IMatrix representing the generalized tensor of dual internal variables.
	 * @return The IVector containing the dual internal variables of this analysis model.
	 */
    public abstract IVector getGeneralizedDualInternalVariablesVector(IMatrix a);
	
    /**
	 * Reduces the generalized tensor containing the dual internal variables to one of the vectors
	 * containing the dual internal variables, according to the analysis model.
	 *  
	 * @param a The IMatrix representing the generalized tensor of dual internal variables.
	 * @param n The index that identifies the considered vector.
	 * @return The IVector containing the dual internal variables of this analysis model.
	 */
	public abstract IVector getGeneralizeDualInternalVariablesVector(IMatrix a, int n);
	
	
	
	/**
	 * Reduce the generalized constitutive operator to a matrix, according to this 
	 * constitutive model.
	 * 
	 * @param tn The generalized tensor representing the constitutive operator 
	 * @param n The index that identifies which one of the matrices must be mounted
	 * @return On of the constitutive matrices of the considered generalized continuum.
	 */
	public abstract IMatrix reduceToMatrix(Tensor tn, int n);
	
	/**
	 * Returns the transformation matrix of the generalized stress tensor from a global to 
	 * a local system. The sub-tensors of the generalized strain tensor can eventually be 
	 * characterized by different local systems (only in the case of uncoupled loading 
	 * functions?). The matrix rotationVectors contains the vectors defining the rotation 
	 * between the systems. In case of a single local system, common to all the sub-tensors, 
	 * rotationVectors is a 3 x 3 matrix with the three directors (u, v, h) disposed in the 
	 * lines of the matrix (in general, the eigenvectors of the strain tensor). 
	 * In case of multiple local systems, rotationVectors is a block 
	 * diagonal matrix, each diagonal block containing the three directors of a system.
	 * 
	 * @param rotationVectors The matrix of the system directions.
	 * @return The transformation matrix of the generalized strain tensor from a global to 
	 * 			a local system.
	 */
	public abstract IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors);
	
	/**
	 * Analogous to <tt>getGeneralizedStressTransformationMatrix(IMatrix rotationVectors)</tt>; 
	 * in this case only the transformation of one of the stress sub-tensors is returned.
	 * 
	 * @param rotationVectors The matrix of the system directors.
	 * @param n The index that identifies the considered sub-tensor.
	 * @return The transformation matrix of the considered sub-tensor.
	 */
	public abstract IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors, int n);
	
	/**
	 * Returns the transformation matrix of the generalized strain tensor from a global to 
	 * a local system. The sub-tensors of the generalized strain tensor can eventually be 
	 * characterized by different local systems (only in the case of uncoupled loading 
	 * functions?). The matrix rotationVectors contains the vectors defining the rotation 
	 * between the systems. In case of a single local system, common to all the sub-tensors, 
	 * rotationVectors is a 3 x 3 matrix with the three directors (u, v, h) disposed in the 
	 * lines of the matrix (in general, the eigenvectors of the strain tensor). 
	 * In case of multiple local systems, rotationVectors is a block 
	 * diagonal matrix, each diagonal block containing the three directors of a system.
	 * 
	 * @param rotationVectors The matrix of the system directions.
	 * @return The transformation matrix of the generalized stress tensor from a glocal to 
	 * 			a local system.
	 */
	public abstract IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors);
	
	/**
	 * Analogous to <tt>getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors)</tt>; 
	 * in this case only the transformation of one of the strain sub-tensors is returned.
	 * 
	 * @param rotationVectors The matrix of the system directors.
	 * @param n The index that identifies the considered sub-tensor.
	 * @return The transformation matrix of the considered sub-tensor.
	 */
	public abstract IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors, int n);
	
		
	
}
