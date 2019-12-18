/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de
 * Engenharia Departamento de Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website :
 * http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 2 of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 * 
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 59 Temple
 * Place - Suite 330, Boston, MA 02111-1307, USA.
 */


package br.ufmg.dees.insane.homogenization.micropolarhomogenization;

import br.ufmg.dees.insane.model.meshfreemodel.topology.NodalDistributionStrategy;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.NonConformMeshMultiphaseElementTreatTypeSetuper;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.parser.combinations.Combinable;

public class MicropolarHomogenizationManager {

  private String distributionType;
  private double rveSize;
  private double subdivisionSize;
  
  
  private ParticleDataManager pdm; //Lida com a distribuição das partículas
  
  /*
   * Associa pontos de integração com propriedades de partículas ou da matriz
   */
  private NonConformMeshMultiphaseElementTreatTypeSetuper setuper; //herda de HeterogeneitySetuper
  
  /*
   * Classe que cria a HEDS
   * Utilizar a herdeira, RandonDistribution no construtor.
   */
  private NodalDistributionStrategy rd;
  
  private RepresentativeVolumeElement rve;
  
  /*
   * Tranforma a HEDS em um fem model
   * Instanciar, no construtor para PlaneStaticAnalisys 
   */
  private Combinable comb;
  
  /**
   * Class Constructor.
   * @param distributionType particles distribution type.
   * @param rveSize RVE's size
   * @param subSize subdivison size.
   */
  public MicropolarHomogenizationManager(String distributionType, double rveSize, double subSize) {
    
    this.distributionType = distributionType;
    this.rveSize = rveSize;
    this.subdivisionSize = subSize;
    
    
    
  }
  
}
