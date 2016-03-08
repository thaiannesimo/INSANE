package br.ufmg.dees.insane.model.mesh.nodeGeneration.tools;

import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;


public class Sector {
	
	private double size;
	private double xIni;
	private double yIni;
	private LinkedList<Vertex> vertices = new LinkedList<Vertex>();
	
	public Sector(double size, double xIni, double yIni) {
		super();
		this.size = size;
		this.xIni = xIni;
		this.yIni = yIni;
	}
	
	public double getSize() {
		return size;
	}
	
	public void setSize(double size) {
		this.size = size;
	}
	
	public double getxIni() {
		return xIni;
	}
	
	public void setxIni(double xIni) {
		this.xIni = xIni;
	}
	
	public double getyIni() {
		return yIni;
	}
	
	public void setyIni(double yIni) {
		this.yIni = yIni;
	}
	
	public LinkedList<Vertex> getVertices() {
		return vertices;
	}
	
	public void setVertices(LinkedList<Vertex> vertices) {
		this.vertices = vertices;
	}
	
	
	
	

}
