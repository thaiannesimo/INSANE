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

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/** 
 * A class representing a MicromorphicPlane.
 * @author Jamile Fuina
 * @since 12/06/2008
 */
public abstract class MicromorphicPlane extends Micromorphic {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Plane Analysis Model to Micromorphic continuum.
	 */
	public MicromorphicPlane() {
	}
	

	/** 
	 * Returns the inverse of jacobian matrix.
	 * @param a The jacobian matrix.
	 * @return the inverse of jacobian matrix.
	 */
	protected IMatrix invertJacobian(IMatrix a)	{
		IMatrix b = new IMatrix(2, 2);
		b.setZero();
		b.setElement(0, 0, a.getElement(1, 1));
		b.setElement(0, 1, ((-1) * (a.getElement(1, 0))));
		b.setElement(1, 0, ((-1) * (a.getElement(0, 1))));
		b.setElement(1, 1, a.getElement(0, 0));
		b.transpose();
		b.setScale(1.0 / a.determinantLU());
		return (b);
	}
	
	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 2;
	}	
	
	/** {@inheritDoc} */
	@Override
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return (gps.getThickness());
	}	
	
	/** 
	 * Place the full vector containing internal variables and dual internal variables of the microstretch continuum to a vector
	 * containing strain or stress associated to change of dimensions and distortion. 
	 * @param a The IVector containing internal variables and dual internal variables of the microstretch continuum.
	 * @return The vector containing strain or stress associated to change of dimensions and distortion. 	 
	 */
	public IVector getStressOrStrainVector(IVector a) {
		IVector vec = new IVector(5);
		vec.setElement(0, a.getElement(0));
		vec.setElement(1, a.getElement(1));
		vec.setElement(2, a.getElement(3));
		vec.setElement(3, a.getElement(4));
		vec.setElement(4, a.getElement(8));
		return vec;
	}
	
	/** 
	 * Place the full vector containing internal variables and dual internal variables of the microstretch continuum to a vector
	 * containing curvatures or couple-stress associated to curvatures and twist of microstructure. 
	 * @param a The IVector containing internal variables and dual internal variables of the microstretch continuum.
	 * @return The vector containing curvatures or couple-stress associated to curvatures and twist of microstructure. 	 
	 */
	public IVector getCoupleStressOrCurvaturesVector(IVector a) {
		IVector vec = new IVector(4);
		vec.setElement(0, a.getElement(11));
		vec.setElement(1, a.getElement(14));
		vec.setElement(2, a.getElement(15));
		vec.setElement(3, a.getElement(16));
		return vec;
	}
	
	/** 
	 * Reduces the matrix(9x9) representing to the dual internal variables operator associated to change of dimensions and distortion.
	 * @param a The matrix(9x9) representing to the dual internal variables operator associated to change of dimensions and distortion.
	 * @return The dual internal variables operator according this Analysis Model associated to change of dimensions and distortion.	 
	 */
	public IMatrix reducedStressOrStrainOperator(IMatrix a) {
		IMatrix m = new IMatrix(5, 5);
		m.setZero();
		m.setElement(0, 0, a.getElement(0, 0));
		m.setElement(0, 3, a.getElement(0, 4));
		m.setElement(0, 4, a.getElement(0, 8));
		m.setElement(1, 1, a.getElement(1, 1));
		m.setElement(1, 2, a.getElement(1, 3));
		m.setElement(2, 1, a.getElement(3, 1));
		m.setElement(2, 2, a.getElement(3, 3));
		m.setElement(3, 0, a.getElement(4, 0));
		m.setElement(3, 3, a.getElement(4, 4));
		m.setElement(3, 4, a.getElement(4, 8));
		m.setElement(4, 0, a.getElement(8, 0));
		m.setElement(4, 3, a.getElement(8, 4));
		m.setElement(4, 4, a.getElement(8, 8));	
		return m;
	}
	
	/** 
	 * Reduces the matrix(9x9) representing to the dual internal variables operator associated to curvatures and twist of microstructure.
	 * @param a The matrix(9x9) representing to the dual internal variables operator associated to curvatures and twist of microstructure.
	 * @return The dual internal variables operator according this Analysis Model associated to curvatures and twist of microstructure.	 
	 */
	public IMatrix reducedCoupleStressOrCurvaturesOperator(IMatrix a) {
		IMatrix m = new IMatrix(4, 4);
		m.setZero();
		m.setElement(0, 0, a.getElement(2, 2));
		m.setElement(0, 2, a.getElement(2, 6));
		m.setElement(1, 1, a.getElement(5, 5));
		m.setElement(1, 3, a.getElement(5, 7));
		m.setElement(2, 0, a.getElement(6, 2));
		m.setElement(2, 2, a.getElement(6, 6));
		m.setElement(3, 1, a.getElement(7, 5));
		m.setElement(3, 3, a.getElement(7, 7));			
		return m;
	}
	
	/** 
	 * Returns the number of dual internal variables associated to change of dimensions and distortion.
	 * @return the number of dual internal variables associated to change of dimensions and distortion.
	 */
	public int getNumberStressOrStrain() {
		return 5;
	}
	
	/** 
	 * Returns the number of dual internal variables associated to curvatures and twist of microstructure.
	 * @return the number of dual internal variables associated to curvatures and twist of microstructure.
	 */
	public int getNumberCoupleStressOrCurvatures() {
		return 4;
	}
	
	/** {@inheritDoc} */
	public IMatrix getFactorCoupleStressXCurvaturesOperator(IMatrix m, IMatrix p) {
		double lf = p.getElement(3, 0);
		m.scale(1.0 / (lf * lf));
		return m;
	}
	
	/** 
	 * Returns the internal variables (strain and curvature) or dual internal variables (stress and couplestress) of the microstretch continuum to a only vector.
	 * @param stress The IVector containing internal variables or dual internal variables of the microstretch continuum associated to change of dimensions and distortion.
	 * @param couplestress The IVector containing internal variables or dual internal variables of the microstretch continuum associated to curvatures and twist of microstructure.
	 * @return The internal variables (strain and curvature) or dual internal variables (stress and couplestress) of the microstretch continuum to a only vector.  	 
	 */
	public IVector groupVector(IVector stress, IVector couplestress) {
		IVector group = new IVector(9);
		group.setElement(0, stress.getElement(0));
		group.setElement(1, stress.getElement(1));
		group.setElement(2, stress.getElement(2));
		group.setElement(3, stress.getElement(3));
		group.setElement(4, stress.getElement(4));
		group.setElement(5, couplestress.getElement(0));
		group.setElement(6, couplestress.getElement(1));
		group.setElement(7, couplestress.getElement(2));
		group.setElement(8, couplestress.getElement(3));
		return group;
	}
	
	/** 
	 * Returns the matrix with the dual internal operators (stress and couplestress) of the microstretch continuum to a only matrix.
	 * @param ctStress The matrix containing dual internal operator of the microstretch continuum associated to change of dimensions and distortion.
	 * @param ctCouplestress The matrix containing dual internal operator of the microstretch continuum associated to curvatures and twist of microstructure.
	 * @return The matrix with the dual internal operators (stress and couplestress) of the microstretch continuum to a only matrix.  	 
	 */
	public IMatrix groupIMatrix(IMatrix ctStress, IMatrix ctCouplestress) {
		IMatrix group = new IMatrix(9, 9);
		group.setZero();
		ctStress.copySubMatrix(0, 0, 5, 5, 0, 0, group);
		ctCouplestress.copySubMatrix(0, 0, 4, 4, 5, 5, group);
		return group;
	}
	

	
	
	
	



	}
