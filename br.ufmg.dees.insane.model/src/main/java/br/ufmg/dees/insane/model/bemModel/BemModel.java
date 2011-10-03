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

package br.ufmg.dees.insane.model.bemModel;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A class representing a BEM model.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since May 2011
 */

public class BemModel extends FemModel {	

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */

	public void update() throws Exception {
		this.setChanged();
		this.hasChanged();
		this.notifyObservers(this);
	}

	/** {@inheritDoc} */
	public void init() {
		this.initKeys();

		ListIterator<Node> i = this.getNodesList().listIterator();
		while (i.hasNext()) {
			BemNode node = (BemNode) i.next();
			node.clearDOFLables();	

			// Adding DOFs to, and initializing, internal nodes.
			if (node.isInternal()) {
				ArrayList<StringPointValues> nodalDOFlabels = this.getGlobalAnalysisModel().getDOFLabels(1);
				StringPointValues newDOFs = new StringPointValues();
				newDOFs = nodalDOFlabels.get(0);
				node.init(newDOFs);
			}

		}

		ListIterator<Element> j = this.getElementsList().listIterator();
		while (j.hasNext()) {
			Element elem = j.next();
			elem.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
			elem.setMyProblemDriver(this.getProblemDriver());
			elem.init();
		}
	}

	/** {@inheritDoc} */

	public FundamentalSolution getFundamentalSolution() {
		return ((BemProblemDriver) this.getProblemDriver()).getFundamentalSolution();
	}

	/** {@inheritDoc} */

	public void setFundamentalSolution(FundamentalSolution a) {		
		((BemProblemDriver) this.getProblemDriver()).setFundamentalSolution(a);		
	}

}


	
	

	