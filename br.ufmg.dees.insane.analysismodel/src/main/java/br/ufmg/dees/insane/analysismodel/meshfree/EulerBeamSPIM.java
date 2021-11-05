package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing an Euler-Bernoulli beam for the smoothing point
 * interpolation method (SPIM)
 * @author Felipe Pereira
 * @since august 2021
 * @version august 2021
 */
public class EulerBeamSPIM extends Beam{
  
  private static final long serialVersionUID = 1L;

  /**
   * Construct a new Euler-Bernoulli (SPIM) beam 
   */
  public EulerBeamSPIM() {

  }
  
  // This method returns the label of this class (EulerBeamSPIM)
  @Override
  public String getLabel() {

    return "EulerBeamSPIM";
  }
  
  @Override
 public int getDominion() {
    return 1;
  }

  /**
   * Defining the matrix B. This matrix is used to create the stiffness matrix
   * of a smoothing domain
   */
  @Override
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shape, IMatrix smoothedShapes, IMatrix coords) {

    // Initialization of the internal variables operator
    IMatrix b = new IMatrix(1, 2 * smoothedShapes.getNumCol());

    for (int i = 0; i < smoothedShapes.getNumCol(); i++) {
      b.setElement(0, (2 * i), smoothedShapes.getElement(0, i));
      b.setElement(0, (2 * i)+1, smoothedShapes.getElement(0, i));//????

      //b.setElement(1, (2 * i) + 1, smoothedShapes.getElement(0, i));

    }

    return b;
  }
 
  //This method receives the GlobalCartesianNodalCoords matrix and returns
  //the LocalCartesianNodalCoords
  @Override
  public IMatrix getLocalCartesianNodalCoordsMatrix(IMatrix cn) {
    return cn;
  }
  
//Returning the terms of the constitutive matrix
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(1, 1);
    //d.setIdentity();
    d.setElement(0, 0, e.getElement(0, 0)); //Getting the Young modulus (E)
    return d;
  }
  
//Returning the terms of the constitutive matrix modified by the geometric properties
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    //IMatrix eAux = new IMatrix(2, 2);
   // eAux.setIdentity();
    e.setElement(0, 0, e.getElement(0, 0) * gps.getInertiaZ()); //E*Iz product 
   // eAux.setElement(1, 1, e.getElement(0, 0) * (gps.getArea()*gps.getFormFactorY())); //G*A*shearfactor product
    return e;
  }
  
  @Override
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords, 
      IVector nodalFieldVariables) {
    return this.getSmoothedInternalVariablesOperator(shapes, smoothedShapes, coords);
  }

  @Override
  public double getMeshfreeIntegrationFactor(IMatrix shape, IMatrix cartesianNodalCoordsMatrix, GeometricProperties gps) {
    return (1.0);
  }
  
  
  /**
   * Getting the labels of the degrees of freedom of this model
   * @return spv degrees of freedom of the model
   */
  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dy");
    spv.addPointValue("Rz");
    return spv;
  }

}
