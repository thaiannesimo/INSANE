package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.shape.Q12;
import br.ufmg.dees.insane.model.femmodel.shape.Q16;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Q8;
import br.ufmg.dees.insane.model.femmodel.shape.Q9;
import br.ufmg.dees.insane.model.femmodel.shape.T10;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.femmodel.shape.T6;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CohesiveCrackTipEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.NearTipEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElementDiscreteCrack;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModelDiscreteCrack;
import br.ufmg.dees.insane.model.numericalintegrationredefinition.NumericalIntegrationRedefinition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a numerical integration modification for modeling crack
 * tips.
 * 
 * @author Bruna Caroline
 * @since April 2019 (04/04/2019).
 */
public class NumericalIntegrationDataManager extends ModelDataManager {

  /** Numerical integration redefinition for split elements. */
  private NumericalIntegrationRedefinition splitRedefinition;

  /** Numerical integration redefinition for elements with a crack tip. */
  private NumericalIntegrationRedefinition crackTipRedefinition;

  /**
   * The constructor of this class.
   */
  public NumericalIntegrationDataManager() {

  }

  /**
   * The constructor of this class.
   * 
   * @param model model.
   */
  public NumericalIntegrationDataManager(Model model) {
    this.setModel(model);
  }

  @Override
  public void init() {
    try {
      compute();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  @Override
  public void compute() throws Exception {
    ListIterator<Element> itElm = this.getModel().getElementsList().listIterator();
    while (itElm.hasNext()) {
      Element elm = itElm.next();
      if (((GFemModelDiscreteCrack) this.getModel()).isWithCrackPropagation()){
        if (((GFemElementDiscreteCrack) elm).isSplit()) {
        getSplitRedefinition().setElementToRedefine(elm);
        getSplitRedefinition().setup();
        }
      } else {
      this.setIsCrackTipInside((GFemElementDiscreteCrack) elm);
      if (((GFemElementDiscreteCrack) elm).isFullyDivided()) {
        getSplitRedefinition().setElementToRedefine(elm);
        getSplitRedefinition().setup();
      }
      if (((GFemElementDiscreteCrack) elm).isCrackTipInside()) {
        getSplitRedefinition().setElementToRedefine(elm);
        getSplitRedefinition().setup();
//        getCrackTipRedefinition().setElementToRedefine(elm);
//        getCrackTipRedefinition().setup();
      }
      }
    }
  }

  /**
   * Returns the numerical integration redefinition for a split element
   * 
   * @return Numerical integration redefinition
   */
  public NumericalIntegrationRedefinition getSplitRedefinition() {
    return splitRedefinition;
  }

  /**
   * Sets the numerical integration redefinition for a split element
   * 
   * @param splitRedefinition
   */
  public void setSplitRedefinition(NumericalIntegrationRedefinition splitRedefinition) {
    this.splitRedefinition = splitRedefinition;
  }

  /**
   * Returns the numerical integration redefinition for a element with a crack
   * tip
   * 
   * @return Numerical integration redefinition
   */
  public NumericalIntegrationRedefinition getCrackTipRedefinition() {
    return crackTipRedefinition;
  }

  /**
   * Sets the numerical integration redefinition for a element with a crack tip
   * 
   * @param crackTipRedefinition
   */
  public void setCrackTipRedefinition(NumericalIntegrationRedefinition crackTipRedefinition) {
    this.crackTipRedefinition = crackTipRedefinition;
  }

  /**
   * Sets the information if an element contains a crack tip
   */
  public void setIsCrackTipInside(Element elm) {

    ListIterator<EnrichmentType> enrichList = ((GFemModel) this.getModel()).getEnrichList().listIterator();
    while (enrichList.hasNext()) {
      EnrichmentType enrich = enrichList.next();
      if (enrich instanceof StableEnrichmentType) {
        enrich = enrich.getStableEnrichment();
      }
      if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2 || enrich instanceof NearTipEnrichment || enrich instanceof CohesiveCrackTipEnrichment) {

        IPoint3d initialPoint = new IPoint3d();
        initialPoint.setX(enrich.getInitialPoint().get(0));
        initialPoint.setY(enrich.getInitialPoint().get(1));
        initialPoint.setZ(enrich.getInitialPoint().get(2));
        if (ComputationalGeometry.isPointInPolygon(initialPoint, elm.getParametricElm().getIncidence())) {
          ((GFemElementDiscreteCrack) elm).setCrackTipInside(true);
          double x;
          if (elm.getParametricElm().getIncidence().get(1).getX() < elm.getParametricElm().getIncidence().get(2).getX()) {
            x = elm.getParametricElm().getIncidence().get(1).getX();
          } else {
            x = elm.getParametricElm().getIncidence().get(2).getX();
          }
          IPoint3d newIntersec = new IPoint3d();
          newIntersec.setX(x);
          newIntersec.setY(enrich.getInitialPoint().get(1));
          newIntersec.setZ(enrich.getInitialPoint().get(2));
          ((GFemElementDiscreteCrack) elm).setCrackIntersection(newIntersec);
          if (!(enrich instanceof CohesiveCrackTipEnrichment)) {
          this.getCrackTipRedefinition().setEnrichmentAssociated(enrich);
          }
          break;
        }
      }
    }
  }

  /**
   * Returns a list of the closest degenerations from each element node.
   * 
   * @param elm
   * @return list of degenerations
   */
  public ArrayList<Degeneration> getSelectedDegenerations(Element elm) {
    ArrayList<Degeneration> selectedDgns = new ArrayList<Degeneration>();
    IMatrix nodesNatCoords = new IMatrix();

    if (elm.getShape().getOriginalShape().getClass().getSimpleName().equals(Q4.class.getSimpleName())) {
      nodesNatCoords = elm.getShape().getNaturalNodalCoords();
    } else if (elm.getShape().getOriginalShape().getClass().getSimpleName().equals(Q8.class.getSimpleName())
        || elm.getShape().getOriginalShape().getClass().getSimpleName().equals(Q9.class.getSimpleName())) {
      IMatrix aux = elm.getShape().getNaturalNodalCoords();
      nodesNatCoords = new IMatrix(2, 4);

      nodesNatCoords.setElement(0, 0, aux.getElement(0, 0));
      nodesNatCoords.setElement(0, 1, aux.getElement(0, 2));
      nodesNatCoords.setElement(0, 2, aux.getElement(0, 4));
      nodesNatCoords.setElement(0, 3, aux.getElement(0, 6));
      nodesNatCoords.setElement(1, 0, aux.getElement(1, 0));
      nodesNatCoords.setElement(1, 1, aux.getElement(1, 2));
      nodesNatCoords.setElement(1, 2, aux.getElement(1, 4));
      nodesNatCoords.setElement(1, 3, aux.getElement(1, 6));
    } else if (elm.getShape().getOriginalShape().getClass().getSimpleName().equals(Q12.class.getSimpleName())
        || elm.getShape().getOriginalShape().getClass().getSimpleName().equals(Q16.class.getSimpleName())) {
      IMatrix aux = elm.getShape().getNaturalNodalCoords();
      nodesNatCoords = new IMatrix(2, 4);

      nodesNatCoords.setElement(0, 0, aux.getElement(0, 0));
      nodesNatCoords.setElement(0, 1, aux.getElement(0, 3));
      nodesNatCoords.setElement(0, 2, aux.getElement(0, 6));
      nodesNatCoords.setElement(0, 3, aux.getElement(0, 9));
      nodesNatCoords.setElement(1, 0, aux.getElement(1, 0));
      nodesNatCoords.setElement(1, 1, aux.getElement(1, 3));
      nodesNatCoords.setElement(1, 2, aux.getElement(1, 6));
      nodesNatCoords.setElement(1, 3, aux.getElement(1, 9));
    } else if (elm.getShape().getOriginalShape().getClass().getSimpleName().equals(T3.class.getSimpleName())) {
      nodesNatCoords = elm.getShape().getNaturalNodalCoords();
    } else if (elm.getShape().getOriginalShape().getClass().getSimpleName().equals(T6.class.getSimpleName())) {
      IMatrix aux = elm.getShape().getNaturalNodalCoords();
      nodesNatCoords = new IMatrix(2, 3);

      nodesNatCoords.setElement(0, 0, aux.getElement(0, 0));
      nodesNatCoords.setElement(0, 1, aux.getElement(0, 2));
      nodesNatCoords.setElement(0, 2, aux.getElement(0, 4));
      nodesNatCoords.setElement(1, 0, aux.getElement(1, 0));
      nodesNatCoords.setElement(1, 1, aux.getElement(1, 2));
      nodesNatCoords.setElement(1, 2, aux.getElement(1, 4));
    } else if (elm.getShape().getOriginalShape().getClass().getSimpleName().equals(T10.class.getSimpleName())) {
      IMatrix aux = elm.getShape().getNaturalNodalCoords();
      nodesNatCoords = new IMatrix(2, 3);

      nodesNatCoords.setElement(0, 0, aux.getElement(0, 0));
      nodesNatCoords.setElement(0, 1, aux.getElement(0, 3));
      nodesNatCoords.setElement(0, 2, aux.getElement(0, 6));
      nodesNatCoords.setElement(1, 0, aux.getElement(1, 0));
      nodesNatCoords.setElement(1, 1, aux.getElement(1, 3));
      nodesNatCoords.setElement(1, 2, aux.getElement(1, 6));
    }

    Degeneration aux = null;

    for (int i = 0; i < elm.getParametricElm().getCornerVertices().size(); i++) {
      IPoint3d nodePointNatCoords = new IPoint3d(nodesNatCoords.getElement(0, i), nodesNatCoords.getElement(1, i), 0);
      double smallestDistance = 0.0;

      ListIterator<Degeneration> dgnsList = elm.getDegenerations().listIterator();
      while (dgnsList.hasNext()) {
        Degeneration dgn = dgnsList.next();
        double[] dgnNatCoords = dgn.getRepresentation().getNaturalcoords().toDouble();
        IPoint3d dgnCartesianCoords = new IPoint3d(dgnNatCoords);

        double distance = nodePointNatCoords.distance(dgnCartesianCoords);
        if (smallestDistance == 0) {
          smallestDistance = distance;
        }
        if (distance <= smallestDistance) {
          smallestDistance = distance;
          aux = dgn;
        }
      }
      selectedDgns.add(aux);
    }
    return selectedDgns;
  }
}
