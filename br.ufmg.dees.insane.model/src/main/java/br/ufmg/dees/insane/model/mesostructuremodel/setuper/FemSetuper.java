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
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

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
 * <p>(3) NON-CONFORM MESH 2 (MULTI-PHASE ELEMENT APPROACH): On the initial inputed
 * mesh, the particles geometries are superimposed and to each integration point
 * a specific material (deg) is appointed, depending on where this point lies (whether
 * it is inside a particle or whether it lies outside the particles). //TODO
 * 
 * <p>(4) LATTICE FEM MODEL: //TODO
 * 
 * @author Humberto Monteiro
 * 
 */
public class FemSetuper implements Setupable {

  /** The default constructor. */
  public FemSetuper() {

  }

  @Override
  public void setUp(Model numericalModel, ParticleDataManager dataManager, 
      String numericalTreatType) {

    // (3) NON-CONFORM MESH 2 (PIXEL/VOXEL APPROACH):
    if (numericalTreatType.equals(MesoModelConstants.NON_CONFORM_MESH_PIXEL)) {
      setUpNonConformMeshPixelApproach(numericalModel, dataManager);
    }

  }

  /**
   * NON-CONFORM MESH 2 (PIXEL/VOXEL APPROACH): On the initial inputed mesh, the
   * particles geometries are superimposed and to each element cut by the
   * particle boundary and inside of it, this routine assigns the properties of
   * the particle.
   * 
   * <p>Checks whether the element barycentre is inside a particle or not; if it
   * is, the method replaces the inputed degeneration by the one related to the
   * particle.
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

    // Picking elements
    for (Element element : numericalModel.getElementsList()) {
      ArrayList<ElementNode> elementNodes = element.getIncidence();
      ArrayList<IPoint3d> elementVertices = new ArrayList<IPoint3d>();

      for (ElementNode elementNode : elementNodes) {
        IPoint3d vertice = elementNode.getPoint();
        elementVertices.add(vertice);
      }

      IPoint3d barycentre = ComputationalGeometry.barycentre2(elementVertices).getCoords();

      /* Check whether the element barycentre is inside a particle or not; if it
       * is, replace the inputed degeneration by the one related to the particle
       */
      for (Particle particle : dataManager.getParticleList()) {
        boolean isInsideParticle = false;

        if (particle instanceof SphericalParticle) {
          isInsideParticle = ComputationalGeometry.isPointInCircle(barycentre, 
              particle.getPosition(), particle.getCharacteristicDimension());
        }
        if (particle instanceof IrregularParticle) {
          isInsideParticle = ComputationalGeometry.isPointInPolygonByRayCast2(
              ((IPolygon) particle.getShape()).getPointsList(), barycentre);
        }

        if (isInsideParticle) {

          // Total number of element degenerations
          int dgNumber = element.getDegenerations().size();

          // Removing the inputed element degeneration
          element.getDegenerations().clear();

          /* Getting the particle degeneration name from the 'dataManager'; 
           * it's the 2nd label from the list
           */
          String partDeg = dataManager.getDegenerationLabels().get(1);

          // Getting the particle degeneration object from 'numericalModel'
          Degeneration dgn = numericalModel.getDegeneration(partDeg);

          // Replacing the inputed degeneration by the correct deg.
          for (int i = 0; i < dgNumber; i++) {
            element.addDegeneration(dgn);
          }

          // Init element again
          init(element);

          // // Removing the inputed element degeneration
          // element.getDegenerations().remove(0);
          //
          // /* Getting the particle degeneration name from the 'dataManager';
          // * it's the 2nd label from the list
          // */
          // String partDeg = dataManager.getDegenerationLabels().get(1);
          //
          // // Getting the particle degeneration object from 'numericalModel'
          // Degeneration deg = numericalModel.getDegeneration(partDeg);
          //
          // // Replacing the 'first' inputed degeneration by the correct deg.
          // element.getDegenerations().add(0, deg);

        } // end if isInsideParticle

      } // end for each particle

    } // end for each element

  } // end setUpNonConformMeshPixelApproach()

  /**
   * Inits this element.
   * 
   * @param element An element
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

}
