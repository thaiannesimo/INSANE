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

package br.ufmg.dees.insane.preDefinedModels.selectors;

import br.ufmg.dees.insane.materialMedia.material.FMBMCarreiraIngraffea;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.MazarsDamage;
import br.ufmg.dees.insane.materialMedia.material.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.solution.Solution;


/** */
public class MaterialSelector {

	public static final String M_LINEAR_ELASTIC_ISOTROPIC = "LINEAR_ELASTIC";
	public static final String M_ELASTOPLASTIC_VON_MISES = "VON_MISES";
	public static final String M_MAZARS = "MAZARS";
	public static final String M_CARREIRA_CHU_BOONE_INGRAFFEA = "CARREIRA_CHU_BOONE_INGRAFFEA";
	public static final String M_MAZARS_LEMAITRE = "MAZARS_LEMAITRE";

	/**@param model A BemModel.
	 * @param solution A Solution. */
	public static void set(Model model, Solution solution) {

		if (Solver.getAnalysis().equals(SolutionSelector.STEADY_STATE)) {

			if (Solver.getMaterial().equals(M_LINEAR_ELASTIC_ISOTROPIC)) {
				model.add(new LinearElasticIsotropic());
				return;
			}

		}

		if (Solver.getAnalysis().equals(SolutionSelector.STATIC_EQUILIBRIUM_PATH)) {

			if (Solver.getMaterial().equals(M_ELASTOPLASTIC_VON_MISES)) {
				model.add(new VonMises());
				model.add(new VonMises());
				return;
			}

			if (Solver.getMaterial().equals(M_MAZARS)) {
				model.add(new MazarsDamage());
				return;
			}

			if (Solver.getMaterial().equals(M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
				model.add(new FMBMCarreiraIngraffea());
				return;
			}
			
			if (Solver.getMaterial().equals(M_MAZARS_LEMAITRE)) {
				model.add(new MazarsLemaitreMaterial());
				model.add(new MazarsLemaitreMaterial());
				return;
			}

		}

		System.out.print("\nUnable to set material. \n"
				+ "Chosen material and solution are incompatible, or undefined material. \n\n");
		throw new UnsupportedOperationException();

	}


}
