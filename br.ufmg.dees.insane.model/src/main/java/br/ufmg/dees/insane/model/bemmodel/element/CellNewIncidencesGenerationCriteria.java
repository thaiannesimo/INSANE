package br.ufmg.dees.insane.model.bemmodel.element;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscontLinearDisplacements;

public class CellNewIncidencesGenerationCriteria {
  
  private int numberOfNewIncidences = 2;
  
  
  /** Returns the internal element that will contain the new incidences.
   * @param model A BemModel.
   * @return newbes A list of new internal elements. */
  public ArrayList<BemElement> check(BemModel model) {

    ArrayList<BemElement> newbes = new ArrayList<BemElement>();
    
    int elementListSize = model.getElementsList().size();

    if(((BemElementWithEmbeddedDiscontLinearDisplacements) model.getElementsList().get(elementListSize-1)).getDiscontActive() == true 
        && ((BemElementWithEmbeddedDiscontLinearDisplacements) model.getElementsList().get(elementListSize-1)).getIncidence().size() == 1){
      newbes.add(((BemElementWithEmbeddedDiscontLinearDisplacements) model.getElementsList().get(elementListSize-1)));
      insertionOfNewIncidences(newbes);
      initNewIncidences(newbes);
      initNewIncidencesDgn(newbes, model);
      initIncidencesDiscontParameters(newbes);
    }

    return newbes;

  }
  
  public void insertionOfNewIncidences(ArrayList<BemElement> newbes){
    
    ArrayList<ElementNode> geomIncOfDiscontInitialEdge = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getGeomIncOfDiscontInitialEdge();
    
    double initDiscontPos = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getInitDiscontPos();
    
    IVector discontNormal = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getDiscontinuityNormalVector();
    
    IPoint3d pinit = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getEdgePoint(geomIncOfDiscontInitialEdge, initDiscontPos);
    
    IPoint3d pfinal = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getEdgeInterceptionPoint(pinit, discontNormal);

    for(int i=0; i<numberOfNewIncidences; i++){
      ElementNode elmNode = new ElementNode();
      BemNode node = new BemNode();
      node.setLabel("N" + (i+2) + ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getLabel());
      double x, y;
      x = (((pfinal.getX() - pinit.getX())*(i+1))/(numberOfNewIncidences+1)) + pinit.getX();
      y = (((pfinal.getY() - pinit.getY())*(i+1))/(numberOfNewIncidences+1)) + pinit.getY();
      node.setPoint(new IPoint3d(x,y));
      node.setInternal(true);
      elmNode.setNode(node);
      ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getIncidence().add(elmNode);
    }
    
    ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).setShape(new BQ1Other3());
    
  }
  
  public void initNewIncidences(ArrayList<BemElement> newbes) {

    // (* Internal Element *)
    
    BemElementWithEmbeddedDiscontLinearDisplacements be = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0));
    
    String fieldLabel = null;
    
    if (be.getFieldLabel() == null) {
      fieldLabel = be.INITIAL_FIELD;
    }else {
      fieldLabel = be.getFieldLabel();
    }

    int nSize = be.getNumberOfEquationsForInternalElementNodes();
    for (int n = 1; n < be.getIncidence().size(); n++) {
      IntPointValues equations = new IntPointValues();
      IntPointValues divEquations = new IntPointValues();
      for (int k = 0; k < nSize; k++) {
        equations.addPointValue(0);
        divEquations.addPointValue(0);
      }
      DoublePointValues fieldVar = new DoublePointValues();
      for (int i = 0; i < be.getNumberOfEquationsForInternalElementNodes(); i++) {
        fieldVar.addPointValue(0.0);
      }
      be.getIncidence().get(n).getElementNodeValues().put(ElementNode.EQUATIONS, equations);
      be.getIncidence().get(n).getElementNodeValues().put(ElementNode.DIVEQUATIONS, divEquations);
      be.getIncidence().get(n).getElementNodeValues().put(fieldLabel, fieldVar);
    }
    

  }
  
  public void initNewIncidencesDgn(ArrayList<BemElement> newbes, BemModel model){
    
    BemElementWithEmbeddedDiscontLinearDisplacements be = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0));
    
    Material mat = Material.createInstance(model.getMaterialsList().get(0).getLabel());
    mat.setMaterialValues(model.getMaterialsList().get(0).getMaterialValues());
    double gf = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getGf();
    double ro = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getRo();
    double kparam = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getK();
    double beta = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getBeta();
    boolean sd = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getDirectStrongDiscontRegime();
    mat.setDamageLaw(new DamageLawExponentialForCsda(gf, ro, kparam, beta, sd));
    model.add(mat);
    
    AnalysisModel am = model.getGlobalAnalysisModel();

    ConstitutiveModel cm = model.getConstitutiveModelsList().get(0);
    
    for(int i = 0; i < be.getIncidence().size(); i++){
      
      if (((BemNode) be.getIncidence().get(i).getNode()).getDgn() == null) {

        BemDegenerationForCsda dgn = new BemDegenerationForCsda();
        dgn.setOriginalLabel("BEMDegenerationForCSDA");
        Representation rep = new Representation(cm, am);
        dgn.setMaterial(mat);
        rep.setCartesianCoords(be.getIncidence().get(i).getNode().getPoint());
        dgn.setRepresentation(rep);
        dgn.init(be.getInitialLocBandwidth());

        ((BemNode) be.getIncidence().get(i).getNode()).setDgn(dgn);
        
        ((BemDegenerationForCsda) ((BemNode) be.getIncidence().get(i).getNode()).getDgn()).setIsNewNode(true);

      }
      
    }
    
    for (int i = 1; i < be.getIncidence().size(); i++) {
    ((BemNode) be.getIncidence().get(i).getNode())
      .init(model.getGlobalAnalysisModel(), mat, model.getConstitutiveModelsList().get(0));
    be.addDegeneration(((BemNode) be.getIncidence().get(i).getNode()).getDgn());
    model.add(be.getIncidence().get(i).getNode());
    }
    
  }
  
  public void initIncidencesDiscontParameters(ArrayList<BemElement> newbes){
    
    BemElementWithEmbeddedDiscontLinearDisplacements be = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0));
    
    for(int j = 0; j < be.getIncidence().size(); j++){
      
      ElementNode nAux = be.getIncidence().get(j);
      
      BemNode bnAux = (BemNode) nAux.getNode();
     
      ((BemDegenerationForCsda) bnAux.getDgn()).setDiscontActiveStatus(true);
    
      ((BemDegenerationForCsda) bnAux.getDgn()).
      setDiscontinuityNormalVector(((BemElementWithEmbeddedDiscontLinearDisplacements) be).
          getDiscontinuityNormalVector());
    
      IPoint3d pCartCoord = bnAux.getPoint();
    
      ((BemElementWithEmbeddedDiscontLinearDisplacements) be).setShape(new BQ4());
    
      IPoint3d pNatCoord = ((BemElementWithEmbeddedDiscontLinearDisplacements) be).getNaturalCoords(pCartCoord);
    
      ((BemElementWithEmbeddedDiscontLinearDisplacements) be).setShape(new BQ1Other3());
    
      IVector geomGradVector = ((BemElementWithEmbeddedDiscontLinearDisplacements) be).getGradPhiVector(pNatCoord);
    
      IMatrix mMatrix = ((BemElementWithEmbeddedDiscontLinearDisplacements) be).calcMmatrix(pCartCoord);
      
      IMatrix jMatrix = ((BemElementWithEmbeddedDiscontLinearDisplacements) be).calcJmatrix();
    
      double mFunction = ((BemElementWithEmbeddedDiscontLinearDisplacements) be).calcMfunction(pNatCoord);
    
      ((BemDegenerationForCsda) bnAux.getDgn()).setGeometricGradientVector(geomGradVector);
    
      ((BemDegenerationForCsda) bnAux.getDgn()).setMmatrix(mMatrix);
    
      ((BemDegenerationForCsda) bnAux.getDgn()).setJmatrix(jMatrix);
    
      ((BemDegenerationForCsda) bnAux.getDgn()).setMfunction(mFunction);

    }
    
  }

}
