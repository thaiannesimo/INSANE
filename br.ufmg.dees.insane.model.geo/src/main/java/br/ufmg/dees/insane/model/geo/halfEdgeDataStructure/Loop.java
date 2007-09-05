package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

public class Loop implements Serializable, Cloneable{

	/**   */
	private static final long serialVersionUID = 1L;
	
	private LinkedList<HalfEdge> halfEdgeList = new LinkedList<HalfEdge>();
	private Face face;
	private String id;
	/**
	 * 
	 */
	public Loop() {
		
	}

	/**
	 * 
	 */
	public Loop(String indexLoop) {
		this.id = indexLoop;
	}

	/**
	 * @return Returns the halfEdgeList.
	 */
	public List<HalfEdge> getHalfEdgeList() {
		return halfEdgeList;
	}

	/**
	 * @param halfEdgeList The halfEdgeList to set.
	 */
	public void setHalfEdgeList(LinkedList<HalfEdge> halfEdgeList) {
		this.halfEdgeList = halfEdgeList;
	}

	/**
	 * @return Returns the face.
	 */
	public Face getFace() {
		return face;
	}

	/**
	 * @param face The face to set.
	 */
	public void setFace(Face face) {
		this.face = face;
	}

	/**
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * @param id The id to set.
	 */
	public void setId(String id) {
		this.id = id;
	}
	
//  ****************************************************************************
	
	/** Clone method.*/
	@Override
	public Object clone() {
		try 
		{
			Loop newLoop = (Loop)super.clone();
			return newLoop;
		}
		catch (CloneNotSupportedException e) 
		{
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}	
	
//  ****************************************************************************
}
