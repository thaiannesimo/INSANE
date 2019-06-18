package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

/**
 * A class representing an enrichment function of the discontinuity type.
 * 
 * @author Thaianne Oliveira, Felício Barros
 * @since August 2017
 * @see GUPTA; V.; DUARTE, C. A.; BABUSKA, I.; BANERJEE, U. A stable and
 *      optimally convergent generalized FEM (SGFEM) for linear elastic fracture
 *      mechanics. Computer Methods in Applied Mechanics and Engineering 266, p.
 *      23-39, 2013.
 */
public class LinearDiscontinuousEnrichment extends EnrichmentType {

  /** The label of this Enrichment. */
  private String label;

  /** The discontinuity represented by this discontinuous enrichment. */
  private DiscontinuityByGfem discontinuity;

  /** The discontinuity represented by this discontinuous enrichment. */
  private NewLefmCrackGrowthByGfem newDiscontinuityLEFM;

  /**
   * The type of this discontinuity (DiscontinuityByGfem or
   * NewLefmCrackGrowthByGfem
   */
  private String discontinuityType;

  /** Necessary for NewLefmCrackGrowthByGfem */
  private Model model;
  private ArrayList<IPoint3d> listOfFirstPoints = new ArrayList<IPoint3d>();
  private ArrayList<IPoint3d> listOfLastPoints = new ArrayList<IPoint3d>();

  /**
   * Original FEM Shape used to built the interpolant in SGFEM
   */
  private Shape originalShape;

  /**
   * String that identifies the discontinuity that belongs to
   * StableDiscontinuousEnrichment
   */
  private String discontinuityLabel;

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
    ArrayList<Double> multipliers = new ArrayList<Double>();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    double xI = currentNode.getX();
    double yI = currentNode.getY();
    double x = naturalCoordsInGlobalCoords.getVector()[0];
    double y = naturalCoordsInGlobalCoords.getVector()[1];

    // 1) DiscontinuityByGfem

    if (this.discontinuityType.equals("DiscontinuityByGfem")) {

      IPoint3d firstPoint = null;
      IPoint3d secondPoint = null;
      IPoint3d analysisPoint = null;

      if (this.discontinuity.getElemDiscontinuity().contains(element)) {
        firstPoint = (IPoint3d) element.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
        secondPoint = (IPoint3d) element.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
        analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      } else {
        for (int i = 0; i < this.discontinuity.getElemDiscontinuity().size(); i++) {
          if (this.discontinuity.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
            firstPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i).getElementValues(label.trim() + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
            secondPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i).getElementValues(label.trim() + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
            break;
          }
        }
        analysisPoint = currentNode.getPoint();
      }

      IPoint3d ab = new IPoint3d(secondPoint.getX() - firstPoint.getX(), secondPoint.getY() - firstPoint.getY(), secondPoint.getZ() - firstPoint.getZ());
      IPoint3d ac = new IPoint3d(analysisPoint.getX() - firstPoint.getX(), analysisPoint.getY() - firstPoint.getY(), analysisPoint.getZ() - firstPoint.getZ());

      double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();
      // if (discontinuity.isCrackOnEdgeAndElementsOnRight()) {
      // if (abxac < 0) { // On the right of the vector ab.
      // multipliers.add(1.0);
      // multipliers.add((x - xI) / h);
      // multipliers.add((y - yI) / h);
      // } else { // On the left or on the vector ab.
      // multipliers.add(0.0);
      // multipliers.add(0.0);
      // multipliers.add(0.0);
      // }
      // } else {
      if (abxac <= 0) { // On the right of the vector ab.
        multipliers.add(1.0);
        multipliers.add((x - xI) / h);
        multipliers.add((y - yI) / h);
      } else { // On the left or on the vector ab.
        multipliers.add(0.0);
        multipliers.add(0.0);
        multipliers.add(0.0);
      }
      // }

      // 2) NewLefmCrackGrowthByGfem

    } else if (this.discontinuityType.equals(NewLefmCrackGrowthByGfem.class.getSimpleName())) {
      // Ver se aqui tem alguma diferença para o linear heaviside

      IPoint3d firstPoint = null;
      IPoint3d secondPoint = null;
      IPoint3d analysisPoint = null;
      double[] allAbxAc = new double[2];
      double finalAbxAc = 0.0;

      ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = ((GFemElement) element).getListOfCracks();

      if (!listOfCracks.isEmpty()) {

        analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());

        // Only one crack
        if (listOfCracks.size() == 1) {

          NewLefmCrackGrowthByGfem crack = listOfCracks.get(0);
          String crackLabel = crack.getLabel();

          firstPoint = (IPoint3d) element.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);

          secondPoint = (IPoint3d) element.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

          IPoint3d realFirstPoint = new IPoint3d();
          IPoint3d realSecondPoint = new IPoint3d();

          // Crack segment from left to right
          if (firstPoint.getX() < secondPoint.getX()) {
            realFirstPoint = firstPoint;
            listOfFirstPoints.add(realFirstPoint);

            realSecondPoint = secondPoint;
            listOfLastPoints.add(realSecondPoint);

          } else {
            realFirstPoint = secondPoint;
            listOfFirstPoints.add(realFirstPoint);

            realSecondPoint = firstPoint;
            listOfLastPoints.add(realSecondPoint);
          }

          IPoint3d ab = new IPoint3d(realSecondPoint.getX() - realFirstPoint.getX(), realSecondPoint.getY() - realFirstPoint.getY(), realSecondPoint.getZ() - realFirstPoint.getZ());

          IPoint3d ac = new IPoint3d(analysisPoint.getX() - realFirstPoint.getX(), analysisPoint.getY() - realFirstPoint.getY(), analysisPoint.getZ() - realFirstPoint.getZ());

          double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

          if (abxac < 0) { // On the right of the vector ab.
            multipliers.add(1.0);
            multipliers.add((x - xI) / h);
            multipliers.add((y - yI) / h);
          } else { // On the left or on the vector ab.
            multipliers.add(0.0);
            multipliers.add(0.0);
            multipliers.add(0.0);
          }

        }

        // Two cracks across the element

        else if (listOfCracks.size() == 2) {
          for (int i = 0; i < listOfCracks.size(); i++) {

            NewLefmCrackGrowthByGfem crack = listOfCracks.get(i);

            String crackLabel = crack.getLabel();

            firstPoint = (IPoint3d) element.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
            secondPoint = (IPoint3d) element.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

            IPoint3d realFirstPoint = new IPoint3d();
            IPoint3d realSecondPoint = new IPoint3d();

            // Crack segment from left to right
            if (firstPoint.getX() < secondPoint.getX()) {
              realFirstPoint = firstPoint;
              listOfFirstPoints.add(realFirstPoint);

              realSecondPoint = secondPoint;
              listOfLastPoints.add(realSecondPoint);

            } else {
              realFirstPoint = secondPoint;
              listOfFirstPoints.add(realFirstPoint);

              realSecondPoint = firstPoint;
              listOfLastPoints.add(realSecondPoint);
            }

            IPoint3d ab = new IPoint3d(realSecondPoint.getX() - realFirstPoint.getX(), realSecondPoint.getY() - realFirstPoint.getY(), realSecondPoint.getZ() - realFirstPoint.getZ());

            IPoint3d ac = new IPoint3d(analysisPoint.getX() - realFirstPoint.getX(), analysisPoint.getY() - realFirstPoint.getY(), analysisPoint.getZ() - realFirstPoint.getZ());

            double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

            allAbxAc[i] = abxac;

          }

          if ((allAbxAc[0] > 0 && allAbxAc[1] > 0) || (allAbxAc[0] < 0 && allAbxAc[1] < 0)) {
            if (allAbxAc[0] < 0) { // On the right of the vector ab.
              multipliers.add(1.0);
              multipliers.add((x - xI) / h);
              multipliers.add((y - yI) / h);
            } else { // On the left or on the vector ab.
              multipliers.add(0.0);
              multipliers.add(0.0);
              multipliers.add(0.0);
            }
          }

          // Different signals:
          else {

            // Projection of the integration point on the first crack segment:

            IPoint3d projectionOnFirstCrackSegment = ComputationalGeometry.getProjectionPoint(listOfFirstPoints.get(0), listOfLastPoints.get(0), analysisPoint);

            if (ComputationalGeometry.isPointOnStraightLine(projectionOnFirstCrackSegment, listOfFirstPoints.get(0), listOfLastPoints.get(0))) {
              finalAbxAc = allAbxAc[0]; // From first crack
            } else {
              finalAbxAc = allAbxAc[1];
            }

            if (finalAbxAc < 0) { // On the right of the vector ab.
              multipliers.add(1.0);
              multipliers.add((x - xI) / h);
              multipliers.add((y - yI) / h);
            } else { // On the left or on the vector ab.
              multipliers.add(0.0);
              multipliers.add(0.0);
              multipliers.add(0.0);
            }

          }
        }
      } else if (listOfCracks.isEmpty()) {

        // Element is not crossed by the crack (but has a node enriched with
        // Heaviside)

        analysisPoint = currentNode.getPoint();

        Element crackElement = new GFemElement();
        NewLefmCrackGrowthByGfem auxCrack = new NewLefmCrackGrowthByGfem();

        ArrayList<NewLefmCrackGrowthByGfem> listOfCracks2 = ((GFemModel) this.model).getDiscontinuitiesNewLefmCrack();
        for (NewLefmCrackGrowthByGfem crack : listOfCracks2) {
          ArrayList<Node> enrichedNodesByHeaviside = crack.getEnrichedNodesByHeaviside();

          for (Node auxNode : enrichedNodesByHeaviside) {
            if (auxNode.getPoint().isTheSame(currentNode.getNode().getPoint())) {
              auxCrack = crack;
              break;

            }
          }
        }

        for (Element auxElement : auxCrack.getElemDiscontinuity()) {

          ArrayList<ElementNode> incidenceAuxElement = auxElement.getIncidence();
          for (ElementNode a : incidenceAuxElement) {
            Node auxNode = a.getNode();
            if (auxNode.getPoint().isTheSame(currentNode.getPoint())) {
              crackElement = auxElement;
              break;

            }

          }

        }
        String crackLabel = auxCrack.getLabel();

        firstPoint = (IPoint3d) crackElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);

        secondPoint = (IPoint3d) crackElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

        IPoint3d realFirstPoint = new IPoint3d();
        IPoint3d realSecondPoint = new IPoint3d();

        // Crack segment from left to right
        if (firstPoint.getX() < secondPoint.getX()) {
          realFirstPoint = firstPoint;
          listOfFirstPoints.add(realFirstPoint);

          realSecondPoint = secondPoint;
          listOfLastPoints.add(realSecondPoint);

        } else {
          realFirstPoint = secondPoint;
          listOfFirstPoints.add(realFirstPoint);

          realSecondPoint = firstPoint;
          listOfLastPoints.add(realSecondPoint);
        }

        IPoint3d ab = new IPoint3d(realSecondPoint.getX() - realFirstPoint.getX(), realSecondPoint.getY() - realFirstPoint.getY(), realSecondPoint.getZ() - realFirstPoint.getZ());

        IPoint3d ac = new IPoint3d(analysisPoint.getX() - realFirstPoint.getX(), analysisPoint.getY() - realFirstPoint.getY(), analysisPoint.getZ() - realFirstPoint.getZ());

        double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

        if (abxac < 0) { // On the right of the vector ab.
          multipliers.add(1.0);
          multipliers.add((x - xI) / h);
          multipliers.add((y - yI) / h);
        } else { // On the left or on the vector ab.
          multipliers.add(0.0);
          multipliers.add(0.0);
          multipliers.add(0.0);
        }

      }

      // }

    }
    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }

    return generalMul;

  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    double xI = currentNode.getX();
    double yI = currentNode.getY();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    IPoint3d firstPoint = null;
    IPoint3d secondPoint = null;
    IPoint3d analysisPoint = null;
    if (this.discontinuityType.equals("DiscontinuityByGfem")) {
      if (this.discontinuity.getElemDiscontinuity().contains(localElement)) {
        firstPoint = (IPoint3d) localElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
        secondPoint = (IPoint3d) localElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
        analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      } else {
        for (int i = 0; i < this.discontinuity.getElemDiscontinuity().size(); i++) {
          if (this.discontinuity.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
            firstPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i).getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
            secondPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i).getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
            break;
          }
        }
        analysisPoint = currentNode.getPoint();
      }

      IPoint3d ab = new IPoint3d(secondPoint.getX() - firstPoint.getX(), secondPoint.getY() - firstPoint.getY(), secondPoint.getZ() - firstPoint.getZ());
      IPoint3d ac = new IPoint3d(analysisPoint.getX() - firstPoint.getX(), analysisPoint.getY() - firstPoint.getY(), analysisPoint.getZ() - firstPoint.getZ());

      double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();
      // if (discontinuity.isCrackOnEdgeAndElementsOnRight()) {
      // if (abxac < 0) { // On the right of the vector ab.
      // xDerivedMult.add(0.0);
      // xDerivedMult.add(1 / h);
      // xDerivedMult.add(0.0);
      // } else { // On the left or on the vector ab.
      // xDerivedMult.add(0.0);
      // xDerivedMult.add(0.0);
      // xDerivedMult.add(0.0);
      // }
      // } else {
      if (abxac <= 0) { // On the right of the vector ab.
        xDerivedMult.add(0.0);
        xDerivedMult.add(1 / h);
        xDerivedMult.add(0.0);
      } else { // On the left or on the vector ab.
        xDerivedMult.add(0.0);
        xDerivedMult.add(0.0);
        xDerivedMult.add(0.0);
      }
      // }
    }

    else {
      if (this.discontinuityType.equals(NewLefmCrackGrowthByGfem.class.getSimpleName())) {

        // Ver se aqui tem alguma diferença para o linear heaviside

        double[] allAbxAc = new double[2];
        double finalAbxAc = 0.0;

        ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = ((GFemElement) localElement).getListOfCracks();

        if (!listOfCracks.isEmpty()) {

          analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());

          // Only one crack
          if (listOfCracks.size() == 1) {

            NewLefmCrackGrowthByGfem crack = listOfCracks.get(0);
            String crackLabel = crack.getLabel();

            firstPoint = (IPoint3d) localElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);

            secondPoint = (IPoint3d) localElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

            IPoint3d realFirstPoint = new IPoint3d();
            IPoint3d realSecondPoint = new IPoint3d();

            // Crack segment from left to right
            if (firstPoint.getX() < secondPoint.getX()) {
              realFirstPoint = firstPoint;
              listOfFirstPoints.add(realFirstPoint);

              realSecondPoint = secondPoint;
              listOfLastPoints.add(realSecondPoint);

            } else {
              realFirstPoint = secondPoint;
              listOfFirstPoints.add(realFirstPoint);

              realSecondPoint = firstPoint;
              listOfLastPoints.add(realSecondPoint);
            }

            IPoint3d ab = new IPoint3d(realSecondPoint.getX() - realFirstPoint.getX(), realSecondPoint.getY() - realFirstPoint.getY(), realSecondPoint.getZ() - realFirstPoint.getZ());

            IPoint3d ac = new IPoint3d(analysisPoint.getX() - realFirstPoint.getX(), analysisPoint.getY() - realFirstPoint.getY(), analysisPoint.getZ() - realFirstPoint.getZ());

            double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

            if (abxac < 0) { // On the right of the vector ab.
              xDerivedMult.add(0.0);
              xDerivedMult.add(1 / h);
              xDerivedMult.add(0.0);
            } else { // On the left or on the vector ab.
              xDerivedMult.add(0.0);
              xDerivedMult.add(0.0);
              xDerivedMult.add(0.0);
            }

          }

          // Two cracks across the element

          else if (listOfCracks.size() == 2) {
            for (int i = 0; i < listOfCracks.size(); i++) {

              NewLefmCrackGrowthByGfem crack = listOfCracks.get(i);

              String crackLabel = crack.getLabel();

              firstPoint = (IPoint3d) localElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
              secondPoint = (IPoint3d) localElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

              IPoint3d realFirstPoint = new IPoint3d();
              IPoint3d realSecondPoint = new IPoint3d();

              // Crack segment from left to right
              if (firstPoint.getX() < secondPoint.getX()) {
                realFirstPoint = firstPoint;
                listOfFirstPoints.add(realFirstPoint);

                realSecondPoint = secondPoint;
                listOfLastPoints.add(realSecondPoint);

              } else {
                realFirstPoint = secondPoint;
                listOfFirstPoints.add(realFirstPoint);

                realSecondPoint = firstPoint;
                listOfLastPoints.add(realSecondPoint);
              }

              IPoint3d ab = new IPoint3d(realSecondPoint.getX() - realFirstPoint.getX(), realSecondPoint.getY() - realFirstPoint.getY(), realSecondPoint.getZ() - realFirstPoint.getZ());

              IPoint3d ac = new IPoint3d(analysisPoint.getX() - realFirstPoint.getX(), analysisPoint.getY() - realFirstPoint.getY(), analysisPoint.getZ() - realFirstPoint.getZ());

              double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

              allAbxAc[i] = abxac;

            }

            if ((allAbxAc[0] > 0 && allAbxAc[1] > 0) || (allAbxAc[0] < 0 && allAbxAc[1] < 0)) {
              if (allAbxAc[0] < 0) { // On the right of the vector ab.
                xDerivedMult.add(0.0);
                xDerivedMult.add(1 / h);
                xDerivedMult.add(0.0);
              } else { // On the left or on the vector ab.
                xDerivedMult.add(0.0);
                xDerivedMult.add(0.0);
                xDerivedMult.add(0.0);
              }
            }

            // Different signals:
            else {

              // Projection of the integration point on the first crack segment:

              IPoint3d projectionOnFirstCrackSegment = ComputationalGeometry.getProjectionPoint(listOfFirstPoints.get(0), listOfLastPoints.get(0), analysisPoint);

              if (ComputationalGeometry.isPointOnStraightLine(projectionOnFirstCrackSegment, listOfFirstPoints.get(0), listOfLastPoints.get(0))) {
                finalAbxAc = allAbxAc[0]; // From first crack
              } else {
                finalAbxAc = allAbxAc[1];
              }

              if (finalAbxAc < 0) { // On the right of the vector ab.
                xDerivedMult.add(0.0);
                xDerivedMult.add(1 / h);
                xDerivedMult.add(0.0);
              } else { // On the left or on the vector ab.
                xDerivedMult.add(0.0);
                xDerivedMult.add(0.0);
                xDerivedMult.add(0.0);
              }

            }
          }
        } else if (listOfCracks.isEmpty()) {

          // Element is not crossed by the crack (but has a node enriched with
          // Heaviside)

          analysisPoint = currentNode.getPoint();

          Element crackElement = new GFemElement();
          NewLefmCrackGrowthByGfem auxCrack = new NewLefmCrackGrowthByGfem();

          ArrayList<NewLefmCrackGrowthByGfem> listOfCracks2 = ((GFemModel) this.model).getDiscontinuitiesNewLefmCrack();
          for (NewLefmCrackGrowthByGfem crack : listOfCracks2) {
            ArrayList<Node> enrichedNodesByHeaviside = crack.getEnrichedNodesByHeaviside();

            for (Node auxNode : enrichedNodesByHeaviside) {
              if (auxNode.getPoint().isTheSame(currentNode.getNode().getPoint())) {
                auxCrack = crack;
                break;

              }
            }
          }

          for (Element auxElement : auxCrack.getElemDiscontinuity()) {

            ArrayList<ElementNode> incidenceAuxElement = auxElement.getIncidence();
            for (ElementNode a : incidenceAuxElement) {
              Node auxNode = a.getNode();
              if (auxNode.getPoint().isTheSame(currentNode.getPoint())) {
                crackElement = auxElement;
                break;

              }

            }

          }
          String crackLabel = auxCrack.getLabel();

          firstPoint = (IPoint3d) crackElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);

          secondPoint = (IPoint3d) crackElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

          IPoint3d realFirstPoint = new IPoint3d();
          IPoint3d realSecondPoint = new IPoint3d();

          // Crack segment from left to right
          if (firstPoint.getX() < secondPoint.getX()) {
            realFirstPoint = firstPoint;
            listOfFirstPoints.add(realFirstPoint);

            realSecondPoint = secondPoint;
            listOfLastPoints.add(realSecondPoint);

          } else {
            realFirstPoint = secondPoint;
            listOfFirstPoints.add(realFirstPoint);

            realSecondPoint = firstPoint;
            listOfLastPoints.add(realSecondPoint);
          }

          IPoint3d ab = new IPoint3d(realSecondPoint.getX() - realFirstPoint.getX(), realSecondPoint.getY() - realFirstPoint.getY(), realSecondPoint.getZ() - realFirstPoint.getZ());

          IPoint3d ac = new IPoint3d(analysisPoint.getX() - realFirstPoint.getX(), analysisPoint.getY() - realFirstPoint.getY(), analysisPoint.getZ() - realFirstPoint.getZ());

          double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

          if (abxac < 0) { // On the right of the vector ab.
            xDerivedMult.add(0.0);
            xDerivedMult.add(1 / h);
            xDerivedMult.add(0.0);
          } else { // On the left or on the vector ab.
            xDerivedMult.add(0.0);
            xDerivedMult.add(0.0);
            xDerivedMult.add(0.0);
          }

        }

        // }

      }
    }
    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalXDerivedMult.add(xDerivedMult);
    }

    return generalXDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

    double xI = currentNode.getX();
    double yI = currentNode.getY();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    IPoint3d firstPoint = null;
    IPoint3d secondPoint = null;
    IPoint3d analysisPoint = null;

    // 1) DiscontinuityByGfem

    if (this.discontinuityType.equals("DiscontinuityByGfem")) {
      if (this.discontinuity.getElemDiscontinuity().contains(localElement)) {
        firstPoint = (IPoint3d) localElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
        secondPoint = (IPoint3d) localElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
        analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      } else {
        for (int i = 0; i < this.discontinuity.getElemDiscontinuity().size(); i++) {
          if (this.discontinuity.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
            firstPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i).getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
            secondPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i).getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
            break;
          }
        }
        analysisPoint = currentNode.getPoint();
      }

      IPoint3d ab = new IPoint3d(secondPoint.getX() - firstPoint.getX(), secondPoint.getY() - firstPoint.getY(), secondPoint.getZ() - firstPoint.getZ());
      IPoint3d ac = new IPoint3d(analysisPoint.getX() - firstPoint.getX(), analysisPoint.getY() - firstPoint.getY(), analysisPoint.getZ() - firstPoint.getZ());

      double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();
      // if (discontinuity.isCrackOnEdgeAndElementsOnRight()) {
      // if (abxac < 0) { // On the right of the vector ab.
      // yDerivedMult.add(0.0);
      // yDerivedMult.add(0.0);
      // yDerivedMult.add(1 / h);
      // } else { // On the left or on the vector ab.
      // yDerivedMult.add(0.0);
      // yDerivedMult.add(0.0);
      // yDerivedMult.add(0.0);
      // }
      // } else {
      if (abxac <= 0) { // On the right of the vector ab.
        yDerivedMult.add(0.0);
        yDerivedMult.add(0.0);
        yDerivedMult.add(1 / h);
      } else { // On the left or on the vector ab.
        yDerivedMult.add(0.0);
        yDerivedMult.add(0.0);
        yDerivedMult.add(0.0);
      }
      // }
    }

    // 2) NewLefmCrackGrowthByGfem
    else {
      if (this.discontinuityType.equals(NewLefmCrackGrowthByGfem.class.getSimpleName())) {

        // Ver se aqui tem alguma diferença para o linear heaviside

        double[] allAbxAc = new double[2];
        double finalAbxAc = 0.0;

        ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = ((GFemElement) localElement).getListOfCracks();

        if (!listOfCracks.isEmpty()) {

          analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());

          // Only one crack
          if (listOfCracks.size() == 1) {

            NewLefmCrackGrowthByGfem crack = listOfCracks.get(0);
            String crackLabel = crack.getLabel();

            firstPoint = (IPoint3d) localElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);

            secondPoint = (IPoint3d) localElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

            IPoint3d realFirstPoint = new IPoint3d();
            IPoint3d realSecondPoint = new IPoint3d();

            // Crack segment from left to right
            if (firstPoint.getX() < secondPoint.getX()) {
              realFirstPoint = firstPoint;
              listOfFirstPoints.add(realFirstPoint);

              realSecondPoint = secondPoint;
              listOfLastPoints.add(realSecondPoint);

            } else {
              realFirstPoint = secondPoint;
              listOfFirstPoints.add(realFirstPoint);

              realSecondPoint = firstPoint;
              listOfLastPoints.add(realSecondPoint);
            }

            IPoint3d ab = new IPoint3d(realSecondPoint.getX() - realFirstPoint.getX(), realSecondPoint.getY() - realFirstPoint.getY(), realSecondPoint.getZ() - realFirstPoint.getZ());

            IPoint3d ac = new IPoint3d(analysisPoint.getX() - realFirstPoint.getX(), analysisPoint.getY() - realFirstPoint.getY(), analysisPoint.getZ() - realFirstPoint.getZ());

            double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

            if (abxac < 0) { // On the right of the vector ab.
              yDerivedMult.add(0.0);
              yDerivedMult.add(0.0);
              yDerivedMult.add(1 / h);
            } else { // On the left or on the vector ab.
              yDerivedMult.add(0.0);
              yDerivedMult.add(0.0);
              yDerivedMult.add(0.0);
            }

          }

          // Two cracks across the element

          else if (listOfCracks.size() == 2) {
            for (int i = 0; i < listOfCracks.size(); i++) {

              NewLefmCrackGrowthByGfem crack = listOfCracks.get(i);

              String crackLabel = crack.getLabel();

              firstPoint = (IPoint3d) localElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
              secondPoint = (IPoint3d) localElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

              IPoint3d realFirstPoint = new IPoint3d();
              IPoint3d realSecondPoint = new IPoint3d();

              // Crack segment from left to right
              if (firstPoint.getX() < secondPoint.getX()) {
                realFirstPoint = firstPoint;
                listOfFirstPoints.add(realFirstPoint);

                realSecondPoint = secondPoint;
                listOfLastPoints.add(realSecondPoint);

              } else {
                realFirstPoint = secondPoint;
                listOfFirstPoints.add(realFirstPoint);

                realSecondPoint = firstPoint;
                listOfLastPoints.add(realSecondPoint);
              }

              IPoint3d ab = new IPoint3d(realSecondPoint.getX() - realFirstPoint.getX(), realSecondPoint.getY() - realFirstPoint.getY(), realSecondPoint.getZ() - realFirstPoint.getZ());

              IPoint3d ac = new IPoint3d(analysisPoint.getX() - realFirstPoint.getX(), analysisPoint.getY() - realFirstPoint.getY(), analysisPoint.getZ() - realFirstPoint.getZ());

              double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

              allAbxAc[i] = abxac;

            }

            if ((allAbxAc[0] > 0 && allAbxAc[1] > 0) || (allAbxAc[0] < 0 && allAbxAc[1] < 0)) {
              if (allAbxAc[0] < 0) { // On the right of the vector ab.
                yDerivedMult.add(0.0);
                yDerivedMult.add(0.0);
                yDerivedMult.add(1 / h);
              } else { // On the left or on the vector ab.
                yDerivedMult.add(0.0);
                yDerivedMult.add(0.0);
                yDerivedMult.add(0.0);
              }
            }

            // Different signals:
            else {

              // Projection of the integration point on the first crack segment:

              IPoint3d projectionOnFirstCrackSegment = ComputationalGeometry.getProjectionPoint(listOfFirstPoints.get(0), listOfLastPoints.get(0), analysisPoint);

              if (ComputationalGeometry.isPointOnStraightLine(projectionOnFirstCrackSegment, listOfFirstPoints.get(0), listOfLastPoints.get(0))) {
                finalAbxAc = allAbxAc[0]; // From first crack
              } else {
                finalAbxAc = allAbxAc[1];
              }

              if (finalAbxAc < 0) { // On the right of the vector ab.
                yDerivedMult.add(0.0);
                yDerivedMult.add(0.0);
                yDerivedMult.add(1 / h);
              } else { // On the left or on the vector ab.
                yDerivedMult.add(0.0);
                yDerivedMult.add(0.0);
                yDerivedMult.add(0.0);
              }

            }
          }
        } else if (listOfCracks.isEmpty()) {

          // Element is not crossed by the crack (but has a node enriched with
          // Heaviside)

          analysisPoint = currentNode.getPoint();

          Element crackElement = new GFemElement();
          NewLefmCrackGrowthByGfem auxCrack = new NewLefmCrackGrowthByGfem();

          ArrayList<NewLefmCrackGrowthByGfem> listOfCracks2 = ((GFemModel) this.model).getDiscontinuitiesNewLefmCrack();
          for (NewLefmCrackGrowthByGfem crack : listOfCracks2) {
            ArrayList<Node> enrichedNodesByHeaviside = crack.getEnrichedNodesByHeaviside();

            for (Node auxNode : enrichedNodesByHeaviside) {
              if (auxNode.getPoint().isTheSame(currentNode.getNode().getPoint())) {
                auxCrack = crack;
                break;

              }
            }
          }

          for (Element auxElement : auxCrack.getElemDiscontinuity()) {

            ArrayList<ElementNode> incidenceAuxElement = auxElement.getIncidence();
            for (ElementNode a : incidenceAuxElement) {
              Node auxNode = a.getNode();
              if (auxNode.getPoint().isTheSame(currentNode.getPoint())) {
                crackElement = auxElement;
                break;

              }

            }

          }
          String crackLabel = auxCrack.getLabel();

          firstPoint = (IPoint3d) crackElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);

          secondPoint = (IPoint3d) crackElement.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

          IPoint3d realFirstPoint = new IPoint3d();
          IPoint3d realSecondPoint = new IPoint3d();

          // Crack segment from left to right
          if (firstPoint.getX() < secondPoint.getX()) {
            realFirstPoint = firstPoint;
            listOfFirstPoints.add(realFirstPoint);

            realSecondPoint = secondPoint;
            listOfLastPoints.add(realSecondPoint);

          } else {
            realFirstPoint = secondPoint;
            listOfFirstPoints.add(realFirstPoint);

            realSecondPoint = firstPoint;
            listOfLastPoints.add(realSecondPoint);
          }

          IPoint3d ab = new IPoint3d(realSecondPoint.getX() - realFirstPoint.getX(), realSecondPoint.getY() - realFirstPoint.getY(), realSecondPoint.getZ() - realFirstPoint.getZ());

          IPoint3d ac = new IPoint3d(analysisPoint.getX() - realFirstPoint.getX(), analysisPoint.getY() - realFirstPoint.getY(), analysisPoint.getZ() - realFirstPoint.getZ());

          double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

          if (abxac < 0) { // On the right of the vector ab.
            yDerivedMult.add(0.0);
            yDerivedMult.add(0.0);
            yDerivedMult.add(1 / h);
          } else { // On the left or on the vector ab.
            yDerivedMult.add(0.0);
            yDerivedMult.add(0.0);
            yDerivedMult.add(0.0);
          }

        }

        // }

      }
    }
    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalYDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalYDerivedMult.add(yDerivedMult);
    }

    return generalYDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    ArrayList<Double> zDerivedMult = new ArrayList<Double>();

    zDerivedMult.add(0.0);
    zDerivedMult.add(0.0);
    zDerivedMult.add(0.0);

    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalZDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalZDerivedMult.add(zDerivedMult);
    }

    return generalZDerivedMult;
  }

  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public String getLabel() {
    return this.label;
  }

  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode, Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Shape getOriginalShape() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setOriginalShape(Shape originalShape) {
    this.originalShape = originalShape;
  }

  @Override
  public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setEnrichmentParameterX(ArrayList<Integer> parX) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setEnrichmentParameterY(ArrayList<Integer> parY) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setEnrichmentParameterZ(ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

  }

  /**
   * @param discontinuity the discontinuity to set
   */
  public void setDiscontinuity(NewLefmCrackGrowthByGfem discontinuity) {
    this.newDiscontinuityLEFM = discontinuity;
    this.discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();

  }

  /**
   * @param discontinuity the discontinuity to set
   */
  public void setDiscontinuity(DiscontinuityByGfem discontinuity) {
    this.discontinuity = discontinuity;
    this.discontinuityType = "DiscontinuityByGfem";
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * @return discontinuityLabel
   */

  public String getDiscontinuityLabel() {
    return discontinuityLabel;
  }

  /**
   * @param discontinuityLabel Label of discontinuity used
   */

  public void setDiscontinuityLabel(String discontinuityLabel) {
    this.discontinuityLabel = discontinuityLabel;
  }

  public int getAddedDofs() {
    return 6;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  public NewLefmCrackGrowthByGfem getNewDiscontinuityLEFM() {
    return newDiscontinuityLEFM;
  }

  public void setNewDiscontinuityLEFM(NewLefmCrackGrowthByGfem newDiscontinuityLEFM) {
    this.newDiscontinuityLEFM = newDiscontinuityLEFM;
  }

  public String getDiscontinuityType() {
    return discontinuityType;
  }

  public void setDiscontinuityType(String discontinuityType) {
    this.discontinuityType = discontinuityType;
  }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  public ArrayList<IPoint3d> getListOfFirstPoints() {
    return listOfFirstPoints;
  }

  public void setListOfFirstPoints(ArrayList<IPoint3d> listOfFirstPoints) {
    this.listOfFirstPoints = listOfFirstPoints;
  }

  public ArrayList<IPoint3d> getListOfLastPoints() {
    return listOfLastPoints;
  }

  public void setListOfLastPoints(ArrayList<IPoint3d> listOfLastPoints) {
    this.listOfLastPoints = listOfLastPoints;
  }

  public DiscontinuityByGfem getDiscontinuity() {
    return discontinuity;
  }

}
