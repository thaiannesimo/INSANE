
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
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.util.HashMap;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BondAnalysisModel;
import br.ufmg.dees.insane.analysisModel.Bond_1D;
import br.ufmg.dees.insane.analysisModel.Bond_2D;
import br.ufmg.dees.insane.analysisModel.Bond_3D;
import br.ufmg.dees.insane.materialMedia.material.BondMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing constitutiveModel of bond-slip problem.
 * 
 * @author Saulo Silvestre de Castro
 * @since agosto/2012
 */
public class LinkConstitutiveModel extends ConstitutiveModel {

	private static final String SLIP_PREVIOUS = "SLIP_PREVIOUS";
	private static final String SLIP_CURRENT = "SLIP_CURRENT";
	private static final String LOADING_FUNCTION = "LOAD-FUNCTION";
	
	
	/**
	 * Inits the state of the constitutiveModel owner's variables map.
	 * @param previous A map with the previous constitutive variables
	 * @param cv A map with the real constitutive variables
	 * @param am AnalysisModel
	 * @param mat A Material
	 * 
	 */
	
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		
		int nIV = am.getNumberOfInternalVariables();

		cv.put(LinkConstitutiveModel.SLIP_CURRENT, new IVector(nIV));
		cv.put(LinkConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
		cv.put(LinkConstitutiveModel.SLIP_PREVIOUS, new IVector(nIV));
		
		previous.put(LinkConstitutiveModel.SLIP_CURRENT, new IVector(nIV));
		previous.put(LinkConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
		previous.put(LinkConstitutiveModel.SLIP_PREVIOUS, new IVector(nIV));
	
	}
	
	/** 
	 * Mounts the matrix of the dual internal variable for the informed internal variable.
	 * @param e A vector representing the material point internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner. 
	 * @param previous A HashMap with constitutive variables that must be stored.
	 * @return The matrix of the dual internal variable for the informed internal variable.
	 */

	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am,
			Material mat, HashMap<Object, Object> cv,
			HashMap<Object, Object> previous) {

		cv.put(LinkConstitutiveModel.SLIP_CURRENT, e);
		BondAnalysisModel bam = (BondAnalysisModel) am;
		IMatrix cs = this.mountCs(bam, mat, cv);
		IVector stress = cs.mul(e);
		return stress;
	}

	/**
	 * Returns the label of this ConstitutiveModel.
	 * @return Returns the label.
	 */
	public String getLabel() {
		return "LinkConstitutiveModel";
	}

	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(LinkConstitutiveModel.SLIP_CURRENT, cv.get(LinkConstitutiveModel.SLIP_CURRENT));
	}

	/**
	 * Mounts the tangent constitutive matrix for the informed internal
	 * variable.
	 * 
	 * @param am  The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv  A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The tangent constitutive matrix for the informed internal variable.
	 * 
	 */
	public IMatrix mountCt(AnalysisModel am, Material mat,
			HashMap<Object, Object> cv) {		
		
		BondAnalysisModel  bam = (BondAnalysisModel) am;
		IMatrix ct = new IMatrix(bam.getNdf(), bam.getNdf());
		ct.setZero();
		BondMaterial m = (BondMaterial) mat;
		String dim = am.getLabel();
		IVector b = (IVector) cv.get(LinkConstitutiveModel.SLIP_CURRENT);

		if (dim.equals("Bond_1D")) {
			double d = b.getElement(0);
			ct.setElement(0, 0, m.getLawX().getTangentModulus(d));
		}

		if (dim.equals("Bond_2D") || dim.equals("Contact_1D")) {
			ct.setElement(0, 0, m.getLawX().getTangentModulus(b.getElement(0)));
			ct.setElement(1, 1, m.getLawY().getTangentModulus(b.getElement(1)));
		}

		if (dim.equals("Bond_3D")) {
			ct.setElement(0, 0, m.getLawX().getTangentModulus(b.getElement(0)));
			ct.setElement(1, 1, m.getLawY().getTangentModulus(b.getElement(1)));
			ct.setElement(2, 2, m.getLawY().getTangentModulus(b.getElement(2)));
		}

		return ct;
	}

	/** 
	 * Mounts the secant constitutive matrix for the informed internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The secant constitutive matrix for the informed internal variable.
	  */
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		BondAnalysisModel bam = (BondAnalysisModel) am;
		IMatrix cs = new IMatrix(bam.getNdf(), bam.getNdf());
		cs.setZero();
		BondMaterial m = (BondMaterial) mat;
		String dim = am.getLabel();

		if (dim.equals("Bond_1D")) {
			cs.setElement(0, 0, m.getLawX().getSecantModulus(0.0));
		}

		if (dim.equals("Bond_2D") || dim.equals("Contact_1D")) {
			cs.setElement(0, 0, m.getLawX().getSecantModulus(0.0));
			cs.setElement(1, 1, m.getLawY().getSecantModulus(0.0));
		}

		if (dim.equals("Bond_3D")) {
			cs.setElement(0, 0, m.getLawX().getSecantModulus(0.0));
			cs.setElement(1, 1, m.getLawY().getSecantModulus(0.0));
			cs.setElement(1, 1, m.getLawY().getSecantModulus(0.0));
		}

		return cs;
	}
	
	/** 
	 * Mounts the secant constitutive matrix for the informed internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The secant constitutive matrix for the informed internal variable.
	  */
	public IMatrix mountCs(AnalysisModel am, Material mat,
			HashMap<Object, Object> cv) {
		
		BondAnalysisModel bam = (BondAnalysisModel) am;
		IMatrix cs = new IMatrix(bam.getNdf(), bam.getNdf());
		cs.setZero();
		BondMaterial m = (BondMaterial) mat;
		String dim = am.getLabel();
		IVector b = (IVector) cv.get(LinkConstitutiveModel.SLIP_CURRENT);

		if (dim.equals("Bond_1D")) {
			cs.setElement(0, 0, m.getLawX().getSecantModulus(b.getElement(0)));
		}

		if (dim.equals("Bond_2D") || dim.equals("Contact_1D")) {
			cs.setElement(0, 0, m.getLawX().getSecantModulus(b.getElement(0)));
			cs.setElement(1, 1, m.getLawY().getSecantModulus(b.getElement(1)));
		}

		if (dim.equals("Bond_3D")) {
			cs.setElement(0, 0, m.getLawX().getSecantModulus(b.getElement(0)));
			cs.setElement(1, 1, m.getLawY().getSecantModulus(b.getElement(1)));
			cs.setElement(1, 1, m.getLawY().getSecantModulus(b.getElement(2)));
		}

		return cs;
	}
	
	/**
	 * Returns the number of previous variables of this ConstitutiveModel.
	 * @return Returns the number of previous variables.
	 */
	public int getNumberOfPreviousVariables() {
		
		return 1;
	}
	
	/**
	 * Returns the number of real variables of this ConstitutiveModel.
	 * @return Returns the number of real variables.
	 */
	public int getNumberOfVariables() {
		return 1;
	}

	
	/** 
	 * Checks if an given analysisModel is combinable with this constitutive model.
	 * @param am The analysis model to be checked.
	 * @return Returns true if the analysis model is combinable with this constitutive model.
	 */
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Bond_1D || am instanceof Bond_2D || am instanceof Bond_3D) {
			return true;
		}
		return true;
	}
	
	/** 
	 * Checks the the material of the constitutiveModel owner.
	 * @param mat The material to check
	 * @throws MaterialNotValid To prevent a invalid Material for the ConstitutiveModel
	 */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof BondMaterial)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}
	
	/** 
	 * Checks the AnalysisModel of the constitutiveModel owner.
	 * @param am The AnalysisModel to check.
	 * @throws AnalysisModelNotValid To prevent an invalid AnalysisModel for the ConstitutiveModel
	 */
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(this.isCombinable(am))) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}
	
	/**
	 * Checks the AnalysisModel and Material of the constitutiveModel owner, and throws the
	 * exception, if necessary.
	 * @param am The AnalysisModel to check.
	 * @param mat The Material to check.
	 * @throws Exception An Exception can be thrown
	 */
	public void check(AnalysisModel am, Material mat) throws Exception {
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
			// System.exit(0);
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			// System.exit(0);
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		}
	}
		
	}

