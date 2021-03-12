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

package br.ufmg.dees.insane.model.gfemmodel.model;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.modeldatamanager.DataManagerElementNeighborhood;

/**
 * Class representing a GFEM for discrete crack modelling.
 * @author Samuel Silva Penna
 * @since March 2021
 */
public class GFemModelDiscreteCrack extends GFemModel {

  private static final long serialVersionUID = 1L;
  
  
  private DataManagerElementNeighborhood manager;
  
 
  /** This FemModel's discontinuity by GFEM list. */
  private final ArrayList<DiscontinuityByGfem> discontinuities = new ArrayList<DiscontinuityByGfem>();
  private final ArrayList<CrackGrowthByGfem> discontinuities1 = new ArrayList<CrackGrowthByGfem>();

  /** DiscontinuityType. */
  private String discontinuityType;

  /**
   * Variable that sets if nucleation phenomena, introduction and propagation of cracks must be evaluated during the
   * analysis.
   */
  private boolean withCrackPropagation = false;

  /**
   * Variable that sets, in the case of nucleation and crack propagation, if only one crack will be nucleated.
   */
  private boolean onlyOneCrack = false;

  public GFemModelDiscreteCrack() {
    
  }
 
  
  /**
   * Method responsible for evaluating the cracks propagation.
   */
  private void evaluateCracksPropagation() {
    for (int i = 0; i < discontinuities.size(); i++) {
      discontinuities.get(i).update();
    }
  }

  /**
   * Method responsible for evaluating the cracks nucleation phenomenon.
   */
  private void evaluateCracksNucleation() {
    ListIterator<Element> elements = this.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element elm = elements.next();
      if (!elm.isSplit()) {
        if (elm.checksStrainLocalization()) {
          this.discontinuities.add(new DiscontinuityByGfem("D" + (discontinuities.size() + 1), this, elm));
          if (onlyOneCrack) {
            break;
          }
        }
      }
    }
  }

  public String getDiscontinuityType() {
    return discontinuityType;
  }

  public void setDiscontinuityType(String discontinuityType) {
    this.discontinuityType = discontinuityType;
    // this.element.setDiscontinuityType(discontinuityType);
  }

  /**
   * Returns the discontinuities.
   * @return the discontinuities
   */
  public ArrayList<DiscontinuityByGfem> getDiscontinuities() {
    return discontinuities;
  }

  /**
   * Returns the discontinuities1.
   * @return the discontinuities1
   */
  public ArrayList<CrackGrowthByGfem> getDiscontinuities1() {
    return discontinuities1;
  }

  /**
   * setWithCrackPropagation.
   * @param withCrackPropagation the withCrackPropagation to set
   */
  public void setWithCrackPropagation(boolean withCrackPropagation) {
    this.withCrackPropagation = withCrackPropagation;
  }

  /**
   * isWithCrackPropagation.
   * @return the withCrackPropagation
   */
  public boolean isWithCrackPropagation() {
    return withCrackPropagation;
  }

  /**
   * setOnlyOneCrack.
   * @param onlyOneCrack the onlyOneCrack to set
   */
  public void setOnlyOneCrack(boolean onlyOneCrack) {
    this.onlyOneCrack = onlyOneCrack;
  }

  /**
   * isOnlyOneCrack.
   * @return the onlyOneCrack
   */
  public boolean isOnlyOneCrack() {
    return onlyOneCrack;
  }
  
  
  public void init() {
    super.init();
    
    //deve criar a estrutura de adjacencias das arestas, que pode ser via datamanager e elemento
    
    
  }
  
  public void update() throws Exception {
    super.update();
    if (withCrackPropagation) {
      this.evaluateCracksPropagation();
      if (!onlyOneCrack) {
        this.evaluateCracksNucleation();
      } else if (this.discontinuities.size() == 0) {
        this.evaluateCracksNucleation();
      }
    }
  }
  

}