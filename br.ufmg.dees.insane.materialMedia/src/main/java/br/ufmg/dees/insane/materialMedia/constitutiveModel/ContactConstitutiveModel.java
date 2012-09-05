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
import br.ufmg.dees.insane.analysisModel.ContactAnalysisModel;
import br.ufmg.dees.insane.analysisModel.ContactPointPlane;
import br.ufmg.dees.insane.analysisModel.ContactPointPoint;
import br.ufmg.dees.insane.analysisModel.ContactPointSolid;
import br.ufmg.dees.insane.materialMedia.material.BondMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing constitutiveModel of bond-slip problem.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since August 2012,last modified July 2012
 */

public class ContactConstitutiveModel extends ConstitutiveModel {

	private static final String SLIP_PREVIOUS = "SLIP_PREVIOUS";
	private static final String SLIP_CURRENT = "SLIP_CURRENT";
	private static final String LOADING_FUNCTION = "LOAD-FUNCTION";

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

		int nIV = am.getNumberOfInternalVariables();

		cv.put(ContactConstitutiveModel.SLIP_CURRENT, new IVector(nIV));
		cv.put(ContactConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
		cv.put(ContactConstitutiveModel.SLIP_PREVIOUS, new IVector(nIV));
		previous.put(ContactConstitutiveModel.SLIP_CURRENT, new IVector(nIV));
		previous.put(ContactConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
		previous.put(ContactConstitutiveModel.SLIP_PREVIOUS, new IVector(nIV));

	}

	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

		cv.put(ContactConstitutiveModel.SLIP_CURRENT, e);
		ContactAnalysisModel bam = (ContactAnalysisModel) am;
		IMatrix cs = this.mountCs(bam, mat, cv);
		IVector stress = cs.mul(e);
		return stress;
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return "ContactConstitutiveModel";
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(ContactConstitutiveModel.SLIP_CURRENT, cv.get(ContactConstitutiveModel.SLIP_CURRENT));
	}

	/** {@inheritDoc} */
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

		ContactAnalysisModel bam = (ContactAnalysisModel) am;
		IMatrix ct = new IMatrix(bam.getNumberOfInternalVariables(), bam.getNumberOfInternalVariables());
		ct.setZero();
		BondMaterial m = (BondMaterial) mat;

		IVector b = (IVector) cv.get(ContactConstitutiveModel.SLIP_CURRENT);
		for (int i = 0; i < b.getSize(); i++) {
			ct.setElement(i, i, m.getTangentModulus(b).getElement(i));
		}

		return ct;
	}

	/** {@inheritDoc} */
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

		ContactAnalysisModel bam = (ContactAnalysisModel) am;
		IMatrix cs = new IMatrix(bam.getNumberOfInternalVariables(), bam.getNumberOfInternalVariables());
		cs.setZero();
		BondMaterial m = (BondMaterial) mat;
		IVector b = new IVector(bam.getNumberOfInternalVariables());

		for (int i = 0; i < b.getSize(); i++) {
			cs.setElement(i, i, m.getTangentModulus(b).getElement(i));
		}
		return cs;

	}

	/** {@inheritDoc} */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

		ContactAnalysisModel bam = (ContactAnalysisModel) am;
		IMatrix cs = new IMatrix(bam.getNumberOfInternalVariables(), bam.getNumberOfInternalVariables());
		cs.setZero();
		BondMaterial m = (BondMaterial) mat;

		IVector b = (IVector) cv.get(ContactConstitutiveModel.SLIP_CURRENT);
		for (int i = 0; i < b.getSize(); i++) {
			cs.setElement(i, i, m.getSecantModulus(b).getElement(i));
		}
		return cs;
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {

		return 1;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 1;
	}

	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof ContactPointPoint || am instanceof ContactPointPlane || am instanceof ContactPointSolid) {
			return true;
		}
		return true;
	}

	/** {@inheritDoc} */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof BondMaterial)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(this.isCombinable(am))) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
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
