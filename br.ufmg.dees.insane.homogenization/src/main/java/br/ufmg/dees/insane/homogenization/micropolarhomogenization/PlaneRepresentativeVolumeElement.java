package br.ufmg.dees.insane.homogenization.micropolarhomogenization;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

public class PlaneRepresentativeVolumeElement extends RepresentativeVolumeElement {

  public PlaneRepresentativeVolumeElement(FemModel fm) {
    super(fm);
    // TODO Auto-generated constructor stub
  }

  @Override
  public boolean isNodeOnTheBoundary(Node n) {
    boolean verifyer = false;

    if (n.getX() == this.getGreaterX() || n.getX() == this.getSmallerX()
        || n.getY() == this.getGreaterY() || n.getY() == this.getSmallerY()) {
      verifyer = true;
    }

    return verifyer;
  }

  /**
   * Method that sets the displacements on the RVE's contour to represent a state 
   * in which the macroscopic strain E11 is equal to 1. 
   */
  public void assignConstantE11State() {

    DoublePointValues dpv = new DoublePointValues();

    for (int i = 0; i < this.getBoundary().size(); i++) {

      Node n = this.getBoundary().get(i);

      double x = n.getX();

      double u1 = x;
      double u2 = 0.0;

      dpv.addPointValue(u1);
      dpv.addPointValue(u2);

      n.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);          
    }    
  }

  /**
   * Method that sets the displacements on the RVE's contour to represent a state 
   * in which the macroscopic strain E22 is equal to 1. 
   */
  public void assignConstantE22State() {

    DoublePointValues dpv = new DoublePointValues();

    for (int i = 0; i < this.getBoundary().size(); i++) {

      Node n = this.getBoundary().get(i);

      double y = n.getY();

      double u1 = 0;
      double u2 = y;

      dpv.addPointValue(u1);
      dpv.addPointValue(u2);

      n.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);          
    }    
  }

  /**
   * Method that sets the displacements on the RVE's contour to represent a state 
   * in which the symmetric macroscopic strain E12 is equal to 0.5. 
   */
  public void assignConstantSymmetricalE12State() {

    DoublePointValues dpv = new DoublePointValues();

    for (int i = 0; i < this.getBoundary().size(); i++) {

      Node n = this.getBoundary().get(i);

      double x = n.getX();
      double y = n.getY();

      double u1 = y / 2;
      double u2 = x / 2;

      dpv.addPointValue(u1);
      dpv.addPointValue(u2);

      n.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);          
    }    
  }

  /**
   * Method that sets the displacements on the RVE's contour to represent a state 
   * in which the  macroscopic strain K13 is equal to 1. 
   */
  public void assignConstantK13State() {

    DoublePointValues dpv = new DoublePointValues();

    for (int i = 0; i < this.getBoundary().size(); i++) {

      Node n = this.getBoundary().get(i);

      double x = n.getX();
      double y = n.getY();

      double u1 = -x * y;
      double u2 = (1 / 2) * Math.pow(x, 2);

      dpv.addPointValue(u1);
      dpv.addPointValue(u2);

      n.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);          
    }    
  }

  /**
   * Method that sets the displacements on the RVE's contour to represent a state 
   * in which the  macroscopic strain K23 is equal to 1. 
   */
  public void assignConstantK23State() {

    DoublePointValues dpv = new DoublePointValues();

    for (int i = 0; i < this.getBoundary().size(); i++) {

      Node n = this.getBoundary().get(i);

      double x = n.getX();
      double y = n.getY();

      double u1 = (-1 / 2) * Math.pow(y, 2);
      double u2 = (x * y);

      dpv.addPointValue(u1);
      dpv.addPointValue(u2);

      n.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);          
    }    
  }

  /**
   * Method that sets the displacements on the RVE's contour to represent a state 
   * in which the antisymmetric macroscopic strain E12 is equal to 0.05. 
   */
  public void assignConstantAntiSymmetricalE12State() {

    DoublePointValues dpv = new DoublePointValues();

    for (int i = 0; i < this.getBoundary().size(); i++) {

      Node n = this.getBoundary().get(i);

      double x = n.getX();
      double y = n.getY();
      double l = this.getLenght();

      double u1 = (1 / (2 * Math.pow(l, 2))) * (Math.pow(y, 3) - 3 * Math.pow(x, 2) * y); 
      double u2 = (1 / (2 * Math.pow(l, 2))) * (-Math.pow(x, 3) - 3 * Math.pow(y, 2) * x);

      dpv.addPointValue(u1);
      dpv.addPointValue(u2);

      n.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);          
    }    
  }

  /**
   * Method that returns the macroscopic micropolar stress component Sigma11.
   * @return
   * @throws Exception 
   */
  public double getMacroscopicSigma11() throws Exception {
    
    double sum = 0.0;

    for (int i = 0; i < this.getFemModel().getNumberOfElements(); i++) {

      Element e = this.getFemModel().getElementsList().get(i);
      
      AnalysisModel analysisModel = e.getAnalysisModel();   
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

      for (int j = 0; j < e.getDegenerations().size(); i++) {
        
        Degeneration degeneration = e.getDegenerations().get(j);
        
        /*
         * array containing the natural coordinates of the Integration Point
         */
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        double[] cartesianCoord = degeneration.getRepresentation().getCartesianCoords().getCoords();
        
       // IVector shapeFunction = e.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        
        IMatrix derivedShapeFunction = e.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        
        double weight = degeneration.getRepresentation().getWeight();
        
       // double thickness = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        
        double s11 = ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration).getElement(0);
        
        sum += s11 * jac * weight;
        
      }

    }

    double sigma11 = sum / getArea();

    return sigma11;

  }
  
  double getArea() {
    return this.getLenght() * this.getLenght();
  }

}
