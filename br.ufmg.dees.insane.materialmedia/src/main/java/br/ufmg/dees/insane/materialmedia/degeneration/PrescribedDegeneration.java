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

package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.MicromorphicMediaPlane;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStrainPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometricproperties.PrescribedGeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a cross section whose properties are given by the user.
 * @author Flavio Fonseca, Roque Pitangueira, Samir Silva, Marcos Fonseca
 * @since 20/09/2006, last modified January, 2025
 */
public class PrescribedDegeneration extends Degeneration implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The values of this Degeneration. */
  private HashMap<String, Double> degenerationValues;
  
  /////////////////////////////////////////////////////////////////////////////////////////////////
  //parte adicionada para inicialização da análise de localizações
  //BEGIN_CHANGE
  private HashMap<String, IVector> discontinuitySurface;
  //END_CHANGE
  
  private HashMap<String, ArrayList<Double>> detAcousticTensor;
  
  private boolean discontinuity;
  

  /** Constructs a Prescribed Degeneration. */
  public PrescribedDegeneration() { // Default: Secao (0.2 x 0.4)m
    this.degenerationValues = new HashMap<String, Double>(8); // Default: espessura 1m
    this.setDegenerationValues(Degeneration.AREA, 8e-2);
    this.setDegenerationValues(Degeneration.FORM_FACTOR_Y, 0.0);
    this.setDegenerationValues(Degeneration.FORM_FACTOR_Z, 0.0);
    this.setDegenerationValues(Degeneration.HEIGHT, 0.4);
    this.setDegenerationValues(Degeneration.INERTIA_X, 7.328e-4);
    this.setDegenerationValues(Degeneration.INERTIA_Y, 2.667e-4);
    this.setDegenerationValues(Degeneration.INERTIA_Z, 1.067e-3);
    this.setDegenerationValues(Degeneration.THICKNESS, 1.0);
    /////////////////////////////////////////////////////////////////////////////////////////////////
    //parte adicionada para inicialização da análise de localizações (já existe no branch do Fioresi)
    //BEGIN_CHANGE
    this.discontinuitySurface = new HashMap<String, IVector>(1);
    this.setDiscontinuitySurface(Degeneration.DISCONTINUITY_SURFACE, new IVector(3));
    //END_CHANGE
    
    this.detAcousticTensor= new HashMap<String, ArrayList<Double>>(1);
    ArrayList<Double> det = new ArrayList<>();
    det.add(0, 0.0);
    det.add(1, 0.0);
    det.add(2, 0.0);
    this.setDetAcousticTensor(DET_ACOUSTIC, det);
    
    this.discontinuity = false;

  }

  /** The area of this Degeneration. */
  private double area = 0.0;

  /**
   * The moment of inertia about the local X axis of this Degeneration. It is also known as the torsional moment of the
   * Degeneration.
   */
  private double ix = 0.0;

  /** The moment of inertia about the local Y axis of this Degeneration. */
  private double iy = 0.0;

  /** The moment of inertia about the local Z axis of this Degeneration. */
  private double iz = 0.0;

  /**
   * The height of the Degeneration.<br>
   * It's is initialized with the value 1 to avoid problems when calculating the equivalent nodal force for temperature
   * changes.
   */
  private double height = 1.0;

  /**
   * The thickness of the Degeneration.<br>
   * It's is initialized with the value 1 to avoid problems when calculating the equivalent nodal force for temperature
   * changes.
   */
  private double thickness = 1.0;

  /**
   * The form factor related to displacement in y direction.<br>
   * If its value is 0, the shear deformations are ignored.
   */
  private double formFactorY = 0;

  /**
   * The form factor related to displacement in z direction.<br>
   * If its value is 0, the shear deformations are ignored.
   */
  private double formFactorZ = 0;

  /** The material of this Degeneration. */
  private Material material;

  /**
   * Returns the area of this Degeneration.
   * @return The area of this Degeneration.
   */
  public double getArea() {
    return (area);
  }

  /**
   * Sets the area of this Degeneration.
   * @param a The area of this Degeneration.
   */
  public void setArea(double a) {
    area = a;
    this.setDegenerationValues(Degeneration.AREA, a);
  }

  /**
   * Returns the moment of inertia about the local X axis of this Degeneration.
   * @return The moment of inertia about the local X axis of this Degeneration.
   */
  public double getIx() {
    return (ix);
  }

  /**
   * Sets the moment of inertia about the local X axis of this Degeneration.
   * @param a The moment of inertia about the local X axis of this Degeneration.
   */
  public void setIx(double a) {
    ix = a;
    this.setDegenerationValues(Degeneration.INERTIA_X, a);
  }

  /**
   * Returns the moment of inertia about the local Y axis of this Degeneration.
   * @return The moment of inertia about the local Y axis of this Degeneration.
   */
  public double getIy() {
    return (iy);
  }

  /**
   * Sets the moment of inertia about the local Y axis of this Degeneration.
   * @param a The moment of inertia about the local Y axis of this Degeneration.
   */
  public void setIy(double a) {
    iy = a;
    this.setDegenerationValues(Degeneration.INERTIA_Y, a);
  }

  /**
   * Returns the moment of inertia about the local Z axis of this Degeneration.
   * @return The moment of inertia about the local Z axis of this Degeneration.
   */
  public double getIz() {
    return (iz);
  }

  /**
   * Sets the moment of inertia about the local Z axis of this Degeneration.
   * @param a The moment of inertia about the local Z axis of this Degeneration.
   */
  public void setIz(double a) {
    iz = a;
    this.setDegenerationValues(Degeneration.INERTIA_Z, a);
  }

  /**
   * Returns the height of the Degeneration.
   * @return The height of the Degeneration.
   */
  public double getHeight() {
    return (height);
  }

  /**
   * Sets the height of the Degeneration.
   * @param a The height of the Degeneration.
   */
  public void setHeight(double a) {
    height = a;
    this.setDegenerationValues(Degeneration.HEIGHT, a);
  }

  /**
   * Returns the form factor related to displacement in y direction of the Degeneration.
   * @return The form factor related to displacement in y direction of the Degeneration.
   */
  public double getFormFactorY() {
    return (formFactorY);
  }

  /**
   * Sets the form factor related to displacement in y direction of the Degeneration.
   * @param a The form factor related to displacement in y direction of the Degeneration.
   */
  public void setFormFactorY(double a) {
    formFactorY = a;
    this.setDegenerationValues(Degeneration.FORM_FACTOR_Y, a);
  }

  /**
   * Returns the form factor related to displacement in z direction of the Degeneration.
   * @return The form factor related to displacement in z direction of the Degeneration.
   */
  public double getFormFactorZ() {
    return (formFactorZ);
  }

  /**
   * Sets the form factor related to displacement in z direction of the Degeneration.
   * @param a The form factor related to displacement in z direction of the Degeneration.
   */
  public void setFormFactorZ(double a) {
    formFactorZ = a;
    this.setDegenerationValues(Degeneration.FORM_FACTOR_Z, a);
  }

  @Override
  public Material getMaterial() {
    return (material);
  }

  /**
   * Sets the material of the Degeneration.
   * @param a The material of the Degeneration.
   */
  public void setMaterial(Material a) {
    material = a;
  }

  /**
   * Returns the thickness of the Degeneration.
   * @return The thickness of the Degeneration
   */
  public double getThickness() {
    return thickness;
  }

  /**
   * Sets the thickness of the Degeneration.
   * @param thickness thickness
   */
  public void setThickness(double thickness) {
    this.thickness = thickness;
    this.setDegenerationValues(Degeneration.THICKNESS, thickness);
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IVector stress = repr.getCm().mountDualInternalVariableVector(v, am, this.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, stress);
    return stress;
  }

  @Override
  public IMatrix mountC() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    return am.modifyDualInternalVariablesOperator(repr.getCm().mountC(am, this.getMaterial(), repr.getConstitutiveVariables()), this.getGeometricProperties());
  }

  @Override
  public IMatrix mountCs() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    return am.modifyDualInternalVariablesOperator(repr.getCm().mountCs(am, this.getMaterial(), repr.getConstitutiveVariables()), this.getGeometricProperties());
  }

  @Override
  public IMatrix mountCt() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    return am.modifyDualInternalVariablesOperator(repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables()), this.getGeometricProperties());
  }

  @Override
  public IMatrix internalVariableOperatorModifier(IMatrix b) {
    return this.getRepresentation().getAnalysisModel().modifyInternalVariablesOperator(b, this.getMaterial().getPt());
  }

  @Override
  public IMatrix nonLinearInternalVariableOperatorModifier(IMatrix b) {
    return this.getRepresentation().getAnalysisModel().modifyNonLinearInternalVariablesOperator(b, this.getMaterial().getPt());
  }

  @Override
  public GeometricProperties getGeometricProperties() {
    ArrayList<Double> properties = new ArrayList<Double>();
    properties.add(this.getArea());
    properties.add(this.getIx());
    properties.add(this.getIy());
    properties.add(this.getIz());
    properties.add(this.getThickness());
    properties.add(this.getFormFactorY());
    properties.add(this.getFormFactorZ());
    GeometricProperties gp = new PrescribedGeometricProperties(properties);
    return gp;
  }

  @SuppressWarnings("unchecked")
  @Override
  public Object clone() throws CloneNotSupportedException {
    PrescribedDegeneration pdg = new PrescribedDegeneration();
    pdg.setLabel(this.getLabel());
    pdg.setOriginalLabel(this.getOriginalLabel());
    pdg.setRepresentation(this.getRepresentation());
    pdg.setMaterialPoints(this.getMaterialPoints());
    pdg.area = this.area;
    pdg.formFactorY = this.formFactorY;
    pdg.formFactorZ = this.formFactorZ;
    pdg.height = this.height;
    pdg.ix = this.ix;
    pdg.iy = this.iy;
    pdg.iz = this.iz;
    pdg.material = this.material;
    pdg.thickness = this.thickness;
    pdg.setMeshFreeValues((HashMap<String, Object>) this.getMeshFreeValues().clone());
    return pdg;
  }

  @Override
  public void init() {
    Representation repr = this.getRepresentation();
    repr.init();
    repr.getCm().init(repr.getPreviousVariables(), repr.getConstitutiveVariables(), repr.getAnalysisModel(), this.getMaterial());
    repr.getConstitutiveVariables().put(Degeneration.IVAR, new IVector(repr.getAnalysisModel().getNumberOfInternalVariables()));
    repr.getConstitutiveVariables().put(Degeneration.DIVAR, new IVector(repr.getAnalysisModel().getNumberOfDualInternalVariables()));
  }

  @Override
  public void update() {
    Representation repr = this.getRepresentation();
    repr.update();
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if(am instanceof PlaneStrainPhaseFieldStaggeredSolver || am instanceof PlaneStressPhaseFieldStaggeredSolver) {
      return false;
    }
    return true;
  }

  @Override
  public HashMap<String, Double> getDegenerationValues() {
    return this.degenerationValues;
  }

  @Override
  public HashMap<String, Double> getDegenerationValues(AnalysisModel am) {
    HashMap<String, Double> degenerationValues = new HashMap<String, Double>();
    if (am instanceof PlaneFrame) {
      degenerationValues.put(Degeneration.AREA, this.degenerationValues.get(Degeneration.AREA));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.HEIGHT, this.degenerationValues.get(Degeneration.HEIGHT));
      degenerationValues.put(Degeneration.INERTIA_Z, this.degenerationValues.get(Degeneration.INERTIA_Z));
    } else if (am instanceof PlaneTruss) {
      degenerationValues.put(Degeneration.AREA, this.degenerationValues.get(Degeneration.AREA));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.HEIGHT, this.degenerationValues.get(Degeneration.HEIGHT));
    } else if (am instanceof Beam) {
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.HEIGHT, this.degenerationValues.get(Degeneration.HEIGHT));
      degenerationValues.put(Degeneration.INERTIA_Z, this.degenerationValues.get(Degeneration.INERTIA_Z));
    } else if (am instanceof Grid) {
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.HEIGHT, this.degenerationValues.get(Degeneration.HEIGHT));
      degenerationValues.put(Degeneration.INERTIA_X, this.degenerationValues.get(Degeneration.INERTIA_X));
      degenerationValues.put(Degeneration.INERTIA_Z, this.degenerationValues.get(Degeneration.INERTIA_Z));
    } else if (am instanceof SpaceFrame) {
      degenerationValues.put(Degeneration.AREA, this.degenerationValues.get(Degeneration.AREA));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.HEIGHT, this.degenerationValues.get(Degeneration.HEIGHT));
      degenerationValues.put(Degeneration.INERTIA_X, this.degenerationValues.get(Degeneration.INERTIA_X));
      degenerationValues.put(Degeneration.INERTIA_Y, this.degenerationValues.get(Degeneration.INERTIA_Y));
      degenerationValues.put(Degeneration.INERTIA_Z, this.degenerationValues.get(Degeneration.INERTIA_Z));
    } else if (am instanceof SpaceTruss) {
      degenerationValues.put(Degeneration.AREA, this.degenerationValues.get(Degeneration.AREA));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.HEIGHT, this.degenerationValues.get(Degeneration.HEIGHT));
    } else if (am instanceof PlaneStress) {
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.THICKNESS, this.degenerationValues.get(Degeneration.THICKNESS));
    } else if (am instanceof PlaneStrain) {
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.THICKNESS, this.degenerationValues.get(Degeneration.THICKNESS));
    } else if (am instanceof Axisymmetric) {
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.THICKNESS, this.degenerationValues.get(Degeneration.THICKNESS));
    } else if (am instanceof ReissnerMindlinPlate) {
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.THICKNESS, this.degenerationValues.get(Degeneration.THICKNESS));
    } else if (am instanceof MicromorphicMediaPlane) {
      // degenerationValues.put(Degeneration.FORM_FACTOR_Y,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Y));
      // degenerationValues.put(Degeneration.FORM_FACTOR_Z,
      // this.degenerationValues.get(Degeneration.FORM_FACTOR_Z));
      degenerationValues.put(Degeneration.THICKNESS, this.degenerationValues.get(Degeneration.THICKNESS));
    } else {
      degenerationValues = this.degenerationValues;
    }
    return degenerationValues;
  }

  @Override
  public void setDegenerationValues(String key, double d) {
    Double od = Double.valueOf(d);
    degenerationValues.put(key, od);
  }

  public void setDegenerationValues(HashMap<String, Double> map) {
    degenerationValues = map;
  }

  /**
   * Sets DegenerationValues2.
   * @param map map
   */
  public void setDegenerationValues2(HashMap<String, Double> map) {
    if (map.containsKey(Degeneration.AREA)) {
      this.area = map.get(Degeneration.AREA);
    }
    if (map.containsKey(Degeneration.HEIGHT)) {
      this.height = map.get(Degeneration.HEIGHT);
    }
    if (map.containsKey(Degeneration.FORM_FACTOR_Y)) {
      this.formFactorY = map.get(Degeneration.FORM_FACTOR_Y);
    }
    if (map.containsKey(Degeneration.FORM_FACTOR_Z)) {
      this.formFactorZ = map.get(Degeneration.FORM_FACTOR_Z);
    }
    if (map.containsKey(Degeneration.INERTIA_X)) {
      this.ix = map.get(Degeneration.INERTIA_X);
    }
    if (map.containsKey(Degeneration.INERTIA_Y)) {
      this.iy = map.get(Degeneration.INERTIA_Y);
    }
    if (map.containsKey(Degeneration.INERTIA_Z)) {
      this.iz = map.get(Degeneration.INERTIA_Z);
    }
    if (map.containsKey(Degeneration.THICKNESS)) {
      this.thickness = map.get(Degeneration.THICKNESS);
    }
    this.degenerationValues = map;
  }

  /**
   * Sets DegenerationValues2.
   * @param s label
   * @param value value
   */
  public void setDegenerationValues2(String s, Double value) {
    if (s.equals(Degeneration.AREA)) {
      this.area = value;
    } else if (s.equals(Degeneration.HEIGHT)) {
      this.height = value;
    } else if (s.equals(Degeneration.FORM_FACTOR_Y)) {
      this.formFactorY = value;
    } else if (s.equals(Degeneration.FORM_FACTOR_Z)) {
      this.formFactorZ = value;
    } else if (s.equals(Degeneration.INERTIA_X)) {
      this.ix = value;
    } else if (s.equals(Degeneration.INERTIA_Y)) {
      this.iy = value;
    } else if (s.equals(Degeneration.INERTIA_Z)) {
      this.iz = value;
    } else if (s.equals(Degeneration.THICKNESS)) {
      this.thickness = value;
    }

    this.getDegenerationValues().put(s, value);
  }
  
  //BEGIN_CHANGE
  @Override
  public IVector getDiscontinuitySurface(String s) {
    return discontinuitySurface.get(s);
  }
  
  @Override
  public void setDiscontinuitySurface(String s, IVector n) {
    this.discontinuitySurface.put(DISCONTINUITY_SURFACE, n);
  }
  //END_CHANGE

  @Override
  public ArrayList<Double> getDetAcousticTensor(String s) {
    return detAcousticTensor.get(s);
  }

  @Override
  public void setDetAcousticTensor(String s, ArrayList<Double> detAcousticTensor) {
    this.detAcousticTensor.put(DET_ACOUSTIC, detAcousticTensor);
  }
  
  @Override
  public boolean getDiscontinuity() {
   return this.discontinuity;
  }
  
  @Override
  public void setDiscontinuity(boolean n) {
    this.discontinuity = n;
  }
  


}