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

package br.ufmg.dees.insane.model.bemModel.element;

import java.util.ArrayList;

import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

public class CellGenerationCriteria {
	
//	public static ArrayList<BemElement> check(BemModel model) {
//		
//		ArrayList<BemElement> newbes = new ArrayList<BemElement>();
//		
//		for (Node n : model.getNodesList()) {			
//			
//			BemNode bn = (BemNode) n;
//			
//			Double alpha = (Double) bn.getDgn().getRepresentation().getConstitutiveVariables(ElastoPlasticConstitutiveModelFilter.ALPHA);
//			
//			if (alpha > 0.0) {				
//					
//				ArrayList<BemElement> nbes = BemInternalElementGeneration.getNodeReferenceBaseElements(model, bn);
//				ArrayList<IVector[]> dirs = new ArrayList<IVector[]>();
//				ArrayList<Double> lengths = new ArrayList<Double>();
//				
//				
//				for (BemElement nbe : nbes) {
//					dirs.add(nbe.getBoudaryElementNodalScaledNormals(-1.0));
//					lengths.add(nbe.getElementLength().getElement(0));
//				}
//				
//				if (nbes.size() > 1) {
//					
//					IVector dirAverage = dirs.get(0)[nbes.get(0).coincidesWithWhichIncidence(bn)].add2(dirs.get(1)[nbes.get(1).coincidesWithWhichIncidence(bn)]);
//					dirAverage.scale(0.5);
//					dirs.get(0)[nbes.get(0).coincidesWithWhichIncidence(bn)].set(dirAverage);
//					dirs.get(1)[nbes.get(1).coincidesWithWhichIncidence(bn)].set(dirAverage);
//					
//				}
//				
//				for (int i = 0; i < nbes.size(); i++) {					
//					newbes.add(BemInternalElementGeneration.createInternalElement(model, nbes.get(i), lengths.get(i), dirs.get(i)));
//				}
//			
//			}
//			
//		}
//		
//		return newbes;
//		
//	}
	
	/** Returns a List of new internal elements.
	 * @param model A BemModel.
	 * @return newbes A list of internal elements. */
	public static ArrayList<BemElement> check(BemModel model) {
				
//		for (Node node : model.getNodesList()) {
//			
//			if (CellActivatorCriteria.checkNode((BemNode) node)) {
//				BemElementWithEmbeddedDiscont bed = (BemElementWithEmbeddedDiscont) model.getNodeActiveInternalElements((BemNode) node).get(0);				
////				BemElement ref = bed.getFinalEgdeLocalBemElement();
//				IVector direction = bed.getDiscontinuityDirection();
//				return BemInternalElementGeneration.createInternalElement(model, ref, direction.norm(), new IVector[] {direction, direction});
//			}
//			
//		}
//		
		return new ArrayList<BemElement>();
//		
	}

}
