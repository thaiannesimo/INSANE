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

package br.ufmg.dees.insane.model.mesh.mesostructure;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

/**
 * This class represents the following numerical treatment type of random
 * particles distribution geometries:
 * 
 * <p>NON-CONFORM MESH 2 (MULTIPHASE ELEMENT APPROACH): On the initial inputed
 * mesh, the particles geometries are superimposed and to each integration point
 * a specific material (dgn) is appointed, depending on where this point lies
 * (whether it is inside a particle or whether it lies outside the particles).
 * 
 * <p>The mesh should be fine enough to capture the geometries of the particles.
 * 
 * <p>Ex.: dgn4 of Elem1 and dgn1 of Elem2 will receive material properties of
 * the particles. <br>
 * 
 * <pre>
 *  
 *    |y 
 *    |     Elem1           Elem2
 *   \4---------------3---------------6 ---> p
 *   \|       _______ |               | --->
 *   \| dgn2  \ dgn4 ||  dgn2    dgn4 | --->
 *   \|        \____/ |  _____        | --->
 *   \|               | /     \       | --->
 *   \| dgn1    dgn3  | \dgn1 /  dgn3 | --->
 *   \|               |  \___/        | --->
 *   \1---------------2---------------5 ---> __x
 * </pre>
 * 
 * @author Humberto Monteiro
 *
 */
public class NonConformMeshMultiphaseElementTreatTypeSetuper implements HeterogeneitySetuper {
  
  private int numberOfFacesWithParticles = 0;
  private int numberOfFaces;
  
  /** A list of placed particles. */
  private ArrayList<Face> facesWithParticleList = new ArrayList<>();
  
  // Some global variables for the summary
  private long startTime;
  private long endTime;

  /**
   * Checks whether a element integration point (degeneration) is inside a
   * particle or not; if it is, the method replaces the inputed degeneration by
   * the one related to the particle.
   * 
   * <p>The Setuper acts after the Model initialization (which creates all the
   * elements integration points - dgn). So in order to maintain Insane data
   * flow and as the degeneration already are created and initialized (with its
   * Representation set, etc.), it's necessary to 'reset' the degenerations to
   * the Model ones and then initialize the elements again; (Assembler.init() ->
   * Model.init() -> Element.init() -> Degeneration.init()).
   * 
   * @param numericalModel The numerical model used to solve the problem.
   * @param dataManager The particle data manager with the particles info.
   * 
   * @author Humberto Monteiro
   */
  public void setUp(HalfEdgeDataStructure heds, ParticleDataManager pdm) {

    long startTime = System.currentTimeMillis();

    setNumberOfFaces(heds.getFacesList().size());
    
    // Picking faces
    for (Face face : heds.getFacesList()) {

      // Adding a string to faces inside particles
      this.addStringParticleToFaceInMultiphaseApproach(heds, pdm, face);

    } // end for each face

    long endTime = System.currentTimeMillis();
    
    System.out.println(getSetUpSummary());
  } // end setUp

  /**
   * Checks whether a element integration point (degeneration) is inside a
   * particle or not; if it is, replaces the inputed degeneration by the one
   * related to the particle.
   * 
   * <p>"Auxiliary method extracted just for better reading of the code."
   * 
   * @param numericalModel The numerical model used to solve the problem.
   * @param dataManager The particle data manager with the particles info.
   * @param element The current element in
   *        setUpNonConformMeshMultiphaseElementApproach.
   * @param elementDegenerations A clone of degenerations list
   *        [element.getDegenerations()].
   * 
   * @author Humberto Monteiro
   */
  private void addStringParticleToFaceInMultiphaseApproach(HalfEdgeDataStructure heds, ParticleDataManager dataManager,
      Face face) {

    // Getting integration point Cartesian coordinates
    ArrayList<Vertex> verticesList = face.getVertices();
    Vertex intPoint = ComputationalGeometry.barycentre(verticesList);
    IPoint3d intPointCoord = intPoint.getCoords();

    // Checking whether the integration point is inside a particle
    for (Particle particle : dataManager.getParticleList()) {

      boolean isInsideParticle = false;

      isInsideParticle = isInsideParticle(intPointCoord, particle);

      if (isInsideParticle) {
        face.setValue(MesoModelTags.IS_PARTICLE, isInsideParticle);
        numberOfFacesWithParticles++;
        
        facesWithParticleList.add(face);

        break;

      } // end if isInsideParticle

    } // end for each particle

  } // end changeParticleDegenerationInMultiphaseApproach

  /**
   * 'Resets' the degenerations which were not modified by the incidence of a
   * particle (matrix degenerations = related to the matrix phase).
   * 
   * <p>"Auxiliary method extracted just for better reading of the code."
   * 
   * @param numericalModel The numerical model used to solve the problem.
   * @param dataManager The particle data manager with the particles info.
   * @param elementDegenerations A clone of degenerations list
   *        [element.getDegenerations()].
   * 
   * @author Humberto Monteiro
   */
//  private void resetMatrixDegenerationsInMultiphaseApproach(Model numericalModel, ParticleDataManager dataManager,
//      ArrayList<Degeneration> elementDegenerations) {
//
//    for (int i = 0; i < elementDegenerations.size(); i++) {
//
//      Degeneration dgn = elementDegenerations.get(i);
//
//      if (dgn.getRepresentation() != null) {
//
//        // Getting the matrix dgn name from the 'dataManager'; 1st label
//        String matrixDgnLabel = dataManager.getDegenerationLabels().get(0);
//
//        // Getting the particle degeneration object from 'numericalModel'
//        Degeneration matrixDgn = numericalModel.getDegeneration(matrixDgnLabel);
//
//        // Replacing the initiated degeneration by the correct model one
//        elementDegenerations.remove(dgn);
//        elementDegenerations.add(i, matrixDgn);
//
//      } // end if
//
//    } // end for each dgn (matrix)
//
//  } // end resetMatrixDegenerationsInMultiphaseApproach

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
//  private void initElement(Element element) {
//    element.initDegenerations();
//    ListIterator<Degeneration> dgs = element.getDegenerations().listIterator();
//    while (dgs.hasNext()) {
//      Degeneration dgn = dgs.next();
//      dgn.init();
//    }
//    element.setDofLabels();
//    element.setElementGlobalIndexes();
//    element.setProblemDriver();
//  }
  
  
  /**
   * Prints a summary of the set up process.
   */
  public String getSetUpSummary() {

    // Number format (0.000)
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);

    String summary = "\n% ****** LIST OF FACES WITH PARTICLES ******\n";

    summary += "\n% Number of faces: " + this.numberOfFaces + "\n";
    summary += "\n% Number of faces with particles: " + this.numberOfFacesWithParticles + "\n";

    // Take and place duration
    long time = endTime - startTime;
    summary += "\n% Set up duration: " + numberFormat.format(time) + "ms \n";

    // Prints the faces 
    summary += "\n% ---- FACES <ID> ---- \n";
    summary += "\nf=[";
    for (int i = 0; i < this.facesWithParticleList.size(); i++) {
      Face face = this.facesWithParticleList.get(i);
      summary += "\n " + face.getId();
    }
    summary += "];";
    
    return summary;

  }

  public int getNumberOfFacesWithParticles() {
    return numberOfFacesWithParticles;
  }

  public void setNumberOfFacesWithParticles(int numberOfFacesWithParticles) {
    this.numberOfFacesWithParticles = numberOfFacesWithParticles;
  }

  public ArrayList<Face> getFacesList() {
    return facesWithParticleList;
  }

  public void setFacesList(ArrayList<Face> facesList) {
    this.facesWithParticleList = facesList;
  }

  public int getNumberOfFaces() {
    return numberOfFaces;
  }

  public void setNumberOfFaces(int numberOfFaces) {
    this.numberOfFaces = numberOfFaces;
  }

} // end class
