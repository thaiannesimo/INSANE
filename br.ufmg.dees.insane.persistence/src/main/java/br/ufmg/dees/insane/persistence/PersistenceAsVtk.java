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

package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.analysismodel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.geometry.surface3d.Facet;
import br.ufmg.dees.insane.geometry.surface3d.FacetEdge;
import br.ufmg.dees.insane.geometry.surface3d.Surface3d;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityGeometryHandler3D;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.analyticalstressintensityfactor.CompactTensionSpecimen;
import br.ufmg.dees.insane.util.analyticalstressintensityfactor.SingleEdgeNotchedTension;
import br.ufmg.dees.insane.util.analyticalstressintensityfactor.ThreePointBending;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.plotmodel.XySeriesApplication;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.xfem.NodeDisplacement;
import br.ufmg.dees.insane.util.xfem.NodeDof;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.filechooser.FileSystemView;
import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import CGAL.Kernel.Point_3;
import CGAL.Polyhedron_3.Polyhedron_3;
import vtk.vtkCellArray;
import vtk.vtkIdList;
import vtk.vtkPoints;
import vtk.vtkUnstructuredGrid;
import vtk.vtkUnstructuredGridWriter;

/**
 * A class representing VTK persistence.
 * @author Kelson Wolff & Roque Pitangueira
 * @since September, 2018
 */
public class PersistenceAsVtk extends PersistenceAsXml {
  
  private static final long serialVersionUID = 1L;
  private String SolidFileName;
  private String SurfaceDiscontinuityFileName;
  
  /**
   * Generates an Insane Model Object from a XML file. The AXIOM (Axis2 api) is used to handle the reading of the xml
   * @param fileName The output file name
   * @throws Exception An Exception can be thrown
   */
  public void fillInsaneFromFile(String fileName) throws Exception {
    super.fillInsaneFromFile(fileName);
    if (super.getModel() instanceof GFemModel) {
      getSolid3DFileName();
      getCrack2DFileName();
      fillSurfaceDiscontinuityByGfemListFromFile(fileName);
      setPathToSurfaceDiscontinuityByGfem(0);
    }
  }
  
  /**
   * Generates a XML file from the Insane Model Object. The AXIOM (Axis2 api) is used to handle the creation of the xml.
   */
  public void fillFileFromModelInputData() {
    super.fillFileFromModelInputData();
    if (super.getModel() instanceof GFemModel) {
      if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0) {
        fillFileFromSurfaceDiscontinuitiesByGfemInputData();
      }
    }
  }
  
  /**
   * Generates a XML file from the Insane Model Object. The AXIOM (Axis2 api) is used to handle the creation of the xml.
   */
  public void fillFileFromModelOutputData() {
    super.fillFileFromModelOutputData();
    if (super.getModel() instanceof GFemModel) {
      if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0) {
        computeSifs();
        int nStep = -1;
        int nIteration = -1;
        if (this.getSolution() instanceof StaticEquilibriumPath) {
          nStep = ((StaticEquilibriumPath) super.getSolution()).getStep().getLabel();
          nIteration = ((StaticEquilibriumPath) super.getSolution()).getStep().getCurrentIteration();
        }
        setPathToSurfaceDiscontinuityByGfem(nStep);
        if (nStep == 0) {
          //fillVtkTetrahedronGeometryFileFromSurfaceDiscontinuity(nStep);
          fillVtkCohesiveCrackIntegrationPointsFileFromSurfaceDiscontinuity(nStep);
        } else {
          fillFileFromSurfaceDiscontinuitiesByGfemOutputData();
          fillVtkFilesFromDisplacedMesh(nStep);
          //fillVtkTipNormalVectorsFileFromSurfaceDiscontinuity(nStep);
          //fillVtkEnrichedNodesFileFromSurfaceDiscontinuity(nStep);
          //fillVtkNormalVectorsFileFromSurfaceDiscontinuity(nStep);
          fillSifsFileFromSurfaceDiscontinuity(nStep);
          //fillVtkDcmPointsFileFromSurfaceDiscontinuity(nStep);
          fillVtkDcmTipVerticesDataFileFromSurfaceDiscontinuity1(nStep);
          fillVtkDcmTipVerticesDataFileFromSurfaceDiscontinuity2(nStep);
          //fillVtkUpdatedTipPointsFileFromSurfaceDiscontinuity(nStep);
          //fillVtkTriangleError1FileFromSurfaceDiscontinuity();
          fillVtkIntegrationPointsCrackInitiationFileFromSurfaceDiscontinuity(nStep);
          fillVtkCohesiveCrackIntegrationPointsFileFromSurfaceDiscontinuity(nStep);
          fillVtkCrackTipPointsFileFromSurfaceDiscontinuity(nStep);
          fillVtkSurfaceTipEdgesPointsFileFromSurfaceDiscontinuity(nStep);
          //fillVtkDisplacementJumpFileFromSurfaceDiscontinuity(nStep, nIteration);
        }
        //fillVtkSurfaceFrontFileFromSurfaceDiscontinuity(nStep);
        fillVtkSurfaceFileFromSurfaceDiscontinuity(nStep);
        
        /*boolean thereWasCrackPropagation = surfaceDiscontinuity.getThereWasCrackPropagation();
        if (thereWasCrackPropagation) {
          surfaceDiscontinuity.unenrichingNodes();
          surfaceDiscontinuity.setThereWasCrackPropagation(false);
        } */
      }
    }
  }
  
  public void getSolid3DFileName() {
    JFileChooser jfc = new JFileChooser(FileSystemView.getFileSystemView().getHomeDirectory());
    jfc.setDialogTitle("Select a vtk file containing the SOLID3D data");
    jfc.setAcceptAllFileFilterUsed(false);
    FileNameExtensionFilter filter = new FileNameExtensionFilter("vtk files", "vtk");
    jfc.addChoosableFileFilter(filter);
    int returnValue = jfc.showOpenDialog(null);
    if (returnValue == JFileChooser.APPROVE_OPTION) {
      SolidFileName = jfc.getSelectedFile().getPath();
    }
  }
  
  public void getCrack2DFileName() {
    JFileChooser jfc = new JFileChooser(FileSystemView.getFileSystemView().getHomeDirectory());
    jfc.setDialogTitle("Select a vtk file containing the CRACK2D data");
    jfc.setAcceptAllFileFilterUsed(false);
    FileNameExtensionFilter filter = new FileNameExtensionFilter("vtk files", "vtk");
    jfc.addChoosableFileFilter(filter);
    int returnValue = jfc.showOpenDialog(null);
    if (returnValue == JFileChooser.APPROVE_OPTION) {
      SurfaceDiscontinuityFileName = jfc.getSelectedFile().getPath();
    }
  }
  
  /**
   * This method fills the surface discontinuity by GFEM list.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  @SuppressWarnings("unchecked")
  public void fillSurfaceDiscontinuityByGfemListFromFile(String fileName) throws Exception {
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // Read "<SurfaceDiscontinuityList ...>"
      OMElement discontinuityListElement = modelElement.getFirstChildWithName(new QName(ns, "SurfaceDiscontinuityList"));
      if (!(discontinuityListElement == null)) {
        Iterator<OMElement> discontinuityListIter = discontinuityListElement.getChildElements();
        while (discontinuityListIter.hasNext()) {
          OMElement discontinuityNode = discontinuityListIter.next();
          if (!(discontinuityNode == null) && (discontinuityNode.getLocalName().trim().equals("SurfaceDiscontinuity"))) {
            if (discontinuityNode.getAttributeValue(new QName(null, "class")).trim().equals("SurfaceDiscontinuityByGfem")) {
              DiscontinuityType = discontinuityNode.getAttributeValue(new QName(null, "class")).trim();
              String label = "";
              String solid = this.SolidFileName;
              String surface = this.SurfaceDiscontinuityFileName;
              int numIntPoints = 100;
              int numAddBranchEnrLayers = 0;
              double displacedMeshScaleFactor = 1.0;
              boolean discardBranchEnrichedElementsOnDcmComputations = false;
              boolean treatBlendingElements = false;
              boolean offsetSurfaceDiscontinuity = false;
              int polynomialEnrichmentDegree = 0;
              double[] globalCrackFrontTangentVector = null;
              double[] globalCrackFrontConormalVector = null;
              double[] globalCrackFrontNormalVector = null;
              boolean isCohesiveCrack = false;
              boolean crackMustCompletelySplitTheSolid = false;
              double prescribedCrackFrontAdvance = 0.0;
              double phiCCWAboveFactor = 0.0;
              double[] fixedCrackDirectionVector = null;
              double[] polynomialEnrichmentRegionVertex1 = null;
              double[] polynomialEnrichmentRegionVertex2 = null;
              boolean applyAveragedAdvanceVector = false;
              boolean isSGFEM = false;
              boolean isCohesiveCrackLengthControl = false;
              double notchLength = 0;
              double rateOfHybridCriterionForCrackDirection = 0;

              // Read "<label ...>"
              label = discontinuityNode.getAttributeValue(new QName(null, "label")).trim();
              
              // Read "<NumberOfIntegrationPoints ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "NumberOfIntegrationPoints"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                numIntPoints = Integer.parseInt(stk.nextToken());
              } // end of Read "<NumberOfIntegrationPoints ...>"
              
              // Read "<NumberOfAdditionalBranchEnrichedLayers ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "NumberOfAdditionalBranchEnrichedLayers"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                numAddBranchEnrLayers = Integer.parseInt(stk.nextToken());
              } // end of Read "<NumberOfAdditionalBranchEnrichedLayers ...>"
              
              // Read "<DiscardBranchEnrichedElementsOnDCMComputations ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "DiscardBranchEnrichedElementsOnDCMComputations"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                discardBranchEnrichedElementsOnDcmComputations = Boolean.parseBoolean(stk.nextToken());
              } // end of Read "<DiscardBranchEnrichedElementsOnDCMComputations ...>"
              
              // Read "<TreatBlendingElements ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "TreatBlendingElements"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                treatBlendingElements = Boolean.parseBoolean(stk.nextToken());
              } // end of Read "<TreatBlendingElements ...>"
              
              // Read "<OffsetSurfaceDiscontinuity ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "OffsetSurfaceDiscontinuity"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                offsetSurfaceDiscontinuity = Boolean.parseBoolean(stk.nextToken());
              } // end of Read "<OffsetSurfaceDiscontinuity ...>"
              
              // Read "<DisplacedMeshScaleFactor ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "DisplacedMeshScaleFactor"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                displacedMeshScaleFactor = Double.parseDouble(stk.nextToken());
              } // end of Read "<DisplacedMeshScaleFactor ...>"
              
              // Read "<PolynomialEnrichmentDegree ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "PolynomialEnrichmentDegree"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                polynomialEnrichmentDegree = Integer.parseInt(stk.nextToken());
              } // end of Read "<PolynomialEnrichmentDegree ...>"
              
              // Read "<PolynomialEnrichmentRegionVertex1 ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "PolynomialEnrichmentRegionVertex1"));
              if (!(xmlElement == null)) {
                String perv1 = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(perv1, " ");
                polynomialEnrichmentRegionVertex1 = new double[stk.countTokens()];
                int i = 0;
                while (stk.hasMoreTokens()) {
                  polynomialEnrichmentRegionVertex1[i] = Double.parseDouble(stk.nextToken());
                  i++;
                }
              } // end of Read "<PolynomialEnrichmentRegionVertex1 ...>"
              
              // Read "<PolynomialEnrichmentRegionVertex2 ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "PolynomialEnrichmentRegionVertex2"));
              if (!(xmlElement == null)) {
                String perv2 = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(perv2, " ");
                polynomialEnrichmentRegionVertex2 = new double[stk.countTokens()];
                int i = 0;
                while (stk.hasMoreTokens()) {
                  polynomialEnrichmentRegionVertex2[i] = Double.parseDouble(stk.nextToken());
                  i++;
                }
              } // end of Read "<PolynomialEnrichmentRegionVertex2 ...>"
              
              // Read "<GlobalCrackFrontConormalVector ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "GlobalCrackFrontConormalVector"));
              if (!(xmlElement == null)) {
                String gcftv = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(gcftv, " ");
                globalCrackFrontConormalVector = new double[stk.countTokens()];
                int i = 0;
                while (stk.hasMoreTokens()) {
                  globalCrackFrontConormalVector[i] = Double.parseDouble(stk.nextToken());
                  i++;
                }
              } // end of Read "<GlobalCrackFrontConormalVector ...>"
              
              // Read "<GlobalCrackFrontNormalVector ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "GlobalCrackFrontNormalVector"));
              if (!(xmlElement == null)) {
                String gcftv = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(gcftv, " ");
                globalCrackFrontNormalVector = new double[stk.countTokens()];
                int i = 0;
                while (stk.hasMoreTokens()) {
                  globalCrackFrontNormalVector[i] = Double.parseDouble(stk.nextToken());
                  i++;
                }
              } // end of Read "<GlobalCrackFrontNormalVector ...>"
              
              // Read "<GlobalCrackFrontTangentVector ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "GlobalCrackFrontTangentVector"));
              if (!(xmlElement == null)) {
                String gcftv = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(gcftv, " ");
                globalCrackFrontTangentVector = new double[stk.countTokens()];
                int i = 0;
                while (stk.hasMoreTokens()) {
                  globalCrackFrontTangentVector[i] = Double.parseDouble(stk.nextToken());
                  i++;
                }
              } // end of Read "<GlobalCrackFrontTangentVector ...>"
              
              // Read "<PhiCCWAboveFactor ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "PhiCCWAboveFactor"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                phiCCWAboveFactor = Double.parseDouble(stk.nextToken());
              } // end of Read "<PhiCCWAboveFactor ...>"
              
              // Read "<IsCohesiveCrack ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "IsCohesiveCrack"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                isCohesiveCrack = Boolean.parseBoolean(stk.nextToken());
              } // end of Read "<IsCohesiveCrack ...>"
              
              // Read "<PrescribedCrackFrontAdvance ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "PrescribedCrackFrontAdvance"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                prescribedCrackFrontAdvance = Double.parseDouble(stk.nextToken());
              } // end of Read "<PrescribedCrackFrontAdvance ...>"
              
              // Read "<CrackMustCompletelySplitTheSolid ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "CrackMustCompletelySplitTheSolid"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                crackMustCompletelySplitTheSolid = Boolean.parseBoolean(stk.nextToken());
              } // end of Read "<CrackMustCompletelySplitTheSolid ...>"
              
              // Read "<FixedCrackDirectionVector ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "FixedCrackDirectionVector"));
              if (!(xmlElement == null)) {
                String gcftv = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(gcftv, " ");
                fixedCrackDirectionVector = new double[stk.countTokens()];
                int i = 0;
                while (stk.hasMoreTokens()) {
                  fixedCrackDirectionVector[i] = Double.parseDouble(stk.nextToken());
                  i++;
                }
              } // end of Read "<FixedCrackDirectionVector ...>"
              
              // Read "<ApplyAveragedAdvanceVector ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "ApplyAveragedAdvanceVector"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                applyAveragedAdvanceVector = Boolean.parseBoolean(stk.nextToken());
              } // end of Read "<ApplyAveragedAdvanceVector ...>"
              
              // Read "<IsSGFEM ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "IsSGFEM"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                isSGFEM = Boolean.parseBoolean(stk.nextToken());
              } // end of Read "<IsSGFEM ...>"
              
              // Read "<IsCohesiveCrackLengthControl ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "IsCohesiveCrackLengthControl"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                isCohesiveCrackLengthControl = Boolean.parseBoolean(stk.nextToken());
              } // end of Read "<IsCohesiveCrackLengthControl ...>"
              
              // Read "<NotchLength ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "NotchLength"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                notchLength = Double.parseDouble(stk.nextToken());
              } // end of Read "<NotchLength ...>"
              
              // Read "<RateOfHybridCriterionForCrackDirection ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "RateOfHybridCriterionForCrackDirection"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                rateOfHybridCriterionForCrackDirection = Double.parseDouble(stk.nextToken());
              } // end of Read "<RateOfHybridCriterionForCrackDirection ...>"

              if (DiscontinuityType.equals("SurfaceDiscontinuityByGfem")) {
                SurfaceDiscontinuityByGfem sd = new SurfaceDiscontinuityByGfem(label, solid, surface, super.getModel(), numIntPoints, numAddBranchEnrLayers, 
                    discardBranchEnrichedElementsOnDcmComputations, treatBlendingElements, offsetSurfaceDiscontinuity, displacedMeshScaleFactor,
                    polynomialEnrichmentDegree, globalCrackFrontTangentVector, globalCrackFrontConormalVector, globalCrackFrontNormalVector, 
                    isCohesiveCrack, prescribedCrackFrontAdvance, notchLength, phiCCWAboveFactor, crackMustCompletelySplitTheSolid, fixedCrackDirectionVector,
                    polynomialEnrichmentRegionVertex1, polynomialEnrichmentRegionVertex2, applyAveragedAdvanceVector, isSGFEM, isCohesiveCrackLengthControl,
                    rateOfHybridCriterionForCrackDirection);

                ((GFemModel) super.getModel()).getDiscontinuities2().add(sd);
                ((GFemModel) super.getModel()).setDiscontinuityType(DiscontinuityType);
                ListIterator<Element> elms = ((GFemModel) super.getModel()).getElementsList().listIterator();
                while (elms.hasNext()) {
                  Element elm = elms.next();
                  ((GFemElement) elm).setDiscontinuityType(DiscontinuityType);
                  elm.getElementValues().put("SurfaceDiscontinuityByGfem", true);
                }
              } 
            }
          }
        }
      }
    } catch (Exception e) {
      System.out.println("Error fill surface discontinuity by GFEM List!");
      System.out.println(e.getLocalizedMessage());
      throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
    }
  }
  
  /**
   * Creates VTK files containing the displaced mesh.
   * @param scaleFactor the scale factor used to scale the displaced mesh
   * @param nStep the number of the current step
   */
  @SuppressWarnings("unchecked")
  public void fillVtkFilesFromDisplacedMesh1(double scaleFactor, int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0 
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {
      
      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);
      ListIterator<Element> elms = ((GFemModel) super.getModel()).getElementsList().listIterator();
      while (elms.hasNext()) {
        Element elm = elms.next();
        Vector<IMatrix> points = ((Vector<IMatrix>)elm.getElementValues("mPoints"));
        Vector<Integer> pointIsAbove = (Vector<Integer>) elm.getElementValues("mPointIsAbove");
        //Vector<Integer> mBranchEnrichedVertexIds = (Vector<Integer>) elm.getElementValues("mBranchEnrichedVertexIds");
        Vector<Double> mPointsR = (Vector<Double>) elm.getElementValues("mPointsR");
        Vector<Double> mPointsPhi = (Vector<Double>) elm.getElementValues("mPointsPhi");
        for (int i = 0; i < points.size(); i++) {
          IMatrix initialPosition = points.get(i);
          
          /*double r = 0.0;
          double phi = 0.0;
          Point_3 currentPointCgal = new Point_3(initialPosition.getElement(0, 0), initialPosition.getElement(1, 0), initialPosition.getElement(2, 0));
          if (i < 4 && mBranchEnrichedVertexIds.size() != 0) {
            HashMap<String, Double> rAndPhi = surfaceDiscontinuity.getGeometryHandler().getRAndPhiOfPointDependentOnCutFront(currentPointCgal, mPointsR.get(i), mPointsPhi.get(i));
            r = rAndPhi.get("r");
            phi = rAndPhi.get("phi");
          } else if (mBranchEnrichedVertexIds.size() != 0) {
            r = surfaceDiscontinuity.getGeometryHandler().getROfPoint(currentPointCgal);
            phi = Math.PI * (pointIsAbove.get(i) * 2 - 1);
          } */
          
          double r = mPointsR.get(i);
          double phi = mPointsPhi.get(i);
          
          double[] pointGlobalCoords = {initialPosition.getElement(0, 0), initialPosition.getElement(1, 0), initialPosition.getElement(2, 0)};
          IMatrix pointDisplacement = surfaceDiscontinuity.giveMeDisplacement(pointGlobalCoords, elm, pointIsAbove.get(i), r, phi);
          IMatrix xDisplaced = initialPosition.add2(pointDisplacement.scale2(scaleFactor));
          ((Vector<IMatrix>)elm.getElementValues("mPointsDisplaced")).set(i, xDisplaced);
        }
      }

      // WRITE THE ELEMENTS INTO FILES
      //write output for displaced object
      vtkPoints pointContainerVtk = new vtkPoints();
      vtkCellArray triangleContainerVtk = new vtkCellArray();
      vtkPoints pointContainerVtkuncut = new vtkPoints();
      vtkCellArray triangleContainerVtkuncut = new vtkCellArray();
      vtkPoints pointContainerVtkcompleteCutBelow = new vtkPoints();
      vtkCellArray triangleContainerVtkcompleteCutBelow = new vtkCellArray();
      vtkPoints pointContainerVtkcompleteCutAbove = new vtkPoints();
      vtkCellArray triangleContainerVtkcompleteCutAbove = new vtkCellArray();
      vtkPoints pointContainerVtkpartialCutBelow = new vtkPoints();
      vtkCellArray triangleContainerVtkpartialCutBelow = new vtkCellArray();
      vtkPoints pointContainerVtkpartialCutAbove = new vtkPoints();
      vtkCellArray triangleContainerVtkpartialCutAbove = new vtkCellArray();


      int numberOfAlreadyExistingPoints = 0;
      int numberOfAlreadyExistingPointsuncut = 0;
      int numberOfAlreadyExistingPointsccb = 0;
      int numberOfAlreadyExistingPointscca = 0;
      int numberOfAlreadyExistingPointspcb = 0;
      int numberOfAlreadyExistingPointspca = 0;
      int plotdisplaced = 1;

      elms = ((GFemModel) super.getModel()).getElementsList().listIterator();
      while (elms.hasNext()) {
        GFemElement elm = (GFemElement) elms.next();
        Vector<Integer> mTriangleAbove = (Vector<Integer>) elm.getElementValues("mTriangleAbove");
        Vector<IMatrix> mConnectTriangle = (Vector<IMatrix>) elm.getElementValues("mConnectTriangle");
        Vector<IMatrix> mPoints = (Vector<IMatrix>) elm.getElementValues("mPoints");
        Vector<IMatrix> mPointsDisplaced = (Vector<IMatrix>) elm.getElementValues("mPointsDisplaced");
        Vector<Integer> mTriangleInFaceId = (Vector<Integer>) elm.getElementValues("mTriangleInFaceId");
        int[][] mNeighboursOfFaces = (int[][]) elm.getElementValues("mNeighboursOfFaces");
        int mTetrahedronIsSeparated = (int)elm.getElementValues("mTetrahedronIsSeparated");
        int mTetrahedronIsPartiallySeparated = (int)elm.getElementValues("mTetrahedronIsPartiallySeparated");
        if (mTetrahedronIsSeparated == 0 && mTetrahedronIsPartiallySeparated == 0) {
          Vector<Integer> cellIds = new Vector<Integer>();
          surfaceDiscontinuity.getCellIdsForVtkOutput(-1, cellIds, mTriangleAbove, mConnectTriangle);
          numberOfAlreadyExistingPointsuncut = tetrahedronToVtkContainer(plotdisplaced, cellIds, numberOfAlreadyExistingPointsuncut,
              pointContainerVtkuncut, triangleContainerVtkuncut, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          numberOfAlreadyExistingPoints = tetrahedronToVtkContainer(plotdisplaced, cellIds, numberOfAlreadyExistingPoints, 
              pointContainerVtk, triangleContainerVtk, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
        } else if (mTetrahedronIsSeparated == 1) {
          Vector<Integer> cellIdsb = new Vector<Integer>();
          surfaceDiscontinuity.getCellIdsForVtkOutput(0, cellIdsb, mTriangleAbove, mConnectTriangle);
          numberOfAlreadyExistingPointsccb = tetrahedronToVtkContainer(plotdisplaced, cellIdsb, numberOfAlreadyExistingPointsccb,
              pointContainerVtkcompleteCutBelow, triangleContainerVtkcompleteCutBelow, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          numberOfAlreadyExistingPoints = tetrahedronToVtkContainer(plotdisplaced, cellIdsb, numberOfAlreadyExistingPoints, 
              pointContainerVtk, triangleContainerVtk, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          Vector<Integer> cellIdsa = new Vector<Integer>();
          surfaceDiscontinuity.getCellIdsForVtkOutput(1, cellIdsa, mTriangleAbove, mConnectTriangle);
          numberOfAlreadyExistingPointscca = tetrahedronToVtkContainer(plotdisplaced, cellIdsa, numberOfAlreadyExistingPointscca,
              pointContainerVtkcompleteCutAbove, triangleContainerVtkcompleteCutAbove, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          numberOfAlreadyExistingPoints = tetrahedronToVtkContainer(plotdisplaced, cellIdsa, numberOfAlreadyExistingPoints, 
              pointContainerVtk, triangleContainerVtk, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
        } else if (mTetrahedronIsPartiallySeparated == 1) {
          Vector<Integer> cellIdsb = new Vector<Integer>();
          surfaceDiscontinuity.getCellIdsForVtkOutput(0, cellIdsb, mTriangleAbove, mConnectTriangle);
          numberOfAlreadyExistingPointspcb = tetrahedronToVtkContainer(plotdisplaced, cellIdsb, numberOfAlreadyExistingPointspcb,
              pointContainerVtkpartialCutBelow, triangleContainerVtkpartialCutBelow, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          numberOfAlreadyExistingPoints = tetrahedronToVtkContainer(plotdisplaced, cellIdsb, numberOfAlreadyExistingPoints, 
              pointContainerVtk, triangleContainerVtk, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          Vector<Integer> cellIdsa = new Vector<Integer>();
          surfaceDiscontinuity.getCellIdsForVtkOutput(1, cellIdsa, mTriangleAbove, mConnectTriangle);
          numberOfAlreadyExistingPointspca = tetrahedronToVtkContainer(plotdisplaced, cellIdsa, numberOfAlreadyExistingPointspca,
              pointContainerVtkpartialCutAbove, triangleContainerVtkpartialCutAbove, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          numberOfAlreadyExistingPoints = tetrahedronToVtkContainer(plotdisplaced, cellIdsa, numberOfAlreadyExistingPoints, 
              pointContainerVtk, triangleContainerVtk, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
        }
      }

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("DISPLACED_MESH").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }

      // all elements
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename = new StringBuilder(sbBaseFileName);
      completeFilename.append("STEP-").append(fmt.format(nStep)); 
      completeFilename.append("-GXFEM_Visualization");
      completeFilename.append(".vtk"); 
      vtkUnstructuredGrid myGridTopoDebug = new vtkUnstructuredGrid();
      myGridTopoDebug.SetPoints(pointContainerVtk);
      myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtk);
      vtkUnstructuredGridWriter writerTopoDebug = new vtkUnstructuredGridWriter();
      writerTopoDebug.SetInputData(myGridTopoDebug);
      writerTopoDebug.SetFileName(completeFilename.toString());
      writerTopoDebug.Update();
      writerTopoDebug.Write();
      
      if (nStep == -1) {
        // uncut elements
        StringBuilder completeFilenameuncut = new StringBuilder(sbBaseFileName);
        completeFilenameuncut.append("STEP-").append(fmt.format(nStep));
        completeFilenameuncut.append("-GXFEM_Visualization_Uncut_Elements");
        completeFilenameuncut.append(".vtk");
        myGridTopoDebug.SetPoints(pointContainerVtkuncut);
        myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtkuncut);
        writerTopoDebug.SetInputData(myGridTopoDebug);
        writerTopoDebug.SetFileName(completeFilenameuncut.toString());
        writerTopoDebug.Update();
        writerTopoDebug.Write();
        // completely cut elements below the cut
        StringBuilder completeFilenameccb = new StringBuilder(sbBaseFileName);
        completeFilenameccb.append("STEP-").append(fmt.format(nStep));
        completeFilenameccb.append("-GXFEM_Visualization_Completely_Cut_Below");
        completeFilenameccb.append(".vtk");
        myGridTopoDebug.SetPoints(pointContainerVtkcompleteCutBelow);
        myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtkcompleteCutBelow);
        writerTopoDebug.SetInputData(myGridTopoDebug);
        writerTopoDebug.SetFileName(completeFilenameccb.toString());
        writerTopoDebug.Update();
        writerTopoDebug.Write();
        // completely cut elements above the cut
        StringBuilder completeFilenamecca = new StringBuilder(sbBaseFileName);
        completeFilenamecca.append("STEP-").append(fmt.format(nStep));
        completeFilenamecca.append("-GXFEM_Visualization_Completely_Cut_Above");
        completeFilenamecca.append(".vtk");
        myGridTopoDebug.SetPoints(pointContainerVtkcompleteCutAbove);
        myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtkcompleteCutAbove);
        writerTopoDebug.SetInputData(myGridTopoDebug);
        writerTopoDebug.SetFileName(completeFilenamecca.toString());
        writerTopoDebug.Update();
        writerTopoDebug.Write();
        // partially cut elements below the cut
        StringBuilder completeFilenamepcb = new StringBuilder(sbBaseFileName);
        completeFilenamepcb.append("STEP-").append(fmt.format(nStep));
        completeFilenamepcb.append("-GXFEM_Visualization_Partially_Cut_Below");
        completeFilenamepcb.append(".vtk");
        myGridTopoDebug.SetPoints(pointContainerVtkpartialCutBelow);
        myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtkpartialCutBelow);
        writerTopoDebug.SetInputData(myGridTopoDebug);
        writerTopoDebug.SetFileName(completeFilenamepcb.toString());
        writerTopoDebug.Update();
        writerTopoDebug.Write();
        // partially cut elements above the cut
        StringBuilder completeFilenamepca = new StringBuilder(sbBaseFileName);
        completeFilenamepca.append("STEP-").append(fmt.format(nStep));
        completeFilenamepca.append("-GXFEM_Visualization_Partially_Cut_Above");
        completeFilenamepca.append(".vtk");
        myGridTopoDebug.SetPoints(pointContainerVtkpartialCutAbove);
        myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtkpartialCutAbove);
        writerTopoDebug.SetInputData(myGridTopoDebug);
        writerTopoDebug.SetFileName(completeFilenamepca.toString());
        writerTopoDebug.Update();
        writerTopoDebug.Write();
      }
      
      pointContainerVtk.Delete();
      triangleContainerVtk.Delete();
      pointContainerVtkuncut.Delete();
      triangleContainerVtkuncut.Delete();
      pointContainerVtkcompleteCutBelow.Delete();
      triangleContainerVtkcompleteCutBelow.Delete();
      pointContainerVtkcompleteCutAbove.Delete();
      triangleContainerVtkcompleteCutAbove.Delete();
      pointContainerVtkpartialCutBelow.Delete();
      triangleContainerVtkpartialCutBelow.Delete();
      pointContainerVtkpartialCutAbove.Delete();
      triangleContainerVtkpartialCutAbove.Delete();
      myGridTopoDebug.Delete();
      writerTopoDebug.Delete();
    }

  }
  
  /**
   * Creates VTK files containing the displaced mesh.
   * @param nStep the number of the current step
   */
  @SuppressWarnings("unchecked")
  public void fillVtkFilesFromDisplacedMesh(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0 
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // WRITE THE ELEMENTS INTO FILES
      //write output for displaced object
      vtkPoints pointContainerVtk = new vtkPoints();
      vtkCellArray triangleContainerVtk = new vtkCellArray();
      vtkPoints pointContainerVtkuncut = new vtkPoints();
      vtkCellArray triangleContainerVtkuncut = new vtkCellArray();
      vtkPoints pointContainerVtkcompleteCutBelow = new vtkPoints();
      vtkCellArray triangleContainerVtkcompleteCutBelow = new vtkCellArray();
      vtkPoints pointContainerVtkcompleteCutAbove = new vtkPoints();
      vtkCellArray triangleContainerVtkcompleteCutAbove = new vtkCellArray();
      vtkPoints pointContainerVtkpartialCutBelow = new vtkPoints();
      vtkCellArray triangleContainerVtkpartialCutBelow = new vtkCellArray();
      vtkPoints pointContainerVtkpartialCutAbove = new vtkPoints();
      vtkCellArray triangleContainerVtkpartialCutAbove = new vtkCellArray();


      int numberOfAlreadyExistingPoints = 0;
      int numberOfAlreadyExistingPointsuncut = 0;
      int numberOfAlreadyExistingPointsccb = 0;
      int numberOfAlreadyExistingPointscca = 0;
      int numberOfAlreadyExistingPointspcb = 0;
      int numberOfAlreadyExistingPointspca = 0;
      int plotdisplaced = 1;

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);
      ListIterator<Element> elms = ((GFemModel) super.getModel()).getElementsList().listIterator();
      while (elms.hasNext()) {
        GFemElement elm = (GFemElement) elms.next();
        Vector<Integer> mTriangleAbove = (Vector<Integer>) elm.getElementValues("previous_mTriangleAbove");
        if (mTriangleAbove == null || mTriangleAbove.isEmpty()) {
          mTriangleAbove = (Vector<Integer>) elm.getElementValues("mTriangleAbove");
        }
        Vector<IMatrix> mConnectTriangle = (Vector<IMatrix>) elm.getElementValues("previous_mConnectTriangle");
        if (mConnectTriangle == null || mConnectTriangle.isEmpty()) {
          mConnectTriangle = (Vector<IMatrix>) elm.getElementValues("mConnectTriangle");
        }
        Vector<IMatrix> mPoints = (Vector<IMatrix>) elm.getElementValues("previous_mPoints");
        if (mPoints == null || mPoints.isEmpty()) {
          mPoints = (Vector<IMatrix>) elm.getElementValues("mPoints");
        }
        Vector<IMatrix> mPointsDisplaced = (Vector<IMatrix>) elm.getElementValues("previous_mPointsDisplaced");
        if (mPointsDisplaced == null || mPointsDisplaced.isEmpty()) {
          mPointsDisplaced = (Vector<IMatrix>) elm.getElementValues("mPointsDisplaced");
        }
        Vector<Integer> mTriangleInFaceId = (Vector<Integer>) elm.getElementValues("previous_mTriangleInFaceId");
        if (mTriangleInFaceId == null || mTriangleInFaceId.isEmpty()) {
          mTriangleInFaceId = (Vector<Integer>) elm.getElementValues("mTriangleInFaceId");
        }
        int[][] mNeighboursOfFaces = (int[][]) elm.getElementValues("previous_mNeighboursOfFaces");
        if (mNeighboursOfFaces == null || mNeighboursOfFaces.length == 0) {
          mNeighboursOfFaces = (int[][]) elm.getElementValues("mNeighboursOfFaces");
        }
        int mTetrahedronIsSeparated;
        if (elm.getElementValues("previous_mTetrahedronIsSeparated") != null) {
          mTetrahedronIsSeparated = (int)elm.getElementValues("previous_mTetrahedronIsSeparated");
        } else {
          mTetrahedronIsSeparated = 0;
        }
        int mTetrahedronIsPartiallySeparated;
        if (elm.getElementValues("previous_mTetrahedronIsPartiallySeparated") != null) {
          mTetrahedronIsPartiallySeparated = (int)elm.getElementValues("previous_mTetrahedronIsPartiallySeparated");
        } else {
          mTetrahedronIsPartiallySeparated = 0;
        }
        if (mTetrahedronIsSeparated == 0 && mTetrahedronIsPartiallySeparated == 0) {
          Vector<Integer> cellIds = new Vector<Integer>();
          surfaceDiscontinuity.getCellIdsForVtkOutput(-1, cellIds, mTriangleAbove, mConnectTriangle);
          numberOfAlreadyExistingPointsuncut = tetrahedronToVtkContainer(plotdisplaced, cellIds, numberOfAlreadyExistingPointsuncut,
              pointContainerVtkuncut, triangleContainerVtkuncut, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          numberOfAlreadyExistingPoints = tetrahedronToVtkContainer(plotdisplaced, cellIds, numberOfAlreadyExistingPoints, 
              pointContainerVtk, triangleContainerVtk, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
        } else if (mTetrahedronIsSeparated == 1) {
          Vector<Integer> cellIdsb = new Vector<Integer>();
          surfaceDiscontinuity.getCellIdsForVtkOutput(0, cellIdsb, mTriangleAbove, mConnectTriangle);
          numberOfAlreadyExistingPointsccb = tetrahedronToVtkContainer(plotdisplaced, cellIdsb, numberOfAlreadyExistingPointsccb,
              pointContainerVtkcompleteCutBelow, triangleContainerVtkcompleteCutBelow, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          numberOfAlreadyExistingPoints = tetrahedronToVtkContainer(plotdisplaced, cellIdsb, numberOfAlreadyExistingPoints, 
              pointContainerVtk, triangleContainerVtk, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          Vector<Integer> cellIdsa = new Vector<Integer>();
          surfaceDiscontinuity.getCellIdsForVtkOutput(1, cellIdsa, mTriangleAbove, mConnectTriangle);
          numberOfAlreadyExistingPointscca = tetrahedronToVtkContainer(plotdisplaced, cellIdsa, numberOfAlreadyExistingPointscca,
              pointContainerVtkcompleteCutAbove, triangleContainerVtkcompleteCutAbove, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          numberOfAlreadyExistingPoints = tetrahedronToVtkContainer(plotdisplaced, cellIdsa, numberOfAlreadyExistingPoints, 
              pointContainerVtk, triangleContainerVtk, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
        } else if (mTetrahedronIsPartiallySeparated == 1) {
          Vector<Integer> cellIdsb = new Vector<Integer>();
          surfaceDiscontinuity.getCellIdsForVtkOutput(0, cellIdsb, mTriangleAbove, mConnectTriangle);
          numberOfAlreadyExistingPointspcb = tetrahedronToVtkContainer(plotdisplaced, cellIdsb, numberOfAlreadyExistingPointspcb,
              pointContainerVtkpartialCutBelow, triangleContainerVtkpartialCutBelow, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          numberOfAlreadyExistingPoints = tetrahedronToVtkContainer(plotdisplaced, cellIdsb, numberOfAlreadyExistingPoints, 
              pointContainerVtk, triangleContainerVtk, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          Vector<Integer> cellIdsa = new Vector<Integer>();
          surfaceDiscontinuity.getCellIdsForVtkOutput(1, cellIdsa, mTriangleAbove, mConnectTriangle);
          numberOfAlreadyExistingPointspca = tetrahedronToVtkContainer(plotdisplaced, cellIdsa, numberOfAlreadyExistingPointspca,
              pointContainerVtkpartialCutAbove, triangleContainerVtkpartialCutAbove, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
          numberOfAlreadyExistingPoints = tetrahedronToVtkContainer(plotdisplaced, cellIdsa, numberOfAlreadyExistingPoints, 
              pointContainerVtk, triangleContainerVtk, mPoints, mPointsDisplaced, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);
        }
      }

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("DISPLACED_MESH").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }

      // all elements
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename = new StringBuilder(sbBaseFileName);
      completeFilename.append("STEP-").append(fmt.format(nStep - 1)); 
      completeFilename.append("-GXFEM_Visualization");
      completeFilename.append(".vtk"); 
      vtkUnstructuredGrid myGridTopoDebug = new vtkUnstructuredGrid();
      myGridTopoDebug.SetPoints(pointContainerVtk);
      myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtk);
      vtkUnstructuredGridWriter writerTopoDebug = new vtkUnstructuredGridWriter();
      writerTopoDebug.SetInputData(myGridTopoDebug);
      writerTopoDebug.SetFileName(completeFilename.toString());
      writerTopoDebug.Update();
      writerTopoDebug.Write();
      
      //if (nStep == -1) {
        // uncut elements
        /*StringBuilder completeFilenameuncut = new StringBuilder(sbBaseFileName);
        completeFilenameuncut.append("STEP-").append(fmt.format(nStep));
        completeFilenameuncut.append("-GXFEM_Visualization_Uncut_Elements");
        completeFilenameuncut.append(".vtk");
        myGridTopoDebug.SetPoints(pointContainerVtkuncut);
        myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtkuncut);
        writerTopoDebug.SetInputData(myGridTopoDebug);
        writerTopoDebug.SetFileName(completeFilenameuncut.toString());
        writerTopoDebug.Update();
        writerTopoDebug.Write();
        // completely cut elements below the cut
        StringBuilder completeFilenameccb = new StringBuilder(sbBaseFileName);
        completeFilenameccb.append("STEP-").append(fmt.format(nStep));
        completeFilenameccb.append("-GXFEM_Visualization_Completely_Cut_Below");
        completeFilenameccb.append(".vtk");
        myGridTopoDebug.SetPoints(pointContainerVtkcompleteCutBelow);
        myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtkcompleteCutBelow);
        writerTopoDebug.SetInputData(myGridTopoDebug);
        writerTopoDebug.SetFileName(completeFilenameccb.toString());
        writerTopoDebug.Update();
        writerTopoDebug.Write();
        // completely cut elements above the cut
        StringBuilder completeFilenamecca = new StringBuilder(sbBaseFileName);
        completeFilenamecca.append("STEP-").append(fmt.format(nStep));
        completeFilenamecca.append("-GXFEM_Visualization_Completely_Cut_Above");
        completeFilenamecca.append(".vtk");
        myGridTopoDebug.SetPoints(pointContainerVtkcompleteCutAbove);
        myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtkcompleteCutAbove);
        writerTopoDebug.SetInputData(myGridTopoDebug);
        writerTopoDebug.SetFileName(completeFilenamecca.toString());
        writerTopoDebug.Update();
        writerTopoDebug.Write();
        // partially cut elements below the cut
        StringBuilder completeFilenamepcb = new StringBuilder(sbBaseFileName);
        completeFilenamepcb.append("STEP-").append(fmt.format(nStep));
        completeFilenamepcb.append("-GXFEM_Visualization_Partially_Cut_Below");
        completeFilenamepcb.append(".vtk");
        myGridTopoDebug.SetPoints(pointContainerVtkpartialCutBelow);
        myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtkpartialCutBelow);
        writerTopoDebug.SetInputData(myGridTopoDebug);
        writerTopoDebug.SetFileName(completeFilenamepcb.toString());
        writerTopoDebug.Update();
        writerTopoDebug.Write();
        // partially cut elements above the cut
        StringBuilder completeFilenamepca = new StringBuilder(sbBaseFileName);
        completeFilenamepca.append("STEP-").append(fmt.format(nStep));
        completeFilenamepca.append("-GXFEM_Visualization_Partially_Cut_Above");
        completeFilenamepca.append(".vtk");
        myGridTopoDebug.SetPoints(pointContainerVtkpartialCutAbove);
        myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), triangleContainerVtkpartialCutAbove);
        writerTopoDebug.SetInputData(myGridTopoDebug);
        writerTopoDebug.SetFileName(completeFilenamepca.toString());
        writerTopoDebug.Update();
        writerTopoDebug.Write();
      //} */
      
      pointContainerVtk.Delete();
      triangleContainerVtk.Delete();
      pointContainerVtkuncut.Delete();
      triangleContainerVtkuncut.Delete();
      pointContainerVtkcompleteCutBelow.Delete();
      triangleContainerVtkcompleteCutBelow.Delete();
      pointContainerVtkcompleteCutAbove.Delete();
      triangleContainerVtkcompleteCutAbove.Delete();
      pointContainerVtkpartialCutBelow.Delete();
      triangleContainerVtkpartialCutBelow.Delete();
      pointContainerVtkpartialCutAbove.Delete();
      triangleContainerVtkpartialCutAbove.Delete();
      myGridTopoDebug.Delete();
      writerTopoDebug.Delete();
    }

  }
  
  private int tetrahedronToVtkContainer(int plotDisplaced, Vector<Integer> cellIds, int numberOfAlreadyExistingPoints,
      vtkPoints pointContainerVtk, vtkCellArray cellContainerVtk, Vector<IMatrix> mPoints, Vector<IMatrix> mPointsDisplaced,
      Vector<Integer> mTriangleInFaceId, int[][] mNeighboursOfFaces, Vector<IMatrix> mConnectTriangle) {
    Vector<IMatrix> points = new Vector<IMatrix>();
    if (plotDisplaced == 1) {
      points = mPointsDisplaced;
    } else {
      points = mPoints;
    }

    Integer currentNumberOfPoints = 0;
    currentNumberOfPoints = pointsToVtkPointContainer(points, pointContainerVtk, currentNumberOfPoints);
    cellsToVtkCellContainer(cellIds, numberOfAlreadyExistingPoints, cellContainerVtk, mTriangleInFaceId, mNeighboursOfFaces, mConnectTriangle);

    numberOfAlreadyExistingPoints += currentNumberOfPoints;
    return numberOfAlreadyExistingPoints;
  }
  
  private int pointsToVtkPointContainer(Vector<IMatrix> points, vtkPoints pointContainerVtk, int numberOfPoints) {
    numberOfPoints = points.size();
    double[] currentPointDouble = new double[3];

    ListIterator<IMatrix> pointIterator = points.listIterator();
    while (pointIterator.hasNext()) {
      IMatrix currentPoint = pointIterator.next();
      for (int i = 0; i < 3; i++) {
        currentPointDouble[i] = currentPoint.getElement(i, 0);
      }
      pointContainerVtk.InsertNextPoint(currentPointDouble);
    }
    return numberOfPoints;
  }
  
  private void cellsToVtkCellContainer(Vector<Integer> cellIds, int numberOfAlreadyExistingPoints, vtkCellArray cellContainerVtk,
      Vector<Integer> mTriangleInFaceId, int[][] mNeighboursOfFaces, Vector<IMatrix> mConnectTriangle) {
    int numberOfCellNodes = 3; // this can also be provided as an input and throught that
    vtkIdList currentCell = new vtkIdList();
    ListIterator<Integer> cellIter = cellIds.listIterator();
    while (cellIter.hasNext()) {
      int cellId = cellIter.next();
      if ((mTriangleInFaceId.get(cellId) == -1) || (mNeighboursOfFaces[mTriangleInFaceId.get(cellId)][0] == -1)) {
        IMatrix currentConnectCell = mConnectTriangle.get(cellId);
        for (int nodeId = 0; nodeId < numberOfCellNodes; nodeId++) {
          //currentCell[nodeId] = currentConnectCell[nodeId]+numberOfAlreadyExistingPoints;
          int aux = (int) (currentConnectCell.getElement(nodeId, 0) + numberOfAlreadyExistingPoints);
          currentCell.InsertNextId(aux);
        }
        cellContainerVtk.InsertNextCell(currentCell);
      }
      currentCell.Initialize();
    }
  }

  /**
   * This method fills a VTK file with tip normal vectors from surface discontinuity.
   * @param nStep the number of the current step
   */
  public void fillVtkTipNormalVectorsFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {


      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("SURFACE_DISCONTINUITY").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));
      completeFilename1.append("-Tip_Normal_Vectors");
      completeFilename1.append(".vtk");

      StringBuilder completeFilename2 = new StringBuilder(sbBaseFileName);
      completeFilename2.append("STEP-").append(fmt.format(nStep));
      completeFilename2.append("-Tip_Tangent_Vectors");
      completeFilename2.append(".vtk");


      StringBuilder completeFilename3 = new StringBuilder(sbBaseFileName);
      completeFilename3.append("STEP-").append(fmt.format(nStep));
      completeFilename3.append("-Tip_Conormal_Vectors");
      completeFilename3.append(".vtk");

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);
      Facet facet = surfaceDiscontinuity.getSurfaceGeometry().getMyFacets().get(0);
      double sizeOfFacet = Math.sqrt(facet.getMyArea());
      double scale = 0.5 * sizeOfFacet;
      surfaceDiscontinuity.writeVertexTipNormalVectorsToVtkFile(completeFilename1.toString(), scale); 
      surfaceDiscontinuity.writeVertexTipTangentVectorsToVtkFile(completeFilename2.toString(), scale);
      surfaceDiscontinuity.writeVertexTipConormalVectorsToVtkFile(completeFilename3.toString(), scale);
    }
  }
  
  /**
   * This method fills a VTK file with normal vectors from surface discontinuity.
   * @param nStep the number of the current step
   */
  public void fillVtkNormalVectorsFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      SurfaceDiscontinuityByGfem sd = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);
      DiscontinuityGeometryHandler3D geoHand = sd.getGeometryHandler(); 
      Surface3d surfaceGeometry = geoHand.getSurface3d();

      List<br.ufmg.dees.insane.geometry.surface3d.Vertex> vertices = surfaceGeometry.getMyVertices();
      List<br.ufmg.dees.insane.geometry.surface3d.Vertex> nonTipVertices = new ArrayList<br.ufmg.dees.insane.geometry.surface3d.Vertex>();
      nonTipVertices.addAll(vertices);
      List<br.ufmg.dees.insane.geometry.surface3d.Vertex> tipVertices = sd.getSurfaceTip();
      if (!tipVertices.isEmpty()) {
        nonTipVertices.removeAll(tipVertices);
      }

      surfaceGeometry.computeOffsetQuadricNormalVectors(nonTipVertices); 
      // computes tangent vector at vertices belonging to the surface tip
      surfaceGeometry.computeTangentVectors(nonTipVertices);
      // computes conormal vector at vertices belonging to the surface tip
      surfaceGeometry.computeConormalVectors(nonTipVertices);

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("SURFACE_DISCONTINUITY").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));
      completeFilename1.append("-Surface_Normal_Vectors");
      completeFilename1.append(".vtk");

      StringBuilder completeFilename2 = new StringBuilder(sbBaseFileName);
      completeFilename2.append("STEP-").append(fmt.format(nStep));
      completeFilename2.append("-Facets_Normal_Vectors");
      completeFilename2.append(".vtk");

      Facet facet = surfaceGeometry.getMyFacets().get(0);
      double sizeOfFacet = Math.sqrt(facet.getMyArea());
      double scale = 0.5 * sizeOfFacet;
      sd.writeVertexNormalVectorsToVtkFile(completeFilename1.toString(), scale);
      sd.writeFacetsNormalVectorsToVtkFile(completeFilename2.toString(), scale);
    }
  }
  
  /**
   * This method fills a VTK file with enriched nodes from surface discontinuity.
   * @param nStep the number of the current step
   */
  public void fillVtkEnrichedNodesFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("SURFACE_DISCONTINUITY").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));
      completeFilename1.append("-Branch_Enriched_Nodes");
      completeFilename1.append(".vtk");

      StringBuilder completeFilename2 = new StringBuilder(sbBaseFileName);
      completeFilename2.append("STEP-").append(fmt.format(nStep));
      completeFilename2.append("-Sign_Enriched_Nodes");
      completeFilename2.append(".vtk");

      StringBuilder completeFilename3 = new StringBuilder(sbBaseFileName);
      completeFilename3.append("STEP-").append(fmt.format(nStep));
      completeFilename3.append("-Blend_Branch_Enriched_Nodes");
      completeFilename3.append(".vtk");

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      List<double[]> branchNodesCoords = new ArrayList<double[]>();
      ListIterator<Node> branchFunctionEnrichedNodes = surfaceDiscontinuity.getBranchFunctionEnrichedNodes().listIterator();
      while (branchFunctionEnrichedNodes.hasNext()) {
        Node branchEnrichedNode = branchFunctionEnrichedNodes.next();
        double[] nodeCoords = new double[3];
        nodeCoords[0] = branchEnrichedNode.getX();
        nodeCoords[1] = branchEnrichedNode.getY();
        nodeCoords[2] = branchEnrichedNode.getZ();
        branchNodesCoords.add(nodeCoords);
      }

      List<double[]> signNodesCoords = new ArrayList<double[]>();
      ListIterator<Node> signFunctionEnrichedNodes = surfaceDiscontinuity.getSignFunctionEnrichedNodes().listIterator();
      while (signFunctionEnrichedNodes.hasNext()) {
        Node signEnrichedNode = signFunctionEnrichedNodes.next();
        double[] nodeCoords = new double[3];
        nodeCoords[0] = signEnrichedNode.getX();
        nodeCoords[1] = signEnrichedNode.getY();
        nodeCoords[2] = signEnrichedNode.getZ();
        signNodesCoords.add(nodeCoords);
      }

      List<double[]> blendBranchNodesCoords = new ArrayList<double[]>();
      ListIterator<Node> blendBranchFunctionEnrichedNodes = surfaceDiscontinuity.getBlendBranchFunctionEnrichedNodes().listIterator();
      while (blendBranchFunctionEnrichedNodes.hasNext()) {
        Node blendBranchEnrichedNode = blendBranchFunctionEnrichedNodes.next();
        double[] nodeCoords = new double[3];
        nodeCoords[0] = blendBranchEnrichedNode.getX();
        nodeCoords[1] = blendBranchEnrichedNode.getY();
        nodeCoords[2] = blendBranchEnrichedNode.getZ();
        blendBranchNodesCoords.add(nodeCoords);
      }

      surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename1.toString(), branchNodesCoords);
      surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename2.toString(), signNodesCoords);
      surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename3.toString(), blendBranchNodesCoords);
    }
  }
  
  /**
   * This method fills a VTK file with the surface discontinuity front, composed by triangles.
   * @param nStep the number of the current step
   */
  public void fillVtkSurfaceFrontFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("SURFACE_DISCONTINUITY").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      StringBuilder completeFilename2 = new StringBuilder(sbBaseFileName);

      completeFilename1.append("STEP-").append(fmt.format(nStep + 1)); 
      completeFilename2.append("STEP-").append(fmt.format(nStep + 1));
      completeFilename1.append("-Crack_2D_Front_Inside_Boundaries");
      completeFilename2.append("-Crack_2D_Front_Outside_Boundaries");

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      surfaceDiscontinuity.setPartialSurfaceFrontInsideBoundaries(completeFilename1.toString());
      surfaceDiscontinuity.setPartialSurfaceFrontOutsideBoundaries(completeFilename2.toString());
    } 
  }
  
  /**
   * This method fills a VTK file with the full surface discontinuity, composed by triangles.
   * @param nStep the number of the current step
   */
  public void fillVtkSurfaceFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("SURFACE_DISCONTINUITY").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      StringBuilder completeFilename2 = new StringBuilder(sbBaseFileName);

      completeFilename1.append("STEP-").append(fmt.format(nStep + 1)); 
      completeFilename2.append("STEP-").append(fmt.format(nStep + 1));
      completeFilename1.append("-Crack_2D_Inside_Boundaries");
      completeFilename1.append(".vtk");
      completeFilename2.append("-Crack_2D_Outside_Boundaries");
      completeFilename2.append(".vtk");

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      //surfaceDiscontinuity.setTotalUpdatedSurfaceInsideBoundaries(completeFilename1.toString());
      surfaceDiscontinuity.setTotalUpdatedSurfaceOutsideBoundaries(completeFilename2.toString());
    }
  }
  
  /**
   * This method fills a text file with the Stress Intensity Factors computed at the surface discontinuity tip vertices.
   * @param nStep the number of the current step
   */
  public void fillSifsFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      double load = 0;
      if (this.getSolution() instanceof StaticEquilibriumPath) {
        try {
          IVector loadVector = ((StaticEquilibriumPath) super.getSolution()).getStep().getProportionalLoad();
          double loadFactor = ((StaticEquilibriumPath) super.getSolution()).getStep().getLoadFactorTotal();
          if (loadVector != null) {
            load = loadVector.sum() * loadFactor;
            System.out.println("Load factor = " + loadFactor);
            System.out.println("Load = " + load);
          }
        } catch (Exception e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        } 
      } else if (this.getSolution() instanceof SteadyState) {
        ListIterator<FemLoading> loadings = ((GFemModel) super.getModel()).getLoadingList().listIterator();
        while (loadings.hasNext()) {
          FemLoading loading = loadings.next();
          if (!loading.getElmPointLoads().isEmpty()) {
            List<ArrayList<PointLoad>> listOfPointLoads = new ArrayList<ArrayList<PointLoad>>(loading.getElmPointLoads().values());
            ListIterator<ArrayList<PointLoad>> iterator = listOfPointLoads.listIterator();
            while (iterator.hasNext()) {
              ArrayList<PointLoad> pointLoads = iterator.next();
              ListIterator<PointLoad> it = pointLoads.listIterator();
              while (it.hasNext()) {
                PointLoad pointLoad = it.next();
                ListIterator<Double> i = pointLoad.getLoads().getDoublePointValue().listIterator();
                while (i.hasNext()) {
                  double pLoad = i.next();
                  load = load + pLoad;
                }
              }
            }
          } else if (!loading.getNodalValues().isEmpty()) {
            List<PointValues> listOfNodalLoads = new ArrayList<PointValues>(loading.getNodalValues().values());
            ListIterator<PointValues> iterator = listOfNodalLoads.listIterator();
            while (iterator.hasNext()) {
              PointValues pointLoads = iterator.next();
              ListIterator<Double> i = pointLoads.getDoublePointValue().listIterator();
              while (i.hasNext()) {
                double pLoad = i.next();
                load = load + pLoad;
              }
            }
          }
        }
        System.out.println("Load = " + load);
      }


      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("DCM").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename = new StringBuilder(sbBaseFileName);
      completeFilename.append("STEP-").append(fmt.format(nStep)); 
      completeFilename.append("-SIFs");
      completeFilename.append(".txt");

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);
      if (surfaceDiscontinuity.isComputeCrackDirectionUsingSiFs()) {
        surfaceDiscontinuity.writeSifsFile(completeFilename.toString(), load);
      }
    }
  }
  
  /**
   * This method fills a VTK file with the Displacement Correlation Method (DCM) points used for Stress Intensity Factor's (SIF's) computation.
   * @param nStep the number of the current step
   */
  public void fillVtkDcmPointsFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("SURFACE_DISCONTINUITY").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));
      completeFilename1.append("-Vertices_DCM_Points");
      completeFilename1.append(".vtk");

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      List<double[]> points = surfaceDiscontinuity.getVerticesDisplacementCorrelationMethodPoints();
      surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename1.toString(), points);
      surfaceDiscontinuity.clearVerticesDisplacementCorrelationMethodPoints();
    }
  }
  
  /**
   * This method fills a txt file with the Displacement Correlation Method (DCM) data used for Stress Intensity Factor's (SIF's) computation at each vertex tip.
   * @param nStep the number of the current step
   */
  public void fillVtkDcmTipVerticesDataFileFromSurfaceDiscontinuity1(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("DCM").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      Map<Integer, List<IPoint3d>> map = surfaceDiscontinuity.getDataPoints();
      Set<Integer> keys = map.keySet();
      for (Integer key: keys) {
        StringBuilder completeFilename2 = new StringBuilder(completeFilename1);
        completeFilename2.append("-Vertex-");
        completeFilename2.append(key);
        completeFilename2.append(".txt");
        writeDcmDataFile(completeFilename2.toString(), key.intValue(), map.get(key));
      }
    }
  }
  
  /**
   * This method fills a VTK file with the Displacement Correlation Method (DCM) data used for Stress Intensity Factor's (SIF's) computation at each vertex tip.
   * @param nStep the number of the current step
   */
  public void fillVtkDcmTipVerticesDataFileFromSurfaceDiscontinuity2(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("DCM").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      Map<Integer, List<IPoint3d>> map = surfaceDiscontinuity.getDataPoints();
      Set<Integer> keys = map.keySet();
      for (Integer key: keys) {
        StringBuilder completeFilename2 = new StringBuilder(completeFilename1);
        completeFilename2.append("-Vertex-");
        completeFilename2.append(key);
        completeFilename2.append(".png");

        StringBuilder title = new StringBuilder();
        title.append("Vertex-").append(key);
        XySeriesApplication demo = new XySeriesApplication("DCM Plot");
        demo.saveChartAsPng(completeFilename2.toString(), title.toString(), "DCM data", map.get(key));
      }

      surfaceDiscontinuity.clearDataPoints();
    }
  }
  
  /**
   * This method fills a VTK file with the updated surface discontinuity tip points.
   * @param nStep the number of the current step
   */
  public void fillVtkUpdatedTipPointsFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("SURFACE_DISCONTINUITY").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));
      completeFilename1.append("-Updated_Crack_Tip_Points");
      completeFilename1.append(".vtk");

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      List<double[]> points = surfaceDiscontinuity.getSurfaceTipVerticesCoords();
      surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename1.toString(), points);
      surfaceDiscontinuity.clearSurfaceTipVerticesCoords();
    }
  }
  
  /**
   * This method fills a VTK file with the triangle errors computed during geometric computation between cut and solid.
   * @param nStep the number of the current step
   */
  public void fillVtkTriangleError1FileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);
      if (!surfaceDiscontinuity.getGeometryHandler().trianglesError1.isEmpty()) {
        // define output filename
        StringBuilder sbBaseFileName = new StringBuilder();
        sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("TRIANGLE_ERROR").append(File.separator);
        File directory = new File(String.valueOf(sbBaseFileName));
        if (!directory.exists()) {
          directory.mkdir();
        }
        DecimalFormat fmt = new DecimalFormat();
        fmt.applyPattern("000");

        for (Integer key : surfaceDiscontinuity.getGeometryHandler().trianglesError1.keySet()) { 
          StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);          
          completeFilename1.append("STEP-").append(fmt.format(nStep));
          completeFilename1.append("-Triangle_");
          completeFilename1.append(key.toString());
          completeFilename1.append(".vtk");
          List<double[]> pointsList = surfaceDiscontinuity.getGeometryHandler().trianglesError1.get(key);
          surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename1.toString(), pointsList);
        }

        surfaceDiscontinuity.getGeometryHandler().trianglesError1.clear();
      }
    }   
  }
  
  /**
   * This Method fill a xml file with surface discontinuities by GFEM input data.
   */
  public void fillFileFromSurfaceDiscontinuitiesByGfemInputData() {

    try {
      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      if (DiscontinuityType.equals("SurfaceDiscontinuityByGfem")) {
        // All the objects which will be serializes are referenced here
        SurfaceDiscontinuityByGfem discontinuity;

        // ***DISCONTINUITIES TREE***

        // Creating element "DiscontinuityList"
        OMElement elmDiscontinuityList = fac.createOMElement("DiscontinuityList", "http://www.dees.ufmg.br", null);
        elmModel.addChild(elmDiscontinuityList);

        // Creating DOM elements "Discontinuity"
        ListIterator<SurfaceDiscontinuityByGfem> discontinuities = ((GFemModel) super.getModel()).getDiscontinuities2().listIterator();
        while (discontinuities.hasNext()) {
          discontinuity = discontinuities.next();
          // Creating element "Discontinuity"
          OMElement elmDiscontinuity = fac.createOMElement("Discontinuity", "http://www.dees.ufmg.br", null);
          elmDiscontinuity.addAttribute("class", "" + discontinuity.getClass().getSimpleName(), null);
          elmDiscontinuity.addAttribute("label", "" + discontinuity.getLabel(), null);
          elmDiscontinuityList.addChild(elmDiscontinuity);
        } // End of creating elements "Discontinuity"
      }

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from Surface Discontinuities by GFEM input data");
    }
  }
  
  /**
   * This Method fill a xml file with surface discontinuities by GFEM output data.
   */
  public void fillFileFromSurfaceDiscontinuitiesByGfemOutputData() {

    try {

      if (DiscontinuityType.equals("SurfaceDiscontinuityByGfem")) {
        // All the objects which will be serializes are referenced here
        SurfaceDiscontinuityByGfem discontinuity;

        // ***DISCONTINUITIES TREE***

        // Creating element "DiscontinuityList"
        OMElement elmDiscontinuityList = fac.createOMElement("DiscontinuityList", "http://www.dees.ufmg.br", null);
        elmModel.addChild(elmDiscontinuityList);

        // Creating DOM elements "Discontinuity"
        ListIterator<SurfaceDiscontinuityByGfem> discontinuities = ((GFemModel) super.getModel()).getDiscontinuities2().listIterator();
        while (discontinuities.hasNext()) {
          discontinuity = discontinuities.next();
          // Creating element "Discontinuity"
          OMElement elmDiscontinuity = fac.createOMElement("Discontinuity", "http://www.dees.ufmg.br", null);
          elmDiscontinuity.addAttribute("class", "" + discontinuity.getClass().getSimpleName(), null);
          elmDiscontinuity.addAttribute("label", "" + discontinuity.getLabel(), null);
          elmDiscontinuityList.addChild(elmDiscontinuity);

        } // End of creating elements "Discontinuity"
      }

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from Surface Discontinuities by GFEM output data");
    }
  }
  
  /**
   * This method fills a VTK file with a list of the integration points used for crack initiation computations.
   * @param nStep the number of the current step
   */
  public void fillVtkIntegrationPointsCrackInitiationFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("CRACK_INITIATION").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));
      completeFilename1.append("-Integration_Points");
      completeFilename1.append(".vtk");

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      List<double[]> points = surfaceDiscontinuity.getIntegrationPointsForCrackInitiation();
      if (!points.isEmpty()) {
        surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename1.toString(), points);
        surfaceDiscontinuity.getIntegrationPointsForCrackInitiation().clear();
      }
    }
  }
  
  /**
   * This method fills a VTK file with a list of the integration points used for cohesive crack crack computation.
   * @param nStep the number of the current step
   */
  public void fillVtkCohesiveCrackIntegrationPointsFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("COHESIVE_CRACK_IPs").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));
      completeFilename1.append("-Cohesive_Crack_IPs");
      completeFilename1.append(".vtk");

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      List<double[]> points = surfaceDiscontinuity.getCohesiveCrackIntegrationPoints();
      if (!points.isEmpty()) {
        surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename1.toString(), points);
        surfaceDiscontinuity.getCohesiveCrackIntegrationPoints().clear();
      }
    }
  }
  
  /**
   * This method fills a VTK file with a list of the crack tip points used for cohesive crack computations.
   * @param nStep the number of the current step
   */
  public void fillVtkCrackTipPointsFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("CRACK_TIP_POINTS").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));
      completeFilename1.append("-Crack_Tip_Points");
      completeFilename1.append(".vtk");

      List<double[]> points = new ArrayList<double[]>();
      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      ListIterator<Element> elms = surfaceDiscontinuity.getModel().getElementsList().listIterator();
      while (elms.hasNext()) {
        Element elm = elms.next();
        if (elm.getElementValues().containsKey("CRACK_TIP_POINTS")) {
          @SuppressWarnings("unchecked")
          List<Point_3> crackTipPoints = (List<Point_3>) elm.getElementValues("CRACK_TIP_POINTS");
          ListIterator<Point_3> crackTipPointsListIterator = crackTipPoints.listIterator();
          while (crackTipPointsListIterator.hasNext()) {
            Point_3 crackTipPoint = crackTipPointsListIterator.next();
            double[] point = new double[3];
            point[0] = crackTipPoint.x();
            point[1] = crackTipPoint.y();
            point[2] = crackTipPoint.z();
            points.add(point);
          }
        }
      }

      if (!points.isEmpty()) {
        surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename1.toString(), points);
      }
    }
  }
  
  /**
   * This method fills a VTK file with a list of the surface tip edges points used for cohesive crack computations.
   * @param nStep the number of the current step
   */
  public void fillVtkSurfaceTipEdgesPointsFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("CRACK_TIP_POINTS").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));
      completeFilename1.append("-Surface_Tip_Edges_Points");
      completeFilename1.append(".vtk");

      List<double[]> points = new ArrayList<double[]>();
      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      ListIterator<FacetEdge> facetEdges = surfaceDiscontinuity.getSurfaceTipEdges().listIterator();
      while (facetEdges.hasNext()) {
        FacetEdge facetEdge = facetEdges.next();
        double[] point1 = new double[3];
        point1[0] = facetEdge.getMyVertices().get(0).getCoords().getX();
        point1[1] = facetEdge.getMyVertices().get(0).getCoords().getY();
        point1[2] = facetEdge.getMyVertices().get(0).getCoords().getZ();
        double[] point2 = new double[3];
        point2[0] = facetEdge.getMyVertices().get(1).getCoords().getX();
        point2[1] = facetEdge.getMyVertices().get(1).getCoords().getY();
        point2[2] = facetEdge.getMyVertices().get(1).getCoords().getZ();
        points.add(point1);
        points.add(point2);
      }

      if (!points.isEmpty()) {
        surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename1.toString(), points);
      }
    }
  }
  
  private void computeSifs() {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {
      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);
      if (surfaceDiscontinuity.isComputeCrackDirectionUsingSiFs()) {
        surfaceDiscontinuity.clearsIFsAtVertices();
        //surfaceDiscontinuity.computeLinearLeastSquareSiFsAtNonPlanarSurfaceTip();
      }
    }
  }
  
  /**
   * Writes a txt file with the Displacement Correlation Method (DCM) data used for Stress Intensity Factor's (SIF's) computation at each provided tip vertex.
   * @param filename The file name to be written 
   * @param vertexLabel The provided tip vertex label
   * @param cartesianData The Displacement Correlation Method (DCM) data belonging to the provided tip vertex
   */
  private void writeDcmDataFile(String filename, int vertexLabel, List<IPoint3d> cartesianData) {
    BufferedWriter bw = null;
    FileWriter fw = null;
    try {
      StringBuilder content = new StringBuilder();
      content.append("Displacement Correlation Method (DCM) data used for Stress Intensity Factor's (SIF's) computation at each vertex tip:\r\n");
      DecimalFormat fmt1 = new DecimalFormat();
      fmt1.applyPattern("0.00000");
      content.append("Vertex - ").append(vertexLabel).append("\r\n");
      content.append("x = r_a").append(" and ").append("y = normalized DCM data").append("\r\n");
      ListIterator<IPoint3d> vertexData = cartesianData.listIterator();
      while (vertexData.hasNext()) {
        IPoint3d data = vertexData.next();
        content.append("(").append(fmt1.format(data.getX())).append(", ").append(fmt1.format(data.getY())).append(")").append("\r\n");
      }
     
      fw = new FileWriter(filename.toString());
      bw = new BufferedWriter(fw);
      bw.write(content.toString());
    } catch (IOException e) {
      e.printStackTrace();
    } finally {
      try {
        if (bw != null) {
          bw.close();
        } 
        if (fw != null) {
          fw.close();
        }
      } catch (IOException ex) {
        ex.printStackTrace();
      }
    }
  }
  
  /**
   * Set the path to surface discontinuity persistence
   * @param nStep the number of the current step
   */
  private void setPathToSurfaceDiscontinuityByGfem(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0 
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      StringBuilder sbBaseFileName = new StringBuilder();
      String path = super.getPath();
      if (path.equalsIgnoreCase("")) {
        path = this.SolidFileName;
        int beginIndex = 0;
        int endIndex = this.SolidFileName.length() - 12;
        path = path.substring(beginIndex, endIndex);
      }
      sbBaseFileName.append(path).append(File.separator).append("RESULTS").append(File.separator);
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      sbBaseFileName.append("STEP-").append(fmt.format(nStep)).append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);
      surfaceDiscontinuity.setFilePathFromPersistence(sbBaseFileName);
    }
  }
  
  /**
   * This method fills a VTK file with the displacement jumps from surface discontinuity.
   * @param nStep the number of the current step
   * @param nIteration the number of the iteration
   */
  private void fillVtkDisplacementJumpFileFromSurfaceDiscontinuity(int nStep, int nIteration) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      SurfaceDiscontinuityByGfem sd = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);
      if (!sd.getDisplacementJumpList().isEmpty() && !sd.getIntegrationPointsList().isEmpty()) {
        // define output filename
        StringBuilder sbBaseFileName = new StringBuilder();
        sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("DISPLACED_MESH").append(File.separator);
        File directory = new File(String.valueOf(sbBaseFileName));
        if (!directory.exists()) {
          directory.mkdir();
        }
        DecimalFormat fmt = new DecimalFormat();
        fmt.applyPattern("000");
        StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
        completeFilename1.append("STEP-").append(fmt.format(nStep));
        completeFilename1.append("ITERATION-").append(fmt.format(nIteration));
        completeFilename1.append("-Surface_Displacement_Jumps");
        completeFilename1.append(".vtk");
        double scale = sd.getDisplacedMeshScaleFactor();
        sd.writeDisplacementJumpVectorToVtkFile(completeFilename1.toString(), scale);
      }
    }
  }
  
  /**
   * This method fills a VTK file with the nodes and edges that form the geometry of the solid.
   * @param nStep the number of the current step
   */
  public void fillVtkTetrahedronGeometryFileFromSurfaceDiscontinuity(int nStep) {
    if (((GFemModel) super.getModel()).getDiscontinuities2().size() != 0
        && ((SurfaceDiscontinuityByGfem)((GFemModel) super.getModel()).getDiscontinuities2().get(0)).getSurfaceTip() != null) {

      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      sbBaseFileName.append(super.getPath()).append(File.separator).append("RESULTS").append(File.separator).append("GEOMETRY").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");
      StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
      completeFilename1.append("STEP-").append(fmt.format(nStep));
      completeFilename1.append("-Tetrahedra_Nodes");
      completeFilename1.append(".vtk");

      SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) super.getModel()).getDiscontinuities2().get(0);

      List<double[]> nodes = new ArrayList<double[]>();
      ListIterator<Node> nodesIterator = surfaceDiscontinuity.getModel().getNodesList().listIterator();
      while (nodesIterator.hasNext()) {
        Node node = nodesIterator.next();
        nodes.add(node.getCoords());
      }
      
      if (!nodes.isEmpty()) {
        surfaceDiscontinuity.writeVertexPointToVtkFile(completeFilename1.toString(), nodes);
      }
    }
  }
}
