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
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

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

    // *********************************************************************************************
}
