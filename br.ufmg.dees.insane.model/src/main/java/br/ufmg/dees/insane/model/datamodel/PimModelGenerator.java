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

import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Map.Entry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.topology.RandomDistribution;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.values.DomainLineValue;
import br.ufmg.dees.insane.util.values.DomainPointValue;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValuesSet;

/**
 * A class performing the generation of a PIM discrete model from 
 * a data model.
 * @author Lapo Gori
 * @since july 2017
 *
 */
public class PimModelGenerator extends MeshfreeModelGenerator {

  /**
   * A map representing the association between a constrained vertex and its constrain.
   */
  private HashMap<String, PointValue> restraintsMap;

  /**
   * Default empty constructor.
   */
  public PimModelGenerator() {
    this.restraintsMap = new HashMap<>();
  }

  @Override
  protected void generateVertices() throws Exception {

    System.out.println("1 - Generation of the vertices and the background half-edge data structure");
    System.out.println("Vertices distribution strategy: " + this.getDataModel().getNodalDistribution().getClass().getSimpleName());
    long startTime = System.currentTimeMillis();

    //The original half-edge data structure
    HalfEdgeDataStructure originalHeds = this.getDataModel().getPhysicalModel().getDomainTopology();

    //Generation of the vertices associated to the restraints
    ListIterator<ValuesSet> restraintsList = this.getDataModel().getPhysicalModel().getRestraints().listIterator();
    IPoint3d point;
    PointValue pointValue;
    String label;
    Vertex vertex;
    Curve curve;
    Edge edge;
    IPoint3d[] points;
    while (restraintsList.hasNext()) {
      ValuesSet values = restraintsList.next();

      //Iteration over the point restraints
      ListIterator<DomainPointValue> domainPointValues = values.getPointValues().listIterator();
      while (domainPointValues.hasNext()) {
        DomainPointValue domainPointValue = domainPointValues.next();
        pointValue = domainPointValue.getList().get(0);
        //The coordinates of this point value
        point = pointValue.getCoord();
        //Setting the label of the new vertex associated to this point value
        label = "" + Integer.parseInt(originalHeds.getVerticesList().getLast().getId()) + 1;
        vertex = new Vertex(label, point);
        //Adding a new vertex to the half-edge data structure
        originalHeds.addVertex(vertex);
        //Setting the restraints map
        this.addRestraint(label, pointValue);
//        this.restraintsMap.put(label, pointValue);
      }

      //Iteration over the vertex restraints
      Iterator<Entry<String, DomainPointValue>> vertexRestraintsIt = values.getVertexValues().entrySet().iterator();
      while (vertexRestraintsIt.hasNext()) {
        Entry<String, DomainPointValue> pair = vertexRestraintsIt.next();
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
        Iterator<Entry<String, HashMap<String, Object>>> edgeRestIterator = values.getEdgeValues().entrySet().iterator();
        while (edgeRestIterator.hasNext()) {
          Entry<String, HashMap<String, Object>> pair = edgeRestIterator.next();
          //The edge label
          label = (String) pair.getValue().get("EdgeLabel");
          //The edge and the curve
          edge = this.getDataModel().getPhysicalModel().getDomainTopology().getEdge(label);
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
            curve.setNParts(divisions);
            ((LinearCurve) curve).discrete();
            points = curve.getDiscrete();

            //Setting the point value of the first vertex
            this.addRestraint(v1.getId(), firstPv);
//            this.restraintsMap.put(v1.getId(), firstPv);
            //Setting the point value of the second vertex
            this.addRestraint(v2.getId(), secondPv);
//            this.restraintsMap.put(v2.getId(), secondPv);

            //Setting the point values of the new vertices
            for (int i = 1; i < points.length - 1; i++) {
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
//              this.restraintsMap.put(label, pointValue);
            }

          } else {
            throw new Exception("Unsupported Edge Value");
          }
        }
      }
      //End of generation of new vertices associated to the restraints

      //The new half-edge data structure of the domain
      HalfEdgeDataStructure newHeds = this.getDataModel().getNodalDistribution().generateVertices(originalHeds);

      //Adding the new domain topology to the model
      this.getDiscreteModel().setDomainTopology(newHeds);

      long endTime = System.currentTimeMillis();
      System.out.println("OPERATION SUCCEEDED");
      System.out.println("Time: " + (endTime - startTime) + " ms"); 
      System.out.println("----------------------------------------------------");
    }
  }

  @Override
  protected void generateNodes() {

    HalfEdgeDataStructure heds = this.getDiscreteModel().getDomainTopology();

    System.out.println("2 - Generation of the nodes list");
    long startTime = System.currentTimeMillis();

    //The list of vertices of the data structure
    ListIterator<Vertex> vertices = heds.getVerticesList().listIterator();
    Vertex vertex;
    MeshfreeNode node;
    PointValue pointValue;

    while (vertices.hasNext()) {
      //A vertex
      vertex = vertices.next();

      //The instance of Node to be filled
      node = new MeshfreeNode(vertex.getCoords());

      //The label of the node, copied by the label of the vertex
      node.setLabel(vertex.getId());

      /*
       * The DOFs labels of this node according to the global analysis model.
       * Here the labels assigned are the ones of the global analysis model; 
       * when creating the support domains, support nodes should be created 
       * as in the case of the FEM with the ElementNode class?
       */
      node.setNodeValues(Node.DOF_LABELS, this.getDiscreteModel().getGlobalAnalysisModel().getDofLabels());

      //Setting the restraints
      //TODO Set prescribed state variable
      pointValue = this.restraintsMap.get(vertex.getId());
      if (pointValue != null) {
        node.setNodeValues(Node.RESTRAINTS, pointValue.getNatures());
      }
      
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

  @Override
  protected void generateLoadings() {
    // TODO Auto-generated method stub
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
