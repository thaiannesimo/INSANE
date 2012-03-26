/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2010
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

package br.ufmg.dees.insane.model.gfemModel.enrichmentType;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.gfemModel.gfemElement.GFemElement;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * A class representing a polynomial enriched.
 *
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010
 */
public class PolynomialEnrichment extends EnrichmentType {

	public ArrayList<Integer> enrichmentParametersX;
	public ArrayList<Integer> enrichmentParametersY;
	public ArrayList<Integer> enrichmentParametersZ;
	
	public String label;
	
	public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ){
		this.enrichmentParametersX = parX;
		this.enrichmentParametersY = parY;
		this.enrichmentParametersZ = parZ;
	}
	
	public void setEnrichmentParameterX(ArrayList<Integer> parX){
		this.enrichmentParametersX = parX;
	}
	
	public void setEnrichmentParameterY(ArrayList<Integer> parY){
		this.enrichmentParametersY = parY;
	}
	
	public void setEnrichmentParameterZ(ArrayList<Integer> parZ){
		this.enrichmentParametersZ = parZ;
	}
	
	public String getLabel(){
		return this.label;
	}
	
	public void setLabel(String label){
		this.label = label;
	}
	
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode){
		//double a = naturalCoords[0];
		//double b = naturalCoords[1];
		//double c = naturalCoords[2];
		
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		
		ArrayList<Double> multipliers = new ArrayList<Double>(); //for each nodal Dof (in this case all the nodal dofs have the same multiplier

		double x_i=currentNode.getX();
		double y_i=currentNode.getY();
		double z_i=currentNode.getZ(); 
		
		PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
		double h = scf.getDoublePointValue(0);
			
		for(int contParameter=0; contParameter<enrichmentParametersX.size(); contParameter++){//percorre a coluna de enriquecimento
			double mult = Math.pow(((a-x_i)/h),enrichmentParametersX.get(contParameter))*Math.pow(((b-y_i)/h),enrichmentParametersY.get(contParameter))*Math.pow(((c-z_i)/h),enrichmentParametersZ.get(contParameter));
			multipliers.add(mult);
		}
		
		//all nodal dofs have the same multiplier, then:
		
		ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();
				
		int originalDofs = currentNode.getNumberOfOnlyFemDOFs();
		
		for(int i=0; i<originalDofs; i++){
			generalMul.add(multipliers);
		}
		
		return generalMul;
		
	}
	
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords , ElementNode currentNode){
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		ArrayList<Double> XDerivedMult = new ArrayList<Double>();

		double x_i=currentNode.getX();
		double y_i=currentNode.getY();
		double z_i=currentNode.getZ(); 
		
		PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
		double h = scf.getDoublePointValue(0);
			
		for(int contParameter=0; contParameter<enrichmentParametersX.size(); contParameter++){//percorre a coluna de enriquecimento
			double XDev;
			if(a==x_i && enrichmentParametersX.get(contParameter)==0){ //condition added in case of Q8 with a odd number of gp
				XDev = 0;
			}
			else{
				XDev = ((enrichmentParametersX.get(contParameter))*(Math.pow((1/h), enrichmentParametersX.get(contParameter)))*(Math.pow(((a-x_i)),(enrichmentParametersX.get(contParameter)-1))))*(Math.pow(((b-y_i)/h),enrichmentParametersY.get(contParameter)))*(Math.pow(((c-z_i)/h),enrichmentParametersZ.get(contParameter)));
			}
			XDerivedMult.add(XDev);
		}
		
		//all nodal dofs have the same multiplier, then:
		
		ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();
				
		int originalDofs = currentNode.getNumberOfOnlyFemDOFs();
				
		for(int i=0; i<originalDofs; i++){
			generalXDerivedMult.add(XDerivedMult);
		}
				
		return generalXDerivedMult;
	
	}
	
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		ArrayList<Double> YDerivedMult = new ArrayList<Double>();

		double x_i=currentNode.getX();
		double y_i=currentNode.getY();
		double z_i=currentNode.getZ(); 
		
		PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
		double h = scf.getDoublePointValue(0);
			
		for(int contParameter=0; contParameter<enrichmentParametersY.size(); contParameter++){//percorre a coluna de enriquecimento
			double YDev;
			if(b==y_i && enrichmentParametersY.get(contParameter)==0){ //condition added in case of Q8 with a odd number of gp
				YDev = 0;
			}
			else{
				YDev = Math.pow(((a-x_i)/h),enrichmentParametersX.get(contParameter))*enrichmentParametersY.get(contParameter)*(Math.pow((1/h), enrichmentParametersY.get(contParameter)))*Math.pow(((b-y_i)),(enrichmentParametersY.get(contParameter)-1))*Math.pow(((c-z_i)/h),enrichmentParametersZ.get(contParameter));
			} 
			YDerivedMult.add(YDev);
		}
		
		//all nodal dofs have the same multiplier, then:
		
				ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();
						
				int originalDofs = currentNode.getNumberOfOnlyFemDOFs();
						
				for(int i=0; i<originalDofs; i++){
					generalXDerivedMult.add(YDerivedMult);
				}
						
				return generalXDerivedMult;
	}
	
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords , ElementNode currentNode){
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		ArrayList<Double> YDerivedMult = new ArrayList<Double>();

		double x_i=currentNode.getX();
		double y_i=currentNode.getY();
		double z_i=currentNode.getZ(); 
		
		PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
		double h = scf.getDoublePointValue(0);
			
		for(int contParameter=0; contParameter<enrichmentParametersY.size(); contParameter++){//percorre a coluna de enriquecimento
			double YDev;
			if(b==y_i && enrichmentParametersY.get(contParameter)==0){ //condition added in case of Q8 with a odd number of gp
				YDev = 0;
			}
			else{
				YDev = Math.pow(((a-x_i)/h),enrichmentParametersX.get(contParameter))*enrichmentParametersY.get(contParameter)*(Math.pow((1/h), enrichmentParametersY.get(contParameter)))*Math.pow(((b-y_i)),(enrichmentParametersY.get(contParameter)-1))*Math.pow(((c-z_i)/h),enrichmentParametersZ.get(contParameter));
			} 
			YDerivedMult.add(YDev);
		}
		
		//all nodal dofs have the same multiplier, then:
		
		ArrayList<ArrayList<Double>> generalYDerivedMult = new ArrayList<ArrayList<Double>>();
						
		int originalDofs = currentNode.getNumberOfOnlyFemDOFs();
						
		for(int i=0; i<originalDofs; i++){
			generalYDerivedMult.add(YDerivedMult);
		}
						
		return generalYDerivedMult;
	}

	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords , ElementNode currentNode){
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		ArrayList<Double> ZDerivedMult = new ArrayList<Double>();

		double x_i=currentNode.getX();
		double y_i=currentNode.getY();
		double z_i=currentNode.getZ(); 
		
		PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
		double h = scf.getDoublePointValue(0);
			
		for(int contParameter=0; contParameter<enrichmentParametersZ.size(); contParameter++){//percorre a coluna de enriquecimento
			double ZDev;
			if(c==z_i && enrichmentParametersZ.get(contParameter)==0){ 
				ZDev = 0;
			}
			else{
				ZDev = Math.pow(((a-x_i)/h),enrichmentParametersX.get(contParameter))*Math.pow(((b-y_i)/h),enrichmentParametersY.get(contParameter))*((enrichmentParametersZ.get(contParameter))*(Math.pow((1/h), enrichmentParametersZ.get(contParameter)))*(Math.pow(((c-z_i)),(enrichmentParametersZ.get(contParameter)-1))));     
			}
			ZDerivedMult.add(ZDev);
		}
		
		//all nodal dofs have the same multiplier, then:
		
		ArrayList<ArrayList<Double>> generalZDerivedMult = new ArrayList<ArrayList<Double>>();
						
		int originalDofs = currentNode.getNumberOfOnlyFemDOFs();
						
		for(int i=0; i<originalDofs; i++){
			generalZDerivedMult.add(ZDerivedMult);
		}
						
		return generalZDerivedMult;
	}

	public int getNumberOfParameters(){
		return enrichmentParametersX.size();
	}

	public ArrayList<Integer> getEnrichmentParametersX() {
		return enrichmentParametersX;
	}

	public ArrayList<Integer> getEnrichmentParametersY() {
		return enrichmentParametersY;
	}

	public ArrayList<Integer> getEnrichmentParametersZ() {
		return enrichmentParametersZ;
	}


	@Override
	public ArrayList<Double> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Double> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Double> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
			Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
			Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
			Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

}

