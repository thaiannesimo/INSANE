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
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;
import java.util.ListIterator;

public class PlaneRepresentativeVolumeElement extends RepresentativeVolumeElement {

  /**
   * Constructor.
   * @param fm FEM Model.
   */
  public PlaneRepresentativeVolumeElement(FemModel fm) {
    super(fm);

    //Setting the IVector with the macroscopic strain components
    this.getMacroscopicStrainComponents().setElement(0, 1);
    this.getMacroscopicStrainComponents().setElement(1, 1);
    this.getMacroscopicStrainComponents().setElement(2, 0.5);
    this.getMacroscopicStrainComponents().setElement(3, (1 / this.getLenght()));
    this.getMacroscopicStrainComponents().setElement(4, (1 / this.getLenght()));
    this.getMacroscopicStrainComponents().setElement(5, 0.05);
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

  @Override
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
      double e11 = this.getMacroscopicStrainComponents().getElement(0);

      double u1 = e11 * x;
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
      double e22 = this.getMacroscopicStrainComponents().getElement(1);

      double u1 = 0;
      double u2 = e22 * y;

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
      double e12 = this.getMacroscopicStrainComponents().getElement(2);

      double u1 = e12 * y;
      double u2 = e12 * x;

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
      double k13 = this.getMacroscopicStrainComponents().getElement(3);

      double u1 = -k13 * x * y;
      double u2 = k13 * (1.0 / 2.0) * x * x;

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
      double k23 = this.getMacroscopicStrainComponents().getElement(4);

      double u1 = k23 * - (1.0 / 2.0) * Math.pow(y, 2);
      double u2 = k23 * (x * y);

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
      double e12antiSym = this.getMacroscopicStrainComponents().getElement(5);
      double l = this.getLenght();

      double u1 = e12antiSym * 10 * (1.0 / (Math.pow(l, 2))) * (Math.pow(y, 3) - 3 * Math.pow(x, 2) * y); 
      double u2 = e12antiSym * 10 * (1.0 / (Math.pow(l, 2))) * (-Math.pow(x, 3) + 3 * Math.pow(y, 2) * x);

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

    //Strain Energy per Unit Volume (Strain Energy Density)
    double defEnergy = 0.0;

    ListIterator<Element> elements = this.getFemModel().getElementsList().listIterator();

    //Percorrendo elemento a elemento do modelo
    while (elements.hasNext()) {

      Element e = elements.next();

      AnalysisModel analysisModel = e.getAnalysisModel();

      //Matrix containing the element's nodal coordinates matrix.
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

      ListIterator<Degeneration> degenerations = e.getDegenerations().listIterator();

      //Percorrendo as degenerações de um elemento específico
      while (degenerations.hasNext()) {

        Degeneration degeneration = degenerations.next();

        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        IVector shapeFunction = e.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = e.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();

        double s11 = ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration).getElement(0);
        double s22 = ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration).getElement(1);
        double s12 = ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration).getElement(2);    

        sigma11 += s11 * jac * weight * intFactor * coeff;
        sigma22 += s22 * jac * weight * intFactor * coeff;

        sigmaSym12 += s12 * jac * weight * intFactor * coeff;

        double[] cartesianCoords = degeneration.getRepresentation().getCartesianCoords().getCoords();

        double x = cartesianCoords[0];
        double y = cartesianCoords[1];

        mu13 += (-s11 * y) * jac * weight * intFactor * coeff;
        mu23 += (s22 * x) * jac * weight * intFactor * coeff;

        sigmaAssym12 += (x * y * (s22 - s11) + s12 * (y * y - x * x)) * jac * weight * intFactor * coeff;

        double e11 = ((ParametricElement) e).getDegenerationInternalVariables(degeneration).getElement(0);
        double e22 = ((ParametricElement) e).getDegenerationInternalVariables(degeneration).getElement(1);
        double e12 = ((ParametricElement) e).getDegenerationInternalVariables(degeneration).getElement(2);

        defEnergy += s11 * e11 + s22 * e22 + s12 * e12; 
      }

    }

    sigma11 = sigma11 / getArea();
    sigma22 = sigma22 / getArea();
    sigmaSym12 = sigmaSym12 / getArea();
    mu13 = mu13 / getArea();
    mu23 = mu23 / getArea();
    sigmaAssym12 = (30.0 / (Math.pow(this.getLenght(), 2) * getArea())) * sigmaAssym12;


    ArrayList<Double> stresses = new ArrayList<>();
    stresses.add(sigma11);
    stresses.add(sigma22);
    stresses.add(sigmaSym12);
    stresses.add(mu13);
    stresses.add(mu23);
    stresses.add(sigmaAssym12);
    stresses.add(defEnergy);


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
        System.out.println("Solving state: " + (i + 1) + "/6");
        solution.execute();
        System.out.println("SUCCESS");

        //*********************************************************************************
        // Comment our uncomment the line below in order to generate (or not) the XML files
        // related to the states 1 to 6
        //*********************************************************************************

        //*********************************************************************************
        super.writeFemModelToXml(this.getFemModel(), i);
        //*********************************************************************************
        for (int j = 0; j < 6; j++) {
          constMatrix.addElement(j, i, getMacroscopicStresses().get(j));  
        }

        this.resetBoundary();

      }

      /*
       * Columns need adjusting since the macroscopic 
       * strain components used may have been non-unitary.
       */

      for (int j = 0; j < 6; j++) {

        for (int i = 0; i < 6; i++) {

          double multiplier = 1.0 / (this.getMacroscopicStrainComponents().getElement(i)); 

          constMatrix.setElement(j, i, multiplier * constMatrix.getElement(j, i));        
        }
      } 
    } catch (Exception e1) {
      // TODO Auto-generated catch block
      e1.printStackTrace();
    }   
    return constMatrix;
  }
}