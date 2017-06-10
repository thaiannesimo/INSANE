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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.mesostructuremodel.setupper.Setupable;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Model which encapsulates the information of some particle distribution 
 * that represents the mesostructure of a generic particulate material and 
 * the numerical method model to handle the particles and solve the problem. 
 * 
 * @author Humberto Monteiro
 * 
 */
public class MesostructureModel extends Model {
  
  /** The numerical model to be used to solve the problem. */
  private Model numericalModel;
  
  /** The class responsible to setup numericalModel with the particle information. */
  private Setupable setupper;
  
  /** The data manager. */
  private ParticleDataManager dataManager;
  
  /** The default constructor. */
  public MesostructureModel() {

  }
    
  /**
   * Boots up this model; the class who manages the particle information is 
   * activated, all the ('real') numerical model variables are initialized and
   * and the configuration process (setup) of the numerical model is performed.
   */
  public void init() {
    HalfEdgeDataStructure heds = getMyHalfEdgeDataStructure();
    dataManager.setHalfEdgeDataStructure(heds);
    dataManager.setModel(this);
    dataManager.init();
//    numericalModel.init();
//    setupper.setup();
  }
  
  // TODO mudar o modo de preenchimento da HEDS. avaliar se deixa aqui ou se manda
  // pro setupper, pois o prenchimento do HEDS do BEM seria diferente. Acho que esse
  // metodo funciona pra FEM, GFEM e MFREE.
  /**
   * Fill the Half Edge Data Structure of the model. The HEDS will be used to 
   * perform geometric operations inside the data manager.
   * 
   * @return The model geometry given by a Half Edge Data Structure.
   */
  public HalfEdgeDataStructure getMyHalfEdgeDataStructure() {
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
    
    //Fill vertices list
    int numNodes = this.getNodesList().size();
    for (int i = 0; i < numNodes; i++) {
      String id = this.getNodesList().get(i).getLabel();
      double[] coordsVector = this.getNodesList().get(i).getCoords();
      IPoint3d coordsIpoint = new IPoint3d(coordsVector); 
      Vertex vertex = new Vertex(id, coordsIpoint);
      heds.getVerticesList().add(i, vertex);
    }
    
    // Fill edge, loop and face lists 
    int numElem = this.getElementsList().size();
    for (int i = 0; i < numElem; i++) {
      LinkedList<Vertex> vertices = new LinkedList<Vertex>();
      ArrayList<ElementNode> incidence = this.getElementsList().get(i).getIncidence();
      for (int j = 0; j < incidence.size(); j++) {
        Vertex vertex = heds.getVerticesList()
            .get(Integer.parseInt(incidence.get(j).getLabel()) - 1);
        vertices.add(vertex);        
      }
      heds.fillHalfEdgeDataStructureFromFace(vertices, Integer.toString(i + 1));
    }  
//    System.out.println(heds.getSummary());
    
    return heds;
  }
  
  /**
   * Returns the data manager.
   * 
   * @return The particle data manager.
   */
  public ParticleDataManager getDataManager() {
    return dataManager;
  }

  /**
   * Sets the data manager.
   * 
   * @param dataManager The particle data manager.
   */
  public void setDataManager(ParticleDataManager dataManager) {
    this.dataManager = dataManager;
  }
  
  /**
   * Returns the numerical model of this model.
   * 
   * @return The numerical model of this model.
   */
  public Model getNumericalModel() {
    return numericalModel;
  }
  
  /**
   * Sets the numerical model of this model.
   * 
   * @param numericalModel A numerical model to this model.
   */
  public void setNumericalModel(Model numericalModel) {
    this.numericalModel = numericalModel;
  }

  /**
   * Returns the setupper of this model.
   * 
   * @return The settuper of this model.
   */
  public Setupable getSetupper() {
    return setupper;
  }
  
  /**
   * Sets the setupper of this model.
   * 
   * @param setup A settuper to this model.
   */
  public void setSetupper(Setupable setup) {
    this.setupper = setup;
  }

  @Override
  public void clean() {
    this.numericalModel.clean();    
  }

  @Override
  public void cleanResults() {
    this.numericalModel.cleanResults();    
  }

  @Override
  public void update() throws Exception {
    this.numericalModel.update();    
  }

}
