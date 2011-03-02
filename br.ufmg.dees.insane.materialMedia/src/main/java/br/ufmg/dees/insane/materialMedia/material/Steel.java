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
package br.ufmg.dees.insane.materialMedia.material;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.OnePointConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UCMSingleLoadingFunction;



/**
 * A class representing Steel Material.
 *
 * @author Jamile Fuina
 * @since 12/06/2008
 */
public class Steel extends Material implements Damagable {
	
	
	private static final long serialVersionUID = 1L;
	/** The yielding stress of this Material.*/
	public static final String YIELDING = "YIELDING";
	
	/** {@inheritDoc} */
	public double getDamageS(double eps) {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}

	/** {@inheritDoc} */
	public double getDamageT(double eps) {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}

	/** {@inheritDoc} */
	public double getDamageS(double eps, double alpha, double betha, double ko) {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}

	/** {@inheritDoc} */
	public double getDamageT(double eps, double alpha, double betha, double ko) {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}
	
	/** {@inheritDoc} */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
		al.add(new OnePointConstModel());
		return al;
	}
	
	 /** {@inheritDoc} */
	@Override
	public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
		if (a instanceof OnePointConstModel) {
			return true;
		}
		if (a instanceof UCMSingleLoadingFunction) {
			return true;
		}
		return false;
	}
	
}
