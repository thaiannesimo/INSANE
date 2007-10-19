/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
/** A class representing Microplane
 * @author Jamile Fuina
 * @since 19/09/2007
 */
package br.ufmg.dees.insane.materialMedia.degeneration;

import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;


public class MicroplaneDegeneration extends Degeneration {
	
	private static final long serialVersionUID = 1L;
	
	/** The generalized strain of the MicroplaneDegeneration.*/
	public static final String GENERALIZED_STRAINS = "GENERALIZED_STRAINS";
	
	/** The maximum number of microplanes.*/
	private int numMaxMicroplanes;

	/** The radius of the sphere of microplanes.*/
	private double radius;
	
	/** The material of this Degeneration.*/
	private Material material;
	
	/** The constitutive model of this Degeneration.*/
	public MicroplaneConstModel MicroplaneCM;
	
	/** The analysis model of this Degeneration.*/
	public MicroplanePointModel MicroplanePM;
	
	public MicroplaneDegeneration(){
		MicroplaneCM = new MicroplaneConstModel();
		MicroplanePM = new MicroplanePointModel();
	}
	
	/**
	 * @return the constitutive model of this Degeneration.
	 */
	public MicroplaneConstModel getMicroplaneCM() {
		return MicroplaneCM;
	}

	/**
	 * @param microplaneCM the constitutive model to set
	 */
	public void setMicroplaneCM(MicroplaneConstModel microplaneCM) {
		MicroplaneCM = microplaneCM;
	}

	/**
	 * @return the analysis model of this Degeneration.
	 */
	public MicroplanePointModel getMicroplanePM() {
		return MicroplanePM;
	}

	/**
	 * @param microplanePM the analysis model to set
	 */
	public void setMicroplanePM(MicroplanePointModel microplanePM) {
		MicroplanePM = microplanePM;
	}

	/** Returns the maximum number of microplanes of the Degeneration.
	 *@return The maximum number of microplanes of the Degeneration.
	 */
	public int getNumMaxMicroplanes()
	{
		return (numMaxMicroplanes);
	}

	/** Sets the maximum number of microplanes of the Degeneration.
	 *@param a The maximum number of microplanes of the Degeneration.
	 */
	public void setNumMaxMicroplanes(int a)
	{
		numMaxMicroplanes = a;
	}
	/** Returns the sphere radius of microplanes of the Degeneration.
	 *@return The sphere radius of microplanes of the Degeneration.
	 */
	public double getRadius()
	{
		return (radius);
	}

	/** Sets the sphere radius of microplanes of the Degeneration.
	 *@param a The sphere radius of microplanes of the Degeneration.
	 */
	public void setRadius(double a)
	{
		radius = a;
	}
	
	/**
	 * @return the material
	 */
	public Material getMaterial() {
		return material;
	}

	/**
	 * @param material the material to set
	 */
	public void setMaterial(Material material) {
		this.material = material;
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#getNumberOfPoints()
	 */
	@Override
	public int getNumberOfPoints(){
		return this.numMaxMicroplanes;
	}
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#init()
	 */
	@Override
	public void init() {
		this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(1));
		this.getRepresentation().getConstitutiveVariables().put(CrossSection.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
		ListIterator<MaterialPoint> mps = materialPoints.listIterator();
		while(mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.init();
		}
	}
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#update()
	 */
	@Override
	public void update(){
		ListIterator<MaterialPoint> mps = materialPoints.listIterator();
		while(mps.hasNext()) {
			MaterialPoint mp = mps.next();
			mp.update();
		}
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#modifyInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix)
	 */
	@Override
	public IMatrix internalVariableOperatorModifier(IMatrix B) {
		return this.getRepresentation().getAnalysisModel().modifyInternalVariableOperator(B,this.getMaterial().getPt());
	}
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegeneration.GENERALIZED_STRAINS, v);
		IVector aux1 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux2 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector aux3 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		IVector shearStress = new IVector(3);
		double factor = 3.0/this.radius;
		ListIterator<MaterialPoint> mps = materialPoints.listIterator();
		while(mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint)mps.next();
			IVector normal= mpt.getNormal();
			mpt.setConstitutiveVariables(MicroplaneConstModel.STRAINS, this.getMPInternalVariables(mpt.getLabel(),(IVector)this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS)));
			IVector V = ((MicroplanePointModel)mpt.getContinuousPointModel()).getVolInternalVariableOperator();
			double volStress = mpt.getCm().mountDualInternalVariableVector(v,mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables()).getElement(0);
			IVector D = ((MicroplanePointModel)mpt.getContinuousPointModel()).getDevInternalVariableOperator(normal);
			double devStress = mpt.getCm().mountDualInternalVariableVector(v,mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables()).getElement(1);
			aux1.scale(volStress, this.representation.getAnalysisModel().reducedVector(V));
			aux2.scale(devStress, this.representation.getAnalysisModel().reducedVector(D));
			aux3.add(aux1,aux2);
			shearStress.setElement(0,mpt.getCm().mountDualInternalVariableVector(v,mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables()).getElement(2));
			shearStress.setElement(1,mpt.getCm().mountDualInternalVariableVector(v,mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables()).getElement(3));
			shearStress.setElement(2,mpt.getCm().mountDualInternalVariableVector(v,mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables()).getElement(4));
			aux3.add(this.representation.getAnalysisModel().reducedVector(((MicroplanePointModel)mpt.getContinuousPointModel()).getTSimMulStress(shearStress, normal)));
			aux3.scale(mpt.getWgt());
			stress.add(aux3);
		}
		stress.scale(factor);
		return stress;
	}
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.degeneration.Degeneration#getMPInternalVariables(String,br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector getMPInternalVariables(String mplabel, IVector dgintvar) {
		IVector mpintvar = new IVector(5);
		MicroplaneMaterialPoint mp=(MicroplaneMaterialPoint)this.getMaterialPoint(mplabel);
		IVector normal = mp.getNormal();
		IVector V =((MicroplanePointModel)mp.getContinuousPointModel()).getVolInternalVariableOperator();
		IVector aux = this.representation.getAnalysisModel().reducedVector(V);
		double defVol= aux.dot(dgintvar);
		mpintvar.setElement(0, defVol);
		IVector D =((MicroplanePointModel)mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
		IVector aux2 = this.representation.getAnalysisModel().reducedVector(D);
		double defDev= aux2.dot(dgintvar);
		mpintvar.setElement(1, defDev);
		IMatrix def = this.representation.getAnalysisModel().getInternalVariablesTensor(dgintvar, this.getMaterial().getPs());
		IVector defTan =((MicroplanePointModel)mp.getContinuousPointModel()).getTanInternalVariable(def, normal);
		mpintvar.setElement(2, defTan.getElement(0));
		mpintvar.setElement(3, defTan.getElement(1));
		mpintvar.setElement(4, defTan.getElement(2));
		mp.setConstitutiveVariables(MicroplaneConstModel.STRAINS, mpintvar);
		return mpintvar;
	}
	
	@Override
	public IMatrix mountC() throws Exception {
		IMatrix C = new IMatrix(this.representation.getAnalysisModel().getNumberOfDualInternalVariables(),this.representation.getAnalysisModel().getNumberOfInternalVariables());
		C.setZero();
		double factor = 3.0/this.radius;
		ListIterator<MaterialPoint> mps = this.materialPoints.listIterator();
		while(mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint)mps.next();
			IVector normal = mpt.getNormal();
			mpt.setConstitutiveVariables(MicroplaneConstModel.NORMAL, normal);
			mpt.setConstitutiveVariables(MicroplaneConstModel.STRAINS, this.getMPInternalVariables(mpt.getLabel(),(IVector)this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS)));
			IMatrix aux = mpt.getCm().mountC(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			IMatrix aux1 = this.representation.getAnalysisModel().reducedTensor(aux);
			aux1.setScale(mpt.getWgt());
			C.add(aux1);
		}
		C.scale(factor);
		return C;
	}
	
	@Override
	public IMatrix mountCt() throws Exception {
		IMatrix Ct = new IMatrix(this.representation.getAnalysisModel().getNumberOfDualInternalVariables(),this.representation.getAnalysisModel().getNumberOfInternalVariables());
		Ct.setZero();
		double factor = 3.0/this.radius;
		ListIterator<MaterialPoint> mps = this.materialPoints.listIterator();
		while(mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint)mps.next();
			IVector normal = mpt.getNormal();
			mpt.setConstitutiveVariables(MicroplaneConstModel.NORMAL, normal);
			mpt.setConstitutiveVariables(MicroplaneConstModel.STRAINS, this.getMPInternalVariables(mpt.getLabel(),(IVector)this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS)));
			IMatrix aux = mpt.getCm().mountCt(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			IMatrix aux1 = this.representation.getAnalysisModel().reducedTensor(aux);
			aux1.setScale(mpt.getWgt());
			Ct.add(aux1);
		}
		Ct.scale(factor);
		return Ct;
	}
	
	@Override
	public IMatrix mountCs() throws Exception {
		IMatrix Cs = new IMatrix(this.representation.getAnalysisModel().getNumberOfDualInternalVariables(),this.representation.getAnalysisModel().getNumberOfInternalVariables());
		Cs.setZero();
		double factor = 3.0/this.radius;
		ListIterator<MaterialPoint> mps = this.materialPoints.listIterator();
		while(mps.hasNext()) {
			MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint)mps.next();
			IVector normal = mpt.getNormal();
			mpt.setConstitutiveVariables(MicroplaneConstModel.NORMAL, normal);
			mpt.setConstitutiveVariables(MicroplaneConstModel.STRAINS, this.getMPInternalVariables(mpt.getLabel(),(IVector)this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegeneration.GENERALIZED_STRAINS)));
			IMatrix aux = mpt.getCm().mountCs(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
			IMatrix aux1 = this.representation.getAnalysisModel().reducedTensor(aux);
			aux1.setScale(mpt.getWgt());
			Cs.add(aux1);
		}
		Cs.scale(factor);
		return Cs;
	}
	
	/* (non-Javadoc)
	 * @see java.lang.Object#clone()
	 */
	@Override
	public Object clone() throws CloneNotSupportedException {
		MicroplaneDegeneration mpdg = new MicroplaneDegeneration();
		mpdg.label = this.label;
		mpdg.originalLabel = this.originalLabel;
		mpdg.representation = this.representation;
		mpdg.material = this.material;
		mpdg.numMaxMicroplanes = this.numMaxMicroplanes;
		mpdg.radius = this.radius;
		return mpdg;
	}

	
}
