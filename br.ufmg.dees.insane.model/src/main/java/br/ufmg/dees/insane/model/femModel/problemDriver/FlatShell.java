/**
 * 
 */
package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author roque
 *
 */
public class FlatShell extends Parametric {

	private static final long serialVersionUID = 1L;
	private static final double fictitiousDrilling = 1000.0;
	
	/** {@inheritDoc} */
//	@Override
//	public IMatrix getC(Element e) throws Exception {
//		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
//		int nNodes = e.getIncidence().size();
//		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom-nNodes, numberOfDegreesOfFreedom-nNodes);
//		finalStiffnessMatrix.setZero();
//		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
//		AnalysisModel analysisModel = e.getAnalysisModel();
//		Shape shape = e.getShape();    
//		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
//		while (gns.hasNext()) {
//			Degeneration degeneration = gns.next();
//			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
//			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//			IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
//			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
//			IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
//			stiffnessMatrix.setZero();
//			IMatrix matrixC = degeneration.mountC();
//			IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
//			k1.mulTransposeLeft(matrixB, matrixC);
//			stiffnessMatrix.mul(k1, matrixB);
//			double weight = degeneration.getRepresentation().getWeight();
//			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
//			double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties()); 
//			double coeff = e.getElmCoefficient() * integrationFactor;
//			stiffnessMatrix.setScale(weight * jac * coeff);
//			finalStiffnessMatrix.add(stiffnessMatrix);
//		}
//		//Ads nodal fictitious drilling stiffness into the local stiffness matrix
//		double maxK = 0.0;
//		for (int i = 0; i < finalStiffnessMatrix.getNumRow(); i++) {
//			if(finalStiffnessMatrix.getElement(i, i) > maxK) maxK = finalStiffnessMatrix.getElement(i, i);
//		}
//		System.out.println("Max ="+maxK);
//		IMatrix globalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
//		globalStiffnessMatrix.setIdentity();
//		globalStiffnessMatrix.scale(maxK/fictitiousDrilling);
//		
//		for (int i = 0; i < nNodes; i++) {
//			for (int j = 0; j < nNodes; j++) {
//				finalStiffnessMatrix.copySubMatrix(5*i, 5*j, 5, 5, 6*i, 6*j, globalStiffnessMatrix);
//			}
//		}
//		
//		IMatrix matrixT = this.getTransformationMatrix(cartesianNodalCoordsMatrix);
//		globalStiffnessMatrix.mul(matrixT);
//		matrixT.transpose();
//		matrixT.mul(globalStiffnessMatrix);
//	
//		return (globalStiffnessMatrix);
//	}
	
	
	@Override
	public IMatrix getC(Element e) throws Exception {
		IMatrix k1 = super.getC(e);
		IMatrix k2 = this.getL(e.getCartesianNodalCoordsMatrix());
		k2.scale(this.getMax(k1)/1000);
		
		k1.add(k2);
		return k1;
	}
	
	
	private double getMax(IMatrix k){
		double maxK = 0.0;
		for (int i = 0; i < k.getNumRow(); i++) {
			if(k.getElement(i, i) > maxK) maxK = k.getElement(i, i);
		}
		return maxK;
	}
	
	private IMatrix getL(IMatrix cN){
		int i = 0;
		int j = 1;
		int m = cN.getNumRow() - 1;
		double xi = cN.getElement(i, 0);
		double yi = cN.getElement(i, 1);
		double zi = cN.getElement(i, 2);
		double xj = cN.getElement(j, 0);
		double yj = cN.getElement(j, 1);
		double zj = cN.getElement(j, 2);
		double xm = cN.getElement(m, 0);
		double ym = cN.getElement(m, 1);
		double zm = cN.getElement(m, 2);

		//Calculo dos cossenos de x local
		double xij = xj - xi;
		double yij = yj - yi;
		double zij = zj - zi;
		double lij = Math.sqrt(xij * xij + yij * yij + zij * zij);
		double lxx = xij / lij;
		double lxy = yij / lij;
		double lxz = zij / lij;

		//calculo dos cossenos de z local
		double xim = xm - xi;
		double yim = ym - yi;
		double zim = zm - zi;
		double lzx = yij * zim - zij * yim;
		double lzy = yim * zij - zim * xij;
		double lzz = xij * yim - yij * xim;
		double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
		lzx /= dz;
		lzy /= dz;
		lzz /= dz;

		//calculo dos cossenos de y local
		double lyx = lzy * lxz - lxy * lzz;
		double lyy = lxx * lzz - lzx * lxz;
		double lyz = lzx * lxy - lzy * lxx;

		IMatrix l = new IMatrix(6, 6);
		l.setZero();
		l.setElement(3, 3, lzx*lzx);
		l.setElement(3, 4, lzx*lzy);
		l.setElement(3, 5, lzx*lzz);
		l.setElement(4, 3, lzy*lzx);
		l.setElement(4, 4, lzy*lzy);
		l.setElement(4, 5, lzy*lzz);
		l.setElement(5, 3, lzz*lzx);
		l.setElement(5, 4, lzz*lzy);
		l.setElement(5, 5, lzz*lzz);
		
		double ficStiff = 1.0;
		l.scale(ficStiff);
		
		int nNos = cN.getNumRow();
		IMatrix transf = new IMatrix(nNos * 6, nNos * 6);
		transf.setZero();
		//Inserting the l matrix at the node positions
		for (int k = 0; k < nNos; k++) {
			for (int  n= 0; n < nNos; n++) {
				l.copySubMatrix(0, 0, 6, 6, 6 * n, 6 * k, transf);
			}
		}
		return (transf);
	}
}
