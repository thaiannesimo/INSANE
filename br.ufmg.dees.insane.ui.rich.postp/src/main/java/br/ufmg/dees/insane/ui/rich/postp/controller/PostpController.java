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
package br.ufmg.dees.insane.ui.rich.postp.controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.AxisDrawGlobal;
import br.ufmg.dees.insane.draw.AxisDrawLocal;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postp.view.ScaleColorsVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * The post-processor controller for this application.
 * @author Samuel Penna, Roque Pitangueira
 * @since april 2005
 */
public class PostpController extends Controller {

	private HalfEdgeDataStructure modelFemMesh;
	private HalfEdgeDataStructure modelDegenerationMesh;
	private IView view;

	private LinkedList<Face> faces;
	private LinkedList<Edge> edges;
	private LinkedList<Vertex> vertices;
	private LinkedList<Vertex> gaussVertex;

	private ArrayList<Vertex> visibleVerticesList = new ArrayList<Vertex>();
	private ArrayList<Face> visibleFacesList = new ArrayList<Face>();
	private ArrayList<Edge> visibleEdgesList = new ArrayList<Edge>();

	private String key = "";
	private String keyDiagram = "";
	private LinkedList<Double> resLimits = new LinkedList<Double>();

	private ScaleColorsVisualizable scaleColorsVisualizable;
	private GeometricTransformation geoTransform;
	private Vertex barycenter;
	private InternalInterfacePostp intFrame;

	private RestraintsComposer restraintsComposer;
	private RestraintsStateComposer restraintsStateComposer;
	private FacesComposer facesComposer;
	private FacesStateComposer facesStateComposer;
	private ContoursNodalResultsComposer contoursNodalResultsComposer;
	private ContoursElementResultsComposer contoursElementResultsComposer;
	private DiagramsComposer diagramsComposer;
	private NodalLoadsComposer nodalLoadsComposer;
	private EdgesComposer edgesComposer;
	private CrackPathComposer crackPathComposer;
	private EdgesStateComposer edgesStateComposer;
	private VerticesComposer verticesComposer;
	private VerticesStateComposer verticesStateComposer;
	private DegenerationComposer degenerationComposer;
	private ModalAnalysisComposer modalAnalysisComposer;
	private ElementValuesComposer elementValuesComposer;
	private MeshTriangleComposer meshTriangleComposer;

	/**
	 * The constructor method initializes the models of this controller.
	 * @param vs The view of this controller.
	 */
	public PostpController(IView vs) {
		this.faces = new LinkedList<Face>();
		this.edges = new LinkedList<Edge>();
		this.vertices = new LinkedList<Vertex>();
		this.gaussVertex = new LinkedList<Vertex>();
		this.view = vs;
		this.barycenter = ComputationalGeometry.barycentre(this.vertices);
		this.setGeometricTransform();
	}

	/**
	 * The constructor default, initializes geoTransform.
	 */
	public PostpController() {
		this.barycenter = ComputationalGeometry.barycentre(this.vertices);
		this.setGeometricTransform();
	}

	/**
	 * The method sets the geoTransform.
	 */
	private void setGeometricTransform() {
		this.geoTransform = ((PostpViewState) this.view.getViewState()).getGeoTransform();
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void init() {
		this.clearComposers();

		restraintsComposer = new RestraintsComposer(this.view, this.vertices);
		this.addComposer(restraintsComposer);

		restraintsStateComposer = new RestraintsStateComposer(this.view, this.vertices);
		this.addComposer(restraintsStateComposer);

		facesComposer = new FacesComposer(this.view, this.modelFemMesh);
		this.addComposer(facesComposer);

		contoursNodalResultsComposer = new ContoursNodalResultsComposer(this.view, this.modelFemMesh);
		this.addComposer(contoursNodalResultsComposer);

		contoursElementResultsComposer = new ContoursElementResultsComposer(this.view, this.modelFemMesh, this.modelDegenerationMesh);
		this.addComposer(contoursElementResultsComposer);
		
		diagramsComposer = new DiagramsComposer(this.view, this.modelFemMesh);
		this.addComposer(diagramsComposer);

		edgesComposer = new EdgesComposer(this.view, this.edges);
		this.addComposer(edgesComposer);
		
		crackPathComposer = new CrackPathComposer(this.view, this.modelFemMesh);
		this.addComposer(crackPathComposer);

		verticesComposer = new VerticesComposer(this.view, this.vertices);
		this.addComposer(verticesComposer);

		modalAnalysisComposer = new ModalAnalysisComposer(this.view, this.modelFemMesh);
		modalAnalysisComposer.reset();
		this.addComposer(modalAnalysisComposer);

		degenerationComposer = new DegenerationComposer(this.view, this.gaussVertex);
		this.addComposer(degenerationComposer);

		nodalLoadsComposer = new NodalLoadsComposer(this.view, this.vertices);
		this.addComposer(nodalLoadsComposer);

		elementValuesComposer = new ElementValuesComposer(this.view, this.modelFemMesh);
		this.addComposer(elementValuesComposer);

		edgesStateComposer = new EdgesStateComposer(this.view, this.edges);
		this.addComposer(edgesStateComposer);

		verticesStateComposer = new VerticesStateComposer(this.view, this.vertices);
		this.addComposer(verticesStateComposer);

		facesStateComposer = new FacesStateComposer(this.view, this.modelFemMesh);
		this.addComposer(facesStateComposer);

		meshTriangleComposer = new MeshTriangleComposer(this.view, this.modelFemMesh, this.modelDegenerationMesh);
		meshTriangleComposer.getVisualizable().setIsOn(false);
		this.addComposer(meshTriangleComposer);

	}

	/**
	 * The method set the half-edge models of this controller.
	 * @param heModelList The list of the models.
	 */
	public synchronized void setModel(ArrayList<HalfEdgeDataStructure> heModelList) {
		if (heModelList.size() == 2) {
			this.modelFemMesh = heModelList.get(0);
			this.modelDegenerationMesh = heModelList.get(1);
			this.gaussVertex = modelDegenerationMesh.getVerticesList();
			this.edges = modelFemMesh.getEdgesList();
			this.vertices = modelFemMesh.getVerticesList();
			this.faces = modelFemMesh.getFacesList();
			this.barycenter = ComputationalGeometry.barycentre(this.vertices);
		} else {
			this.modelFemMesh = heModelList.get(0);
			this.modelDegenerationMesh = heModelList.get(0);
			this.gaussVertex = modelDegenerationMesh.getVerticesList();
			this.edges = modelFemMesh.getEdgesList();
			this.vertices = modelFemMesh.getVerticesList();
			this.faces = modelFemMesh.getFacesList();
			this.barycenter = ComputationalGeometry.barycentre(this.vertices);
		}
	}

	/**
	 * The method set the view.
	 * @param newView a new
	 */
	public synchronized void setView(PostpView newView) {
		this.view = newView;
		scaleColorsVisualizable = ((PostpViewState) ((PostpView) this.view).getViewState()).getScaleColorsViewState();
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void draw(Graphics2D g) {
		view.getDrawingArea().setBackground(this.view.getViewState().getBgcolor());

		IMatrix m = geoTransform.getMatrix();
		IMatrix pt = new IMatrix(1, 4);
		pt.setElement(0, 0, this.barycenter.getCoords().getX());
		pt.setElement(0, 1, this.barycenter.getCoords().getY());
		pt.setElement(0, 2, this.barycenter.getCoords().getZ());
		pt.setElement(0, 3, 1);
		pt.mul(m);
		double x = pt.getElement(0, 0);
		double y = pt.getElement(0, 1);
		double z = pt.getElement(0, 2);
		this.barycenter.setCoords(new IPoint3d(x, y, z));

		Composable composable;
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.draw(g);
			}
		}
		
		if (this.scaleColorsVisualizable.isScaleContoursOnOff()) {
			if (this.scaleColorsVisualizable.getScalePosition().equals("Left")) {
				drawScaleLeft(g);
			}
			if (this.scaleColorsVisualizable.getScalePosition().equals("Right")) {
				drawScaleRight(g);
			}
			if (this.scaleColorsVisualizable.getScalePosition().equals("Bottom")) {
				drawScaleBottom(g);
			}
			if (this.scaleColorsVisualizable.getScalePosition().equals("Top")) {
				drawScaleTop(g);
			}
		}

		if (((PostpViewState) this.view.getViewState()).isGlobalAxisOn()) {
			this.drawGlobalAxis(g);
		}

		if (((PostpViewState) this.view.getViewState()).isLocalAxisOn()) {
			this.drawLocalAxis(g);
		}

	}

	/**
	 * The method draws the scale.
	 * @param g the java graphics 2D
	 */
	private void drawScaleLeft(Graphics2D g) {
		view.getDrawingArea().setBackground(this.view.getViewState().getBgcolor());

		if (this.scaleColorsVisualizable.isScaleContoursOnOff()) {

			if (this.scaleColorsVisualizable.isBackgroundOnOff()) {
				g.setColor(this.view.getViewState().getBgcolor());
				g.fillRect(0, 0, 125, this.view.getDrawingArea().getHeight());
				g.setStroke(new BasicStroke((float) (this.view.getViewState().getGridLineWidth()), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(this.view.getViewState().getGridColor());
			}

			// drawing the contour range scale
			LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
			int deltaY = 25;
			int factor = 12;
			for (int i = 0; i < palette.size(); i++) {
				g.setColor(palette.get(i));
				if (palette.size() == 32) {
					g.fillRect(5, 10 + deltaY, 15, factor);
					deltaY = deltaY + factor;
				} else if (palette.size() == 8) {
					g.fillRect(5, 10 + deltaY, 15, 4 * factor);
					deltaY = deltaY + 4 * factor;
				}
			}

			if (this.view.getViewState().getBgcolor().getRed() == 0 && this.view.getViewState().getBgcolor().getGreen() == 0 && this.view.getViewState().getBgcolor().getBlue() == 0 || this.view.getViewState().getBgcolor() == Color.BLACK || this.view.getViewState().getBgcolor() == Color.black) {
				g.setColor(Color.WHITE);
			} else {
				g.setColor(Color.BLACK);
			}

			g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

			if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
				g.drawRect(5, 35, 15, 384);
			}
			// drawing the values of contour range scale
			NumberFormat f;
			f = NumberFormat.getNumberInstance(Locale.UK);
			f.setMaximumFractionDigits(((PostpViewState) this.view.getViewState()).getFracDigits());

			deltaY = 25;

			Font temp = g.getFont();
			g.setFont(new Font("Arial", Font.PLAIN, 10));
			for (int i = 0; i < resLimits.size(); i++) {
				g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

				if (palette.size() == 32) {
					if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
						g.drawLine(20, 10 + deltaY, 25, 10 + deltaY);
						g.drawString(f.format(resLimits.get(i)), 27, 10 + deltaY);
					}
					deltaY += 12 * 8;
					i += 7;
				} else if (palette.size() == 8) {
					if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
						g.drawLine(20, 10 + deltaY, 25, 10 + deltaY);
						g.drawString(f.format(resLimits.get(i)), 27, 10 + deltaY);
					}
					deltaY += 12 * 8;
					i += 1;
				}
			}

			if (palette.size() == 32) {
				if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
					g.drawLine(20, 10 + deltaY, 25, 10 + deltaY);
					g.drawString(f.format(resLimits.get(resLimits.size() - 1)), 27, 10 + deltaY);
				}
			} else if (palette.size() == 8) {
				if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
					g.drawLine(20, 10 + 384, 25, 10 + deltaY);
				}
				g.drawString(f.format(resLimits.get(resLimits.size() - 1)), 27, 10 + deltaY);
			}

			if (this.scaleColorsVisualizable.getInfoPosition().equals("TL1")) {
				g.drawString("Value: " + this.key, 5, 35);
				g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 55);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 75);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("BL2")) {
				g.drawString("Value: " + this.key, 5, 430);
				g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 450);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 10 + 470);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("TR3")) {
				g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, 75);
				g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, 55);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, 35);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("BR4")) {
				g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState) this.view.getViewState()).getFracDigits(), 450);
				g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState) this.view.getViewState()).getFracDigits(), 470);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState) this.view.getViewState()).getFracDigits(), 490);
			}
			g.setFont(temp);
		}
	}

	/**
	 * The method draws the scale.
	 * @param g the java graphics 2D
	 */
	private void drawScaleRight(Graphics2D g) {
		view.getDrawingArea().setBackground(this.view.getViewState().getBgcolor());

		if (this.scaleColorsVisualizable.isScaleContoursOnOff()) {
			if (this.scaleColorsVisualizable.isBackgroundOnOff()) {
				g.setColor(this.view.getViewState().getBgcolor());
				g.fillRect(this.view.getDrawingArea().getWidth() - 125, 0, this.view.getDrawingArea().getWidth(), this.view.getDrawingArea().getHeight());
				g.setStroke(new BasicStroke((float) (this.view.getViewState().getGridLineWidth()), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			}

			// drawing the contour range scale
			LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
			int deltaY = 25;
			int factor = 12;
			for (int i = 0; i < palette.size(); i++) {
				g.setColor(palette.get(i));
				if (palette.size() == 32) {
					g.fillRect(this.view.getDrawingArea().getWidth() - 20, deltaY, 15, factor);
					deltaY = deltaY + factor;
				} else if (palette.size() == 8) {
					g.fillRect(this.view.getDrawingArea().getWidth() - 20, deltaY, 15, 4 * factor);
					deltaY = deltaY + 4 * factor;
				}
			}

			if (this.view.getViewState().getBgcolor().getRed() == 0 && this.view.getViewState().getBgcolor().getGreen() == 0 && this.view.getViewState().getBgcolor().getBlue() == 0 || this.view.getViewState().getBgcolor() == Color.BLACK || this.view.getViewState().getBgcolor() == Color.black) {
				g.setColor(Color.WHITE);
			} else {
				g.setColor(Color.BLACK);
			}

			g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

			if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
				g.drawRect(this.view.getDrawingArea().getWidth() - 20, 25, 15, 384);
			}

			// drawing the values of contour range scale
			NumberFormat f;
			f = NumberFormat.getNumberInstance(Locale.UK);
			f.setMaximumFractionDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
			deltaY = 25;

			Font temp = g.getFont();
			g.setFont(new Font("Arial", Font.PLAIN, 10));
			for (int i = 0; i < resLimits.size(); i++) {
				g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				if (palette.size() == 32) {
					if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
						g.drawLine(this.view.getDrawingArea().getWidth() - 20, deltaY, this.view.getDrawingArea().getWidth() - 25, deltaY);
						g.drawString(f.format(resLimits.get(i)), this.view.getDrawingArea().getWidth() - 32 - 7 * ((PostpViewState) this.view.getViewState()).getFracDigits(), deltaY);
					}
					deltaY += 12 * 8;
					i += 7;
				} else if (palette.size() == 8) {
					if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
						g.drawLine(this.view.getDrawingArea().getWidth() - 20, deltaY, this.view.getDrawingArea().getWidth() - 25, deltaY);
						g.drawString(f.format(resLimits.get(i)), this.view.getDrawingArea().getWidth() - 32 - 7 * ((PostpViewState) this.view.getViewState()).getFracDigits(), deltaY);
					}
					deltaY += 12 * 8;
					i += 1;
				}
			}
			if (palette.size() == 32) {
				if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
					g.drawLine(this.view.getDrawingArea().getWidth() - 20, deltaY, this.view.getDrawingArea().getWidth() - 25, deltaY);
					g.drawString(f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 32 - 7 * ((PostpViewState) this.view.getViewState()).getFracDigits(), deltaY);
				}
			} else if (palette.size() == 8) {
				if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
					g.drawLine(this.view.getDrawingArea().getWidth() - 20, deltaY, this.view.getDrawingArea().getWidth() - 25, deltaY);
					g.drawString(f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 32 - 7 * ((PostpViewState) this.view.getViewState()).getFracDigits(), deltaY);
				}
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("TL1")) {
				g.drawString("Value: " + this.key, 5, 35);
				g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 55);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 75);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("BL2")) {
				g.drawString("Value: " + this.key, 5, 430);
				g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 450);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 10 + 470);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("TR3")) {
				g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, 35);
				g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, 55);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, 75);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("BR4")) {
				g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState) this.view.getViewState()).getFracDigits(), 450);
				g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState) this.view.getViewState()).getFracDigits(), 470);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState) this.view.getViewState()).getFracDigits(), 490);
			}
			g.setFont(temp);
		}
	}

	/**
	 * The method draws the scale.
	 * @param g the java graphics 2D
	 */
	private void drawScaleBottom(Graphics2D g) {
		view.getDrawingArea().setBackground(this.view.getViewState().getBgcolor());

		if (this.scaleColorsVisualizable.isScaleContoursOnOff()) {
			if (this.scaleColorsVisualizable.isBackgroundOnOff()) {
				g.setColor(this.view.getViewState().getBgcolor());
				g.fillRect(0, this.view.getDrawingArea().getHeight() - 65, this.view.getDrawingArea().getWidth(), 65);
				g.setStroke(new BasicStroke((float) (this.view.getViewState().getGridLineWidth()), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(this.view.getViewState().getGridColor());
			}

			// drawing the contour range scale
			LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
			int deltaX = this.view.getDrawingArea().getWidth() / 2 - 240;
			int factor = 15;
			for (int i = 0; i < palette.size(); i++) {
				g.setColor(palette.get(i));
				if (palette.size() == 32) {
					g.fillRect(deltaX, this.view.getDrawingArea().getHeight() - 40, factor, 15);
					deltaX += factor;
				} else if (palette.size() == 8) {
					g.fillRect(deltaX, this.view.getDrawingArea().getHeight() - 40, 4 * factor, 15);
					deltaX += 4 * factor;
				}
			}

			if (this.view.getViewState().getBgcolor().getRed() == 0 && this.view.getViewState().getBgcolor().getGreen() == 0 && this.view.getViewState().getBgcolor().getBlue() == 0 || this.view.getViewState().getBgcolor() == Color.BLACK || this.view.getViewState().getBgcolor() == Color.black) {
				g.setColor(Color.WHITE);
			} else {
				g.setColor(Color.BLACK);
			}

			g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

			if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
				g.drawRect(this.view.getDrawingArea().getWidth() / 2 - 240, this.view.getDrawingArea().getHeight() - 40, 480, 15);
			}

			// drawing the values of contour range scale
			NumberFormat f;
			f = NumberFormat.getNumberInstance(Locale.UK);
			f.setMaximumFractionDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
			deltaX = this.view.getDrawingArea().getWidth() / 2 - 240;

			Font temp = g.getFont();
			g.setFont(new Font("Arial", Font.PLAIN, 10));
			for (int i = 0; i < resLimits.size(); i++) {
				g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				if (palette.size() == 32) {
					if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
						g.drawLine(deltaX, this.view.getDrawingArea().getHeight() - 43, deltaX, this.view.getDrawingArea().getHeight() - 40);
						g.drawString(f.format(resLimits.get(i)), deltaX - ((PostpViewState) this.view.getViewState()).getFracDigits() * 2, this.view.getDrawingArea().getHeight() - 45);
					}
					deltaX += 15 * 8;
					i += 7;
				} else if (palette.size() == 8) {
					if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
						g.drawLine(deltaX, this.view.getDrawingArea().getHeight() - 43, deltaX, this.view.getDrawingArea().getHeight() - 40);
						g.drawString(f.format(resLimits.get(i)), deltaX - ((PostpViewState) this.view.getViewState()).getFracDigits() * 2, this.view.getDrawingArea().getHeight() - 45);
					}
					deltaX += 15 * 8;
					i += 1;
				}
			}
			if (palette.size() == 32) {
				if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
					g.drawLine(deltaX, this.view.getDrawingArea().getHeight() - 43, deltaX, this.view.getDrawingArea().getHeight() - 40);
					g.drawString(f.format(resLimits.get(resLimits.size() - 1)), deltaX - ((PostpViewState) this.view.getViewState()).getFracDigits() * 2, this.view.getDrawingArea().getHeight() - 45);
				}
			} else if (palette.size() == 8) {
				if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
					g.drawLine(deltaX, this.view.getDrawingArea().getHeight() - 43, deltaX, this.view.getDrawingArea().getHeight() - 40);
					g.drawString(f.format(resLimits.get(resLimits.size() - 1)), deltaX - ((PostpViewState) this.view.getViewState()).getFracDigits() * 2, this.view.getDrawingArea().getHeight() - 45);
				}
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("TL1")) {
				g.drawString("Value: " + this.key, 5, 35);
				g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 55);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 75);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("BL2")) {
				g.drawString("Value: " + this.key, 5, 430);
				g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 450);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 470);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("TR3")) {
				g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, 75);
				g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, 55);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, 35);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("BR4")) {
				g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 50);
				g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 30);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 10);
			}
			g.setFont(temp);
		}
	}

	/**
	 * The method draws the scale.
	 * @param g the java graphics 2D
	 */
	private void drawScaleTop(Graphics2D g) {
		// Draw draw;
		view.getDrawingArea().setBackground(this.view.getViewState().getBgcolor());
		// nf = NumberFormat.getNumberInstance();

		if (this.scaleColorsVisualizable.isScaleContoursOnOff()) {
			if (this.scaleColorsVisualizable.isBackgroundOnOff()) {
				g.setColor(this.view.getViewState().getBgcolor());
				g.fillRect(0, 0, this.view.getDrawingArea().getWidth(), 50);
				g.setStroke(new BasicStroke((float) (this.view.getViewState().getGridLineWidth()), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(this.view.getViewState().getGridColor());
			}

			// drawing the contour range scale
			LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
			int deltaX = this.view.getDrawingArea().getWidth() / 2 - 240;
			int factor = 15;
			for (int i = 0; i < palette.size(); i++) {
				g.setColor(palette.get(i));
				if (palette.size() == 32) {
					g.fillRect(deltaX, 5, factor, 15);
					deltaX += factor;
				} else if (palette.size() == 8) {
					g.fillRect(deltaX, 5, 4 * factor, 15);
					deltaX += 4 * factor;
				}
			}
			if (this.view.getViewState().getBgcolor().getRed() == 0 && this.view.getViewState().getBgcolor().getGreen() == 0 && this.view.getViewState().getBgcolor().getBlue() == 0 || this.view.getViewState().getBgcolor() == Color.BLACK || this.view.getViewState().getBgcolor() == Color.black) {
				g.setColor(Color.WHITE);
			} else {
				g.setColor(Color.BLACK);
			}

			g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

			if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
				g.drawRect(this.view.getDrawingArea().getWidth() / 2 - 240, 5, 480, 15);
			}

			// drawing the values of contour range scale
			NumberFormat f;
			f = NumberFormat.getNumberInstance(Locale.UK);
			f.setMaximumFractionDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
			deltaX = this.view.getDrawingArea().getWidth() / 2 - 240;

			Font temp = g.getFont();
			g.setFont(new Font("Arial", Font.PLAIN, 10));
			for (int i = 0; i < resLimits.size(); i++) {
				g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				if (palette.size() == 32) {
					if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
						g.drawLine(deltaX, 20, deltaX, 23);
						g.drawString(f.format(resLimits.get(i)), deltaX - ((PostpViewState) this.view.getViewState()).getFracDigits() * 2, 40);
					}
					deltaX += 15 * 8;
					i += 7;
				} else if (palette.size() == 8) {
					if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
						g.drawLine(deltaX, 20, deltaX, 23);
						g.drawString(f.format(resLimits.get(i)), deltaX - ((PostpViewState) this.view.getViewState()).getFracDigits() * 2, 40);
					}
					deltaX += 15 * 8;
					i += 1;
				}
			}
			if (palette.size() == 32) {
				if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
					g.drawLine(deltaX, 20, deltaX, 23);
					g.drawString(f.format(resLimits.get(resLimits.size() - 1)), deltaX - ((PostpViewState) this.view.getViewState()).getFracDigits() * 2, 40);
				}
			} else if (palette.size() == 8) {
				if (this.scaleColorsVisualizable.isBoundaryOnOff()) {
					g.drawLine(deltaX, 20, deltaX, 23);
					g.drawString(f.format(resLimits.get(resLimits.size() - 1)), deltaX - ((PostpViewState) this.view.getViewState()).getFracDigits() * 2, 40);
				}
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("TL1")) {
				g.drawString("Value: " + this.key, 5, 35);
				g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 55);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 75);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("BL2")) {
				g.drawString("Value: " + this.key, 5, 430);
				g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 450);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 470);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("TR3")) {
				g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, 75);
				g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, 55);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, 35);
			}
			if (this.scaleColorsVisualizable.getInfoPosition().equals("BR4")) {
				g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 50);
				g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 30);
				g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 10);
			}
			g.setFont(temp);
		}
	}

	// /** The
	// * @param e
	// * @return
	// */
	// @SuppressWarnings("unused")
	// private double[] center(Edge e) {
	// LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
	// verticesList.add(e.getVStart());
	// verticesList.add(e.getVEnd());
	// double x = 0;
	// double y = 0;
	// double z = 0;
	// for (int i = 0; i < verticesList.size(); i++) {
	// IMatrix m = new IMatrix(4, 4);
	// m = geoTransform.getMatrix();
	// IMatrix pt = new IMatrix(1, 4);
	// pt.setElement(0, 0, (verticesList.get(i)).getCoords().x);
	// pt.setElement(0, 1, (verticesList.get(i)).getCoords().y);
	// pt.setElement(0, 2, (verticesList.get(i)).getCoords().z);
	// pt.setElement(0, 3, 1);
	// pt.mul(m);
	// x += pt.getElement(0, 0);
	// y += pt.getElement(0, 1);
	// z += pt.getElement(0, 2);
	// }
	// double[] d = new double[2];
	// d[0] = x / verticesList.size();
	// d[1] = y / verticesList.size();
	// return d;
	// }

	/** {@inheritDoc} */
	@Override
	public void add(Object obj) {

	}

	/** {@inheritDoc} */
	@Override
	public void remove(Object obj) {
	}

	/** {@inheritDoc} */
	@Override
	public List<ArrayList<Object>> removeSelection() {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void removeAll() {
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d po) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public Point pick(Point p) {
		return p;
	}

	/** {@inheritDoc} */
	@Override
	public void select(Point p) {
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable o = it.next();
			o.select(p);
		}
	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {

	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<Object> getSelection() {
		return this.getSelections();
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void compose() {
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.compose();
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public Object get(Point2D po) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isSelected() {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void fit() {
		Rectangle2D.Double limits = findMinMax();
		Rectangle rect = ((PostpView) this.view).getDrawingArea().getVisibleRect();
		((PostpView) this.view).getDrawingArea().getTransform().setView(rect);

		limits.x = limits.x - 0.115 * limits.width;
		limits.y = limits.y - 0.115 * limits.height;
		limits.width = 1.15 * limits.width;
		limits.height = 1.15 * limits.height;

		((PostpView) this.view).getViewState().setLimits(limits);
		((PostpView) this.view).getDrawingArea().setZoom(limits);

		//IPoint3d pI = new IPoint3d(((PostpView) this.view).getDrawingArea().getWorldPoint(new Point((int) rect.getX(), (int) rect.getY())));
		//IPoint3d pF = new IPoint3d(((PostpView) this.view).getDrawingArea().getWorldPoint(new Point((int) (rect.getMaxX()), (int) (rect.getMaxY()))));

		//Rectangle2D.Double rectWorld = new Rectangle2D.Double(pI.getX(), pI.getY(),
		//		pF.getX(), pF.getY());

		//System.out.println(limits);
		//System.out.println(rectWorld);

		//IPoint3d pw = new IPoint3d(limits.getCenterX(), limits.getCenterY(), 0.0);
		//IPoint3d pv = new IPoint3d(((PostpView) this.view).getDrawingArea().getWorldPoint(new Point((int) rect.getCenterX(), (int) rect.getCenterY())));

		IPoint3d pw = new IPoint3d(limits.getCenterX(), limits.getCenterY(), 0.0);
		IPoint3d pv = new IPoint3d(((PostpView) this.view).getDrawingArea().getWorldPoint(new Point((int) rect.getCenterX(), (int) rect.getCenterY())));

		//System.out.println("Pw: "+pw.getX()+" "+pw.getY());
		//System.out.println("Pv: "+pv.getX()+" "+pv.getY());

		double distX = Math.abs(pv.getX() - pw.getX());
		double distY = Math.abs(pv.getY() - pw.getY());

		limits.x = limits.x - distX;
		limits.y = limits.y - distY;
		limits.width = limits.width - distX;
		limits.height = limits.height - distY;
		((PostpView) this.view).getViewState().setLimits(limits);
		((PostpView) this.view).getDrawingArea().setZoom(limits);
	}

	/**
	 * The method find the max and minimum to x and y coordinates of the draw's
	 * points
	 * @return limits the draw's limits
	 */
	/** {@inheritDoc} */
	@Override
	protected synchronized Rectangle2D.Double findMinMax() {
		IMatrix m = new IMatrix(4, 4);
		m = geoTransform.getMatrix();
		IMatrix pt = new IMatrix(1, 4);

		double xMin = ((this.vertices.get(0)).getCoords()).getX();
		double yMin = ((this.vertices.get(0)).getCoords()).getY();
		double xMax = ((this.vertices.get(0)).getCoords()).getX();
		double yMax = ((this.vertices.get(0)).getCoords()).getY();

		for (int i = 0; i < this.vertices.size(); i++) {
			pt.setElement(0, 0, ((this.vertices.get(i)).getCoords()).getX());
			pt.setElement(0, 1, ((this.vertices.get(i)).getCoords()).getY());
			pt.setElement(0, 2, ((this.vertices.get(i)).getCoords()).getZ());
			pt.setElement(0, 3, 1);
			pt.mul(m);

			if (pt.getElement(0, 0) <= xMin) {
				xMin = pt.getElement(0, 0);
			}
			if (pt.getElement(0, 1) <= yMin) {
				yMin = pt.getElement(0, 1);
			}
			if (pt.getElement(0, 0) >= xMax) {
				xMax = pt.getElement(0, 0);
			}
			if (pt.getElement(0, 1) >= yMax) {
				yMax = pt.getElement(0, 1);
			}
		}

		// yMin -= 0.000005;
		// yMax += 0.000005;
		// xMin -= 0.000005;
		// xMax += 0.000005;
		Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax, yMax);
		//Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, Math.abs(xMax - xMin), Math.abs(yMax - yMin));
		return limits;
	}

	/**
	 * The method draws the global axis.
	 * @param g the java graphics 2D
	 */
	private synchronized void drawGlobalAxis(Graphics2D g) {
		Draw draw;
		// Drawing the global axis
		g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		if (this.view.getViewState().getBgcolor().getRed() == 0 && this.view.getViewState().getBgcolor().getGreen() == 0 && this.view.getViewState().getBgcolor().getBlue() == 0 || this.view.getViewState().getBgcolor() == Color.BLACK || this.view.getViewState().getBgcolor() == Color.black) {
			g.setColor(Color.lightGray);
		} else {
			g.setColor(Color.BLACK);
		}
		draw = new AxisDrawGlobal();
		draw.setAngle(0);
		((AxisDrawGlobal) draw).setLabel1("X");
		((AxisDrawGlobal) draw).setLabel2("Y");
		((AxisDrawGlobal) draw).setLabel3("Z");

		draw.setLocation(new Point(25, ((PostpView) this.view).getDrawingArea().getHeight() - 25));
		draw.draw(g);
	}

	/**
	 * The method draws the local axis.
	 * @param g the java graphics 2D
	 */
	private synchronized void drawLocalAxis(Graphics2D g) {
		IPoint3d vb = barycenter.getCoords();
		AxisDrawLocal axisDrawLocal = new AxisDrawLocal(vb, this.view, vb);
		axisDrawLocal.draw(g);
	}

	/** {@inheritDoc} */
	@Override
	public Vertex getBarycenter() {
		return barycenter;
	}

	/** {@inheritDoc} */
	@Override
	public Vertex computeBarycenter() {
		this.barycenter = ComputationalGeometry.barycentre(this.vertices);
		return this.barycenter;
	}

	/** {@inheritDoc} */
	@Override
	public void setBarycenter(Vertex baricenter) {
		this.barycenter = baricenter;
	}

	/**
	 * The method return the internal frame associated with this controller.
	 * @return the internal frame
	 */
	public InternalInterfacePostp getIntFrame() {
		return intFrame;
	}

	/**
	 * The method sets the internal frame.
	 * @param intFrame the internal frame.
	 */
	public void setIntFrame(InternalInterfacePostp intFrame) {
		this.intFrame = intFrame;
	}

	/** {@inheritDoc} */
	@Override
	public void clearComposers() {
		this.getComposers().clear();
	}

	/** {@inheritDoc} */
	@Override
	public void addComposer(Composable c) {
		this.getComposers().add(c);
	}

	/** {@inheritDoc} */
	@Override
	public void removeComposer(String label) {
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable c = it.next();
			if (c.getLabel().trim().equals(label)) {
				this.getComposers().remove(c);
				break;
			}
		}
	}

	/**
	 * The method return the getModelFemMesh.
	 * @return the modelFemMesh
	 */
	public HalfEdgeDataStructure getModelFemMesh() {
		return modelFemMesh;
	}

	/**
	 * The method sets the HalfEdgeDataStructure.
	 * @param modelFemMesh the modelFemMesh to set
	 */
	public void setModelFemMesh(HalfEdgeDataStructure modelFemMesh) {
		this.modelFemMesh = modelFemMesh;
	}

	/**
	 * The method return the getModelDegenerationMesh.
	 * @return the modelDegenerationMesh
	 */
	public HalfEdgeDataStructure getModelDegenerationMesh() {
		return modelDegenerationMesh;
	}

	/**
	 * The method sets the HalfEdgeDataStructure.
	 * @param modelDegenerationMesh the modelDegenerationMesh to set
	 */
	public void setModelDegenerationMesh(HalfEdgeDataStructure modelDegenerationMesh) {
		this.modelDegenerationMesh = modelDegenerationMesh;
	}

	/**
	 * The method return the getView.
	 * @return the view
	 */
	@Override
	public IView getView() {
		return view;
	}

	/**
	 * The method sets the IView.
	 * @param view the view to set
	 */
	@Override
	public void setView(IView view) {
		this.view = view;
	}

	/**
	 * The method return the getFaces.
	 * @return the faces
	 */
	public LinkedList<Face> getFaces() {
		return faces;
	}

	/**
	 * The method sets the LinkedList.
	 * @param faces the faces to set
	 */
	public void setFaces(LinkedList<Face> faces) {
		this.faces = faces;
	}

	/**
	 * The method return the getEdges.
	 * @return the edges
	 */
	public LinkedList<Edge> getEdges() {
		return edges;
	}

	/**
	 * The method sets the LinkedList.
	 * @param edges the edges to set
	 */
	public void setEdges(LinkedList<Edge> edges) {
		this.edges = edges;
	}

	/**
	 * The method return the getVertices.
	 * @return the vertices
	 */
	public LinkedList<Vertex> getVertices() {
		return vertices;
	}

	/**
	 * The method sets the LinkedList.
	 * @param vertices the vertices to set
	 */
	public void setVertices(LinkedList<Vertex> vertices) {
		this.vertices = vertices;
	}

	/**
	 * The method return the getGaussVertex.
	 * @return the gaussVertex
	 */
	public LinkedList<Vertex> getGaussVertex() {
		return gaussVertex;
	}

	/**
	 * The method sets the LinkedList.
	 * @param gaussVertex the gaussVertex to set
	 */
	public void setGaussVertex(LinkedList<Vertex> gaussVertex) {
		this.gaussVertex = gaussVertex;
	}

	/**
	 * The method return the getKey.
	 * @return the key
	 */
	public String getKey() {
		return key;
	}

	/**
	 * The method sets the String.
	 * @param key the key to set
	 */
	public void setKey(String key) {
		this.key = key;
	}

	/**
	 * The method return the getResLimits.
	 * @return the resLimits
	 */
	public LinkedList<Double> getResLimits() {
		return resLimits;
	}

	/**
	 * The method sets the LinkedList.
	 * @param resLimits the resLimits to set
	 */
	public void setResLimits(LinkedList<Double> resLimits) {
		this.resLimits = resLimits;
	}

	/**
	 * The method return the getScaleColorsVisualizable.
	 * @return the scaleColorsVisualizable
	 */
	public ScaleColorsVisualizable getScaleColorsVisualizable() {
		return scaleColorsVisualizable;
	}

	/**
	 * The method sets the ScaleColorsVisualizable.
	 * @param scaleColorsVisualizable the scaleColorsVisualizable to set
	 */
	public void setScaleColorsVisualizable(ScaleColorsVisualizable scaleColorsVisualizable) {
		this.scaleColorsVisualizable = scaleColorsVisualizable;
	}

	/**
	 * The method return the getGeoTransform.
	 * @return the geoTransform
	 */
	public GeometricTransformation getGeoTransform() {
		return geoTransform;
	}

	/**
	 * The method sets the GeometricTransformation.
	 * @param geoTransform the geoTransform to set
	 */
	public void setGeoTransform(GeometricTransformation geoTransform) {
		this.geoTransform = geoTransform;
	}

	/**
	 * The method return the getFacesComposer.
	 * @return the facesComposer
	 */
	public FacesComposer getFacesComposer() {
		return facesComposer;
	}

	/**
	 * The method sets the FacesComposer.
	 * @param facesComposer the facesComposer to set
	 */
	public void setFacesComposer(FacesComposer facesComposer) {
		this.facesComposer = facesComposer;
	}

	/**
	 * The method return the getContoursNodalResultsComposer.
	 * @return the contoursNodalResultsComposer
	 */
	public ContoursNodalResultsComposer getContoursNodalResultsComposer() {
		return contoursNodalResultsComposer;
	}

	/**
	 * The method sets the ContoursNodalResultsComposer.
	 * @param contoursNodalResultsComposer the contoursNodalResultsComposer to
	 *            set
	 */
	public void setContoursNodalResultsComposer(ContoursNodalResultsComposer contoursNodalResultsComposer) {
		this.contoursNodalResultsComposer = contoursNodalResultsComposer;
	}

	/**
	 * The method return the getContoursElementResultsComposer.
	 * @return the contoursElementResultsComposer
	 */
	public ContoursElementResultsComposer getContoursElementResultsComposer() {
		return contoursElementResultsComposer;
	}

	/**
	 * The method sets the ContoursElementResultsComposer.
	 * @param contoursElementResultsComposer the contoursElementResultsComposer
	 *            to set
	 */
	public void setContoursElementResultsComposer(ContoursElementResultsComposer contoursElementResultsComposer) {
		this.contoursElementResultsComposer = contoursElementResultsComposer;
	}

	/**
	 * The method return the getNodalLoadsComposer.
	 * @return the nodalLoadsComposer
	 */
	public NodalLoadsComposer getNodalLoadsComposer() {
		return nodalLoadsComposer;
	}

	/**
	 * The method sets the NodalLoadsComposer.
	 * @param nodalLoadsComposer the nodalLoadsComposer to set
	 */
	public void setNodalLoadsComposer(NodalLoadsComposer nodalLoadsComposer) {
		this.nodalLoadsComposer = nodalLoadsComposer;
	}

	/**
	 * The method return the getEdgesComposer.
	 * @return the edgesComposer
	 */
	public EdgesComposer getEdgesComposer() {
		return edgesComposer;
	}

	/**
	 * The method sets the EdgesComposer.
	 * @param edgesComposer the edgesComposer to set
	 */
	public void setEdgesComposer(EdgesComposer edgesComposer) {
		this.edgesComposer = edgesComposer;
	}

	/**
	 * The method return the getEdgesStateComposer.
	 * @return the edgesStateComposer
	 */
	public EdgesStateComposer getEdgesStateComposer() {
		return edgesStateComposer;
	}

	/**
	 * The method sets the EdgesStateComposer.
	 * @param edgesStateComposer the edgesStateComposer to set
	 */
	public void setEdgesStateComposer(EdgesStateComposer edgesStateComposer) {
		this.edgesStateComposer = edgesStateComposer;
	}

	/**
	 * The method return the getVerticesComposer.
	 * @return the verticesComposer
	 */
	public VerticesComposer getVerticesComposer() {
		return verticesComposer;
	}

	/**
	 * The method sets the VerticesComposer.
	 * @param verticesComposer the verticesComposer to set
	 */
	public void setVerticesComposer(VerticesComposer verticesComposer) {
		this.verticesComposer = verticesComposer;
	}

	/**
	 * The method return the getDegenerationComposer.
	 * @return the degenerationComposer
	 */
	public DegenerationComposer getDegenerationComposer() {
		return degenerationComposer;
	}

	/**
	 * The method sets the DegenerationComposer.
	 * @param degenerationComposer the degenerationComposer to set
	 */
	public void setDegenerationComposer(DegenerationComposer degenerationComposer) {
		this.degenerationComposer = degenerationComposer;
	}

	/**
	 * The method return the getModalAnalysisComposer.
	 * @return the modalAnalysisComposer
	 */
	public ModalAnalysisComposer getModalAnalysisComposer() {
		return modalAnalysisComposer;
	}

	/**
	 * The method sets the ModalAnalysisComposer.
	 * @param modalAnalysisComposer the modalAnalysisComposer to set
	 */
	public void setModalAnalysisComposer(ModalAnalysisComposer modalAnalysisComposer) {
		this.modalAnalysisComposer = modalAnalysisComposer;
	}

	/**
	 * The method return the getElementValuesComposer.
	 * @return the elementValuesComposer
	 */
	public ElementValuesComposer getElementValuesComposer() {
		return elementValuesComposer;
	}

	/**
	 * The method sets the ElementValuesComposer.
	 * @param elementValuesComposer the elementValuesComposer to set
	 */
	public void setElementValuesComposer(ElementValuesComposer elementValuesComposer) {
		this.elementValuesComposer = elementValuesComposer;
	}

	/**
	 * The method return the getVisibleVerticesList.
	 * @return the visibleVerticesList
	 */
	public ArrayList<Vertex> getVisibleVerticesList() {
		return visibleVerticesList;
	}

	/**
	 * The method sets the ArrayList.
	 * @param visibleVerticesList the visibleVerticesList to set
	 */
	public void setVisibleVerticesList(ArrayList<Vertex> visibleVerticesList) {
		this.visibleVerticesList = visibleVerticesList;
	}

	/**
	 * The method return the getVisibleFacesList.
	 * @return the visibleFacesList
	 */
	public ArrayList<Face> getVisibleFacesList() {
		return visibleFacesList;
	}

	/**
	 * The method sets the ArrayList.
	 * @param visibleFacesList the visibleFacesList to set
	 */
	public void setVisibleFacesList(ArrayList<Face> visibleFacesList) {
		this.visibleFacesList = visibleFacesList;
	}

	/**
	 * The method return the getVisibleEdgesList.
	 * @return the visibleEdgesList
	 */
	public ArrayList<Edge> getVisibleEdgesList() {
		return visibleEdgesList;
	}

	/**
	 * The method sets the ArrayList.
	 * @param visibleEdgesList the visibleEdgesList to set
	 */
	public void setVisibleEdgesList(ArrayList<Edge> visibleEdgesList) {
		this.visibleEdgesList = visibleEdgesList;
	}

	/**The method return the getMeshTriangleComposer.
	 * @return the meshTriangleComposer
	 */
	public MeshTriangleComposer getMeshTriangleComposer() {
		return meshTriangleComposer;
	}

	/**The method sets the MeshTriangleComposer.
	 * @param meshTriangleComposer the meshTriangleComposer to set
	 */
	public void setMeshTriangleComposer(MeshTriangleComposer meshTriangleComposer) {
		this.meshTriangleComposer = meshTriangleComposer;
	}

	/**
	 * @return the diagramsComposer
	 */
	public DiagramsComposer getDiagramsComposer() {
		return diagramsComposer;
	}

	/**
	 * @param diagramsComposer the diagramsComposer to set
	 */
	public void setDiagramsComposer(DiagramsComposer diagramsComposer) {
		this.diagramsComposer = diagramsComposer;
	}

	/**
	 * @return the keyDiagram
	 */
	public String getKeyDiagram() {
		return keyDiagram;
	}

	/**
	 * @param keyDiagram the keyDiagram to set
	 */
	public void setKeyDiagram(String keyDiagram) {
		this.keyDiagram = keyDiagram;
	}

}
