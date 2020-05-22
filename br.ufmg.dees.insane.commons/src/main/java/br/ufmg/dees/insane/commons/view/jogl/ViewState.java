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

package br.ufmg.dees.insane.commons.view.jogl;

import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.visualizable.AxisVisualizable;
import br.ufmg.dees.insane.commons.visualizable.BoundaryVisualizable;
import br.ufmg.dees.insane.commons.visualizable.CrackPathVisualizable;
import br.ufmg.dees.insane.commons.visualizable.DegenerationVisualizable;
import br.ufmg.dees.insane.commons.visualizable.EdgeStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.GeneralVisualizable;
import br.ufmg.dees.insane.commons.visualizable.LayerVisualizable;
import br.ufmg.dees.insane.commons.visualizable.MaterialsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.PreDisplacementsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ReleasesVisualizable;
import br.ufmg.dees.insane.commons.visualizable.RestraintsStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SelectionVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SteelReinforcingBarsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SpringsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.geometry.geometrictransformations.projections.Axonometric;
import br.ufmg.dees.insane.geometry.geometrictransformations.projections.Projection;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing the state of the view.
 * 
 * @author Penna, Samuel & Pitangueira, Roque & Vilela, Carlos Henrique Belem
 */
public class ViewState implements Serializable {

  private static final long serialVersionUID = 1L;

  // Setting the general visualizables
  private GeneralVisualizable generalVisualizable = new GeneralVisualizable();
  private VertexVisualizable vertexVisualizable = new VertexVisualizable();
  private VertexStateVisualizable vertexStateVisualizable = new VertexStateVisualizable();
  private EdgeVisualizable edgeVisualizable = new EdgeVisualizable();
  private EdgeStateVisualizable edgeStateVisualizable = new EdgeStateVisualizable();
  private SteelReinforcingBarsVisualizable steelReinforcingBarsVisualizable = new SteelReinforcingBarsVisualizable();
  private FaceVisualizable faceVisualizable = new FaceVisualizable();
  private LayerVisualizable layerVisualizable = new LayerVisualizable();
  private FaceStateVisualizable faceStateVisualizable = new FaceStateVisualizable();
  private DegenerationVisualizable degenerationVisualizable = new DegenerationVisualizable();
  private NodalLoadVisualizable nodalLoadVisualizable = new NodalLoadVisualizable();
  private ElementLoadVisualizable elementLoadVisualizable = new ElementLoadVisualizable();
  private ReleasesVisualizable releasesVisualizable = new ReleasesVisualizable();
  private RestraintsVisualizable restraintsVisualizable = new RestraintsVisualizable();
  private RestraintsStateVisualizable restraintsStateVisualizable = new RestraintsStateVisualizable();
  private SpringsVisualizable springsVisualizable = new SpringsVisualizable();
  private PreDisplacementsVisualizable preDisplacementsVisualizable = new PreDisplacementsVisualizable();
  private AxisVisualizable axisVisualizable = new AxisVisualizable();
  private BoundaryVisualizable boundaryVisualizable = new BoundaryVisualizable();
  private SelectionVisualizable selectionVisualizable = new SelectionVisualizable();
  private MaterialsVisualizable materialsVisualizable = new MaterialsVisualizable();
  private CrackPathVisualizable crackPathVisualizable = new CrackPathVisualizable();
  private String path = "";
  private boolean zLocked = true;
  private double z = 0.0;
  private boolean isTranslating;
  private double movX = 0.0;
  private double movY = 0.0;
  private double movZ = 0.0;
  private double translationX = 0.0;
  private double translationY = 0.0;
  private double translationZ = 0.0;
  private Vertex basePoint;

  // The number view precision
  private int precision = 4;

  // The limits of the view
  private double vx = 0;
  private double vy = 0;
  private double vz = 0;
  private double vwidth = 10;
  private double vheight = 10;
  private double vdepth = 10;
  private double[] limits = new double[6];
  private boolean limitsHasChanged = false;
  private ArrayList<double[]> previousLimits = new ArrayList<double[]>();
  private double[] firstLimits = new double[6];
  private boolean lastZoom = false;

  // The limits and increments of the grid
  private double gx = 1;
  private double gy = 1;
  private double gz = 1;
  private double gwidth = 10;
  private double gheight = 10;
  private double gdepth = 10;
  private double gxInc = 2;
  private double gyInc = 2;
  private double gzInc = 2;
  private double[] gridLimits = new double[6];
  private double gridLineWidth = 0.5;

  // The snap, grid and boundary existence
  private boolean snap = true;
  private boolean grid = true;
  private boolean distort = true;
  private boolean boundary = false;

  private double boundaryLineWidth = 1.0;

  // The current geometric transformation
  private GeometricTransformation geoTransform;
  private Projection projection = new Axonometric(0, 0);
  private double angleStep = 5;

  // The view background color
  private Color bgcolor = Color.BLACK;

  // The grid and boundary color
  private Color gridColor = new Color(200, 200, 200);
  private Color boundaryColor = gridColor;

  // The position of Axis XYZ and its properties
  private Boolean axisAtBarycenter;
  private double axisMarkSize;
  private double axisXPosition;
  private double axisYPosition;
  private double axisZPosition;

  // The perspectives and projections
  private boolean isXy = false;
  private boolean isYz = false;
  private boolean isXz = false;
  private boolean isPerspective = false;
  private boolean isPerspSe = false;
  private boolean isPerspSw = false;

  private boolean isInAction = false;
  private boolean isLighting = false;
  private boolean isPerspectiveOn = false;

  /**
   * The constructor default.
   */
  public ViewState() {
    geoTransform = new GeometricTransformation();
    geoTransform.addTransformation(projection);
  }

  /**
   * Returns Path.
   * @return String
   */
  public String getPath() {
    return path;
  }

  /**
   * Sets Path.
   * @param path path.
   */
  public void setPath(String path) {
    this.path = path;
  }

  /**
   * Sets Precision.
   * @param i the precision to set
   */
  public void setPrecision(int i) {
    precision = i;
  }

  /**
   * Returns Precision..
   * @return Precision.
   */
  public int getPrecision() {
    return precision;
  }

  /**
   * Set the limits of drawing area.
   * @param oX origin x.
   * @param oY origin y
   * @param oZ origin z
   * @param width drawing area length x
   * @param height drawing area length y
   * @param depth drawing area length x
   */
  public void setLimits(double oX, double oY, double oZ, double width, double height, double depth) {
    vx = oX;
    vy = oY;
    vz = oZ;
    vwidth = width;
    vheight = height;
    vdepth = depth;
    limits[0] = oX;
    limits[1] = oY;
    limits[2] = oZ;
    limits[3] = width;
    limits[4] = height;
    limits[5] = depth;
  }

  /**
   * Set the limits of drawing area.
   * @param width drawing area length x
   * @param height drawing area length y
   * @param depth drawing area length x
   */
  public void setLimits(double width, double height, double depth) {
    vwidth = width;
    vheight = height;
    vdepth = depth;
    vx = 0.0;
    vy = 0.0;
    vz = 0.0;
    limits[0] = vx;
    limits[1] = vy;
    limits[2] = vz;
    limits[3] = width;
    limits[4] = height;
    limits[5] = depth;
  }

  /**
   * Set Limits.
   * @param limits the limits
   */
  public void setLimits(double[] limits) {
    vx = limits[0];
    vy = limits[1];
    vz = limits[2];
    vwidth = limits[3];
    vheight = limits[4];
    vdepth = limits[5];
    this.limits = limits;
  }

  /**
   * Return the limits.
   * @return limits.
   */
  public double[] getLimits() {
    return limits;
  }

  /**
   * Sets CurrentZoom.
   * @param lim CurrentZoom
   */
  public void setCurrentZoom(Rectangle2D lim) {
  }

  /**
   * Returns CurrentZoom.
   * @return zoom
   */
  public Rectangle2D.Double getCurrentZoom() {
    return null;
  }

  /**
   * Sets Grid.
   * @param isOn isOn.
   */
  public void setGrid(boolean isOn) {
    grid = isOn;
  }

  /**
   * Returns Grid.
   * @return true or false
   */
  public boolean isGridOn() {
    return grid;
  }

  /**
   * Sets Boundary.
   * @param isOn The boundary to set
   */
  public void setBoundary(boolean isOn) {
    boundary = isOn;
  }

  /**
   * Returns Boundary.
   * @return true or false
   */
  public boolean isBoundaryOn() {
    return boundary;
  }

  /**
   * Sets the grid limits.
   * @param limits lim
   */
  public void setGridLimits(double[] limits) {
    gx = limits[0];
    gy = limits[1];
    gz = limits[2];
    gwidth = limits[3];
    gheight = limits[4];
    gdepth = limits[5];
    gridLimits = limits;
  }

  /**
   * Sets the grid limits.
   * @param gx gx.
   * @param gy gy
   * @param gz gz
   * @param gw width
   * @param gh height
   * @param gd depth
   */
  public void setGridLimits(double gx, double gy, double gz, double gw, double gh, double gd) {
    this.gx = limits[0];
    this.gy = limits[1];
    this.gz = limits[2];
    this.gwidth = gw;
    this.gheight = gh;
    this.gdepth = gd;
    gridLimits[0] = gx;
    gridLimits[1] = gy;
    gridLimits[2] = gz;
    gridLimits[3] = gw;
    gridLimits[4] = gh;
    gridLimits[5] = gd;

  }

  /**
   * Returns the grid limits.
   * @return the grid limits
   */
  public double[] getGridLimits() {
    return gridLimits;
  }

  /**
   * Sets the grid increments.
   * @param x increment x.
   * @param y increment y.
   * @param z increment z.
   */
  public void setGridIncrements(double x, double y, double z) {
    gxInc = x;
    gyInc = y;
    gzInc = z;
  }

  /**
   * Returns x increment.
   * @return x increment
   */
  public double getGridXInc() {
    return gxInc;
  }

  /**
   * Returns y increment.
   * @return y increment.
   */
  public double getGridYInc() {
    return gyInc;
  }

  /**
   * Returns z increment.
   * @return z increment
   */
  public double getGridZInc() {
    return gzInc;
  }

  /**
   * Returns x origin.
   * @return x origin
   */
  public double getGridXOrigin() {
    return gx;
  }

  /**
   * Returns y origin.
   * @return y origin
   */
  public double getGridYOrigin() {
    return gy;
  }

  /**
   * Returns z origin.
   * @return z origin
   */
  public double getGridZOrigin() {
    return gz;
  }

  /**
   * Returns GridWidth.
   * @return GridWidth
   */
  public double getGridWidth() {
    return gwidth;
  }

  /**
   * Returns GridHeight.
   * @return GridHeight
   */
  public double getGridHeight() {
    return gheight;
  }

  /**
   * Returns GridZDepth.
   * @return GridZDepth
   */
  public double getGridZDepth() {
    return gdepth;
  }

  /**
   * Sets Snap.
   * @param b is on/off
   */
  public void setSnap(boolean b) {
    snap = b;
  }

  /**
   * Returns Snap.
   * @return true or false.
   */
  public boolean isSnapOn() {
    return snap;
  }

  /**
   * Returns Distort.
   * @return true or false
   */
  public boolean isDistort() {
    return distort;
  }

  /**
   * Sets Distort.
   * @param distort is on/off
   */
  public void setDistort(boolean distort) {
    this.distort = distort;
  }

  /**
   * Returns the limitsHasChanged.
   * @return the limitsHasChanged
   */
  public boolean isLimitsHasChanged() {
    return limitsHasChanged;
  }

  /**
   * Sets the limitsHasChanged.
   * @param limitsHasChanged the limitsHasChanged to set
   */
  public void setLimitsHasChanged(boolean limitsHasChanged) {
    this.limitsHasChanged = limitsHasChanged;
  }

  /**
   * Returns the width.
   * @return the width
   */
  public double getWidth() {
    return vwidth;
  }

  /**
   * Sets the width.
   * @param vwidth the vwidth to set
   */
  public void setWidth(double vwidth) {
    this.vwidth = vwidth;
  }

  /**
   * Returns the height.
   * @return the height
   */
  public double getHeight() {
    return vheight;
  }

  /**
   * Sets the height.
   * @param vheight the height to set
   */
  public void setHeight(double vheight) {
    this.vheight = vheight;
  }

  /**
   * Returns the depth.
   * @return the depth
   */
  public double getDepth() {
    return vdepth;
  }

  /**
   * Sets the depth.
   * @param vdepth the depth to set
   */
  public void setDepth(double vdepth) {
    this.vdepth = vdepth;
  }

  /**
   * Returns the generalVisualizable.
   * @return the generalVisualizable
   */
  public GeneralVisualizable getGeneralVisualizable() {
    return generalVisualizable;
  }

  /**
   * Sets the generalVisualizable.
   * @param generalVisualizable the generalVisualizable to set
   */
  public void setGeneralVisualizable(GeneralVisualizable generalVisualizable) {
    this.generalVisualizable = generalVisualizable;
  }

  /**
   * Returns the vertexVisualizable.
   * @return the vertexVisualizable
   */
  public VertexVisualizable getVertexVisualizable() {
    return vertexVisualizable;
  }

  /**
   * Sets the vertexVisualizable.
   * @param vertexVisualizable the vertexVisualizable to set
   */
  public void setVertexVisualizable(VertexVisualizable vertexVisualizable) {
    this.vertexVisualizable = vertexVisualizable;
  }

  /**
   * Returns the vertexStateVisualizable.
   * @return the vertexStateVisualizable
   */
  public VertexStateVisualizable getVertexStateVisualizable() {
    return vertexStateVisualizable;
  }

  /**
   * Sets the vertexStateVisualizable.
   * @param vertexStateVisualizable the vertexStateVisualizable to set
   */
  public void setVertexStateVisualizable(VertexStateVisualizable vertexStateVisualizable) {
    this.vertexStateVisualizable = vertexStateVisualizable;
  }

  /**
   * Returns the edgeVisualizable.
   * @return the edgeVisualizable
   */
  public EdgeVisualizable getEdgeVisualizable() {
    return edgeVisualizable;
  }

  /**
   * Sets the edgeVisualizable.
   * @param edgeVisualizable the edgeVisualizable to set
   */
  public void setEdgeVisualizable(EdgeVisualizable edgeVisualizable) {
    this.edgeVisualizable = edgeVisualizable;
  }

  /**
   * Returns the edgeStateVisualizable.
   * @return the edgeStateVisualizable
   */
  public EdgeStateVisualizable getEdgeStateVisualizable() {
    return edgeStateVisualizable;
  }

  /**
   * Sets the edgeStateVisualizable.
   * @param edgeStateVisualizable the edgeStateVisualizable to set
   */
  public void setEdgeStateVisualizable(EdgeStateVisualizable edgeStateVisualizable) {
    this.edgeStateVisualizable = edgeStateVisualizable;
  }

  /**
<<<<<<< HEAD
   * Returns the faceVisualizable.
=======
   * @return the steelReinforcingBarsVisualizable
   */
  public SteelReinforcingBarsVisualizable getSteelReinforcingBarsVisualizable() {
    return steelReinforcingBarsVisualizable;
  }
  
  /**
   * @param steelReinforcingBarsVisualizable the steelReinforcingBarsVisualizable to set
   */
  public void setSteelReinforcingBarsVisualizable(SteelReinforcingBarsVisualizable steelReinforcingBarsVisualizable) {
    this.steelReinforcingBarsVisualizable = steelReinforcingBarsVisualizable;
  }
  
  /**
>>>>>>> refs/remotes/origin/GFEM_CracksPropagation_Thaianne
   * @return the faceVisualizable
   */
  public FaceVisualizable getFaceVisualizable() {
    return faceVisualizable;
  }

  /**
   * Sets the faceVisualizable.
   * @param faceVisualizable the faceVisualizable to set
   */
  public void setFaceVisualizable(FaceVisualizable faceVisualizable) {
    this.faceVisualizable = faceVisualizable;
  }

  /**
   * Returns the faceStateVisualizable.
   * @return the faceStateVisualizable
   */
  public FaceStateVisualizable getFaceStateVisualizable() {
    return faceStateVisualizable;
  }

  /**
   * Sets the faceStateVisualizable.
   * @param faceStateVisualizable the faceStateVisualizable to set
   */
  public void setFaceStateVisualizable(FaceStateVisualizable faceStateVisualizable) {
    this.faceStateVisualizable = faceStateVisualizable;
  }

  /**
   * Returns the degenerationVisualizable.
   * @return the degenerationVisualizable
   */
  public DegenerationVisualizable getDegenerationVisualizable() {
    return degenerationVisualizable;
  }

  /**
   * Sets the degenerationVisualizable.
   * @param degenerationVisualizable the degenerationVisualizable to set
   */
  public void setDegenerationVisualizable(DegenerationVisualizable degenerationVisualizable) {
    this.degenerationVisualizable = degenerationVisualizable;
  }

  /**
   * Returns the nodalLoadVisualizable.
   * @return the nodalLoadVisualizable
   */
  public NodalLoadVisualizable getNodalLoadVisualizable() {
    return nodalLoadVisualizable;
  }

  /**
   * Sets the nodalLoadVisualizable.
   * @param nodalLoadVisualizable the nodalLoadVisualizable to set
   */
  public void setNodalLoadVisualizable(NodalLoadVisualizable nodalLoadVisualizable) {
    this.nodalLoadVisualizable = nodalLoadVisualizable;
  }

  /**
   * Returns the elementLoadVisualizable.
   * @return the elementLoadVisualizable
   */
  public ElementLoadVisualizable getElementLoadVisualizable() {
    return elementLoadVisualizable;
  }

  /**
   * Sets the elementLoadVisualizable.
   * @param elementLoadVisualizable the elementLoadVisualizable to set
   */
  public void setElementLoadVisualizable(ElementLoadVisualizable elementLoadVisualizable) {
    this.elementLoadVisualizable = elementLoadVisualizable;
  }

  /**
   * Returns the restraintsVisualizable.
   * @return the restraintsVisualizable
   */
  public RestraintsVisualizable getRestraintsVisualizable() {
    return restraintsVisualizable;
  }

  /**
   * Sets the restraintsVisualizable.
   * @param restraintsVisualizable the restraintsVisualizable to set
   */
  public void setRestraintsVisualizable(RestraintsVisualizable restraintsVisualizable) {
    this.restraintsVisualizable = restraintsVisualizable;
  }

  /**
   * Returns the springsVisualizable.
   * @return the springsVisualizable
   */
  public SpringsVisualizable getSpringsVisualizable() {
    return springsVisualizable;
  }

  /**
   * Sets the springsVisualizable.
   * @param springsVisualizable the springsVisualizable to set
   */
  public void setSpringsVisualizable(SpringsVisualizable springsVisualizable) {
    this.springsVisualizable = springsVisualizable;
  }

  /**
   * Returns the axisVisualizable.
   * @return the axisVisualizable
   */
  public AxisVisualizable getAxisVisualizable() {
    return axisVisualizable;
  }

  /**
   * Sets the axisVisualizable.
   * @param axisVisualizable the axisVisualizable to set
   */
  public void setAxisVisualizable(AxisVisualizable axisVisualizable) {
    this.axisVisualizable = axisVisualizable;
  }

  /**
   * Returns the boundaryVisualizable.
   * @return the boundaryVisualizable
   */
  public BoundaryVisualizable getBoundaryVisualizable() {
    return boundaryVisualizable;
  }

  /**
   * Sets the boundaryVisualizable.
   * @param boundaryVisualizable the boundaryVisualizable to set
   */
  public void setBoundaryVisualizable(BoundaryVisualizable boundaryVisualizable) {
    this.boundaryVisualizable = boundaryVisualizable;
  }

  /**
   * Returns the releasesVisualizable.
   * @return the releasesVisualizable
   */
  public ReleasesVisualizable getReleasesVisualizable() {
    return releasesVisualizable;
  }

  /**
   * Sets the releasesVisualizable.
   * @param releasesVisualizable the releasesVisualizable to set
   */
  public void setReleasesVisualizable(ReleasesVisualizable releasesVisualizable) {
    this.releasesVisualizable = releasesVisualizable;
  }

  /**
   * Returns the preDisplacementsVisualizable.
   * @return the preDisplacementsVisualizable
   */
  public PreDisplacementsVisualizable getPreDisplacementsVisualizable() {
    return preDisplacementsVisualizable;
  }

  /**
   * Sets the preDisplacementsVisualizable.
   * @param preDisplacementsVisualizable the preDisplacementsVisualizable to set
   */
  public void setPreDisplacementsVisualizable(PreDisplacementsVisualizable preDisplacementsVisualizable) {
    this.preDisplacementsVisualizable = preDisplacementsVisualizable;
  }

  /**
   * Return the bgcolor.
   * @return the bgcolor
   */
  public Color getBgcolor() {
    return bgcolor;
  }

  /**
   * Sets the bgcolor.
   * @param bgcolor the bgcolor to set
   */
  public void setBgcolor(Color bgcolor) {
    this.bgcolor = bgcolor;
  }

  /**
   * Returns the boundaryColor.
   * @return the boundaryColor
   */
  public Color getBoundaryColor() {
    return boundaryColor;
  }

  /**
   * Sets the boundaryColor.
   * @param boundaryColor the boundaryColor to set
   */
  public void setBoundaryColor(Color boundaryColor) {
    this.boundaryColor = boundaryColor;
  }

  /**
   * Returns the gridLineWidth.
   * @return the gridLineWidth
   */
  public double getGridLineWidth() {
    return gridLineWidth;
  }

  /**
   * Sets the gridLineWidth.
   * @param gridLineWidth the gridLineWidth to set
   */
  public void setGridLineWidth(double gridLineWidth) {
    this.gridLineWidth = gridLineWidth;
  }

  /**
   * Returns the boundaryLineWidth.
   * @return the boundaryLineWidth
   */
  public double getBoundaryLineWidth() {
    return boundaryLineWidth;
  }

  /**
   * Sets the boundaryLineWidth.
   * @param boundaryLineWidth the boundaryLineWidth to set
   */
  public void setBoundaryLineWidth(double boundaryLineWidth) {
    this.boundaryLineWidth = boundaryLineWidth;
  }

  /**
   * Returns the gridColor.
   * @return the gridColor
   */
  public Color getGridColor() {
    return gridColor;
  }

  /**
   * Sets the gridColor.
   * @param gridColor the gridColor to set
   */
  public void setGridColor(Color gridColor) {
    this.gridColor = gridColor;
  }

  /**
   * Return the isTranslating.
   * @return the isTranslating
   */
  public boolean isTranslating() {
    return isTranslating;
  }

  /**
   * Sets the isTranslating.
   * @param isTranslating the isTranslating to set
   */
  public void setTranslating(boolean isTranslating) {
    this.isTranslating = isTranslating;
  }

  /**
   * Returns the movX.
   * @return the movX
   */
  public double getMovX() {
    return movX;
  }

  /**
   * Sets the movX.
   * @param movX the movX to set
   */
  public void setMovX(double movX) {
    this.movX = movX;
  }

  /**
   * Returns the movY.
   * @return the movY
   */
  public double getMovY() {
    return movY;
  }

  /**
   * Sets the movY.
   * @param movY the movY to set
   */
  public void setMovY(double movY) {
    this.movY = movY;
  }

  /**
   * Returns the movZ.
   * @return the movZ
   */
  public double getMovZ() {
    return movZ;
  }

  /**
   * Sets the movZ.
   * @param movZ the movZ to set
   */
  public void setMovZ(double movZ) {
    this.movZ = movZ;
  }

  /**
   * Return the boolean.
   * @return the isInAction the boolean.
   */
  public boolean isInAction() {
    return isInAction;
  }

  /**
   * Set the boolean to isInAction.
   * @param isInAction the isInAction to set
   */
  public void setInAction(boolean isInAction) {
    this.isInAction = isInAction;
  }

  /**
   * Return the GeometricTransformation.
   * @return the geoTransform the GeometricTransformation.
   */
  public GeometricTransformation getGeoTransform() {
    return geoTransform;
  }

  /**
   * Set the GeometricTransformation to geoTransform.
   * @param geoTransform the geoTransform to set
   */
  public void setGeoTransform(GeometricTransformation geoTransform) {
    this.geoTransform = geoTransform;
  }

  /**
   * Return the Projection.
   * @return the projection the Projection.
   */
  public Projection getProjection() {
    return projection;
  }

  /**
   * Set the Projection to projection.
   * @param projection the projection to set
   */
  public void setProjection(Projection projection) {
    this.projection = projection;
  }

  /**
   * Return the double.
   * @return the angleStep the double.
   */
  public double getAngleStep() {
    return angleStep;
  }

  /**
   * Set the double to angleStep.
   * @param angleStep the angleStep to set
   */
  public void setAngleStep(double angleStep) {
    this.angleStep = angleStep;
  }

  /**
   * Return the boolean.
   * @return the isLighting the boolean.
   */
  public boolean isLighting() {
    return isLighting;
  }

  /**
   * Set the boolean to isLighting.
   * @param isLighting the isLighting to set
   */
  public void setLighting(boolean isLighting) {
    this.isLighting = isLighting;
  }

  /**
   * Returns if perspective is on or off.
   * @return if perspective is on or off
   */
  public boolean isPerspectiveOn() {
    return isPerspectiveOn;
  }

  /**
   * Sets if perspective is on or off.
   * @param isPerspectiveOn true or false
   */
  public void setPerspectiveOn(boolean isPerspectiveOn) {
    this.isPerspectiveOn = isPerspectiveOn;
  }

  /**
   * Return the SelectionVisualizable.
   * @return the selectionVisualizable the SelectionVisualizable.
   */
  public SelectionVisualizable getSelectionVisualizable() {
    return selectionVisualizable;
  }

  /**
   * Set the SelectionVisualizable to selectionVisualizable.
   * @param selectionVisualizable the selectionVisualizable to set
   */
  public void setSelectionVisualizable(SelectionVisualizable selectionVisualizable) {
    this.selectionVisualizable = selectionVisualizable;
  }

  /**
   * Returns the previousLimits.
   * @return the previousLimits
   */
  public ArrayList<double[]> getPreviousLimits() {
    return previousLimits;
  }

  /**
   * Sets the previousLimits.
   * @param previousLimits the previousLimits to set
   */
  public void setPreviousLimits(ArrayList<double[]> previousLimits) {
    this.previousLimits = previousLimits;
  }

  /**
   * Returns the lastZoom.
   * @return the lastZoom
   */
  public boolean isLastZoom() {
    return lastZoom;
  }

  /**
   * Sets the lastZoom.
   * @param lastZoom the lastZoom to set
   */
  public void setLastZoom(boolean lastZoom) {
    this.lastZoom = lastZoom;
  }

  /**
   * Returns the BasePoint.
   * @return the BasePoint
   */
  public Vertex getBasePoint() {
    return basePoint;
  }

  /**
   * Sets the BasePoint.
   * @param basePoint the central point to set
   */
  public void setBasePoint(Vertex basePoint) {
    this.basePoint = basePoint;
  }

  /**
   * Returns the firstLimits.
   * @return the firstLimits
   */
  public double[] getFirstLimits() {
    return firstLimits;
  }

  /**
   * Sets the firstLimits.
   * @param firstLimits the firstLimits to set
   */
  public void setFirstLimits(double[] firstLimits) {
    this.firstLimits[0] = firstLimits[0];
    this.firstLimits[1] = firstLimits[1];
    this.firstLimits[2] = firstLimits[2];
    this.firstLimits[3] = firstLimits[3];
    this.firstLimits[4] = firstLimits[4];
    this.firstLimits[5] = firstLimits[5];
  }

  /**
   * Returns the zLocked.
   * @return the zLocked
   */
  public boolean isZLocked() {
    return zLocked;
  }

  /**
   * Sets the zLocked.
   * @param locked the zLocked to set
   */
  public void setZLocked(boolean locked) {
    zLocked = locked;
  }

  /**
   * Returns the z.
   * @return the z
   */
  public double getZ() {
    return z;
  }

  /**
   * Sets the z.
   * @param z the z to set
   */
  public void setZ(double z) {
    this.z = z;
  }

  /**
   * Return the isXY.
   * @return the isXY
   */
  public boolean isXy() {
    return isXy;
  }

  /**
   * Sets true.
   */
  public void setXy() {
    this.isXy = true;
    this.isXz = false;
    this.isYz = false;
    this.isPerspective = false;
    this.isPerspSe = false;
    this.isPerspSw = false;
  }

  /**
   * Return the isYZ.
   * @return the isYZ
   */
  public boolean isYz() {
    return isYz;
  }

  /**
   * Sets true.
   */
  public void setYz() {
    this.isYz = true;
    this.isXy = false;
    this.isXz = false;
    this.isPerspective = false;
    this.isPerspSe = false;
    this.isPerspSw = false;
  }

  /**
   * Return the isXZ.
   * @return the isXZ
   */
  public boolean isXz() {
    return isXz;
  }

  /**
   * Sets true.
   */
  public void setXz() {
    this.isXz = true;
    this.isXy = false;
    this.isYz = false;
    this.isPerspective = false;
    this.isPerspSe = false;
    this.isPerspSw = false;
  }

  /**
   * Return the isPerspective.
   * @return the isPerspective
   */
  public boolean isPerspective() {
    return isPerspective;
  }

  /**
   * Sets true.
   */
  public void setPerspective() {
    this.isXy = false;
    this.isXz = false;
    this.isYz = false;
    this.isPerspective = true;
    this.isPerspSe = false;
    this.isPerspSw = false;
  }

  /**
   * Return the isPerspSE.
   * @return the isPerspSE
   */
  public boolean isPerspSe() {
    return isPerspSe;
  }

  /**
   * Sets true.
   */
  public void setPerspSe() {
    this.isXy = false;
    this.isXz = false;
    this.isYz = false;
    this.isPerspective = false;
    this.isPerspSe = true;
    this.isPerspSw = false;
  }

  /**
   * Return the isPerspSW.
   * @return the isPerspSW
   */
  public boolean isPerspSw() {
    return isPerspSw;
  }

  /**
   * Sets true.
   */
  public void setPerspSw() {
    this.isXy = false;
    this.isXz = false;
    this.isYz = false;
    this.isPerspective = false;
    this.isPerspSe = false;
    this.isPerspSw = true;
  }

  /**
   * Sets isXY, isXY, isYZ, isPerspective, isPerspSE, and isPerspSW false.
   */
  public void setNormal() {
    this.isXy = false;
    this.isXz = false;
    this.isYz = false;
    this.isPerspective = false;
    this.isPerspSe = false;
    this.isPerspSw = false;
  }

  /**
   * Returns axisAtBarycenter.
   * @return axisAtBarycenter
   */
  public Boolean getAxisAtBarycenter() {
    return axisAtBarycenter;
  }

  /**
   * Sets axisAtBarycenter.
   * @param axisAtBarycenter axisAtBarycenter
   */
  public void setAxisAtBarycenter(Boolean axisAtBarycenter) {
    this.axisAtBarycenter = axisAtBarycenter;
  }

  /**
   * Returns axisXPosition.
   * @return axisXPosition
   */
  public double getAxisXPosition() {
    return axisXPosition;
  }

  /**
   * Sets axisXPosition.
   * @param axisXPosition axisXPosition
   */
  public void setAxisXPosition(double axisXPosition) {
    this.axisXPosition = axisXPosition;
  }

  /**
   * Returns axisYPosition.
   * @return axisYPosition
   */
  public double getAxisYPosition() {
    return axisYPosition;
  }

  /**
   * Sets axisYPosition.
   * @param axisYPosition axisYPosition
   */
  public void setAxisYPosition(double axisYPosition) {
    this.axisYPosition = axisYPosition;
  }

  /**
   * Returns axisZPosition.
   * @return axisZPosition
   */
  public double getAxisZPosition() {
    return axisZPosition;
  }

  /**
   * Sets axisZPosition.
   * @param axisZPosition axisZPosition
   */
  public void setAxisZPosition(double axisZPosition) {
    this.axisZPosition = axisZPosition;
  }

  /**
   * Returns axisMarkSize.
   * @return axisMarkSize
   */
  public double getAxisMarkSize() {
    return axisMarkSize;
  }

  /**
   * Sets axisMarkSize.
   * @param axisMarkSize axisMarkSize
   */
  public void setAxisMarkSize(double axisMarkSize) {
    this.axisMarkSize = axisMarkSize;
  }

  /**
   * Returns the restraintsStateVisualizable.
   * @return the restraintsStateVisualizable
   */
  public RestraintsStateVisualizable getRestraintsStateVisualizable() {
    return restraintsStateVisualizable;
  }

  /**
   * Sets the restraintsStateVisualizable.
   * @param restraintsStateVisualizable the restraintsStateVisualizable to set
   */
  public void setRestraintsStateVisualizable(RestraintsStateVisualizable restraintsStateVisualizable) {
    this.restraintsStateVisualizable = restraintsStateVisualizable;
  }

  /**
   * Returns the translationX.
   * @return the translationX
   */
  public double getTranslationX() {
    return translationX;
  }

  /**
   * Sets the translationX.
   * @param translationX the translationX to set
   */
  public void setTranslationX(double translationX) {
    this.translationX = translationX;
  }

  /**
   * Returns the translationY.
   * @return the translationY
   */
  public double getTranslationY() {
    return translationY;
  }

  /**
   * Sets the translationY.
   * @param translationY the translationY to set
   */
  public void setTranslationY(double translationY) {
    this.translationY = translationY;
  }

  /**
   * Returns the translationZ.
   * @return the translationZ
   */
  public double getTranslationZ() {
    return translationZ;
  }

  /**
   * Sets the translationZ.
   * @param translationZ the translationZ to set
   */
  public void setTranslationZ(double translationZ) {
    this.translationZ = translationZ;
  }

  /**
   * Return the MaterialsVisualizable.
   * @return the materialsVisualizable the MaterialsVisualizable.
   */
  public MaterialsVisualizable getMaterialsVisualizable() {
    return materialsVisualizable;
  }

  /**
   * Set the MaterialsVisualizable to materialsVisualizable.
   * @param materialsVisualizable the materialsVisualizable to set
   */
  public void setMaterialsVisualizable(MaterialsVisualizable materialsVisualizable) {
    this.materialsVisualizable = materialsVisualizable;
  }

  /**
   * getLayerVisualizable.
   * @return layer visualizable.
   */
  public LayerVisualizable getLayerVisualizable() {
    return layerVisualizable;
  }

  /**
   * setLayerVisualizable.
   * @param layerVisualizable the layer visualizable.
   */
  public void setLayerVisualizable(LayerVisualizable layerVisualizable) {
    this.layerVisualizable = layerVisualizable;
  }

  /**
   * Returns the crackPathVisualizable.
   * @return the crackPathVisualizable
   */
  public CrackPathVisualizable getCrackPathVisualizable() {
    return crackPathVisualizable;
  }

  /**
   * Sets the crackPathVisualizable.
   * @param crackPathVisualizable the crackPathVisualizable to set
   */
  public void setCrackPathVisualizable(CrackPathVisualizable crackPathVisualizable) {
    this.crackPathVisualizable = crackPathVisualizable;
  }

}