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
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.util.geometricproperties.DomainDiscretizedGeometricProperties;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometricproperties.IGeometricPoint;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/**
 * Class representing Degeneration.
 * @author Roque Pitangueira, Marcos Fonseca, Anderson Renato Vobornik Wolenski
 * @since Aug 2, 2005
 * @version 25/09/2012, last modified January 2025
 */
public abstract class Degeneration implements Serializable {

  private static final long serialVersionUID = 1L;

  /* The keys for the map */

  public static final String IVAR = "IVAR";

  public static final String DIVAR = "DIVAR";

  public static final String EIGENVALUES_IVAR = "EIGENVALUES_IVAR";

  public static final String EIGENVALUES_DIVAR = "EIGENVALUES_DIVAR";

  public static final String CONSTITUTIVE_VARIABLES = "CONSTITUTIVE_VARIABLES";

  public static final String DAMAGE_VALUES = "DAMAGE_VALUES";

  public static final String DOMAIN = "DOMAIN";

  public static final String ORIGIN = "ORIGIN";

  public static final String ALPHA = "ALPHA";

  public static final String W = "W";

  public static final String J = "J";

  /* The keys for mesh free data */
  /**
   * A key for the identification of the label of the 
   * face which this degeneration belongs to.
   */
  public static final String FACE_ID = "FACE_ID";
  
  public static final String FACE = "FACE";
  
  public static final String EDGE = "EDGE";
  
  /**
   * A key for the identification of the support nodes searching strategy 
   * of this degeneration. 
   */
  public static final String SUPPORT_NODES_STRATEGY = "SUPPORT_NODES_STRATEGY";

  public static final String SUPPORT_DOMAIN = "SUPPORT_DOMAIN";
  
  public static final String LOCAL_SUPPORT_DOMAIN = "LOCAL_SUPPORT_DOMAIN";
  
  public static final String INTEGRATION_CELL = "INTEGRATION_CELL";
  
  public static final String DOMAIN_VALUE = "DOMAIN_VALUE";

  public static final String SHAPE_FUNCTIONS = "SHAPE_FUNCTIONS";
  
  public static final String MESHFREE_SHAPE_FUNCTIONS = "MESHFREE_SHAPE_FUNCTIONS";
  
  public static final String MESHFREE_SMOOTHED_INTVAR_OPERATOR = "MESHFREE_SMOOTHED_INTVAR_OPERATOR";
  
  public static final String MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES = "MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES";
  
  public static final String MESHFREE_SHAPE_FUNCTIONS_FIRST_DERIVATIVE = "MESHFREE_SHAPE_FUNCTIONS_FIRST_DERIVATIVE";
  
  public static final String MESHFREE_SHAPE_FUNCTIONS_SECOND_DERIVATIVE = "MESHFREE_SHAPE_FUNCTIONS_SECOND_DERIVATIVE";

  public static final String INTERNAL_VAR_OPERATOR = "INTERNAL_VAR_OPERATOR";

  public static final String COUPLING_ELEMENT = "COUPLING_ELEMENT";

  public static final String SHOULD_PERSIST = "SHOULD_PERSIST";

  /** The area. */
  public static final String AREA = "AREA";

  /** The inertia Ix. */
  public static final String INERTIA_X = "INERTIA_X";

  /** The inertia Iy. */
  public static final String INERTIA_Y = "INERTIA_y";

  /** The inertia Iz. */
  public static final String INERTIA_Z = "INERTIA_Z";

  /** The height. */
  public static final String HEIGHT = "HEIGHT";

  /** The thickness. */
  public static final String THICKNESS = "THICKNESS";

  /** The form Factor in Y direction. */
  public static final String FORM_FACTOR_Y = "FORM_FACTOR_Y";

  /** The form Factor in Y direction. */
  public static final String FORM_FACTOR_Z = "FORM_FACTOR_Z";
  
  public static final String DISCONTINUITY_SURFACE = "DiscontinuitySurface";
  
  public static final String DET_ACOUSTIC = "detAcoustic";
  
  /** The label of this Degeneration. */
  private String label;

  /** The original label of this Degeneration. */
  private String originalLabel;

  /** The point which represents this Degeneration. */
  private Representation representation;

  /** The list of material points of this Degeneration. */
  private ArrayList<MaterialPoint> materialPoints = new ArrayList<MaterialPoint>();
  
  /** The mesh free values of this Degeneration. */
  private HashMap<String, Object> meshFreeValues = new HashMap<>();
  
  /** 
   * Constructs a Prescribed Degeneration.
   */
  public Degeneration() {
  }

  /**
   * Returns the label of this Degeneration.
   * @return The label of this Degeneration.
   */
  public String getLabel() {
    return this.label;
  }

  /**
   * Sets the label of this Degeneration.
   * @param a The label of this Degeneration.
   */
  public void setLabel(String a) {
    this.label = a;
  }

  /**
   * Returns the OriginalLabel of this Degeneration.
   * @return The OriginalLabel of this Degeneration.
   */
  public String getOriginalLabel() {
    return this.originalLabel;
  }

  /**
   * Sets the OriginalLabel of this Degeneration.
   * @param a The OriginalLabel of this Degeneration.
   */
  public void setOriginalLabel(String a) {
    this.originalLabel = a;
  }

  /**
   * Returns the representation of this Degeneration.
   * @return Returns the representation of this Degeneration.
   */
  public Representation getRepresentation() {
    return representation;
  }

  /**
   * Sets the representation of this Degeneration.
   * @param representation The representation to set.
   */
  public void setRepresentation(Representation representation) {
    this.representation = representation;
  }

  /**
   * Adds a material point to the list of this Degeneration.
   * @param mp The material point to be added to the list of this Degeneration.
   */
  public void add(MaterialPoint mp) {
    this.materialPoints.add(mp);
  }

  /**
   * Removes a material point from the list of this Degeneration.
   * @param i The index of the material point to be removed from the list of this Degeneration.
   */
  public void remove(int i) {
    this.materialPoints.remove(i);
  }

  /**
   * Returns the number of material points of this Degeneration.
   * @return The number of material points of this Degeneration.
   */
  public int getNumberOfPoints() {
    return this.materialPoints.size();
  }

  /**
   * Returns the materialPoints list.
   * @return Returns the materialPoints list.
   */
  public ArrayList<MaterialPoint> getMaterialPoints() {
    return materialPoints;
  }

  /**
   * Returns the material point with the specified label.
   * @param label The specified label.
   * @return The material point with the specified label.
   */
  public MaterialPoint getMaterialPoint(String label) {
    ListIterator<MaterialPoint> materialPoints = this.getMaterialPoints().listIterator();
    while (materialPoints.hasNext()) {
      MaterialPoint mp = materialPoints.next();
      if (mp.getLabel().equals(label)) {
        return mp;
      }
    }
    return null;
  }

  /**
   * Returns a material point of this Degeneration.
   * @param i The index of the material point.
   * @return A material point of this Degeneration.
   */
  public MaterialPoint getMaterialPoint(int i) {
    return this.materialPoints.get(i);
  }

  /**
   * Returns the material of first material point.
   * @return the material of first material point
   */
  public Material getMaterial() {
    return this.getMaterialPoint(0).getMaterial();
  }
  
  
  /**
   * Returns the material list of the degeneration.
   * @return the material list
   */
  public ArrayList<Material> getMaterialsList() {
    ArrayList<Material> list = new ArrayList<Material>();
    ListIterator<MaterialPoint> materialPoints = this.getMaterialPoints().listIterator();
    while (materialPoints.hasNext()) {
      MaterialPoint mp = materialPoints.next();
      Material mat = mp.getMaterial();
      if (!list.contains(mat)) {
        list.add(mp.getMaterial());
      }
    }
    return list;
  }

  /**
   * Returns the GeometricPoint of all materialPoints.
   * @return Returns the GeometricPoint of all materialPoints.
   */
  public ArrayList<IGeometricPoint> getGeometricPoints() {
    ArrayList<IGeometricPoint> aux = new ArrayList<IGeometricPoint>();
    ListIterator<MaterialPoint> materialPoints = this.getMaterialPoints().listIterator();
    while (materialPoints.hasNext()) {
      MaterialPoint mp = materialPoints.next();
      aux.add(mp.getGeometricPoint());
    }
    return aux;
  }

  /**
   * Mounts the constitutive matrix.
   * @return The constitutive matrix.
   * @throws Exception An Exception can be thrown
   */
  public abstract IMatrix mountC() throws Exception;

  /**
   * Mounts the tangent constitutive matrix.
   * @return The tangent constitutive matrix.
   * @throws Exception An Exception can be thrown
   */
  public abstract IMatrix mountCt() throws Exception;

  /**
   * Mounts the secant constitutive matrix.
   * @return The secant constitutive matrix.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix mountCs() throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the DualInternalVariable Vector.
   * @param v The InternalVariable of this Degeneration.
   * @return The DualInternalVariable Vector of this Degeneration.
   * @throws Exception An Exception can be thrown
   */
  public abstract IVector mountDualInternalVariableVector(IVector v) throws Exception;

  /**
   * Modifies matrix of the Internal Variable Operator according to the material properties.
   * @param b The matrix representing the transformation between internal variable and state variable (B).
   * @return The matrix B modified.
   */
  public IMatrix internalVariableOperatorModifier(IMatrix b) {
    return b;
  }

  /**
   * Modifies matrix of the Non-Linear Internal Variable Operator according to the material properties.
   * @param b The matrix representing the transformation between internal variable and state variable (B).
   * @return The matrix B modified.
   */
  public IMatrix nonLinearInternalVariableOperatorModifier(IMatrix b) {
    return b;
  }

  /**
   * Returns the Internal Variables in a provided material point.
   * @param mplabel The material point.
   * @param dgintvar The degeneration internal variables vector.
   * @return The IVector containing the InternalVariables in a provided material point.
   */
  public IVector getMpInternalVariables(String mplabel, IVector dgintvar) {
    MaterialPoint mp = this.getMaterialPoint(mplabel);
    return this.getMpInternalVariables(mplabel, dgintvar, mp);
  }

  /**
   * Returns the Internal Variables in a provided material point.
   * @param mplabel The material point.
   * @param dgintvar The degeneration internal variables vector.
   * @param mp material point.
   * @return The IVector containing the InternalVariables in a provided material point.
   */
  public IVector getMpInternalVariables(String mplabel, IVector dgintvar, MaterialPoint mp) {
    IMatrix pointCoords = new IMatrix(3, 1);
    pointCoords.setElement(0, 0, mp.getPoint().getX());
    pointCoords.setElement(1, 0, mp.getPoint().getY());
    pointCoords.setElement(2, 0, mp.getPoint().getZ());
    IMatrix aux2 = mp.getContinuousPointModel().getInternalVariableOperator(null, null, null, pointCoords);
    return aux2.mul(dgintvar);
  }

  /**
   * Returns the Dual Internal Variables in a provided material point.
   * @param mplabel The material point.
   * @param mpintvar The material point internal variables vector.
   * @return The IVector containing the DualInternalVariables in a provided material point.
   * @throws Exception exception
   */
  public IVector getMpDualInternalVariables(String mplabel, IVector mpintvar) throws Exception {
    return this.getMaterialPoint(mplabel).getDualInternalVariables(mpintvar);
  }

  /**
   * Updates this degeneration.
   */
  public void update() {
  }

  /**
   * Inits this degeneration.
   */
  public void init() {
    Representation repr = this.getRepresentation();
    repr.init();
    repr.getCm().init(repr.getPreviousVariables(), repr.getConstitutiveVariables(), repr.getAnalysisModel(), this.getMaterial());
  }

  /**
   * Returns the GeometricProperties of this Degeneration.
   * @return Returns the GeometricProperties of this Degeneration.
   */
  public GeometricProperties getGeometricProperties() {
    GeometricProperties gp = new DomainDiscretizedGeometricProperties(this.getGeometricPoints());
    return gp;
  }

  /**
   * Sets MaterialPoints.
   * @param materialPoints the materialPoints to set
   */
  public void setMaterialPoints(ArrayList<MaterialPoint> materialPoints) {
    this.materialPoints = materialPoints;
  }

  /**
   * Tells the degeneration that the non-linear analysis iteration has ended. Then, the degeneration makes what it is
   * supposed to do (default: does nothing).<br>
   */
  public void setIterationEnd() {
  }

  /**
   * Checks if an given analysisModel is combinable with this constitutive model.
   * @param a The analysis model to be checked.
   * @return Returns true if the analysis model is combinable with this constitutive model.
   */
  public abstract boolean isCombinable(AnalysisModel a);

  /**
   * Checks if the table of microplanes is symmetrical or not.
   * @return Returns true if the table of microplanes is symmetrical.
   */
  public boolean isSymmetricMicroplanes() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Generates a list of the constitutive models that combine with a given analysis model.
   * @param am The given analysis model
   * @return An array with the constitutive models that combine with the given analysis model
   */
  public static ArrayList<Degeneration> getCombinables(AnalysisModel am) {
    ArrayList<Degeneration> degenerationModelList = new ArrayList<Degeneration>();
    ArrayList<Degeneration> all = Degeneration.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Degeneration dg = all.get(i);
      if (dg.isCombinable(am)) {
        degenerationModelList.add(dg);
      }
    }
    return degenerationModelList;
  }

  /**
   * Returns a list with all instanciable constitutive models.
   * @return The list with all instanciable constitutive models.
   */
  public static ArrayList<Degeneration> getInstanciables() {
    ArrayList<Degeneration> idgs = new ArrayList<Degeneration>();
    idgs.add(new CrossSection());
    idgs.add(new UnifiedMicroplaneDegeneration());
    idgs.add(new MicroplaneDegenerationLeukartVree());
    idgs.add(new MicroplaneDegenerationLeukartSimo());
    idgs.add(new MicroplaneDegenerationOzbolt());
    idgs.add(new PrescribedDegeneration());
    idgs.add(new Solid());
    idgs.add(new Thickness());
    idgs.add(new PhaseFieldPrescribedDegeneration());
    return idgs;
  }

  /**
   * Creates a instance of ConstitutiveModel according with its label.
   * @param s The string label of the constitutive model to be created
   * @return A instance of ConstitutiveModel according with its label
   */
  public static Degeneration createInstance(String s) {
    ArrayList<Degeneration> all = Degeneration.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Degeneration d = all.get(i);
      if (d.getLabel().equals(s.trim())) {
        return d;
      }
    }
    return null;
  }

  /**
   * Returns the degeneration values.
   * @return The degeneration values.
   */
  public HashMap<String, Double> getDegenerationValues() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the degeneration values applicable to a given analysis model.
   * @param am The analysis model.
   * @return The degeneration values.
   */
  public HashMap<String, Double> getDegenerationValues(AnalysisModel am) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Stores a value into the degeneration map.
   * @param key The key of the map
   * @param d The value to be stored
   */
  public void setDegenerationValues(String key, double d) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the degeneration values.
   * @return The degeneration values.
   */
  public HashMap<String, Object> getMeshFreeValues() {
    return this.meshFreeValues;
  }

  /**
   * Stores a value into the degeneration map.
   * @param key The key of the map
   * @param obj The value to be stored
   */
  public void addMeshFreeValue(String key, Object obj) {
    meshFreeValues.put(key, obj);
  }

  /**
   * setMeshFreeValues.
   * @param map the map.
   */
  public void setMeshFreeValues(HashMap<String, Object> map) {
    meshFreeValues = map;
  }
  
  public void findSupportDomain() {
    //TODO
  }

  /**
   * Get the name of instance of the degeneration.
   * @param deg The degeneration whose instance is required.
   * @return The name of instance of the degeneration
   */
  public static String getNameOfInstance(Degeneration deg) {
    if (deg instanceof CrossSection) {
      return CrossSection.class.getSimpleName();
    }
    if (deg instanceof UnifiedMicroplaneDegeneration) {
      return UnifiedMicroplaneDegeneration.class.getSimpleName();
    }
    if (deg instanceof MicroplaneDegenerationLeukartVree) {
      return MicroplaneDegenerationLeukartVree.class.getSimpleName();
    }
    if (deg instanceof MicroplaneDegenerationLeukartSimo) {
      return MicroplaneDegenerationLeukartSimo.class.getSimpleName();
    }
    if (deg instanceof MicroplaneDegenerationOzbolt) {
      return MicroplaneDegenerationOzbolt.class.getSimpleName();
    }
    if (deg instanceof PrescribedDegeneration) {
      return PrescribedDegeneration.class.getSimpleName();
    }
    if (deg instanceof Solid) {
      return Solid.class.getSimpleName();
    }
    if (deg instanceof Thickness) {
      return Thickness.class.getSimpleName();
    }
    return null;
  }
  
  /**
   * Gets the vector normal to the discontinuity surface
   * @param s key for the hashmap (DISCONTINUITY_SURFACE)
   * @return the normal vector
   */
  public IVector getDiscontinuitySurface(String s) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Sets the vector normal to the discontinuity surface
   * @param s key for the hashmap (DISCONTINUITY_SURFACE)
   * @param n the normal vector
   */
  public void setDiscontinuitySurface(String s, IVector n) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Gets the determinant of the acoustic tensor associated to this degeneration
   * @param s key for the hashmap (DET_ACOUSTIC)
   * @return the determinant of the acoustic tensor
   */
  public ArrayList<Double> getDetAcousticTensor(String s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Sets the determinant of the acoustic tensor associated to this degeneration
   * @param s key for the hashmap (DET_ACOUSTIC)
   * @param detAcousticTensor the determinant of the acoustic tensor
   */
  public void setDetAcousticTensor(String s, ArrayList<Double> detAcousticTensor) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Returns whether in this degeneration was detected a discontinuity or not
   * @return true if a discontinuity was detected, false if not
   */
  public boolean getDiscontinuity() {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Sets whether in this degeneration was detected a discontinuity or not
   * @param n true if a discontinuity was detected, false if not
   */
  public void setDiscontinuity(boolean n) {
    throw new UnsupportedOperationException("Operation not supported");
  }
}