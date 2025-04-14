/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.localizationanalysis.CartesianParametrization;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;
import java.util.ListIterator;
import java.util.ArrayList;

/**
 * Class representing the data manager for the localization analysis based on the analysis of the acoustic tensor
 * @author Lucas Fioresi, Roque Pitangueira, Pamela Reges, Leandro Lopes
 * @since March 2019, last modified January 2025
 */
public class LocalizationAnalysisDataManager extends ModelDataManager {

  private boolean isActive = false;
  
  private CartesianParametrization cp;
  
  /**
   * The constructor of this class.
   */
  public LocalizationAnalysisDataManager() {

  }

  public LocalizationAnalysisDataManager(Model model) {
    this.setModel(model);
  }

  /**
   * Initialize.
   */
  public void init() {

  }

  @Override
  public void compute() throws Exception {
    // checking strain localization
    ListIterator<Element> itElem = this.getModel().getElementsList().listIterator();
    while (itElem.hasNext()) {
      Element elm = itElem.next();
      ListIterator<Degeneration> itDegen = elm.getDegenerations().listIterator();
      
//      ArrayList<Double> detCurrent = new ArrayList<>();
//      ArrayList<Double> detLast = new ArrayList<>();
//      detLast.add(0, 0.0);
//      detLast.add(1, 0.0);
//      detLast.add(2, 0.0);
      
      //System.out.println("Elemento: " + elm.getLabel());
      
      while (itDegen.hasNext()) {
        Degeneration degen = itDegen.next();
        Material mat = degen.getMaterial();
        AnalysisModel am = degen.getRepresentation().getAnalysisModel();
        HashMap<Object, Object> cv = degen.getRepresentation().getConstitutiveVariables();
        UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) degen.getRepresentation().getCm();
        
        Tensor tangentOperator = cm.mountCtTensor(am, mat, cv);
        Tensor tangentOperatorB = null;
        
        cp = new CartesianParametrization();
        boolean incipientWeakDiscontinuity;
        
        ArrayList<Double> detCurrent = new ArrayList<>();
        ArrayList<Double> detLast = degen.getDetAcousticTensor("detAcoustic");
        
        // apenas para impressão de C
//        IMatrix matrixC = null;
        //
            
        //boolean incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator);
        if (am instanceof MicromorphicMedia) {
          
          // apenas para impressão de C
//          matrixC = am.reduceToMatrix(tangentOperator);
          //
          
          //Inserido para estudo do tensor constitutivo B
          int[] aux1 = {4,4,4,4};
          int[] aux2 = {6,6,6,6};
          
          tangentOperatorB = tangentOperator.getSubTensor(aux1,aux2);
          
//          incipientWeakDiscontinuity = cp.checkStrainLocalizationMicromorphic(tangentOperator,detCurrent,detLast);
          
          incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperatorB,detCurrent);
          
          //detLast.set(0, detCurrent.get(0));
          //detLast.set(1, detCurrent.get(1));
          //detLast.set(2, detCurrent.get(2));
        } else {
          incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator,detCurrent);
        }

        
        //// IMPRIME DETERMINANTE CALCULADO
        if (elm.getLabel().equals("E2")) {
//          System.out.println("Elemento: " + elm.getLabel());
          //System.out.println("Determinante: " + detCurrent);
//          System.out.println("Ponto de integração: " + degen.getLabel());
          if (degen.getLabel().equals("IP-1")) {
            System.out.println(detCurrent.get(0)); //0 para parametrização em x, 1 para y e 2 para z
//            System.out.println(detCurrent.get(1));
//            System.out.println(detCurrent.get(2));
            
          }
        //} else {
          //detCurrent.clear();
        }
        ////
   
        if (incipientWeakDiscontinuity) {
          System.out.println("Localização detectada!!");
//          System.out.println(detCurrent.get(0));
//          System.out.println(detCurrent.get(1));
//          System.out.println(detCurrent.get(2));
          System.out.println(detCurrent);
//           System.out.println("Passo: "+stepCount);
          System.out.println("Elemento: " + elm.getLabel());
          System.out.println("Ponto de integração: " + degen.getLabel());
          System.out.println("Direção normal à superfície de descontinuidade (tensor acústico): " + cp.getSurfaceDirection());
          degen.setDiscontinuitySurface("DISCONTINUITY_SURFACE", cp.getSurfaceDirection());
          //System.out.println("Direção normal à superfície de descontinuidade: "+cp.getAuxDirection());
          
          // Teste com valores principais de deformação para obtenção da direção da descontinuidade
//          IMatrix e;
//          if (am instanceof MicromorphicMedia) {           
//            e = elm.getPointSymDisplacementGradient(degen);
//            //System.out.println(e);
//          } else {
//            IVector eVec = elm.getPointInternalVariables(degen);
//            e = elm.getAnalysisModel().getActiveInternalVariablesTensor(eVec);
//            //System.out.println(e);
//          }
//            
//            IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(e);
//            IMatrix eigenvalues = ievd.getD();
//            IMatrix eigenvectors = ievd.getV();
//            IPoint3d discontinuityDirection;
//            if (eigenvalues.getElement(0, 0) >= eigenvalues.getElement(1, 1)) {
//              discontinuityDirection = new IPoint3d(eigenvectors.getRowInVectorForm(1).toDoubleArray());
//            } else {
//              discontinuityDirection = new IPoint3d(eigenvectors.getRowInVectorForm(0).toDoubleArray());
//            }
//            
//            System.out.println("Direção da descontinuidade (valores principais): "+discontinuityDirection.toVector());
          
          
        }
        
        detCurrent.clear();  
        
        //ADICIONADO PARA IMPRIMIR O TENSOR CONSTITUTIVO CLASSICO PARA TESTES NO MATLAB
        IMatrix matrixCt = new IMatrix(9, 9);
        int row = 0;
        int column = 0;
        
        for (int i = 1; i <= 3; i++) {
          
          for (int j = 1; j <= 3; j++) {
            
            for (int k = 1; k <= 3; k++) {
              
              for (int l = 1; l <= 3; l++) {
                
             // set row 
                if (i == 1 && j == 1) {

                  row = 0;

                } else if (i == 1 && j == 2) {

                  row = 1;

                } else if (i == 1 && j == 3) {

                  row = 2;

                } else if (i == 2 && j == 1) {

                  row = 3;

                } else if (i == 2 && j == 2) {
                  
                  row = 4;
                  
                } else if (i == 2 && j == 3) {
                  
                  row = 5;
                  
                } else if (i == 3 && j == 1) {
                  
                  row = 6;
                  
                } else if (i == 3 && j == 2) {
                  
                  row = 7;
                  
                } else if (i == 3 && j == 3) {
                  
                  row = 8;
                  
                }
                
             // set column 
                if (k == 1 && l == 1) {

                  column = 0;

                } else if (k == 1 && l == 2) {

                  column = 1;

                } else if (k == 1 && l == 3) {

                  column = 2;

                } else if (k == 2 && l == 1) {

                  column = 3;

                } else if (k == 2 && l == 2) {
                  
                  column = 4;
                  
                } else if (k == 2 && l == 3) {
                  
                  column = 5;
                  
                } else if (k == 3 && l == 1) {
                  
                  column = 6;
                  
                } else if (k == 3 && l == 2) {
                  
                  column = 7;
                  
                } else if (k == 3 && l == 3) {
                  
                  column = 8;
                  
                }
                matrixCt.setElement(row, column, tangentOperator.getValue(i, j, k, l));
//                matrixCt.setElement(row, column, tangentOperatorB.getValue(i, j, k, l)); 
              }
            }
            
          }
          
        }
        
        //CÁLCULO DO DETERMINANTE DO TENSOR ACÚSTICO PELA VARREDURA DO ÂNGULO PARA ANÁLISES
          //define a normal para determinante minimo por meio de varredura
//        if (elm.getLabel().equals("E2")) {
//          int step = 5;
//          double detQMin = Math.pow(10, 30);
//          double detQMax = 0;
//          double beta = 0; // Ângulo fixo (avaliar em um plano)
//          double alphaInicial = 0;
//          double alphaFinal = 180;
//          int aux = 0;
//          int aux2 = (int) ((alphaFinal - alphaInicial) / step) + 1;
//          IVector alphas = new IVector(aux2);
//          IVector determinantes = new IVector(aux2);
//          double[] nMin = new double[3];
//
//          for (int index = 0, alpha = (int) alphaInicial; alpha <= alphaFinal; alpha += step, index++) {
//            double[] n = {
//                Math.sin(Math.toRadians(alpha)) * Math.cos(Math.toRadians(beta)),
//                Math.cos(Math.toRadians(alpha)),
//                Math.sin(Math.toRadians(alpha)) * Math.sin(Math.toRadians(beta))
//            };
//
//            // Multiplica a normal pelo tensor constitutivo, obtendo o tensor acústico
//            
//          //TENSOR A and CLASSICAL TENSOR
////            IMatrix acousticTensor = new IMatrix(3,3); 
////            for (int j = 0; j < 3; j++) {
////              for (int k = 0; k < 3; k++) {
////                for (int i = 0; i < 3; i++) {
////                  for (int l = 0; l < 3; l++) {
////                    double aux3  = n[i] * tangentOperator.getValue(i+1, j+1, k+1, l+1) * n[l]; 
////                    acousticTensor.addElement(j, k, aux3);
////                  }
////                }
////              }
////            }
//            
//            //TENSOR B
////            IMatrix acousticTensor = new IMatrix(3,3); 
////            for (int j = 0; j < 3; j++) {
////              for (int k = 0; k < 3; k++) {
////                for (int i = 0; i < 3; i++) {
////                  for (int l = 0; l < 3; l++) {
////                    double aux3  = n[i] * tangentOperator.getValue(i+4, j+4, k+4, l+4) * n[l]; 
////                    acousticTensor.addElement(j, k, aux3);
////                  }
////                }
////              }
////            }
//                        
//
//            // Calcula o determinante do tensor acústico
//            double detLu = acousticTensor.determinantLu();
//            
//            alphas.setElement(aux, alpha);
//            determinantes.setElement(aux, detLu);
//            aux++;
//            
//            if (detLu < detQMin) {
//              detQMin = detLu;
//              nMin = n.clone();
//          } else if (detLu > detQMax) {
//              detQMax = detLu;
//          }
//            
//          }
//          System.out.println(alphas);
//          System.out.println(determinantes);
//          System.out.println(detQMin);
//          System.out.println(nMin[0] + "," + nMin[1] + "," + nMin[2]);
//        }
        
        //

        
        
//        if (elm.getLabel().equals("E2")) {
          //if (incipientWeakDiscontinuity) {
//            System.out.println(matrixCt);
//            System.out.println(tangentOperator);
//          System.out.println(matrixC);
//
//            }
//          }
      }
    }
  }
  
  public boolean computeForDegeneration(Degeneration degen) throws Exception {
    // checking strain localization
    Material mat = degen.getMaterial();
    AnalysisModel am = degen.getRepresentation().getAnalysisModel();
    HashMap<Object, Object> cv = degen.getRepresentation().getConstitutiveVariables();
    UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) degen.getRepresentation().getCm();

    Tensor tangentOperator = cm.mountCtTensor(am, mat, cv);
    
    Tensor tangentOperatorB = null;

    CartesianParametrization cp = new CartesianParametrization();

    ArrayList<Double> detIP = new ArrayList<>();
    
    ArrayList<Double> detCurrent = new ArrayList<>();
    ArrayList<Double> detLast = degen.getDetAcousticTensor("detAcoustic");

    //boolean incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator);
    boolean incipientWeakDiscontinuity;
    
    if (am instanceof MicromorphicMedia) {
      
      /////////////////////////////////
      // nucleação pela mudança do determinante do tensor acústico relacionado ao tensor constitutivo A
//      incipientWeakDiscontinuity = cp.checkStrainLocalizationMicromorphic(tangentOperator,detCurrent,detLast);
//
//      detLast.set(0, detCurrent.get(0));
//      detLast.set(1, detCurrent.get(1));
//      detLast.set(2, detCurrent.get(2));
      /////////////////////////////////
      
      //Inserido para estudo do tensor constitutivo B
      int[] aux1 = {4,4,4,4};
      int[] aux2 = {6,6,6,6};

      tangentOperatorB = tangentOperator.getSubTensor(aux1,aux2);

      incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperatorB,detCurrent);
      /////////////////////////////////
      
    } else {
      incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator,detCurrent);
    }
    
//    System.out.println("Determinante: " + detCurrent);

    if (incipientWeakDiscontinuity) {
      System.out.println("Localização detectada!!");
      // System.out.println("Passo: "+stepCount);
      //System.out.println("Elemento: " + elm.getLabel());
      System.out.println("Ponto de integração: " + degen.getLabel());
      System.out.println("Direção normal à superfície de descontinuidade: " + cp.getSurfaceDirection());
      degen.setDiscontinuitySurface("DISCONTINUITY_SURFACE", cp.getSurfaceDirection());
      degen.setDiscontinuity(true);
      //System.out.println("Direção normal à superfície de descontinuidade 2: "+cp.getAuxDirection());

    }
    
    this.setCp(cp);
    
    detCurrent.clear();

    return incipientWeakDiscontinuity;
  }
    
  

  public boolean isActive() {
    return isActive;
  }

  public void setActive(boolean isActive) {
    this.isActive = isActive;
  }

  public CartesianParametrization getCp() {
    return cp;
  }

  public void setCp(CartesianParametrization cp) {
    this.cp = cp;
  }

}