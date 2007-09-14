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
package br.ufmg.dees.insane.model.femModel.loads;

import java.util.ListIterator;

import br.ufmg.dees.insane.shape.Shape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

public abstract class ParametricEquivalentNodalValue {

	protected Shape geometricShape;
	protected Shape stateVariableShape;
	protected ElementLoad elmLoad;

	public IMatrix getEquivalentNodalValues() {

		PointLoad pf;
		int nNos = this.elmLoad.getPointLoadsList().size();
		double L;
		IVector gs;
		IVector svs;
		int ngdl = this.elmLoad.getPointLoadsList().get(0).getSize();
		IMatrix ftip = new IMatrix(nNos,ngdl);
		ftip.setZero();
		IMatrix ft = new IMatrix(nNos,ngdl);
		ft.setZero();

		IMatrix integrationPointsNaturalCoords = (IMatrix)this.geometricShape.getIntegrationPointsNaturalCoords(); 
		IVector integrationPointsWeights = (IVector)this.geometricShape.getIntegrationPointsWeights(); 
		
		for(int c = 0; c <integrationPointsNaturalCoords.getNumCol();c++){
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(c).toDoubleArray();

			L = this.getTransformationFactor(naturalCoords);
			gs = (this.getGeometricShape()).getShapeFunction(naturalCoords,null);
			svs = (this.getStateVariableShape()).getShapeFunction(naturalCoords,null);
			for(int i = 0; i < ngdl; i++) // para todos os graus de liberdade
			{
				IVector tNi = new IVector(nNos);//para um grau de liberdade i, armazena os valores de todos os pointforces
				IVector fti = new IVector(svs);//instancia fti, fazendo fti = n

				ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
				int k = 0;
				while(pfs.hasNext())
				{
					pf = (PointLoad) pfs.next();
					tNi.setElement(k, ((pf.getLoads()).getDoublePointValue(i)));// percorre a lista de pointforces e coloca na posicao k de tNi a forca correspondente ao grau de liberdade i
					k++;
				}
				double nTNi = gs.dot(tNi);//produto escalar n*tNi
				fti.scale(((nTNi)*(integrationPointsWeights.getElement(c))*(L)));// produto: (fti = n) * nTNi * peso do ponto de gauss * L
				ftip.setColumn(i, fti);//cada coluna de ftip representa a contribuicao do grau de liberdade i de um ponto de gauss
			}
			//cada linha de ft representa um vetor com os seis graus de liberdade possiveis
			ft.add(ftip);//adiciona a contribuicao de cada ponto de gauss
		}

		return ft;
	}

	/** Return the transformation factor to the natural system and cartesian system.
	 *  @param ip The IntegrationPoint that will be used for the calculation of transformation factor.
	 *  @return double The transformation factor to the natural system and cartesian system.
	 */
	protected double getTransformationFactor(double[] naturalCoords){
		return 0.0;
	}

	/**
	 * The method return the shape function of this parametric equivalent node value.
	 * @return shape The shape function of this parametric equivalent node value.
	 */
	public Shape getGeometricShape() {
		return geometricShape;
	}

	/**
	 * @param shape The shape to set.
	 */
	public void setGeometricShape(Shape shape) {
		this.geometricShape = shape;
	}

	/**
	 * The method return the element loads of this parametric equivalent node value.
	 * @return shape The list of element loads of this parametric equivalent node value.
	 */
	public ElementLoad getElmLoads() {
		return elmLoad;
	}

	/**
	 * @param elmLoads The shape to set.
	 */
	public void setElmLoads(ElementLoad elmLoad) {
		this.elmLoad = elmLoad;
	}

	public Shape getStateVariableShape() {
		return stateVariableShape;
	}

	public void setStateVariableShape(Shape stateVariableShape) {
		this.stateVariableShape = stateVariableShape;
	}

}