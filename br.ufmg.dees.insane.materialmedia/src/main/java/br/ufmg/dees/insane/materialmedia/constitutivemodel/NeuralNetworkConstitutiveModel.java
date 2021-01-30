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

  public static final String CStrains = "CStrains";

  public static final String CStresses = "CStresses";

  public static final String HStrains = "HStrains";

  public static final String HStresses = "HStresses";

  public static final String DStrains = "DStrains";

  public static final String DStresses = "DStresses";

  public NeuralNetworkConstitutiveModel() {
  }

  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    this.check(am, mat);

    IMatrix aux = am.getDualInternalVariablesOperator(mat.getPs());

    IVector dStrains = new IVector(3);

    dStrains.setElement(0, ((IVector) cv.get(NeuralNetworkConstitutiveModel.DStrains)).getElement(0));
    dStrains.setElement(1, ((IVector) cv.get(NeuralNetworkConstitutiveModel.DStrains)).getElement(1));
    dStrains.setElement(2, ((IVector) cv.get(NeuralNetworkConstitutiveModel.DStrains)).getElement(2));

    // Inicializando a matriz constitutiva tangente

    IMatrix Cij = new IMatrix(6, 6);

    for (int i = 0; i < aux.getNumRow(); i++) {

      for (int j = 0; j < aux.getNumCol(); j++) {

      }

    }

    // Loop para montar o vetor Cj da matriz Cij

    for (int i = 0; i < aux.getNumRow(); i++) {

      ArrayList<Double> elementVariables = new ArrayList<Double>();

      elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStresses)).getElement(0));
      elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStresses)).getElement(1));
      elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStresses)).getElement(2));
      elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStrains)).getElement(0));
      elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStrains)).getElement(1));
      elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStrains)).getElement(2));
      elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStresses)).getElement(0));
      elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStresses)).getElement(1));
      elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStresses)).getElement(2));
      elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStrains)).getElement(0));
      elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStrains)).getElement(1));
      elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStrains)).getElement(2));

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

  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {

    IMatrix Ct = new IMatrix();

    return Ct;
  }

  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {

    IMatrix Cs = new IMatrix();

    return Cs;

  }

  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    IVector NStresses = new IVector(3);

    ArrayList<Double> elementVariables = new ArrayList<Double>();

    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStresses)).getElement(0));
    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStresses)).getElement(1));
    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStresses)).getElement(2));
    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStrains)).getElement(0));
    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStrains)).getElement(1));
    elementVariables.add(((IVector) cv.get(NeuralNetworkConstitutiveModel.CStrains)).getElement(2));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStresses)).getElement(0));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStresses)).getElement(1));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStresses)).getElement(2));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStrains)).getElement(0));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStrains)).getElement(1));
    elementVariables.add(((IVector) previous.get(NeuralNetworkConstitutiveModel.HStrains)).getElement(2));

    IVector DStrains = new IVector(3);
    IVector CStrains = new IVector(3);
    
    CStrains.set((IVector) cv.get(NeuralNetworkConstitutiveModel.CStrains));
    
    for (int i = 0; i < DStrains.getSize(); i++ ) {
      
      DStrains.setElement(i, e.getElement(i) - CStrains.getElement(i) );
      
    }
    
    
    // Chamar a rede neural
    // Retornar um vetor com os acréscimos de tensão no vetor dStresses

    // Fazer um método para updae das variáveis

    return NStresses;
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    
    previous.put(NeuralNetworkConstitutiveModel.HStresses, cv.get(NeuralNetworkConstitutiveModel.CStresses));
    previous.put(NeuralNetworkConstitutiveModel.HStrains, cv.get(NeuralNetworkConstitutiveModel.CStrains));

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

    cv.put(CStresses, 0.0);
    cv.put(CStrains, 0.0);
    previous.put(HStresses, 0.0);
    previous.put(HStrains, 0.0);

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
