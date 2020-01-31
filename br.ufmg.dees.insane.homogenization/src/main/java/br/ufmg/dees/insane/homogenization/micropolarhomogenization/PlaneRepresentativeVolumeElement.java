package br.ufmg.dees.insane.homogenization.micropolarhomogenization;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.linearalgebra.solver.SuiteSparse;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.io.File;
import java.util.ArrayList;
import java.util.ListIterator;

public class PlaneRepresentativeVolumeElement extends RepresentativeVolumeElement {

  public PlaneRepresentativeVolumeElement(FemModel fm) {
    super(fm);
    // TODO Auto-generated constructor stub
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.homogenization.micropolarhomogenization.RepresentativeVolumeElement#getConstitutiveMatrixLabels()
   */
  @Override
  public ArrayList<String> getConstitutiveMatrixLabels() {
    ArrayList<String> labels = new ArrayList<String>();
    labels.add("C11");
    labels.add("C12");
    labels.add("C13");
    labels.add("C14");
    labels.add("C15");
    labels.add("C16");

    labels.add("C21");
    labels.add("C22");
    labels.add("C23");
    labels.add("C24");
    labels.add("C25");
    labels.add("C26");

    labels.add("C31");
    labels.add("C32");
    labels.add("C33");
    labels.add("C34");
    labels.add("C35");
    labels.add("C36");

    labels.add("C41");
    labels.add("C42");
    labels.add("C43");
    labels.add("C44");
    labels.add("C45");
    labels.add("C46");

    labels.add("C51");
    labels.add("C52");
    labels.add("C53");
    labels.add("C54");
    labels.add("C55");
    labels.add("C56");

    labels.add("C61");
    labels.add("C62");
    labels.add("C63");
    labels.add("C64");
    labels.add("C65");
    labels.add("C66");

    return labels;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.homogenization.micropolarhomogenization.RepresentativeVolumeElement#getNumberOfStrainComponents()
   */
  @Override
  public int getNumberOfStrainComponents() {
    return 6;
  }

  @Override
  public boolean isNodeOnTheBoundary(Node n) {

    boolean verifyer = false;
    double tolerance = 0.00000001;

    if (Math.abs(n.getX() - this.getGreaterX()) <= tolerance || Math.abs(n.getY() - this.getGreaterY()) <= tolerance
        || Math.abs(n.getX() - this.getSmallerX()) <= tolerance || Math.abs(n.getY() - this.getSmallerY()) <= tolerance) {
      verifyer = true;

    }

    return verifyer;
  }

  /**
   * Method that returns the RVE to its original state.
   */
  public void resetBoundary() {

    for (int i = 0; i < this.getBoundary().size(); i++) {

      DoublePointValues dpv = new DoublePointValues();
      dpv.addPointValue(0.0);
      dpv.addPointValue(0.0);

      Node n = this.getBoundary().get(i);

      n.setNodeValues(Node.STATE_VARIABLE, dpv);          
    }       
  }

  /** Method that assigns an specific strain state to the RVE.
   * 
   * 
   */
  public void assignState(int i) {
    switch (i) {
      case 0:
        this.assignE11State();
        break;
      case 1:
        this.assignE22State();
        break;
      case 2:
        this.assignSymmetricalE12State();
        break;
      case 3:
        this.assignK13State();
        break;
      case 4:
        this.assignK23State();
        break;
      case 5:
        this.assignAntiSymmetricalE12State();
        break;
      default:
        break;
    }
  }

  /**
   * Method that sets the displacements on the RVE's contour to represent a state 
   * in which the macroscopic strain E11 is equal to 1. 
   */
  public void assignE11State() {

    for (int i = 0; i < this.getBoundary().size(); i++) {

      DoublePointValues dpv = new DoublePointValues();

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

    for (int i = 0; i < this.getBoundary().size(); i++) {

      Node n = this.getBoundary().get(i);
      
      double y = n.getY();

      double u1 = 0;
      double u2 = y;
   
      DoublePointValues dpv = new DoublePointValues();
      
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

    for (int i = 0; i < this.getBoundary().size(); i++) {

      Node n = this.getBoundary().get(i);

      double x = n.getX();
      double y = n.getY();

      double u1 = y / 2;
      double u2 = x / 2;

      DoublePointValues dpv = new DoublePointValues();
      
      dpv.addPointValue(u1);
      dpv.addPointValue(u2);

      n.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);          
    }    
  }


  /**
   * Method that sets the displacements on the RVE's contour to represent a state 
   * in which the  macroscopic strain K13 is equal to 0.005. 
   */
  public void assignK13State() {

    for (int i = 0; i < this.getBoundary().size(); i++) {

      DoublePointValues dpv = new DoublePointValues();

      Node n = this.getBoundary().get(i);

      double x = n.getX();
      double y = n.getY();

      double u1 = - 0.005 * x * y;
      double u2 = 0.005 * 0.5 * x * x;

      dpv.addPointValue(u1);
      dpv.addPointValue(u2);

      n.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);          
    }    
  }

  /**
   * Method that sets the displacements on the RVE's contour to represent a state 
   * in which the  macroscopic strain K23 is equal to 0.005. 
   */
  public void assignK23State() {

    for (int i = 0; i < this.getBoundary().size(); i++) {

      DoublePointValues dpv = new DoublePointValues();

      Node n = this.getBoundary().get(i);

      double x = n.getX();
      double y = n.getY();

      double u1 = 0.005 * - 0.5 * Math.pow(y, 2);
      double u2 = 0.005 * (x * y);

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

    for (int i = 0; i < this.getBoundary().size(); i++) {

      DoublePointValues dpv = new DoublePointValues();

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

    ListIterator<Element> elements = this.getFemModel().getElementsList().listIterator();
    while (elements.hasNext()) {

      Element e = elements.next();

      AnalysisModel analysisModel = e.getAnalysisModel();   
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

      ListIterator<Degeneration> degenerations = e.getDegenerations().listIterator();
      while (degenerations.hasNext()) {

        Degeneration degeneration = degenerations.next();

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

    ////////////////////////////////////////////////////////
    //Necessary for the XML 
    //   ConstantFunction scalarFunction = new ConstantFunction();
    //   scalarFunction.setAmplitude(1.0);
    //    
    //   FemLoading femLoading = new FemLoading();
    //   femLoading.setLabel("load");
    //   DoublePointValues pointValues = new DoublePointValues();
    //   pointValues.addPointValue(0.0);
    //   pointValues.addPointValue(0.0);
    //   femLoading.setNodalValues(this.getFemModel().getNode("1"), pointValues);
    //   this.getFemModel().add(femLoading);
    //    
    //   Loading loading = new Loading();
    //   loading.setId("load");
    //    
    //   LoadCase loadCase = new LoadCase("loadCase1");
    //   loadCase.setIsIncremental(false);
    //   loadCase.setScalarFunction(scalarFunction);
    //   loadCase.setLoading(loading);
    ////////////////////////////////////////////////////

    LoadCombination lc = new LoadCombination();
    lc.setLabel("lc1");
    //lc.add(loadCase);
    this.getFemModel().add(lc);

    Assembler a = new FemAssemblerSparse();
    a.setModel(this.getFemModel());

    Solution solution = new SteadyState();
    solution.setSolverType(SolverType.SuiteSparse);
    solution.setAssembler(a);
    solution.setLoadCombination(lc);

    try {

      for (int i = 0; i < 6; i++) {
        this.assignState(i);
        System.out.println("Solving state: " + (i + 1) + " of 6");
        solution.execute();
        System.out.println("SUCCESS");

        super.writeFemModelToXml(this.getFemModel(), i);

        for (int j = 0; j < 6; j++) {
          constMatrix.addElement(j, i, getMacroscopicStresses().get(j));  
        }

        this.resetBoundary();

      }

      /*
       * Column 3 needs adjusting since the macroscopic strain E(12)
       * imposed to obtain their components was equal to 0,5.
       */

      for (int i = 0; i < 6; i++) {

        constMatrix.setElement(i, 2, 2 * constMatrix.getElement(i, 2));       
      }

      /*
       * Column 6 also needs adjusting since the macroscopic strain E<12>
       * imposed to obtain their components was equal to 0,05.
       */

      for (int i = 0; i < 6; i++) {

        constMatrix.setElement(i, 5, 20 * constMatrix.getElement(i, 2));       
      }

    } catch (Exception e1) {
      // TODO Auto-generated catch block
      e1.printStackTrace();
    }   
    return constMatrix;

  }
}
