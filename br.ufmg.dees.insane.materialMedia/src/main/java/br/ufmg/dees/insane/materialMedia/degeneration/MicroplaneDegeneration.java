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
package br.ufmg.dees.insane.materialMedia.degeneration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometricProperties.PrescribedGeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author Jamile Fuina, Roque Pitangueira
 *
 */
public class MicroplaneDegeneration extends Degeneration {

	private static final long serialVersionUID = 1L;

	/** The generalized strain of the MicroplaneDegeneration.*/
	public static final String GENERALIZED_STRAINS = "GENERALIZED_STRAINS";

	/** The maximum number of microplanes.*/
	private int numMaxMicroplanes;

	/** The radius of the sphere of microplanes.*/
	private double radius;

	/** The thickness of this degeneration.*/
	private double thickness;
	
	/** The material of this Degeneration.*/
	private Material material;

	/** The constitutive model of this Degeneration.*/
	private MicroplaneConstModel microplaneCM;

	/** The analysis model of this Degeneration.*/
	private MicroplanePointModel microplanePM;

	
	/** 
	 * The constructor.
	 */
	public MicroplaneDegeneration() {
		microplaneCM = new MicroplaneConstModel();
		microplanePM = new MicroplanePointModel();
	}

	/**
	 * @return the constitutive model of this Degeneration.
	 */
	public MicroplaneConstModel getMicroplaneCM() {
		return microplaneCM;
	}

	/**
	 * @param microplaneCM the constitutive model to set
	 */
	public void setMicroplaneCM(MicroplaneConstModel microplaneCM) {
		this.microplaneCM = microplaneCM;
	}

	/**
	 * @return the analysis model of this Degeneration.
	 */
	public MicroplanePointModel getMicroplanePM() {
		return microplanePM;
	}

	/**
	 * @param microplanePM the analysis model to set
	 */
	public void setMicroplanePM(MicroplanePointModel microplanePM) {
		this.microplanePM = microplanePM;
	}

	/** 
	 * Returns the maximum number of microplanes of the Degeneration.
	 * @return The maximum number of microplanes of the Degeneration.
	 */
	public int getNumMaxMicroplanes() {
		return (numMaxMicroplanes);
	}

	/** 
	 * Sets the maximum number of microplanes of the Degeneration.
	 * @param a The maximum number of microplanes of the Degeneration.
	 */
	public void setNumMaxMicroplanes(int a) {
		numMaxMicroplanes = a;
	}
	
	/** 
	 * Returns the sphere radius of microplanes of the Degeneration.
	 * @return The sphere radius of microplanes of the Degeneration.
	 */
	public double getRadius() {
		return (radius);
	}

	/** 
	 * Sets the sphere radius of microplanes of the Degeneration.
	 * @param a The sphere radius of microplanes of the Degeneration.
	 */
	public void setRadius(double a) {
		radius = a;
	}
	
	/** 
	 * Returns the thickness of this Degeneration.
	 * @return The thickness of this Degeneration.
	 */
	public double getThickness() {
		return (thickness);
	}

	/** 
	 * Sets the thickness of this Degeneration.
	 * @param a The thickness of this Degeneration.
	 */
	public void setThickness(double a) {
		thickness = a;
	}

	/** {@inheritDoc} */ 
	@Override
	public Material getMaterial() {
		return material;
	}

	/**
	 * @param material the material to set
	 */
	public void setMaterial(Material material) {
		this.material = material;
	}

	/** {@inheritDoc} */ 
	@Override
	public int getNumberOfPoints() {
		return this.numMaxMicroplanes;
	}

	/** {@inheritDoc} */ 
	@Override
	public void init() {
		this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(1));
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegeneration.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.init();
		}
	}

	/** {@inheritDoc} */ 
	@Override
	public void update() {
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.update();
		}
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix internalVariableOperatorModifier(IMatrix b) {
		return this.getRepresentation().getAnalysisModel().modifyInternalVariablesOperator(b, this.getMaterial().getPt());
	}

	/** {@inheritDoc} */ 
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegeneration.GENERALIZED_STRAINS, v);
		IVector aux1 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux2 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux3 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector shearStress = new IVector(3);
		IVector stressMicroplane = new IVector(5);
		double factor = 6.0 / this.radius;
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			IVector normal = mpt.getNormal();
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS));
			stressMicroplane = mpt.getCm().mountDualInternalVariableVector(v, mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
			IVector vol = ((MicroplanePointModel) mpt.getContinuousPointModel()).getVolInternalVariableOperator();
			IVector d = ((MicroplanePointModel) mpt.getContinuousPointModel()).getDevInternalVariableOperator(normal);			
			aux1.scale(stressMicroplane.getElement(0), this.getRepresentation().getAnalysisModel().reducedVector(vol));
			aux2.scale(stressMicroplane.getElement(1), this.getRepresentation().getAnalysisModel().reducedVector(d));
			aux3.add(aux1, aux2);
			shearStress.setElement(0, stressMicroplane.getElement(2));
			shearStress.setElement(1, stressMicroplane.getElement(3));
			shearStress.setElement(2, stressMicroplane.getElement(4));
			aux3.add(this.getRepresentation().getAnalysisModel().reducedVector(((MicroplanePointModel) mpt.getContinuousPointModel()).getTSimMulStress(shearStress, normal)));
			aux3.scale(mpt.getWgt());
			stress.add(aux3);
		}
		stress.scale(factor);
		return stress;
	}

	/** {@inheritDoc} */ 
	@Override
	public IVector getMPInternalVariables(String mplabel, IVector dgintvar) {
		IVector mpintvar = new IVector(5);
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
		IVector normal = mp.getNormal();
		IVector v = ((MicroplanePointModel) mp.getContinuousPointModel()).getVolInternalVariableOperator();
		IVector aux = this.getRepresentation().getAnalysisModel().reducedVector(v);
		double defVol = aux.dot(dgintvar);
		mpintvar.setElement(0, defVol);
		IVector d = ((MicroplanePointModel) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
		IVector aux2 = this.getRepresentation().getAnalysisModel().reducedVector(d);
		double defDev = aux2.dot(dgintvar);
		mpintvar.setElement(1, defDev);
		IMatrix def = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(dgintvar, this.getMaterial().getPs());
		double dn  = def.getElement(0, 0) * normal.getElement(0) * normal.getElement(0)  +   def.getElement(0, 1) * normal.getElement(0) * normal.getElement(1) + def.getElement(0, 2) * normal.getElement(0) * normal.getElement(2)
		+ def.getElement(1, 0) * normal.getElement(1) * normal.getElement(0) + def.getElement(1, 1) * normal.getElement(1) * normal.getElement(1)  +   def.getElement(1, 2) * normal.getElement(1) * normal.getElement(2)
		+ def.getElement(2, 0) * normal.getElement(2) * normal.getElement(0) + def.getElement(2, 1) * normal.getElement(2) * normal.getElement(1) + def.getElement(2, 2) * normal.getElement(2) * normal.getElement(2);
		IVector defTan = ((MicroplanePointModel) mp.getContinuousPointModel()).getTanInternalVariable(def, normal, dn);
		mpintvar.setElement(2, defTan.getElement(0));
		mpintvar.setElement(3, defTan.getElement(1));
		mpintvar.setElement(4, defTan.getElement(2));
		mp.setConstitutiveVariables(MicroplaneConstModel.STRAINS, mpintvar);
		return mpintvar;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix mountC() throws Exception {
		IMatrix c = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		c.setZero();
		double factor = 6.0 / this.radius;
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			IVector normal = mpt.getNormal();
			mpt.setConstitutiveVariables(MicroplaneConstModel.NORMAL, normal);
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS));
			IMatrix aux = mpt.getCm().mountC(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			IMatrix aux1 = this.getRepresentation().getAnalysisModel().reducedTensor(aux);
			aux1.setScale(mpt.getWgt());
			c.add(aux1);
		}
		c.scale(factor);
		return c;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix mountCt() throws Exception {
		IMatrix ct = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		ct.setZero();
		double factor = 6.0 / this.radius;
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			IVector normal = mpt.getNormal();
			mpt.setConstitutiveVariables(MicroplaneConstModel.NORMAL, normal);
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS));
			IMatrix aux = mpt.getCm().mountCt(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
			IMatrix aux1 = this.getRepresentation().getAnalysisModel().reducedTensor(aux);
			aux1.setScale(mpt.getWgt());
			ct.add(aux1);
		}
		ct.scale(factor);
		return ct;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix mountCs() throws Exception {
		IMatrix cs = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		cs.setZero();
		double factor = 6.0 / this.radius;
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
			IVector normal = mpt.getNormal();
			mpt.setConstitutiveVariables(MicroplaneConstModel.NORMAL, normal);
			this.getMPInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS));
			IMatrix aux = mpt.getCm().mountCs(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			IMatrix aux1 = this.getRepresentation().getAnalysisModel().reducedTensor(aux);
			aux1.setScale(mpt.getWgt());
			cs.add(aux1);
		}
		cs.scale(factor);
		return cs;
	}

	/** {@inheritDoc} */ 
	@Override
	public Object clone() throws CloneNotSupportedException {
		MicroplaneDegeneration mpdg = new MicroplaneDegeneration();
		mpdg.setLabel(this.getLabel());
		mpdg.setOriginalLabel(this.getOriginalLabel());
		mpdg.setRepresentation(this.getRepresentation());
		mpdg.material = this.material;
		mpdg.numMaxMicroplanes = this.numMaxMicroplanes;
		mpdg.radius = this.radius;
		mpdg.thickness = this.thickness;
		return mpdg;
	}
	
	/** 
	 * Returns the GeometricProperties of this Degeneration.
	 * @return Returns the GeometricProperties of this Degeneration.
	 */
	public GeometricProperties getGeometricProperties() {
		ArrayList<Double> properties = new ArrayList<Double>();
		properties.add(0, 0.0);
		properties.add(1, 0.0);
		properties.add(2, 0.0);
		properties.add(3, 0.0);
		properties.add(4, this.getThickness());
		GeometricProperties gp = new PrescribedGeometricProperties(properties);
		return gp;
	}

}
