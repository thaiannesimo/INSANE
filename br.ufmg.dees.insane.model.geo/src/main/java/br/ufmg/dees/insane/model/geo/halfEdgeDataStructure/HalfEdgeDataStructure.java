/*
 * INSANE - Interactive Structural Analysis Environment
 * 
 * Copyright (C) 2003-2005 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.dees.ufmg.br/insane
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */

package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;

/**
 * This class represents the HalfEdgeDataStructure.
 * @author Penna, Samuel & Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 2006
 * @version 11/09/2007
 */
public class HalfEdgeDataStructure implements Serializable, Cloneable{

    /**   */
    // 408
    private static final long serialVersionUID = 1L;

    private PlanarSubdivision planarSubdivision = new PlanarSubdivision();
    private String id = new String();

    public HalfEdgeDataStructure(){
    }

    // *********************************************************************************************
    /**
     * The method fill a face by it vertices and the face id. Edges list of the face are filled, as
     * well the halfEdeges list, Loops list. At last the face is added to the model.
     * 
     * @param vertices The List of vertices of this face.
     * @param faceId The identification of this face.
     */
    public void fillModelFromAFace(LinkedList<Vertex> vertices, String faceId){
        int i;
        Edge edge;
        HalfEdge he;
        // a loop is created
        Loop loop = new Loop(faceId);
        // thisa for creates the edges and halfeEdges and add them to the model.
        for(i = 0;i < vertices.size();i++){
            // Check if the vertice was added. If it does, search the respective vertex and put it
            // on the list.
            // If it doesn't just put it on the list.
            if(this.checkVertex(vertices.get(i), this.planarSubdivision.getVertexList())){
                Vertex v = (this.searchVertex(vertices.get(i), this.planarSubdivision.getVertexList()));
                int cont = vertices.indexOf(vertices.get(i));
                vertices.remove(vertices.get(i));
                vertices.add(cont, v);
            }else{
                this.planarSubdivision.getVertexList().add(vertices.get(i));
            }
            // Starts creeating the data structure
            if((i + 1) == vertices.size()){
                // A edge is create.
                edge = new Edge(vertices.get(i), vertices.getFirst());
                // Check if the edge exist. If it does, search the respective edge and put it on the
                // list.
                // If it doesn't create the edge and put it on the list.
                if(this.checkEdge(edge, this.planarSubdivision.getEdgeList())){
                    edge = this.searchEdge(edge, this.planarSubdivision.getEdgeList());
                    he = new HalfEdge(vertices.get(i), loop, edge);
                    // The halfEdegs are created and add in the loop list of this face.
                    loop.getHalfEdgeList().add(he);
                }else{
                    he = new HalfEdge(vertices.get(i), loop, edge);
                    loop.getHalfEdgeList().add(he);
                    this.planarSubdivision.getEdgeList().add(edge);
                }
            }else{
                edge = new Edge(vertices.get(i), vertices.get(i + 1));
                if(this.checkEdge(edge, this.planarSubdivision.getEdgeList())){
                    edge = this.searchEdge(edge, this.planarSubdivision.getEdgeList());
                    he = new HalfEdge(vertices.get(i), loop, edge);
                    loop.getHalfEdgeList().add(he);
                }else{
                    he = new HalfEdge(vertices.get(i), loop, edge);
                    loop.getHalfEdgeList().add(he);
                    this.planarSubdivision.getEdgeList().add(edge);
                }
            }

        }
        this.planarSubdivision.getFaceList().add(new Face(faceId, loop));
        loop.setFace(this.getFace(faceId));
    }

    // *********************************************************************************************
    /*
     * Caso duas edges possuam os mesmos vertices porque elas sao iguais: Isto : edge1.vStart ==
     * edge2.vEnd e edge1.vEnd == edge2.vStart
     */
    /**
     * O metodo compara duas arestas, se elas forem iguais retorna true, se nao retorna false
     * 
     * @param edge
     * @param edgesList
     * @return compare
     */
    public boolean checkEdge(Edge edge, LinkedList<Edge> edgesList){
        boolean compare = false;
        ListIterator<Edge> itr = edgesList.listIterator();
        while(itr.hasNext()){
            Edge ed = itr.next();
            if(ed.getVStart().getId().equals(edge.getVStart().getId()) && ed.getVEnd().getId().equals(edge.getVEnd().getId())){
                return true;
            }else if(ed.getVStart().getId().equals(edge.getVEnd().getId()) && ed.getVEnd().getId().equals(edge.getVStart().getId())){
                return true;
            }else{
                continue;
            }
        }
        return compare;
    }

    /**
     * O m�todo busca, na lista do modelo, uma aresta igual a aresta passada de parametro, e a
     * retorna
     * 
     * @param edge
     * @param edgesList
     * @return
     */
    public Edge searchEdge(Edge edge, LinkedList<Edge> edgesList){
        Edge edgeReturn = edge;
        ListIterator<Edge> itr = edgesList.listIterator();
        while(itr.hasNext()){
            Edge ed = itr.next();
            if(ed.getVStart().getId().equals(edge.getVStart().getId()) && ed.getVEnd().getId().equals(edge.getVEnd().getId())){
                edgeReturn = ed;
            }else if(ed.getVStart().getId().equals(edge.getVEnd().getId()) && ed.getVEnd().getId().equals(edge.getVStart().getId())){
                edgeReturn = ed;
            }
        }
        return edgeReturn;
    }

    /**
     * O m�todo compara dois v�rtices, se eles forem iguais retorna true, se n�o retorna false
     * 
     * @param vertice
     * @param verticesList
     * @return compare
     */
    public boolean checkVertex(Vertex vertex, LinkedList<Vertex> verticesList){
        boolean compare = false;
        ListIterator<Vertex> itr = verticesList.listIterator();
        while(itr.hasNext()){
            Vertex v = itr.next();
            if(v.getId().equals(vertex.getId())){
                return true;
            }else{
                continue;
            }
        }
        return compare;
    }

    /**
     * O m�todo busca, na lista do modelo, um v�rtice igual ao vertice passado de parametro, e o
     * retorna
     * 
     * @param vertex
     * @param verticesList
     * @return
     */
    public Vertex searchVertex(Vertex vertex, LinkedList<Vertex> verticesList){
        Vertex v = new Vertex();
        ListIterator<Vertex> itr = verticesList.listIterator();
        while(itr.hasNext()){
            v = itr.next();
            if(v.getId().equals(vertex.getId())){
                return v;
            }else{
                continue;
            }
        }
        return null;
    }

    /**
     * inicializa as lista da determinada subdivisao planar, com o id passado de parametro
     * 
     * @param id
     * @return
     */
    public PlanarSubdivision initModel(String id){
        planarSubdivision.setId(id);
        // Setting the edges ID
        for(int i = 0;i < this.planarSubdivision.getEdgeList().size();i++){
            (this.planarSubdivision.getEdgeList().get(i)).setId(i + 1 + "");
        }
        return planarSubdivision;
    }

    /**
     * Retorna a face com o determinado id, da subdivis�o planar passada como parametro
     * 
     * @param plnSub
     * @param id
     * @return
     */
    public Object getPlanSubFace(String idFace, PlanarSubdivision plnSub){
        for(int i = 0;i < plnSub.getFaceList().size();i++){
            if((plnSub.getFaceList().get(i)).getId().equals(idFace)){
                return plnSub.getFaceList().get(i);
            }
        }
        String m = "The model don't contains this Face";
        return m;
    }

    /**
     * troca a face da lista com o determinado id, pela face passada como parmetro ,da determinada
     * subdivis�o planar tamb�m passada como parametro
     * 
     * @param plnSub
     * @param id
     * @return
     */
    public void setPlanSubFace(String idFace, PlanarSubdivision plnSub, Face face){
        for(int i = 0;i < plnSub.getFaceList().size();i++){
            if((plnSub.getFaceList().get(i)).getId().equals(idFace)){
                plnSub.getFaceList().set(i, face);
            }
        }
    }

    // *********************************************************************************************
    // Metodos para as Faces

    /**
     * Retorna a lista de HalfEdges de uma determinada face
     * 
     * @param f
     * @return
     */
    public LinkedList<HalfEdge> getHalfEdgesFace(Face f){
        Loop loop = new Loop();
        LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
        Iterator<Loop> it1 = f.getLoopList().iterator();
        while(it1.hasNext()){
            loop = it1.next();
            Iterator<HalfEdge> it2 = loop.getHalfEdgeList().iterator();
            while(it2.hasNext()){
                heList.add(it2.next());
            }
        }
        return heList;
    }
    
    
	/** This method adds one face to the face's list*/
	public void addFaceInPSList(Face f)
	{
		this.planarSubdivision.getFaceList().add(f);
	}	
    
	/** This method removes one face from the face's list*/
	public void removeFaceList(Face f)
	{
		this.planarSubdivision.getFaceList().remove(f);
	}    

    /**
     * Retorna a lista de edges de uma determinada face
     * 
     * @param f
     * @return
     */
    public LinkedList<Edge> getEdgesFace(Face f){
        LinkedList<Edge> edgesFace = new LinkedList<Edge>();
        Loop loop = new Loop();
        Iterator<Loop> it1 = f.getLoopList().iterator();
        while(it1.hasNext()){
            loop = it1.next();
            Iterator<HalfEdge> it2 = loop.getHalfEdgeList().iterator();
            while(it2.hasNext()){
                edgesFace.add(it2.next().getEdge());
            }
        }
        return edgesFace;
    }

    /**
     * Retorna a lista de vertices de uma determinada face
     * 
     * @param f
     * @return
     */
    public LinkedList<Vertex> getVerticesFace(Face f){
        LinkedList<Vertex> verticesFace = new LinkedList<Vertex>();
        Loop loop = new Loop();
        Iterator<Loop> it1 = f.getLoopList().iterator();
        while(it1.hasNext()){
            loop = it1.next();
            Iterator<HalfEdge> it2 = (loop.getHalfEdgeList()).iterator();
            while(it2.hasNext()){
                verticesFace.add(it2.next().getVertex());
            }
        }
        return verticesFace;
    }

    // *********************************************************************************************
    // metodos de pesquisa na estrutura de dados

    /**
     * retorna uma lista de faces que contem um determinado vertex
     * 
     * @param edge
     * @return
     */
    public LinkedList<Face> getFaces(Vertex vertex, PlanarSubdivision ps){
        LinkedList<Face> faces = new LinkedList<Face>();
        LinkedList<Vertex> aux = new LinkedList<Vertex>();
        for(int i = 0;i < ps.getFaceList().size();i++){
            aux = this.getVerticesFace(this.planarSubdivision.getFaceList().get(i));
            for(int j = 0;j < aux.size();j++){
                if(aux.get(j).getId().equals(vertex.getId())){
                    faces.add(ps.getFaceList().get(i));
                }
            }
        }
        return faces;
    }

    // *********************************************************************************************
    // Metodos get() e set() para as LinkedList desta classe

    /**
     * @return Returns the edgesList.
     */
    public LinkedList<Edge> getEdgesList(){
        return this.planarSubdivision.getEdgeList();
    }

    /**
     * @param edgesList The edgesList to set.
     */
    public void setEdgesList(LinkedList<Edge> edgesList){
        this.planarSubdivision.setEdgeList(edgesList);
    }
    
//	****************************************************************************

	/** This method adds one edge to the edge's list*/
	public void addEdgeInPSList(Edge e)
	{
		this.planarSubdivision.getEdgeList().add(e);
	}
    
	/** This method removes one edge from the edge's list*/
	public void removeEdgeList(Edge e)
	{
		this.planarSubdivision.getEdgeList().remove(e);
	}	
	

	/** Returns one edge by an ID. */
	public Edge getEdge(String ide) {
		Edge e = new Edge();
		for(int i =0;i<this.getNumberOfEdge();i++){
			if(ide.equals(((Edge)this.planarSubdivision.getEdgeList().get(i)).getId()))
			{
				e = ((Edge)this.planarSubdivision.getEdgeList().get(i));
			}
		}
		return e;
	}
	

	/** Returns the size the edge's list*/
	public int getNumberOfEdge()
	{
		return this.planarSubdivision.getEdgeList().size();
	}	
		
	
	/** Returns a list of curve edge that share the same vertex. */
	public ArrayList<Edge> getCurveListAtVertex(Vertex v)
	{
		ArrayList<Edge> curveList = new ArrayList<Edge>();
		ListIterator<Edge> itr = this.planarSubdivision.getEdgeList().listIterator();
		while (itr.hasNext())
		{
			Edge edge = itr.next();
			if ((edge.getVStart().equals(v)) || (edge.getVEnd().equals(v)))
			{
				if ((edge.getShapeCurve() instanceof Arc) || 
					(edge.getShapeCurve() instanceof Circle))
				{
				    if (!curveList.contains(edge)) { curveList.add(edge); }
				}
			}
		}
		return curveList;
	}
	

	/** Return a list of edges from the specific loop. */
	public LinkedList<Edge> getEdgesFromLoop(Loop loop)
	{
		LinkedList<Edge> edgesLoop = new LinkedList<Edge>();
		
		Iterator<HalfEdge> itr = loop.getHalfEdgeList().iterator(); 
		while(itr.hasNext())
		{
			edgesLoop.add(itr.next().getEdge());
		}

		return	edgesLoop;
	}	
	    
//	****************************************************************************
	
	/** Returns a list of faces that have the same edge. */
	public ArrayList<Face> getFacesWithTheEdge(Edge edge)
	{
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		
		ArrayList<Face> faceList = new ArrayList<Face>();
		LinkedList<HalfEdge> halfEdgesFace;
		
		for (int i=0; i<planarSubdivision.getFaceList().size(); i++)
		{
			Face face = planarSubdivision.getFaceList().get(i);
			
			halfEdgesFace = new LinkedList<HalfEdge>();
			halfEdgesFace = this.getHalfEdgesFace(face);
	        if ( (halfEdgesFace.contains(heL)) || (halfEdgesFace.contains(heR)) )
	        {  
	        	faceList.add(face);
	        }
		}
		
		return faceList;
	}
	
	
	/** Returns the size the face's list*/
	public int getNumberOfFaces()
	{
		return this.planarSubdivision.getFaceList().size();
	}		
	
//	****************************************************************************	
	
	
    /**
     * @return Returns the face.
     */
    public Face getFace(String id){
        Face f = new Face();
        for(int i = 0;i < this.planarSubdivision.getFaceList().size();i++){
            if(id.equals((this.planarSubdivision.getFaceList().get(i)).getId())){
                f = (this.planarSubdivision.getFaceList().get(i));
            }
        }
        return f;
    }

    public void setFace(String id, Face face){
        for(int i = 0;i < this.planarSubdivision.getFaceList().size();i++){
            if(id.equals((this.planarSubdivision.getFaceList().get(i)).getId())){
                int cont = this.planarSubdivision.getFaceList().indexOf(this.planarSubdivision.getFaceList().get(i));
                this.planarSubdivision.getFaceList().remove(this.planarSubdivision.getFaceList().get(i));
                this.planarSubdivision.getFaceList().set(cont, face);
            }
        }
    }

    /**
     * @return Returns the facesList.
     */
    public LinkedList<Face> getFacesList(){
        return this.planarSubdivision.getFaceList();
    }

    /**
     * @param facesList The facesList to set.
     */
    public void setFacesList(LinkedList<Face> facesList){
        this.planarSubdivision.setFaceList(facesList);
    }

    /**
     * @return Returns the vertex.
     */
    public Vertex getVertex(String id){
        Vertex v = new Vertex();
        for(int i = 0;i < this.planarSubdivision.getVertexList().size();i++){
            if(id.equals((this.planarSubdivision.getVertexList().get(i)).getId())){
                v = (this.planarSubdivision.getVertexList().get(i));
            }
        }
        return v;
    }
    
	
    /**
     * sets vertex
     */
    public void setVertex(String id, Vertex vertex){
        for(int i = 0;i < this.planarSubdivision.getVertexList().size();i++){
            if(id.equals((this.planarSubdivision.getVertexList().get(i)).getId())){
                int cont = this.planarSubdivision.getVertexList().indexOf(this.planarSubdivision.getVertexList().get(i));
                this.planarSubdivision.getVertexList().remove(this.planarSubdivision.getVertexList().get(i));
                this.planarSubdivision.getVertexList().set(cont, vertex);
            }
        }
    }

    /**
     * @return Returns the verticesList.
     */
    public LinkedList<Vertex> getVerticesList(){
        return this.planarSubdivision.getVertexList();
    }

    /**
     * @param verticesList The verticesList to set.
     */
    public void setVerticesList(LinkedList<Vertex> verticesList){
        this.planarSubdivision.setVertexList(verticesList);
    }
    
//	****************************************************************************
	
	/** Return a list of vertex from the specific loop. */
	public LinkedList<Vertex> getVertexFromLoop(Loop loop)
	{
		LinkedList<Vertex> verticesLoop = new LinkedList<Vertex>();

		Iterator<HalfEdge> itr = loop.getHalfEdgeList().iterator(); 
		while(itr.hasNext())
		{
			verticesLoop.add(itr.next().getVertex());
		}
		return	verticesLoop;
	}	
	   
	/** Returns the size the vertex's list*/
	public int getNumberOfVertex()
	{
		return this.planarSubdivision.getVertexList().size();
	}    
    
	
	/** This method adds one vertex to the vertex's list. */
	public void addVertexInPSList(Vertex v)
	{
		this.planarSubdivision.getVertexList().add(v);
	}

	/** This method removes one vertex from the edge's list*/
	public void removeVertexList(Vertex v)
	{
		this.planarSubdivision.getVertexList().remove(v);
	}	
	
//  ****************************************************************************    

    /**
     * @return Returns the planarSubdivision.
     */
    public PlanarSubdivision getPlanarSubdivision(){
        return planarSubdivision;
    }

    /**
     * @param planarSubdivision The planarSubdivision to set.
     */
    public void setPlanarSubdivision(PlanarSubdivision planarSubdivision){
        this.planarSubdivision = planarSubdivision;
    }

    /**
     * @return
     */
    public String getId(){
        return id;
    }

    /**
     * @param id
     */
    public void setId(String id){
        this.id = id;
    }
    
//  ****************************************************************************
	
	/** Returns a report about the planar subdivision. */
	public String getResume() 
	{
		String resume = "\n Planar Subdivision:";
		
		resume += "\n Vertex: " + this.planarSubdivision.getVertexList().size();
		resume += "\n Edges:  "  + this.planarSubdivision.getEdgeList().size();
		resume += "\n Faces:  "  + this.planarSubdivision.getFaceList().size();
		
		resume += "\n";
		resume += "\n The Vertex: ";
		
		Vertex v;
		for(int i=0; i<this.getNumberOfVertex(); i++)
		{
			v = ((Vertex)this.planarSubdivision.getVertexList().get(i));
			resume += "\n Vertex " + v.getId() + " ( " + v.getCoords().x + " , "
     		                 + v.getCoords().y + " , " + v.getCoords().z + " )";
		}
		
		//----------------------------------------------------------------------
		// Resume Edges
		resume += "\n";
		resume += "\n The Edges: ";
		
		Edge ed;
		Vertex vI, vF;
		for(int j=0; j<this.getNumberOfEdge(); j++)
		{
			ed = ((Edge)this.planarSubdivision.getEdgeList().get(j));
			vI = ed.getVStart();
			vF = ed.getVEnd();
			resume += "\n Edge " + ed.getId() + 
	                  "  [ v" + vI.getId() + " ( " + vI.getCoords().x + " , " + vI.getCoords().y + " , " + vI.getCoords().z + " )" +
	                    "  v" + vF.getId() + " ( " + vF.getCoords().x + " , " + vF.getCoords().y + " , " + vF.getCoords().z + " ) ] ";
		}
		
		//----------------------------------------------------------------------
		// Resume Faces
		resume += "\n";
		resume += "\n The Faces: ";

		Face fc;
		HalfEdge he;
		LinkedList<HalfEdge> heList;
		LinkedList<Loop> loopList;
		
		for(int k=0; k<this.getNumberOfFaces(); k++)
		{
			fc = ((Face)this.planarSubdivision.getFaceList().get(k));
			resume += "\n Face " + fc.getId(); 

			loopList = fc.getLoopList();
			
	    	for (int i=0; i<loopList.size(); i++)
	    	{
	    		Loop loop = loopList.get(i);
	    		heList = (LinkedList<HalfEdge>)loop.getHalfEdgeList();
	    		resume += "\t" + loop.getId() + " [   ";
	        	for (int j=0; j<heList.size(); j++)
	        	{
	        		he = heList.get(j);
	        		resume += he.getId() + " (v" + he.getVertex().getId() + ")   ";
	        	}
	        	resume += "]\n";
	    	}
		}

		return resume;
	}	  
	
//  ****************************************************************************    
}
