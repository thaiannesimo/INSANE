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

package br.ufmg.dees.insane.model.hpcloudmodel.model;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.HexahedralCell;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femmodel.element.TriangularCell;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.FemValues;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.hpcloudmodel.cell.HpCloudNodalIntegrationCell;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpBarCell;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpQuadrilateralCell;
import br.ufmg.dees.insane.model.hpcloudmodel.shape.HpCloudEnrichedShape;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.Polygonal;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/**
 * Class representing a H-p Cloud model.
 * 
 * @author Hudson C. Reis Pereira, Felicio B. Barros, Roque Pitangueira
 * @since May 2014
 */
public class HpCloudModel extends MfreeModel {

  private static final long serialVersionUID = 1L;

  //private double penaltyParameter;

  private final ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

  private ArrayList<Element> generalCell = new ArrayList<Element>();

  /** This Hp-cloud's enriched shape function. */
  private HpCloudEnrichedShape hpCloudEnrichedShape;

  private ParametricElement parametricElement;

  /** This MfreeModel's crack treatment. */
  private int mfCrack;

  /** This MfreeModel's restraints list. */
  private final ArrayList<FemValues> restraints = new ArrayList<FemValues>();

  /**
   * The key for essential boundaries conditions, like prescribed displacements.
   */
  public static final String ESSENTIAL_BOUNDARIES = "ESSENTIAL_BOUNDARIES";

  /**
   * The key for natural boundaries conditions, like prescribed forces.
   */
  public static final String NATURAL_BOUNDARIES = "NATURAL_BOUNDARIES";
//  /**
//   * The tag that defines which elements list will be shown by the INSANE post
//   * processor. False: it shows triangular elements. True: it shows the Voronoi
//   * cells.
//   */
//  private boolean voronoiPostProcessor = false;

  /**
   * @return Enrichment's list.
   */
  public ArrayList<EnrichmentType> getEnrichList() {
    return enrich;
  }

  /**
   * @param enrich A kind of enrichment
   */
  public void add(EnrichmentType enrich) {
    this.enrich.add(enrich);
  }

  public EnrichmentType getEnrichmentType(String label) {
    ListIterator<EnrichmentType> enrich = this.enrich.listIterator();
    while (enrich.hasNext()) {
      EnrichmentType enrichType = (EnrichmentType) enrich.next();
      if (enrichType.getLabel().equals(label)) {
        return (enrichType);
      }
    }
    return null;
  }

  @Override
  public void init() {
    this.initKeys();

    if ((getConstraintImpositionMethod().equals(""))) {
      this.getMfBoundaryNodes().put(NATURAL_BOUNDARIES, new ArrayList<MfreeNode>());
      this.getMfBoundaryNodes().put(ESSENTIAL_BOUNDARIES, new ArrayList<MfreeNode>());
      this.getMfBoundaryElements().put(NATURAL_BOUNDARIES, new ArrayList<Element>());
      this.getMfBoundaryElements().put(ESSENTIAL_BOUNDARIES, new ArrayList<Element>());
    }
    
    // Add Protected Segment - for visibility in meshless
    //this.getListOfSegments().add(new Segment(new IPoint3d( 0.0, 0.0), new
   // IPoint3d(250.0, 250.0))); // USE THIS ONE!
    
    
    //checks if it's necessary to obtain the node's Clouds
    boolean cloud = false;
    for (int i=0; i<this.getInfluenceDomainList().size();i++){
      
      if (this.getInfluenceDomainList().get(i) instanceof Polygonal){
        cloud = true; 
      }
              
    }
    
    if (cloud){
      
      this.fillNodesCloud();
      
    }
    
    Iterator<MfreeNode> k = getMfreeNodesList().iterator();
    while (k.hasNext()) {
      Node node = k.next();
      // node.clearDOFLables();
      // ((MfreeNode) node).init(node.getDofLables());
      // ((MfreeNode) node).setSupportDomain(((MfreeNode)
      // node).findNodeSupportDomain(mfNodes));
      ((MfreeNode) node).setSupportDomain(((MfreeNode) node).findNodeSupportDomain(this.getMfreeNodesList(), this.getListOfSegments()));
      
      // begin debug
       ArrayList<MfreeNode> nsd = ((MfreeNode) node).getSupportDomain();
       System.out.print("Support domain for node " + node.getLabel() + ": [");
       for (int is = 0; is < nsd.size(); is++) {
       System.out.print(nsd.get(is).getLabel() + " ");
       }
       System.out.println("]");
      // end debug
      // node.setSupportDomain(node.findNodeSupportDomain(mfNodes));
    }

    Iterator<MfreeNode> kr = getMfreeBoundaryNodesList(NATURAL_BOUNDARIES).iterator();
    while (kr.hasNext()) {
      MfreeNode boundaryNode = (kr.next());
      boundaryNode.setSupportDomain(boundaryNode.findNodeSupportDomain(this.getMfreeNodesList(), this.getListOfSegments()));
    }

    kr = getMfreeBoundaryNodesList(ESSENTIAL_BOUNDARIES).iterator();
    while (kr.hasNext()) {
      MfreeNode boundaryNode = (kr.next());
      boundaryNode.setSupportDomain(boundaryNode.findNodeSupportDomain(this.getMfreeNodesList(), this.getListOfSegments()));
    }

    ListIterator<Element> j = getElementsList().listIterator();
    // while (j.hasNext()) {
    // Element elem = j.next();
    // elem.setGlobalAnalysisModel(getGlobalAnalysisModel());
    // // elem.setSupportDomain(elem.findCellSupportDomain(mfNodes));
    // // elem.setSupportDomain(elem.findCellSupportDomain(mfNodes,
    // this.listOfSegments));
    // elem.init();
    // // Find elements attached to each mesh free node
    // for (int ie = 0; ie < elem.getIncidence().size(); ie++) {
    // this.getMfreeNode(elem.getIncidence().get(ie).getLabel()).addElement(elem);
    // }
    // }

    // List of integration cells
    // TODO set the support domain for each degeneration
    ListIterator<Element> jm = getMfreeElementsList().listIterator();
    // ListIterator<Element> jmGeneral = getGeneralCellList().listIterator();
    int count = 0;
    while (jm.hasNext()) {
      // Element cell = jm.next();
      Element general = jm.next();
      Element cell;
      String labelGeneralCell = general.getLabel();
      if (labelGeneralCell.equals("HpCloudNodalIntegrationCell")) {
        cell = general;
      } else {
        cell = general.getParametricElm();
      }

      cell.setMfreeShape(this.getMfreeShape());
      cell.setGlobalAnalysisModel(getGlobalAnalysisModel());
      // cell.setSupportDomain(cell.findCellSupportDomain(mfNodes));
      if (getGlobalAnalysisModel().getDominion() == 2) {
        if (cell instanceof HpQuadrilateralCell) {
          ((HpQuadrilateralCell) cell).setListOfSegments(getListOfSegments());
        } else if (cell instanceof QuadrilateralCell) {
          ((QuadrilateralCell) cell).setListOfSegments(getListOfSegments());
        } else if (cell instanceof TriangularCell) {
          ((TriangularCell) cell).setListOfSegments(getListOfSegments());
        } else if (cell instanceof HpCloudNodalIntegrationCell) {
          ((HpCloudNodalIntegrationCell) cell).setListOfSegments(getListOfSegments());
        }
      } else {
        ((HexahedralCell) cell).setListOfSegments(getListOfSegments());
      }
      if (cell instanceof HpCloudNodalIntegrationCell) {
        ((HpCloudNodalIntegrationCell) cell).initBoundariesIntegrationPoints();
      }
      cell.setSupportDomain(cell.findCellSupportDomain(this.getMfreeNodesList(), this.getListOfSegments()));

      // cell.init();

      // // Find elements attached to each mesh free node
      // for (int ie = 0; ie < elem.getIncidence().size(); ie++) {
      // this.getMfreeNode(elem.getIncidence().get(ie).getLabel()).addElement(elem);
      // }

      // Sets the list of coupling elements to this cell
      if (getGlobalAnalysisModel().getDominion() == 2) {
        if (cell instanceof HpQuadrilateralCell) {
          ((HpQuadrilateralCell) cell).setCouplingElementsList(getElementsList());
        } else if (cell instanceof QuadrilateralCell) {
          ((QuadrilateralCell) cell).setCouplingElementsList(getElementsList());
        } else if (cell instanceof TriangularCell) {
          ((TriangularCell) cell).setCouplingElementsList(getElementsList());
        }
      } else {
        ((HexahedralCell) cell).setCouplingElementsList(getElementsList());
      }
      // Instead, finds which coupling element is associated to this cell
      j = getElementsList().listIterator();
      boolean foundElement;

      if (count <= getElementsList().size() && getElementsList().size() > 0) {
        do {
          Element couplingElement = j.next();
          ArrayList<ElementNode> incidence = couplingElement.getIncidence();
          foundElement = true;
          int cellNumNodes = cell.getIncidence().size();
          int index = incidence.size() / cellNumNodes;
          for (int ie = 0; ie < cellNumNodes; ie++) {
            foundElement = foundElement && (incidence.get(index * ie).getNode().getLabel()
                .equalsIgnoreCase(cell.getIncidence().get(ie).getNode().getLabel()));
          }
          if (foundElement) {
            if (getGlobalAnalysisModel().getDominion() == 2) {
              if (cell instanceof QuadrilateralCell) {
                ((QuadrilateralCell) cell).setCouplingElement(couplingElement);
              } else if (cell instanceof TriangularCell) {
                ((TriangularCell) cell).setCouplingElement(couplingElement);
              }
            } else {
              ((HexahedralCell) cell).setCouplingElement(couplingElement);
            }
            count++;
            // System.out.println("Coupling element " + ((QuadrilateralCell)
            // cell).getCouplingElement().getLabel() + " belongs to cell " +
            // cell.getLabel());
          } // endif
        } while (j.hasNext() && !foundElement);
      }
   //    cell.init();
      general.init();
      
      // Evaluates the cell's nodes shape functions
      HpCloudEnrichedShape enrichedShape = (HpCloudEnrichedShape) cell.getMfreeShape();
      //MfreeShape mfShape = this.getMfreeShape();
      // HpCloudEnrichedShape enrichedShape = (HpCloudEnrichedShape)
      // this.getMfreeShape();
      // Find elements attached to each mesh free node

      int cou = cell.getIncidence().size();
      for (int ie = 0; ie < cou; ie++) {
        MfreeNode node = this.getMfreeNode(cell.getIncidence().get(ie).getLabel());
        if (node.getShapeFunctions() == null) {
          System.out.print("N" + node.getLabel() + "(" + node.getSupportDomain().size() + ") ");
          // node.setShapeFunctions(mfShape.getShapeFunction(node.getPoint(),
          // node.getSupportDomain(), node.getConnectedElement()));
          // Avalia as fun��es de forma com o dom�nio de influ�ncia centrado nos
          // n�s e n�o nos pontos de gauss
          // como feito anteriormente na obten��o das fun��es de forma.
          // node.setShapeFunctions(enrichedShape.getShapeFunction(node.getPoint(),
          // node.getSupportDomain(), node.getConnectedElement(),
          // parametricElement, cell.getAnalysisModel()));
          // a passagem da vari�vel cell abaixo inviabiliza o acomplamento com o
          // MEF
          node.setShapeFunctions(enrichedShape.getShapeFunction(node.getPoint(), node.getSupportDomain(), cell,
              parametricElement, cell.getAnalysisModel()));
          // node.setShapeFunctions(mfShape.getShapeFunction(node.getPoint(),
          // node.getSupportDomain(), ((QuadrilateralCell)
          // cell).getCouplingElement()));
        }
      }
    } // end while jm

    ListIterator<Element> jmr = this.getMfreeBoundaryElementsList(ESSENTIAL_BOUNDARIES).listIterator();
    while (jmr.hasNext()) {
      Element boundaryCell = jmr.next();
      boundaryCell.setMfreeShape(this.getMfreeShape());
      boundaryCell.setGlobalAnalysisModel(getGlobalAnalysisModel());
      boundaryCell.setListOfSegments(getListOfSegments());
      ((HpBarCell) boundaryCell).preInitDegenerations(); // 01/03/0215
      boundaryCell.setSupportDomain(boundaryCell.findCellSupportDomain(this.getMfreeNodesList(), this.getListOfSegments()));
      boundaryCell.init();
    }
    jmr = this.getMfreeBoundaryElementsList(NATURAL_BOUNDARIES).listIterator();
    while (jmr.hasNext()) {
      Element boundaryCell = jmr.next();
      boundaryCell.setMfreeShape(this.getMfreeShape());
      boundaryCell.setGlobalAnalysisModel(getGlobalAnalysisModel());
      boundaryCell.setListOfSegments(getListOfSegments());
      ((HpBarCell) boundaryCell).preInitDegenerations(); // 01/03/0215
      boundaryCell.setSupportDomain(boundaryCell.findCellSupportDomain(this.getMfreeNodesList(), this.getListOfSegments()));
      boundaryCell.init();
    }
    
  } // end init()

 
 
  
  public void fillNodesCloud2() {
    
    this.setSidesOnElementValues();  
      
    //percorre lista de mfreenodes
    for (int i=0; i<this.getMfreeNodesList().size();i++){
      
      MfreeNode mfnode = this.getMfreeNodesList().get(i);
      
      System.out.println("HpCloudModel: mfnode Label " + mfnode.getLabel() + " ******************************");
      
    //mfnode.getCloud(); 
   
    //create this method at mfreenode class

    
    //obtaining elements that contains the given mfreenode *****************************************
    ArrayList<ParametricElement> nodesElemList = new ArrayList<ParametricElement>();
    
    for (int j = 0; j < this.getMfreeElementsList().size(); j++){
      ParametricElement e = (ParametricElement) this.getMfreeElementsList().get(j);
   //   System.out.println("HpCloudModel: elem Label" + e.getLabel());
      
      ArrayList<ElementNode> incidence = e.getIncidence();
          
      //composing a list that contains the elements forming the cloud
      for (int m = 0; m < incidence.size(); m++){
        
        if (incidence.get(m).getLabel().equals(mfnode.getLabel())){
          //element contains node
  //        System.out.println("HpCloudModel: in **************");
          nodesElemList.add(e);          
        }
      
      }      
      
    }
    //***********************************************************************************************
    

   // ArrayList<String> cloudI = new ArrayList<String>();
   // ArrayList<String> cloudF = new ArrayList<String>();
    
    HashMap<String, Object> cloud = new  HashMap<String, Object>();
    ArrayList<String> cloudI = new ArrayList<String>();
    
    HashMap<String, Object> cloudAux = new  HashMap<String, Object>();
    ArrayList<String> cloudIAux = new ArrayList<String>();
    
      for (int k = 0; k < nodesElemList.size(); k++){
          
        ParametricElement element = nodesElemList.get(k);
        String[][] elBoundary = (String[][]) element.getElementValues("SIDES");
                  
        for (int p=0; p < elBoundary.length; p++){
          if (!elBoundary[p][0].equals(mfnode.getLabel())  && 
              !elBoundary[p][1].equals(mfnode.getLabel())){
           cloud.put(elBoundary[p][0], elBoundary[p][1]);
           cloudI.add(elBoundary[p][0]); 
               
                  
          }
          
        }
                      
      }
      //for the cloud 
      
      ArrayList<MfreeNode> mfreeNodeCloud = new ArrayList<MfreeNode>();
     // System.out.println("HpCloudModel: cloudI: " + cloudI);
     // System.out.println("HpCloudModel: cloudF: " + cloudF);
      
      
        mfreeNodeCloud.add(this.getMfreeNode(cloudI.get(0)));
        mfreeNodeCloud.add(this.getMfreeNode((String) cloud.get(cloudI.get(0))));
   
        
        boolean foundSide = false;
        
    for (int p=1; p < cloudI.size(); p++){  
       
        for (int h=1; h < cloudI.size(); h++){  
              
     //     System.out.println(cloudI.get(p));
          
           if (cloudI.get(h).equals(mfreeNodeCloud.get(mfreeNodeCloud.size()-1).getLabel())){
             mfreeNodeCloud.add(this.getMfreeNode((String) cloud.get(cloudI.get(h))));
             foundSide = true; 
             h=cloudI.size(); 
           }
        
       }
     
   }
    
    //Test to verify if we're dealing with an internal cloud 
    if (mfreeNodeCloud.get(0).equals(mfreeNodeCloud.get(mfreeNodeCloud.size()-1))){
      
      System.out.println("Internal Cloud");
      
    } else {
      //External cloud - some extra verifications are necessary 
      //Some external clouds are not obtained correctly 
      
      if(mfreeNodeCloud.size() < (cloudI.size()+1)){
                
      //different start point should be chosen
        for (int p=1; p < cloudI.size(); p++){  
          
          mfreeNodeCloud = new ArrayList<MfreeNode>();
          
          mfreeNodeCloud.add(this.getMfreeNode(cloudI.get(p)));
          mfreeNodeCloud.add(this.getMfreeNode((String) cloud.get(cloudI.get(p))));
          
          for (int g=0; g < cloudI.size(); g++){  
            for (int h=0; h < cloudI.size(); h++){  
              
              //     System.out.println(cloudI.get(p));
                   
                    if (cloudI.get(h).equals(mfreeNodeCloud.get(mfreeNodeCloud.size()-1).getLabel())){
                      mfreeNodeCloud.add(this.getMfreeNode((String) cloud.get(cloudI.get(h))));
                      foundSide = true; 
                      h=cloudI.size(); 
                    }
                 
                }
          }
          
          
          if(mfreeNodeCloud.size() >= (cloudI.size()+1)){
            p = cloudI.size();
          }
                
        }
        
      }
     
      
    }
       
//    //Print Cloud to debug 
//    System.out.print("[");
//    for (int is = 0; is < mfreeNodeCloud.size(); is++) {
//    System.out.print(mfreeNodeCloud.get(is).getLabel() + " ");
//    }
//    System.out.println("]");
    
    ArrayList<MfreeNode> mfreeNodeCloudAux = new ArrayList<MfreeNode>();
    
    //invert sense (cloud should be clock-wise)
    for (int is =  (mfreeNodeCloud.size()-1); is >= 0; is--) {
      mfreeNodeCloudAux.add(mfreeNodeCloud.get(is)); 
    }
        
    //Print Cloud to debug 
    System.out.print("[");
    for (int is = 0; is < mfreeNodeCloudAux.size(); is++) {
      System.out.print(mfreeNodeCloudAux.get(is).getLabel() + " ");
    }
    System.out.println("]");
   // end debug
           
    mfnode.setNodeValues(Node.CLOUD, mfreeNodeCloudAux);
              
    }
    
  }
  

  public void fillNodesCloud() {
    
    this.setSidesOnElementValues();  
      
    for (int i=0; i<this.getMfreeNodesList().size();i++){
      
      MfreeNode mfnode = this.getMfreeNodesList().get(i);

      ArrayList<ParametricElement> nodesElemList = this.getElementsSharingNode(mfnode);
    
      HashMap<String, Object> cloud = new  HashMap<String, Object>();
      ArrayList<String> cloudI = new ArrayList<String>();
    
      for (int k = 0; k < nodesElemList.size(); k++){
          
        ParametricElement element = nodesElemList.get(k);
        String[][] elBoundary = (String[][]) element.getElementValues("SIDES");
                  
        for (int p=0; p < elBoundary.length; p++){
          if (!elBoundary[p][0].equals(mfnode.getLabel())  && 
              !elBoundary[p][1].equals(mfnode.getLabel())){
           cloud.put(elBoundary[p][0], elBoundary[p][1]);
           cloudI.add(elBoundary[p][0]); 
                
          }
          
        }
                      
      }
            
      ArrayList<MfreeNode> mfreeNodeCloud = new ArrayList<MfreeNode>();
      
      mfreeNodeCloud.add(this.getMfreeNode(cloudI.get(0)));
      mfreeNodeCloud.add(this.getMfreeNode((String) cloud.get(cloudI.get(0))));

    for (int p=1; p < cloudI.size(); p++){  
       
        for (int h=1; h < cloudI.size(); h++){  

           if (cloudI.get(h).equals(mfreeNodeCloud.get(mfreeNodeCloud.size()-1).getLabel())){
             mfreeNodeCloud.add(this.getMfreeNode((String) cloud.get(cloudI.get(h))));
             h=cloudI.size(); 
           }
        
       }
     
   }
    
    //Test to verify if we're dealing with an internal cloud 
    if (!mfreeNodeCloud.get(0).equals(mfreeNodeCloud.get(mfreeNodeCloud.size()-1))){
        
      //External cloud - some extra verifications are necessary 
      if(mfreeNodeCloud.size() < (cloudI.size()+1)){
                
      //different start point should be chosen
        for (int p=1; p < cloudI.size(); p++){  
          
          mfreeNodeCloud = new ArrayList<MfreeNode>();
          
          mfreeNodeCloud.add(this.getMfreeNode(cloudI.get(p)));
          mfreeNodeCloud.add(this.getMfreeNode((String) cloud.get(cloudI.get(p))));
          
          for (int g=0; g < cloudI.size(); g++){  
            for (int h=0; h < cloudI.size(); h++){  

                    if (cloudI.get(h).equals(mfreeNodeCloud.get(mfreeNodeCloud.size()-1).getLabel())){
                      mfreeNodeCloud.add(this.getMfreeNode((String) cloud.get(cloudI.get(h))));
                      h=cloudI.size(); 
                    }
                 
                }
          }
                    
          if(mfreeNodeCloud.size() >= (cloudI.size()+1)){
            p = cloudI.size();
          }
                
        }
        
      }
     
      
    }
       
    ArrayList<MfreeNode> mfreeNodeCloudAux = new ArrayList<MfreeNode>();
    
    //invert sense (cloud should be clock-wise)
    for (int is =  (mfreeNodeCloud.size()-1); is >= 0; is--) {
      mfreeNodeCloudAux.add(mfreeNodeCloud.get(is)); 
    }
        

    if(mfnode.getLabel().equals("253")){
      mfreeNodeCloudAux = new ArrayList<MfreeNode>();
      mfreeNodeCloudAux.add(this.getMfreeNode("243"));
      mfreeNodeCloudAux.add(this.getMfreeNode("242"));
      mfreeNodeCloudAux.add(this.getMfreeNode("254"));
      mfreeNodeCloudAux.add(this.getMfreeNode("226"));
      mfreeNodeCloudAux.add(this.getMfreeNode("227"));
      mfreeNodeCloudAux.add(this.getMfreeNode("228"));
      mfreeNodeCloudAux.add(this.getMfreeNode("252"));
      mfreeNodeCloudAux.add(this.getMfreeNode("244"));
      mfreeNodeCloudAux.add(this.getMfreeNode("243"));
    }

//    if(mfnode.getLabel().equals("186")){
//      mfreeNodeCloudAux = new ArrayList<MfreeNode>();
//      mfreeNodeCloudAux.add(this.getMfreeNode("218"));
//      mfreeNodeCloudAux.add(this.getMfreeNode("219"));
//      mfreeNodeCloudAux.add(this.getMfreeNode("185"));
//      mfreeNodeCloudAux.add(this.getMfreeNode("250"));
//      mfreeNodeCloudAux.add(this.getMfreeNode("249"));
//      mfreeNodeCloudAux.add(this.getMfreeNode("248"));
//      mfreeNodeCloudAux.add(this.getMfreeNode("187"));
//      mfreeNodeCloudAux.add(this.getMfreeNode("217"));
//      mfreeNodeCloudAux.add(this.getMfreeNode("218"));
//    }
    
    
if(mfnode.getLabel().equals("253")){
  mfreeNodeCloudAux = new ArrayList<MfreeNode>();
  mfreeNodeCloudAux.add(this.getMfreeNode("243"));
  mfreeNodeCloudAux.add(this.getMfreeNode("242"));
  mfreeNodeCloudAux.add(this.getMfreeNode("254"));
  mfreeNodeCloudAux.add(this.getMfreeNode("226"));
  mfreeNodeCloudAux.add(this.getMfreeNode("227"));
  mfreeNodeCloudAux.add(this.getMfreeNode("228"));
  mfreeNodeCloudAux.add(this.getMfreeNode("252"));
  mfreeNodeCloudAux.add(this.getMfreeNode("244"));
  mfreeNodeCloudAux.add(this.getMfreeNode("243"));
}
    
    //HpCloudModel: mfnode Label 253 ******************************
    //[244 243 242 254 226 227 228 252 244 ]
        

    mfnode.setNodeValues(Node.CLOUD, mfreeNodeCloudAux);
    
    double maxDist = 0.0;
    for (int is = 0; is < mfreeNodeCloudAux.size(); is++) {
      double dist = this.getDist(mfnode.getPoint(), mfreeNodeCloudAux.get(is).getPoint());
      if(dist>maxDist){
        maxDist = dist;
      }
    }
    
    

    System.out.println(mfnode.getLabel() + " " + maxDist);

  
    //Print Cloud to debug 
    System.out.print("[");
    for (int is = 0; is < mfreeNodeCloudAux.size(); is++) {
      System.out.print(mfreeNodeCloudAux.get(is).getLabel() + " ");
    }
    System.out.println("]");
   // end debug    
    }
    
   
    
  }
  
  public double getDist(IPoint3d n0, IPoint3d n1){
    double dist = 0.0; 
    
    double dx = n0.getX() - n1.getX();
    double dy = n0.getY() - n1.getY();
    
    dist = Math.sqrt(dx*dx+ dy*dy); 
    return dist;
  }
  
  public ArrayList<ParametricElement> getElementsSharingNode(MfreeNode mfnode) {
  //obtaining elements that share the given mfreenode
  ArrayList<ParametricElement> nodesElemList = new ArrayList<ParametricElement>();
 
 for (int j = 0; j < this.getMfreeElementsList().size(); j++){
   ParametricElement e = (ParametricElement) this.getMfreeElementsList().get(j);
     
   ArrayList<ElementNode> incidence = e.getIncidence();
       
   //composing a list that contains the elements forming the cloud
   for (int m = 0; m < incidence.size(); m++){
     
     if (incidence.get(m).getLabel().equals(mfnode.getLabel())){
         nodesElemList.add(e);          
     }
   
   }      
      
 }
  
 return nodesElemList; 
     
 }
  
  
  public void setSidesOnElementValues() {
  //setting sides 
  for (int j=0; j<this.getMfreeElementsList().size();j++){
    ParametricElement e = (ParametricElement) this.getMfreeElementsList().get(j);
    System.out.println("e: " + e.getLabel());
    
    ArrayList<ElementNode> incidence = e.getIncidence();
          
    for (int k=0; k<this.getMfreeElementsList().size();k++){
      String[][] sides = new String[4][2];
      
      sides[0][0] = incidence.get(0).getLabel();
      sides[0][1] = incidence.get(1).getLabel();
      
      sides[1][0] = incidence.get(1).getLabel();
      sides[1][1] = incidence.get(2).getLabel();
      
      sides[2][0] = incidence.get(2).getLabel();
      sides[2][1] = incidence.get(3).getLabel();
      
      sides[3][0] = incidence.get(3).getLabel();
      sides[3][1] = incidence.get(0).getLabel();
      
      e.setElementValues("SIDES", sides);
   }      
  }  
  }
  
  /**
   * Return the number of generalCells
   * 
   * @return number of generalCells
   */

  public int getNumberOfGeneralCell() {
    return (generalCell.size());
  }


  /**
   * Returns this generalCell list.
   * 
   * @return Returns this generalCell list.
   */
  public ArrayList<Element> getGeneralCellList() {
    return (generalCell);
  }



  /**
   * Sets this generalCell list.
   * 
   * @param ge The GeneralCell list.
   */
  public void setGeneralCellList(ArrayList<Element> ge) {
    this.generalCell = ge;
  }

  /**


  /**
   * Adds the specified generalCell to the generalCell list.
   * 
   * @param a The generalCell to be added to the generalCell list.
   */
  public void addGeneralCell(Element a) {
    generalCell.add(a);
  }



  @Override
  public void initKeys() {
    MfreeNode.setNodeLabels(MfreeNode.STATE_VARIABLE, this.getProblemDriver().getStateVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.DERIVED_STATE_VARIABLE, this.getProblemDriver().getDerivedStateVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.SECOND_DERIVED_STATE_VARIABLE,
        this.getProblemDriver().getSecondDerivedStateVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.DUAL_VARIABLE, this.getProblemDriver().getDualVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.PRE_STATE_VARIABLE,
        "Prescribed " + this.getProblemDriver().getStateVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.PRE_DERIVED_STATE_VARIABLE,
        "Prescribed " + this.getProblemDriver().getDerivedStateVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.PRE_DUAL_VARIABLE,
        "Prescribed " + this.getProblemDriver().getDualVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.UNKNOWN_DUAL_VARIABLE,
        "Unknown " + this.getProblemDriver().getDualVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.COEFFICIENTS_A, this.getProblemDriver().getCoefficientALabel());
    MfreeNode.setNodeLabels(MfreeNode.COEFFICIENTS_B, this.getProblemDriver().getCoefficientBLabel());
    MfreeNode.setNodeLabels(MfreeNode.COEFFICIENTS_C, this.getProblemDriver().getCoefficientCLabel());
    MfreeNode.setNodeLabels(MfreeNode.ACTIVE, "ACTIVE");
    MfreeNode.setNodeLabels(MfreeNode.MLS_PARAMETERS, this.getProblemDriver().getStateVariableLabel() + " Parameters");
    MfreeNode.setNodeLabels(MfreeNode.VORONOIVERTICES, "VORONOI_VERTICES");
    MfreeNode.setNodeLabels(MfreeNode.MFREE_NODAL_STRAINS, "MFREE_NODAL_STRAINS");
    MfreeNode.setNodeLabels(MfreeNode.MFREE_NODAL_STRESSES, "MFREE_NODAL_STRESSES");
  }

  /**
   * Gets the enriched shape functions.
   * 
   * @return hp cloud enriched shape functions
   */
  public HpCloudEnrichedShape getHpCloudEnrichedShape() {
    return hpCloudEnrichedShape;
  }

  /**
   * Gets the enriched shape functions.
   * 
   * @param hpCloudEnrichedShape hp cloud enriched shape functions
   */
  public void setHpCloudEnrichedShape(HpCloudEnrichedShape hpCloudEnrichedShape) {
    this.hpCloudEnrichedShape = hpCloudEnrichedShape;
  }

  @Override
  public void update() throws Exception {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(this);

    ListIterator<Element> cells = this.getMfreeElementsList().listIterator();
    while (cells.hasNext()) {
      Element cell = cells.next();
      cell.update();
    }

  }

  /**
   * Adds the specified ValueCase to the Values list.
   * 
   * @param a The Values to be added to the Values list.
   */
  public void add(FemValues a) {
    if (restraints.isEmpty()) {
      restraints.add(a);
      return;
    } else {
      FemValues lc;
      ListIterator<FemValues> lcs = restraints.listIterator();
      while (lcs.hasNext()) {
        lc = lcs.next();
        if (!lc.getLabel().equals(a.getLabel())) {
          restraints.add(a);
          return;
        }
      }
    }
  }

  /**
   * @return mfCrack
   */
  public int getMfCrack() {
    return this.mfCrack;
  }

  /**
   * @param crack crack
   */
  public void setMfCrack(int crack) {
    this.mfCrack = crack;
  }

  /**
   * Creates an MfreeElement with the ElementValue parameter and adds this new
   * MfreeElement to the MfreeBoundaryElements list with the adequate Boundary
   * Condition type and integration order. If the integration order is not
   * specified, the integration order of the element shape is used (not always
   * good).
   * 
   * @param a The MfreeElement to be added to the MfreeBoundary list.
   * @param label The title for this new MfreeElement.
   * @param type The type of boundary condition. True if essential
   * @param intOrder The order of integration of this boundary element
   *          condition, false if not.
   * @return The Boundary Element just created.
   */
  public Element addMfreeBoundaryElement(ElementValue a, String label, boolean type, int intOrder) {
    Element elm;
    String boundaryConditionType = "";
    // if (model instanceof HpCloudModel){
    String boundaryElemetType = a.getBoundaryElementType(HpCloudModel.class.getSimpleName());
    String boundaryElementAnalysisModelLabel = a.getBoundaryElementAnalysisModelLabel(
        HpCloudModel.class.getSimpleName(), this.getGlobalAnalysisModel().getDominion());
    // } else if()
    int[] io = new int[3];
    for (int i = 0; i < a.getShape().getNumberOfNaturalCoords(); ++i) {
      if (intOrder == 0) {
        io[i] = a.getShape().getIntegrationOrder();
      } else {
        io[i] = intOrder;
      }
    }

    elm = Element.createInstance(boundaryElemetType);
    elm.setShape(a.getShape());
    AnalysisModel boundaryElementAnalysisModel = AnalysisModel.createInstance(boundaryElementAnalysisModelLabel);
    elm.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
    elm.setAnalysisModel(boundaryElementAnalysisModel);
    elm.setMyProblemDriver(this.getProblemDriver());
    elm.setLabel(label);
    ConstitutiveModel cm = this.getConstitutiveModelsList().get(0);
    elm.setConstitutiveModel(cm);
    elm.addDegeneration(this.getDegenerationsList().get(0));

    ArrayList<PointValue> pvList = a.getPointValuesList();
    ArrayList<ElementNode> nodeList = new ArrayList<ElementNode>();
    Node node;

    for (int i = 0; i < pvList.size(); ++i) {
      node = new Node(pvList.get(i).getCoord());
      String lab = label + " " + i;
      node.setLabel(lab);

      if (type) {
        node.setNodeValues(Node.PRE_STATE_VARIABLE, pvList.get(i).getValues());
        node.setNodeValues(Node.RESTRAINTS, pvList.get(i).getNatures());
        boundaryConditionType = ESSENTIAL_BOUNDARIES;
      } else {
        node.setNodeValues(Node.PRE_DUAL_VARIABLE, pvList.get(i).getValues());
        boundaryConditionType = NATURAL_BOUNDARIES;
      }

      ElementNode elNode = new ElementNode(node);
      MfreeNode mfNode = new MfreeNode(node);
      elNode.setMfreeNode(mfNode);
      nodeList.add(elNode);

      if ( this.getMfBoundaryNodes().containsKey(boundaryConditionType)) {
        this.getMfreeBoundaryNodesList(boundaryConditionType).add(mfNode);
      } else {
        this.getMfBoundaryNodes().put(boundaryConditionType, new ArrayList<MfreeNode>());
        this.getMfBoundaryNodes().get(boundaryConditionType).add(mfNode);
      }
    }

    elm.setIncidence(nodeList);
    ((ParametricElement) elm).setIntegrationOrder(io);

    if (this.getMfBoundaryElements().containsKey(boundaryConditionType)) {
      this.getMfreeBoundaryElementsList(boundaryConditionType).add(elm);
    } else {
      this.getMfBoundaryElements().put(boundaryConditionType, new ArrayList<Element>());
      this.getMfBoundaryElements().get(boundaryConditionType).add(elm);
    }

    return elm;
  }

 


  /**
   * This method takes the list of nodes and reorganizes it in order to be
   * possible a automatic triangulation by Delaunay.
   */
  public void reorganizeNodesList() {
    List<Node> nodes = this.getNodesList();
    double dist = 0.0;
    List<Double> distances = new ArrayList<Double>();
    List<Node> ordenatedNodes = new ArrayList<Node>();
    List<Node> collinearNodes = new ArrayList<Node>();

    for (int k = 0; k < nodes.size(); ++k) {
      Node node = nodes.get(k);
      dist = nodes.get(k).getPoint().distance(nodes.get(0).getPoint());
      if (!(distances.size() == 0)) {
        for (int l = 0; l < distances.size(); ++l) {
          if (dist <= distances.get(l)) {
            distances.add(l, dist);
            ordenatedNodes.add(l, node);
            break;
          } else if (l == distances.size() - 1) {
            distances.add(dist);
            ordenatedNodes.add(node);
            break;
          }
        }
      } else {
        distances.add(dist);
        ordenatedNodes.add(node);
      }
    }

    Segment seg = new Segment();
    for (int i = 2; i < ordenatedNodes.size(); ++i) {
      if (seg.collinear(ordenatedNodes.get(0), ordenatedNodes.get(1), ordenatedNodes.get(i))) {
        collinearNodes.add(ordenatedNodes.get(i));
      } else if (collinearNodes.isEmpty()) {
        break;
      } else {
        for (int j = 0; j < collinearNodes.size(); ++j) {
          ordenatedNodes.add(i + 1 + j, collinearNodes.get(j));
        }
        for (int j = 0; j < collinearNodes.size(); ++j) {
          ordenatedNodes.remove(collinearNodes.get(j));
        }
        break;
      }
    }

    this.getNodesList().clear();
    for (int i = 0; i < ordenatedNodes.size(); ++i) {
      this.add(ordenatedNodes.get(i));
    }
  }

}
