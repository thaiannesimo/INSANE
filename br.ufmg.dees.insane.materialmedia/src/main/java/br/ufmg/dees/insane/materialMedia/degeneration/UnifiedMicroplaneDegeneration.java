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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MicroplaneConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometricproperties.PrescribedGeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/**
 * This abstract class represents the Degeneration of one microplane.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 30/08/2012
 * @version 16/09/2013, last modified September 2013
 */
public class UnifiedMicroplaneDegeneration extends Degeneration {

  private static final long serialVersionUID = 1L;

  /** The maximum number of microplanes. */
  private int numMaxMicroplanes;

  /** It says if the table of microplanes is symmetrical or not. */
  private boolean symmetric = false;

  /** The radius of the sphere of microplanes. */
  private double radius;

  /** The thickness of this degeneration. */
  private double thickness;

  /** The material of this Degeneration. */
  private Material material;

  /** The Analysis Model of this Degeneration. */
  public static final String ANALYSIS_MODEL = "ANALYSIS_MODEL";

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
   * 
   * @return If the table of microplanes is symmetrical or not.
   */
  public boolean getSymmetric() {
    return (symmetric);
  }

  /**
   * Sets if the table of microplanes is symmetrical or not.
   * 
   * @param a If the table of microplanes is symmetrical or not
   */
  public void setSymmetric(boolean a) {
    symmetric = a;
  }

  /**
   * Returns the sphere radius of microplanes of the Degeneration.
   * 
   * @return The sphere radius of microplanes of the Degeneration.
   */
  public double getRadius() {
    return (radius);
  }

  /**
   * Sets the sphere radius of microplanes of the Degeneration.
   * 
   * @param a The sphere radius of microplanes of the Degeneration.
   */
  public void setRadius(double a) {
    radius = a;
  }

  /**
   * Returns the thickness of this Degeneration.
   * 
   * @return The thickness of this Degeneration.
   */
  public double getThickness() {
    return (thickness);
  }

  /**
   * Sets the thickness of this Degeneration.
   * 
   * @param a The thickness of this Degeneration.
   */
  public void setThickness(double a) {
    thickness = a;
  }

  /**
   * Returns the maximum number of microplanes of the Degeneration.
   * 
   * @return The maximum number of microplanes of the Degeneration.
   */
  public int getNumMaxMicroplanes() {
    return (numMaxMicroplanes);
  }

  /**
   * Sets the maximum number of microplanes of the Degeneration.
   * 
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
   */
  public UnifiedMicroplaneDegeneration() {
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountC() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IMatrix c = ((UnifiedConstitutiveModel) this.getMaterialPoint(0).getCm()).mountC(am, this.getMaterial(), null);
    return am.modifyDualInternalVariablesOperator(c, this.getGeometricProperties());
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCs() throws Exception {
    Representation repr = this.getRepresentation();
    IMatrix cs = new IMatrix(repr.getAnalysisModel().getNumberOfDualInternalVariables(),
        repr.getAnalysisModel().getNumberOfInternalVariables());
    Tensor aux = new Tensor(4);
    double factor = 6.0 / this.getRadius();
    ListIterator<MaterialPoint> materialPointList = this.getMaterialPoints().listIterator();
    while (materialPointList.hasNext()) {
      MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) materialPointList.next();
      mp.getConstitutiveVariables().put(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL, repr.getAnalysisModel());
      Tensor aux1 = ((UnifiedConstitutiveModel) mp.getCm()).getFilter().getSecantTensor(mp.getContinuousPointModel(),
          mp.getMaterial(), mp.getConstitutiveVariables());
      Tensor aux2 = aux1.scale2(mp.getWgt());
      aux.ijklADDijkl(aux, aux2);
    }
    Tensor aux3 = aux.scale2(factor);
    IMatrix aux4 = repr.getAnalysisModel().reduceToMatrix(aux3);
    cs = repr.getAnalysisModel().modifyDualInternalVariablesOperator(aux4, this.getGeometricProperties());
    return cs;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCt() throws Exception {
    Representation repr = this.getRepresentation();
    IMatrix ct = new IMatrix(repr.getAnalysisModel().getNumberOfDualInternalVariables(),
        repr.getAnalysisModel().getNumberOfInternalVariables());
    Tensor aux = new Tensor(4);
    double factor = 6.0 / this.getRadius();
    ListIterator<MaterialPoint> materialPointList = this.getMaterialPoints().listIterator();
    while (materialPointList.hasNext()) {
      MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) materialPointList.next();
      mp.getConstitutiveVariables().put(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL, repr.getAnalysisModel());
      Tensor aux1 = mp.getCm().mountCtTensor(mp.getContinuousPointModel(), mp.getMaterial(),
          mp.getConstitutiveVariables());
      Tensor aux2 = aux1.scale2(mp.getWgt());
      aux.ijklADDijkl(aux, aux2);
    }
    Tensor aux3 = aux.scale2(factor);
    IMatrix aux4 = repr.getAnalysisModel().reduceToMatrix(aux3);
    ct = repr.getAnalysisModel().modifyDualInternalVariablesOperator(aux4, this.getGeometricProperties());
    return ct;
  }

  /** {@inheritDoc} */
  @Override
  public IVector mountDualInternalVariableVector(IVector e) throws Exception {
    Representation repr = this.getRepresentation();
    double weightedAverage = 0.0;
    double sumDamageWeight = 0.0;
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(repr.getAnalysisModel().getActiveInternalVariablesTensor(e));
    ListIterator<MaterialPoint> materialPointList = this.getMaterialPoints().listIterator();
    while (materialPointList.hasNext()) {
      MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) materialPointList.next();
      mp.getConstitutiveVariables().put(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL, repr.getAnalysisModel());
      IVector splitStrain = ((MicroplaneConstitutiveModelFilter) ((UnifiedConstitutiveModel) mp.getCm()).getFilter())
          .getSplitStrain(strainTensor, mp.getContinuousPointModel(), mp.getConstitutiveVariables());
      ((UnifiedConstitutiveModel) mp.getCm()).getFilter().updateConstitutivesVariables(splitStrain,
          mp.getContinuousPointModel(), mp.getMaterial(), mp.getConstitutiveVariables(), mp.getPreviousVariables());
      double dMIC = (Double) mp.getConstitutiveVariables(MicroplaneConstitutiveModelFilter.SDAMAGE);
      double weight = (Double) mp.getWgt();
      weightedAverage += weight;
      sumDamageWeight += (dMIC * weight);
    }
    double weightedDamage = (sumDamageWeight / weightedAverage);
    double[] dv = new double[1];
    dv[0] = weightedDamage;
    IVector dMAC = new IVector(dv);

    IMatrix secantTensor = this.mountCs();
    IVector stressVector = secantTensor.mul(e);
    repr.getConstitutiveVariables().put(Degeneration.IVAR, e);
    repr.getConstitutiveVariables().put(Degeneration.DIVAR, stressVector);
    repr.getConstitutiveVariables().put(Degeneration.DAMAGE_VALUES, dMAC);
    return stressVector;
  }

  /** {@inheritDoc} */
  @Override
  public void init() {
    Representation repr = this.getRepresentation();
    repr.setConstitutiveVariables(new HashMap<Object, Object>(4));
    repr.setPreviousVariables(new HashMap<Object, Object>(4));
    repr.getConstitutiveVariables().put(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL, repr.getAnalysisModel());
    repr.getConstitutiveVariables().put(Degeneration.IVAR,
        new IVector(repr.getAnalysisModel().getNumberOfInternalVariables()));
    repr.getConstitutiveVariables().put(Degeneration.DIVAR,
        new IVector(repr.getAnalysisModel().getNumberOfDualInternalVariables()));
    repr.getConstitutiveVariables().put(Degeneration.DAMAGE_VALUES, new IVector(1));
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
   * 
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
    if (am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof Solid || am instanceof Axisymmetric) {
      return true;
    }
    return false;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getMPInternalVariables(String mplabel, IVector eMac) {
    MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
    IVector strainTensor = new IVector(mp.getContinuousPointModel().getNumberOfInternalVariables());
    strainTensor = (IVector) mp.getConstitutiveVariables(MicroplaneConstitutiveModelFilter.STRAINS);
    return strainTensor;
  }
}