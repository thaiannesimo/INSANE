/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class represents a neural network-based constitutive model
 * 
 * @author Álefe Freitas Figueiredo
 * @since December, 2020
 */
public class NeuralNetworkConstitutiveModel extends ConstitutiveModel implements Serializable {

  // Estudar quais variáveis irão entrar e quais precisam sair desses método
  // No MLP em python, eu entro no método com as variáveis Element e Regressor
  // Element é a matriz do elemento com o estado atual de tensões e deformações,
  // o
  // estado anterior, e o incremento de deformações
  // Regressor é o MLP treinado.
  // Aqui, precisarei entrar com a variável Element, direto do INSANE. Ver ainda
  // como fazer para o Regressor ser chamado lá no python.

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

  public static final String dStrains = "dStrains";

  public static final String dStresses = "dStresses";
  
  public static final String stepCount = "stepCount";
  
  public static final String iterationCount = "iterationCount";
  
  public int step = 0;
  
  public int iteration = 0;

  public NeuralNetworkConstitutiveModel() {
  }

  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    this.check(am, mat);
    
    //Calculation of the strain incremental vector

    IVector dStrains = new IVector(3);

    dStrains.setElement(0, ((IVector) cv.get(NeuralNetworkConstitutiveModel.IVAR)).getElement(0) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(0));
    dStrains.setElement(0, ((IVector) cv.get(NeuralNetworkConstitutiveModel.IVAR)).getElement(1) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(1));
    dStrains.setElement(0, ((IVector) cv.get(NeuralNetworkConstitutiveModel.IVAR)).getElement(2) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(2));
    
    IMatrix aux = am.getDualInternalVariablesOperator(mat.getPs());
    
    IMatrix cij = new IMatrix(6, 6);
    
    String analysisModel;
    analysisModel = am.getLabel();
    
    if (step==0 & iteration ==0)
      
    // Inicializando a matriz constitutiva tangente
      if (analysisModel.equals("PlaneStress")) {
        
        double k;

        cij.setElement(0, 0, 0);
        cij.setElement(0, 1, 0);
        cij.setElement(0, 2, 0);
        cij.setElement(1, 0, 0);
        cij.setElement(1, 1, 0);
        cij.setElement(1, 2, 0);
        cij.setElement(2, 0, 0);
        cij.setElement(2, 1, 0);
        cij.setElement(2, 2, 0);

      } else if (analysisModel.equals("PlaneStrain")) {
        
      }

    
    else {

    // Loop para montar o vetor Cj da matriz Cij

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

      IVector dStresses = new IVector(3);

      for (int j = 0; j < aux.getNumCol(); j++) {

        if (i == j) { // delta de kronecker

          cj.setElement(j, 1 * dStrains.getElement(j));

        } else if (i != j) {

          cj.setElement(j, 0 * dStrains.getElement(j));

        }

        elementVariables.add(cj.getElement(0));
        elementVariables.add(cj.getElement(1));
        elementVariables.add(cj.getElement(2));

        // Chamar a rede neural
        // Retornar um vetor com os acréscimos de tensão no vetor dStresses

        cij.setElement(0, i, dStresses.getElement(0) / dStrains.getElement(i));
        cij.setElement(1, i, dStresses.getElement(1) / dStrains.getElement(i));
        cij.setElement(2, i, dStresses.getElement(2) / dStrains.getElement(i));

      }

    }
    
    }
    
    return cij;

  }

  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {

    IMatrix Ct = new IMatrix();

    return Ct;
  }

  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {

    IMatrix Cs = new IMatrix();

    return Cs;

  }

  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    IVector dStresses = new IVector(3);

    ArrayList<Double> elementVariables = new ArrayList<Double>();

    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.DIVAR)).getElement(0));
    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.DIVAR)).getElement(1));
    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.DIVAR)).getElement(2));
    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.IVAR)).getElement(0));
    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.IVAR)).getElement(1));
    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.IVAR)).getElement(2));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStresses)).getElement(0));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStresses)).getElement(1));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStresses)).getElement(2));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(0));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(1));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(2));

    IVector dStrains = new IVector(3);

    for (int i = 0; i < dStrains.getSize(); i++) {

      dStrains.setElement(i, e.getElement(i) - ((IVector) cv.get(NeuralNetworkConstitutiveModel.IVAR)).getElement(i));

      elementVariables.add(dStrains.getElement(i));
      
    }
    
    // Chamar a rede neural
    // Retornar um vetor com os acréscimos de tensão no vetor dStresses
    
    IVector stresses = new IVector(3);
    
    for (int i = 0; i < stresses.getSize(); i++) {

      stresses.setElement(i, dStresses.getElement(i) - ((IVector) cv.get(NeuralNetworkConstitutiveModel.DIVAR)).getElement(i));
      
    }
    
    return stresses;
  }
  
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    setStep(0);
    setIteration(0);
    cv.put(DIVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(IVAR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(lStresses, new IVector(am.getNumberOfInternalVariables()));
    previous.put(lStrains, new IVector(am.getNumberOfInternalVariables()));
    previous.put(pStresses, new IVector(am.getNumberOfInternalVariables()));
    previous.put(pStrains, new IVector(am.getNumberOfInternalVariables()));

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

    step++;
    
    previous.put(NeuralNetworkConstitutiveModel.pStresses, cv.get(NeuralNetworkConstitutiveModel.lStresses));
    previous.put(NeuralNetworkConstitutiveModel.pStrains, cv.get(NeuralNetworkConstitutiveModel.lStrains));
    previous.put(NeuralNetworkConstitutiveModel.lStresses, cv.get(NeuralNetworkConstitutiveModel.DIVAR));
    previous.put(NeuralNetworkConstitutiveModel.lStrains, cv.get(NeuralNetworkConstitutiveModel.IVAR));
    
    setStep(step);
    setIteration(0);
    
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

  /**
   * Checks the AnalysisModel and Material of the constitutiveModel owner, and
   * throws the exception, if necessary.
   * 
   * @param am The AnalysisModel to check.
   * @param mat The Material to check.
   * @throws Exception An Exception can be thrown
   */
  public void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    }
  }
  
  public int getStep() {
    return step;
  }
  
  public void setStep(int step) {
    this.step = step;
  }
  
  public int getIteration() {
    return iteration;
  }
  
  public void setIteration(int iteration) {
    this.iteration = iteration;
    
  }


}
