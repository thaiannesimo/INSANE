/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmLemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class represents the constitutive model of a compressible 
 * Neo-Hookean material, expressed by the strain energy 
 * <p>
 * \psi = 1/2 \mu (Ic^\ast - 3) + 1/2 \kappa (J - 1)^2
 * <p>
 * where:
 * <ul>
 * <li>\mu is the shear modulus</li>
 * <li>\kappa is the bulk modulus</li>
 * <li>J is the determinant of the gradient of deformation F</li>
 * <li>Ic^\ast is the first invariant of the volume preserving right Cauchy-Green tensor 
 * (Ic^\ast = J^(-2/3) Ic)</li>
 * </ul> 
 * 
 * @author Lapo Gori
 * @since october 2020
 *
 */
public class CompressiblePlaneStrainNeoHookeanConstitutiveModel extends ConstitutiveModel {

	public CompressiblePlaneStrainNeoHookeanConstitutiveModel() {}

	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}

	/**
	 * It mounts the plane strain tangent constitutive operator expressed 
	 * by the following matrix:
	 * <p>
	 * <table>
	 * <tr>
	 * <td>2 dS11/dC11</td>
	 * <td>2 dS11/dC22</td>
	 * <td>4 dS11/dC12</td>
	 * </tr>
	 * <tr>
	 * <td>2 dS22/dC11</td>
	 * <td>2 dS22/dC22</td>
	 * <td>4 dS22/dC12</td>
	 * </tr>
	 * <tr>
	 * <td>2 dS12/dC11</td>
	 * <td>2 dS12/dC22</td>
	 * <td>4 dS12/dC12</td>
	 * </tr>
	 * </table> 
	 * <p>
	 * It is the matrix that relates the stress increments of the 
	 * second Piola-Kirchhoff tensor (\DeltaS11 \DeltaS22 \DeltaS12) with 
	 * the strain increments of the Green-Lagrange tensor 
	 * (\DeltaE11 \DeltaE22 2*\DeltaE12).
	 */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		//Getting the shear modulus and bulk modulus
		IMatrix materialParameters = mat.getPt();
		double shearModulus = materialParameters.getElement(0, 0);
		double bulkModulus = materialParameters.getElement(1, 0);

		//Getting the internal variables vector (i.e. the components of the right Cauchy-Green tensor)
		IVector internalVariables = (IVector) cv.get(Degeneration.IVAR);
		double c11 = 2.0 * internalVariables.getElement(0) + 1.0;
		double c22 = 2.0 * internalVariables.getElement(1) + 1.0;
		double c12 = internalVariables.getElement(2);

		//The first and third invariants of the right Cauchy-Green tensor
		double I1 = 1.0 + c11 + c22;
		double I3 = c11 * c22 - c12 * c12;

		//Getting the J (i.e. the square root of the determinant of the right C-G tensor)
		double j = Math.pow(I3, 0.5);

		//Evaluating the three auxiliary elastic parameters
		double a1 = - shearModulus * Math.pow(j, -2.0/3.0) / 3.0;
		double a2 = shearModulus * I1 * Math.pow(j, -2.0/3.0) / 9.0 
				+ 0.5 * bulkModulus * j * (j - 1.0) 
				+ 0.5 * bulkModulus * j * j;
		double a3 = - 0.5 * bulkModulus * j * (j - 1.0) 
				+ shearModulus * I1 * Math.pow(j, -2.0/3.0) / 6.0;

		//Getting the inverse of the right Cauchy-Green tensor
//		double[] cauchyGreenVector = {c11, c22, c12};
//		IMatrix inverseRightCauchyGreen = this.getInverseRightCauchyGreen(new IVector(cauchyGreenVector));
		IMatrix inverseRightCauchyGreen = this.getInverseRightCauchyGreen(internalVariables);

		//Mounting the tangent constitutive operator
		IMatrix tangentC = new IMatrix(3, 3);

		// 2* dS11/dC11
		tangentC.setElement(0, 0, 2.0 * this.getdSdC(0, 0, 0, 0, a1, a2, a3, inverseRightCauchyGreen));
		// 2* dS11/dC22
		tangentC.setElement(0, 1, 2.0 * this.getdSdC(0, 0, 1, 1, a1, a2, a3, inverseRightCauchyGreen));
		// 2* dS11/dC12
		tangentC.setElement(0, 2, 2.0 * this.getdSdC(0, 0, 0, 1, a1, a2, a3, inverseRightCauchyGreen));

		// 2* dS22/dC11
//		tangentC.setElement(1, 0, tangentC.getElement(0, 1));
		tangentC.setElement(1, 0, 2.0 * this.getdSdC(1, 1, 0, 0, a1, a2, a3, inverseRightCauchyGreen));
		// 2* dS22/dC22
		tangentC.setElement(1, 1, 2.0 * this.getdSdC(1, 1, 1, 1, a1, a2, a3, inverseRightCauchyGreen));
		// 2* dS22/dC12
		tangentC.setElement(1, 2, 2.0 * this.getdSdC(1, 1, 0, 1, a1, a2, a3, inverseRightCauchyGreen));

		// 2* dS12/dC11
//		tangentC.setElement(2, 0, tangentC.getElement(0, 2));
		tangentC.setElement(2, 0, 2.0 * this.getdSdC(0, 1, 0, 0, a1, a2, a3, inverseRightCauchyGreen));
		// 2* dS12/dC22
//		tangentC.setElement(2, 1, tangentC.getElement(1, 2));
		tangentC.setElement(2, 1, 2.0 * this.getdSdC(0, 1, 1, 1, a1, a2, a3, inverseRightCauchyGreen));
		// 2* dS12/dC12
		tangentC.setElement(2, 2, 2.0 * this.getdSdC(0, 1, 0, 1, a1, a2, a3, inverseRightCauchyGreen));

		return tangentC;
	}

	/**
	 * Returns the derivative of the second Piola-Kirchhoff tensor with 
	 * respect to the right Cauchy-Green tensor, identified by the 
	 * informed indexes:
	 * 
	 * dSab / dCcd
	 * 
	 * @param a
	 * @param b
	 * @param c
	 * @param d
	 * @param a1
	 * @param a2
	 * @param a3
	 * @param inverseRightCG
	 * @return a double value representing the derivative dSab / dCcd
	 */
	private double getdSdC(int a, int b, int c, int d, double a1, double a2, double a3, 
			IMatrix inverseRightCG) {
		double deltaAB = 1.0;
		if (a != b) {
			deltaAB = 0.0;
		}
		double deltaCD = 1.0;
		if (c != d) {
			deltaCD = 0.0;
		}

		double derivative = a1 * (deltaAB * inverseRightCG.getElement(c, d) 
				+ inverseRightCG.getElement(a, b) * deltaCD) 
				+ a2 * inverseRightCG.getElement(a, b) * inverseRightCG.getElement(c, d)
				+ a3 * (inverseRightCG.getElement(a, c) * inverseRightCG.getElement(b, d)
						+ inverseRightCG.getElement(a, d) * inverseRightCG.getElement(b, c));

		return derivative;
	}

	/**
	 * Returns the inverse of the right Cauchy-Green tensor for a plane 
	 * strain problem, represented by a 2 x 2 matrix. 
	 * @param internalVariables an instance of the class {@link IVector} containing the elements of the Green-Lagrange
	 * strain tensor (E11, E22, 2*E12)
	 * @return
	 */
	private IMatrix getInverseRightCauchyGreen(IVector internalVariables) {
		//The components of the right Cauchy-Green tensor, in plane strain
		double c11 = 2.0 * internalVariables.getElement(0) + 1.0;
		double c22 = 2.0 * internalVariables.getElement(1) + 1.0;
		double c12 = internalVariables.getElement(2);

		//The third invariant
		double I3 = c11 * c22 - c12 * c12;

		//The inverse of the right Cauchy-Green tensor, represented as a 2x2 matrix
		IMatrix inverseCG = new IMatrix(2, 2);
		inverseCG.setElement(0, 0, c22 / I3);
		inverseCG.setElement(0, 1, -c12 / I3);
		inverseCG.setElement(1, 0, -c12 / I3);
		inverseCG.setElement(1, 1, c11 / I3);

		return inverseCG;
	}

	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}

	@Override
	public IVector mountDualInternalVariableVector(IVector internalVariables, AnalysisModel am, Material mat,
			HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

		/*
		 * Updating the internal variables value in the current variables map, with the 
		 * vector internalVariables, which contains the components of the 
		 * Green-Lagrange strain tensor (E11, E22, 2*E12)
		 */
		cv.put(Degeneration.IVAR, internalVariables);

		//Getting the shear modulus and bulk modulus
		IMatrix materialParameters = mat.getPt();
		double shearModulus = materialParameters.getElement(0, 0);
		double bulkModulus = materialParameters.getElement(1, 0);

		//The plane strain internal variables (the components of the right Cauchy-Green tensor)
		double c11 = 2.0 * internalVariables.getElement(0) + 1.0;
		double c22 = 2.0 * internalVariables.getElement(1) + 1.0;
		double c12 = internalVariables.getElement(2);

		//The first and third invariants of the right Cauchy-Green tensor
		double I1 = 1.0 + c11 + c22;
		double I3 = c11 * c22 - c12 * c12;

		//Getting the J (i.e. the square root of the determinant of the right C-G tensor)
		double j = Math.pow(I3, 0.5);

		//The components of the second Piola-Kirchhoff tensor
		IVector secondPK = new IVector(3);
		secondPK.setElement(0, shearModulus * Math.pow(j, -2.0 / 3.0) * (1.0 - I1 * c22 / 3.0 / I3) 
				+ bulkModulus * j * (j - 1.0) * c22 / I3);//S11
		secondPK.setElement(1, shearModulus * Math.pow(j, -2.0 / 3.0) * (1.0 - I1 * c11 / 3.0 / I3) 
				+ bulkModulus * j * (j - 1.0) * c11 / I3);//S22
		secondPK.setElement(2, shearModulus * Math.pow(j, -2.0 / 3.0) * I1 * c12 / 3.0 / I3 
				- bulkModulus * j * (j - 1.0) * c12 / I3);//S12		

		return secondPK;
	}

	@Override
	public String getLabel() {
		return "CompressiblePlaneStrainNeoHookeanConstitutiveModel";
	}

	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(Degeneration.IVAR, cv.get(Degeneration.IVAR));
	}

	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
	}

	@Override
	public int getNumberOfVariables() {
		return 0;
	}

	@Override
	public int getNumberOfPreviousVariables() {
		return 0;
	}

	@Override
	public void check(Material mat) throws MaterialNotValid {
		// TODO Auto-generated method stub
	}

	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(this.isCombinable(am))) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	@Override
	public boolean isCombinable(AnalysisModel analysisModel) {
		if (analysisModel instanceof PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain) {
			return true;
		}
		return false;
	}

}
