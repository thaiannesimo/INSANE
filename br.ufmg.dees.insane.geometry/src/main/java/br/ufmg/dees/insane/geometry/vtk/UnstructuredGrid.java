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

package br.ufmg.dees.insane.geometry.vtk;

import java.util.ArrayList;

/**
 * Class that represents the data set of type unstructured grid for VTK file format.
 * @author Kelson Wolff & Roque Pitangueira
 * @since July 2017
 * @see "http://www.vtk.org/"
 */
public class UnstructuredGrid extends VtkTopology {
  
  /**
   * The number of points (nodes) of this unstructured grid class. 
   */
  private int numberOfPoints;
  
  /**
   * The points (nodes) of this unstructured grid class.
   */
  private ArrayList<ArrayList<Double>> points;
  
  /**
   * The number of cells (elements) of this unstructured grid class.
   */
  private int numberOfCells;
  
  /**
   * The total number of integer values required to represent the cell 
   * list of this unstructured grid class.
   */
  private int sizeOfCellList;
  
  /**
   * The cells (elements) of this unstructured grid class.
   */
  private ArrayList<ArrayList<Integer>> cells;
  
  /**
   * The cell types of this unstructured grid class.
   * (VTK_VERTEX, VTK_POLY_VERTEX, VTK_LINE
   * VTK_POLY_LINE, VTK_TRIANGLE, VTK_TRIANGLE_STRIP,
   * VTK_POLYGON, VTK_PIXEL, VTK_QUAD, VTK_TETRA,
   * VTK_VOXEL, VTK_HEXAHEDRON, VTK_WEDGE, VTK_PYRAMID, etc.)
   */
  private ArrayList<Integer> cellTypes;

  /**
   * The constructor of this class.
   */
  public UnstructuredGrid() {
    this.dataSetType = "UNSTRUCTURED_GRID";
    this.numberOfPoints = 0;
    this.points = new ArrayList<ArrayList<Double>>();
    this.numberOfCells = 0;
    this.sizeOfCellList = 0;
    this.cells = new ArrayList<ArrayList<Integer>>();
    this.cellTypes = new ArrayList<Integer>();
  }

  /**
   * Returns the numberOfPoints.
   * @return the numberOfPoints
   */
  public int getNumberOfPoints() {
    return numberOfPoints;
  }

  /**
   * Sets the numberOfPoints.
   * @param numberOfPoints the numberOfPoints to set
   */
  public void setNumberOfPoints(int numberOfPoints) {
    this.numberOfPoints = numberOfPoints;
  }

  /**
   * Returns the points.
   * @return the points
   */
  public ArrayList<ArrayList<Double>> getPoints() {
    return points;
  }

  /**
   * Sets the points.
   * @param points the points to set
   */
  public void setPoints(ArrayList<ArrayList<Double>> points) {
    this.points = points;
  }
  
  /**
   * Adds the provided point to the list of points.
   * @param point The provided point
   */
  public void addPoint(ArrayList<Double> point) {
    this.points.add(point);
  }

  /**
   * Returns the numberOfCells.
   * @return the numberOfCells
   */
  public int getNumberOfCells() {
    return numberOfCells;
  }

  /**
   * Sets the numberOfCells.
   * @param numberOfCells the numberOfCells to set
   */
  public void setNumberOfCells(int numberOfCells) {
    this.numberOfCells = numberOfCells;
  }

  /**
   * Returns the sizeOfCellList. 
   * @return the sizeOfCellList
   */
  public int getSizeOfCellList() {
    return sizeOfCellList;
  }

  /**
   * Sets the sizeOfCellList.
   * @param sizeOfCellList the sizeOfCellList to set
   */
  public void setSizeOfCellList(int sizeOfCellList) {
    this.sizeOfCellList = sizeOfCellList;
  }

  /**
   * Returns the cells.
   * @return the cells
   */
  public ArrayList<ArrayList<Integer>> getCells() {
    return cells;
  }

  /**
   * Sets the cells.
   * @param cells the cells to set
   */
  public void setCells(ArrayList<ArrayList<Integer>> cells) {
    this.cells = cells;
  }
  
  /**
   * Adds the provided cell to the list of cells.
   * @param cell The provided cell
   */
  public void addCell(ArrayList<Integer> cell) {
    this.cells.add(cell);
  }
  
  /**
   * Returns the name of cell type (String) related to the provided cell type number (Integer).
   * @param cellType The cell type number
   * @return The cell type name (String)
   */
  public String getCellType(int cellType) {
    String result = "";

    switch (cellType) {
      case 0:
        result = "VTK_EMPTY_CELL";
        break;
      case 1:
        result = "VTK_VERTEX";
        break;
      case 2:
        result = "VTK_POLY_VERTEX";
        break;
      case 3:
        result = "VTK_LINE";
        break;
      case 4:
        result = "VTK_POLY_LINE";
        break;
      case 5:
        result = "VTK_TRIANGLE";
        break;
      case 6:
        result = "VTK_TRIANGLE_STRIP";
        break;
      case 7:
        result = "VTK_POLYGON";
        break;
      case 8:
        result = "VTK_PIXEL";
        break;
      case 9:
        result = "VTK_QUAD";
        break;
      case 10:
        result = "VTK_TETRA";
        break;
      case 11:
        result = "VTK_VOXEL";
        break;
      case 12:
        result = "VTK_HEXAHEDRON";
        break;
      case 13:
        result = "VTK_WEDGE";
        break;
      case 14:
        result = "VTK_PYRAMID";
        break;
      case 15:
        result = "VTK_PENTAGONAL_PRISM";
        break;
      case 16:
        result = "VTK_HEXAGONAL_PRISM";
        break;
      case 21:
        result = "VTK_QUADRATIC_EDGE";
        break;
      case 22:
        result = "VTK_QUADRATIC_TRIANGLE";
        break;
      case 23:
        result = "VTK_QUADRATIC_QUAD";
        break;
      case 24:
        result = "VTK_QUADRATIC_TETRA";
        break;
      case 25:
        result = "VTK_QUADRATIC_HEXAHEDRON";
        break;
      case 26:
        result = "VTK_QUADRATIC_WEDGE";
        break;
      case 27:
        result = "VTK_QUADRATIC_PYRAMID";
        break;
      case 28:
        result = "VTK_BIQUADRATIC_QUAD";
        break;
      case 29:
        result = "VTK_TRIQUADRATIC_HEXAHEDRON";
        break;
      case 30:
        result = "VTK_QUADRATIC_LINEAR_QUAD";
        break;
      case 31:
        result = "VTK_QUADRATIC_LINEAR_WEDGE";
        break;
      case 32:
        result = "VTK_BIQUADRATIC_QUADRATIC_WEDGE";
        break;
      case 33:
        result = "VTK_BIQUADRATIC_QUADRATIC_HEXAHEDRON";
        break;
      case 34:
        result = "VTK_BIQUADRATIC_TRIANGLE";
        break;
      case 35:
        result = "VTK_CUBIC_LINE";
        break;
      case 36:
        result = "VTK_QUADRATIC_POLYGON";
        break;
      default:
        System.out.println("There is no VTK cell type match for provided cell type number " + cellType);
        break;
    }

    return result;
  }

  /**
   * Returns the cellTypes.
   * @return the cellTypes
   */
  public ArrayList<Integer> getCellTypes() {
    return cellTypes;
  }

  /**
   * Sets the cellTypes.
   * @param cellTypes the cellTypes to set
   */
  public void setCellTypes(ArrayList<Integer> cellTypes) {
    this.cellTypes = cellTypes;
  }
  
  /**
   * Adds the provided cell type to the cell type list.
   * @param cellType The provided cell type.
   */
  public void addCellType(int cellType) {
    this.cellTypes.add(cellType);
  }

  @Override
  public String getDataSetType() {
    
    return null;
  }

  @Override
  public void setDataSetType(String dataSetType) {
    // TODO Auto-generated method stub
    
  }

}
