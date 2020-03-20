package br.ufmg.dees.insane.model.bemmodel.element;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other2;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1OtherLinear;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscontLinearDisplacements;

public class CellNewIncidencesGenerationCriteria {
  
  private Degeneration oldDegeneration;

  /** Returns the internal element that will contain the new incidences.
   * @param model A BemModel.
   * @return newbes A list of new internal elements. */
  public void check(BemModel model, BemElement element) {

    ArrayList<BemElement> newbes = new ArrayList<BemElement>();
 
    if(element != null){
      newbes.add(element);
      insertionOfNewIncidences(newbes, model); 
      initNewIncidences(newbes);
      initNewIncidencesDgn(newbes, model);
      ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).initDiscontParametersOfNewIncidences();
    }

  }
  
  public void insertionOfNewIncidences(ArrayList<BemElement> newbes, BemModel model){
    
    ArrayList<Integer> nunEqInternalDoF = newbes.get(0).getIncidence().get(0).getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
    
    ArrayList<Integer> nunBoundaryAndInternalDiv = newbes.get(0).getIncidence().get(0).getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
    
    ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).setNunEqInternalDoF(nunEqInternalDoF);
    
    ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).setNunBoundaryAndInternalDiv(nunBoundaryAndInternalDiv);
    
    boolean sd = ((DamageLawExponentialForCsda) model.getMaterialsList().get(0).getDamageLaw()).getDirectStrongDiscontRegime();
    
    if(sd == false) {
      oldDegeneration = ((BemDegenerationForCsda) ((BemNode) newbes.get(0).getIncidence().get(0).getNode()).getDgn());
    }
    
    model.getNodesList().remove(newbes.get(0).getIncidence().get(0).getNode());
    
    ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getIncidence().clear();
    
    IPoint3d pinit = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getInitDiscontPoint();
    
    IPoint3d pfinal = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getFinalDiscontPoint();
    
    int numberOfNewIncidences = ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getNumberOfNewIncidences();

    for(int i=0; i<numberOfNewIncidences; i++){
      ElementNode elmNode = new ElementNode();
      BemNode node = new BemNode();
      node.setLabel("N" + (i+1) + ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getLabel());
      double x, y;
      
//      x = (((pfinal.getX() - pinit.getX())*(i+1))/(numberOfNewIncidences+1)) + pinit.getX();
//      y = (((pfinal.getY() - pinit.getY())*(i+1))/(numberOfNewIncidences+1)) + pinit.getY();

      if(i==0) {

        x = ((pfinal.getX() - pinit.getX())*(0.3333333333)) + pinit.getX();
        y = ((pfinal.getY() - pinit.getY())*(0.3333333333)) + pinit.getY();
        
//        x = ((pfinal.getX() - pinit.getX())*(0.35)) + pinit.getX();
//        y = ((pfinal.getY() - pinit.getY())*(0.35)) + pinit.getY();

      } else {

        x = ((pfinal.getX() - pinit.getX())*(0.6666666667)) + pinit.getX();
        y = ((pfinal.getY() - pinit.getY())*(0.6666666667)) + pinit.getY();
        
//        x = ((pfinal.getX() - pinit.getX())*(0.65)) + pinit.getX();
//        y = ((pfinal.getY() - pinit.getY())*(0.65)) + pinit.getY();

      }
      
      node.setPoint(new IPoint3d(x,y)); 
      node.setInternal(true);
      elmNode.setNode(node);
      ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getIncidence().add(elmNode);
    }
    
    ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).setShape(new BQ1Other2());
  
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
    
    for (int n = 0; n < be.getIncidence().size(); n++) {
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
    
    boolean sd = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getDirectStrongDiscontRegime();
    
    Material mat1, mat2;
    
    double gf = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getGf();
    double ro = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getRo();
    double kparam = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getK();
    double beta = ((DamageLawExponentialForCsda) model
        .getMaterialsList().get(0).getDamageLaw()).getBeta();
    
    mat1 = Material.createInstance(model.getMaterialsList().get(0).getLabel());
    mat1.setMaterialValues(model.getMaterialsList().get(0).getMaterialValues());
    
    mat2 = Material.createInstance(model.getMaterialsList().get(0).getLabel());
    mat2.setMaterialValues(model.getMaterialsList().get(0).getMaterialValues());

    if(sd == true) {
      
      mat1.setDamageLaw(new DamageLawExponentialForCsda(gf, ro, kparam, beta, sd));
      model.add(mat1);
      
      mat2.setDamageLaw(new DamageLawExponentialForCsda(gf, ro, kparam, beta, sd));
      model.add(mat2);
     
    }else {
      
      mat1.setDamageLaw(new DamageLawExponentialForCsda(gf, ro, kparam, beta, sd));
      mat2.setDamageLaw(new DamageLawExponentialForCsda(gf, ro, kparam, beta, sd));
      
      double hb = ((DamageLawExponentialForCsda) oldDegeneration.getMaterial().getDamageLaw()).getHb();
      double rb = ((DamageLawExponentialForCsda) oldDegeneration.getMaterial().getDamageLaw()).getRb();
      double qb = ((DamageLawExponentialForCsda) oldDegeneration.getMaterial().getDamageLaw()).getQb();
      double qsd = ((DamageLawExponentialForCsda) oldDegeneration.getMaterial().getDamageLaw()).getQsd();
      double rsd = ((DamageLawExponentialForCsda) oldDegeneration.getMaterial().getDamageLaw()).getRsd();
      double h = ((DamageLawExponentialForCsda) oldDegeneration.getMaterial().getDamageLaw()).getH();
      double l = ((DamageLawExponentialForCsda) oldDegeneration.getMaterial().getDamageLaw()).getL();
      boolean bifurcated = ((DamageLawExponentialForCsda) oldDegeneration.getMaterial().getDamageLaw()).getBifurcationRegime();
      boolean strgReg = ((DamageLawExponentialForCsda) oldDegeneration.getMaterial().getDamageLaw()).getStrongDiscontRegime();
      
      ((DamageLawExponentialForCsda) mat1.getDamageLaw()).setHb(hb);
      ((DamageLawExponentialForCsda) mat1.getDamageLaw()).setRb(rb);
      ((DamageLawExponentialForCsda) mat1.getDamageLaw()).setQb(qb);
      ((DamageLawExponentialForCsda) mat1.getDamageLaw()).setQsd(qsd);
      ((DamageLawExponentialForCsda) mat1.getDamageLaw()).setRsd(rsd);
      ((DamageLawExponentialForCsda) mat1.getDamageLaw()).setH(h);
      ((DamageLawExponentialForCsda) mat1.getDamageLaw()).setL(l);
      ((DamageLawExponentialForCsda) mat1.getDamageLaw()).setBifurcationRegime(bifurcated);
      ((DamageLawExponentialForCsda) mat1.getDamageLaw()).setStrongDiscontRegime(strgReg);
      
      ((DamageLawExponentialForCsda) mat2.getDamageLaw()).setHb(hb);
      ((DamageLawExponentialForCsda) mat2.getDamageLaw()).setRb(rb);
      ((DamageLawExponentialForCsda) mat2.getDamageLaw()).setQb(qb);
      ((DamageLawExponentialForCsda) mat2.getDamageLaw()).setQsd(qsd);
      ((DamageLawExponentialForCsda) mat2.getDamageLaw()).setRsd(rsd);
      ((DamageLawExponentialForCsda) mat2.getDamageLaw()).setH(h);
      ((DamageLawExponentialForCsda) mat2.getDamageLaw()).setL(l);
      ((DamageLawExponentialForCsda) mat2.getDamageLaw()).setBifurcationRegime(bifurcated);
      ((DamageLawExponentialForCsda) mat2.getDamageLaw()).setStrongDiscontRegime(strgReg);
      
      model.add(mat1);
      model.add(mat2);
      
    }
    
    AnalysisModel am = model.getGlobalAnalysisModel();

    ConstitutiveModel cm = model.getConstitutiveModelsList().get(0);
    
    for(int i = 0; i < be.getIncidence().size(); i++){
      
      if (((BemNode) be.getIncidence().get(i).getNode()).getDgn() == null) {

        BemDegenerationForCsda dgn = new BemDegenerationForCsda(); // Ok
        dgn.setOriginalLabel("BEMDegenerationForCSDA"); // Ok
        Representation rep = new Representation(cm, am); // Ok
        
        if(i == 0) {
          dgn.setMaterial(mat1); // Ok
        } else if (i == 1){
          dgn.setMaterial(mat2); // Ok
        }

        rep.setCartesianCoords(be.getIncidence().get(i).getNode().getPoint()); // Ok
        
        if(sd == false) {
          HashMap pv = new HashMap(oldDegeneration.getRepresentation().getPreviousVariables()); // Ok
          HashMap cv = new HashMap(oldDegeneration.getRepresentation().getConstitutiveVariables()); // Ok
          rep.setPreviousVariables(pv); // Ok
          rep.setConstitutiveVariables(cv); // Ok
        }
        
        dgn.setRepresentation(rep); // Ok
        dgn.init(be.getInitialLocBandwidth()); // Ok

        ((BemNode) be.getIncidence().get(i).getNode()).setDgn(dgn); // Ok
        
        ((BemDegenerationForCsda) ((BemNode) be.getIncidence().get(i).getNode()).getDgn()).setIsNewNode(true); // Ok

      }
      
    }
    
    //((DamageLawExponentialForCsda) ((BemDegenerationForCsda) ((BemNode) be.getIncidence().get(0).getNode()).getDgn()).getMaterial().getDamageLaw()).setBeta(0.222);
    
    //((BemNode) be.getIncidence().get(0).getNode()).getDgn().getRepresentation().setConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE, 0.777);
    
    for (int i = 0; i < be.getIncidence().size(); i++) {
      if(((BemDegenerationForCsda) ((BemNode) be.getIncidence().get(i).getNode()).getDgn()).getIsNewNode() == true){
        
        if(i == 0) {
          ((BemNode) be.getIncidence().get(i).getNode())
          .init(model.getGlobalAnalysisModel(), mat1, model.getConstitutiveModelsList().get(0));
        } else if(i == 1) {
          ((BemNode) be.getIncidence().get(i).getNode())
          .init(model.getGlobalAnalysisModel(), mat2, model.getConstitutiveModelsList().get(0));
        }

        be.addDegeneration(((BemNode) be.getIncidence().get(i).getNode()).getDgn());
        model.add(be.getIncidence().get(i).getNode());
      }
    }
    
  }
  
}
