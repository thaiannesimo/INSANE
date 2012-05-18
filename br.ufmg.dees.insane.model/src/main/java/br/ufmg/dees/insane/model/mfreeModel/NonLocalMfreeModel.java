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
package br.ufmg.dees.insane.model.mfreeModel;

import java.io.Serializable;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.modelDataManager.NonLocalDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.statistics.distributionFunction.DistributionFunction;

/**
 * A class representing a NonLocal Mesh Free model.
 *
 * @author Samuel Silva Penna
 * @since October 2010, (13/10/2010), December 2011 Ramon P Silva
 * @see FemModel, MfreeModel
 **/

public class NonLocalMfreeModel extends MfreeModel implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private DistributionFunction distributionFunction;

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.model.mfreeModel.MfreeModel#init()
	 */
	@Override
	public void init() {
		//initializing the model
		super.init();
		//setting the cartesian coords used in nonlocal model.
		ListIterator<Element> j = this.getMfreeElementsList().listIterator();
		while (j.hasNext()) {
			Element elem = j.next();
			IMatrix cartesianNodalCoordsMatrix = elem.getLocalCartesianNodalCoordsMatrix();
			Shape shape = elem.getShape();
			ListIterator<Degeneration> dgs = elem.getDegenerations().listIterator();
			while (dgs.hasNext()) {
				Degeneration dgn = dgs.next();
				double[] coords = dgn.getRepresentation().getNaturalcoords().toDouble();
				IVector v =  elem.getCartesianPointCoords(coords);
				IPoint3d cartesianCoords = new IPoint3d(v.toDoubleArray());
				dgn.getRepresentation().setCartesianCoords(cartesianCoords);
				dgn.getRepresentation().setConstitutiveVariables(Degeneration.ALPHA, this.getDistributionFunction());
				double[] naturalCoords = dgn.getRepresentation().getNaturalcoords().toDouble();
				double weight = dgn.getRepresentation().getWeight();
				double jac = elem.getAnalysisModel().getJacobianTransformation(shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix), cartesianNodalCoordsMatrix);
				dgn.getRepresentation().setConstitutiveVariables(Degeneration.W, weight);
				dgn.getRepresentation().setConstitutiveVariables(Degeneration.J, jac);
			}
		}
		//initializing the nonlocal domain
		NonLocalDataManager domain = new NonLocalDataManager(this);
		domain.setDimL(distributionFunction.getDimL());
		domain.init();
	}

	/**
	 * Return the Alpha.
	 * @return the distributionFunction the Alpha.
	 */
	public DistributionFunction getDistributionFunction() {
		return distributionFunction;
	}

	/**
	 * Set the Alpha to distributionFunction.
	 * @param distributionFunction the distributionFunction to set
	 */
	public void setDistributionFunction(DistributionFunction distributionFunction) {
		this.distributionFunction = distributionFunction;
	}

}
