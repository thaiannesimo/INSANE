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

package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.map.IHashMap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/**
 * A class representing an integration cell for a meshfree model.
 * @author Lapo Gori
 * @since february 2017
 *
 */
public abstract class IntegrationCell {
  
  /**
   * The label of this integration cell.
   */
  private String label;
  
  /**
   * The list of degenerations of this integration cell.
   */
  private ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
  
  /**
   * The incidence of this integration cell, i.e., an list of 
   * ordered nodes.
   */
  private ArrayList<IntegrationCellVertex> incidence = new ArrayList<IntegrationCellVertex>();
  
  /**
   * The Lagrangean shape function associated to this integration cell.
   */
  private Shape shape;
  
  /**
   * The analysis model of this integration cell.
   */
  private AnalysisModel analysisModel;
  
  /**
   * The constitutive model associated to this integration cell.
   */
  private ConstitutiveModel constitutiveModel;
  
  /**
   * The material associated to this integration cell.
   */
  private Material material;
  
  /**
   * A map containing a set of values associated to this integration cell.
   */
  private IHashMap<String, Object> values = new IHashMap<>();
  
  /**
   * The integration domain which this integration cell belongs to.
   */
  private IntegrationDomain integrationDomain;
  
  /**
   * The label used to identify the outward normal of this integration cell; 
   * this is used in combination with PIM model. 
   */
  public static final String OUTWARD_NORMAL = "OUTWARD_NORMAL";

  /**
   * Creates a new empty IntegrationCell object.
   */
  public IntegrationCell() {
    
  }
  
  /**
   * Returns the label of this integration cell.
   * @return the label of this integration cell
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the label of this integration cell.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the list of degenerations of this integration cell.
   * @return the list of degenerations of this integration cell
   */
  public ArrayList<Degeneration> getDegenerations() {
    return degenerations;
  }

  /**
   * Set the list of degenerations of this integration cell.
   * @param degenerations the list of degenerations to set
   */
  public void setDegenerations(ArrayList<Degeneration> degenerations) {
    this.degenerations = degenerations;
  }
  
  /**
   * Add a degeneration to the list.
   * @param dg the degeneration to be added
   */
  public void addDegeneration(Degeneration dg) {
    if (dg instanceof PrescribedDegeneration) {
      try {
        this.getDegenerations().add((Degeneration) ((PrescribedDegeneration) dg).clone());
      } catch (CloneNotSupportedException exception) {
        // TODO Auto-generated catch block
        exception.printStackTrace();
      }
    }
  }

  /**
   * Returns the incidence of this integration cell.
   * @return the incidence of this integration cell
   */
  public ArrayList<IntegrationCellVertex> getIncidence() {
    return incidence;
  }

  /**
   * Set the incidence of this integration cell.
   * @param incidence the incidence to set
   */
  public void setIncidence(ArrayList<IntegrationCellVertex> incidence) {
    this.incidence = incidence;
  }
  
  /**
   * Add a vertex to the incidence of this integration cell.
   * @param vertex the vertex to be added to the incidence
   */
  public void addVertex(IntegrationCellVertex vertex) {
    this.incidence.add(vertex);
  }

  /**
   * Returns the shape function of this integration cell.
   * @return the shape function of this integration cell
   */
  public Shape getShape() {
    return shape;
  }

  /**
   * Set the shape function of this integration cell.
   * @param shape the shape function to set
   */
  public void setShape(Shape shape) {
    this.shape = shape;
  }
  
  /**
   * Returns the analysis model of this integration cell.
   * @return the analisys model of this integration cell
   */
  public AnalysisModel getAnalysisModel() {
    return analysisModel;
  }

  /**
   * Set the analysis model of this integration cell.
   * @param analysisModel the analysis model to set
   */
  public void setAnalysisModel(AnalysisModel analysisModel) {
    this.analysisModel = analysisModel;
  }

  /**
   * Returns the constitutive model of this integration cell.
   * @return the constitutive model of this integration cell
   */
  public ConstitutiveModel getConstitutiveModel() {
    return constitutiveModel;
  }

  /**
   * Set the constitutive model of this integration cell.
   * @param constitutiveModel the constitutive model to set
   */
  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.constitutiveModel = constitutiveModel;
  }

  /**
   * Returns the material associated to this integration cell.
   * @return the material associated to this integration cell
   */
  public Material getMaterial() {
    return material;
  }

  /**
   * Set the material associated to this integration cell.
   * @param material the material to set
   */
  public void setMaterial(Material material) {
    this.material = material;
  }

  /**
   * Returns the set of values associated to this integration cell.
   * @return the values associated to this integration cell
   */
  public IHashMap<String, Object> getValues() {
    return values;
  }

  /**
   * Set the set of values associated to this integration cell.
   * @param values the values to set
   */
  public void setValues(IHashMap<String, Object> values) {
    this.values = values;
  }
  
  /**
   * Add a value to the set of values.
   * @param st the string identifying the value
   * @param obj the value
   */
  public void addValue(String st, Object obj) {
    this.values.put(st, obj);
  }

  /**
   * Returns the integration domain which this integration cell belongs to.
   * @return the integration domain which this integration cell belongs to
   */
  public IntegrationDomain getIntegrationDomain() {
    return integrationDomain;
  }

  /**
   * Set the integration domain which this integration cell belongs to.
   * @param integrationDomain the integration domain to set
   */
  public void setIntegrationDomain(IntegrationDomain integrationDomain) {
    this.integrationDomain = integrationDomain;
  }

  /**
   * Returns the Jacobian of the transformation of 
   * this quadrature domain.
   * @param dg the degeneration at which the Jacobian transformation matrix must be evaluated
   * @return the Jacobian
   */
  public double getJacobianTransformation(Degeneration dg) {
    //The natural coordinates of the degeneration
    double[] point = dg.getRepresentation().getNaturalcoords().toDouble();
    //The cartesian coordinates of the vertices of this quadrilateral integration cell
    IMatrix coords = this.getLocalCartesianVerticesCoordsMatrix();
    //The derived shape functions of this quadrilateral cell
    IMatrix derivedShape = this.getShape().getDerivedShapeFunction(point, coords);
    return this.getAnalysisModel().getJacobianTransformation(derivedShape, coords);
  }
  
  /**
   * Returns the integration factor associated to the coordinate system. 
   * The default value is 1.0; in case of area coordinates for triangular 
   * domains it will be 1/2,  while for volume coordinates in tetrahedral 
   * domains it will be 1/6.
   * @return the integration factor associated to the coordinates system
   */
  public double getCoordIntegrationFactor() {
    return 1.0;
  }

  /**
   * Returns the cartesian coordinates of the vertices of this integration 
   * cell, evaluated in the local coordinates system of the integration cell.
   * @return the cartesian local coordinates of the vertices of this integration cell
   */
  public IMatrix getLocalCartesianVerticesCoordsMatrix() {
    return this.getAnalysisModel().getLocalCartesianNodalCoordsMatrix(
        this.getGlobalCartesianVerticesCoordsMatrix());
  }

  /**
   * Returns the cartesian coordinates of the vertices of this integration cell, 
   * evaluated in the global coordinates system of the model.
   * @return the cartesian coordinates of the vertices of this integration cell
   */
  public IMatrix getGlobalCartesianVerticesCoordsMatrix() {
    IMatrix cN = new IMatrix(this.getIncidence().size(), this.getAnalysisModel().getGeometricDominion());
    ListIterator<IntegrationCellVertex> vertices = this.getIncidence().listIterator();
    IPoint3d vertexPoint;
    int position = 0;
    while (vertices.hasNext()) {
      vertexPoint = vertices.next().getPoint();
      for (int i = 0; i < this.getAnalysisModel().getGeometricDominion(); i++) {
        cN.setElement(position, i, vertexPoint.getCoords()[i]);
      }
      position++;
    }
    return cN;
  }
  
  /**
   * Returns the cartesian coordinates of the informed natural coordinates.
   * @param point the natural coordinates of a point
   * @return the vector containing the cartesian coordinates of the point
   */
  public IVector getCartesianPointCoords(double[] point) {
    IMatrix matrixN = this.getAnalysisModel().getGeometricOperator(this.getShape().getShapeFunction(point, this.getGlobalCartesianVerticesCoordsMatrix()));
    IVector pointCoords = new IVector(matrixN.getNumRow());

    pointCoords.mul(matrixN, this.getCartesianNodalCoordsVector());
    return pointCoords;
  }
  
  /**
   * Returns a vector containing the cartesian coordinates of the vertices of this integration cell.
   * @return the cartesian coordinates of the vertices of this integration cell
   */
  public IVector getCartesianNodalCoordsVector() {
    IVector vCoords = new IVector(3 * this.getIncidence().size());
    ListIterator<IntegrationCellVertex> vertices = incidence.listIterator();
    int j = 0;
    while (vertices.hasNext()) {
      IPoint3d vertexPoint = vertices.next().getPoint();
      for (int i = 0; i < 3; i++) {
        vCoords.setElement(i + j, vertexPoint.getCoords()[i]);
      }
      j = j + 3;
    }
    return (vCoords);
  }
  
  /**
   * Return the transformation matrix of this integration cell. 
   * @param dl a matrix containing the shape functions derivatives
   * @param cn a matrix containing the coordinates of the vertices
   * @return the transfromation matrix
   */
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
    return this.getAnalysisModel().getTransformationMatrix(dl, cn);
  }

  /**
   * Inits the degenerations of this integration cell.
   * @param integrationOrder the integration order of this integration cell
   */
  public abstract void initDegenerations(int[] integrationOrder);
  
  /**
   * Creates the proper number of degenerations inside this integration cell, 
   * based on the informed integration order.
   * @param integrationOrder the integration order of this integration cell
   */
  public void createDegenerations(int[] integrationOrder) {
    
    int dgNumber = integrationOrder[0];
    if (integrationOrder[1] != 0) {
      dgNumber = dgNumber * integrationOrder[1];
    }
    if (integrationOrder[2] != 0) {
      dgNumber = dgNumber * integrationOrder[2];
    }
    for (int i = 1; i < dgNumber; i++) {
      this.addDegeneration(this.getDegenerations().get(0));
    }
    
  }
  
  /**
   * Instance factory for the class IntegrationCell.
   * 
   * @param st the string label of the integration cell to be created
   * @return an instance of an inherited class of IntegrationCell
   */
  public static IntegrationCell createInstance(String st) {
    if (st.equals(UnidimensionalIntCell.class.getSimpleName())) {
    	return new UnidimensionalIntCell();
    }
    if (st.equals(PointIntegrationCell.class.getSimpleName())) {
    	return new PointIntegrationCell();
    }
    if (st.equals(TriangularIntCell.class.getSimpleName())) {
    	return new TriangularIntCell();
    }
    if (st.equals(QuadrilateralIntCell.class.getSimpleName())) {
    	return new QuadrilateralIntCell();
    }
    return null;
  }
  
  /**
   * Initialize the shape function depending on the type of 
   * integration cell and on the number of vertices.
   */
  public abstract void initShape();

  /**
   * Update this integration cell.
   */
  public void update() {
    ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dg = dgs.next();
      dg.update();
    }
  }

  /**
   * Tells the degeneration that the non-linear analysis iteration has ended. Then, the degeneration makes what it is
   * supposed to do (default: does nothing).<br>
   */
  public void setIterationEnd() {
    ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dg = dgs.next();
      dg.setIterationEnd();
    }
  }

}
