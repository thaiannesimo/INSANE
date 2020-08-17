package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
import java.util.ArrayList;

public class VolumeMeshing {

  
  private ArrayList<VolumeMeshingLayer> layersForElements;
  
  private VolumeMeshingLayer initialSLayer;
  private VolumeMeshingLayer frontSLayer;
  private VolumeMeshingLayer rightSLayer;
  private VolumeMeshingLayer leftSLayer;
  private VolumeMeshingLayer topSLayer;
  private VolumeMeshingLayer bottonSLayer;
  
  
  public VolumeMeshing() {
  }

  //============================  
  /** . */
  public VolumeMeshing(VolumeMeshingLayer initialLayer, VolumeMeshingLayer frontLayer, 
      VolumeMeshingLayer rightLayer, VolumeMeshingLayer leftLayer, VolumeMeshingLayer topLayer,
      VolumeMeshingLayer bottonLayer) {

    this.initialSLayer = initialLayer;
    this.frontSLayer = frontLayer;
    this.rightSLayer = rightLayer;
    this.leftSLayer = leftLayer;
    this.bottonSLayer = topLayer;
    this.bottonSLayer = bottonLayer;
    
    setLayersForElements(new ArrayList<VolumeMeshingLayer>());
    getLayersForElements().add(initialLayer);
    
  } 
  //============================
  
  /** .
   * @param model A BemModel
   * @param volumeGeometry An ArrayList de GeometyVolume
   * @param nodesinternal A boolean
   * @param nodesactive A boolean
   * @param elementsinternal A boolean
   * @param elementsactive A boolean
   */
  
  public void createVolumeMesh(BemModel model, GeometryVolume vol,
      boolean nodesinternal, boolean nodesactive, boolean elementsinternal,
      boolean elementsactive) {
      
    //    for (int i = 0; i < volumeGeometry.size(); i++) {     //@ para cada volume da geometria
    //      GeometryVolume vol = volumeGeometry.get(i);           //@  vol recebe o volume da vez
    //--------- tipo o INIT da classe AreaMeshingType3, mas adaptado
      
    ArrayList<GeometrySurface> volBoundaries = vol.getVolumeBoundaries();  
    //@  pega as superfícies que delimitam o volume

    // poe em layers diversos, os elementos das superfícies geometricas que delimitam o volume
    initialSLayer = new VolumeMeshingLayer(volBoundaries.get(0).getElementsList());   
    rightSLayer = new VolumeMeshingLayer(volBoundaries.get(1).getElementsList());
    leftSLayer = new VolumeMeshingLayer(volBoundaries.get(2).getElementsList());
    topSLayer = new VolumeMeshingLayer(volBoundaries.get(3).getElementsList());
    bottonSLayer = new VolumeMeshingLayer(volBoundaries.get(4).getElementsList());
    frontSLayer = new VolumeMeshingLayer(volBoundaries.get(5).getElementsList());
      
    // cria lista para layers a usar
    ArrayList<VolumeMeshingLayer> layersForElements = new ArrayList<VolumeMeshingLayer>();   
    // coloca primeiro layer na lista
    layersForElements.add(initialSLayer);                                                    
    setLayersForElements(layersForElements);

    //---------
       
          // tipo AreaMeshingType3 , createSurfaceMesh
      
    
//    }  // ======================= fim loop: para cada i = volume da geometria 
    
  }  // fim: createVolumeMesh



  // =========================== general Get and Set
  
  public VolumeMeshingLayer getInitialLayer() {
    return initialSLayer;
  }
  
  public void setInitialLayer(VolumeMeshingLayer initialLayer) {
    this.initialSLayer = initialLayer;
  }
  
  public ArrayList<VolumeMeshingLayer> getLayersForElements() {
    return layersForElements;
  }
  
  public void setLayersForElements(ArrayList<VolumeMeshingLayer> layersForElements) {
    this.layersForElements = layersForElements;
  }
  // ===========================
   
  
}  //=========================== end of class VolumeMeshing
