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

package br.ufmg.dees.insane.preDefinedModels.meshingfem;


import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BL2;
import br.ufmg.dees.insane.model.femModel.shape.BL3;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public abstract class LineMeshing {

    /**@param model A BemModel.
     * @param corners An ArrayList<IPoint3d>.
     * @param edges An ArrayList<GeometryElement>.
     * @param location A String. */
    public static void createCornersNodes(Model model, ArrayList<GeometryCorner> corners, ArrayList<GeometryEdge> edges, String location) {

        int nodesCount =  model.getNumberOfNodes() + 1;

        for (int i = 0; i < corners.size(); i++) {

            GeometryCorner c = corners.get(i);

            if ((!c.isInternal() && location == Geometry.BOUNDARY) || (c.isInternal() && location == Geometry.DOMAIN)) {

                Node n = new Node(c.getPoint()); n.setLabel("" + nodesCount); nodesCount++;

                model.add(n);
                c.add(n);

                referenceCornerNodeToEdges(c, edges);

                n.setNodeValues(Node.RESTRAINTS, c.displacementPrescribed());

            }
        }
    }

    /**@param c A GeometryCorner.
     * @param edges An ArrayList<GeometryElement>. */
    public static void referenceCornerNodeToEdges(GeometryCorner c, ArrayList<GeometryEdge> edges) {

        for (int i = 0; i < edges.size(); i++) {

            GeometryEdge g = edges.get(i);

            if (g.getPi() == c) {
                g.getNodesList().add(0, c.getNodesList().get(0));
            }

            if (g.getPf() == c) {
                g.getNodesList().add(g.getNodesList().size(), c.getNodesList().get(0));
            }

        }
    }

    /**@param model A BemModel.
     * @param edges An ArrayList<GeometryElement>.
     * @param overallFactor An Integer.
     * @param location A String. */
    public static void createEdgesNodes(Model model, ArrayList<GeometryEdge> edges, Integer overallFactor, String location) {

        int nodesCount = model.getNumberOfNodes() + 1;

        for (int i = 0; i < edges.size(); i++) {

            GeometryEdge g = edges.get(i);

            if ((!g.isInternal() && location == Geometry.BOUNDARY) || (g.isInternal() && location == Geometry.DOMAIN)) {

                Integer numberOfNodes = (int) Math.pow(2, overallFactor) * g.getFactorlessNumberOfLinearElements();

                for (Integer j = 1; j < numberOfNodes; j++) {

                    double x = g.getXCoordAt(j.doubleValue() / numberOfNodes.doubleValue());
                    double y = g.getYCoordAt(j.doubleValue() / numberOfNodes.doubleValue());
                    double z = g.getZCoordAt(j.doubleValue() / numberOfNodes.doubleValue());

                    Node n = new Node(new IPoint3d(x, y, z)); n.setLabel("" + nodesCount);  nodesCount++;
                    model.add(n);
                    g.getNodesList().add(j, n);

                    n.setNodeValues(Node.RESTRAINTS, g.displacementPrescribed());

                }

            }
        }
    }

    /**@param model A BemModel.
     * @param edges An ArrayList<GeometryElement>.
     * @param overallFactor An Integer.
     * @param location A String. */
    public static void createEdgesElements(Model model, ArrayList<GeometryEdge> edges, Integer overallFactor, String location) {

        boolean internalStatus = false;

        int elementsCount = model.getElementsList().size();

        for (int i = 0; i < edges.size(); i++) {

            GeometryEdge g = edges.get(i);

            if ((!g.isInternal() && location == Geometry.BOUNDARY) || (g.isInternal() && location == Geometry.DOMAIN)) {
            	
            	String elemType = null;
            	
            	if (model.getGlobalAnalysisModel().getDominion() == 2) {
                	elemType = Shapes.get2DElementType(g.getElementType());
                }
                if (model.getGlobalAnalysisModel().getDominion() == 3) {
                	elemType = Shapes.get3DElementType(g.getElementType());
                }

                Shape shape = Shapes.getShapeForMeshGeneration(Shapes.EDGE, elemType, null, model);

                Integer numberOfElements = (int) Math.pow(2, overallFactor) * g.getFactorlessNumberOfLinearElements();

                if (shape instanceof BL3) { numberOfElements = numberOfElements / 2; }

                for (Integer j = 1; j <= numberOfElements; j++) {

                    BemElement be = new BemElement();

                    elementsCount++;
                    be.setLabel("E" + elementsCount);
                    be.setInternal(internalStatus);

                    if (shape instanceof BL2) {
                        be.addNode(g.getNodesList().get(j - 1));
                        be.addNode(g.getNodesList().get(j));
                    }

                    if (shape instanceof BL3) {
                        be.addNode(g.getNodesList().get(2 * j - 2));
                        be.addNode(g.getNodesList().get(2 * j));
                        be.addNode(g.getNodesList().get(2 * j - 1));
                    }

                    be.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
                    be.setAnalysisModel(model.getGlobalAnalysisModel());
                    be.setProblemDriver(model.getProblemDriver());
                    be.setShape(shape);

                    be.initDefaultLambdaValues();
                    be.setActive(true);
                    g.add(be);

                    if (!g.isInternal()) {

                        model.add(be);

                        for (int k = 0; k < be.getIncidence().size(); k++) {
                            HashMap<String, Object> hash = new HashMap<String, Object>();
                            hash.put(ElementNode.TRACTION_PRESCRIBED, Mesh.getElementNodeTractionPrescriptonStatus(g.displacementPrescribed()));
                            be.getIncidence().get(k).setElementNodeValues(hash);
                        }

                    }

                }
            }
        }
    }

}
