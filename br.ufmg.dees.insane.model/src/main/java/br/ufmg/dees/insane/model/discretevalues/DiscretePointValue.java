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

package br.ufmg.dees.insane.model.discretevalues;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.LineValueAm;
import br.ufmg.dees.insane.analysismodel.PointValueAm;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.PointIntegrationCell;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class representing a domain point value.
 * @author Lapo Gori
 * @since april 2017
 *
 */
public class DiscretePointValue extends DiscreteDomainValue {

	/**
	 * The point value defining this domain point value.
	 */
	private PointValue pointValue;

	/**
	 * Default empty constructor.
	 */
	public DiscretePointValue() {
		super();
		this.setIntCell(new PointIntegrationCell());
	}

	/**
	 * Construct a domain point value and set its point value.
	 * @param pointValue a point value
	 */
	public DiscretePointValue(PointValue pointValue) {
		super();
		this.pointValue = pointValue;
		this.setIntCell(new PointIntegrationCell());
	}



	/**
	 * Returns the point value of this domain point value.
	 * @return the point value of this domain point value
	 */
	public PointValue getPointvalue() {
		return pointValue;
	}

	/**
	 * Set the point value defining this domain point value.
	 * @param pointvalue the point value to set
	 */
	public void setPointvalue(PointValue pointvalue) {
		this.pointValue = pointvalue;
	}

	@Override
	public void init() {

		//Setting the analysis model and the base analysis model
		PointValueAm am = new PointValueAm();
		am.setBaseAnalysisModel(this.getBaseAnalysisModel());
		this.getIntCell().setAnalysisModel(am);

		/*
		 * DiscreteDomainValues and Degeneration: inside these classes the method init of the 
		 * Degeneration is called; maybe this isn't necessary, since the degeneration is used 
		 * just for its coordinates and not for its constitutive model.
		 * //TODO
		 */
		//The method init() of the degeneration is not called
		//this.dg.init();

		int[] intOrd = {1, 0, 0};
		this.getIntCell().createDegenerations(intOrd);
		this.getIntCell().initDegenerations(intOrd);
		this.getIntCell().getDegenerations().get(0).getRepresentation().setCartesianCoords(this.pointValue.getCoord());

	}

	@Override
	public IVector getValuesVector() {

		//Number of degrees of freedom of the analysis model
		int numberOfDofs = this.getBaseAnalysisModel().getDofLabels().getSize();
		//Initialization of the vector
		IVector v = new IVector(numberOfDofs);
		//Loop over the point values
		for (int i = 0; i < numberOfDofs; i++){
			v.setElement(i, this.pointValue.getValue(i));
		}

		return v;
	}


}
