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

package br.ufmg.dees.insane.model.mesostructuremodel;

import java.sql.Array;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.Setupable;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This model comprises a FemModel containing degenerations (integration points) with 
 * material properties randomly chose from a list of materials. It seeks to represent 
 * mesoscale material heterogeneity through a random assignment of material properties
 * within the set of integration points of the mesh,respecting a prescribed mixture 
 * proportion. Besides that, it combines local (constitutive) and global (structural) 
 * properties by using a interpolation function based on the so-called 
 * Heterogeneity Index (Indice de Heterogeneidade - IH).
 * This model was developed by Pitangueira (1998).
 *  
 * <p>Reference:
 * 
 * <p>Pitangueira, R. L. S. Mecanica computacional do concreto com inclusao dos
 * efeitos de tamanho e heterogeneidade. PUC-RJ. 1998. 
 * 
 * @author Humberto Monteiro
 *
 */
public class RandomDegenerationPitangueiraModel extends FemModel implements Setupable {

  private static final long serialVersionUID = 1L;
  
  private ArrayList<String> mixtureProportion;
  
  private ArrayList<String> materialLabels;
  
  private ArrayList<String> degenerationLabels;
  
  private double basicCellSize;

  @Override
  public void setUp(Model numericalModel, ModelDataManager dataManager, String numericalTreatType) {
    for (Element element : this.getElementsList()) {
      
    }
    
  }
  
  public void computeHetegoneneityIndex(Element element) {
    

    double ih = basicCellSize;
  }
  
  public double getDegenerationVolume(Element element) {  
    
    return 0.0;
  }

  public ArrayList<String> getMixtureProportion() {
    return mixtureProportion;
  }

  public void setMixtureProportion(ArrayList<String> mixtureProportion) {
    this.mixtureProportion = mixtureProportion;
  }

  public ArrayList<String> getMaterialLabels() {
    return materialLabels;
  }

  public void setMaterialLabels(ArrayList<String> materialLabels) {
    this.materialLabels = materialLabels;
  }

  public ArrayList<String> getDegenerationLabels() {
    return degenerationLabels;
  }

  public void setDegenerationLabels(ArrayList<String> degenerationLabels) {
    this.degenerationLabels = degenerationLabels;
  }

  public double getBasicCellSize() {
    return basicCellSize;
  }

  public void setBasicCellSize(double basicCellSize) {
    this.basicCellSize = basicCellSize;
  }
  

}
