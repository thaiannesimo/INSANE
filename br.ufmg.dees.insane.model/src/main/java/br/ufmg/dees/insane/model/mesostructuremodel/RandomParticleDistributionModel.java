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
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.HeterogeneitySetuper;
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
public class RandomParticleDistributionModel extends Model {
  
  /** The numerical model to be used to solve the problem. */
  private Model numericalModel;
  
  /** The class responsible to setup numericalModel with the particle information. */
  private HeterogeneitySetuper setuper;
    
  /** The data manager, the class who generates the particles. */
  private ParticleDataManager dataManager;
  
  /** A list of labels of nodes which represent the corners of the region in which the  
   * particles will be generated. */
  private ArrayList<String> prescribedMesoRegion;
      
  /**
   * Boots up this model.
   */
  public void init() {
    this.numericalModel.init();
  }
  
  /**
   * Triggers the class which manages the particle information.
   */
  public void initDataManager() {
    this.dataManager.setHalfEdgeDataStructure(this.getMyHalfEdgeDataStructure());
    this.dataManager.setModel(this);
    this.dataManager.init();    
  }
  
  /**
   * Triggers the configuration process (setup) of the numerical model.
   */
  public void setUpNumericalModel() {
    //this.mirror(); 
    this.setuper.setUp(numericalModel, (ParticleDataManager) dataManager);    
  }
  
  
  // TODO mudar o modo de preenchimento da HEDS. avaliar se deixa aqui ou se manda
  // pro setuper, pois o prenchimento do HEDS do BEM seria diferente. Acho que esse
  // metodo funciona pra FEM, GFEM e MFREE.
  /**
   * Fill the Half Edge Data Structure of the region of the model in which some
   * particle distribution will be done. The HEDS will be used to perform geometric 
   * operations inside the data manager.
   * 
   * @return The model (or prescribed region) geometry given by a Half Edge Data Structure.
   */
  public HalfEdgeDataStructure getMyHalfEdgeDataStructure() {
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
    
    // If the region to generate particles is predefined, pick up the corner and fill the HEDS
    if (prescribedMesoRegion != null) {
      // Fill vertices list
      int numNodes = this.prescribedMesoRegion.size();
      for (int i = 0; i < numNodes; i++) {
        String id = this.prescribedMesoRegion.get(i);
        double[] coordsVector = this.getNode(id).getCoords();
        IPoint3d coordsIpoint = new IPoint3d(coordsVector); 
        Vertex vertex = new Vertex(id, coordsIpoint);
        heds.getVerticesList().add(i, vertex);
      }
      heds.fillHalfEdgeDataStructureFromFace(heds.getVerticesList(), "MesoRegion");
     
    // Else, generate particles all over the model domain (fill the HEDS of the inputed mesh)  
    } else {
      // Fill vertices list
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
      
    } // end else  
    
  //  System.out.println(heds.getSummary());
    
    return heds;
  }
  
  // problema no Observer da interface gráfica.
  /**
   * This method mirrors the MesostructureModel data - read in the input process 
   * (in Persistence) - to the numericalModel attribute, which will be used to solve
   * the problem. The copied data refers to the basic Model attributes common to all
   * models. Further data, specific to certain models, were added directly to numericalModel
   * in Persistence.
   */
  public void mirror() {
    this.numericalModel.getAnalysisModelsList().addAll(this.getAnalysisModelsList());
    this.numericalModel.getConstitutiveModelsList().addAll(this.getConstitutiveModelsList());
    this.numericalModel.setConstraintImpositionMethod(this.getConstraintImpositionMethod());
    this.numericalModel.getContinuousPointModelsList().addAll(this.getContinuousPointModelsList());
    this.numericalModel.setCurrentLoadCombination(this.getCurrentLoadCombination());
    this.numericalModel.getDegenerationsList().addAll(this.getDegenerationsList());
    this.numericalModel.getElementsList().addAll(this.getElementsList());
    this.numericalModel.getElementsToTriangulation().addAll(this.getElementsToTriangulation());
    this.numericalModel.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
    this.numericalModel.setIntegrationScheme(this.getIntegrationScheme());
    this.numericalModel.setLabel(this.getLabel());
    this.numericalModel.getLoadCombinationsList().addAll(this.getLoadCombinationsList());
    this.numericalModel.getLoadingList().addAll(this.getLoadingList());
    this.numericalModel.getMaterialsList().addAll(this.getMaterialsList());
    this.numericalModel.getNodesList().addAll(this.getNodesList());
    this.numericalModel.setPenaltyParameter(this.getPenaltyParameter());
    this.numericalModel.setProblemDriver(this.getProblemDriver());
    this.numericalModel.getScalarFunctionsList().addAll(this.getScalarFunctionsList());
    this.numericalModel.getShapesList().addAll(this.getShapesList());    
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
   * Returns the setuper of this model.
   * 
   * @return The setuper of this model.
   */
  public HeterogeneitySetuper getSetuper() {
    return setuper;
  }
  
  /**
   * Sets the setuper of this model.
   * 
   * @param setup A setuper to this model.
   */
  public void setSetuper(HeterogeneitySetuper setup) {
    this.setuper = setup;
  }
    
  /**
   * Returns the predefined meso region.
   * 
   * @return A list of labels of nodes which represent the corners of the 
   *         region in which the particles will be generated.
   */
  public ArrayList<String> getPrescribedMesoRegion() {
    return prescribedMesoRegion;
  }
  
  /**
   * Sets the predefined region to be filled with particles.
   * 
   * @param pmr A list of labels of nodes which represent the corners of the 
   *        region in which the particles will be generated.
   */
  public void setPrescribedMesoRegion(ArrayList<String> pmr) {
    this.prescribedMesoRegion = new ArrayList<String>(pmr);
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
