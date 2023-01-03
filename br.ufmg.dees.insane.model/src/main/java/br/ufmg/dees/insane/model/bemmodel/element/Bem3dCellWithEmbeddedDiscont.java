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

package br.ufmg.dees.insane.model.bemmodel.element;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.Iterator;


/**
 * A class representing a 3D Cells with embedded strong discontinuity.
 * @since December 2020
 */
public class Bem3dCellWithEmbeddedDiscont extends BemConstantElement {

  
  private static final long serialVersionUID = 1L;

  /** The geometric incidences affected by displacement jump. */
  private ArrayList<ElementNode> geomIncAffectedByDispJump = new ArrayList<ElementNode>();

  /** The geometric incidences that define the surface where the discontinuity surface initiates. */
  private ArrayList<ElementNode> geomIncOfDiscontInitialFace = new ArrayList<ElementNode>();

  /** The geometric incidences that define the surface where the discontinuity surface finishes. */
  private ArrayList<ElementNode> geomIncOfDiscontFinalFace = new ArrayList<ElementNode>();

  
    
  /** The geometric incidences that define the edge where the discontinuity surface initiates. */
  private ArrayList<ElementNode> geomIncOfDiscontInitialEdge = new ArrayList<ElementNode>();

  /** The geometric incidences that define the edge where the discontinuity surface finishes. */
  private ArrayList<ElementNode> geomIncOfDiscontFinalEdge = new ArrayList<ElementNode>();  
  
  /* 1D-coordinate that defines the initial position of the discontinuity: 0 for the first edge node, 1 for final edge node. */
  private double initDiscontPos;

  /* 1D-coordinate that defines the final position of the discontinuity: 0 for the first edge node, 1 for final edge node. */
  private double finalDiscontPos;

  /**
   * A method to set the array of node elements affected by displacement jump, given the initial point of the
   * discontinuity surface and its normal orientation.
   * @param pinit An IPoint3d, the initial point
   * @param normal An IVector the normal to the discontinuity surface
   */
  public void setGeomIncAffectedByDispJump(IPoint3d pinit, IVector normal) {

    geomIncAffectedByDispJump.clear();
    
    for (int i = 0; i < this.getGeometricIncidences().size(); i++) {

      ElementNode node = this.getGeometricIncidences().get(i);
      
      IVector pinitToNode = new IVector(this.getAnalysisModel().getDominion());
      pinitToNode.setElement(0, (node.getX() - pinit.getX()));
      pinitToNode.setElement(1, (node.getY() - pinit.getY()));
      pinitToNode.setElement(2, (node.getZ() - pinit.getZ()));
      pinitToNode.scale(1.0 / pinitToNode.norm());
      
      double aux = normal.dot(pinitToNode);
      
      if (aux > +1.0e-5) {
        geomIncAffectedByDispJump.add(node);
      } else if (aux < +1.0e-5 && aux > -1.0e-5) {
//        System.out.print(" Warn.: discontinuity surface intercepts the geometric cell node: " + node.getLabel() + "\n");
//        throw new UnsupportedOperationException();
      }

    }  // end loop GeometricIncidences
  }  // end method setGeomIncAffectedByDispJump

  
  /**
   * Set the geometric incidences affected by the displacement jump.
   * @param affIncidences The ArrayList with the affected incidences.
   */
  public void setGeomIncAffectedByDispJump(ArrayList<ElementNode> affIncidences) {
    for (int i = 0; i < affIncidences.size(); i++) {
      geomIncAffectedByDispJump.add(i, affIncidences.get(i));
    }
  }

  /**
   * Get the geometric incidences affected by the displacement jump.
   * @return geomIncAffectedByDispJump The ArrayList with the affected incidences.
   */
  public ArrayList<ElementNode> getGeomIncAffectedByDispJump() {
    return geomIncAffectedByDispJump;
  }

  
  

  
  /**
   * A method to set geomIncOfDiscontFinalFace, the array of element nodes defining the element's face which is intercepted by 
   * the edge of the discontinuity surface.
   */
  private void setGeomIncOfDiscontFinalFace() {
    
    ArrayList<ElementNode> finalFace = new ArrayList<ElementNode>();

    for (int i = 0; i < this.getGeometricIncidences().size(); i++) {
      
      if (!geomIncOfDiscontInitialFace.contains(this.getGeometricIncidences().get(i))){
        
        finalFace.add(this.getGeometricIncidences().get(i));        
        
      }
      
    }
      
    setGeomIncOfDiscontFinalFace(finalFace);
   
  }  // end of: setGeomIncOfDiscontFinalFace
  
  
  /**
   * Set the geometric incidences that define the final element face crossed by the discontinuity surface.
   * @param finalIncidences The ArrayList with the incidences.
   */
  public void setGeomIncOfDiscontFinalFace(ArrayList<ElementNode> finalIncidences) {
    for (int i = 0; i < finalIncidences.size(); i++) {
      geomIncOfDiscontFinalFace.add(i, finalIncidences.get(i));
    }
  }  
  
  /**
   * Set the geometric incidences that define the initial element face crossed by the discontinuity surface.
   * @param initIncidences The ArrayList with the incidences.
   */
  public void setGeomIncOfDiscontInitialFace(ArrayList<ElementNode> initIncidences) {
    for (int i = 0; i < initIncidences.size(); i++) {
      geomIncOfDiscontInitialFace.add(i, initIncidences.get(i));
    }
  }

  /**
   * Get the geometric incidences that define the initial element face crossed by the discontinuity surface.
   * @return geomIncOfDiscontInitialEdge The ArrayList with the incidences.
   */
  public ArrayList<ElementNode> getGeomIncOfDiscontInitialFace() {
    return geomIncOfDiscontInitialFace;
  }

  /**
   * Get the geometric incidences that define the final element edge crossed by the discontinuity surface.
   * @return geomIncOfDiscontFinalEdge The ArrayList with the incidences.
   */
  public ArrayList<ElementNode> getGeomIncOfDiscontFinalEdge() {
    return geomIncOfDiscontFinalEdge;
  }

  /**
   * Get the geometric incidences that define the final element face crossed by the discontinuity surface.
   * @return geomIncOfDiscontFinalEdge The ArrayList with the incidences.
   */
  public ArrayList<ElementNode> getGeomIncOfDiscontFinalFace() {
    return geomIncOfDiscontFinalFace;
  }
     
  /**
   * Set the 1D-coordinate for the initial discontinuity position.
   * @param pos A double with the coordinate.
   */
  public void setInitDiscontPos(double pos) {
    initDiscontPos = pos;
  }

  /**
   * Get the 1D-coordinate for the initial discontinuity position.
   * @return initDiscontPos The double with the coordinate.
   */
  public double getInitDiscontPos() {
    return initDiscontPos;
  }

  /**
   * Set the 1D-coordinate for the final discontinuity position.
   * @param pos A double with the coordinate.
   */
  public void setFinalDiscontPos(double pos) {
    finalDiscontPos = pos;
  }

  /**
   * Get the 1D-coordinate for the final discontinuity position.
   * @return finalDiscontPos The double with the coordinate.
   */
  public double getFinalDiscontPos() {
    return finalDiscontPos;
  }

  /**
   * Initialize a cell with embedded discontinuity.
   * @param am AnalysisModel.
   * @param mat Material.
   * @param cm ConstitutiveModel.
   */
  public void init(AnalysisModel am, Material mat, ConstitutiveModel cm) {

    super.init();

    if (((BemNode) this.getIncidence().get(0).getNode()).getDgn() == null) {

      BemDegenerationForCsda dgn = new BemDegenerationForCsda();
      dgn.setOriginalLabel("BEMDegenerationForCSDA");
      Representation rep = new Representation(cm, am);

//---------------------------------------------------------      
      Material mater = null;
      String label = mat.getLabel();
      mater = Material.createInstance(label);
      InelasticLaw dgLaw = new DamageLawExponentialForCsda();
      mater.setMaterialValues(mat.getMaterialValues());
      mater.setDamageLaw(dgLaw);
      double beta = ((DamageLawExponentialForCsda) mat.getDamageLaw()).getBeta();
      double gf = ((DamageLawExponentialForCsda) mat.getDamageLaw()).getGf();
      double k = ((DamageLawExponentialForCsda) mat.getDamageLaw()).getK();
      double ro = ((DamageLawExponentialForCsda) mat.getDamageLaw()).getRo();
      boolean directStrgReg = ((DamageLawExponentialForCsda) mat.getDamageLaw()).getDirectStrongDiscontRegime();
      ((DamageLawExponentialForCsda) mater.getDamageLaw()).setBeta(beta);
      ((DamageLawExponentialForCsda) mater.getDamageLaw()).setGf(gf);
      ((DamageLawExponentialForCsda) mater.getDamageLaw()).setK(k);
      ((DamageLawExponentialForCsda) mater.getDamageLaw()).setRo(ro);
      ((DamageLawExponentialForCsda) mater.getDamageLaw()).setDirectStrongDiscontRegime(directStrgReg);
      dgn.setMaterial(mater);
//---------------------------------------------------------
      
//      dgn.setMaterial(mat);
      rep.setCartesianCoords(this.getIncidence().get(0).getNode().getPoint());
      dgn.setRepresentation(rep);
      dgn.init(this.getInitialLocBandwidth());
      dgn.specificDamageVariablesInit();          // added dez22

      ((BemNode) this.getIncidence().get(0).getNode()).setDgn(dgn);

    }
  }

  
  /**
   * A method to track the discontinuity segment inside the element, using a normal direction given by degeneration.
   * By now (22dez20), it just takes the baricenter of the initial geometric face of the element as initial point, and the 
   * baricenter of the oposite face of the element as final point. The "geomIncOfDiscontInitialFace" and 
   * "geomIncOfDiscontFinalFace" are geometric nodes set in aleatory order. 
   * @param normal An IVector with the normal direction to the discontinuity surface
   */
  public void trackDiscontinuity(IVector normal) {

    IPoint3d pinit = new IPoint3d();
    for (int i = 0; i < geomIncOfDiscontInitialFace.size(); i++) {
      pinit.setX(pinit.getX() + geomIncOfDiscontInitialFace.get(i).getX());
      pinit.setY(pinit.getY() + geomIncOfDiscontInitialFace.get(i).getY());
      pinit.setZ(pinit.getZ() + geomIncOfDiscontInitialFace.get(i).getZ());
    }
    pinit.scale(1.0 / (double)geomIncOfDiscontInitialFace.size());
    
    IPoint3d pcenter = new IPoint3d();
    for (int i = 0; i < getGeometricIncidences().size(); i++) {
      pcenter.setX(pcenter.getX() + getGeometricIncidences().get(i).getX());
      pcenter.setY(pcenter.getY() + getGeometricIncidences().get(i).getY());
      pcenter.setZ(pcenter.getZ() + getGeometricIncidences().get(i).getZ());
    }
    pcenter.scale(1.0 / (double)getGeometricIncidences().size());
    
    try {
//      setGeomIncAffectedByDispJump(pinit, normal);
      setGeomIncAffectedByDispJump(pcenter, normal);
    } catch (Exception excep) {
      excep.printStackTrace();
    }

    setGeomIncOfDiscontFinalFace();

    IPoint3d pfinal = new IPoint3d();
    
    for (int i = 0; i < geomIncOfDiscontFinalFace.size(); i++) {
      pfinal.setX(pfinal.getX() + geomIncOfDiscontFinalFace.get(i).getX());
      pfinal.setY(pfinal.getY() + geomIncOfDiscontFinalFace.get(i).getY());
      pfinal.setZ(pfinal.getZ() + geomIncOfDiscontFinalFace.get(i).getZ());
    }
    
    pfinal.scale(1.0 / (double)geomIncOfDiscontFinalFace.size());

  }

  
  public void imposeDiscontinuitySurface() {
    
    for (ElementNode elementNode : this.getGeometricIncidences()) {
      if ( ((BemNode) elementNode.getNode()).isPreAffectedNode() ) {
        geomIncAffectedByDispJump.add(elementNode);
      }
    }
    if (this.geomIncAffectedByDispJump.size() < 4) {
      System.out.print("\n Error: cell "+ this.getLabel()+ " have less than 4 nodes pre-defined as affected-nodes. \n");
    }
    
 // normal to cell surface with affected nodes
    
  // sentido dos nós (sequencial ou alternado?)  
    IVector v12 = new IVector(geomIncAffectedByDispJump.get(0),geomIncAffectedByDispJump.get(1));
    IVector v13 = new IVector(geomIncAffectedByDispJump.get(0),geomIncAffectedByDispJump.get(2));
    IVector v14 = new IVector(geomIncAffectedByDispJump.get(0),geomIncAffectedByDispJump.get(3));

  // criar um ponto médio entre os nós afetados
    IPoint3d pcenter = new IPoint3d();
    for (int i = 0; i < geomIncAffectedByDispJump.size(); i++) {
      pcenter.setX(pcenter.getX() + geomIncAffectedByDispJump.get(i).getX());
      pcenter.setY(pcenter.getY() + geomIncAffectedByDispJump.get(i).getY());
      pcenter.setZ(pcenter.getZ() + geomIncAffectedByDispJump.get(i).getZ());
    }
    pcenter.scale(1.0 / (double)geomIncAffectedByDispJump.size());
  // criar vetores, resultantes da multiplicação vetorial de: vetor centro-un nó XVX vetor centro-outro nó
    IVector vectors = new IVector(3);

    IVector vi = new IVector(pcenter, geomIncAffectedByDispJump.get(0));
    IVector vii = new IVector(pcenter, geomIncAffectedByDispJump.get(1));
    IVector viii = new IVector(pcenter, geomIncAffectedByDispJump.get(2));
    IVector viv = new IVector(pcenter, geomIncAffectedByDispJump.get(3));
    vi.scale(1.0 / vi.norm());
    vii.scale(1.0 / vii.norm());
    viii.scale(1.0 / viii.norm());
    viv.scale(1.0 / viv.norm());

//    IVector vi = new IVector(3);
//    IVector vii = new IVector(3);
//    IVector viii = new IVector(3);
//    IVector viv = new IVector(3);
    
//      for (int i = 0; i < geomIncAffectedByDispJump.size(); i++) {
//        int j = i;
//        int k = i+1;
//        if ( i == geomIncAffectedByDispJump.size()) { k = 0; }
//        vi.setElement(0, (pcenter.getX() - geomIncAffectedByDispJump.get(j).getX()));
//        vi.setElement(1, (pcenter.getY() - geomIncAffectedByDispJump.get(j).getY()));
//        vi.setElement(2, (pcenter.getZ() - geomIncAffectedByDispJump.get(j).getZ()));
//        vi.scale(1.0 / vi.norm());
//        vii.setElement(0, (pcenter.getX() - geomIncAffectedByDispJump.get(k).getX()));
//        vii.setElement(1, (pcenter.getY() - geomIncAffectedByDispJump.get(k).getY()));
//        vii.setElement(2, (pcenter.getZ() - geomIncAffectedByDispJump.get(k).getZ()));
//        vii.scale(1.0 / vii.norm());        
//        viii.cross(vi, vii);
//        vectors.add(viii);
//      }

//    vi.setElement(0, (geomIncAffectedByDispJump.get(0).getX() - pcenter.getX()));
//    vi.setElement(1, (geomIncAffectedByDispJump.get(0).getY() - pcenter.getY()));
//    vi.setElement(2, (geomIncAffectedByDispJump.get(0).getZ() - pcenter.getZ()));
//    vi.scale(1.0 / vi.norm());
//    vii.setElement(0, (geomIncAffectedByDispJump.get(1).getX() - pcenter.getX()));
//    vii.setElement(1, (geomIncAffectedByDispJump.get(1).getY() - pcenter.getY()));
//    vii.setElement(2, (geomIncAffectedByDispJump.get(1).getZ() - pcenter.getZ()));
//    vii.scale(1.0 / vii.norm());
//    viii.setElement(0, (geomIncAffectedByDispJump.get(2).getX() - pcenter.getX()));
//    viii.setElement(1, (geomIncAffectedByDispJump.get(2).getY() - pcenter.getY()));
//    viii.setElement(2, (geomIncAffectedByDispJump.get(2).getZ() - pcenter.getZ()));
//    viii.scale(1.0 / viii.norm());
//    viv.setElement(0, (geomIncAffectedByDispJump.get(3).getX() - pcenter.getX()));
//    viv.setElement(1, (geomIncAffectedByDispJump.get(3).getY() - pcenter.getY()));
//    viv.setElement(2, (geomIncAffectedByDispJump.get(3).getZ() - pcenter.getZ()));
//    viv.scale(1.0 / viv.norm());
    
    if ((v12.cross(v13)).dot(v13.cross(v14)) > 0) {
      vectors.add(vi.cross(vii));
      vectors.add(vii.cross(viii));
      vectors.add(viii.cross(viv));
      vectors.add(viv.cross(vi));
    } else {
      vectors.add(vi.cross(vii));
      vectors.add(vii.cross(viv));
      vectors.add(viv.cross(viii));
      vectors.add(viii.cross(vi));        
    }
    
//    if ( vi.dot(vii) >= 0 && vii.dot(viii) >= 0 && viii.dot(viv) >= 0 && viv.dot(vi) >= 0) {
//      vectors.add(vi.cross(vii));
//      vectors.add(vii.cross(viii));
//      vectors.add(viii.cross(viv));
//      vectors.add(viv.cross(vi));
//    } else {
//      vectors.add(vi.cross(vii));
//      vectors.add(vii.cross(viv));
//      vectors.add(viv.cross(viii));
//      vectors.add(viii.cross(vi));        
//    }
  
    vectors.scale(1.0 / vectors.norm());  // normaliza os vetores normais somados, para obter um vetor medio
    
    // garante normal apontando pra fora
    IPoint3d cellcenter = new IPoint3d();
    for (int i = 0; i < getGeometricIncidences().size(); i++) {
      cellcenter.setX(cellcenter.getX() + getGeometricIncidences().get(i).getX());
      cellcenter.setY(cellcenter.getY() + getGeometricIncidences().get(i).getY());
      cellcenter.setZ(cellcenter.getZ() + getGeometricIncidences().get(i).getZ());
    }
    cellcenter.scale(1.0 / (double)getGeometricIncidences().size());
//    IVector vv = new IVector(3);
//    vv.setElement(0, (pcenter.getX() - cellcenter.getX()));
//    vv.setElement(1, (pcenter.getY() - cellcenter.getY()));
//    vv.setElement(2, (pcenter.getZ() - cellcenter.getZ()));
//    vv.scale(1.0 / vv.norm());
    
    IVector vv = new IVector(cellcenter, pcenter);
    vv.scale(1.0 / vi.norm());
    if ( vv.dot(vectors) < 0) {
      vectors.scale(-1.0);
    }
    
    ((BemDegenerationForCsda) this.getDegenerations().get(0)).setDiscontinuityNormalVector(vectors);
  }
  
  
  
  /**
   * A method to get the gradient of function Phi, which limits the jump displacements effects inside this element.
   * @return gradPhi the IVector with gradient components.
   */
  public IVector getGradPhiVector() {

    IVector gradPhi = new IVector(this.getAnalysisModel().getDominion());

    IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    IMatrix matrixDerivShape = this.getGeometricShape().getDerivedShapeFunction(new double[] { 0.0, 0.0, 0.0 }, matrixNodalCartCoords);
    IMatrix matrixDxDeta = new IMatrix(matrixDerivShape.getNumRow(), matrixNodalCartCoords.getNumCol());
    matrixDxDeta.mul(matrixDerivShape, matrixNodalCartCoords);

    IVector vectorDphiDeta = new IVector(this.getAnalysisModel().getDominion());
    for (int i = 0; i < this.getGeometricIncidences().size(); i++) {
      for (int j = 0; j < geomIncAffectedByDispJump.size(); j++) {
        if (((BemNode) this.getGeometricIncidences().get(i).getNode()).coincides((BemNode) geomIncAffectedByDispJump.get(j).getNode())) {
          vectorDphiDeta.add(matrixDerivShape.getColumn(i));
        }
      }
    }

    IMatrix matrixInvDxDeta = new IMatrix(matrixDxDeta.inverse3x3());

    gradPhi.set(matrixInvDxDeta.mul(vectorDphiDeta));

    return gradPhi;

  }

  /**
   * A method to return a cartesian point of an element edge given the edge's incidences and the 1D-coordinate, between
   * 0 and 1.
   * @param edgeNodes An array of element nodes, defining the edge.
   * @param position A double with the 1D-coordinate.
   * @return A IPoint3d.
   */
  private IPoint3d getEdgePoint(ArrayList<ElementNode> edgeNodes, double position) {

    double[] p1 = edgeNodes.get(0).getPoint().getCoords();
    double[] p2 = edgeNodes.get(edgeNodes.size() - 1).getPoint().getCoords();
    for (int i = 0; i < p1.length; i++) {
      p1[i] = p1[i] + (position * (p2[i] - p1[i]));
    }
    return new IPoint3d(p1);

  }


  /**
   * A method to determine the intersection between the discontinuity surface and the final element edge, i.e., the
   * ending point of the discontinuity segment inside the element. Note: it is necessary that the array with the
   * geometric incidences defining the final edge, geomIncOfDiscontFinalEdge, have been filled.
   * @param dip An IPoint3d with initial point of the discontinuity segment inside the element.
   * @param vNormal An IVector with the normal direction to the discontinuity surface.
   * @return An IPoint with final point of the discontinuity segment inside the element.
   */
  private IPoint3d getEdgeInterceptionPoint(IPoint3d dip, IVector normal) {

    double zero = +1.e-10;

    IPoint3d dp = new IPoint3d(dip.getX() + normal.getElement(1), dip.getY() - normal.getElement(0));
    IPoint3d ep1 = geomIncOfDiscontFinalEdge.get(0).getNode().getPoint();
    IPoint3d ep2 = geomIncOfDiscontFinalEdge.get(1).getNode().getPoint();

    if (Math.abs(dip.getX() - dp.getX()) > zero && Math.abs(ep1.getX() - ep2.getX()) > zero) {

      double da = (dip.getY() - dp.getY()) / (dip.getX() - dp.getX());
      double db = dip.getY() - (da * dip.getX());

      double ea = (ep1.getY() - ep2.getY()) / (ep1.getX() - ep2.getX());
      double eb = ep1.getY() - (ea * ep1.getX());

      double coordX = (eb - db) / (da - ea);
      double coordY = (da * coordX) + db;

      return new IPoint3d(coordX, coordY);

    } else if (Math.abs(dip.getX() - dp.getX()) <= zero) {

      double ea = (ep1.getY() - ep2.getY()) / (ep1.getX() - ep2.getX());
      double eb = ep1.getY() - (ea * ep1.getX());

      return new IPoint3d(dip.getX(), (ea * dip.getX()) + eb);

    } else if (Math.abs(ep1.getX() - ep2.getX()) <= zero) {

      double da = (dip.getY() - dp.getY()) / (dip.getX() - dp.getX());
      double db = dip.getY() - (da * dip.getX());

      return new IPoint3d(ep1.getX(), (da * ep1.getX()) + db);

    } else {

      System.out.print("\n Error during evaluating interception of discontinuity line " + "and the final element edge: both paralell to Y-axis. \n\n");
      throw new UnsupportedOperationException();

    }

  }

  /**
   * A method to return the discontinuity direction based on initial and final points of the discontinuity segment.
   * @return An IVector.
   */
  public IVector getDiscontinuityDirection() {
    IPoint3d pinit = getEdgePoint(geomIncOfDiscontInitialEdge, initDiscontPos);
    IPoint3d pfinal = getEdgePoint(geomIncOfDiscontFinalEdge, finalDiscontPos);
    IVector dir = new IVector(3);
    for (int i = 0; i < dir.getSize(); i++) {
      dir.setElement(i, pfinal.getCoords()[i] - pinit.getCoords()[i]);
    }
    return dir;
  }

  /**
   * A method to return a point, in global coordinates, of the element's edge intercepted by the final point of the
   * discontinuity segment.
   * @param pos A double The relative position.
   * @return An IPoint3d.
   */
  public IPoint3d getFinalDiscontPoint(double pos) {
    IPoint3d point = getEdgePoint(geomIncOfDiscontFinalEdge, pos);
    return point;
  }

  /**
   * A method to return the final discontinuity edge size.
   * @return A double.
   */
  public double getFinalDiscontinuityEdgeLength() {
    double length = geomIncOfDiscontFinalEdge.get(0).getPoint().distance(geomIncOfDiscontFinalEdge.get(1).getPoint());
    return length;
  }

  /**
   * A method to return define an initial value for localization bandwidth.
   * @return A double.
   */
  public double getInitialLocBandwidth() {
    return (this.getElementMeanLengthOfSidesHexahedral());
  }


  public void includeActivableCell(BemModel model) {

    setGeomIncOfDiscontFinalFace();
    
    if (model.getCellsList().size() == model.getActivableCellsDiscont().size()) {
      return;
    }
    // para cada célula do modelo
    for (BemElement cell : model.getCellsList()) {
      int count = 0;
      // para cada nó geometrico da celula
      for (int i = 0; i < ((Bem3dCellWithEmbeddedDiscont) cell).getGeometricIncidences().size(); i++) {
        ElementNode eNode = ((Bem3dCellWithEmbeddedDiscont) cell).getGeometricIncidences().get(i);
        // checa se o nó da vez está na lista de nós da face da celula recem-ativada
        if (this.getGeomIncOfDiscontFinalFace().contains(eNode)) {
          count++; 
        }
      }

      if ((cell.getLabel().equals(this.getLabel())) || (model.getActivableCellsDiscont().contains(cell))) {
        count = 0;
      }
      boolean isDiscontActive = ((BemDegenerationForCsda) cell.getDegenerations().get(0)).getDiscontActiveStatus();
      if (count > 3 && !isDiscontActive) {
        model.getActivableCellsDiscont().add(cell);
        if (((Bem3dCellWithEmbeddedDiscont) cell).getGeomIncOfDiscontInitialFace().isEmpty()) {
          setCommonAsGeomIncOfDiscontInitialFace(this,cell);  
        }
      }
      
    }
    // retira a célula recem-ativada da lista, já que não é mais ativável.
    model.getActivableCellsDiscont().remove(this);
  }
  
  
  
  /**
   * Set common nodes as GeomIncOfDiscontInitialFace in the second cell, givem two adjacent cells 
   */
  private void setCommonAsGeomIncOfDiscontInitialFace(Bem3dCellWithEmbeddedDiscont current, BemElement newActivable) {

    for (int i = 0; i < current.getGeomIncOfDiscontFinalFace().size(); i++) {
      ElementNode elNodeCurr = current.getGeomIncOfDiscontFinalFace().get(i);
      ArrayList<ElementNode> incidNewActivable = ((Bem3dCellWithEmbeddedDiscont) newActivable).getGeometricIncidences();
      if (incidNewActivable.contains(elNodeCurr)) {
        ((Bem3dCellWithEmbeddedDiscont) newActivable).getGeomIncOfDiscontInitialFace().add(elNodeCurr);
      }
    }
    
  }  // end of: setCommonAsGeomIncOfDiscontInitialFace
  
  
  
  
}