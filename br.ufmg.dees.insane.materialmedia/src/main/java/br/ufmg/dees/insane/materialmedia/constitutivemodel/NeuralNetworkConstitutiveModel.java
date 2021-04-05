/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.NeuralNetworkPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.machinelearning.NeuralNetworkMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import jep.Interpreter;
import jep.JepException;
import jep.SharedInterpreter;

/**
 * This class represents a neural network-based constitutive model
 * 
 * @author Álefe Freitas Figueiredo
 * @since December, 2020
 */
public class NeuralNetworkConstitutiveModel extends ConstitutiveModel implements Serializable {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  public static final String IVAR = "IVAR";

  public static final String DIVAR = "DIVAR";

  public static final String lStrains = "lStrains";

  public static final String lStresses = "lStresses";

  public static final String pStrains = "pStrains";

  public static final String pStresses = "pStresses";

  public static final String aStrains = "aStrains";

  public static final String aStresses = "aStresses";

  public static final String dStrains = "dStrains";

  public static final String dStresses = "dStresses";

  public NeuralNetworkConstitutiveModel() {
  }

  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    IMatrix aux = am.getDualInternalVariablesOperator(mat.getPs());

    IMatrix cij = new IMatrix(3, 3);

    if (cv.get(NeuralNetworkPrescribedDegeneration.stepCount).equals(0) & cv.get(NeuralNetworkPrescribedDegeneration.iterationCount).equals(0)) {

      cij = mountC(am, mat, cv);
      
      //The stress strain matrix through the multilayer perceptron

      //Calculation of the strain incremental vector

//      IVector dStrains = new IVector(3);
//
//      dStrains.setElement(0, 5e-6);
//      dStrains.setElement(1, -5e-8);
//      dStrains.setElement(2, 0.0);
//     
//      for (int i = 0; i < aux.getNumRow(); i++) {
//
//        ArrayList<Double> elementVariables = new ArrayList<Double>();
//        
//        for (int j=0; j < 12;j++ ) {
//          
//          elementVariables.add(0.0);
//          
//        }
//
//        IVector cj = new IVector(3);
//
//        for (int j = 0; j < aux.getNumCol(); j++) {
//
//          if (i == j) { // delta de kronecker
//
//            cj.setElement(j, 1 * dStrains.getElement(j));
//
//          } else if (i != j) {
//
//            cj.setElement(j, Math.abs(0 * dStrains.getElement(j)));
//
//          }
//
//        }
//
//        elementVariables.add(cj.getElement(0));
//        elementVariables.add(cj.getElement(1));
//        elementVariables.add(cj.getElement(2));
//
//        // Method that call the multilayer perceptron that predicts the
//        // incremental stresses
//
//        ArrayList<ArrayList<Double>> results = new ArrayList<ArrayList<Double>>();
//
//        results = getMlpRegressor(elementVariables);
//
//        IVector dStresses = new IVector(3);
//
//        dStresses.setElement(0, results.get(0).get(0));
//        dStresses.setElement(1, results.get(0).get(1));
//        dStresses.setElement(2, results.get(0).get(2));
//
//        for (int j = 0; j < dStresses.getSize(); j++) {
//
//          if (dStresses.getElement(j) / dStrains.getElement(i) < 25000 & dStrains.getElement(i) != 0.0) {
//
//            cij.setElement(j, i, dStresses.getElement(j) / dStrains.getElement(i));
//
//          } else {
//
//            cij.setElement(j, i, 0.0);
//
//          }
//
//        }
//
//      }
//
//      // Symmetrizing the matrix
//
//      IMatrix cij_t = cij.transpose3();
//      cij.add(cij_t);
//      cij.scale(0.5);

    } else if (!(cv.get(NeuralNetworkPrescribedDegeneration.stepCount).equals(0)) & cv.get(NeuralNetworkPrescribedDegeneration.iterationCount).equals(0)) {

      // The stress strain matrix through the multilayer perceptron

      // Calculation of the strain incremental vector

      IVector dStrains = new IVector(3);

      dStrains.setElement(0, ((IVector) cv.get(Degeneration.IVAR)).getElement(0) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(0));
      dStrains.setElement(1, ((IVector) cv.get(Degeneration.IVAR)).getElement(1) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(1));
      dStrains.setElement(2, ((IVector) cv.get(Degeneration.IVAR)).getElement(2) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(2));

      for (int i = 0; i < aux.getNumRow(); i++) {

        ArrayList<Double> elementVariables = new ArrayList<Double>();

        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStresses)).getElement(0));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStresses)).getElement(1));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStresses)).getElement(2));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(0));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(1));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(2));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.aStresses)).getElement(0));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.aStresses)).getElement(1));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.aStresses)).getElement(2));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.aStrains)).getElement(0));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.aStrains)).getElement(1));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.aStrains)).getElement(2));

        IVector cj = new IVector(3);

        for (int j = 0; j < aux.getNumCol(); j++) {

          if (i == j) { // delta de kronecker

            cj.setElement(j, 1 * dStrains.getElement(j));

          } else if (i != j) {

            cj.setElement(j, Math.abs(0 * dStrains.getElement(j)));

          }

        }

        elementVariables.add(cj.getElement(0));
        elementVariables.add(cj.getElement(1));
        elementVariables.add(cj.getElement(2));

        // Method that call the multilayer perceptron that predicts the
        // incremental stresses

        ArrayList<ArrayList<Double>> results = new ArrayList<ArrayList<Double>>();

        results = getMlpRegressor(elementVariables);

        IVector dStresses = new IVector(3);

        dStresses.setElement(0, results.get(0).get(0));
        dStresses.setElement(1, results.get(0).get(1));
        dStresses.setElement(2, results.get(0).get(2));

        for (int j = 0; j < dStresses.getSize(); j++) {

          if (dStresses.getElement(j) / dStrains.getElement(i) < 25000 & dStrains.getElement(i) != 0.0) {

            cij.setElement(j, i, dStresses.getElement(j) / dStrains.getElement(i));

          } else {

            cij.setElement(j, i, 0.0);

          }

        }

      }

      // Symmetrizing the matrix

      IMatrix cij_t = cij.transpose3();
      cij.add(cij_t);
      cij.scale(0.5);

    } else {

      // The stress strain matrix through the multilayer perceptron

      // Calculation of the strain incremental vector

      IVector dStrains = new IVector(3);

      dStrains.setElement(0, ((IVector) cv.get(Degeneration.IVAR)).getElement(0) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(0));
      dStrains.setElement(1, ((IVector) cv.get(Degeneration.IVAR)).getElement(1) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(1));
      dStrains.setElement(2, ((IVector) cv.get(Degeneration.IVAR)).getElement(2) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(2));

      for (int i = 0; i < aux.getNumRow(); i++) {

        ArrayList<Double> elementVariables = new ArrayList<Double>();

        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStresses)).getElement(0));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStresses)).getElement(1));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStresses)).getElement(2));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(0));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(1));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(2));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStresses)).getElement(0));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStresses)).getElement(1));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStresses)).getElement(2));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(0));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(1));
        elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(2));

        IVector cj = new IVector(3);

        for (int j = 0; j < aux.getNumCol(); j++) {

          if (i == j) { // delta de kronecker

            cj.setElement(j, 1 * dStrains.getElement(j));

          } else if (i != j) {

            cj.setElement(j, Math.abs(0 * dStrains.getElement(j)));

          }

        }

        elementVariables.add(cj.getElement(0));
        elementVariables.add(cj.getElement(1));
        elementVariables.add(cj.getElement(2));

        // Method that call the multilayer perceptron that predicts the
        // incremental stresses

        ArrayList<ArrayList<Double>> results = new ArrayList<ArrayList<Double>>();

        results = getMlpRegressor(elementVariables);

        IVector dStresses = new IVector(3);

        dStresses.setElement(0, results.get(0).get(0));
        dStresses.setElement(1, results.get(0).get(1));
        dStresses.setElement(2, results.get(0).get(2));

        for (int j = 0; j < dStresses.getSize(); j++) {

          if (Math.abs(dStresses.getElement(j) / dStrains.getElement(i)) < 25000 & dStrains.getElement(i) != 0.0) {

            cij.setElement(j, i, dStresses.getElement(j) / dStrains.getElement(i));

          } else {

            cij.setElement(j, i, 0.0);

          }

        }

      }

      // Symmetrizing the matrix

      IMatrix cij_t = cij.transpose3();
      cij.add(cij_t);
      cij.scale(0.5);

    }

    return cij;

  }

  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {

    IMatrix cij = new IMatrix(3, 3);

    String analysisModel;
    analysisModel = am.getLabel();

    double e0 = (Double) mat.getMaterialValues(NeuralNetworkMaterial.E0);
    double v = (Double) mat.getMaterialValues(NeuralNetworkMaterial.POISSON);

    // Initiating the secant stress-strain matrix

    if (analysisModel.equals("PlaneStress")) {

      double k = e0 / (1 - Math.pow(v, 2));

      cij.setElement(0, 0, 1);
      cij.setElement(0, 1, v);
      cij.setElement(0, 2, 0);
      cij.setElement(1, 0, v);
      cij.setElement(1, 1, 1);
      cij.setElement(1, 2, 0);
      cij.setElement(2, 0, 0);
      cij.setElement(2, 1, 0);
      cij.setElement(2, 2, (1 - v) / 2);

      cij.scale(k);

    } else if (analysisModel.equals("PlaneStrain")) {

      double k = e0 / ((1 + v) * (1 - 2 * v));

      cij.setElement(0, 0, 1 - v);
      cij.setElement(0, 1, v);
      cij.setElement(0, 2, 0);
      cij.setElement(1, 0, v);
      cij.setElement(1, 1, 1 - v);
      cij.setElement(1, 2, 0);
      cij.setElement(2, 0, 0);
      cij.setElement(2, 1, 0);
      cij.setElement(2, 2, (1 - 2 * v) / 2);

      cij.scale(k);

    }

    return cij;
  }

  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {

    IMatrix Cs = new IMatrix();

    return Cs;

  }

  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    ArrayList<Double> elementVariables = new ArrayList<Double>();

    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStresses)).getElement(0));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStresses)).getElement(1));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStresses)).getElement(2));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(0));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(1));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(2));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStresses)).getElement(0));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStresses)).getElement(1));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStresses)).getElement(2));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(0));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(1));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.pStrains)).getElement(2));

    IVector dStrains = new IVector(3);

    for (int i = 0; i < dStrains.getSize(); i++) {

      dStrains.setElement(i, (e.getElement(i) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(i)));

      elementVariables.add(dStrains.getElement(i));

    }
    

    // Method that call the multilayer perceptron that predicts the
    // incremental stresses

    ArrayList<ArrayList<Double>> results = new ArrayList<ArrayList<Double>>();

    results = getMlpRegressor(elementVariables);

    IVector dStresses = new IVector(3);

    dStresses.setElement(0, results.get(0).get(0));
    dStresses.setElement(1, results.get(0).get(1));
    dStresses.setElement(2, results.get(0).get(2));

    IVector stresses = new IVector(3);

    for (int i = 0; i < stresses.getSize(); i++) {

      stresses.setElement(i, dStresses.getElement(i) + ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStresses)).getElement(i));

    }

    return stresses;
  }

  public static ArrayList<ArrayList<Double>> getMlpRegressor(ArrayList<Double> elementVariables) throws JepException {

    ArrayList<ArrayList<Double>> dStresses = new ArrayList<ArrayList<Double>>();

    try (Interpreter interp = new SharedInterpreter()) {

      interp.runScript("src/pythoncodes/mlpRegressor.py");
      interp.runScript("src/pythoncodes/getStressPredicted.py");
      interp.set("java_features", elementVariables);
      interp.runScript("src/pythoncodes/getResults.py");

      dStresses = interp.getValue("dStresses", elementVariables.getClass());

    }

    return dStresses;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    cv.put(NeuralNetworkPrescribedDegeneration.stepCount, -1);
    cv.put(NeuralNetworkPrescribedDegeneration.iterationCount, 0);
    cv.put(DIVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(IVAR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(lStresses, new IVector(am.getNumberOfInternalVariables()));
    previous.put(lStrains, new IVector(am.getNumberOfInternalVariables()));
    previous.put(pStresses, new IVector(am.getNumberOfInternalVariables()));
    previous.put(pStrains, new IVector(am.getNumberOfInternalVariables()));
    previous.put(aStresses, new IVector(am.getNumberOfInternalVariables()));
    previous.put(aStrains, new IVector(am.getNumberOfInternalVariables()));

  }

  /**
   * The constitutive model updates the state of its owner's variables after
   * each step.
   * 
   * @param previous A map with the previous constitutive variables
   * @param cv A map with the real constitutive variables
   */

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {

    cv.put(NeuralNetworkPrescribedDegeneration.stepCount, ((int) cv.get(NeuralNetworkPrescribedDegeneration.stepCount)) + 1);
    previous.put(NeuralNetworkConstitutiveModel.aStresses, previous.get(NeuralNetworkConstitutiveModel.pStresses));
    previous.put(NeuralNetworkConstitutiveModel.aStrains, previous.get(NeuralNetworkConstitutiveModel.pStrains));
    previous.put(NeuralNetworkConstitutiveModel.pStresses, previous.get(NeuralNetworkConstitutiveModel.lStresses));
    previous.put(NeuralNetworkConstitutiveModel.pStrains, previous.get(NeuralNetworkConstitutiveModel.lStrains));
    previous.put(NeuralNetworkConstitutiveModel.lStresses, cv.get(Degeneration.DIVAR));
    previous.put(NeuralNetworkConstitutiveModel.lStrains, cv.get(Degeneration.IVAR));

  }

  @Override
  public String getLabel() {
    return "NeuralNetworkConstitutiveModel";
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  public int getNumberOfVariables() {
    return 1;
  }

  public int getNumberOfPreviousVariables() {
    return 1;
  }

}
