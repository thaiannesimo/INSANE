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
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing an analysis model of a LinkElement.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since modified July 2012
 */
public abstract class ContactAnalysisModel extends AnalysisModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Returns the number of degrees of freedom for this analysis model.
	 * @return The number of degrees of freedom for this analysis model.
	 */
	public abstract int getNdf();
	
	/** {@inheritDoc}*/
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		return e;
	}
	
	/** {@inheritDoc}*/
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(1, 1);
		d.setElement(0, 0, e.getElement(0, 0));
		return d;
	}

	/** {@inheritDoc}*/
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

	/** {@inheritDoc}*/
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
			return s;
	}
	
	/** {@inheritDoc}*/
	public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
		return 1.0;
	}
	
	/** {@inheritDoc}*/
	public IMatrix getGeometricOperator(IVector n1) {
		IMatrix geoOp = new IMatrix(3, 3 * n1.getSize());
		for (int i = 0; i < (n1.getSize()); i++) {
			for (int j = 0; j < 3; j++) {
				geoOp.setElement(j, (3 * i) + j, n1.getElement(i));
			}
		}
		return geoOp;
	}
	
	/** {@inheritDoc}*/
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		IMatrix matrixN = new IMatrix(this.getNdf(), this.getNdf() * n.getSize());
		for (int i = 0; i < (n.getSize()); i++) {
			for (int j = 0; j < (this.getNdf()); j++) {
				matrixN.setElement(j, ((this.getNdf()) * i) + j, n.getElement(i));
			}
		}
		return matrixN;
	}
}