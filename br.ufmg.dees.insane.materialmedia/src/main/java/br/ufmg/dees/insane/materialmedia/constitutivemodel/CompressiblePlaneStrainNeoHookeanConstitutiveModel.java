/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneMeshFreeTotalLagrangianGreenLagrangeStrain;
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
		// TODO Auto-generated method stub
		return super.mountC(am, mat, cv);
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
				
		
		// TODO Auto-generated method stub
		return super.mountCt(am, mat, cv);
	}

	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return super.mountCs(am, mat, cv);
	}

	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat,
			HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		// TODO Auto-generated method stub
		return super.mountDualInternalVariableVector(e, am, mat, cv, previous);
	}

	@Override
	public String getLabel() {
		return "CompressiblePlaneStrainNeoHookeanConstitutiveModel";
	}

	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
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
		if (analysisModel instanceof PlaneMeshFreeTotalLagrangianGreenLagrangeStrain) {
			return true;
		}
		return false;
	}

}
