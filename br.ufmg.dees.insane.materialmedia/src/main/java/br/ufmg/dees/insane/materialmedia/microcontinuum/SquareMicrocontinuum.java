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

package br.ufmg.dees.insane.materialmedia.microcontinuum;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MaterialKeys;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a square microcontinuum (RVE) assigned to the material particle.
 * @author Leandro Lopes
 * @since 16/03/2019, last modified March 2019
 */
public class SquareMicrocontinuum extends Microcontinuum {

  private static final long serialVersionUID = 1L;
  
  /** The external description of this microcontinuum. */
  public static final String DESCRIPTION = "Square";
  
  /** The vertices coordinates of this "square" microcontinuum. */
  IVector cVertices = new IVector(8);
  
  /** The (micro)degeneration list of this microcontinuum. */
  private final ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
  
  /**
   * Constructs a square microcontinuum (RVE).
   */
  public SquareMicrocontinuum() {
    
  }
  
  /**
   * Constructs a square microcontinuum (RVE) and its (micro)degenerations.
   * 
   * @param dgnMacro The (macro)degeneration that contains this microcontinuum.
   * @param integrationOrder The number of (micro)degenations (integration points) in each direction.
   */  
  public SquareMicrocontinuum(Degeneration dgnMacro, int integrationOrder) {
    
    double lch = dgnMacro.getMaterial().getMaterialValues(MaterialKeys.L_CH);
    
    cVertices.setElement(0, -0.5 * lch);
    cVertices.setElement(1, -0.5 * lch);
    cVertices.setElement(2,  0.5 * lch);
    cVertices.setElement(3, -0.5 * lch);
    cVertices.setElement(4,  0.5 * lch);
    cVertices.setElement(5,  0.5 * lch);
    cVertices.setElement(6, -0.5 * lch);
    cVertices.setElement(7,  0.5 * lch);
    
    double thickness = ((PrescribedDegeneration) dgnMacro).getThickness();
    Material material = ((PrescribedDegeneration) dgnMacro).getMaterial();
    
    String analysisModelLabel = dgnMacro.getRepresentation().getAnalysisModel().getLabel();
    int beginIndex = MicromorphicMedia.class.getSimpleName().length();
    int endIndex = analysisModelLabel.length();   
    AnalysisModel analysisModel = AnalysisModel.createInstance(analysisModelLabel.substring(beginIndex, endIndex));
    
    ConstitutiveModel constModel = dgnMacro.getRepresentation().getCm();
    
    int dgNumber = integrationOrder * integrationOrder;
    for (int i = 0; i < dgNumber; i++) {
      PrescribedDegeneration dgn = new PrescribedDegeneration();
      dgn.setThickness(thickness);
      dgn.setMaterial(material);
      this.getDegenerations().add(dgn);
    }
    
    int k = 1;
    IntegrationPoint ip = new GaussPoint();
    for (int i = 0; i < integrationOrder; i++) {
      for (int j = 0; j < integrationOrder; j++) {
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getCoord(integrationOrder - 1, i));
        nc.setCsi2(ip.getCoord(integrationOrder - 1, j));
        representation.setNaturalcoords(nc);
        representation.setWeight(ip.getWeight(integrationOrder - 1, i) * ip.getWeight(integrationOrder - 1, j));
        representation.setAnalysisModel(analysisModel);
        representation.setCm(constModel);
        (this.getDegenerations().get(k - 1)).setRepresentation(representation);
        (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
        k++;
      }
    }
    
    ListIterator<Degeneration> dgs = this.degenerations.listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    
  }

  /**
   * Return the (micro)degeneration list of this microcontinuum.
   * @return degenerations The (micro)degeneration list of this microcontinuum.
   */
  public ArrayList<Degeneration> getDegenerations() {
    return degenerations;
  }
  
}
