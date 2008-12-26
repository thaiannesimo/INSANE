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
package br.ufmg.dees.insane.ui.rich.crossSection.model;

import java.awt.geom.GeneralPath;
import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialMedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

/**
 * @author Débora Cordeiro
 * @since 2008
 */
public class DiscreteCrossSectionModel {
	
	private Degeneration dg = new CrossSection();
	//private ArrayList<IPolygon> polyList = new ArrayList<IPolygon>();
	private HalfEdgeDataStructure discreteDataStructure = new HalfEdgeDataStructure();
	
	/**
	 * The Constructor method for this class.
	 */
	public DiscreteCrossSectionModel() {
		
	}
			
	/**
	 * The Constructor method for this class.
	 * @param dg the degeneration.
	 * @param discreteDataStructure the {@link HalfEdgeDataStructure}.
	 */
	public DiscreteCrossSectionModel(Degeneration dg, HalfEdgeDataStructure discreteDataStructure) {
		this.dg = dg;
		this.discreteDataStructure = discreteDataStructure;
	}
	
	public void BildDiscretization(double dx, double dy, double dz, double divX, double divY, double divZ ){
		

	}
	
//	public void createEdges(HalfEdgeDataStructure dataStructure){
//		//Creates the edges.
//			EulerOperatorME me = new EulerOperatorME();
//			for (int i = 0; i < (dataStructure.getPlanarSubdivision().getMaxNumOfVertices()); i++) {
//				me.addEdge(dataStructure.getPlanarSubdivision().getVertexList().get(i), dataStructure.getPlanarSubdivision().getVertexList().get(i + 1));
//			}
//			me.addEdge(dataStructure.getPlanarSubdivision().getVertexList().getLast(), dataStructure.getPlanarSubdivision().getVertexList().getLast());	
//		}  
//		
//		public void createsFace(HalfEdgeDataStructure dataStructure){
//		//Creates an ArrayList from the linkedList;
//			ArrayList<Edge> edgesList = new ArrayList<Edge>();
//		
//			for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
//				Edge edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
//				if (edge.getId() != null) {
//					edgesList.add(edge);
//				}			
//			}	
//		//Creates the face.
//			EulerOperatorMF mf = new EulerOperatorMF(this.getDataStructure());
//			mf.addFace(dataStructure.getHalfEdgesToFace(edgesList));	
//		}
	
	
	/**
	 * @param dg the degeneration
	 */
	public DiscreteCrossSectionModel(Degeneration dg) {
		this.dg = dg;
	}

	/**
	 * @return the dg
	 */
	public Degeneration getDg() {
		return dg;
	}

	/**
	 * @param dg the dg to set
	 */
	public void setDg(Degeneration dg) {
		this.dg = dg;
	}
	
}
