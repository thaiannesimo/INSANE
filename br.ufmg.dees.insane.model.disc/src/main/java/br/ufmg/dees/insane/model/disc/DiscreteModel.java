/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.model.disc;

import br.ufmg.dees.insane.model.disc.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.model.disc.driver.Driver;
import br.ufmg.dees.insane.model.disc.driver.StructuralMech;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
//import br.ufmg.dees.insane.model.disc.driver.Processor;
//import br.ufmg.dees.insane.solution.EquilibriumPath;

//ESSA CLASSE PROVAVELMENTE VAI DESAPARECER E VIRAR UMA INTERFACE
//QUE POSSIBILITE TRABALHAR COM ELEMENTOS FINITOS E ELEMENTOS DE CONTORNO
/** Class representing a discrete model.
 * @author Fonseca, Flavio & Pitengueira, Roque
 * @since March 2004
 */
public class DiscreteModel implements java.io.Serializable {

	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	private Driver driver;


//	private Processor processor;

//	*****************************************************************************

	public DiscreteModel() {
		driver = new StructuralMech();
		driver.setFemModel(new FemModel());
//		processor.setSolution(new EquilibriumPath());
		driver.getFemModel().setGlobalAnalysisModel(new PlaneFrame());

		driver.getFemModel().add(driver.getFemModel().getGlobalAnalysisModel());
	}

//	*****************************************************************************

	/** Sets this DiscreteModel's Driver.
	 *@param a The Driver to be set.
	 */
	public void setDriver(Driver a) {
		driver = a;
	}

//	*****************************************************************************

	/** Sets this DiscreteModel's Driver.
	 *@return This DiscreteModel's Driver.
	 */
	public Driver getDriver() {
		return driver;
	}

//	*****************************************************************************
}
