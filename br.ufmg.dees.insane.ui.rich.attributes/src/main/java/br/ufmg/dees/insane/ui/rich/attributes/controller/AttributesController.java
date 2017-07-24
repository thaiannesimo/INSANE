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

package br.ufmg.dees.insane.ui.rich.attributes.controller;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.draw.PointDraw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.DeleteVertexFace;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

/**
 * The mesh/attributes controller for the model.
 * 
 * @author Vilela, Carlos Henrique Belem & Cordeiro, Debora Coelho, Tulio
 *         Antunes
 * @since 24 July 2009 Last Update: December 2012
 */
public class AttributesController extends Controller {

  private IView view;
  private FacesComposer facesComposer;
  private EdegesComposer edgesComposer;
  private VerticesComposer nodesComposer;
  private RestraintsComposer restraintsComposer;
  private SpringsComposer springsComposer;
  private PreDiscplacementsComposer preDiscplacementsComposer;
  private ReleasesComposer releasesComposer;
  private TemperatureComposer temperatureComposer;
  private PreStrainComposer preStrainComposer;
  private NodalLoadsComposer nodalLoadsComposer;
  private ElementLoadsComposer elementLoadsComposer;
  private DiscontinuityComposer discontinuitiesComposer;
  private SteelReinforcingBarsComposer steelReinforcingBarsComposer;
  private InternalInterfaceAttributes intFrame;
  private LinkedList<Vertex> vertices;

  // private HashMap<String, ArrayList<String>> visibleLoads = new
  // HashMap<String,
  // ArrayList<String>>();
  // private String visibleLoadCombination = "";
  // ****************************************************************************

  /**
   * The constructor method xyplot_controller, initializes IView.
   * 
   * @param vs a IView
   * @see XYPlotInterface
   */
  public AttributesController(IView vs) {
    this.view = vs;
    super.setView(vs);
    // this.setSelections(new ArrayList<Object>());
    // this.setBarycenter(new Vertex("", new IPoint3d(0, 0, 0)));
  }

  // ****************************************************************************

  @Override
  public void init() {
    this.clearComposers();

    facesComposer = new FacesComposer(this.view, this.getModel());
    facesComposer.getVisualizable().setIsOn(true);
    this.addComposer(facesComposer);

    edgesComposer = new EdegesComposer(this.view, this.getModel());
    edgesComposer.getVisualizable().setIsOn(true);
    this.addComposer(edgesComposer);

    nodesComposer = new VerticesComposer(this.view, this.getModel());
    nodesComposer.getVisualizable().setIsOn(true);
    this.addComposer(nodesComposer);

    restraintsComposer = new RestraintsComposer(this.view, this.getModel());
    restraintsComposer.getVisualizable().setIsOn(true);
    this.addComposer(restraintsComposer);

    springsComposer = new SpringsComposer(this.view, this.getModel());
    springsComposer.getVisualizable().setIsOn(true);
    this.addComposer(springsComposer);

    preDiscplacementsComposer = new PreDiscplacementsComposer(this.view, this.getModel());
    preDiscplacementsComposer.getVisualizable().setIsOn(true);
    this.addComposer(preDiscplacementsComposer);

    releasesComposer = new ReleasesComposer(this.view, this.getModel());
    releasesComposer.getVisualizable().setIsOn(true);
    this.addComposer(releasesComposer);

    temperatureComposer = new TemperatureComposer(this.view, this.getModel());
    temperatureComposer.getVisualizable().setIsOn(true);
    this.addComposer(temperatureComposer);

    preStrainComposer = new PreStrainComposer(this.view, this.getModel());
    preStrainComposer.getVisualizable().setIsOn(true);
    this.addComposer(preStrainComposer);

    nodalLoadsComposer = new NodalLoadsComposer(this.view, this.getModel());
    nodalLoadsComposer.getVisualizable().setIsOn(true);
    this.addComposer(nodalLoadsComposer);

    elementLoadsComposer = new ElementLoadsComposer(this.view, this.getModel());
    elementLoadsComposer.getVisualizable().setIsOn(true);
    this.addComposer(elementLoadsComposer);

    discontinuitiesComposer = new DiscontinuityComposer(this.view, this.getModel());
    discontinuitiesComposer.getVisualizable().setIsOn(true);
    this.addComposer(discontinuitiesComposer);
    
    if (intFrame.getCombinable() instanceof PlaneStaticAnalysis) {
      steelReinforcingBarsComposer = new SteelReinforcingBarsComposer(this.view, ((PlaneStaticAnalysis) intFrame.getCombinable()).getBarsDataStructure());
      steelReinforcingBarsComposer.getVisualizable().setIsOn(true);
      this.addComposer(steelReinforcingBarsComposer);      
    }
    
  }

  /** Composes the lists of draws. */
  @Override
  public void compose() {
    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()
          || (composable instanceof VerticesComposer && this.getSelectedVerticesList().size() != 0)) {
        composable.compose();
      }
    }

  } // end Compose

  /**
   * Draw the composed model - The draws list.
   * 
   * @param dr The JOGL Graphics.
   */
  public synchronized void display(GLAutoDrawable dr) {
    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()
          || (composable instanceof VerticesComposer && this.getSelectedVerticesList().size() != 0)) {
        composable.display(dr);
      }
    }
  }

  /**
   * The method set the half-edge models of this controller.
   * 
   * @param model model.
   */
  public synchronized void setModel(HalfEdgeDataStructure model) {
    super.setModel(model);

    this.init();

    // Iterator<Composable> it = this.getComposers().iterator();
    // while (it.hasNext()) {
    // Composable composable = it.next();
    // if (composable.getVisualizable().isOn()) {
    // composable.setDataStructure(model);
    // }
    // }
    this.vertices = model.getVerticesList();
    this.setBarycenter(ComputationalGeometry.barycentre(this.vertices));
  }

  @Override
  public void add(Object obj) {
  }

  @Override
  public void remove(Object obj) {

  }

  /** Remove all draw elements. */
  @Override
  public void removeAll() {
  }

  @Override
  public List<ArrayList<Object>> removeSelection() {
    ArrayList<ArrayList<Object>> sel = new ArrayList<ArrayList<Object>>();

    if (!this.getPointsDraw().isEmpty()) {
      ListIterator<PointDraw> itrPt = this.getPointsDraw().listIterator();
      while (itrPt.hasNext()) {
        PointDraw pd = (PointDraw) itrPt.next();
        if (pd.isSelected()) {
          Vertex vert = (Vertex) pd.getRepresents();
          this.getSelections().remove(vert);
          DeleteVertexFace opKVF = new DeleteVertexFace(this.getModel());
          opKVF.removeVertex(vert);
          sel.add(opKVF.getObjectsRemoved());
        }
      }
    }

    this.compose();
    return sel;
  }

  /**
   * Verifies if contains a 2d point.
   * 
   * @param p2d The Point2D.
   * @return false
   */
  public boolean contains(Point2D p2d) {
    return false;
  }

  /**
   * Verifies if contains a 3d point.
   * 
   * @param p3d The IPoint3d.
   * @return false
   */
  public boolean contains(IPoint3d p3d) {
    return false;
  }

  @Override
  public Point pick(Point p) {
    return null;
  }

  @Override
  public boolean isSelected() {
    boolean control = false;

    ListIterator<PointDraw> itPts = this.getPointsDraw().listIterator();
    while (itPts.hasNext()) {
      PointDraw draw = itPts.next();
      if (draw.isSelected()) {
        control = true;
      }
    }

    return control;
  }

  /**
   * Return the represents of an draw object.
   * 
   * @param pView A Point
   * @return drawObj.getRepresents()
   */
  public Object getRepresents(Point pView) {
    // Points
    ListIterator<PointDraw> pts = this.getPointsDraw().listIterator();
    while (pts.hasNext()) {
      PointDraw drawObj = pts.next();
      if (drawObj.contains(pView)) {
        drawObj.setSelected(true);
        return drawObj.getRepresents();
      }
    }

    return null;

  }

  // ****************************************************************************

  @Override
  public Object get(Point2D po) {
    return null;
  }

  /**
   * Return the pointsDrawList.
   * 
   * @return composer.getPointsDrawList()
   */
  public ArrayList<PointDraw> getPointsDraw() {
    VerticesComposer composer = (VerticesComposer) this.getComposer(VerticesComposer.NODES_COMPOSER);
    return composer.getPointsDrawList();
  }

  /**
   * Return the lineDrawList.
   * 
   * @return composer.getClosedFacesDrawList();
   */
  public ArrayList<LineDraw> getLinesDraw() {
    EdegesComposer composer = (EdegesComposer) this.getComposer(EdegesComposer.ELEMENTS_COMPOSER);
    return composer.getLineDrawList();
  }

  // ****************************************************************************

  /**
   * @return the intFrame
   */
  public InternalInterfaceAttributes getIntFrame() {
    return intFrame;
  }

  /**
   * @param intFrame the intFrame to set
   */
  public void setIntFrame(InternalInterfaceAttributes intFrame) {
    this.intFrame = intFrame;
  }

  @Override
  public Vertex computeBarycenter() {
    this.setBarycenter(ComputationalGeometry.barycentre(this.getModel().getVerticesList()));
    return this.getBarycenter();
  }

  // ****************************************************************************

  /** Select only all vertex. */
  public void selectAllVertex() {
    VerticesComposer composer = (VerticesComposer) this.getComposer(VerticesComposer.NODES_COMPOSER);
    composer.selectAll();
  }

  /** Select only all elements. */
  public void selectAllElements() {
    EdegesComposer composer = (EdegesComposer) this.getComposer(EdegesComposer.ELEMENTS_COMPOSER);
    composer.selectAll();
  }

} // end of this class
