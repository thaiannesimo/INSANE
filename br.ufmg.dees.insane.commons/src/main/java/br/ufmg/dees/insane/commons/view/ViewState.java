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
package br.ufmg.dees.insane.commons.view;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;

import br.ufmg.dees.insane.commons.visualizable.AxisVisualizable;
import br.ufmg.dees.insane.commons.visualizable.BoundaryVisualizable;
import br.ufmg.dees.insane.commons.visualizable.DegenerationVisualizable;
import br.ufmg.dees.insane.commons.visualizable.EdgeStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.GeneralVisualizable;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.RestraintsStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.Projection;

/**
 * A class representing the state of the view.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Samuel Penna
 * @since April 2005
 */
public class ViewState implements Serializable {

	private static final long serialVersionUID = 1L;

	private GeneralVisualizable generalVisualizable = new GeneralVisualizable();
	private VertexVisualizable vertexVisualizable = new VertexVisualizable();
	private VertexStateVisualizable vertexStateVisualizable = new VertexStateVisualizable();
	private EdgeVisualizable edgeVisualizable = new EdgeVisualizable();
	private EdgeStateVisualizable edgeStateVisualizable = new EdgeStateVisualizable();
	private FaceVisualizable faceVisualizable = new FaceVisualizable();
	private FaceStateVisualizable faceStateVisualizable = new FaceStateVisualizable();
	private DegenerationVisualizable degenerationVisualizable = new DegenerationVisualizable();
	private NodalLoadVisualizable nodalLoadVisualizable = new NodalLoadVisualizable();
	private ElementLoadVisualizable elementLoadVisualizable = new ElementLoadVisualizable();
	private RestraintsVisualizable restraintsVisualizable = new RestraintsVisualizable();
	private RestraintsStateVisualizable restraintsStateVisualizable = new RestraintsStateVisualizable();
	private AxisVisualizable axisVisualizable = new AxisVisualizable();
	private BoundaryVisualizable boundaryVisualizable = new BoundaryVisualizable();

	// the model file path
	private transient String path = new String();
	private String name = new String("untitled.isn");

	// The number view precision
	private int precision = 2;

	// Set Initial Limits
	private static Rectangle2D.Double initialLimits = new Rectangle2D.Double();

	// The limits of the view
	private double vx = 0;
	private double vy = 0;
	private double vwidth = 10;
	private double vheight = 10;

	// The Current zoom of the view
	private double zx = 0;
	private double zy = 0;
	private double zwidth = 10;
	private double zheight = 10;

	// The limits and increments of the grid
	private static double gx = 1;
	private static double gy = 1;
	private static double gwidth = 10;
	private static double gheight = 10;
	private static double gxInc = 2;
	private static double gyInc = 2;
	private static double gridLineWidth = 0.5;

	// The snap, grid and boundary existence
	private boolean snap = true;
	private boolean grid = true;
	private boolean distort = true;
	private boolean boundary = false;

	private double boundaryLineWidth = 1.0;

	// The view background color
	private static Color bgcolor;

	// The grid and boundary color
	private static Color gridColor;
	private static Color boundaryColor = gridColor;

	// The current geometric transformation
	private GeometricTransformation geoTransform;
	private Projection projection = new Axonometric(0, 0);
	private double angleStep = 5;

	// The position of Axis XYZ and its properties
	private Boolean axisAtBaricenter;
	private double axisMarkSize;
	private double axisXPosition;
	private double axisYPosition;
	private double axisZPosition;

	private boolean isInAction = false;

	/**
	 * Constructor.
	 */
	public ViewState() {
		geoTransform = new GeometricTransformation();
		geoTransform.addTransformation(projection);
	}

	public void init() {
		this.setBgcolor(Color.BLACK);
		this.setGridColor(Color.WHITE);
		this.setGridIncrements(1.0, 1.0);
		Rectangle2D.Double limitsIni = new Rectangle2D.Double(0.0, 0.0, 15.0, 15.0);
		this.setLimits(limitsIni);
		this.setInitialLimits(limitsIni);
		this.setAxisMarkSize(0.5);
		this.setAxisAtBaricenter(true);
		this.setAxisXPosition(0.0);
		this.setAxisYPosition(0.0);
		this.setAxisZPosition(0.0);
	}
	
	/**
	 * Sets path.
	 * 
	 * @param s
	 *            path
	 */
	public void setPath(String s) {
		path = s;
	}

	/**
	 * Returns path.
	 * @return path
	 */
	public String getPath() {
		return path;
	}

	/**
	 * Sets precision.
	 * @param i precision
	 */
	public void setPrecision(int i) {
		precision = i;
	}

	/**
	 * Returns precision.
	 * @return precision
	 */
	public int getPrecision() {
		return precision;
	}

	/**
	 * Set limits.
	 * @param lim limits
	 */
	public void setLimits(Rectangle2D lim) {
		Rectangle2D.Double limits = new Rectangle2D.Double();
		limits.setRect(lim);
		vx = limits.x;
		vy = limits.y;
		vwidth = limits.width;
		vheight = limits.height;
	}

	/**
	 * Sets limits.
	 * @param x x limit
	 * @param y y limit
	 */
	public void setLimits(double x, double y) {
		this.vx = 0.0;
		this.vy = 0.0;
		vwidth = x;
		vheight = y;
	}

	/**
	 * Returns limits.
	 * @return limits
	 */
	public Rectangle2D.Double getLimits() {
		Rectangle2D.Double limits = new Rectangle2D.Double();
		limits.x = vx;
		limits.y = vy;
		limits.width = vwidth;
		limits.height = vheight;
		return limits;
	}

	/**
	 * Sets current zoom.
	 * @param lim zoom limits
	 */
	public void setCurrentZoom(Rectangle2D lim) {
		Rectangle2D.Double limits = new Rectangle2D.Double();
		limits.setRect(lim);
		zx = limits.x;
		zy = limits.y;
		zwidth = limits.width;
		zheight = limits.height;
	}

	/**
	 * Return current zoom.
	 * @return current zoom
	 */
	public Rectangle2D.Double getCurrentZoom() {
		Rectangle2D.Double limits = new Rectangle2D.Double();
		limits.x = zx;
		limits.y = zy;
		limits.width = zwidth;
		limits.height = zheight;
		return limits;
	}

	/**
	 * Sets grid.
	 * @param isOn if grid is on
	 */
	public void setGrid(boolean isOn) {
		grid = isOn;
	}

	/**
	 * Returns if grid is on.
	 * @return if grid is on
	 */
	public boolean isGridOn() {
		return grid;
	}

	/**
	 * Sets boundary.
	 * @param isOn The boundary to set.
	 */
	public void setBoundary(boolean isOn) {
		boundary = isOn;
	}

	/**
	 * Returns if boundary is on.
	 * @return if boundary is on
	 */
	public boolean isBoundaryOn() {
		return boundary;
	}

	/**
	 * Sets grid limits.
	 * @param lim grid limits
	 */
	public void setGridLimits(Rectangle2D lim) {
		Rectangle2D.Double limits = new Rectangle2D.Double();
		limits.setRect(lim);
		gx = limits.x;
		gy = limits.y;
		gwidth = limits.width;
		gheight = limits.height;
	}

	/**
	 * Returns grid limits.
	 * @return grid limits
	 */
	public Rectangle2D.Double getGridLimits() {
		Rectangle2D.Double limits = new Rectangle2D.Double();
		limits.x = gx;
		limits.y = gy;
		limits.width = gwidth;
		limits.height = gheight;
		return limits;
	}

	/**
	 * Sets grid increments.
	 * @param x x increment
	 * @param y y increment
	 */
	public void setGridIncrements(double x, double y) {
		gxInc = x;
		gyInc = y;
	}

	/**
	 * Returns grid x increment.
	 * @return grid x increment
	 */
	public double getGridXInc() {
		return gxInc;
	}

	/**
	 * Returns grid y increment.
	 * @return grid x increment
	 */
	public double getGridYInc() {
		return gyInc;
	}

	/**
	 * Sets snap.
	 * @param b snap
	 */
	public void setSnap(boolean b) {
		snap = b;
	}

	/**
	 * Returns if snap is on.
	 * @return if snap is on.
	 */
	public boolean isSnapOn() {
		return snap;
	}

	/**
	 * The method return the name.
	 * 
	 * @return Returns The name.
	 */
	public String getName() {
		return name;
	}

	/**
	 * The method set the field name from the parameter name.
	 * 
	 * @param name The name to set.
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Returns if distort is on.
	 * @return if distort is on
	 */
	public boolean isDistort() {
		return distort;
	}

	/**
	 * Sets distort.
	 * @param distort distort
	 */
	public void setDistort(boolean distort) {
		this.distort = distort;
	}

	/**
	 * Returns angle step.
	 * @return angle step
	 */
	public double getAngleStep() {
		return angleStep;
	}

	/**
	 * Sets angle step.
	 * @param angleStep angle step
	 */
	public void setAngleStep(double angleStep) {
		this.angleStep = angleStep;
	}

	/**
	 * Returns geometric transformation.
	 * @return geometric transformation
	 */
	public GeometricTransformation getGeoTransform() {
		return geoTransform;
	}

	/**
	 * Sets geometric transformation.
	 * @param geoTransform geometric transformation
	 */
	public void setGeoTransform(GeometricTransformation geoTransform) {
		this.geoTransform = geoTransform;
	}

	/**
	 * Returns if is in action.
	 * @return if is in action
	 */
	public boolean isInAction() {
		return isInAction;
	}

	/**
	 * Sets if is in action.
	 * @param isInAction if is in action
	 */
	public void setInAction(boolean isInAction) {
		this.isInAction = isInAction;
	}

	/**
	 * Returns initial limits.
	 * @return initial limits
	 */
	public Rectangle2D.Double getInitialLimits() {
		return initialLimits;
	}

	/**
	 * Sets initial limits.
	 * @param limitsInitial initial limits
	 */
	public void setInitialLimits(Rectangle2D.Double limitsInitial) {
		this.initialLimits = limitsInitial;
	}

	/**
	 * Returns vertex visualizable.
	 * @return vertex visualizable
	 */
	public VertexVisualizable getVertexVisualizable() {
		return vertexVisualizable;
	}

	/**
	 * Sets vertex visualizable.
	 * @param vertexVisualizable vertex visualizable
	 */
	public void setVertexVisualizable(VertexVisualizable vertexVisualizable) {
		this.vertexVisualizable = vertexVisualizable;
	}

	/**
	 * Returns edge visualizable.
	 * @return edge visualizable
	 */
	public EdgeVisualizable getEdgeVisualizable() {
		return edgeVisualizable;
	}

	/**
	 * @param edgeVisualizable edgeVisualizable
	 */
	public void setEdgeVisualizable(EdgeVisualizable edgeVisualizable) {
		this.edgeVisualizable = edgeVisualizable;
	}

	/**
	 * @return faceVisualizable
	 */
	public FaceVisualizable getFaceVisualizable() {
		return faceVisualizable;
	}

	/**
	 * @param faceVisualizable faceVisualizable
	 */
	public void setFaceVisualizable(FaceVisualizable faceVisualizable) {
		this.faceVisualizable = faceVisualizable;
	}

	/**
	 * @return degenerationVisualizable
	 */
	public DegenerationVisualizable getDegenerationVisualizable() {
		return degenerationVisualizable;
	}

	/**
	 * @param degenerationVisualizable degenerationVisualizable
	 */
	public void setDegenerationVisualizable(DegenerationVisualizable degenerationVisualizable) {
		this.degenerationVisualizable = degenerationVisualizable;
	}

	/**
	 * @return nodalLoadVisualizable
	 */
	public NodalLoadVisualizable getNodalLoadVisualizable() {
		return nodalLoadVisualizable;
	}

	/**
	 * @param nodalLoadVisualizable nodalLoadVisualizable
	 */
	public void setNodalLoadVisualizable(NodalLoadVisualizable nodalLoadVisualizable) {
		this.nodalLoadVisualizable = nodalLoadVisualizable;
	}

	/**
	 * @return restraintsVisualizable
	 */
	public RestraintsVisualizable getRestraintsVisualizable() {
		return restraintsVisualizable;
	}

	/**
	 * @param restraintsVisualizable restraintsVisualizable
	 */
	public void setRestraintsVisualizable(RestraintsVisualizable restraintsVisualizable) {
		this.restraintsVisualizable = restraintsVisualizable;
	}

	/**
	 * @return generalVisualizable
	 */
	public GeneralVisualizable getGeneralVisualizable() {
		return generalVisualizable;
	}

	/**
	 * @param generalVisualizable generalVisualizable
	 */
	public void setGeneralVisualizable(GeneralVisualizable generalVisualizable) {
		this.generalVisualizable = generalVisualizable;
	}

	/**
	 * @return gridColor
	 */
	public Color getGridColor() {
		return gridColor;
	}

	/**
	 * @param gridColor gridColor
	 */
	public void setGridColor(Color gridColor) {
		this.gridColor = gridColor;
	}

	/**
	 * @return axisAtBaricenter
	 */
	public Boolean getAxisAtBaricenter() {
		return axisAtBaricenter;
	}

	/**
	 * @param axisAtBaricenter axisAtBaricenter
	 */
	public void setAxisAtBaricenter(Boolean axisAtBaricenter) {
		this.axisAtBaricenter = axisAtBaricenter;
	}

	/**
	 * @return axisXPosition
	 */
	public double getAxisXPosition() {
		return axisXPosition;
	}

	/**
	 * @param axisXPosition axisXPosition
	 */
	public void setAxisXPosition(double axisXPosition) {
		this.axisXPosition = axisXPosition;
	}

	/**
	 * @return axisYPosition
	 */
	public double getAxisYPosition() {
		return axisYPosition;
	}

	/**
	 * @param axisYPosition axisYPosition
	 */
	public void setAxisYPosition(double axisYPosition) {
		this.axisYPosition = axisYPosition;
	}

	/**
	 * @return axisZPosition
	 */
	public double getAxisZPosition() {
		return axisZPosition;
	}

	/**
	 * @param axisZPosition axisZPosition
	 */
	public void setAxisZPosition(double axisZPosition) {
		this.axisZPosition = axisZPosition;
	}

	/**
	 * @return axisMarkSize
	 */
	public double getAxisMarkSize() {
		return axisMarkSize;
	}

	/**
	 * @param axisMarkSize axisMarkSize
	 */
	public void setAxisMarkSize(double axisMarkSize) {
		this.axisMarkSize = axisMarkSize;
	}

	/**
	 * @return elementLoadVisualizable
	 */
	public ElementLoadVisualizable getElementLoadVisualizable() {
		return elementLoadVisualizable;
	}

	/**
	 * @param elementLoadVisualizable elementLoadVisualizable
	 */
	public void setElementLoadVisualizable(ElementLoadVisualizable elementLoadVisualizable) {
		this.elementLoadVisualizable = elementLoadVisualizable;
	}

	/**
	 * @return axisVisualizable
	 */
	public AxisVisualizable getAxisVisualizable() {
		return axisVisualizable;
	}

	/**
	 * @param axisVisualizable axisVisualizable
	 */
	public void setAxisVisualizable(AxisVisualizable axisVisualizable) {
		this.axisVisualizable = axisVisualizable;
	}

	/**
	 * @return edgeStateVisualizable
	 */
	public EdgeStateVisualizable getEdgeStateVisualizable() {
		return edgeStateVisualizable;
	}

	/**
	 * @param edgeStateVisualizable edgeStateVisualizable
	 */
	public void setEdgeStateVisualizable(EdgeStateVisualizable edgeStateVisualizable) {
		this.edgeStateVisualizable = edgeStateVisualizable;
	}

	/** 
	 * The method returns the getFaceStateVisualizable.
	 * @return the faceStateVisualizable
	 */
	public FaceStateVisualizable getFaceStateVisualizable() {
		return faceStateVisualizable;
	}

	/**The method sets the FaceStateVisualizable.
	 * @param faceStateVisualizable the faceStateVisualizable to set
	 */
	public void setFaceStateVisualizable(FaceStateVisualizable faceStateVisualizable) {
		this.faceStateVisualizable = faceStateVisualizable;
	}

	/**The method return the getRestraintsStateVisualizable.
	 * @return the restraintsStateVisualizable
	 */
	public RestraintsStateVisualizable getRestraintsStateVisualizable() {
		return restraintsStateVisualizable;
	}

	/**The method sets the RestraintsStateVisualizable.
	 * @param restraintsStateVisualizable the restraintsStateVisualizable to set
	 */
	public void setRestraintsStateVisualizable(RestraintsStateVisualizable restraintsStateVisualizable) {
		this.restraintsStateVisualizable = restraintsStateVisualizable;
	}

	/**The method return the getVertexStateVisualizable.
	 * @return the vertexStateVisualizable
	 */
	public VertexStateVisualizable getVertexStateVisualizable() {
		return vertexStateVisualizable;
	}

	/**The method sets the VertexStateVisualizable.
	 * @param vertexStateVisualizable the vertexStateVisualizable to set
	 */
	public void setVertexStateVisualizable(VertexStateVisualizable vertexStateVisualizable) {
		this.vertexStateVisualizable = vertexStateVisualizable;
	}

	/** The method return the boundaryVisualizable.
	 * @return the boundaryVisualizable
	 */
	public BoundaryVisualizable getBoundaryVisualizable() {
		return boundaryVisualizable;
	}

	/**
	 * The method sets the boundaryVisualizable.
	 * @param boundaryVisualizable the boundaryVisualizable to set
	 */
	public void setBoundaryVisualizable(BoundaryVisualizable boundaryVisualizable) {
		this.boundaryVisualizable = boundaryVisualizable;
	}

	/**
	 * @return the vx
	 */
	public double getVx() {
		return vx;
	}

	/**
	 * @param vx the vx to set
	 */
	public void setVx(double vx) {
		this.vx = vx;
	}

	/**
	 * @return the vy
	 */
	public double getVy() {
		return vy;
	}

	/**
	 * @param vy the vy to set
	 */
	public void setVy(double vy) {
		this.vy = vy;
	}

	/**
	 * @return the vwidth
	 */
	public double getVwidth() {
		return vwidth;
	}

	/**
	 * @param vwidth the vwidth to set
	 */
	public void setVwidth(double vwidth) {
		this.vwidth = vwidth;
	}

	/**
	 * @return the vheight
	 */
	public double getVheight() {
		return vheight;
	}

	/**
	 * @param vheight the vheight to set
	 */
	public void setVheight(double vheight) {
		this.vheight = vheight;
	}

	/**
	 * @return the zx
	 */
	public double getZx() {
		return zx;
	}

	/**
	 * @param zx the zx to set
	 */
	public void setZx(double zx) {
		this.zx = zx;
	}

	/**
	 * @return the zy
	 */
	public double getZy() {
		return zy;
	}

	/**
	 * @param zy the zy to set
	 */
	public void setZy(double zy) {
		this.zy = zy;
	}

	/**
	 * @return the zwidth
	 */
	public double getZwidth() {
		return zwidth;
	}

	/**
	 * @param zwidth the zwidth to set
	 */
	public void setZwidth(double zwidth) {
		this.zwidth = zwidth;
	}

	/**
	 * @return the zheight
	 */
	public double getZheight() {
		return zheight;
	}

	/**
	 * @param zheight the zheight to set
	 */
	public void setZheight(double zheight) {
		this.zheight = zheight;
	}

	/**
	 * @return the gx
	 */
	public double getGx() {
		return gx;
	}

	/**
	 * @param gx the gx to set
	 */
	public void setGx(double gx) {
		this.gx = gx;
	}

	/**
	 * @return the gy
	 */
	public double getGy() {
		return gy;
	}

	/**
	 * @param gy the gy to set
	 */
	public void setGy(double gy) {
		this.gy = gy;
	}

	/**
	 * @return the gwidth
	 */
	public double getGwidth() {
		return gwidth;
	}

	/**
	 * @param gwidth the gwidth to set
	 */
	public void setGwidth(double gwidth) {
		this.gwidth = gwidth;
	}

	/**
	 * @return the gheight
	 */
	public double getGheight() {
		return gheight;
	}

	/**
	 * @param gheight the gheight to set
	 */
	public void setGheight(double gheight) {
		this.gheight = gheight;
	}

	/**
	 * @return the gxInc
	 */
	public double getGxInc() {
		return gxInc;
	}

	/**
	 * @param gxInc the gxInc to set
	 */
	public void setGxInc(double gxInc) {
		this.gxInc = gxInc;
	}

	/**
	 * @return the gyInc
	 */
	public double getGyInc() {
		return gyInc;
	}

	/**
	 * @param gyInc the gyInc to set
	 */
	public void setGyInc(double gyInc) {
		this.gyInc = gyInc;
	}

	/**
	 * @return the gridLineWidth
	 */
	public double getGridLineWidth() {
		return gridLineWidth;
	}

	/**
	 * @param gridLineWidth the gridLineWidth to set
	 */
	public void setGridLineWidth(double gridLineWidth) {
		this.gridLineWidth = gridLineWidth;
	}

	/**
	 * @return the boundaryLineWidth
	 */
	public double getBoundaryLineWidth() {
		return boundaryLineWidth;
	}

	/**
	 * @param boundaryLineWidth the boundaryLineWidth to set
	 */
	public void setBoundaryLineWidth(double boundaryLineWidth) {
		this.boundaryLineWidth = boundaryLineWidth;
	}

	/**
	 * @return the bgcolor
	 */
	public Color getBgcolor() {
		return bgcolor;
	}

	/**
	 * @param bgcolor the bgcolor to set
	 */
	public void setBgcolor(Color bgcolor) {
		
		System.out.println("passou: "+bgcolor);
		
		ViewState.bgcolor = bgcolor;
	}

	/**
	 * @return the boundaryColor
	 */
	public Color getBoundaryColor() {
		return boundaryColor;
	}

	/**
	 * @param boundaryColor the boundaryColor to set
	 */
	public void setBoundaryColor(Color boundaryColor) {
		ViewState.boundaryColor = boundaryColor;
	}

	/**
	 * @return the projection
	 */
	public Projection getProjection() {
		return projection;
	}

	/**
	 * @param projection the projection to set
	 */
	public void setProjection(Projection projection) {
		this.projection = projection;
	}

	/**
	 * @return the snap
	 */
	public boolean isSnap() {
		return snap;
	}

	/**
	 * @return the grid
	 */
	public boolean isGrid() {
		return grid;
	}

	/**
	 * @return the boundary
	 */
	public boolean isBoundary() {
		return boundary;
	}

}
