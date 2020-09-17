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

package br.ufmg.dees.insane.ui.rich.postp;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Color;
import java.text.NumberFormat;
import java.util.LinkedList;
import java.util.Locale;

/**
 * ContourCalculator.
 * @author Penna, S.S. Pitangueira, Roque
 * @since 28/10/2006
 */
public class ContourCalculator {

  private int numContoursColors;
  private LinkedList<Color> contoursColors;
  private LinkedList<Double> respLimits;
  private LinkedList<Contour> contoursMap;
  private IPoint3d firstVertex;
  private double firstResp;
  private int firstLevelA;
  private int firstLevelB;
  private IPoint3d prevVertex;
  private double prevResp;
  private int prevLevelA;
  private int prevLevelB;
  private boolean first = true;
  private String keyValue = "Mxx";
  private static int digits = 6;
  private boolean isLine = false;

  /**
   * The constructor of this class.
   * 
   * @param colors The colors of the contour
   * @param vMax The max value
   * @param vMin The min value
   */
  public ContourCalculator(LinkedList<Color> colors, double vMax, double vMin) {
    this.contoursColors = colors;
    this.numContoursColors = this.contoursColors.size();
    this.respLimits = new LinkedList<Double>();
    this.respLimits = this.initLimits(vMax, vMin);
    this.contoursMap = new LinkedList<Contour>();
    this.initContourMap();
  }

  /**
   * The constructor of this class.
   * 
   * @param colors The colors of the contour
   * @param vMax The max value
   * @param vMin The min value
   * @param isline line.
   */
  public ContourCalculator(LinkedList<Color> colors, double vMax, double vMin, boolean isline) {
    this.contoursColors = colors;
    this.numContoursColors = this.contoursColors.size();
    this.respLimits = new LinkedList<Double>();
    this.respLimits = this.initLimits(vMax, vMin);
    this.contoursMap = new LinkedList<Contour>();
    this.isLine = isline;
    this.initContourMap();
  }

  /**
   * The method initialize the limits.
   * 
   * @param vMax The max value
   * @param vMin The min value
   * @return The limits of each range
   */
  private LinkedList<Double> initLimits(double vMax, double vMin) {

    NumberFormat f;
    f = NumberFormat.getNumberInstance(Locale.UK);
    f.setGroupingUsed(false);
    f.setMaximumFractionDigits(digits);

    vMax = Double.parseDouble(f.format(vMax));
    vMin = Double.parseDouble(f.format(vMin));

    double delta = (vMax - vMin) / (this.numContoursColors - 1);
    LinkedList<Double> contourLimits = new LinkedList<Double>();
    contourLimits.add(vMin);
    for (int i = 1; i < this.numContoursColors - 1; i++) {
      double aux = ((Double) contourLimits.get(i - 1)) + delta;
      contourLimits.add(aux);
    }
    contourLimits.add(vMax);
    return contourLimits;
  }

  /**
   * The method initialize the map of contours.
   */
  private void initContourMap() {
    for (int i = 0; i < this.numContoursColors + 2; i++) {
      Contour c = new Contour(i);
      c.setLine(isLine);
      this.contoursMap.add(c);
    }
  }

  /**
   * The method classify the reponse values.
   * 
   * @param resp The response values
   * @return The levels
   */
  private int[] classify(double resp) {

    int level = 0;
    int levelA = 0;
    int levelB = 0;

    while (level < (this.numContoursColors + 1) && resp > ((Double) this.respLimits.get(level))) {
      level++;
    }

    levelB = level;
    if (level == (this.numContoursColors + 1)) {
      levelA = level;
    } else if (resp == ((Double) this.respLimits.get(level))) {
      levelA = level + 1;
    } else {
      levelA = level;
    }

    int[] levelsAb = new int[2];
    levelsAb[0] = levelA;
    levelsAb[1] = levelB;

    return levelsAb;
  }

  /**
   * Insert a value in a contour.
   * 
   * @param level The level.
   * @param v The point.
   */
  private void insert(int level, IPoint3d v) {
    for (int i = 0; i < this.contoursMap.size(); i++) {
      Contour c = this.contoursMap.get(i);
      if (c.getLevel() == level) {
        c.getContoursVertices().add(v);
      } else {
        continue;
      }
    }
  }

  /**
   * The method interpolate a new value passed as parameter.
   * 
   * @param resp The new value to interpolate.
   * @param v The point of the value.
   * @param respLimit The limits.
   * @return A new point obtained from a interpolation.
   */
  private IPoint3d interpolate(double resp, IPoint3d v, double respLimit) {
    double aux = (respLimit - this.prevResp) / (resp - this.prevResp);
    double xLimit = aux * (v.getX() - this.prevVertex.getX()) + this.prevVertex.getX();
    double yLimit = aux * (v.getY() - this.prevVertex.getY()) + this.prevVertex.getY();
    double zLimit = aux * (v.getZ() - this.prevVertex.getZ()) + this.prevVertex.getZ();
    return new IPoint3d(xLimit, yLimit, zLimit);
  }

  /**
   * The method add a edge in conyour.
   * 
   * @param levelA The first level.
   * @param levelB The second level.
   * @param v The point.
   * @param resp The value of the point.
   */
  private void addEdge(int levelA, int levelB, IPoint3d v, double resp) {
    if (levelA > this.prevLevelB) {
      if (levelB > this.prevLevelA) {
        this.prevVertex = interpolate(resp, v, this.respLimits.get(this.prevLevelA));
        insert(this.prevLevelA, this.prevVertex);
        insert(this.prevLevelA + 1, this.prevVertex);
        this.prevResp = this.respLimits.get(this.prevLevelA);
        this.prevLevelB = this.prevLevelA;
        this.prevLevelA = this.prevLevelA + 1;
        addEdge(levelA, levelB, v, resp);
      }
    } else if (this.prevLevelB > levelA) {
      this.prevVertex = interpolate(resp, v, this.respLimits.get(this.prevLevelB - 1));
      insert(this.prevLevelB - 1, this.prevVertex);
      insert(this.prevLevelB, this.prevVertex);
      this.prevResp = this.respLimits.get(this.prevLevelB - 1);
      this.prevLevelA = this.prevLevelB;
      this.prevLevelB = this.prevLevelB - 1;
      addEdge(levelA, levelB, v, resp);
    }
  }

  /**
   * The add a new vertex in the contour.
   * 
   * @param v The point of the vertex.
   * @param resp The value.
   */
  public void addVertex(IPoint3d v, double resp) {

    NumberFormat f;
    f = NumberFormat.getNumberInstance(Locale.UK);
    f.setGroupingUsed(false);
    f.setMaximumFractionDigits(digits);
    resp = Double.parseDouble(f.format(resp));

    int levelA;
    int levelB;
    if (this.numContoursColors < 1) {
      return;
    }
    int[] aux = classify(resp);
    levelA = aux[0];
    levelB = aux[1];

    if (first) {
      first = false;
      this.firstVertex = v;
      this.firstResp = resp;
      this.firstLevelA = levelA;
      this.firstLevelB = levelB;
    } else {
      addEdge(levelA, levelB, v, resp);
    }
    insert(levelA, v);
    if (levelA != levelB) {
      insert(levelB, v);
    }
    this.prevVertex = v;
    this.prevResp = resp;
    this.prevLevelA = levelA;
    this.prevLevelB = levelB;
  }

  /**
   * The method end the composition of contour.
   */
  public void end() {
    addEdge(this.firstLevelA, this.firstLevelB, this.firstVertex, this.firstResp);
  }

  /**
   * The method return the numContoursColors.
   * 
   * @return the numContoursColors
   */
  public int getNumContoursColors() {
    return numContoursColors;
  }

  /**
   * The method sets the numContoursColors to numContoursColors.
   * 
   * @param numContoursColors the numContoursColors to set
   */
  public void setNumContoursColors(int numContoursColors) {
    this.numContoursColors = numContoursColors;
  }

  /**
   * The method return the contoursColors.
   * 
   * @return the contoursColors
   */
  public LinkedList<Color> getContoursColors() {
    return contoursColors;
  }

  /**
   * The method sets the contoursColors to contoursColors.
   * 
   * @param contoursColors the contoursColors to set
   */
  public void setContoursColors(LinkedList<Color> contoursColors) {
    this.contoursColors = contoursColors;
  }

  /**
   * The method return the respLimits.
   * 
   * @return the respLimits
   */
  public LinkedList<Double> getRespLimits() {
    return respLimits;
  }

  /**
   * The method sets the respLimits to respLimits.
   * 
   * @param respLimits the respLimits to set
   */
  public void setRespLimits(LinkedList<Double> respLimits) {
    this.respLimits = respLimits;
  }

  /**
   * The method return the contoursMap.
   * 
   * @return the contoursMap
   */
  public LinkedList<Contour> getContoursMap() {
    return contoursMap;
  }

  /**
   * The method sets the contoursMap to contoursMap.
   * 
   * @param contoursMap the contoursMap to set
   */
  public void setContoursMap(LinkedList<Contour> contoursMap) {
    this.contoursMap = contoursMap;
  }

  /**
   * The method return the firstVertex.
   * 
   * @return the firstVertex
   */
  public IPoint3d getFirstVertex() {
    return firstVertex;
  }

  /**
   * The method sets the firstVertex to firstVertex.
   * 
   * @param firstVertex the firstVertex to set
   */
  public void setFirstVertex(IPoint3d firstVertex) {
    this.firstVertex = firstVertex;
  }

  /**
   * The method return the firstResp.
   * 
   * @return the firstResp
   */
  public double getFirstResp() {
    return firstResp;
  }

  /**
   * The method sets the firstResp to firstResp.
   * 
   * @param firstResp the firstResp to set
   */
  public void setFirstResp(double firstResp) {
    this.firstResp = firstResp;
  }

  /**
   * The method return the firstLevelA.
   * 
   * @return the firstLevelA
   */
  public int getFirstLevelA() {
    return firstLevelA;
  }

  /**
   * The method sets the firstLevelA to firstLevelA.
   * 
   * @param firstLevelA the firstLevelA to set
   */
  public void setFirstLevelA(int firstLevelA) {
    this.firstLevelA = firstLevelA;
  }

  /**
   * The method return the firstLevelB.
   * 
   * @return the firstLevelB
   */
  public int getFirstLevelB() {
    return firstLevelB;
  }

  /**
   * The method sets the firstLevelB to firstLevelB.
   * 
   * @param firstLevelB the firstLevelB to set
   */
  public void setFirstLevelB(int firstLevelB) {
    this.firstLevelB = firstLevelB;
  }

  /**
   * The method return the prevVertex.
   * 
   * @return the prevVertex
   */
  public IPoint3d getPrevVertex() {
    return prevVertex;
  }

  /**
   * The method sets the prevVertex to prevVertex.
   * 
   * @param prevVertex the prevVertex to set
   */
  public void setPrevVertex(IPoint3d prevVertex) {
    this.prevVertex = prevVertex;
  }

  /**
   * The method return the prevResp.
   * 
   * @return the prevResp
   */
  public double getPrevResp() {
    return prevResp;
  }

  /**
   * The method sets the prevResp to prevResp.
   * 
   * @param prevResp the prevResp to set
   */
  public void setPrevResp(double prevResp) {
    this.prevResp = prevResp;
  }

  /**
   * The method return the prevLevelA.
   * 
   * @return the prevLevelA
   */
  public int getPrevLevelA() {
    return prevLevelA;
  }

  /**
   * The method sets the prevLevelA to prevLevelA.
   * 
   * @param prevLevelA the prevLevelA to set
   */
  public void setPrevLevelA(int prevLevelA) {
    this.prevLevelA = prevLevelA;
  }

  /**
   * The method return the prevLevelB.
   * 
   * @return the prevLevelB
   */
  public int getPrevLevelB() {
    return prevLevelB;
  }

  /**
   * The method sets the prevLevelB to prevLevelB.
   * 
   * @param prevLevelB the prevLevelB to set
   */
  public void setPrevLevelB(int prevLevelB) {
    this.prevLevelB = prevLevelB;
  }

  /**
   * The method return the first.
   * 
   * @return the first
   */
  public boolean isFirst() {
    return first;
  }

  /**
   * The method sets the first to first.
   * 
   * @param first the first to set
   */
  public void setFirst(boolean first) {
    this.first = first;
  }

  /**
   * Return the boolean.
   * 
   * @return the isLine the boolean.
   */
  public boolean isLine() {
    return isLine;
  }

  /**
   * Set the boolean to isLine.
   * 
   * @param isLine the isLine to set
   */
  public void setLine(boolean isLine) {
    this.isLine = isLine;
  }

  /**
   * The method return the keyValue.
   * 
   * @return the keyValue
   */
  public String getKeyValue() {
    return keyValue;
  }

  /**
   * The method sets the keyValue to keyValue.
   * 
   * @param keyValue the keyValue to set
   */
  public void setKeyValue(String keyValue) {
    this.keyValue = keyValue;
  }

  /**
   * The method return the digits.
   * 
   * @return the digits
   */
  public static int getDigits() {
    return digits;
  }

  /**
   * The method sets the digits to digits.
   * 
   * @param digits the digits to set
   */
  public static void setDigits(int digits) {
    ContourCalculator.digits = digits;
  }

  // public LinkedList<Color> getContoursColors() {
  // return contoursColors;
  // }
  //
  // public void setContoursColors(LinkedList<Color> contoursColors) {
  // this.contoursColors = contoursColors;
  // }
  //
  // public LinkedList<Contour> getContoursMap() {
  // return contoursMap;
  // }
  //
  // public void setContoursMap(LinkedList<Contour> contoursMap) {
  // this.contoursMap = contoursMap;
  // }
  //
  // public String getKeyValue() {
  // return keyValue;
  // }
  //
  // public void setKeyValue(String keyValue) {
  // this.keyValue = keyValue;
  // }
  //
  // public LinkedList<Double> getRespLimits() {
  // return respLimits;
  // }
  //
  // public void setRespLimits(LinkedList<Double> respLimits) {
  // this.respLimits = respLimits;
  // }
  //
  // public static int getDigits() {
  // return digits;
  // }
  //
  // public static void setDigits(int digitsN) {
  // digits = digitsN;
  // }

}
