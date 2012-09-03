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
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStress;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePoint;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointLeukart;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelLeukart;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MicroplaneConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometricProperties.PrescribedGeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This abstract class represents the Degeneration of one microplane.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 30/08/2012
 * @version 10/09/2012, last modified September 2012
 */
public class UnifiedMicroplaneDegeneration extends Degeneration {

	private static final long serialVersionUID = 1L;

	/** The generalized strain of the MicroplaneDegeneration.*/
	public static final String GENERALIZED_STRAINS = "GENERALIZED_STRAINS";

	/** The maximum number of microplanes.*/
	private int numMaxMicroplanes;
	
	/** It says if the table of microplanes is symmetrical or not.*/
	private boolean symmetric = false;

	/** The radius of the sphere of microplanes.*/
	private double radius;

	/** The thickness of this degeneration.*/
	private double thickness;
	
	/** The material of this Degeneration.*/
	private Material material;

	/** The constitutive model of this Degeneration.*/
	private MicroplaneConstModel microplaneCM;

	/** The analysis model of this Degeneration.*/
	private MicroplanePoint microplanePM;

//	/** It indicates if is the first iteration of first step of process incremental iterative.*/
//	private int iterationFirst;

	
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
	public MicroplanePoint getMicroplanePM() {
		return microplanePM;
	}

	/**
	 * @param microplanePM the analysis model to set
	 */
	public void setMicroplanePM(MicroplanePoint microplanePM) {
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
	 * Returns if the table of microplanes is symmetrical or not.
	 * @return If the table of microplanes is symmetrical or not.
	 */
	public boolean getSymmetric() {
		return (symmetric);
	}
	
	/** 
	 * Sets if the table of microplanes is symmetrical or not. 
	 * @param a If the table of microplanes is symmetrical or not
	 */
	public void setSymmetric(boolean a) {
		symmetric = a;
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
	public IMatrix mountCs() throws Exception {
			IMatrix cs = new IMatrix(9, 9);
			Tensor aux1 = new Tensor(4);
			double factor = 6.0 / this.getRadius();
			ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
			while (mps.hasNext()) {
				MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) mps.next();
				IVector normal = mp.getNormal();
				mp.setConstitutiveVariables(MicroplaneConstitutiveModelFilter.MICROPLANE, normal);
				Tensor aux2 = mp.getCm().mountCsTensor(mp.getContinuousPointModel(), mp.getMaterial(), mp.getConstitutiveVariables());
				Tensor aux3 = aux2.scale(mp.getWgt());
				aux1.add(aux3);
			}
			Tensor aux4 = aux1.scale(factor);
			cs = ((MicroplanePoint) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(aux4); // Antes buscava em MicroplanePointLeukart
			return cs;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt() throws Exception {
		IMatrix ct = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(),
				this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
		Tensor aux1 = new Tensor(4);
		double factor = 6.0 / this.getRadius();
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) mps.next();
			IVector normal = mp.getNormal();
			mp.setConstitutiveVariables(MicroplaneConstitutiveModelFilter.MICROPLANE, normal);
			Tensor aux2 = mp.getCm().mountCtTensor(mp.getContinuousPointModel(), mp.getMaterial(), mp.getConstitutiveVariables());
			Tensor aux3 = aux2.scale(mp.getWgt());
			aux1.add(aux3);
		}
		Tensor aux4 = aux1.scale(factor);
		IMatrix aux5 = this.fourthOrderTensorToMatrix6x6(aux4);
		ct = this.getRepresentation().getAnalysisModel().reducedDualInternalVariablesOperator(aux5);
		return ct;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector v) throws Exception {
		IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
		ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
		while (mps.hasNext()) {
			MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) mps.next();
			this.getMPInternalVariables(mp.getLabel(), v);
			this.damageMultiplier(mp.getLabel());
			mp.getCm().mountDualInternalVariableVector(v, mp.getContinuousPointModel(), mp.getMaterial(), mp.getConstitutiveVariablesMap(), mp.getPreviousVariablesMap());
		}
		IMatrix def = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(v, this.getMaterial().getPt());
		Tensor strain = ((MicroplanePointLeukart) this.getMaterialPoint(0).getContinuousPointModel()).toTensor(def);
		Tensor cs = ((MicroplanePointLeukart) this.getMaterialPoint(0).getContinuousPointModel()).toTensor(this.mountCs());
		Tensor s = cs.ijklDOTkl(strain);
		IMatrix st = ((MicroplanePointLeukart) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(s);
		IVector aux = this.getRepresentation().getAnalysisModel().getDualInternalVariablesVector(st, this.getMaterialPoint(0).getMaterial().getPt());
		stress =  this.getRepresentation().getAnalysisModel().reducedVector(aux);
		this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
		this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, stress);
		return stress;
	}

//	/** {@inheritDoc} */
//	@Override
//	public IMatrix mountC() throws Exception {
//		Representation repr = this.getRepresentation();
//		AnalysisModel am = repr.getAnalysisModel();
//		return ((MicroplaneConstModelLeukart) this.getMaterialPoint(0).getCm()).mountC(am, this.getMaterial(), null);
//	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC() throws Exception {
		return null;
	}
	
	
	
	// ###################################################################------------------------------------------------------------------------
	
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
	
//	/** {@inheritDoc} */ 
//	@Override
//	public IMatrix internalVariableOperatorModifier(IMatrix b) {
//		return this.getRepresentation().getAnalysisModel().modifyInternalVariablesOperator(b, this.getMaterial().getPt());
//	}
	
//	/** 
//	 * The constructor.
//	 */
//	public UnifiedMicroplaneDegeneration() {
//		this.setMicroplanePM(new MicroplanePointLeukart());
//	}
	
	/** It calculates a history variable which corresponds to the maximum value of equivalent strain reached
	 * in the previous history of the material.
	 * @param mplabel The label's microplane.
	 */
	public void damageMultiplier(String mplabel) {
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
		double kmic = 0.0;
		if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN)) >
		((Double) mp.getPreviousVariables(MicroplaneConstModelLeukart.KMIC))) {
			kmic = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN));
		} else {
			kmic = ((Double) mp.getPreviousVariables(MicroplaneConstModelLeukart.KMIC));
		}
		mp.setConstitutiveVariables(MicroplaneConstModelLeukart.KMIC, kmic);
	}

//	/** {@inheritDoc} */
//	@Override
//	public Object clone() throws CloneNotSupportedException {
//		UnifiedMicroplaneDegeneration mpdg = new UnifiedMicroplaneDegenerationLeukart();
//		mpdg.setLabel(this.getLabel());
//		mpdg.setOriginalLabel(this.getOriginalLabel());
//		mpdg.setRepresentation(this.getRepresentation());
//		mpdg.setMaterial(this.getMaterial());
//		mpdg.setNumMaxMicroplanes(this.getNumMaxMicroplanes());
//		mpdg.setRadius(this.getRadius());
//		mpdg.setThickness(this.getThickness());
//		return mpdg;
//	}
	
	/** 
	 * It returns the fourth order tensor in a matrix 6 x 6.
	 * @param t The fourth order tensor.
	 * @return the fourth order tensor in a matrix 6 x 6.
	 */
	public IMatrix fourthOrderTensorToMatrix6x6(Tensor t) {
		IMatrix m = new IMatrix(6, 6);
		int[] omj = new int[6];
		omj[0] = 0;
		omj[1] = 3;
		omj[2] = 4;
		omj[3] = 1;
		omj[4] = 5;
		omj[5] = 2;
		int auxL = -1;
		for (int a = 0; a < 3; a++) {
			for (int b = a; b < 3; b++) {
				auxL = auxL + 1;
				int auxC = -1;
				for (int c = 0; c < 3; c++) {
					for (int d = c; d < 3; d++) {
						auxC = auxC + 1;
							m.setElement(omj[auxL], omj[auxC], t.getElement(3 * a + c, 3 * b + d));
					}
				}
			}
		}
		return m;
	}
	
	/** 
	 * It returns the fourth order tensor in a matrix 9 x 9.
	 * @param t The fourth order tensor.
	 * @return the fourth order tensor in a matrix 9 x 9.
	 */
	public IMatrix fourthOrderTensorToMatrix9x9(Tensor t) {
		IMatrix m = new IMatrix(9, 9);
		int aux = 0;
		for (int a = 0; a < 3; a++) {
			for (int b = 0; b < 3; b++) {
				int cont = 0;
				for (int c = 0; c < 3; c++) {
					for (int d = 0; d < 3; d++) {
						m.setElement(aux, cont, t.getElement(3 * a + c, 3 * b + d));
						cont++;
						
					}
				}
				aux++;				
			}
		}
		return m;
	}
	
	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof PlaneStrain 
			|| am instanceof PlaneStress
			|| am instanceof PolarPlaneStress
			|| am instanceof PolarPlaneStrain
			|| am instanceof StretchPolarPlaneStress
			|| am instanceof Line_1D
			|| am instanceof Line_2D
			|| am instanceof Line_3D
			|| am instanceof Solid 
			|| am instanceof Axisymmetric) {
			return true;
		}
		return false;
	}
	
	/** {@inheritDoc} */
	public boolean isSymmetricMicroplanes() {
		return this.symmetric;
	}

//	/** 
//	 * This method was moved for class SLFMMLeukartRamm. It calculated the Equivalent Strain.
//	 */
//	public IVector getMPInternalVariables(String mplabel, IVector dgintvar) {	
//		IVector mpintvar = new IVector(4);
//		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
//		IVector normal = mp.getNormal();
//		Tensor v = ((MicroplanePointLeukart) mp.getContinuousPointModel()).getVolInternalVariableOperator();
//		IMatrix aux = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(dgintvar, mp.getMaterial().getPt());
//		Tensor e = ((MicroplanePointLeukart) mp.getContinuousPointModel()).toTensor(aux);
//		Tensor ev = v.ijDOTij(e);
//		Tensor dev = ((MicroplanePointLeukart) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
//		Tensor ed = dev.ijkDOTij(e);
//		mpintvar.setElement(0, ((MicroplanePointLeukart) mp.getContinuousPointModel()).toMatrix(ev).getElement(0, 0));
//		mpintvar.setElement(1, ((MicroplanePointLeukart) mp.getContinuousPointModel()).toMatrix(ed).getElement(0, 0));
//		mpintvar.setElement(2, ((MicroplanePointLeukart) mp.getContinuousPointModel()).toMatrix(ed).getElement(1, 0));
//		mpintvar.setElement(3, ((MicroplanePointLeukart) mp.getContinuousPointModel()).toMatrix(ed).getElement(2, 0));
//		mp.setConstitutiveVariables(MicroplaneConstModelLeukart.STRAINS, mpintvar);
//		Tensor aux1 = ev.scale(3.0 * ((Leukart) mp.getMaterial()).getK0K1());
//		Tensor aux2 = (ed.iDOTi(ed)).scale(1.5 * ((Leukart) mp.getMaterial()).getK2());
//		double aux3 = aux1.getElement(0, 0) + Math.sqrt(aux1.getElement(0, 0) * aux1.getElement(0, 0) + aux2.getElement(0, 0));
//		mp.setConstitutiveVariables(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN, aux3);
//		return mpintvar;
//	}

}
