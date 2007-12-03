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
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Projection;

/**
 * A class representing the state of the view.
 * 
 * @author Fonseca, Flavio & Pitangueira, Roque & Penna, Samuel
 * @since April 2005
 */
public class ViewState implements Serializable {

	/**
	 * 
	 */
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
	private Rectangle2D.Double limitsInitial = new Rectangle2D.Double();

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
	private double gx = 1;
	private double gy = 1;
	private double gwidth = 10;
	private double gheight = 10;
	private double gxInc = 2;
	private double gyInc = 2;
	public double gridLineWidth = 0.5;

	// The snap, grid and boundary existence
	private boolean snap = true;
	private boolean grid = true;
	private boolean distort = true;
	protected boolean boundary = false;

	public double boundaryLineWidth = 1.0;

	// The view background color
	public Color bgcolor = Color.WHITE;

	// The grid and boundary color
	public Color gridColor = Color.darkGray;
	public Color boundaryColor = gridColor;

	// The current geometric transformation
	private GeometricTransformation geoTransform;
	private final Projection projection = new Axonometric(0, 0);
	private double angleStep = 5;

	// The position of Axis XYZ and its properties
	private Boolean axisAtBaricenter;
	private double axisMarkSize;
	private double axisXPosition;
	private double axisYPosition;
	private double axisZPosition;

	private boolean isInAction = false;

	public ViewState() {
		geoTransform = new GeometricTransformation();
		geoTransform.addTransformation(projection);
	}

	/**
	 * @param s
	 * @uml.property name="path"
	 */
	public void setPath(String s) {
		path = s;
	}

	/**
	 * @return
	 * @uml.property name="path"
	 */
	public String getPath() {
		return path;
	}

	/**
	 * @param i
	 * @uml.property name="precision"
	 */
	public void setPrecision(int i) {
		precision = i;
	}

	/**
	 * @return
	 * @uml.property name="precision"
	 */
	public int getPrecision() {
		return precision;
	}

	/**
	 * @param lim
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
	 * @param x
	 * @param y
	 */
	public void setLimits(double x, double y) {
		this.vx = 0.0;
		this.vy = 0.0;
		vwidth = x;
		vheight = y;
	}

	/**
	 * @return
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
	 * @param lim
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
	 * @return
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
	 * @param is_on
	 * @uml.property name="grid"
	 */
	public void setGrid(boolean is_on) {
		grid = is_on;
	}

	/**
	 * @return
	 */
	public boolean isGridOn() {
		return grid;
	}

	/**
	 * @param boundary The boundary to set.
	 * @uml.property name="boundary"
	 */
	public void setBoundary(boolean is_on) {
		boundary = is_on;
	}

	public boolean isBoundaryOn() {
		return boundary;
	}

	/**
	 * @param lim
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
	 * @return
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
	 * @param x
	 * @param y
	 */
	public void setGridIncrements(double x, double y) {
		gxInc = x;
		gyInc = y;
	}

	/**
	 * @return
	 */
	public double getGridXInc() {
		return gxInc;
	}

	/**
	 * @return
	 */
	public double getGridYInc() {
		return gyInc;
	}

	/**
	 * @param b
	 * @uml.property name="snap"
	 */
	public void setSnap(boolean b) {
		snap = b;
	}

	/**
	 * @return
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

	public boolean isDistort() {
		return distort;
	}

	public void setDistort(boolean distort) {
		this.distort = distort;
	}

	public double getAngleStep() {
		return angleStep;
	}

	public void setAngleStep(double angleStep) {
		this.angleStep = angleStep;
	}

	public GeometricTransformation getGeoTransform() {
		return geoTransform;
	}

	public void setGeoTransform(GeometricTransformation geoTransform) {
		this.geoTransform = geoTransform;
	}

	public boolean isInAction() {
		return isInAction;
	}

	public void setInAction(boolean isInAction) {
		this.isInAction = isInAction;
	}

	public Rectangle2D.Double getLimitsInitial() {
		return limitsInitial;
	}

	public void setLimitsInitial(Rectangle2D.Double limitsInitial) {
		this.limitsInitial = limitsInitial;
	}

	public VertexVisualizable getVertexVisualizable() {
		return vertexVisualizable;
	}

	public void setVertexVisualizable(VertexVisualizable vertexVisualizable) {
		this.vertexVisualizable = vertexVisualizable;
	}

	public EdgeVisualizable getEdgeVisualizable() {
		return edgeVisualizable;
	}

	public void setEdgeVisualizable(EdgeVisualizable edgeVisualizable) {
		this.edgeVisualizable = edgeVisualizable;
	}

	public FaceVisualizable getFaceVisualizable() {
		return faceVisualizable;
	}

	public void setFaceVisualizable(FaceVisualizable faceVisualizable) {
		this.faceVisualizable = faceVisualizable;
	}

	public DegenerationVisualizable getDegenerationVisualizable() {
		return degenerationVisualizable;
	}

	public void setDegenerationVisualizable(DegenerationVisualizable degenerationVisualizable) {
		this.degenerationVisualizable = degenerationVisualizable;
	}

	public NodalLoadVisualizable getNodalLoadVisualizable() {
		return nodalLoadVisualizable;
	}

	public void setNodalLoadVisualizable(NodalLoadVisualizable nodalLoadVisualizable) {
		this.nodalLoadVisualizable = nodalLoadVisualizable;
	}

	public RestraintsVisualizable getRestraintsVisualizable() {
		return restraintsVisualizable;
	}

	public void setRestraintsVisualizable(RestraintsVisualizable restraintsVisualizable) {
		this.restraintsVisualizable = restraintsVisualizable;
	}

	public GeneralVisualizable getGeneralVisualizable() {
		return generalVisualizable;
	}

	public void setGeneralVisualizable(GeneralVisualizable generalVisualizable) {
		this.generalVisualizable = generalVisualizable;
	}

	public Color getBgColor() {
		return bgcolor;
	}

	public void setBgColor(Color bgcolor) {
		this.bgcolor = bgcolor;
	}

	public Color getGridColor() {
		return gridColor;
	}

	public void setGridColor(Color gridColor) {
		this.gridColor = gridColor;
	}

	public Boolean getAxisAtBaricenter() {
		return axisAtBaricenter;
	}

	public void setAxisAtBaricenter(Boolean axisAtBaricenter) {
		this.axisAtBaricenter = axisAtBaricenter;
	}

	public double getAxisXPosition() {
		return axisXPosition;
	}

	public void setAxisXPosition(double axisXPosition) {
		this.axisXPosition = axisXPosition;
	}

	public double getAxisYPosition() {
		return axisYPosition;
	}

	public void setAxisYPosition(double axisYPosition) {
		this.axisYPosition = axisYPosition;
	}

	public double getAxisZPosition() {
		return axisZPosition;
	}

	public void setAxisZPosition(double axisZPosition) {
		this.axisZPosition = axisZPosition;
	}

	public double getAxisMarkSize() {
		return axisMarkSize;
	}

	public void setAxisMarkSize(double axisMarkSize) {
		this.axisMarkSize = axisMarkSize;
	}

	public ElementLoadVisualizable getElementLoadVisualizable() {
		return elementLoadVisualizable;
	}

	public void setElementLoadVisualizable(ElementLoadVisualizable elementLoadVisualizable) {
		this.elementLoadVisualizable = elementLoadVisualizable;
	}

	public AxisVisualizable getAxisVisualizable() {
		return axisVisualizable;
	}

	public void setAxisVisualizable(AxisVisualizable axisVisualizable) {
		this.axisVisualizable = axisVisualizable;
	}

	public EdgeStateVisualizable getEdgeStateVisualizable() {
		return edgeStateVisualizable;
	}

	public void setEdgeStateVisualizable(EdgeStateVisualizable edgeStateVisualizable) {
		this.edgeStateVisualizable = edgeStateVisualizable;
	}

	/**The method return the getFaceStateVisualizable.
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
	
} // End Of This Class
