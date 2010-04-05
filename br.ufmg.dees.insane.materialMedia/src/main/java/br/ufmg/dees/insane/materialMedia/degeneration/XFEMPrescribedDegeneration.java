/**
 * 
 */
package br.ufmg.dees.insane.materialMedia.degeneration;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * @author Kelson Wolff
 *
 */
public class XFEMPrescribedDegeneration extends PrescribedDegeneration {
	
	private static final long serialVersionUID = 1L;
	
	/**
	 * The position of this Degeneration with regard to crack segment. 
	 * If position = 1 this Degeneration is ABOVE crack.
	 * If position = -1 this Degeneration is BELOW crack.
	 * If position = 0 this Degeneration is ON crack.
	 */
	private int position;
	private boolean isPickedForCrackDirectionComputation;

	/**
	 * 
	 */
	public XFEMPrescribedDegeneration() {
		// TODO Auto-generated constructor stub
		this.position = 2;
		this.isPickedForCrackDirectionComputation = false;
	}

	/**
	 * Gets the position of this Degeneration with regard to crack segment. 
	 * If position = 1 this Degeneration is ABOVE crack.
	 * If position = -1 this Degeneration is BELOW crack.
	 * If position = 0 this Degeneration is ON crack.
	 * @return the position
	 */
	public int getPosition() {
		return position;
	}

	/**
	 * Sets the position of this Degeneration with regard to crack segment. 
	 * If position = 1 this Degeneration is ABOVE crack.
	 * If position = -1 this Degeneration is BELOW crack.
	 * If position = 0 this Degeneration is ON crack.
	 * @param position the position to set
	 */
	public void setPosition(int position) {
		this.position = position;
	}
	
	public boolean isPickedForCrackDirectionComputation() {
		return isPickedForCrackDirectionComputation;
	}

	public void setPickedForCrackDirectionComputation(
			boolean isPickedForCrackDirectionComputation) {
		this.isPickedForCrackDirectionComputation = isPickedForCrackDirectionComputation;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration#clone()
	 */
	@Override
	public Object clone() throws CloneNotSupportedException {
		// TODO Auto-generated method stub
		XFEMPrescribedDegeneration pdg = new XFEMPrescribedDegeneration();
        pdg.setLabel(this.getLabel());
        pdg.setOriginalLabel(this.getOriginalLabel());
        pdg.setRepresentation(this.getRepresentation());
        pdg.setMaterialPoints(this.getMaterialPoints());
        pdg.setArea(this.getArea());
        pdg.setFormFactorY(this.getFormFactorY());
        pdg.setFormFactorZ(this.getFormFactorZ());
        pdg.setHeight(this.getHeight());
        pdg.setIx(this.getIx());
        pdg.setIy(this.getIy());
        pdg.setIz(this.getIz());
        pdg.setMaterial(this.getMaterial());
        pdg.setThickness(this.getThickness());
        pdg.setPosition(this.getPosition());
    	return pdg;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration#mountC()
	 */
	@Override
	public IMatrix mountC() throws Exception {
		// TODO Auto-generated method stub
		Representation repr = this.getRepresentation();
		AnalysisModel am = repr.getAnalysisModel();
		return am.modifyDualInternalVariablesOperator(repr.getCm().mountC(am, this.getMaterial(), repr.getConstitutiveVariables()),this.getGeometricProperties());
	}

}
