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
package br.ufmg.dees.insane.model.modelDataManager;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class representing a spatial average applied to nonLocalModels, mfreeModels, xfemModel, gfemModels etc.
 * @author Samuel Silva Penna
 * @since October 2010 (13/10/2010)
 */
public class NonLocalDataManager extends ModelDataManager{
	
	private double dimL;
	
	public NonLocalDataManager(){	
		
	}
	
	public NonLocalDataManager(FemModel model){	
		this.setModel(model);
	}
	
	/**
	 * @return the vector containing the average values. 
	 */
	public void init() {
		// computing the nonlocal domain of each degeneration.
		ListIterator<Element> elms = this.getModel().getElementsList().listIterator();
		while (elms.hasNext()) {
			Element elm = elms.next();

			ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
			while (elmDgs.hasNext()) {
				Degeneration current = elmDgs.next();
				IPoint3d o = current.getRepresentation().getCartesianCoords();
				ArrayList<Degeneration> nonLocalDomain = new ArrayList<Degeneration>();

				ListIterator<Element> it = this.getModel().getElementsList().listIterator();
				while (it.hasNext()) {
					Element aux = it.next();

					ListIterator<Degeneration> itdg = aux.getDegenerations().listIterator();
					while (itdg.hasNext()) {
						Degeneration dgn = itdg.next();
						if (!current.equals(dgn)) {
							IPoint3d s = dgn.getRepresentation().getCartesianCoords();
							double dist = o.distance(s);
							if (dist < dimL) {
								nonLocalDomain.add(dgn);
							}
						} else {
							nonLocalDomain.add(current);
						}
					}

				}
				current.getRepresentation().setConstitutiveVariables(Degeneration.DOMAIN, nonLocalDomain);
				current.getRepresentation().setConstitutiveVariables(Degeneration.ORIGIN, current.getRepresentation().getCartesianCoords());
			}
		}
	}

	/**
	 * @return the dimL
	 */
	public double getDimL() {
		return dimL;
	}

	/**
	 * @param dimL the dimL to set
	 */
	public void setDimL(double dimL) {
		this.dimL = dimL;
	}
	
}
