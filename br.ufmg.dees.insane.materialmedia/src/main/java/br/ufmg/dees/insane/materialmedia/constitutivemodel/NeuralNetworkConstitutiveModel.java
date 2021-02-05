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

  public NeuralNetworkConstitutiveModel() {
  }

  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    this.check(am, mat);

    // Setar em cada vetor o HashMap

    IMatrix aux = am.getDualInternalVariablesOperator(mat.getPs());
    
    //Calculation of the strain incremental vector

    IVector dStrains = new IVector(3);

    dStrains.setElement(0, ((IVector) cv.get(NeuralNetworkConstitutiveModel.IVAR)).getElement(0) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(0));
    dStrains.setElement(0, ((IVector) cv.get(NeuralNetworkConstitutiveModel.IVAR)).getElement(1) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(1));
    dStrains.setElement(0, ((IVector) cv.get(NeuralNetworkConstitutiveModel.IVAR)).getElement(2) - ((IVector) previous.get(NeuralNetworkConstitutiveModel.lStrains)).getElement(2));
    
    // Inicializando a matriz constitutiva tangente

    IMatrix Cij = new IMatrix(6, 6);

    for (int i = 0; i < aux.getNumRow(); i++) {

      for (int j = 0; j < aux.getNumCol(); j++) {

      }

    }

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

      IVector Cj = new IVector(3);

      IVector dStresses = new IVector(3);

      for (int j = 0; j < aux.getNumCol(); j++) {

        if (i == j) { // delta de kronecker

          Cj.setElement(j, 1 * dStrains.getElement(j));

        } else if (i != j) {

          Cj.setElement(j, 0 * dStrains.getElement(j));

        }

        elementVariables.add(Cj.getElement(0));
        elementVariables.add(Cj.getElement(1));
        elementVariables.add(Cj.getElement(2));

        // Chamar a rede neural
        // Retornar um vetor com os acréscimos de tensão no vetor dStresses

        Cij.setElement(0, i, dStresses.getElement(0) / dStrains.getElement(i));
        Cij.setElement(1, i, dStresses.getElement(1) / dStrains.getElement(i));
        Cij.setElement(2, i, dStresses.getElement(2) / dStrains.getElement(i));

      }

    }

    return Cij;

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

    IVector stresses = new IVector(3);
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
    
    for (int i = 0; i < stresses.getSize(); i++) {

      stresses.setElement(i, dStresses.getElement(i) - ((IVector) cv.get(NeuralNetworkConstitutiveModel.DIVAR)).getElement(i));
      
    }
    
    return stresses;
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

    previous.put(NeuralNetworkConstitutiveModel.pStresses, cv.get(NeuralNetworkConstitutiveModel.lStresses));
    previous.put(NeuralNetworkConstitutiveModel.pStrains, cv.get(NeuralNetworkConstitutiveModel.lStrains));
    previous.put(NeuralNetworkConstitutiveModel.lStresses, cv.get(NeuralNetworkConstitutiveModel.DIVAR));
    previous.put(NeuralNetworkConstitutiveModel.lStrains, cv.get(NeuralNetworkConstitutiveModel.IVAR));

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

  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    cv.put(DIVAR, 0.0);
    cv.put(IVAR, 0.0);
    previous.put(lStresses, 0.0);
    previous.put(lStrains, 0.0);
    previous.put(pStresses, 0.0);
    previous.put(pStrains, 0.0);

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

}
