/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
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

  public static final String Sxx = "Sxx";

  public static final String Hxx = "Hxx";

  public NeuralNetworkConstitutiveModel() {
  }

  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {

    IMatrix C = new IMatrix();

    return C;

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
    throw new UnsupportedOperationException("Constitutive model not valid!");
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

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    // TODO Auto-generated method stub

  }

  public int getNumberOfVariables() {
    return 1;
  }

  public int getNumberOfPreviousVariables() {
    return 1;
  }

  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    cv.put(Sxx, 0.0);
    previous.put(Hxx, 0.0);

  }

}
