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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.localizationanalysis.CartesianParametrization;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;
import java.util.ListIterator;
import java.util.ArrayList;



public class LocalizationAnalysisDataManager extends ModelDataManager {

  private boolean isActive = false;
  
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
      while (itDegen.hasNext()) {
        Degeneration degen = itDegen.next();
        Material mat = degen.getMaterial();
        AnalysisModel am = degen.getRepresentation().getAnalysisModel();
        HashMap<Object, Object> cv = degen.getRepresentation().getConstitutiveVariables();
        UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) degen.getRepresentation().getCm();
             
        Tensor tangentOperator = cm.mountCtTensor(am, mat, cv);
        
        //// adicionado para imprimir a matriz micromórfica estado plano para testes no matlab
        IMatrix matrix = am.reduceToMatrix(tangentOperator);
        System.out.println(matrix);
        ////

        CartesianParametrization cp = new CartesianParametrization();
        
        ArrayList<Double> detIP = new ArrayList<>();

        //boolean incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator);
        boolean incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator,detIP);
        
        ////// IMPRIME DETERMINANTE CALCULADO
//        if (elm.getLabel().equals("E3")) {
//          if (degen.getLabel().equals("IP-2")) {
//            System.out.println(detIP.get(2)); //0 para parametrização em x, 1 para y e 2 para z
//          }
//        } else {
//          detIP.clear();
//        }
        //////
        
        if (incipientWeakDiscontinuity) {
          System.out.println("Localização detectada!!");
          // System.out.println("Passo: "+stepCount);
          System.out.println("Elemento: " + elm.getLabel());
          System.out.println("Ponto de integração: " + degen.getLabel());
          System.out.println("Direção normal à superfície de descontinuidade: " + cp.getSurfaceDirection());
          degen.setDiscontinuitySurface("DISCONTINUITY_SURFACE", cp.getSurfaceDirection());
          System.out.println("Direção normal à superfície de descontinuidade: "+cp.getAuxDirection());
          
        }
        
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
              }
            }
            
          }
          
        }
        System.out.println(matrixCt);
        //
      }
    }
  }

  public boolean isActive() {
    return isActive;
  }

  public void setActive(boolean isActive) {
    this.isActive = isActive;
  }

}