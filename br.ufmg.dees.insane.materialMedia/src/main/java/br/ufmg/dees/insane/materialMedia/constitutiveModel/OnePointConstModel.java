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

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.BilinearPlasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.ConcreteCarreira;
import br.ufmg.dees.insane.materialMedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialMedia.material.ConcreteEC2;
import br.ufmg.dees.insane.materialMedia.material.ConcreteIzzudin2002;
import br.ufmg.dees.insane.materialMedia.material.ConcreteNB1;
import br.ufmg.dees.insane.materialMedia.material.ConcreteSun1993;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticOrthotropic;
import br.ufmg.dees.insane.materialMedia.material.LinearPlasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class representing OnePointConstModel.
 * @author Marcos Fonseca
 * @since 22/05/2005
 */
public class OnePointConstModel implements ConstitutiveModel, Serializable {

	private static final long serialVersionUID = 1L;

	/** The strain of this owner used in physically nonlinear analysis.*/
	public static final String STRAINS = "STRAINS";

	/** The coords of this owner used in geometrically nonlinear analysis.*/
	public static final String COORDS = "COORDS";

	/**
	 * Constructs this Constitutive Model.
	 */
	public OnePointConstModel() {
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "OnePointConstModel";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		IMatrix pointCoords = new IMatrix(3, 1);
		pointCoords.setElement(0, 0, ((IPoint3d) cv.get(OnePointConstModel.COORDS)).getX());
		pointCoords.setElement(1, 0, ((IPoint3d) cv.get(OnePointConstModel.COORDS)).getY());
		pointCoords.setElement(2, 0, ((IPoint3d) cv.get(OnePointConstModel.COORDS)).getZ());
		IMatrix matProps = mat.getPt(am.toTensor((IVector) cv.get(OnePointConstModel.STRAINS)));
		IMatrix l = am.getInternalVariableOperator(null, null, null, pointCoords);
		IMatrix ct = new IMatrix(l.getNumCol(), l.getNumCol());
		IMatrix aux = new IMatrix(l.getNumCol(), l.getNumRow());
		aux.mulTransposeLeft(l, am.getDualInternalVariableOperator(matProps));
		ct.mul(aux, l);
		am.modifyInternalVariableOperator(ct, matProps);
		return ct;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix pointCoords = new IMatrix(3, 1);
		pointCoords.setElement(0, 0, ((IPoint3d) cv.get(OnePointConstModel.COORDS)).getX());
		pointCoords.setElement(1, 0, ((IPoint3d) cv.get(OnePointConstModel.COORDS)).getY());
		pointCoords.setElement(2, 0, ((IPoint3d) cv.get(OnePointConstModel.COORDS)).getZ());
		IMatrix matProps = mat.getPs(am.toTensor((IVector) cv.get(OnePointConstModel.STRAINS)));
		IMatrix l = am.getInternalVariableOperator(null, null, null, pointCoords);
		IMatrix cs = new IMatrix(l.getNumCol(), l.getNumCol());
		IMatrix aux = new IMatrix(l.getNumCol(), l.getNumRow());
		aux.mulTransposeLeft(l, am.getDualInternalVariableOperator(matProps));
		cs.mul(aux, l);
		am.modifyInternalVariableOperator(cs, matProps);
		return cs;
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) throws Exception {
		this.check(am, mat);
		IMatrix aux = am.getDualInternalVariableOperator(mat.getPs(am.toTensor(e)));
		return aux.mul(e);
	}

	/** {@inheritDoc} */
	@Override
	public void check(AnalysisModel am)throws AnalysisModelNotValid {
	}
	
	/** {@inheritDoc} */
	@Override
	public void check(ContinuousPointModel am)throws ContinuousPointModelNotValid {
		if (!(am instanceof ContinuousPointModel)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void check(Material mat)throws MaterialNotValid {
		if (!(mat instanceof LinearElasticIsotropic
				|| mat instanceof LinearElasticOrthotropic
				|| mat instanceof LinearPlasticIsotropic
				|| mat instanceof BilinearPlasticIsotropic
				|| mat instanceof VonMises
				|| mat instanceof ConcreteIzzudin2002
				|| mat instanceof ConcreteSun1993
				|| mat instanceof ConcreteCarreira
				|| mat instanceof ConcreteEC2
				|| mat instanceof ConcreteNB1
				|| mat instanceof ConcreteCohesiveCrack)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}

	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix pointCoords = new IMatrix(3, 1);
		pointCoords.setElement(0, 0, ((IPoint3d) cv.get(OnePointConstModel.COORDS)).getX());
		pointCoords.setElement(1, 0, ((IPoint3d) cv.get(OnePointConstModel.COORDS)).getY());
		pointCoords.setElement(2, 0, ((IPoint3d) cv.get(OnePointConstModel.COORDS)).getZ());
		IMatrix matProps = mat.getPs(am.toTensor((IVector) cv.get(OnePointConstModel.STRAINS)));
		IMatrix l = am.getInternalVariableOperator(null, null, null, pointCoords);
		IMatrix c = new IMatrix(l.getNumCol(), l.getNumCol());
		IMatrix aux = new IMatrix(l.getNumCol(), l.getNumRow());
		aux.mulTransposeLeft(l, am.getDualInternalVariableOperator(matProps));
		c.mul(aux, l);
		am.modifyInternalVariableOperator(c, matProps);
		return c;
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(OnePointConstModel.STRAINS, cv.get(OnePointConstModel.STRAINS));
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(OnePointConstModel.STRAINS, new IVector(am.getNumberOfInternalVariables()));
		cv.put(OnePointConstModel.STRAINS, new IVector(am.getNumberOfInternalVariables()));
		cv.put(OnePointConstModel.COORDS, new IPoint3d());
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
		previous.put(OnePointConstModel.STRAINS, new IVector(am.getNumberOfInternalVariables()));
		cv.put(OnePointConstModel.STRAINS, new IVector(am.getNumberOfInternalVariables()));
		cv.put(OnePointConstModel.COORDS, new IPoint3d());
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return 2;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 1;
	}

	/**
	 * @param am am
	 * @param mat mat
	 * @throws Exception Exception
	 */
	private void check(ContinuousPointModel am, Material mat) throws Exception {
		try {
			this.check(am);
			this.check(mat);
		} catch (ContinuousPointModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error ContinuousPointModelNotValid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error MaterialNotValidd: " + e.getLocalizedMessage());
		}
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
		// TODO Auto-generated method stub
		return null;
	}
}
