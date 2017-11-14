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

package br.ufmg.dees.insane.model.mesostructuremodel.setuper;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.mesostructuremodel.MesoModelConstants;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.IrregularParticle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Particle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.SphericalParticle;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * The FEM is used to treat the random particle distribution. Four cases are
 * possible:
 * 
 * <p>(1) CONFORM MESH: After a specific routine had generated the particles,
 * another routine re-meshes the inputed model and establish a conform
 * triangular (and random) mesh within the domain. // TODO
 * 
 * <p>(2) NON-CONFORM MESH 1 (PIXEL/VOXEL APPROACH): On the initial inputed mesh,
 * the particles geometries are superimposed and to each element cut by the
 * particle boundary and inside of it, a routine assigns the properties of the
 * particle.
 * 
 * <p>(3) NON-CONFORM MESH 2 (MULTIPHASE ELEMENT APPROACH): On the initial inputed
 * mesh, the particles geometries are superimposed and to each integration point
 * a specific material (dgn) is appointed, depending on where this point lies (whether
 * it is inside a particle or whether it lies outside the particles). 
 * 
 * <p>(4) LATTICE FEM MODEL: //TODO
 * 
 * @author Humberto Monteiro
 *  
 */
public class FemRandomParticleDistributionSetuper implements Setupable {

  @Override
  public void setUp(Model numericalModel, ModelDataManager dataManager, 
      String numericalTreatType) {

    //(1) CONFORM MESH:
    if (numericalTreatType.equals(MesoModelConstants.CONFORM_MESH)) {
      setUpConformMeshApproach(numericalModel, (ParticleDataManager) dataManager);
    }

    // (2) NON-CONFORM MESH 1 (PIXEL/VOXEL APPROACH):
    if (numericalTreatType.equals(MesoModelConstants.NON_CONFORM_MESH_PIXEL)) {
      setUpNonConformMeshPixelApproach(numericalModel, (ParticleDataManager) dataManager);
    }
    
    // (3) NON-CONFORM MESH 2 (MULTI-PHASE ELEMENT APPROACH):
    if (numericalTreatType.equals(MesoModelConstants.NON_CONFOM_MESH_MULTIPHASE)) {
      setUpNonConformMeshMultiphaseElementApproach(numericalModel, (ParticleDataManager) dataManager);
    }
    
    // (4) LATTICE FEM MODEL:
    if (numericalTreatType.equals(MesoModelConstants.LATTICE)) {
      setUpLatticeModelApproach(numericalModel, (ParticleDataManager) dataManager);
    }  

  }
  
  private void setUpConformMeshApproach(Model numericalModel, ParticleDataManager dataManager) {
    // TODO Auto-generated method stub
    
  }
    
  /**
   * NON-CONFORM MESH 1 (PIXEL/VOXEL APPROACH): On the initial inputed mesh, the
   * particles geometries are superimposed and to each element cut by the
   * particle boundary or inside of it, this routine assigns the properties of
   * the particle.
   * 
   * <p>Checks whether the element barycentre is inside a particle or not; if it
   * is, the method replaces the inputed degeneration by the one related to the
   * particle.
   * 
   * <p>The Setuper acts after the Model initialization (which creates all the 
   * elements integration points - dgn). So in order to maintain Insane data flow 
   * and as the degeneration are already created and initialized (with its 
   * Representation set, etc.), it's necessary to 'reset' the degenerations to the 
   * Model ones and then initialize the elements again; (Assembler.init() -> 
   * Model.init() -> Element.init() -> Degeneration.init()). 
   * 
   * @param numericalModel
   *          The numerical model used to solve the problem.
   * @param dataManager
   *          The particle data manager with the particles info.
   * 
   * @author Humberto Monteiro
   */
  private void setUpNonConformMeshPixelApproach(Model numericalModel, 
      ParticleDataManager dataManager) {
    
    //-- teste
    setParticleListTest(dataManager);
    //--

    // Picking elements
    for (Element element : numericalModel.getElementsList()) {
      ArrayList<ElementNode> elementNodes = element.getIncidence();
      ArrayList<IPoint3d> elementVertices = new ArrayList<IPoint3d>();

      for (ElementNode elementNode : elementNodes) {
        IPoint3d vertice = elementNode.getPoint();
        elementVertices.add(vertice);
      }

      IPoint3d barycentre = ComputationalGeometry.barycentre2(elementVertices).getCoords();
      
      // Changing particle degeneration
      changeParticleDegenerationInPixelApproach(numericalModel, dataManager, element, barycentre);
      
      // Init element again (re-inits the degenerations, among other things)
      init(element);
      
    } // end for each element

  } // end setUpNonConformMeshPixelApproach
  
  /**
   * NON-CONFORM MESH 2 (MULTI-PHASE ELEMENT APPROACH): On the initial inputed
   * mesh, the particles geometries are superimposed and to each integration point
   * a specific material (dgn) is appointed, depending on where this point lies (whether
   * it is inside a particle or whether it lies outside the particles).
   * 
   * <p>Checks whether a element integration point (degeneration) is inside a particle 
   * or not; if it is, the method replaces the inputed degeneration by the one related 
   * to the particle.
   * 
   * <p>The Setuper acts after the Model initialization (which creates all the 
   * elements integration points - dgn). So in order to maintain Insane data flow 
   * and as the degeneration already are created and initialized (with its 
   * Representation set, etc.), it's necessary to 'reset' the degenerations to the 
   * Model ones and then initialize the elements again; (Assembler.init() -> 
   * Model.init() -> Element.init() -> Degeneration.init()). 
   * 
   * @param numericalModel
   *          The numerical model used to solve the problem.
   * @param dataManager
   *          The particle data manager with the particles info.
   * 
   * @author Humberto Monteiro
   */
  private void setUpNonConformMeshMultiphaseElementApproach(Model numericalModel, 
      ParticleDataManager dataManager) {
    
    //-- teste
    setParticleListTest(dataManager);
    //--
    
    // Picking elements
    for (Element element : numericalModel.getElementsList()) {
      
      // Cloning the degenerations list of the element
      ArrayList<Degeneration> elementDegenerations = 
          new ArrayList<Degeneration>(element.getDegenerations());
           
      // Changing degenerations inside particles
      changeParticleDegenerationInMultiphaseApproach(numericalModel, dataManager, 
          element, elementDegenerations);
      
      // 'Reseting' degenerations inside matrix
      resetMatrixDegenerationsInMultiphaseApproach(numericalModel, dataManager, 
          elementDegenerations);
      
      // Adding degenerations to element (element.addDegeneration())
      element.getDegenerations().clear();
      for (Degeneration dgn : elementDegenerations) {
        element.addDegeneration(dgn);
      }
        
      // Init element again (re-inits the degenerations, among other things)
      init(element);
      
    } // end for each element
    
  } // end setUpNonConformMeshMultiphaseElementApproach
  
  private void setUpLatticeModelApproach(Model numericalModel, ParticleDataManager dataManager) {
    // TODO Auto-generated method stub
    
  }
      
  /**
   * Checks whether the element barycentre is inside a particle or not; if it
   * is, replaces the inputed degeneration by the one related to the particle.
   * 
   * <p>"Auxiliary method extracted just for better reading of the code."
   *
   * @param numericalModel
   *          The numerical model used to solve the problem.
   * @param dataManager
   *          The particle data manager with the particles info.
   * @param element
   *          The current element in setUpNonConformMeshPixelApproach.
   * @param barycentre
   *          The current element barycentre.
   * 
   * @author Humberto Monteiro
   */
  private void changeParticleDegenerationInPixelApproach(Model numericalModel, 
      ParticleDataManager dataManager, Element element, IPoint3d barycentre) {
    for (Particle particle : dataManager.getParticleList()) {
      
      boolean isInsideParticle = false;

      isInsideParticle = isInsideParticle(barycentre, particle);

      if (isInsideParticle) {
        System.out.println("Passou aqui! setUpNonConformMeshPixelApproach");

        // Total number of element degenerations
        int dgNumber = element.getDegenerations().size();

        // Removing the inputed element degeneration
        element.getDegenerations().clear();
        
        // Getting the particle dgn name from the 'dataManager';  2nd label
        String partDgnLabel = dataManager.getDegenerationLabels().get(1);

        // Getting the particle degeneration object from 'numericalModel'
        Degeneration partDgn = numericalModel.getDegeneration(partDgnLabel);

        // Replacing the inputed default degeneration by the correct dgn.
        for (int i = 0; i < dgNumber; i++) {
          element.addDegeneration(partDgn);
        }

      } // end if isInsideParticle

    } // end for each particle

  }
  
  /**
   * Checks whether a element integration point (degeneration) is inside a
   * particle or not; if it is, replaces the inputed degeneration by the one
   * related to the particle.
   * 
   * <p>"Auxiliary method extracted just for better reading of the code."
   * 
   * @param numericalModel
   *          The numerical model used to solve the problem.
   * @param dataManager
   *          The particle data manager with the particles info.
   * @param element
   *          The current element in setUpNonConformMeshMultiphaseElementApproach.
   * @param elementDegenerations
   *          A clone of degenerations list [element.getDegenerations()].
   * 
   * @author Humberto Monteiro
   */
  private void changeParticleDegenerationInMultiphaseApproach(Model numericalModel, 
      ParticleDataManager dataManager, Element element, 
      ArrayList<Degeneration> elementDegenerations) {
    
    for (int i = 0; i < elementDegenerations.size(); i++) {

      // Getting degeneration cartesian coordinates
      Degeneration dgn = elementDegenerations.get(i);
      double[] dgnNaturalCoords = dgn.getRepresentation().getNaturalcoords().toDouble();
      IVector dgnCartesianCoordsVec = element.getCartesianPointCoords(dgnNaturalCoords);
      IPoint3d dgnCartesianCoords = new IPoint3d(dgnCartesianCoordsVec.toDoubleArray());
      // --
      System.out.println(dgnCartesianCoordsVec);
      // --
      dgn.getRepresentation().setCartesianCoords(dgnCartesianCoords);

      // Checking whether the degeneration is inside a particle
      for (Particle particle : dataManager.getParticleList()) {

        boolean isInsideParticle = false;

        isInsideParticle = isInsideParticle(dgnCartesianCoords, particle);

        if (isInsideParticle) {
          System.out.println("Passou aqui! setUpNonConformMeshMultiphaseElementApproach");

          // Getting the particle dgn name from the 'dataManager'; 2nd label
          String partDgnLabel = dataManager.getDegenerationLabels().get(1);

          // Getting the particle degeneration object from 'numericalModel'
          Degeneration partDgn = numericalModel.getDegeneration(partDgnLabel);

          // Replacing the inputed and initiated default degeneration by the correct one
          elementDegenerations.remove(dgn);
          elementDegenerations.add(i, partDgn);

          break;

        } // end if isInsideParticle

      } // end for each particle

    } // end for degenerationsList
    
  } // end changeParticleDegenerationInMultiphaseApproach
    
  /**
   * 'Resets' the degenerations which were not modified by the incidence of a
   * particle (matrix degenerations = related to the matrix phase).
   * 
   * <p>"Auxiliary method extracted just for better reading of the code."
   * 
   * @param numericalModel
   *          The numerical model used to solve the problem.
   * @param dataManager
   *          The particle data manager with the particles info.
   * @param elementDegenerations
   *          A clone of degenerations list [element.getDegenerations()].
   * 
   * @author Humberto Monteiro
   */
  private void resetMatrixDegenerationsInMultiphaseApproach(Model numericalModel, 
      ParticleDataManager dataManager, ArrayList<Degeneration> elementDegenerations) {

    for (int i = 0; i < elementDegenerations.size(); i++) {
      
      Degeneration dgn = elementDegenerations.get(i);    
      
      if (dgn.getRepresentation() != null) {

        // Getting the matrix dgn name from the 'dataManager'; 1st label  
        String matrixDgnLabel = dataManager.getDegenerationLabels().get(0);

        // Getting the particle degeneration object from 'numericalModel'
        Degeneration matrixDgn = numericalModel.getDegeneration(matrixDgnLabel);
        
        // Replacing the initiated degeneration by the correct model one          
        elementDegenerations.remove(dgn);
        elementDegenerations.add(i, matrixDgn);
 
      } // end if
      
    } // end for each dgn (matrix)
    
  } // end resetMatrixDegenerationsInMultiphaseApproach

  /**
   * Checks whether a point is inside a particle or not.
   * 
   * @param point A point. 
   * @param particle A particle
   * @return true, if it is or false, otherwise.
   * 
   * @author Humberto Monteiro
   */
  private boolean isInsideParticle(IPoint3d point, Particle particle) {
    boolean isInsideParticle = false;
    
    if (particle instanceof SphericalParticle) {
      isInsideParticle = ComputationalGeometry.isPointInCircle(point, 
          particle.getPosition(), particle.getCharacteristicDimension());
    }
    
    if (particle instanceof IrregularParticle) {
      isInsideParticle = ComputationalGeometry.isPointInPolygonByRayCast2(
          ((IPolygon) particle.getShape()).getPointsList(), point);
    }
    return isInsideParticle;
  } 
  
  /**
   * 'Inits' an element. 
   * 
   * <p>This method is equivalent to the init() method of the 
   * superclass Element. The Setuper needs the superclass routine, 
   * instead of the specializations.
   *  
   * @see Element
   * 
   * @param element An element
   * 
   * @author Humberto Monteiro
   */
  private void init(Element element) {
    element.initDegenerations();
    ListIterator<Degeneration> dgs = element.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    element.setDofLabels();
    element.setElementGlobalIndexes();
    element.setProblemDriver();
  }
  
  // !!!TESTE!!!
  /**
   * Teste.
   */  
  public void setParticleListTest(ParticleDataManager dataManager) {
    dataManager.getParticleList().clear();   
    ArrayList<Particle> partList = new ArrayList<Particle>();
    partList.add(new SphericalParticle(new IPoint3d(10.0,5.0), 0.25));//cent
    //partList.add(new SphericalParticle(new IPoint3d(1.5,1.5), 1.0));//ip1e1
    partList.add(new SphericalParticle(new IPoint3d(1.5,7.5), 1.0));//ip2e1
    //partList.add(new SphericalParticle(new IPoint3d(7.5,1.5), 1.0));//ip3e1
    //partList.add(new SphericalParticle(new IPoint3d(5.0,5.0), 0.25));//barye1
    partList.add(new SphericalParticle(new IPoint3d(7.5,7.5), 1.0));//ip4e1
    //partList.add(new SphericalParticle(new IPoint3d(12.5,1.5), 1.0));//ip1e2
    //partList.add(new SphericalParticle(new IPoint3d(12.5,7.5), 1.0));//ip2e2
    partList.add(new SphericalParticle(new IPoint3d(17.5,1.5), 1.0));//ip3e2
    //partList.add(new SphericalParticle(new IPoint3d(17.5,7.5), 1.0));//ip4e4
    partList.add(new SphericalParticle(new IPoint3d(15.0,5.0), 0.5));//barye2
    dataManager.setParticleList(partList);
    //--
  } 
  
} // end class
