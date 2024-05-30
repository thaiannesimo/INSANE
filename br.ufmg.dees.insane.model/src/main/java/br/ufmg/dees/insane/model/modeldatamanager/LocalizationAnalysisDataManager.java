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
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.ListIterator;



public class LocalizationAnalysisDataManager extends ModelDataManager {

  private boolean isActive = false;
  private HashSet<Element> elementList;
  
  /**
   * The constructor of this class.
   */
  public LocalizationAnalysisDataManager() {

  }

  public LocalizationAnalysisDataManager(Model model) {
    this.setModel(model);
    this.elementList = new HashSet<Element>();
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

        CartesianParametrization cp = new CartesianParametrization();

        boolean incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator);
        if (incipientWeakDiscontinuity) {
          //System.out.println("Localização detectada!!");
          //System.out.println("Passo: " + stepCount);
          //System.out.println("Elemento: " + elm.getLabel());
          //System.out.println("Ponto de integração: " + degen.getLabel());
          //System.out.println("Direção normal à superfície de descontinuidade: " + cp.getSurfaceDirection());
          degen.setDiscontinuitySurface("DISCONTINUITY_SURFACE", cp.getSurfaceDirection());
          //System.out.println("Direção normal à superfície de descontinuidade: " + cp.getAuxDirection());
          if(elm.getShape() instanceof T3) {
            this.elementList.add(elm);
          }
        }
      }
    }
  }

  /**
   * Verify if strain localization occurs in somewhere and ends the method.
   * @return boolean informing if strain localization occurs
   * @throws Exception
   */
  public boolean strainLocalizationHappens() throws Exception {
    boolean aux = false;
    ListIterator<Element> itElem = this.getModel().getElementsList().listIterator();
    while (itElem.hasNext() && !aux) {
      Element elm = itElem.next();
      ListIterator<Degeneration> itDegen = elm.getDegenerations().listIterator();
      while (itDegen.hasNext()) {
        Degeneration degen = itDegen.next();
        Material mat = degen.getMaterial();
        AnalysisModel am = degen.getRepresentation().getAnalysisModel();
        HashMap<Object, Object> cv = degen.getRepresentation().getConstitutiveVariables();
        UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) degen.getRepresentation().getCm();
        Tensor tangentOperator = cm.mountCtTensor(am, mat, cv);
        CartesianParametrization cp = new CartesianParametrization();
        boolean incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator);
        if (incipientWeakDiscontinuity) {
          if(elm.getShape() instanceof T3) {
            this.elementList.add(elm);
            aux = true;
          }
        }
      }
    }
    return aux;
  }

  public boolean isActive() {
    return isActive;
  }

  public void setActive(boolean isActive) {
    this.isActive = isActive;
  }

  /**
   * Get the list of elements that presented strain localization.
   * @return HashSet of the elements
   */
  public HashSet<Element> getElementList() {
    return elementList;
  }

  /**
   * Set the list of elements that presented strain localization.
   * @param elementList HashSet of the elements
   */
  public void setElementList(HashSet<Element> elementList) {
    this.elementList = elementList;
  }
}