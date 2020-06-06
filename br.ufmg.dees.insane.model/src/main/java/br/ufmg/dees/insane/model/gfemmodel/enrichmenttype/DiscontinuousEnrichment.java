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
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LEFMcrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing an enrichment function of the discontinuity type.
 * 
 * @author Leandro Lopes, Roque Pitangueira, Mohammad Malekan
 * @since May 2015, last modified January 2017
 */
public class DiscontinuousEnrichment extends EnrichmentType {
  
  /** The label of this Enrichment. */
  private String label;
  
  /** The discontinuity represented by this discontinuous enrichment. */
  private LEFMcrackGrowthByGfem discontinuityLEFM;
  private NewLefmCrackGrowthByGfem newDiscontinuityLEFM;
  private LefmCrackGrowthByGfem discontinuityCrack;
  private DiscontinuityByGfem discontinuity;
  private String discontinuityType;
  private Model model;
  private ArrayList<IPoint3d> listOfFirstPoints = new ArrayList<IPoint3d>();
  private ArrayList<IPoint3d> listOfLastPoints = new ArrayList<IPoint3d>();

  /**
   * String that identifies the discontinuity that belongs to
   * DiscontinuousEnrichment
   */
  private String discontinuityLabel;

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    if (this.discontinuityType.equals(DiscontinuityByGfem.class.getSimpleName())) {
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
      
      if (discontinuity.isCrackOnEdgeAndElementsOnRight()) {
        if (abxac < 0) { // On the right of the vector ab.
          multipliers.add(1.0);
        } else { // On the left or on the vector ab.
          multipliers.add(0.0);
        }
      } else {
        if (abxac <= 0) { // On the right of the vector ab.
          multipliers.add(1.0);
        } else { // On the left or on the vector ab.
          multipliers.add(0.0);
        }
      }
    } else if (this.discontinuityType.equals(LefmCrackGrowthByGfem.class.getSimpleName())) {
      IPoint3d firstPoint = null;
      IPoint3d secondPoint = null;
      IPoint3d analysisPoint = null;
      // To have Discontinuity label only, without additional expression due to
      // discontinuity type defined in LefmCrackGrowthByGfem class
      String elemLabel = label.substring(0, label.length() - 8);
      if (this.discontinuityLEFM.getElemDiscontinuity().contains(element)) {
        if (element.getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT) != null) {
          firstPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
        } else if (element.getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL) != null) {
          firstPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL);
        }
          
        //if there is ELM_SECOND_POINT, get and use this point. If not, use an extension of the ELM_SECOND_POINT_INTERNAL that connects
        //to one of the element edges as the second point.
        if (element.getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT) != null) {
          secondPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
        } else if (element.getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL) != null) {
          secondPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL);
        }
        
        analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      }
      if (this.discontinuityCrack.getElemDiscontinuity().contains(element)) {
        if (element.getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT) != null) {
          firstPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT);
        } else if (element.getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL) != null) {
          firstPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL);
        }

        // if there is ELM_SECOND_POINT, get and use this point. If not, use an
        // extension of the ELM_SECOND_POINT_INTERNAL that connects
        // to one of the element edges as the second point.
        if (element.getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT) != null) {
          secondPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT);
        } else if (element
            .getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL) != null) {
          secondPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL);
        }

        analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      } else {
        for (int i = 0; i < this.discontinuityLEFM.getElemDiscontinuity().size(); i++) {
          if (this.discontinuityLEFM.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
            if (this.discontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT) != null) {
              firstPoint = (IPoint3d) this.discontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
            } else if (this.discontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL) != null) {
              firstPoint = (IPoint3d) this.discontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL);
            }
              
            if (this.discontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT) != null) {
              secondPoint = (IPoint3d) this.discontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
            } else if (this.discontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL) != null) {
              secondPoint = (IPoint3d) this.discontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL);
            }
          }
        }
        for (int i = 0; i < this.discontinuityCrack.getElemDiscontinuity().size(); i++) {
          if (this.discontinuityCrack.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
            if (this.discontinuityCrack.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT) != null) {
              firstPoint = (IPoint3d) this.discontinuityCrack.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT);
            } else if (this.discontinuityCrack.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL) != null) {
              firstPoint = (IPoint3d) this.discontinuityCrack.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL);
            }

            if (this.discontinuityCrack.getElemDiscontinuity().get(i)
                .getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT) != null) {
              secondPoint = (IPoint3d) this.discontinuityCrack.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT);
            } else if (this.discontinuityCrack.getElemDiscontinuity().get(i)
                .getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL) != null) {
              secondPoint = (IPoint3d) this.discontinuityCrack.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL);
            }
            break;
          }
        }
        analysisPoint = currentNode.getPoint();
      }
      
      IPoint3d ab = new IPoint3d(secondPoint.getX() - firstPoint.getX(), secondPoint.getY() - firstPoint.getY(), secondPoint.getZ() - firstPoint.getZ());
      IPoint3d ac = new IPoint3d(analysisPoint.getX() - firstPoint.getX(), analysisPoint.getY() - firstPoint.getY(), analysisPoint.getZ() - firstPoint.getZ());
      
      double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();
      
      if (abxac < 0) { // On the right of the vector ab.
        multipliers.add(1.0);
      } else {     // On the left or on the vector ab.
        multipliers.add(0.0);
      }
    }
    
    //GMF
    
    else if (this.discontinuityType.equals(NewLefmCrackGrowthByGfem.class.getSimpleName())) {
      if (((GFemElement) element).isEnrichedAsGlobalLocal()) {
  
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
            } else { // On the left or on the vector ab.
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
              } else { // On the left or on the vector ab.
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
              } else { // On the left or on the vector ab.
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
          } else { // On the left or on the vector ab.
            multipliers.add(0.0);
          }
  
        }
      } else {
        IPoint3d firstPoint = null;
        IPoint3d secondPoint = null;
        IPoint3d analysisPoint = null;
        //To have Discontinuity label only, without additional expression due to discontinuity type defined in NewLefmCrackGrowthByGfem class
        String elemLabel = label.substring(0, label.length() - 8);
        if (this.newDiscontinuityLEFM.getElemDiscontinuity().contains(element)) {
          if (element.getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT) != null) {
            firstPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
          } else if (element.getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL) != null) {
            firstPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL);
          }
            
          //if there is ELM_SECOND_POINT, get and use this point. If not, use an extension of the ELM_SECOND_POINT_INTERNAL that connects
          //to one of the element edges as the second point.
          if (element.getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT) != null) {
            secondPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
          } else if (element.getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL) != null) {
            secondPoint = (IPoint3d) element.getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL);
          }
          
          analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());  
        } else {
          for (int i = 0; i < this.newDiscontinuityLEFM.getElemDiscontinuity().size(); i++) {
            if (this.newDiscontinuityLEFM.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
              if (this.newDiscontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT) != null) {
                firstPoint = (IPoint3d) this.newDiscontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
              } else if (this.newDiscontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL) != null) {
                firstPoint = (IPoint3d) this.newDiscontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL);
              }
                
              if (this.newDiscontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT) != null) {
                secondPoint = (IPoint3d) this.newDiscontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
              } else if (this.newDiscontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL) != null) {
                secondPoint = (IPoint3d) this.newDiscontinuityLEFM.getElemDiscontinuity().get(i).getElementValues(elemLabel + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL);
              }
              break;
            }
          }
          analysisPoint = currentNode.getPoint();
        }
        
        IPoint3d ab = new IPoint3d(secondPoint.getX() - firstPoint.getX(), secondPoint.getY() - firstPoint.getY(), secondPoint.getZ() - firstPoint.getZ());
        IPoint3d ac = new IPoint3d(analysisPoint.getX() - firstPoint.getX(), analysisPoint.getY() - firstPoint.getY(), analysisPoint.getZ() - firstPoint.getZ());
        
        double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();
        
        if (abxac < 0) { // On the right of the vector ab.
          multipliers.add(1.0);
        } else {     // On the left or on the vector ab.
          multipliers.add(0.0);
        }
      }
    }
    
    //end GMF
    
    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }

    return generalMul;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    ArrayList<Double> xDerivedMult = new ArrayList<Double>();
    
    xDerivedMult.add(0.0);

    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalXDerivedMult.add(xDerivedMult);
    }

    return generalXDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    ArrayList<Double> yDerivedMult = new ArrayList<Double>();
    
    yDerivedMult.add(0.0);
    
    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalYDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalYDerivedMult.add(yDerivedMult);
    }

    return generalYDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    ArrayList<Double> zDerivedMult = new ArrayList<Double>();
    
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
  public String getLabel() {
    return this.label;
  }
  
  /**
   * @param discontinuity the discontinuity to set
   */
  public void setDiscontinuity(LEFMcrackGrowthByGfem discontinuity) {
    this.discontinuityLEFM = discontinuity;
    this.discontinuityType = "LEFMcrackGrowthByGfem";
    
  }
  
  /**
   * @param discontinuity the discontinuity to set
   */
  public void setDiscontinuity(NewLefmCrackGrowthByGfem discontinuity) {
    this.newDiscontinuityLEFM = discontinuity;
    this.discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
    
  }
  
  /**
   * 
   * @return discontinuityLabel
   */

  public String getDiscontinuityLabel() {
    return discontinuityLabel;
  }

  /**
   * @param discontinuityLabel
   *          Label of discontinuity used
   */

  public void setDiscontinuityLabel(String discontinuityLabel) {
    this.discontinuityLabel = discontinuityLabel;
  }

  /**
   * @param discontinuity
   *          the discontinuity to set
   */
  public void setDiscontinuity(LefmCrackGrowthByGfem discontinuity) {
    this.discontinuityCrack = discontinuity;
    this.discontinuityType = "LefmCrackGrowthByGfem";

  }

  /**
   * @param discontinuity
   *          the discontinuity to set
   */
  public void setDiscontinuity(DiscontinuityByGfem discontinuity) {
    this.discontinuity = discontinuity;
    this.discontinuityType = "DiscontinuityByGfem";
  }

  @Override
  public int getAddedDofs() {
    return 2;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    ArrayList<Double> enrichmentJump = new ArrayList<Double>();
    enrichmentJump.add(1.0);
    enrichmentJump.add(1.0);
    enrichmentJump.trimToSize();
    return enrichmentJump;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    return true;
  }
  
  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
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
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode, Element element,
      ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element,
      ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element,
      ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element,
      ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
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
    // TODO Auto-generated method stub
    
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

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

}