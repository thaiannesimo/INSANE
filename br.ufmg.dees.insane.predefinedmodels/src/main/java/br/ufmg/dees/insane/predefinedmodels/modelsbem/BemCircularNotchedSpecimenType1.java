package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import java.util.ArrayList;

import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingLayer;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;

public class BemCircularNotchedSpecimenType1 extends BemCircularNotchedSpecimen {

  @Override
  public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
    ArrayList<GeometrySurface> surfacesGeometryI = bemMesh.get(0).getSurfaceGeometry();

    // ------------------------------------

    double lambdaFactor = 0.5;

    GeometryEdge rH = Geometry.getGeometryEdge("H", edgesGeometryI);
    GeometryEdge rD = Geometry.getGeometryEdge("D", edgesGeometryI);

    AreaMeshingLayer initialLayer = new AreaMeshingLayer(AreaMeshingLayer.CUT_ONE_EIGHTH, rD.getElementsList(), AreaMeshingLayer.CUT_ONE_EIGHTH);
    AreaMeshingLayer finalLayer = new AreaMeshingLayer(AreaMeshingLayer.CUT_ONE_EIGHTH, rH.getElementsList(), AreaMeshingLayer.CUT_ONE_EIGHTH);

    GeometrySurface faceA = new GeometrySurface("s", initialLayer, finalLayer, lambdaFactor, rD.getElementType());

    surfacesGeometryI.add(faceA);

    // ------------------------------------

  }
  
}
