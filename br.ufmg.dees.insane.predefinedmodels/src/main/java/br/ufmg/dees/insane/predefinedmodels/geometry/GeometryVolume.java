/*
 * INSANE - Interactive Structural Analysis Environment
 */

package br.ufmg.dees.insane.predefinedmodels.geometry;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.meshing.VolumeMeshing;

import java.util.ArrayList;


public class GeometryVolume extends Geometry {

  private ArrayList<GeometrySurface> volumeBoundaries;
  private VolumeMeshing volumeMeshing;

  /**
   * Constructor.
   * @param label A label
   * @param face1 A surface for face 1
   * @param face2 A surface for face 2 (opposite of face 1)
   * @param face3 A surface for face 3
   * @param face4 A surface for face 4 (opposite of face 3)
   * @param face5 A surface for face 5
   * @param face6 A surface for face 6 (opposite of face 5)
   */
  public GeometryVolume(String label, GeometrySurface face1, GeometrySurface face2,
      GeometrySurface face3, GeometrySurface face4, GeometrySurface face5, GeometrySurface face6) {

    volumeBoundaries = new ArrayList<GeometrySurface>();
    volumeBoundaries.add(face1);
    volumeBoundaries.add(face2);
    volumeBoundaries.add(face3);
    volumeBoundaries.add(face4);
    volumeBoundaries.add(face5);
    volumeBoundaries.add(face6);

    setLabel(label);
    setNodesList(new ArrayList<Node>());
    setElementsList(new ArrayList<Element>());
    setInternal(true);
    setVolumeBoundaries(volumeBoundaries);

  }
  
  
  // ---------------------------- general Get and Set

  public ArrayList<GeometrySurface> getVolumeBoundaries() {
    return volumeBoundaries;
  }
  
  public void setVolumeBoundaries(ArrayList<GeometrySurface> volumeBoundaries) {
    this.volumeBoundaries = volumeBoundaries;
  }

  public VolumeMeshing getVolumeMeshing() {
    return volumeMeshing;
  }
  
  public void setVolumeMeshing(VolumeMeshing volumeMeshing) {
    this.volumeMeshing = volumeMeshing;
  }
  

  
}  // ============================================================================================= end of class GeometryVolume
