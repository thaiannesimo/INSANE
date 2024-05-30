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

package br.ufmg.dees.insane.model.datamodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteLineValue;
import br.ufmg.dees.insane.model.discretevalues.DiscretePointValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteValues;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.topology.RandomDistribution;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.map.IHashMap;
import br.ufmg.dees.insane.util.map.IObject;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.values.DomainLineValue;
import br.ufmg.dees.insane.util.values.DomainPointValue;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValuesSet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Map.Entry;

/**
 * A class performing the generation of a PIM discrete model from 
 * a data model.
 * @author Lapo Gori
 * @since july 2017, last modification august 2020 (Samir Silva Saliba)
 *
 */
public class PimModelGenerator extends MeshfreeModelGenerator {

  /**
   * A map representing the association between a constrained vertex and its constrain.
   */
  private IHashMap<String, PointValue> restraintsMap;

  /**
   * Default empty constructor.
   */
  public PimModelGenerator() {
    this.restraintsMap = new IHashMap<>();
  }

  @Override
  protected void generateVertices() throws Exception {

    System.out.println("1 - Generation of the vertices and the background half-edge data structure");
    System.out.println("Vertices distribution strategy: " + this.getDataModel().getNodalDistribution().getClass().getSimpleName());
    long startTime = System.currentTimeMillis();

    //The original half-edge data structure
    HalfEdgeDataStructure originalHeds = this.getDataModel().getPhysicalModel().getDomainTopologies().get("1");

    //Generation of the vertices associated to the restraints
    ListIterator<ValuesSet> restraintsList = this.getDataModel().getPhysicalModel().getRestraints().listIterator();
    if (!(restraintsList == null)) {
      ValuesSet values;
      IPoint3d point;
      PointValue pointValue;
      String label;
      Vertex vertex;
      Curve curve;
      Edge edge;
      IPoint3d[] points;
      while (restraintsList.hasNext()) {
        values = restraintsList.next();

        //Iteration over the point restraints
        ListIterator<DomainPointValue> domainPointValues = values.getPointValues().listIterator();
        while (domainPointValues.hasNext()) {
          DomainPointValue domainPointValue = domainPointValues.next();
          pointValue = domainPointValue.getList().get(0);
          //The coordinates of this point value
          point = pointValue.getCoord();
          //Setting the label of the new vertex associated to this point value
          label = "" + (Integer.parseInt(originalHeds.getVerticesList().getLast().getId()) + 1);
          vertex = new Vertex(label, point);
          //Adding a new vertex to the half-edge data structure
          originalHeds.addVertex(vertex);
          //Setting the restraints map
          this.addRestraint(label, pointValue);
          //        this.restraintsMap.put(label, pointValue);
        }

        //Iteration over the vertex restraints
//        Iterator<Entry<String, DomainPointValue>> vertexRestraintsIt = values.getVertexValues().entrySet().iterator();
        Iterator<IObject<String, DomainPointValue>> vertexRestraintsIt = values.getVertexValues().entrySet().iterator();
        while (vertexRestraintsIt.hasNext()) {
//          Entry<String, DomainPointValue> pair = vertexRestraintsIt.next();
          IObject<String, DomainPointValue> pair = vertexRestraintsIt.next();
          label = pair.getKey();
          pointValue = pair.getValue().getList().get(0);
          this.restraintsMap.put(label, pointValue);
        }

        //Iteration over the line restraints
        //TODO Allow for different restraints at the vertices of a line
        ListIterator<DomainLineValue> domainLineValues = values.getLineValues().listIterator();
        while (domainLineValues.hasNext()) {
          DomainLineValue domainLineValue = domainLineValues.next();
          //Creation of a curve using the point values of this line value
          int numValues = domainLineValue.getList().size();
          switch (numValues) {
          case 2:
            //Creation of a linear curve
            PointValue firstPv = domainLineValue.getList().get(0);
            PointValue secondPv = domainLineValue.getList().get(1);
            curve = new LinearCurve(firstPv.getCoord(), secondPv.getCoord());
            //Check on the values at the end vertices
            DoublePointValues firstDpv = firstPv.getValues();
            BooleanPointValues firstBpv = firstPv.getNatures();
            DoublePointValues secondDpv = secondPv.getValues();
            BooleanPointValues secondBpv = secondPv.getNatures();
            for (int i = 0; i < firstDpv.getSize(); i++) {
              if (firstDpv.getDoublePointValue(i) != secondDpv.getDoublePointValue(i) || firstBpv.getBooleanPointValue(i) != secondBpv.getBooleanPointValue(i)) {
                throw new Exception("Unsupported Different End-Points Values For Domain Line Value");
              }
            }
            //Length of the linear curve
            double length = firstPv.getCoord().distance(secondPv.getCoord());
            //Number of subdivisions of the line
            RandomDistribution verticesDist = (RandomDistribution) this.getDataModel().getNodalDistribution();
            int divisions = (int) Math.ceil(length / verticesDist.getSubdivisionSize());
            //Discretization of the line
            curve.setNParts(divisions);
            ((LinearCurve) curve).discrete();
            points = curve.getDiscrete();
            //Reading the new vertices
            for (int i = 0; i < points.length; i++) {
              pointValue = new PointValue();
              pointValue.setCoord(points[i]);
              pointValue.setValue(firstPv.getValues());
              pointValue.setNature(firstPv.getNatures());
              //Setting the label of the new vertex associated to this point value
              label = "" + (Integer.parseInt(originalHeds.getVerticesList().getLast().getId()) + 1);
              vertex = new Vertex(label, points[i]);
              //Adding a new vertex to the half-edge data structure
              originalHeds.addVertex(vertex);
              //Setting the restraints map
              this.addRestraint(label, pointValue);
              //            this.restraintsMap.put(label, pointValue);
            }
            break;
          default:
            throw new Exception("Unsupported Domain Line Value");
          }

          //Iteration over the edge restraints
//          Iterator<Entry<String, HashMap<String, Object>>> edgeRestIterator = values.getEdgeValues().entrySet().iterator();
          Iterator<IObject<String, IHashMap<String, Object>>> edgeRestIterator = values.getEdgeValues().entrySet().iterator();
          while (edgeRestIterator.hasNext()) {
//            Entry<String, HashMap<String, Object>> pair = edgeRestIterator.next();
            IObject<String, IHashMap<String, Object>> pair = edgeRestIterator.next();
            //The edge label
            label = (String) pair.getValue().get("EdgeLabel");
            //The edge and the curve
            edge = this.getDataModel().getPhysicalModel().getDomainTopologies().get("1").getEdge(label);
            curve = edge.getShapeCurve();

            if (curve instanceof LinearCurve) {
              //Check on the values at the end vertices
              PointValue firstPv = ((DomainLineValue) pair.getValue().get("DomainLineValue")).getList().get(0);
              PointValue secondPv = ((DomainLineValue) pair.getValue().get("DomainLineValue")).getList().get(1);
              DoublePointValues firstDpv = firstPv.getValues();
              BooleanPointValues firstBpv = firstPv.getNatures();
              DoublePointValues secondDpv = secondPv.getValues();
              BooleanPointValues secondBpv = secondPv.getNatures();
              for (int i = 0; i < firstDpv.getSize(); i++) {
                if (firstDpv.getDoublePointValue(i) != secondDpv.getDoublePointValue(i) || firstBpv.getBooleanPointValue(i) != secondBpv.getBooleanPointValue(i)) {
                  throw new Exception("Unsupported Different End-Points Values For Domain Line Value");
                }
              }

              //Read the first and second vertex
              Vertex v1 = edge.getVStart();
              Vertex v2 = edge.getVEnd();

              //The subdivision of the edge
              double length = v1.getCoords().distance(v2.getCoords());
              RandomDistribution verticesDist = (RandomDistribution) this.getDataModel().getNodalDistribution();
              int divisions = (int) Math.ceil(length / verticesDist.getSubdivisionSize());
              //The labels of the new vertices
              String[] newLabels = originalHeds.divideEdge(edge, divisions + 2);
              //TODO 
              //The number 2 added to the number of divisions lead to a more refined 
              //discretization of the edge where the restraint is applied on. Otherwise, 
              //the subsequent phase of randomic vertices placements could add further 
              //vertices on the edge, which would be unrestrained. A better solution 
              //for this issue should be found

              //Setting the point value of the first vertex
              this.addRestraint(v1.getId(), firstPv);
              //Setting the point value of the second vertex
              this.addRestraint(v2.getId(), secondPv);

              //Setting the point values of the new vertices
              Vertex aux;
              for (int i = 0; i < newLabels.length; i++) {
                aux = originalHeds.getVertex(newLabels[i]);
                pointValue = new PointValue();
                pointValue.setCoord(aux.getCoords());
                pointValue.setValue(firstPv.getValues());
                pointValue.setNature(firstPv.getNatures());
                //Setting the restraints map
                this.addRestraint(newLabels[i], pointValue);
              }

            } else {
              throw new Exception("Unsupported Edge Value");
            }
          }
        }
        //End of generation of new vertices associated to the restraints
      }
    }
    //The new half-edge data structure of the domain
    HalfEdgeDataStructure newHeds = this.getDataModel().getNodalDistribution().generateVertices(originalHeds);
    IHashMap<String, HalfEdgeDataStructure> domainTopologies = new IHashMap<String, HalfEdgeDataStructure>();
    domainTopologies.put("1", newHeds);
    
    //Adding the new domain topology to the model
    this.getDiscreteModel().setDomainTopologies(domainTopologies);

    long endTime = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Time: " + (endTime - startTime) + " ms"); 
    System.out.println("----------------------------------------------------");
  }

  @Override
  protected void generateNodes() {

    HalfEdgeDataStructure heds = this.getDiscreteModel().getDomainTopologies().get("1");

    System.out.println("2 - Generation of the nodes list");
    long startTime = System.currentTimeMillis();

    //The list of vertices of the data structure
    ListIterator<Vertex> vertices = heds.getVerticesList().listIterator();
    Vertex vertex;
    MeshfreeNode node;
    PointValue pointValue;
    
    ArrayList<String> dofLabels = this.getDiscreteModel().getGlobalAnalysisModel().getDofLabels().getPointValue();    
    ArrayList<String> dofLabelsWithAdditionals = new ArrayList<>();
    dofLabelsWithAdditionals.addAll(dofLabels);
    if (this.getDiscreteModel().getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
      StringPointValues additionalDofs = ((PhaseFieldStaggeredAnalysisModel) this.getDiscreteModel().getGlobalAnalysisModel()).getAdditionalDofLabels();
      for (int i = 0; i < additionalDofs.getSize(); i++) {
        dofLabelsWithAdditionals.add(additionalDofs.getPointValue(i));
      }
    }

    while (vertices.hasNext()) {
      //A vertex
      vertex = vertices.next();

      //The instance of Node to be filled
      node = new MeshfreeNode(vertex);
      //node = new MeshfreeNode(vertex.getCoords());

      //The label of the node, copied by the label of the vertex
      node.setLabel(vertex.getId());
      
      StringPointValues availableDofs = new StringPointValues();
      availableDofs.setPoint(vertex.getCoords());

      BooleanPointValues restraints = new BooleanPointValues();
      restraints.setPoint(vertex.getCoords());
      
      for (int j = 0; j < dofLabelsWithAdditionals.size(); j++) {

        availableDofs.addPointValue(dofLabelsWithAdditionals.get(j));

        try {
          restraints.addPointValue((Boolean) vertex.getValue("RESTRAINTS-" + dofLabelsWithAdditionals.get(j)));
        } catch (NullPointerException e) {
          restraints.addPointValue(false);
        }        
      }

      /*
       * The DOFs labels of this node according to the global analysis model.
       * Here the labels assigned are the ones of the global analysis model; 
       * when creating the support domains, support nodes should be created 
       * as in the case of the FEM with the ElementNode class?
       */
      node.setNodeValues(Node.DOF_LABELS, availableDofs);

      /*
       * Setting the restraints. If the restraints are defined in the restraints map, 
       * add that restraints to the node, otherwise add all false boolean values 
       * to the node.
       */
      //TODO Set prescribed state variable
      pointValue = this.restraintsMap.get(vertex.getId());
      if (pointValue != null) {
        node.setNodeValues(Node.RESTRAINTS, pointValue.getNatures());
      } else {
        node.setNodeValues(Node.RESTRAINTS, restraints);
      }

      //Initialization of the node
      node.init(availableDofs);

      //Adding the node to the model
      this.getDiscreteModel().add(node);

      /*
       * Adding this node to the values list of the correspondent vertex. 
       * This is done to ease the support nodes search.
       */
      vertex.getValues().put(MeshfreeModel.NODE, node);

    }

    long endTime = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Time: " + (endTime - startTime) + " ms");
    System.out.println("----------------------------------------------------");
  }

  @SuppressWarnings("unchecked")
  @Override
  protected void generateLoadings() {

    ListIterator<ValuesSet> loadingsList = this.getDataModel().getPhysicalModel().getLoadings().listIterator();

    ValuesSet loadingsSet;
    DomainPointValue domainPointValue;
    DomainLineValue domainLineValue;
    PointValue pointValue;

    DiscretePointValue discretePointValue;
    DiscreteLineValue discreteLineValue;

    Degeneration dg;
    AnalysisModel am;
    Face face;
    HashMap<String, Object> attributesMap;

    DiscreteValues discreteValuesSet;


    //Loop overt the list of values sets
    while (loadingsList.hasNext()) {
      loadingsSet = loadingsList.next();

      //Initialization of a new discrete values set
      discreteValuesSet = new DiscreteValues();
      discreteValuesSet.setLabel(loadingsSet.getLabel());

      //Iteration over the point loads
      ListIterator<DomainPointValue> pointValuesList = loadingsSet.getPointValues().listIterator();
      while (pointValuesList.hasNext()) {
        domainPointValue = pointValuesList.next();
        pointValue = domainPointValue.getList().get(0);
        //Initialization of a new discrete point value
        discretePointValue = new DiscretePointValue(pointValue);
        //Setting the nature of this point value
        discretePointValue.setNature(DiscreteDomainValue.POINT_DUAL_VARIABLE);
        //Setting the degeneration and base analysis model
        face = this.getDataModel().getPhysicalModel().getDomainTopologies().get("1").getFace(new Vertex("", pointValue.getCoord()));
        attributesMap = (HashMap<String, Object>) this.getDataModel().getFacesAttributes().get(face.getId());
        dg = (Degeneration) attributesMap.get(DataModel.DEGENERATION);
        am = (AnalysisModel) attributesMap.get(DataModel.ANALYSIS_MODEL);
        discretePointValue.getIntCell().addDegeneration(dg);
        discretePointValue.setBaseAnalysisModel(am);
        //Adding the point value to the discrete values set
        discreteValuesSet.addPointValue(discretePointValue);

      } //End of iterations over the point loads

      //Iteration over the vertex loads TODO

      //Iteration over the line loads
      ListIterator<DomainLineValue> lineValuesList = loadingsSet.getLineValues().listIterator();
      while (lineValuesList.hasNext()) {
        domainLineValue = lineValuesList.next();

        //The integration order of this line value
        HashMap<String, int[]> intOrdMap = (HashMap<String, int[]>) this.getDataModel().getDiscreteModelParameters().get(DataModel.LOADINGS_INTEGRATION_ORDER);
        int[] intOrd = intOrdMap.get(domainLineValue.getId());

        //Initialization of a new discrete line value
        discreteLineValue = new DiscreteLineValue(domainLineValue.getList(), intOrd);

        //Setting the nature
        discreteLineValue.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
        //Setting the degeneration and base analysis model
        /*
         * TODO It is assumed that the line lies on a uniform region (i.e., with the same 
         * analysis model and degeneration along the line)
         */
        face = this.getDataModel().getPhysicalModel().getDomainTopologies().get("1").getFace(new Vertex("", domainLineValue.getList().get(0).getCoord()));
        attributesMap = (HashMap<String, Object>) this.getDataModel().getFacesAttributes().get(face.getId());
        dg = (Degeneration) attributesMap.get(DataModel.DEGENERATION);
        am = (AnalysisModel) attributesMap.get(DataModel.ANALYSIS_MODEL);
        //cm = (ConstitutiveModel) attributesMap.get(DataModel.CONSTITUTIVE_MODEL);
        discreteLineValue.getIntCell().addDegeneration(dg);
        //discreteLineValue.getIntCell().setConstitutiveModel(cm);
        discreteLineValue.setBaseAnalysisModel(am);

        //Adding the line value to the discrete values set
        discreteValuesSet.addLineValue(discreteLineValue);

      }

      //Iteration over the edge loads TODO

      //Adding this discrete values set to the discrete model
      this.getDiscreteModel().addMeshfreeLoading(discreteValuesSet);

    } //End of iterations over the values set

  }

  /**
   * Add a restraint to the restraints map. Before adding the restraints associated 
   * to a certain vertex it checks if that vertex is already restrained, in order to 
   * avoid deleting already defined restrains.
   * @param vertex a vertex
   * @param pv the point value object associated to that vertex
   */
  private void addRestraint(String vertex, PointValue pv) {

    //Check if the restraints map already contains the informed vertex
    if (this.restraintsMap.containsKey(vertex)) {
      //The existing point value
      PointValue previousPv = restraintsMap.get(vertex);
      PointValue newPv = new PointValue();
      BooleanPointValues bpv = new BooleanPointValues();
      DoublePointValues dpv = new DoublePointValues();

      for (int i = 0; i < pv.getNatures().getSize(); i++) {

        if (pv.getNature(i) != previousPv.getNature(i)) {
          bpv.addPointValue(true);
        } else {
          bpv.addPointValue(false);
        }

        if (pv.getValue(i) != 0.0) {
          dpv.addDoublePointValue(i, pv.getValue(i));
        } else if (previousPv.getValue(i) != 0.0) {
          dpv.addDoublePointValue(i, previousPv.getValue(i));
        } else {
          dpv.addDoublePointValue(i, 0.0);
        }

      }
      //Set the new point value
      newPv.addValue(dpv);
      newPv.setNature(bpv);
      //Adding the new value to the map
      this.restraintsMap.put(vertex, newPv);

    } else {
      this.restraintsMap.put(vertex, pv);
    }
  }



}
