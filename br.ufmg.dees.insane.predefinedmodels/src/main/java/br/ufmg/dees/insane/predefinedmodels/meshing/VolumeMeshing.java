package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import java.util.ArrayList;


public class VolumeMeshing {

  private ArrayList<VolumeMeshingLayer> layersForElements;
  
  private VolumeMeshingLayer initialLayer;
  private VolumeMeshingLayer frontLayer;
  private VolumeMeshingLayer rightLayer;
  private VolumeMeshingLayer leftLayer;
  private VolumeMeshingLayer topLayer;
  private VolumeMeshingLayer bottonLayer;
  
  // ...
  
  /** A ...
   * 
   * @param initialLayer A ...
   * @param frontLayer A ...
   * @param rightLayer A ...
   * @param leftLayer A ...
   * @param topLayer A ...
   * @param bottonLayer A ...
   */
  public VolumeMeshing(VolumeMeshingLayer initialLayer, VolumeMeshingLayer frontLayer, 
      VolumeMeshingLayer rightLayer, VolumeMeshingLayer leftLayer, VolumeMeshingLayer topLayer,
      VolumeMeshingLayer bottonLayer) {

    setLayersForElements(new ArrayList<VolumeMeshingLayer>());
    getLayersForElements().add(initialLayer);

    this.frontLayer = frontLayer;
    this.rightLayer = rightLayer;
    this.leftLayer = leftLayer;
    this.bottonLayer = topLayer;
    this.bottonLayer = bottonLayer;
  } //=============================================================================================
  
  
  public static void createVolumeMesh(BemModel model, ArrayList<GeometrySurface> surfaceGeometry,
      boolean nodesinternal, boolean nodesactive, boolean elementsinternal, 
      boolean elementsactive) {
    

    // ...
    
    
  }




  public VolumeMeshingLayer getInitialLayer() {
    return initialLayer;
  }
  
  public void setInitialLayern(VolumeMeshingLayer initialLayer) {
    this.initialLayer = initialLayer;
  }
  
  public ArrayList<VolumeMeshingLayer> getLayersForElements() {
    return layersForElements;
  }
  
  public void setLayersForElements(ArrayList<VolumeMeshingLayer> layersForElements) {
    this.layersForElements = layersForElements;
  }
  
   
  
}  //====================================================================== end class VolumeMeshing
