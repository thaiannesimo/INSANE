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
  //  private ArrayList<Integer> volumeBoundariesDirectionSign;
  private VolumeMeshing volumeMeshing;
  
  //============================
  
  /** 
   * ...
   * @param label A label
   * @param sf1 A surface for face 1
   * @param sf2 A surface for face 2
   * @param sf3 A surface for face 3
   * @param sf4 A surface for face 4
   * @param sf5 A surface for face 5
   * @param sf6 A surface for face 6
   */
  public GeometryVolume(String label, GeometrySurface sf1, GeometrySurface sf2,
      GeometrySurface sf3, GeometrySurface sf4, GeometrySurface sf5, GeometrySurface sf6) {

    volumeMeshing = new VolumeMeshing();

    setLabel(label);

    volumeBoundaries = new ArrayList<GeometrySurface>();
    volumeBoundaries.add(sf1);
    volumeBoundaries.add(sf2);
    volumeBoundaries.add(sf3);
    volumeBoundaries.add(sf4);

    setNodesList(new ArrayList<Node>());
    setElementsList(new ArrayList<Element>());

  }
  
  
  //============================ general Get and Set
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
  //============================

   
  
  
  
}  //=========================== End of class: GeometryVolume
