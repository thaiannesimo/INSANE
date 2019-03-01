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

import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UcmMultipleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.localizationanalysis.CartesianParametrization;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

public class LocalizationAnalysislDataManager extends ModelDataManager {

  private boolean isActive = false;
  
  /**
   * The constructor of this class..
   */
  public LocalizationAnalysislDataManager() {

  }

  public LocalizationAnalysislDataManager(Model model) {
    this.setModel(model);
  }

  /**
   * Initialize.
   */
  public void init() {

  }

  public void compute() {
    // checking strain localization
    ListIterator<Element> it_elem = this.getModel().getElementsList().listIterator();
    while (it_elem.hasNext()) {
      Element elm = it_elem.next();
      ListIterator<Degeneration> it_degen = elm.getDegenerations().listIterator();
      while (it_degen.hasNext()) {
        Degeneration degen = it_degen.next();
        Material mat = degen.getMaterial();
        AnalysisModel am = degen.getRepresentation().getAnalysisModel();
        HashMap<Object, Object> cv = degen.getRepresentation().getConstitutiveVariables();
        UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) degen.getRepresentation().getCm();
        UnifiedConstitutiveModelFilter cm_filter = ((UnifiedConstitutiveModel) degen.getRepresentation().getCm()).getFilter();

        Tensor secantOperator = cm_filter.getSecantTensor(am, mat, cv);

        // ajustes para fissuração distribuída em modelos planos
        double g12 = secantOperator.getValue(1, 2, 1, 2);
        secantOperator.setValue(1, 2, 1, 2, g12);
        secantOperator.setValue(1, 2, 2, 1, g12);
        secantOperator.setValue(2, 1, 1, 2, g12);
        secantOperator.setValue(2, 1, 2, 1, g12);

        // termos energeticamente inativos para dano isotrópico em modelos
        // planos
        double a = secantOperator.getValue(1, 1, 1, 1);
        double b = secantOperator.getValue(1, 1, 2, 2);
        double c = secantOperator.getValue(1, 2, 1, 2);
        secantOperator.setValue(3, 3, 3, 3, a);
        secantOperator.setValue(1, 1, 3, 3, b);
        secantOperator.setValue(2, 2, 3, 3, b);
        secantOperator.setValue(3, 3, 1, 1, b);
        secantOperator.setValue(3, 3, 2, 2, b);
        secantOperator.setValue(1, 3, 1, 3, c);
        secantOperator.setValue(1, 3, 3, 1, c);
        secantOperator.setValue(2, 3, 2, 3, c);
        secantOperator.setValue(2, 3, 3, 2, c);
        secantOperator.setValue(3, 1, 1, 3, c);
        secantOperator.setValue(3, 1, 3, 1, c);
        secantOperator.setValue(3, 2, 2, 3, c);
        secantOperator.setValue(3, 2, 3, 2, c);

        /*
         * IMatrix ct = degen.mountCt(); boolean incipientWeakDiscontinuity2 =
         * am.checksStrainLocalization(ct);
         */

        Tensor tangentOperator;

        if (cm instanceof UcmMultipleLoadingFunction) {
          Tensor loadingGrad = new Tensor(cm_filter.getLoadingFunctionPotential(am, mat, cv));
          Tensor damageGrad = new Tensor(cm_filter.getInelasticPotential(am, mat, cv));
          Tensor hardSoft = cm_filter.getHardeningSofteningPotential(am, mat, cv);
          Tensor delta = new Tensor(damageGrad.mijvecnkl(loadingGrad));
          Tensor deltaL = new Tensor(hardSoft.nmdotnmijkl(delta));
          tangentOperator = new Tensor(secantOperator.add2(deltaL));
        } else {
          Tensor loadingGrad = new Tensor(cm_filter.getLoadingFunctionPotential(am, mat, cv));
          Tensor damageGrad = new Tensor(cm_filter.getInelasticPotential(am, mat, cv));
          double hardSoft = cm_filter.getHardeningSofteningPotential(am, mat, cv).getElement(0, 0);
          Tensor delta = new Tensor(damageGrad.ijveckl(loadingGrad));
          if (cm_filter instanceof ElastoPlasticConstitutiveModelFilter) {
            if (((Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) == 0.0) {
              tangentOperator = new Tensor(secantOperator);
            } else {
              Tensor aux = delta.scale2(hardSoft);
              Tensor aux1 = secantOperator.add2(aux);
              tangentOperator = new Tensor(aux1);
            }
          } else {
            tangentOperator = new Tensor(secantOperator.add2(delta.scale2(hardSoft)));
          }
        }

        CartesianParametrization cp = new CartesianParametrization();

        boolean incipientWeakDiscontinuity = cp.checkStrainLocalization2(tangentOperator);
        // boolean incipientWeakDiscontinuity =
        // cp.checkPlaneElementOrtiz1987(tangentOperator);
        // boolean incipientWeakDiscontinuity =
        // cp.checkPlaneElement(tangentOperator);
        // boolean incipientWeakDiscontinuity2 =
        // cp.checkPlaneElementAdapted(tangentOperator);

        // degen.setDiscontinuitySurface("DISCONTINUITY_SURFACE", new
        // IVector(3));
        if (incipientWeakDiscontinuity) {
          System.out.println("Localização detectada!!");
          // System.out.println("Passo: "+stepCount);
          System.out.println("Elemento: " + elm.getLabel());
          System.out.println("Ponto de integração: " + degen.getLabel());
          System.out.println("Direção normal à superfície de descontinuidade: " + cp.getSurfaceDirection());
          degen.setDiscontinuitySurface("DISCONTINUITY_SURFACE", cp.getSurfaceDirection());
          // System.out.println("Direção normal à superfície de descontinuidade:
          // "+cp.getAuxDirection());
        }
        /*
         * if(incipientWeakDiscontinuity2) {
         * System.out.println("=====Método Leandro======");
         * System.out.println("Localização detectada!!");
         * System.out.println("Passo: "+stepCount);
         * System.out.println("Elemento: "+elm.getLabel());
         * System.out.println("Ponto de integração: "+degen.getLabel()); }
         */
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