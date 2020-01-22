package br.ufmg.dees.insane.homogenization.micropolarhomogenization;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;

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

  public void assignState(int i) {
    switch (i) {
      case 0:
        this.assignE11State();
        break;
      case 1:
        this.assignAntiSymmetricalE12State();
        //TODO
      default:
        break;
    }
  }
  
  /**
   * Method that sets the displacements on the RVE's contour to represent a state 
   * in which the macroscopic strain E11 is equal to 1. 
   */
  public void assignE11State() {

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
  public void assignE22State() {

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
  public void assignSymmetricalE12State() {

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
  public void assignK13State() {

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
  public void assignK23State() {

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
  public void assignAntiSymmetricalE12State() {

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
   * Method that returns the macroscopic micropolar stress components organized on an ArrayList.
   * @return
   */
  public ArrayList<Double> getMacroscopicStresses() throws Exception {


    double sigma11 = 0.0;
    double sigma22 = 0.0;
    double sigmaSym12 = 0.0;
    double mu13 = 0.0;
    double mu23 = 0.0;
    double sigmaAssym12 = 0.0;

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


        // IVector shapeFunction = e.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        IMatrix derivedShapeFunction = e.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        double weight = degeneration.getRepresentation().getWeight();

        // double thickness = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());

        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);



        double s11 = ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration).getElement(0);
        double s22 = ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration).getElement(1);
        double s12 = ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration).getElement(2);

        sigma11 += s11 * jac * weight;
        sigma22 += s22 * jac * weight;

        sigmaSym12 += s12 * jac * weight;

        double[] cartesianCoords = degeneration.getRepresentation().getCartesianCoords().getCoords();

        double x = cartesianCoords[0];
        double y = cartesianCoords[1];

        mu13 += (-s11 * y) * jac * weight;
        mu23 += (s22 * y) * jac * weight;

        sigmaAssym12 += (x * y * (s22 - s11) + s12 * (y * y - x * x)) * jac * weight;       
      }

    }

    sigma11 = sigma11 / getArea();
    sigma22 = sigma22 / getArea();
    sigmaSym12 = sigmaSym12 / getArea();
    mu13 = mu13 / getArea();
    mu23 = (30 / Math.pow(this.getLenght(), 2)) * mu23 / getArea();


    ArrayList<Double> stresses = new ArrayList<>();
    stresses.add(sigma11);
    stresses.add(sigma22);
    stresses.add(sigmaSym12);
    stresses.add(mu13);
    stresses.add(mu23);
    stresses.add(sigmaAssym12);


    return stresses;

  }

  double getArea() {
    return this.getLenght() * this.getLenght();
  }

  @Override
  public IMatrix getConstitutiveMatrix() {

    IMatrix constMatrix = new IMatrix(6,6);

    LoadCombination lc = new LoadCombination();
    lc.setLabel("lc1");

    Assembler a = new FemAssemblerSparse();
    a.setModel(this.getFemModel());

    Solution solution = new SteadyState();
    solution.setAssembler(a);
    solution.setLoadCombination(lc);



    try {
      this.assignE11State();
      solution.execute();
      constMatrix.addElement(0, 0, getMacroscopicStresses().get(0));
      constMatrix.addElement(1, 0, getMacroscopicStresses().get(1));
      constMatrix.addElement(2, 0, getMacroscopicStresses().get(2));    
      //TODO Fill the rest of the column

      this.assignE22State();
      solution.execute();
      constMatrix.addElement(0, 1, getMacroscopicStresses().get(0));



    } catch (Exception e1) {
      // TODO Auto-generated catch block
      e1.printStackTrace();
    }   
      return constMatrix;

  }
}
