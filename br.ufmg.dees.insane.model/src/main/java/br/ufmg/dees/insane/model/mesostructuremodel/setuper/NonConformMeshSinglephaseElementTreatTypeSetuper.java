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

package br.ufmg.dees.insane.model.mesostructuremodel.setuper;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.IrregularParticle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Particle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.SphericalParticle;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * This class represents the following numerical treatment type of random
 * particles distribution geometries:
 * 
 * <p>NON-CONFORM MESH 1 (PIXEL-VOXEL/SINGLEPHASE ELEMENT APPROACH): On the
 * initial inputed mesh, the particles geometries are superimposed and to each
 * element cut by the particle boundary or inside of it, this routine assigns
 * the properties of the particle to the entire element.
 * 
 * <p>Ex.: particle on the Elem1 barycentre (x); dgn1, dgn2, dgn3 and dgn4 will
 * receive material properties of the particles. <br>
 * 
 * <pre>
 *  
 *    |y 
 *    |     Elem1            Elem2
 *   \4----------------3---------------6 ---> p
 *   \|                |               | --->
 *   \| dgn2 ___ dgn4  | dgn2    dgn4  | --->
 *   \|     | x \      |               | --->
 *   \|     |___/      |               | --->
 *   \| dgn1     dgn3  | dgn1    dgn3  | --->
 *   \|                |               | --->
 *   \1----------------2---------------5 ---> __x
 * </pre>
 * 
 * @author Humberto Monteiro
 *
 */
public class NonConformMeshSinglephaseElementTreatTypeSetuper implements Setuper {

  /**
   * Checks whether the element barycentre is inside a particle or not; if it
   * is, the method replaces the inputed degeneration by the one related to the
   * particle.
   * 
   * <p>The Setuper acts after the Model initialization (which creates all the
   * elements integration points - dgn). So in order to maintain Insane data
   * flow and as the degeneration are already created and initialized (with its
   * Representation set, etc.), it's necessary to 'reset' the degenerations to
   * the Model ones and then initialize the elements again; (Assembler.init() ->
   * Model.init() -> Element.init() -> Degeneration.init()).
   * 
   * @param numericalModel The numerical model used to solve the problem.
   * @param dataManager The particle data manager with the particles info.
   * 
   * @author Humberto Monteiro
   */
  public void setUp(Model numericalModel, ModelDataManager dataManager) {

    // --- teste
    // setParticleListTest(numericalModel, (ParticleDataManager) dataManager);
    // --- teste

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
      changeParticleDegenerationInSinglephaseElementApproach(numericalModel, (ParticleDataManager) dataManager, element,
          barycentre);

      if (element.hasChangedDegeneration()) {
        /*
         * If elm has changed dgns, init element again (re-inits the
         * degenerations, among other things)
         */
        // TODO set if(hasAlreadyBeenInit) in Element
        //initElement(element); // THIS LINE SHOULD BE UNCOMMENTED TO RUN RandomParticleDistModel; BUT COMMENTED IF GL SIM MANAGER (FIX!!!)
      }

    } // end for each element

  } // end setUpNonConformMeshPixelApproach

  /**
   * Checks whether the element barycentre is inside a particle or not; if it
   * is, replaces the inputed degeneration by the one related to the particle.
   * 
   * <p>"Auxiliary method extracted just for better reading of the code."
   *
   * @param numericalModel The numerical model used to solve the problem.
   * @param dataManager The particle data manager with the particles info.
   * @param element The current element in setUpNonConformMeshPixelApproach.
   * @param barycentre The current element barycentre.
   * 
   * @author Humberto Monteiro
   */
  private void changeParticleDegenerationInSinglephaseElementApproach(Model numericalModel,
      ParticleDataManager dataManager, Element element, IPoint3d barycentre) {
    for (Particle particle : dataManager.getParticleList()) {

      boolean isInsideParticle = false;

      isInsideParticle = isInsideParticle(barycentre, particle);

      if (isInsideParticle) {
        System.out.println("Passou aqui! setUpNonConformMeshSinglePhaseElementApproach");
        // The elm dgns will be changed, so...
        element.setHasChangedDegeneration(true);

        // Total number of element degenerations
        int dgNumber = element.getDegenerations().size();

        // Removing the inputed element degeneration
        element.getDegenerations().clear();

        // Getting the particle dgn name from the 'dataManager'; 2nd label
        String partDgnLabel = dataManager.getDegenerationLabels().get(1);

        // Getting the particle degeneration object from 'numericalModel'
        Degeneration partDgn = numericalModel.getDegeneration(partDgnLabel);

        // Replacing the inputed default degeneration by the correct dgn.
        for (int i = 0; i < dgNumber; i++) {
          element.addDegeneration(partDgn);
        }

      } // end if isInsideParticle

    } // end for each particle

  } // end changeParticleDegenerationInPixelApproach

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
      isInsideParticle = ComputationalGeometry.isPointInOrOnCircle(point, particle.getPosition(),
          particle.getCharacteristicDimension());
    }

    if (particle instanceof IrregularParticle) {
      isInsideParticle = ComputationalGeometry
          .isPointInPolygonByRayCast2(((IPolygon) particle.getShape()).getPointsList(), point);
    }
    return isInsideParticle;
  }

  /**
   * 'Inits' an element.
   * 
   * <p>This method is equivalent to the init() method of the superclass
   * Element. The Setuper needs the superclass routine, instead of the
   * specializations.
   * 
   * @see Element
   * 
   * @param element An element
   * 
   * @author Humberto Monteiro
   */
  private void initElement(Element element) {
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
  public void setParticleListTest(Model numericalModel, ParticleDataManager dataManager) {
    dataManager.getParticleList().clear();
    ArrayList<Particle> partList = new ArrayList<Particle>();
    // partList.add(new SphericalParticle(new IPoint3d(10.0,5.0), 0.25));//cent
    // partList.add(new SphericalParticle(new IPoint3d(1.5,1.5), 1.0));//ip1e1
    // partList.add(new SphericalParticle(new IPoint3d(1.5,7.5), 1.0));//ip2e1
    // partList.add(new SphericalParticle(new IPoint3d(7.5,1.5), 1.0));//ip3e1
    // partList.add(new SphericalParticle(new IPoint3d(5.0,5.0), 0.25));//barye1
    // partList.add(new SphericalParticle(new IPoint3d(7.5,7.5), 1.0));//ip4e1
    // partList.add(new SphericalParticle(new IPoint3d(12.5,1.5), 1.0));//ip1e2
    // partList.add(new SphericalParticle(new IPoint3d(12.5,7.5), 1.0));//ip2e2
    // partList.add(new SphericalParticle(new IPoint3d(17.5,1.5), 1.0));//ip3e2
    // partList.add(new SphericalParticle(new IPoint3d(17.5,7.5), 1.0));//ip4e4
    // partList.add(new SphericalParticle(new IPoint3d(15.0,5.0), 0.5));//barye2

    // Setting "virtual" particles all over the model to change every single dgn
    for (Node node : numericalModel.getNodesList()) {
      IPoint3d position = node.getPoint();
      SphericalParticle part = new SphericalParticle(position, 10);
      partList.add(part);
    }
    dataManager.setParticleList(partList);
    // --
  }

} // end class
