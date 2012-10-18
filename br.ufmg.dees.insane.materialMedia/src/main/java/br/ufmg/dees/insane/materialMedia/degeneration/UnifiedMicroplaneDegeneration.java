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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneStressMicroplane;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStress;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePoint;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointLeukart;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UnifiedConstitutiveModel;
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
 * @version 18/10/2012, last modified October 2012
 */
public class UnifiedMicroplaneDegeneration extends Degeneration {

	private static final long serialVersionUID = 1L;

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

	/** It indicates if is the first iteration of first step of process incremental iterative.*/
	private int iterationFirst;
	
	
	/** {@inheritDoc} */ 
	public Material getMaterial() {
		return material;
	}
	/**
	 * @param material the material to set
	 */
	public void setMaterial(Material material) {
		this.material = material;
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

	/** {@inheritDoc} */ 
	@Override
	public int getNumberOfPoints() {
		return this.numMaxMicroplanes;
	}
	
	/**
	 * Constructs of the UnifiedMicroplaneDegeneration.
	 * */
	public UnifiedMicroplaneDegeneration() {
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix mountC() throws Exception {
		Representation repr = this.getRepresentation();
		AnalysisModel am = repr.getAnalysisModel();
		return ((UnifiedConstitutiveModel) this.getMaterialPoint(0).getCm()).mountC(am, this.getMaterial(), null);
//		Representation repr = this.getRepresentation();
//		IMatrix c = new IMatrix(repr.getAnalysisModel().getNumberOfDualInternalVariables(), repr.getAnalysisModel().getNumberOfInternalVariables());
//		ListIterator<MaterialPoint> materialPointList = this.getMaterialPoints().listIterator();
//		while (materialPointList.hasNext()) {
//			MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) materialPointList.next();
//			Tensor cTensor = new Tensor(2);
//			cTensor = ((UnifiedConstitutiveModel) mp.getCm()).getFilter().getElasticTensor(mp.getContinuousPointModel(),
//					mp.getMaterial(), mp.getConstitutiveVariables());
//			IMatrix aux = ((MicroplanePointLeukart) this.getMaterialPoint(0).getContinuousPointModel()).reduceToMatrix(cTensor);
// 			c.add(aux);
//		}
//		return c;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs() throws Exception {
		IMatrix cs = new IMatrix(9, 9);
		Tensor aux = new Tensor(4);
		double factor = 6.0 / this.getRadius();
		ListIterator<MaterialPoint> materialPointList = this.getMaterialPoints().listIterator();
		while (materialPointList.hasNext()) {
			MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) materialPointList.next();
			mp.setConstitutiveVariables(MicroplaneConstitutiveModelFilter.NORMAL, mp.getNormal());
			Tensor aux1 = ((UnifiedConstitutiveModel) mp.getCm()).getFilter().getSecantTensor(mp.getContinuousPointModel(),
					mp.getMaterial(), mp.getConstitutiveVariables());
			Tensor aux2 = aux1.scale(mp.getWgt());
			aux.add(aux2);
		}
		Tensor aux3 = aux.scale(factor);
		cs = ((MicroplanePoint) this.getMaterialPoint(0).getContinuousPointModel()).toMatrix(aux3);
		return cs;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt() throws Exception {
		if (this.iterationFirst != 1) {
			Representation repr = this.getRepresentation();
			IMatrix ct = new IMatrix(repr.getAnalysisModel().getNumberOfDualInternalVariables(), repr.getAnalysisModel().getNumberOfInternalVariables());
			Tensor aux = new Tensor(4);
			double factor = 6.0 / this.getRadius();
			ListIterator<MaterialPoint> materialPointList = this.getMaterialPoints().listIterator();
			while (materialPointList.hasNext()) {
				MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) materialPointList.next();
				mp.setConstitutiveVariables(MicroplaneConstitutiveModelFilter.NORMAL, mp.getNormal());
				Tensor aux1 = mp.getCm().mountCtTensor(mp.getContinuousPointModel(), mp.getMaterial(), mp.getConstitutiveVariables());
				Tensor aux2 = aux1.scale(mp.getWgt());
				aux.add(aux2);
			}
			Tensor aux3 = aux.scale(factor);
			IMatrix aux4 = this.fourthOrderTensorToMatrix6x6(aux3); // Reduz um Tensor(4) para Matrix (6, 6).
			ct = this.getRepresentation().getAnalysisModel().reducedDualInternalVariablesOperator(aux4); // Reduz para Matrix (4, 4).
			return ct;
//			Tensor aux3 = aux.scale(factor);
//			ct = ((MicroplanePoint) this.getMaterialPoint(0).getContinuousPointModel()).reduceToMatrix(aux3);
//			return ct;
		} else {
			this.iterationFirst = 0;
			return this.mountC();
		}
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector eMac) throws Exception {
		Representation repr = this.getRepresentation();
		IVector stressVector = new IVector(repr.getAnalysisModel().getNumberOfDualInternalVariables());
		ListIterator<MaterialPoint> materialPointList = this.getMaterialPoints().listIterator();
		while (materialPointList.hasNext()) {
			MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) materialPointList.next();
//			this.getMPDualInternalVariables(mp.getLabel(), eMac);
			mp.getCm().mountDualInternalVariableVector(eMac, mp.getContinuousPointModel(), mp.getMaterial(),
					mp.getConstitutiveVariablesMap(), mp.getPreviousVariablesMap());
//			repr.getConstitutiveVariables().put(SLFMMLeukartRamm.STRESS, stressTensorMic);
		}
		Tensor strainTensor = new Tensor(2);
//		strainTensor.setTensor((repr.getAnalysisModel().getInternalVariablesTensor(eMac, this.getMaterial().getPt())));
		strainTensor.setTensor(((MicroplanePoint) this.getMaterialPoint(0).getContinuousPointModel()).getActiveInternalVariablesTensor(eMac));
		Tensor tensorSecant = new Tensor(4);
		tensorSecant.setTensor(this.mountCs());
		Tensor stressTensor = tensorSecant.ijklDOTkl(strainTensor);
		IVector aux = ((MicroplanePoint) this.getMaterialPoint(0).getContinuousPointModel()).getActiveDualInternalVariablesVector(stressTensor);
		stressVector = ((MicroplanePointLeukart) this.getMaterialPoint(0).getContinuousPointModel()).reducedVector(aux); // Buscar método direto para alocar no vetor e reduzido em um único método
		repr.getConstitutiveVariables().put(Degeneration.IVAR, eMac);
		repr.getConstitutiveVariables().put(Degeneration.DIVAR, stressVector);
		return stressVector;
	}

//	/** {@inheritDoc} */
//	@Override
//	public IVector getMPInternalVariables(String mplabel, IVector dgintvar) {
//		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
//		IVector mpintvar = mp.getCm().mountDualInternalVariableVector(dgintvar, mp.getContinuousPointModel(), mp.getMaterial(),
//				mp.getConstitutiveVariablesMap(), mp.getPreviousVariablesMap());
//		return mpintvar;
//	}
	
	/** {@inheritDoc} */
	@Override
	public void init() {
		this.iterationFirst = 1;
		Representation repr = this.getRepresentation();
		repr.setConstitutiveVariables(new HashMap<Object, Object>(2));
		repr.setPreviousVariables(new HashMap<Object, Object>(2));
		repr.getConstitutiveVariables().put(Degeneration.IVAR, new IVector(repr.getAnalysisModel().getNumberOfInternalVariables()));
		repr.getConstitutiveVariables().put(Degeneration.DIVAR, new IVector(repr.getAnalysisModel().getNumberOfDualInternalVariables()));
		ListIterator<MaterialPoint> materialPointList = this.getMaterialPoints().listIterator();
		while (materialPointList.hasNext()) {
			MaterialPoint mp = materialPointList.next();
			mp.init();
		}
	}

	/** {@inheritDoc} */
	@Override
	public void update() {
		ListIterator<MaterialPoint> materialPointList = this.getMaterialPoints().listIterator();
		while (materialPointList.hasNext()) {
			MaterialPoint mp = materialPointList.next();
			mp.update();
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public Object clone() throws CloneNotSupportedException {
		UnifiedMicroplaneDegeneration mpdg = new UnifiedMicroplaneDegeneration();
		mpdg.setLabel(this.getLabel());
		mpdg.setOriginalLabel(this.getOriginalLabel());
		mpdg.setRepresentation(this.getRepresentation());
		mpdg.setMaterial(this.getMaterial());
		mpdg.setNumMaxMicroplanes(this.numMaxMicroplanes);
		mpdg.setSymmetric(this.symmetric);
		mpdg.setRadius(this.radius);
		mpdg.setThickness(this.thickness);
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
	
	/** {@inheritDoc} */
	@Override
	public boolean isSymmetricMicroplanes() {
		return this.symmetric;
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof PlaneStrain
			|| am instanceof PlaneStressMicroplane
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
	
	/** 
	 * It returns the fourth order tensor in a matrix 6 x 6.  // Ver necessidade deste método!!!
	 * 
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

	/** {@inheritDoc} */ // Ver necessidade deste método!!!
	@Override
	public IMatrix internalVariableOperatorModifier(IMatrix b) {
		return this.getRepresentation().getAnalysisModel().modifyInternalVariablesOperator(b, this.getMaterial().getPt());
	}
}