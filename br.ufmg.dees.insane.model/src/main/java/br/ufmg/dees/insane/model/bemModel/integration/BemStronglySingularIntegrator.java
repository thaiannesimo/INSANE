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

package br.ufmg.dees.insane.model.bemModel.integration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliaryOuterBoundary;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/** A class which responsible for the strongly singular integration.
 * @author Filipe Emanuel
 * @since May 2012
 */
public class BemStronglySingularIntegrator {
	
	/**
	 * The method responsible to evaluate the strongly singular 1D integration.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateShapeFundSol1D(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		// check which node coincides with the collocation point
		int iSingularNode = e.whichNode(cp);
		IVector vKroneckerDelta = new IVector(iNodesPerElem);
		vKroneckerDelta.setElement(iSingularNode, 1);
		
		double dNu = materialvalues.get("POISSON");
		
		int iIntegrationOrder = 10;

		IMatrix mHa = new IMatrix(2, 2);
		mHa.setZero();
		mHa.setElement(0, 1, -(1.0 - 2.0 * dNu) / (4.0 * Math.PI * (1.0 - dNu)));
		mHa.setElement(1, 0, -mHa.getElement(0, 1));
		mHa.setElement(0, 0, 0.0);
		mHa.setElement(1, 1, 0.0);

		IMatrix mHb = new IMatrix(mHa);

		// evaluate the intrinsicPts A and B (-1 and 1) 
		double[] intrinsicPtA = new double[4];
		double[] intrinsicPtB = new double[4];				
		intrinsicPtA[0] = -1;
		intrinsicPtB[0] = 1;

		// evaluate the Jacobians for the new intrinsicPts 
		IMatrix derivedShapeFunctionPtA = shape.getDerivedShapeFunction(intrinsicPtA, cartesianNodalCoordsMatrix);
		IMatrix derivedShapeFunctionPtB = shape.getDerivedShapeFunction(intrinsicPtB, cartesianNodalCoordsMatrix);
		double jacPtA = e.getJacobianTransformation(derivedShapeFunctionPtA, cartesianNodalCoordsMatrix);
		double jacPtB = e.getJacobianTransformation(derivedShapeFunctionPtB, cartesianNodalCoordsMatrix);

		// check which node coincides with the collocation point
		int iNodeLocId = 0;		
		for (int i = 0; i < iNodesPerElem; i++) {			
			if (cp.getPoint().equals(e.getNode(i).getPoint())) {
				iNodeLocId = i;
			}			
		}

		// determine number of sub-regions and the local node
		int	iNumSubReg	= 0;		
		if (iNodeLocId == 2) {
			iNumSubReg = 2;
		} else {
			iNumSubReg = 1;
		}

		// loop over the element node
		for (int k = 0; k < iNodesPerElem; k++) {

			if (k == iNodeLocId) {

				//-------------------------------------------------------
				//-------------------------------------------------------
				// nodes coincide - strongly singular integration
				//-------------------------------------------------------
				//-------------------------------------------------------

				//-----------------------------------------------------
				// compute C.P.V. by the Guiggiani-Casalini procedure
				//-----------------------------------------------------

				// loop over the sub-regions
				for (int n = 0; n < iNumSubReg; n++) {

					// loop over the Gauss-Points
					for (int i = 0; i < iIntegrationOrder; i++) {

						//-----------------------------------------------------
						// sub-element transformation
						//-----------------------------------------------------

						double dXdXb = 0.0;
						double dTransformedGaussCoord = 0.0;
						double currentXsiGaussPoint = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);

						switch(iNodeLocId) {

						case(0):
							dXdXb = 1.0;
						dTransformedGaussCoord  = currentXsiGaussPoint;
						break;

						case(1):
							dXdXb = 1.0;
						dTransformedGaussCoord  = currentXsiGaussPoint;
						break;

						case(2):
							dXdXb = 0.5;
						if (n == 1) {
							dTransformedGaussCoord  = currentXsiGaussPoint - 1.0;
							dTransformedGaussCoord *= 0.5;
						} else {
							dTransformedGaussCoord  = currentXsiGaussPoint + 1.0;
							dTransformedGaussCoord *= 0.5;
						}
						break;

						default:
							System.out.println("Local node number greater than number of nodes !");
							break;
						}						

						double[] naturalGaussCoords = new double[4];
						naturalGaussCoords[0] = dTransformedGaussCoord;
						IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
						IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
						IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
						double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
						double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
						IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

						// compute fundamental solution
						IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);

						// Evaluate Integral (part1)
						IMatrix scaledKernel = kernel.scaleMatrix(shapeFunction.getElement(k) * jac * weight * dXdXb);
						coefficients.addMatrix(scaledKernel, 0, k * numCol);

						// Evaluate Integral (part2)
						switch(iNodeLocId) {
						case(0):							
							IMatrix scaledmHb = mHb.scaleMatrix(weight * (1 / (-dTransformedGaussCoord + 1.0)));
						coefficients.addMatrix(scaledmHb, 0, k * numCol);						
						if (i == 0) {							
							double dLogAbsJacB = Math.log(jacPtB);
							scaledmHb = mHb.scaleMatrix(dLogAbsJacB);
							coefficients.addMatrix(scaledmHb, 0, k * numCol);
						}						
						break;
						case(1):							
							IMatrix scaledmHa = mHa.scaleMatrix(weight * (1 / (-dTransformedGaussCoord - 1.0)));
						coefficients.addMatrix(scaledmHa, 0, k * numCol);						
						if (i == 0) {							
							double dLogAbsJacA = Math.log(jacPtA);
							scaledmHa = mHa.scaleMatrix(-dLogAbsJacA);
							coefficients.addMatrix(scaledmHa, 0, k * numCol);							
						}						
						break;
						default:
							break;
						}
					}
				}
			} else {

				//-------------------------------------------------------
				//-------------------------------------------------------
				// nodes do not coincide - regular GAUSS integration
				//-------------------------------------------------------
				//-------------------------------------------------------

				for (int i = 0; i < iIntegrationOrder; ++i) {

					double[] naturalGaussCoords = new double[4];
					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);			
					IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
					IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
					IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());			
					double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
					double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
					IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

					// compute fundamental solutions
					IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
					IMatrix scaledKernel = kernel.scaleMatrix(shapeFunction.getElement(k) * jac * weight);
					coefficients.addMatrix(scaledKernel, 0, k * numCol);

				}

			}

		}	
		
		return coefficients;
		
	}

	/**
	 * The method responsible to evaluate the strongly singular 2D integration.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateShapeFundSol2D(int key, BemElement e, BemNode cp, FundamentalSolution fs) {
		


		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int xsiIntegrationOrder = 8;
		int etaIntegrationOrder = 8;

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		// check which node coincides with the collocation point
		int iSingularNode = e.whichNode(cp);
		IVector vKroneckerDelta = new IVector(iNodesPerElem);
		vKroneckerDelta.setElement(iSingularNode, 1);

		// Evaluation of the mEijk and mWijkl subcell terms.
		ArrayList<BemAuxiliarySubElement> subCellsList = e.getSubCells(cp);
		ListIterator<BemAuxiliarySubElement> subCells = subCellsList.listIterator();
		while (subCells.hasNext()) {

			BemAuxiliarySubElement cSubCell = subCells.next();

			for (int i = 0; i < xsiIntegrationOrder; i++) {

				for (int j = 0; j < etaIntegrationOrder; j++) {

					double[] naturalGaussCoords = new double[2];

					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
					double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

					naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
					double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

					// get the modified coordinates
					double[] modifiedNaturalCoords = cSubCell.getTransformedCoordinates(naturalGaussCoords);

					// mapping function values
					IVector shapeFunctionS = e.getSInterpolation(modifiedNaturalCoords);					

					// jacobian
					IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
					double dModifiedJacobian = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
					double dJacobian = cSubCell.getJacobian(naturalGaussCoords);
					double jac = dModifiedJacobian * dJacobian;
					IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

					IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());

					// compute fundamental solution
					IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
					for (int k = 0; k < iNodesPerElem; k++) {
						IMatrix scaledKernel = kernel.scaleMatrix((shapeFunctionS.getElement(k) - vKroneckerDelta.getElement(k)) * jac * xsiWeight * etaWeight);
						coefficients.addMatrix(scaledKernel, 0, numCol * k);
					}			
				}
			}
		}

		// Evaluation of the mWijkl outer boundary terms.
		ArrayList<BemAuxiliaryOuterBoundary> outerBoundariesList = e.getOuterBoundaries(cp);
		ListIterator<BemAuxiliaryOuterBoundary> outerBoundaries = outerBoundariesList.listIterator();
		while (outerBoundaries.hasNext()) {

			BemAuxiliaryOuterBoundary cOuterBoundary = outerBoundaries.next();

			for (int i = 0; i < xsiIntegrationOrder; i++) {	

				double[] naturalGaussCoords = new double[1];

				naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
				double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

				int iFaceNumber = 0;
				IVector vNormal = cOuterBoundary.getNormalVector(naturalGaussCoords, iFaceNumber);
				double jac = cOuterBoundary.getJacobian(naturalGaussCoords);

				IPoint3d cartesianGaussPoint = new IPoint3d(cOuterBoundary.getCartesianCoords(naturalGaussCoords));	

				IVector vDistanceVector = new IVector(2);
				double dR = cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDistanceVector);
				vDistanceVector.scale(dR);

				double dot = vDistanceVector.dot(vNormal);
				double clog = Math.log(dR);

				// compute fundamental solution
				IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);				
				IMatrix scaledKernel = kernel.scaleMatrix(jac * xsiWeight * dot * clog);
				coefficients.addMatrix(scaledKernel, 0, numCol * iSingularNode);
				
			}
		}

		
		return coefficients;
		
	}
	
//	/**
//	 * The method responsible to evaluate the strongly singular 2D integration.
//	 * @param key An id key tag for which kernel to integrate.
//	 * @param e The element to be integrated.
//	 * @param cp The current collocation node.
//	 * @param fs The fundamental solution.
//	 * @return A matrix with the integration coefficients for the given e, cp and key.
//	 */
//	public static IMatrix integrateShapeFundSol2DBoundaryElements(int key, BemElement e, BemNode cp, FundamentalSolution fs) {
//		
//		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
//		int xsiIntegrationOrder = 8;
//		int etaIntegrationOrder = 8;
//		int rhoIntegrationOrder = 6;
//		int theIntegrationOrder = 4;
//
//		// OBS. Each boundary element has only one degeneration which holds the element material.
//		Degeneration degeneration = e.getDegenerations().listIterator().next();
//		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();
//
//		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
//		Shape shape = e.getShape();
//		double[] lb = e.getShiftLambda();
//		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
//
//		int iNodesPerElem = shape.getNumberOfNodes();
//
//		IMatrix coefficients = fs.getKernelSize(key);
//		int numRow = coefficients.getNumRow();
//		int numCol = coefficients.getNumCol();
//		coefficients.setSize(numRow, numCol * iNodesPerElem);
//
//		// check which node coincides with the collocation point and defining number of sub-regions; 
//		int iSingularNode = e.whichNode(cp);
//		int iNumSubregions = 2;
//		if (iSingularNode > 3) { iNumSubregions = 3; }
//
//		// loop over the element node
//			for (int k = 0; k < iNodesPerElem; k++) {
//
//					if (k == iSingularNode) {
//						
//						//-------------------------------------------------------
//						//-------------------------------------------------------
//						// nodes coincide - strongly singular integration
//						//-------------------------------------------------------
//						//-------------------------------------------------------
//						{
//							//-----------------------------------------------------
//							// compute C.P.V. by the Guiggiani-Gigante procedure
//							//-----------------------------------------------------
//
//							// creation of a dummy triangle for accessing the intr coord at the sing point
//							CBEDegenTriangle dummy( iLocNodeNum, 1 );
//
//							// intrinsic coordinate at singular point
//							CIntrinsic intrPt = *( dummy.getIntrCoordOfLocNode( 2 ) );
//
//							// element outward normal vector at singular point
//							CdVector vNormSing(3);
//							( rACalcBoundaryElement.getElement() ).getNormalVector(vNormSing, intrPt, 0);
//
//							// mapping function derivatives at singular point
//							CdMatrix mMapDerivSing;
//							( rACalcBoundaryElement.getElement() ).getMappingFunctionDeriv( mMapDerivSing, intrPt );
//
////							// mapping function values at singular point
////							CdVector vMapValSing;
////							( rACalcBoundaryElement.getElement() ).getMappingFunctionValues( vMapValSing, intrPt );
//
//							// all global node coordinates
//							CdMatrix mAllGlobalNodeCoor;
//							( rACalcBoundaryElement.getElement() ).getAllNodeCoordinates( mAllGlobalNodeCoor );
//
//							// basis for A-Matrix
//							CdMatrix mABar = mAllGlobalNodeCoor * mMapDerivSing;
//
//							// Jacobian at singular point
//							double dJacSing = ( rACalcBoundaryElement.getElement() ).getJacobian( intrPt );
//
//							CdMatrix mTmp( 3, 3 );	mTmp = 0.;
//
//							CdVector vAngles( 2 );
//							CdVector vA( 3 );
//							CdMatrix mfFunc( 3, 3 );
//
//							// loop over triangles
//							for( int m=1; m<=iNumSubregions; ++m )
//							{
//								// creation of the integration triangle
//								CBEDegenTriangle ATriangle( iLocNodeNum, m );
//								
//								// calculation of jac_theta
//								double dJacTheta = 0.5*ATriangle.getIntegrationAngle();
//								
//								for( int j = 0; j < iNumGaussPtTheta; ++j )	// loop over theta
//								{
//									double dTheta = dJacTheta * ( 1. + vGaussCoordsTheta[j] );
//									double dGlTheta = ATriangle.getGlobalTheta( dTheta );
//
//									vAngles(0) = cos( dGlTheta );	vAngles(1) = sin( dGlTheta );
//									vA = (mABar * vAngles);
//									
//									this->computef(mfFunc, vA, vNormSing, dJacSing);
//
//									double dRhoBar = ATriangle.getRhoBar( dTheta );
//
//									mTmp += vGaussWeigthsTheta[j] * log( dRhoBar * vA.getNorm() ) * mfFunc * dJacTheta;
//
//									double dJacRho = 0.5 * dRhoBar;
//				//*/	
//									for( int i = 0; i<iNumGaussPtRho; ++i )	// loop over rho
//									{
//										dWeights = vGaussWeigthsRho[i] * vGaussWeigthsTheta[j];
//
//										double dRho = dJacRho *( 1. + vGaussCoordsRho[i] );
//
//										intrinsicGaussPt = ATriangle.getIntrPtByPolar( dRho, dTheta );
//
//										// mapping function values
//										rACalcBoundaryElement.getUInterpolation( vShapeFunctionsU, intrinsicGaussPt );
//
//										// jacobian
//										dJacobian = rACalcBoundaryElement.getJacobian( intrinsicGaussPt );
//
//										// compute the cartesian coordinates of the gauss point
//										rACalcBoundaryElement.getCartesianCoordinates( cartesianGaussPt, intrinsicGaussPt );
//
//										// get the normal vector
//										rACalcBoundaryElement.getNormalVector( vNormal, intrinsicGaussPt, 0 );
//
//										// compute fundamental solution
//										m_pFundSol->getStaticTKernel( rACalcNode.getNode(), cartesianGaussPt, vNormal, mT_ij );
//
//										mTmp += ( mT_ij*dJacobian*vShapeFunctionsU(k)*dRho - (1./dRho) * mfFunc)*dJacRho*dJacTheta*dWeights;
//
//									}	// end of rho loop	//*/
//								}	// end of theta loop
//							}	// end of loop over triangles
//							
//							deltaHiE.AddPartMatrix( mTmp, 0, (k*iDofPerNode) );
//						}
//						
//						
//					} else {				
//						
//						for ( int h = 0 ; h < iNumSubregions; ++h ) 
//						{
//							CBEDegenTriangle Triangle(iLocNodeNum,h+1);
//
//							for ( int i = 0; i < iNumGaussPtXsi; ++i )
//							{
//								intrinsicGaussPt.setIntrCoordinate( 0, vGaussCoordsXsi[i] );
//
//								for ( int j = 0; j < iNumGaussPtEta; ++j )
//								{
//									intrinsicGaussPt.setIntrCoordinate( 1, vGaussCoordsEta[j] );
//									dWeights = vGaussWeigthsEta[j]*vGaussWeigthsXsi[i];
//
//									// get the modified coordinates
//									CIntrinsic	modifiedIntrCoord ( 0.0, 0.0 );
//									modifiedIntrCoord = Triangle.getIntrPtByDegenTriangle(intrinsicGaussPt);
//									
//									// mapping function values
//									rACalcBoundaryElement.getUInterpolation( vShapeFunctionsU, modifiedIntrCoord );
//
//									// jacobian
//									dModifiedJacobian = rACalcBoundaryElement.getJacobian( modifiedIntrCoord );
//									dJacobian = Triangle.getJacobian(intrinsicGaussPt);
//									dJacobian *= dModifiedJacobian;
//
//									// compute the cartesian coordinates of the gauss point
//									rACalcBoundaryElement.getCartesianCoordinates( cartesianGaussPt, modifiedIntrCoord );
//									
//									// get the normal vector
//									CdVector vNormal(0);
//									rACalcBoundaryElement.getNormalVector( vNormal, modifiedIntrCoord, 0 );
//
//									// compute fundamental solution
//									(*m_pFundSol).getStaticTKernel( rACalcNode.getNode(), cartesianGaussPt, vNormal, mT_ij );
//
//			    					deltaHiE.AddPartMatrix( (mT_ij*dJacobian*dWeights*vShapeFunctionsU(k)), 0, (k*iDofPerNode) );
//								}
//							}
//						}
//
//					}
//
//				}			
//		return coefficients;
//		
//	}
	
	/**
	 * The method responsible to evaluate the strongly singular 3D integration.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateShapeFundSol3D(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int xsiIntegrationOrder = 8;
		int etaIntegrationOrder = 8;
		int zetaIntegrationOrder = 8;

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		// check which node coincides with the collocation point
		int iSingularNode = e.whichNode(cp);
		IVector vKroneckerDelta = new IVector(iNodesPerElem);
		vKroneckerDelta.setElement(iSingularNode, 1);

		// Evaluation of the mEijk and mWijkl subcell terms.
		ArrayList<BemAuxiliarySubElement> subCellsList = e.getSubCells(cp);
		ListIterator<BemAuxiliarySubElement> subCells = subCellsList.listIterator();
		while (subCells.hasNext()) {

			BemAuxiliarySubElement cSubCell = subCells.next();

			for (int i = 0; i < xsiIntegrationOrder; i++) {

				for (int j = 0; j < etaIntegrationOrder; j++) {

					for (int z = 0; z < etaIntegrationOrder; z++) {

						double[] naturalGaussCoords = new double[3];

						naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
						double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

						naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
						double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

						naturalGaussCoords [2] = iGaussIntegrationPoints.getCoord(zetaIntegrationOrder - 1, z);				
						double zetaWeight = iGaussIntegrationPoints.getWeight(zetaIntegrationOrder - 1, z);

						// get the modified coordinates
						double[] modifiedNaturalCoords = cSubCell.getTransformedCoordinates(naturalGaussCoords);

						// mapping function values
						IVector shapeFunctionS = e.getSInterpolation(modifiedNaturalCoords);					

						// jacobian
						IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
						double dModifiedJacobian = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
						double dJacobian = cSubCell.getJacobian(naturalGaussCoords);
						double jac = dModifiedJacobian * dJacobian;
						IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

						IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());
						
						// compute fundamental solution
						IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
						for (int k = 0; k < iNodesPerElem; k++) {
							IMatrix scaledKernel = kernel.scaleMatrix((shapeFunctionS.getElement(k) - vKroneckerDelta.getElement(k)) * jac * xsiWeight * etaWeight * zetaWeight);
							coefficients.addMatrix(scaledKernel, 0, numCol * k);
						}	
					}
				}				
			}
		}

		// Evaluation of the mWijkl outer boundary terms.
		ArrayList<BemAuxiliaryOuterBoundary> outerBoundariesList = e.getOuterBoundaries(cp);
		ListIterator<BemAuxiliaryOuterBoundary> outerBoundaries = outerBoundariesList.listIterator();
		while (outerBoundaries.hasNext()) {

			BemAuxiliaryOuterBoundary cOuterBoundary = outerBoundaries.next();

			for (int i = 0; i < xsiIntegrationOrder; i++) {	

				for (int j = 0; j < etaIntegrationOrder; j++) {

					double[] naturalGaussCoords = new double[2];

					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
					double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

					naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
					double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

					int iFaceNumber = 0;
					IVector vNormal = cOuterBoundary.getNormalVector(naturalGaussCoords, iFaceNumber);
					double jac = cOuterBoundary.getJacobian(naturalGaussCoords);

					IPoint3d cartesianGaussPoint = new IPoint3d(cOuterBoundary.getCartesianCoords(naturalGaussCoords));

					IVector vDistanceVector = new IVector(3);
					double dR = cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDistanceVector);
					vDistanceVector.scale(dR);

					double dot = vDistanceVector.dot(vNormal);
					double clog = Math.log(dR);
					
					// compute fundamental solution
					IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);				
					IMatrix scaledKernel = kernel.scaleMatrix(jac * xsiWeight * etaWeight * dot * clog);
					coefficients.addMatrix(scaledKernel, 0, numCol * iSingularNode);

				}
			}
		}
		
		return coefficients;

	}

}
