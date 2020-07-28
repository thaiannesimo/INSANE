package br.ufmg.dees.insane.geometry.computationalgeometry.triangulation;

import java.util.HashMap;

/**
 * This class represents a node of a Delaunay triangulation.
 * 
 * <p>Adapted from: 2D Delaunay Triangulation Java Applet Author: Luke Sunder
 * Parige E-Mail: parige@ews.uiuc.edu Date : August 10, 1999
 * 
 * @author Penna,S.S. & Pitangueira, Roque
 * @since 19/10/2006
 */
public class NodeD {

  private double x;
  private double y;
  private double z;
  private EdgeD anEdge;
  private char type;
  private String label = "";
  private HashMap<String, Object> values;

  /**
   * The constructor of this class.
   * 
   * @param x The x node coordinate
   * @param y The y node coordinate
   * @param z The z node coordinate
   */
  public NodeD(double x, double y, double z) {
    this.x = x;
    this.y = y;
    this.z = z;
    anEdge = null;
  }

  /**
   * The constructor of this class.
   * 
   * @param x The x node coordinate
   * @param y The y node coordinate
   * @param z The z node coordinate
   * @param aLabel The node label
   */
  public NodeD(double x, double y, double z, String aLabel) {
    this.x = x;
    this.y = y;
    this.z = z;
    anEdge = null;
    this.label = aLabel;
  }

  /**
   * The method return the anEdge.
   * 
   * @return the edge
   */
  public EdgeD getEdge() {
    return anEdge;
  }

  /**
   * Return the distance between the node and point represented by coordinates
   * px and py passed as parameter.
   * 
   * @param px The x coordinate.
   * @param py The y coordinate.
   * @return The distance.
   */
  public double distance(double px, double py) {
    double dx = px - x;
    double dy = py - y;
    return (Math.sqrt(dx * dx + dy * dy));
  }

  /**
   * The method return the x.
   * 
   * @return the x
   */
  public double getX() {
    return x;
  }

  /**
   * The method sets the x to x.
   * 
   * @param x the x to set
   */
  public void setX(double x) {
    this.x = x;
  }

  /**
   * The method return the y.
   * 
   * @return the y
   */
  public double getY() {
    return y;
  }

  /**
   * The method sets the y to y.
   * 
   * @param y the y to set
   */
  public void setY(double y) {
    this.y = y;
  }

  /**
   * The method return the z.
   * 
   * @return the z
   */
  public double getZ() {
    return z;
  }

  /**
   * The method sets the z to z.
   * 
   * @param z the z to set
   */
  public void setZ(double z) {
    this.z = z;
  }

  /**
   * The method return the type.
   * 
   * @return the type
   */
  public char getType() {
    return type;
  }

  /**
   * The method sets the type to type.
   * 
   * @param type the type to set
   */
  public void setType(char type) {
    this.type = type;
  }

  /**
   * The method return the label.
   * 
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * The method sets the label to label.
   * 
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * The method return the values.
   * 
   * @return the values
   */
  public HashMap<String, Object> getValues() {
    return values;
  }

  /**
   * The method sets the values to values.
   * 
   * @param values the values to set
   */
  public void setValues(HashMap<String, Object> values) {
    this.values = values;
  }

  /**
   * The method sets the anEdge to anEdge.
   * 
   * @param anEdge the anEdge to set
   */
  public void setAnEdge(EdgeD anEdge) {
    this.anEdge = anEdge;
  }

}