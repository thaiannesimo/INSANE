/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2004
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
*
* Author's email : insane@dees.ufmg.br
* Author's Website : http://www.dees.ufmg.br/insane
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.
*
*/
package br.ufmg.dees.insane.model.xfemModel.crackGrowthDirectionLaw;

import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackTip;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.xfem.IEigenvalueDecomposition;

/**
 * @author Kelson Wolff 
 *
 */
public class NonLocalPrincipalStressDirection extends CrackGrowthDirectionLaw{
	
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	protected double declineL;
	
	/**
	 * 
	 */
	public NonLocalPrincipalStressDirection() {
		// TODO Auto-generated constructor stub
	}
	
	/**
	 * @return Returns the declineL.
	 */
	public double getDeclineL() {
		return declineL;
	}

	/**
	 * @param declineL The declineL to set.
	 */
	public void setDeclineL(double declineL) {
		this.declineL = declineL;
	}

	/**
	 * Gets the normal vector for a crack surface extended from the provided
	 * crack tip point to the next element boundary.
	 * @param elements The Neighbors of Element that contains the
	 * crack tip point.
	 * @param crackTipPoint The crack tip point.
	 * @return The crack surface normal vector.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
     * by web Service - substitution of system.exit)
	 */
	public IVector getDirection(List<XFEMElement> elements,IPoint3d crackTipPoint) throws Exception{
//		IMatrix stressTensor = this.getWeightedAverageOfStresses(elements,crackTipPoint);
//		IEigenvalueDecomposition direction = new IEigenvalueDecomposition(stressTensor);
//		IMatrix eValues = direction.getD();
//		double majorValue = 0.0;
//		int a = 0;
//		for(int i=0; i<2; i++){
//			for(int j=0; j<2; j++){
//				if(i==j){
//					if(eValues.getElement(i,j) > majorValue){
//						majorValue = eValues.getElement(i,j);
//						a = i;
//					}
//				}
//			}
//		}
//		IMatrix eVectors = direction.getV();
//		IVector normalVector = new IVector(2);
//		eVectors.getColumn(a,normalVector);
//		return normalVector;
		return this.getWeightedAverageOfEigenVectors(elements, crackTipPoint);
	}
	
	/**
	 * Gets the weighted average stress tensor obtained 
	 * from average calculus of all stress tensor relative
	 * to each gauss point of each element pertaining to 
	 * parameter elements.
	 * @param elements The List containing an Element and all his neighbors.
	 * @param crackTipPoint The crack tip point.
	 * @return The weighted average stress tensor.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
     * by web Service - substitution of system.exit)
	 */
	public IMatrix getWeightedAverageOfStresses(List<XFEMElement> elements,IPoint3d crackTipPoint) throws Exception{
		
		IPoint3d cTP = crackTipPoint;
		double A = (Math.PI * Math.pow(this.getDeclineL(),2))/4.0;
		double sumW = 0.0;
		ListIterator<XFEMElement> elms = elements.listIterator();
		while(elms.hasNext()){
			XFEMElement el = (XFEMElement) elms.next();
			ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
			while(dgs.hasNext()){
				Degeneration dg = (Degeneration) dgs.next();
				IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
				IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
				double distance = crackTipPoint.distance(gPoint);
				if(distance <= this.getDeclineL()){
					ConstitutiveModel cm = dg.getRepresentation().getCm();
					if(cm instanceof LinearElasticConstModel){
						double w = this.getWeightedFunction(p,cTP);
						sumW = sumW + (w * A);
					}
				}
			}
		}
		
		IMatrix sumSigma = new IMatrix(2,2);
		sumSigma.setZero();
		elms = elements.listIterator();
		while(elms.hasNext()){
			XFEMElement el = (XFEMElement) elms.next();
			ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
			while(dgs.hasNext()){
				Degeneration dg = (Degeneration) dgs.next();
				IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
				IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
				double distance = crackTipPoint.distance(gPoint);
				if(distance <= this.getDeclineL()){
					ConstitutiveModel cm = dg.getRepresentation().getCm();
					if(cm instanceof LinearElasticConstModel){
						double w = this.getWeightedFunction(p,cTP);
						w = w / sumW;
						IVector stress = el.getDegenerationDualInternalVariables(dg);
						IMatrix sigma = new IMatrix(2,2);
						sigma.setElement(0, 0, stress.getElement(0));
						sigma.setElement(1, 1, stress.getElement(1));
						sigma.setElement(0, 1, stress.getElement(2));
						sigma.setElement(1, 0, stress.getElement(2));
						sigma.scale(w * A);
						sumSigma.add(sigma);
					}
				}
			}
		}
		
		IMatrix stressTensor = new IMatrix(2,2);
		for(int i=0; i<2; i++)
			for(int j=0; j<2; j++)
				stressTensor.setElement(i,j,sumSigma.getElement(i,j));
		
		return stressTensor;
	}
	
	/**
	 * Gets the weighted average stress tensor obtained 
	 * from average calculus of all stress tensor relative
	 * to each gauss point of each element pertaining to 
	 * parameter elements. Only traction stresses are computed.
	 * If negative values of principal stresses at a gauss point
	 * is found then this stress tensor is not included in computation.
	 * @param elements The List containing an Element and all his neighbors.
	 * @param crackTipPoint The crack tip point.
	 * @return The weighted average stress tensor computed only at gauss points that 
	 * yield traction in principal stress direction.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
     * by web Service - substitution of system.exit)
	 */
	public IMatrix getWeightedAverageOfStresses2(List<XFEMElement> elements,IPoint3d crackTipPoint) throws Exception{
		IPoint3d cTP = crackTipPoint;
		double A = (Math.PI * Math.pow(this.getDeclineL(),2))/4.0;
		double sumW = 0.0;
		ListIterator<XFEMElement> elms = elements.listIterator();
		while(elms.hasNext()){
			XFEMElement el = (XFEMElement) elms.next();
			ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
			while(dgs.hasNext()){
				Degeneration dg = (Degeneration) dgs.next();
				IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
				IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
				double distance = crackTipPoint.distance(gPoint);
				if(distance <= this.getDeclineL()){
					ConstitutiveModel cm = dg.getRepresentation().getCm();
					if(cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg)){
						double w = this.getWeightedFunction(p,cTP);
						sumW = sumW + (w * A);
					}
				}
			}
		}
		
		IMatrix sumSigma = new IMatrix(2,2);
		sumSigma.setZero();
		elms = elements.listIterator();
		while(elms.hasNext()){
			XFEMElement el = (XFEMElement) elms.next();
			ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
			while(dgs.hasNext()){
				Degeneration dg = (Degeneration) dgs.next();
				IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
				IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
				double distance = crackTipPoint.distance(gPoint);
				if(distance <= this.getDeclineL()){
					ConstitutiveModel cm = dg.getRepresentation().getCm();
					if(cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg)){
						double w = this.getWeightedFunction(p,cTP);
						w = w / sumW;
						IVector stress = el.getDegenerationDualInternalVariables(dg);
						IMatrix sigma = new IMatrix(2,2);
						sigma.setElement(0, 0, stress.getElement(0));
						sigma.setElement(1, 1, stress.getElement(1));
						sigma.setElement(0, 1, stress.getElement(2));
						sigma.setElement(1, 0, stress.getElement(2));
						sigma.scale(w * A);
						sumSigma.add(sigma);
					}
				}
			}
		}
		
		IMatrix stressTensor = new IMatrix(2,2);
		for(int i=0; i<2; i++)
			for(int j=0; j<2; j++)
				stressTensor.setElement(i,j,sumSigma.getElement(i,j));
		
		return stressTensor;
	}
	
	/**
	 * Computes the weighted Function for each provided gauss point. The weighted
	 * Function is a monotonic decreasing function of the distance between the gauss point  
	 * and the crack tip point. This method is used for compute the crack growth direction 
	 * in NonLocalPrincipalStressDirection class.
	 * @param gaussPoint The gauss point.
	 * @param crackTipPoint The crack tip point.
	 * with respect to distance between the gauss point and the crack tip point.
	 * @return The weighted Function for each provided gauss point.
	 */
	public double getWeightedFunction(IVector gaussPoint, IPoint3d crackTipPoint){
		return 0.0;
	}

	@Override
	public double computeGrowthAngle(CrackTip aTip) {
		// TODO Auto-generated method stub
		return 0;
	}
	
	private boolean hasTractionPrincipalStress(XFEMElement elm, Degeneration dg) throws Exception{
		IVector stress = elm.getDegenerationDualInternalVariables(dg);
		IMatrix sigma = new IMatrix(2,2);
		sigma.setElement(0, 0, stress.getElement(0));
		sigma.setElement(1, 1, stress.getElement(1));
		sigma.setElement(0, 1, stress.getElement(2));
		sigma.setElement(1, 0, stress.getElement(2));
		IEigenvalueDecomposition direction = new IEigenvalueDecomposition(sigma);
		IMatrix eValues = direction.getD();
		int numberOfPositiveStresses = 0;
		for(int i=0; i<2; i++){
			for(int j=0; j<2; j++){
				if(i==j){
					if(eValues.getElement(i,j) > 0)
						numberOfPositiveStresses++;
				}
			}
		}
		return (numberOfPositiveStresses > 0 ? true:false);
	}
	
	/**
	 * Gets the weighted average eigen-vector obtained 
	 * from average calculus of all eigen-vector relative
	 * to each gauss point of each element pertaining to 
	 * parameter elements. Only traction stresses are computed.
	 * If negative values of principal stresses at a gauss point
	 * is found then this stress tensor is not included in computation.
	 * @param elements The List containing an Element and all his neighbors.
	 * @param crackTipPoint The crack tip point.
	 * @return The weighted average eigen-vector computed only at gauss points that 
	 * yield traction in principal stress direction.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
     * by web Service - substitution of system.exit)
	 */
	public IVector getWeightedAverageOfEigenVectors(List<XFEMElement> elements,IPoint3d crackTipPoint) throws Exception{
		IPoint3d cTP = crackTipPoint;
		double A = (Math.PI * Math.pow(this.getDeclineL(),2))/4.0;
		double sumW = 0.0;
		ListIterator<XFEMElement> elms = elements.listIterator();
		while(elms.hasNext()){
			XFEMElement el = (XFEMElement) elms.next();
			ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
			while(dgs.hasNext()){
				Degeneration dg = (Degeneration) dgs.next();
				IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
				IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
				double distance = crackTipPoint.distance(gPoint);
				if(distance <= this.getDeclineL()){
					ConstitutiveModel cm = dg.getRepresentation().getCm();
					if(cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg)){
						double w = this.getWeightedFunction(p,cTP);
						sumW = sumW + (w * A);
					}
				}
			}
		}
		
		IVector sumNormalVector = new IVector(2);
		sumNormalVector.zero();
		elms = elements.listIterator();
		while(elms.hasNext()){
			XFEMElement el = (XFEMElement) elms.next();
			ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
			while(dgs.hasNext()){
				Degeneration dg = (Degeneration) dgs.next();
				IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
				IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
				double distance = crackTipPoint.distance(gPoint);
				if(distance <= this.getDeclineL()){
					ConstitutiveModel cm = dg.getRepresentation().getCm();
					if(cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg)){
						double w = this.getWeightedFunction(p,cTP);
						w = w / sumW;
						IVector stress = el.getDegenerationDualInternalVariables(dg);
						IMatrix sigma = new IMatrix(2,2);
						sigma.setElement(0, 0, stress.getElement(0));
						sigma.setElement(1, 1, stress.getElement(1));
						sigma.setElement(0, 1, stress.getElement(2));
						sigma.setElement(1, 0, stress.getElement(2));
						IEigenvalueDecomposition direction = new IEigenvalueDecomposition(sigma);
						IMatrix eValues = direction.getD();
						double majorValue = 0.0;
						int a = 0;
						for(int i=0; i<2; i++){
							for(int j=0; j<2; j++){
								if(i==j){
									if(eValues.getElement(i,j) > majorValue){
										majorValue = eValues.getElement(i,j);
										a = i;
									}
								}
							}
						}
						IMatrix eVectors = direction.getV();
						IVector normalVector = new IVector(2);
						eVectors.getColumn(a,normalVector);
						normalVector.scale(w * A);
						sumNormalVector.add(normalVector);
					}
				}
			}
		}
		IVector eigenVector = new IVector(2);
		for(int i=0; i<2; i++)
			eigenVector.setElement(i, sumNormalVector.getElement(i));
		
		return eigenVector;
	}
	
	/**
	 * Gets the average eigen-vector obtained 
	 * from calculus of all eigen-vector relative
	 * to each gauss point of each element pertaining to 
	 * parameter elements. Only traction stresses are computed.
	 * If negative values of principal stresses at a gauss point
	 * is found then this stress tensor is not included in computation.
	 * @param elements The List containing an Element and all his neighbors.
	 * @param crackTipPoint The crack tip point.
	 * @return The average eigen-vector computed only at gauss points that 
	 * yield traction in principal stress direction.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
     * by web Service - substitution of system.exit)
	 */
	public IVector getAverageOfEigenVectors(List<XFEMElement> elements,IPoint3d crackTipPoint) throws Exception{
		double nPoints = 0.0;
		ListIterator<XFEMElement> elms = elements.listIterator();
		while(elms.hasNext()){
			XFEMElement el = (XFEMElement) elms.next();
			ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
			while(dgs.hasNext()){
				Degeneration dg = (Degeneration) dgs.next();
				IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
				IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
				double distance = crackTipPoint.distance(gPoint);
				if(distance <= this.getDeclineL()){
					ConstitutiveModel cm = dg.getRepresentation().getCm();
					if(cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg))
						nPoints = nPoints + 1.0;
				}
			}
		}
		
		IVector sumNormalVector = new IVector(2);
		sumNormalVector.zero();
		elms = elements.listIterator();
		while(elms.hasNext()){
			XFEMElement el = (XFEMElement) elms.next();
			ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
			while(dgs.hasNext()){
				Degeneration dg = (Degeneration) dgs.next();
				IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
				IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
				double distance = crackTipPoint.distance(gPoint);
				if(distance <= this.getDeclineL()){
					ConstitutiveModel cm = dg.getRepresentation().getCm();
					if(cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg)){
						IVector stress = el.getDegenerationDualInternalVariables(dg);
						IMatrix sigma = new IMatrix(2,2);
						sigma.setElement(0, 0, stress.getElement(0));
						sigma.setElement(1, 1, stress.getElement(1));
						sigma.setElement(0, 1, stress.getElement(2));
						sigma.setElement(1, 0, stress.getElement(2));
						IEigenvalueDecomposition direction = new IEigenvalueDecomposition(sigma);
						IMatrix eValues = direction.getD();
						double majorValue = 0.0;
						int a = 0;
						for(int i=0; i<2; i++){
							for(int j=0; j<2; j++){
								if(i==j){
									if(eValues.getElement(i,j) > majorValue){
										majorValue = eValues.getElement(i,j);
										a = i;
									}
								}
							}
						}
						IMatrix eVectors = direction.getV();
						IVector normalVector = new IVector(2);
						eVectors.getColumn(a,normalVector);
						normalVector.scale(1.0/nPoints);
						sumNormalVector.add(normalVector);
					}
				}
			}
		}
		IVector eigenVector = new IVector(2);
		for(int i=0; i<2; i++)
			eigenVector.setElement(i, sumNormalVector.getElement(i));
		
		return eigenVector;
	}

}
