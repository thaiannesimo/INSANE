package br.ufmg.dees.insane.model.gfemModel.shape;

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

import java.io.Serializable;
import java.util.ArrayList;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.node.ElementArea;
import br.ufmg.dees.insane.model.femModel.node.ElementLine;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.ElementVolume;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.EnrichmentType;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a general enriched shape.
 *
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010
 */
public class EnrichedShape extends Shape implements Serializable  {
	
	private static final long serialVersionUID = 1L;
	
	public Shape originalShape;
	
	public IVector getShapeFunction(double[] g, IVector natCoordsInGlobCoords, IMatrix cN, ArrayList<ElementNode> incidence) {
		
		IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
		IVector nCgC = natCoordsInGlobCoords;
		ArrayList<Double> newShapeFunction = new ArrayList<Double>();//the new shape function (original + enriched) will be stored in this variable
		ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();		
		
		//loop all nodes and store each multiplier
		int numberOfNodes = incidence.size();
		for(int contNode=0; contNode<numberOfNodes; contNode++){//loop in number of nodes --> contNode=currentNode
			
			ArrayList<Double> multipliers = new ArrayList<Double>();
			newShapeFunction.add(originalShapeFunction.getElement(contNode));//store the original shape function in the new Shape function 
			enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE");//storing the enrichment matrix
			int numberOfEnrichmentTypes = enrichmentArray.size();
			int indexMult = 0;
			
			for(int contEnrich=0; contEnrich<numberOfEnrichmentTypes; contEnrich++){//loop in the differents Belytschko
				int numberOfEnrichmentParameters = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).size();
				for(int contParameters=0; contParameters<numberOfEnrichmentParameters; contParameters++){
					multipliers.add(indexMult, enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters));//cada tipo de enriquecimento vai ter o seu array de multiplicação
					indexMult++;
				}
			}
			
			for(int contMultiplier=0; contMultiplier<multipliers.size(); contMultiplier++){
				double nextShapeValue = originalShapeFunction.getElement(contNode)*multipliers.get(contMultiplier);
				newShapeFunction.add(nextShapeValue);
			}
			
		}	
		
		IVector n = new IVector(newShapeFunction.size());
		
		for(int i=0; i<n.getSize(); i++){
			n.setElement(i, newShapeFunction.get(i));
		}
		
		return n;		
	}

	public IMatrix getDerivedShapeFunction(double[] g, IVector natCoordsInGlobCoords, IMatrix cN, ArrayList<ElementNode> incidence) {

		IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
		IMatrix PULocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(g, cN); 
		IVector nCgC = natCoordsInGlobCoords;
		
		//calculing jacobian
		int jacobianNumRows = PULocalDerivedShapeFunction.getNumRow();
		int jacobianNumCol = cN.getNumCol();
		IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
		jacobian.setZero();
		jacobian.mul(PULocalDerivedShapeFunction, cN);
	
		//inverse of jacobian
		int problemDimension = cN.getNumCol();
		IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);
		
		if(problemDimension==1){
			j1.setElement(0, 0, (1 / jacobian.getElement(0, 0)));
		}
		else if(problemDimension==2){
			j1.setZero();
			j1.setElement(0, 0, jacobian.getElement(1, 1));
			j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
			j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
			j1.setElement(1, 1, jacobian.getElement(0, 0));
			j1.transpose();
			j1.setScale(1.0 / jacobian.determinantLU());
		}
		else if(problemDimension==3){
			j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
			j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
			j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
			j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
			j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
			j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
			j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
			j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
			j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));

			j1.transpose();
			j1.setScale((1.0 / (jacobian.determinantLU())));
		}
		
		//calculing PUGlobalDerived
		IMatrix PUGlobalDerivedShapeFunction = new IMatrix(problemDimension, PULocalDerivedShapeFunction.getNumCol());
		PUGlobalDerivedShapeFunction.mul(j1, PULocalDerivedShapeFunction);
		
		//creating news ArrayList (final DerivedShapeFunction)
		ArrayList<Double> newXDerivedShapeFunction = new ArrayList<Double>();
		ArrayList<Double> newYDerivedShapeFunction = new ArrayList<Double>();
		ArrayList<Double> newZDerivedShapeFunction = new ArrayList<Double>();
		ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();		
		
		//loop nodes adding multipliers contribution of each node
		int numberOfNodes = incidence.size();
		for(int contNode=0; contNode<numberOfNodes; contNode++){//loop in nodes (cont = node analyzed)
			
			ArrayList<Double> multipliers = new ArrayList<Double>();
			ArrayList<Double> XDevMultipliers = new ArrayList<Double>();
			ArrayList<Double> YDevMultipliers = new ArrayList<Double>();
			ArrayList<Double> ZDevMultipliers = new ArrayList<Double>();
			if(problemDimension==1){
				newXDerivedShapeFunction.add(PUGlobalDerivedShapeFunction.getElement(0,contNode));
			}
			else if(problemDimension==2){
				newXDerivedShapeFunction.add(PUGlobalDerivedShapeFunction.getElement(0,contNode));
				newYDerivedShapeFunction.add(PUGlobalDerivedShapeFunction.getElement(1,contNode));
			}
			else if(problemDimension==3){
				newXDerivedShapeFunction.add(PUGlobalDerivedShapeFunction.getElement(0,contNode));
				newYDerivedShapeFunction.add(PUGlobalDerivedShapeFunction.getElement(1,contNode));
				newZDerivedShapeFunction.add(PUGlobalDerivedShapeFunction.getElement(2,contNode));
			}
			
			enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE");//pega os tipos de enriquecimento
			int numberOfEnrichmentTypes = enrichmentArray.size();
			int indexMult = 0;
			
			for(int contEnrich=0; contEnrich<numberOfEnrichmentTypes; contEnrich++){
				int numberOfEnrichmentParameters = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).size();
				for(int contParameters=0; contParameters<numberOfEnrichmentParameters; contParameters++){
					multipliers.add(indexMult, enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters));//aux
					XDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters));//auxX	
					YDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters));//auxY
					ZDevMultipliers.add(indexMult, enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode)).get(contParameters));//auxZ
					indexMult++;
				}
			}
			
			if(problemDimension==1){
				for(int contMultiplier=0; contMultiplier<XDevMultipliers.size(); contMultiplier++){
					double nextXDevShapeValue = (originalShapeFunction.getElement(contNode)*XDevMultipliers.get(contMultiplier))+(PUGlobalDerivedShapeFunction.getElement(0, contNode)*multipliers.get(contMultiplier));
					newXDerivedShapeFunction.add(nextXDevShapeValue);
				}
			}
			else if(problemDimension==2){
				for(int contMultiplier=0; contMultiplier<XDevMultipliers.size(); contMultiplier++){
					double nextXDevShapeValue = (originalShapeFunction.getElement(contNode)*XDevMultipliers.get(contMultiplier))+(PUGlobalDerivedShapeFunction.getElement(0, contNode)*multipliers.get(contMultiplier));
					newXDerivedShapeFunction.add(nextXDevShapeValue);
				}
				for(int contMultiplier=0; contMultiplier<YDevMultipliers.size(); contMultiplier++){
					double nextYDevShapeValue = (originalShapeFunction.getElement(contNode)*YDevMultipliers.get(contMultiplier))+(PUGlobalDerivedShapeFunction.getElement(1, contNode)*multipliers.get(contMultiplier));
					newYDerivedShapeFunction.add(nextYDevShapeValue);
				}
			}
			else if(problemDimension==3){
				for(int contMultiplier=0; contMultiplier<XDevMultipliers.size(); contMultiplier++){
					double nextXDevShapeValue = (originalShapeFunction.getElement(contNode)*XDevMultipliers.get(contMultiplier))+(PUGlobalDerivedShapeFunction.getElement(0, contNode)*multipliers.get(contMultiplier));
					newXDerivedShapeFunction.add(nextXDevShapeValue);
				}
				for(int contMultiplier=0; contMultiplier<YDevMultipliers.size(); contMultiplier++){
					double nextYDevShapeValue = (originalShapeFunction.getElement(contNode)*YDevMultipliers.get(contMultiplier))+(PUGlobalDerivedShapeFunction.getElement(1, contNode)*multipliers.get(contMultiplier));
					newYDerivedShapeFunction.add(nextYDevShapeValue);
				}
				for(int contMultiplier=0; contMultiplier<ZDevMultipliers.size(); contMultiplier++){
					double nextZDevShapeValue = (originalShapeFunction.getElement(contNode)*ZDevMultipliers.get(contMultiplier))+(PUGlobalDerivedShapeFunction.getElement(2, contNode)*multipliers.get(contMultiplier));
					newZDerivedShapeFunction.add(nextZDevShapeValue);
				}
			}
		}	
		
		IMatrix d = new IMatrix(problemDimension,newXDerivedShapeFunction.size());
		
		for(int i=0; i<newXDerivedShapeFunction.size(); i++){
			if(problemDimension==1){
				d.setElement(0, i, newXDerivedShapeFunction.get(i));
			}
			else if(problemDimension==2){
				d.setElement(0, i, newXDerivedShapeFunction.get(i));
				d.setElement(1, i, newYDerivedShapeFunction.get(i));
			}
			else if(problemDimension==3){
				d.setElement(0, i, newXDerivedShapeFunction.get(i));
				d.setElement(1, i, newYDerivedShapeFunction.get(i));
				d.setElement(2, i, newZDerivedShapeFunction.get(i));
			}
		}
		return d;
	}
	
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		return this.originalShape.getDerivedShapeFunction(g, cN);
	}
	
	public IMatrix getNaturalNodalCoords() {
		return originalShape.getNaturalNodalCoords();
	}
	
	public String getType() {
		return "originalShape.getType()";
	}
	
	public int getIntegrationOrder(Element element) {
		int[] io = ((ParametricElement) element).getIntegrationOrder();
		return io[0];
	}
	
	public int getIntegrationOrder(){
		return originalShape.getIntegrationOrder();
	}
	
	public int[] getDerivedIntegrationOrder() {
		return originalShape.getDerivedIntegrationOrder();
	}
	
	public int getNumberOfNodes() {
		return originalShape.getNumberOfNodes();
	}
	
	public void setOriginalShape(Shape originalShape){
		this.originalShape = originalShape;
	}

	@Override
	public Shape getAreaShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Element getElement() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getLineShape() {
		this.originalShape.getLineShape();
		return null;
	}

	@Override
	public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cn) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getVolumeShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isCombinable(Element a) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public IVector getShapeFunction(double[] g, IMatrix cn) {
		IVector shapeFunc = this.originalShape.getShapeFunction(g, cn);
		return shapeFunc;
	}
	
	public Shape getOriginalShape(){
		return this.originalShape;
	}
	
}


