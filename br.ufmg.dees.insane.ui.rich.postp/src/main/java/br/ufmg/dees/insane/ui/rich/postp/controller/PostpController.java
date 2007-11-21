/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.ui.rich.postp.controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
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
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postp.view.ScaleColorsVisualizable;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The post-processor controller for this application.
 * 
 * @author Penna, Samuel & Pitangueira, Roque
 * @since april 2005
 */
public class PostpController extends Controller{

    private HalfEdgeDataStructure modelFemMesh;
    private HalfEdgeDataStructure modelDegenerationMesh;
    private IView view;

    private final ArrayList<Composable> composers = new ArrayList<Composable>();

    @SuppressWarnings("unused")
    private LinkedList<Face> faces;
    private LinkedList<Edge> edges;
    private LinkedList<Vertex> vertices;
    private LinkedList<Vertex> gaussVertex;

    private String key = "";
    private LinkedList<Double> resLimits = new LinkedList<Double>();

    private ScaleColorsVisualizable scaleColorsVisualizable;
    private GeometricTransformation geoTransform;
    private Vertex barycenter;
    private InternalInterfacePostp intFrame;

    private RestraintsComposer restraintsComposer;
    private FacesComposer facesComposer;
    private ContoursNodalResultsComposer contoursNodalResultsComposer;
    private ContoursElementResultsComposer contoursElementResultsComposer;
    private NodalLoadsComposer nodalLoadsComposer;
    private EdgesComposer edgesComposer;
    private VerticesComposer verticesComposer;
    private DegenerationComposer degenerationComposer;
    private ModalAnalysisComposer modalAnalysisComposer;
    private ElementValuesComposer elementValuesComposer;

    /**
     * The constructor method initializes the models of this controller.
     * @param vs The view of this controller. 
     */
    public PostpController(IView vs){
        this.faces = new LinkedList<Face>();
        this.edges = new LinkedList<Edge>();
        this.vertices = new LinkedList<Vertex>();
        this.gaussVertex = new LinkedList<Vertex>();
        this.view = vs;
        this.barycenter = ComputationalGeometry.barycentre(this.vertices);
        this.setGeometricTransform();
    }

    /**
     * The constructor default, initializes geoTransform
     */
    public PostpController(){
        this.barycenter = ComputationalGeometry.barycentre(this.vertices);
        this.setGeometricTransform();
    }

    private void setGeometricTransform(){
        this.geoTransform = ((PostpViewState)this.view.getViewState()).getGeoTransform();
    }

    @Override
    public void init() {
        this.clearComposers();

        restraintsComposer = new RestraintsComposer(this.view,this.vertices);
        restraintsComposer.getVisualizable().setIsOn(true);
        this.addComposer(restraintsComposer);

        facesComposer = new FacesComposer(this.view,this.modelFemMesh);
        facesComposer.getVisualizable().setIsOn(true);
        this.addComposer(facesComposer);

        contoursNodalResultsComposer = new ContoursNodalResultsComposer(this.view,this.modelFemMesh);
        contoursNodalResultsComposer.getVisualizable().setIsOn(true);
        this.addComposer(contoursNodalResultsComposer);

        contoursElementResultsComposer = new ContoursElementResultsComposer(this.view,this.modelFemMesh, this.modelDegenerationMesh);
        contoursElementResultsComposer.getVisualizable().setIsOn(true);
        this.addComposer(contoursElementResultsComposer);

        nodalLoadsComposer = new NodalLoadsComposer(this.view,this.vertices);
        nodalLoadsComposer.getVisualizable().setIsOn(true);
        this.addComposer(nodalLoadsComposer);

        edgesComposer = new EdgesComposer(this.view,this.edges);
        edgesComposer.getVisualizable().setIsOn(true);
        this.addComposer(edgesComposer);

        verticesComposer = new VerticesComposer(this.view,this.vertices);
        verticesComposer.getVisualizable().setIsOn(true);
        this.addComposer(verticesComposer);

        modalAnalysisComposer = new ModalAnalysisComposer(this.view,this.modelFemMesh);
        modalAnalysisComposer.reset();
        modalAnalysisComposer.getVisualizable().setIsOn(false);
        this.addComposer(modalAnalysisComposer);

        degenerationComposer = new DegenerationComposer(this.view,this.gaussVertex);
        degenerationComposer.getVisualizable().setIsOn(true);
        this.addComposer(degenerationComposer);
        
        elementValuesComposer = new ElementValuesComposer(this.view,this.modelFemMesh);
        elementValuesComposer.getVisualizable().setIsOn(true);
        this.addComposer(elementValuesComposer);

    }

    /**
     * The method set the half-edge models of this controller.
     * @param heModelList The list of the models.
     */
    public synchronized void setModel(ArrayList<HalfEdgeDataStructure> heModelList){
        if(heModelList.size() == 2){
            this.modelFemMesh = heModelList.get(0);
            this.modelDegenerationMesh = heModelList.get(1);
            this.gaussVertex = modelDegenerationMesh.getVerticesList();
            this.edges = modelFemMesh.getEdgesList();
            this.vertices = modelFemMesh.getVerticesList();
            this.faces = modelFemMesh.getFacesList();
            this.barycenter = ComputationalGeometry.barycentre(this.vertices);
        }else{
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
     * The method set
     * 
     * @param newView a new
     */
    public void setView(PostpView newView){
        this.view = newView;
        scaleColorsVisualizable = ((PostpViewState)((PostpView)this.view).getViewState()).getScaleColorsViewState();
    }

    @Override
    public synchronized void draw(Graphics2D g){
        view.getDrawingArea().setBackground(this.view.getViewState().bgcolor);

        IMatrix m = geoTransform.getMatrix();
        IMatrix pt = new IMatrix(1, 4);
        pt.setElement(0, 0, this.barycenter.getCoords().x);
        pt.setElement(0, 1, this.barycenter.getCoords().y);
        pt.setElement(0, 2, this.barycenter.getCoords().z);
        pt.setElement(0, 3, 1);
        pt.mul(m);
        double x = pt.getElement(0, 0);
        double y = pt.getElement(0, 1);
        double z = pt.getElement(0, 2);
        this.barycenter.setCoords(new IPoint3d(x, y, z));

        Composable composable;
        Iterator<Composable> it = composers.iterator();
        while(it.hasNext()){
            composable = it.next();
            if(composable.getVisualizable().isOn()){
                composable.draw(g);
            }
        }

        if(this.scaleColorsVisualizable.isScaleContoursOnOff()){
            if(this.scaleColorsVisualizable.getScalePosition().equals("Left")){
                drawScaleLeft(g);
            }
            if(this.scaleColorsVisualizable.getScalePosition().equals("Right")){
                drawScaleRight(g);
            }
            if(this.scaleColorsVisualizable.getScalePosition().equals("Bottom")){
                drawScaleBottom(g);
            }
            if(this.scaleColorsVisualizable.getScalePosition().equals("Top")){
                drawScaleTop(g);
            }
        }

        if(((PostpViewState)this.view.getViewState()).isGlobalAxisOn()){
            this.drawGlobalAxis(g);
        }

        if(((PostpViewState)this.view.getViewState()).isLocalAxisOn()){
            this.drawLocalAxis(g);
        }

    }

    private void drawScaleLeft(Graphics2D g){
        view.getDrawingArea().setBackground(this.view.getViewState().bgcolor);

        if(this.scaleColorsVisualizable.isScaleContoursOnOff()){

            if(this.scaleColorsVisualizable.isBackgroundOnOff()){
                g.setColor(this.view.getViewState().bgcolor);
                g.fillRect(0, 0, 125, this.view.getDrawingArea().getHeight());
                g.setStroke(new BasicStroke((float)(this.view.getViewState().gridLineWidth), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(this.view.getViewState().gridColor);
            }

            // drawing the contour range scale
            LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
            int deltaY = 25;
            int factor = 12;
            for(int i = 0;i < palette.size();i++){
                g.setColor(palette.get(i));
                if(palette.size() == 32){
                    g.fillRect(5, 10 + deltaY, 15, factor);
                    deltaY = deltaY + factor;
                }else if(palette.size() == 8){
                    g.fillRect(5, 10 + deltaY, 15, 4 * factor);
                    deltaY = deltaY + 4 * factor;
                }
            }

            if(this.view.getViewState().bgcolor.getRed() == 0 && this.view.getViewState().bgcolor.getGreen() == 0 && this.view.getViewState().bgcolor.getBlue() == 0 || this.view.getViewState().bgcolor == Color.BLACK || this.view.getViewState().bgcolor == Color.black){
                g.setColor(Color.WHITE);
            }else{
                g.setColor(Color.BLACK);
            }

            g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                g.drawRect(5, 35, 15, 384);
            }
            // drawing the values of contour range scale
            NumberFormat f;
            f = NumberFormat.getNumberInstance(Locale.UK);
            f.setMaximumFractionDigits(((PostpViewState)this.view.getViewState()).getFracDigits());

            deltaY = 25;

            Font temp = g.getFont();
            g.setFont(new Font("Arial", Font.PLAIN, 10));
            for(int i = 0;i < resLimits.size();i++){
                g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                if(palette.size() == 32){
                    if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                        g.drawLine(20, 10 + deltaY, 25, 10 + deltaY);
                        g.drawString(f.format(resLimits.get(i)), 27, 10 + deltaY);
                    }
                    deltaY += 12 * 8;
                    i += 7;
                }else if(palette.size() == 8){
                    if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                        g.drawLine(20, 10 + deltaY, 25, 10 + deltaY);
                        g.drawString(f.format(resLimits.get(i)), 27, 10 + deltaY);
                    }
                    deltaY += 12 * 8;
                    i += 1;
                }
            }

            if(palette.size() == 32){
                if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                    g.drawLine(20, 10 + deltaY, 25, 10 + deltaY);
                    g.drawString(f.format(resLimits.get(resLimits.size() - 1)), 27, 10 + deltaY);
                }
            }else if(palette.size() == 8){
                if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                    g.drawLine(20, 10 + 384, 25, 10 + deltaY);
                }
                g.drawString(f.format(resLimits.get(resLimits.size() - 1)), 27, 10 + deltaY);
            }

            if(this.scaleColorsVisualizable.getInfoPosition().equals("TL1")){
                g.drawString("Value: " + this.key, 5, 35);
                g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 55);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 75);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("BL2")){
                g.drawString("Value: " + this.key, 5, 430);
                g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 450);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 10 + 470);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("TR3")){
                g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, 75);
                g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, 55);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, 35);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("BR4")){
                g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState)this.view.getViewState()).getFracDigits(), 450);
                g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState)this.view.getViewState()).getFracDigits(), 470);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState)this.view.getViewState()).getFracDigits(), 490);
            }
            g.setFont(temp);
        }
    }

    private void drawScaleRight(Graphics2D g){
        view.getDrawingArea().setBackground(this.view.getViewState().bgcolor);

        if(this.scaleColorsVisualizable.isScaleContoursOnOff()){
            if(this.scaleColorsVisualizable.isBackgroundOnOff()){
                g.setColor(this.view.getViewState().bgcolor);
                g.fillRect(this.view.getDrawingArea().getWidth() - 125, 0, this.view.getDrawingArea().getWidth(), this.view.getDrawingArea().getHeight());
                g.setStroke(new BasicStroke((float)(this.view.getViewState().gridLineWidth), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            }

            // drawing the contour range scale
            LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
            int deltaY = 25;
            int factor = 12;
            for(int i = 0;i < palette.size();i++){
                g.setColor(palette.get(i));
                if(palette.size() == 32){
                    g.fillRect(this.view.getDrawingArea().getWidth() - 20, deltaY, 15, factor);
                    deltaY = deltaY + factor;
                }else if(palette.size() == 8){
                    g.fillRect(this.view.getDrawingArea().getWidth() - 20, deltaY, 15, 4 * factor);
                    deltaY = deltaY + 4 * factor;
                }
            }

            if(this.view.getViewState().bgcolor.getRed() == 0 && this.view.getViewState().bgcolor.getGreen() == 0 && this.view.getViewState().bgcolor.getBlue() == 0 || this.view.getViewState().bgcolor == Color.BLACK || this.view.getViewState().bgcolor == Color.black){
                g.setColor(Color.WHITE);
            }else{
                g.setColor(Color.BLACK);
            }

            g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                g.drawRect(this.view.getDrawingArea().getWidth() - 20, 25, 15, 384);
            }

            // drawing the values of contour range scale
            NumberFormat f;
            f = NumberFormat.getNumberInstance(Locale.UK);
            f.setMaximumFractionDigits(((PostpViewState)this.view.getViewState()).getFracDigits());
            deltaY = 25;

            Font temp = g.getFont();
            g.setFont(new Font("Arial", Font.PLAIN, 10));
            for(int i = 0;i < resLimits.size();i++){
                g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if(palette.size() == 32){
                    if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                        g.drawLine(this.view.getDrawingArea().getWidth() - 20, deltaY, this.view.getDrawingArea().getWidth() - 25, deltaY);
                        g.drawString(f.format(resLimits.get(i)), this.view.getDrawingArea().getWidth() - 32 - 7 * ((PostpViewState)this.view.getViewState()).getFracDigits(), deltaY);
                    }
                    deltaY += 12 * 8;
                    i += 7;
                }else if(palette.size() == 8){
                    if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                        g.drawLine(this.view.getDrawingArea().getWidth() - 20, deltaY, this.view.getDrawingArea().getWidth() - 25, deltaY);
                        g.drawString(f.format(resLimits.get(i)), this.view.getDrawingArea().getWidth() - 32 - 7 * ((PostpViewState)this.view.getViewState()).getFracDigits(), deltaY);
                    }
                    deltaY += 12 * 8;
                    i += 1;
                }
            }
            if(palette.size() == 32){
                if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                    g.drawLine(this.view.getDrawingArea().getWidth() - 20, deltaY, this.view.getDrawingArea().getWidth() - 25, deltaY);
                    g.drawString(f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 32 - 7 * ((PostpViewState)this.view.getViewState()).getFracDigits(), deltaY);
                }
            }else if(palette.size() == 8){
                if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                    g.drawLine(this.view.getDrawingArea().getWidth() - 20, deltaY, this.view.getDrawingArea().getWidth() - 25, deltaY);
                    g.drawString(f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 32 - 7 * ((PostpViewState)this.view.getViewState()).getFracDigits(), deltaY);
                }
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("TL1")){
                g.drawString("Value: " + this.key, 5, 35);
                g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 55);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 75);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("BL2")){
                g.drawString("Value: " + this.key, 5, 430);
                g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 450);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 10 + 470);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("TR3")){
                g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, 35);
                g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, 55);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, 75);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("BR4")){
                g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState)this.view.getViewState()).getFracDigits(), 450);
                g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState)this.view.getViewState()).getFracDigits(), 470);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 85 - 7 * ((PostpViewState)this.view.getViewState()).getFracDigits(), 490);
            }
            g.setFont(temp);
        }
    }

    private void drawScaleBottom(Graphics2D g){
        view.getDrawingArea().setBackground(this.view.getViewState().bgcolor);

        if(this.scaleColorsVisualizable.isScaleContoursOnOff()){
            if(this.scaleColorsVisualizable.isBackgroundOnOff()){
                g.setColor(this.view.getViewState().bgcolor);
                g.fillRect(0, this.view.getDrawingArea().getHeight() - 65, this.view.getDrawingArea().getWidth(), 65);
                g.setStroke(new BasicStroke((float)(this.view.getViewState().gridLineWidth), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(this.view.getViewState().gridColor);
            }

            // drawing the contour range scale
            LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
            int deltaX = this.view.getDrawingArea().getWidth() / 2 - 240;
            int factor = 15;
            for(int i = 0;i < palette.size();i++){
                g.setColor(palette.get(i));
                if(palette.size() == 32){
                    g.fillRect(deltaX, this.view.getDrawingArea().getHeight() - 40, factor, 15);
                    deltaX += factor;
                }else if(palette.size() == 8){
                    g.fillRect(deltaX, this.view.getDrawingArea().getHeight() - 40, 4 * factor, 15);
                    deltaX += 4 * factor;
                }
            }

            if(this.view.getViewState().bgcolor.getRed() == 0 && this.view.getViewState().bgcolor.getGreen() == 0 && this.view.getViewState().bgcolor.getBlue() == 0 || this.view.getViewState().bgcolor == Color.BLACK || this.view.getViewState().bgcolor == Color.black){
                g.setColor(Color.WHITE);
            }else{
                g.setColor(Color.BLACK);
            }

            g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                g.drawRect(this.view.getDrawingArea().getWidth() / 2 - 240, this.view.getDrawingArea().getHeight() - 40, 480, 15);
            }

            // drawing the values of contour range scale
            NumberFormat f;
            f = NumberFormat.getNumberInstance(Locale.UK);
            f.setMaximumFractionDigits(((PostpViewState)this.view.getViewState()).getFracDigits());
            deltaX = this.view.getDrawingArea().getWidth() / 2 - 240;

            Font temp = g.getFont();
            g.setFont(new Font("Arial", Font.PLAIN, 10));
            for(int i = 0;i < resLimits.size();i++){
                g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if(palette.size() == 32){
                    if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                        g.drawLine(deltaX, this.view.getDrawingArea().getHeight() - 43, deltaX, this.view.getDrawingArea().getHeight() - 40);
                        g.drawString(f.format(resLimits.get(i)), deltaX - ((PostpViewState)this.view.getViewState()).getFracDigits() * 2, this.view.getDrawingArea().getHeight() - 45);
                    }
                    deltaX += 15 * 8;
                    i += 7;
                }else if(palette.size() == 8){
                    if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                        g.drawLine(deltaX, this.view.getDrawingArea().getHeight() - 43, deltaX, this.view.getDrawingArea().getHeight() - 40);
                        g.drawString(f.format(resLimits.get(i)), deltaX - ((PostpViewState)this.view.getViewState()).getFracDigits() * 2, this.view.getDrawingArea().getHeight() - 45);
                    }
                    deltaX += 15 * 8;
                    i += 1;
                }
            }
            if(palette.size() == 32){
                if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                    g.drawLine(deltaX, this.view.getDrawingArea().getHeight() - 43, deltaX, this.view.getDrawingArea().getHeight() - 40);
                    g.drawString(f.format(resLimits.get(resLimits.size() - 1)), deltaX - ((PostpViewState)this.view.getViewState()).getFracDigits() * 2, this.view.getDrawingArea().getHeight() - 45);
                }
            }else if(palette.size() == 8){
                if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                    g.drawLine(deltaX, this.view.getDrawingArea().getHeight() - 43, deltaX, this.view.getDrawingArea().getHeight() - 40);
                    g.drawString(f.format(resLimits.get(resLimits.size() - 1)), deltaX - ((PostpViewState)this.view.getViewState()).getFracDigits() * 2, this.view.getDrawingArea().getHeight() - 45);
                }
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("TL1")){
                g.drawString("Value: " + this.key, 5, 35);
                g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 55);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 75);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("BL2")){
                g.drawString("Value: " + this.key, 5, 430);
                g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 450);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 470);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("TR3")){
                g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, 75);
                g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, 55);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, 35);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("BR4")){
                g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 50);
                g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 30);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 10);
            }
            g.setFont(temp);
        }
    }

    private void drawScaleTop(Graphics2D g){
        // Draw draw;
        view.getDrawingArea().setBackground(this.view.getViewState().bgcolor);
        //nf = NumberFormat.getNumberInstance();

        if(this.scaleColorsVisualizable.isScaleContoursOnOff()){
            if(this.scaleColorsVisualizable.isBackgroundOnOff()){
                g.setColor(this.view.getViewState().bgcolor);
                g.fillRect(0, 0, this.view.getDrawingArea().getWidth(), 50);
                g.setStroke(new BasicStroke((float)(this.view.getViewState().gridLineWidth), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(this.view.getViewState().gridColor);
            }

            // drawing the contour range scale
            LinkedList<Color> palette = this.scaleColorsVisualizable.getColorsPalette();
            int deltaX = this.view.getDrawingArea().getWidth() / 2 - 240;
            int factor = 15;
            for(int i = 0;i < palette.size();i++){
                g.setColor(palette.get(i));
                if(palette.size() == 32){
                    g.fillRect(deltaX, 5, factor, 15);
                    deltaX += factor;
                }else if(palette.size() == 8){
                    g.fillRect(deltaX, 5, 4 * factor, 15);
                    deltaX += 4 * factor;
                }
            }
            if(this.view.getViewState().bgcolor.getRed() == 0 && this.view.getViewState().bgcolor.getGreen() == 0 && this.view.getViewState().bgcolor.getBlue() == 0 || this.view.getViewState().bgcolor == Color.BLACK || this.view.getViewState().bgcolor == Color.black){
                g.setColor(Color.WHITE);
            }else{
                g.setColor(Color.BLACK);
            }

            g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                g.drawRect(this.view.getDrawingArea().getWidth() / 2 - 240, 5, 480, 15);
            }

            // drawing the values of contour range scale
            NumberFormat f;
            f = NumberFormat.getNumberInstance(Locale.UK);
            f.setMaximumFractionDigits(((PostpViewState)this.view.getViewState()).getFracDigits());
            deltaX = this.view.getDrawingArea().getWidth() / 2 - 240;

            Font temp = g.getFont();
            g.setFont(new Font("Arial", Font.PLAIN, 10));
            for(int i = 0;i < resLimits.size();i++){
                g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if(palette.size() == 32){
                    if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                        g.drawLine(deltaX, 20, deltaX, 23);
                        g.drawString(f.format(resLimits.get(i)), deltaX - ((PostpViewState)this.view.getViewState()).getFracDigits() * 2, 40);
                    }
                    deltaX += 15 * 8;
                    i += 7;
                }else if(palette.size() == 8){
                    if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                        g.drawLine(deltaX, 20, deltaX, 23);
                        g.drawString(f.format(resLimits.get(i)), deltaX - ((PostpViewState)this.view.getViewState()).getFracDigits() * 2, 40);
                    }
                    deltaX += 15 * 8;
                    i += 1;
                }
            }
            if(palette.size() == 32){
                if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                    g.drawLine(deltaX, 20, deltaX, 23);
                    g.drawString(f.format(resLimits.get(resLimits.size() - 1)), deltaX - ((PostpViewState)this.view.getViewState()).getFracDigits() * 2, 40);
                }
            }else if(palette.size() == 8){
                if(this.scaleColorsVisualizable.isBoundaryOnOff()){
                    g.drawLine(deltaX, 20, deltaX, 23);
                    g.drawString(f.format(resLimits.get(resLimits.size() - 1)), deltaX - ((PostpViewState)this.view.getViewState()).getFracDigits() * 2, 40);
                }
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("TL1")){
                g.drawString("Value: " + this.key, 5, 35);
                g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 55);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 75);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("BL2")){
                g.drawString("Value: " + this.key, 5, 430);
                g.drawString("Min.: " + f.format(resLimits.get(0)), 5, 450);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), 5, 470);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("TR3")){
                g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, 75);
                g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, 55);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, 35);
            }
            if(this.scaleColorsVisualizable.getInfoPosition().equals("BR4")){
                g.drawString("Value: " + this.key, this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 50);
                g.drawString("Min.: " + f.format(resLimits.get(0)), this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 30);
                g.drawString("Max.: " + f.format(resLimits.get(resLimits.size() - 1)), this.view.getDrawingArea().getWidth() - 150, this.view.getDrawingArea().getHeight() - 10);
            }
            g.setFont(temp);
        }
    }

    @SuppressWarnings("unused")
    private double[] center(Edge e){
        LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
        verticesList.add(e.getVStart());
        verticesList.add(e.getVEnd());
        double x = 0;
        double y = 0;
        double z = 0;
        for(int i = 0;i < verticesList.size();i++){
            IMatrix m = new IMatrix(4, 4);
            m = geoTransform.getMatrix();
            IMatrix pt = new IMatrix(1, 4);
            pt.setElement(0, 0, (verticesList.get(i)).getCoords().x);
            pt.setElement(0, 1, (verticesList.get(i)).getCoords().y);
            pt.setElement(0, 2, (verticesList.get(i)).getCoords().z);
            pt.setElement(0, 3, 1);
            pt.mul(m);
            x += pt.getElement(0, 0);
            y += pt.getElement(0, 1);
            z += pt.getElement(0, 2);
        }
        double[] d = new double[2];
        d[0] = x / verticesList.size();
        d[1] = y / verticesList.size();
        return d;
    }

    @Override
    public void add(Object obj){

    }

    public boolean containsControl(Point2D po){
        return false;
    }

    @Override
    public void remove(Object obj){
    }

    @Override
    public List<ArrayList<Object>> removeSelection(){
        return null;
    }

    @Override
    public void removeAll(){
    }

    public boolean contains(Point2D po){
        return false;
    }

    public boolean contains(Point po){
        return false;
    }

    @Override
    public boolean contains(IPoint3d po){
        return false;
    }

    @Override
    public Point pick(Point p){
        return p;
    }

    @Override
    public void select(Point p){
        Iterator<Composable> it = this.composers.iterator();
        while(it.hasNext()) {
            it.next().select(p);
        }
    }

    @Override
    public void selectAll(){
    }

    @Override
    public void unSelectAll(){
    }

    @Override
    public ArrayList<Object> getSelection(){
        return this.getSelections();
    }

    @Override
    public synchronized void compose(){
        Iterator<Composable> it = this.getComposers().iterator();
        while(it.hasNext()){
            Composable composable = it.next();
            if(composable.getVisualizable().isOn()){
                composable.compose();
            }
        }
    }

    @Override
    public Object get(Point2D po){
        return null;
    }

    public String getPointData(Point po){
        return null;
    }

    public Object get(){
        return null;
    }

    /**
     * The method check if the draw is selected
     * 
     * @return true if there is any selected draw in the list.
     * @return false if there is no selected draw in the list.
     */
    @Override
    public boolean isSelected(){

        return false;
    }

    @Override
    public synchronized void fit(){
        Rectangle2D.Double limits = findMinMax();
        limits.x = limits.x - 0.15 * limits.getWidth();
        limits.y = limits.y - 0.15 * limits.getHeight();
        limits.width = 1.15 * limits.width;
        limits.height = 1.15 * limits.height;
        ((PostpView)this.view).getViewState().setLimits(limits);
        ((PostpView)this.view).getDrawingArea().setZoom(limits);
    }

    /**
     * The method find the max and minimum to x and y coordinates of the draw's points
     * 
     * @return limits the draw's limits
     */
    @Override
    protected synchronized Rectangle2D.Double findMinMax(){
        IMatrix m = new IMatrix(4, 4);
        m = geoTransform.getMatrix();
        IMatrix pt = new IMatrix(1, 4);

        double xMin = ((this.vertices.get(0)).getCoords()).x;
        double yMin = ((this.vertices.get(0)).getCoords()).y;
        double xMax = ((this.vertices.get(0)).getCoords()).x;
        double yMax = ((this.vertices.get(0)).getCoords()).y;

        for(int i = 0;i < this.vertices.size();i++){
            pt.setElement(0, 0, ((this.vertices.get(i)).getCoords()).x);
            pt.setElement(0, 1, ((this.vertices.get(i)).getCoords()).y);
            pt.setElement(0, 2, ((this.vertices.get(i)).getCoords()).z);
            pt.setElement(0, 3, 1);
            pt.mul(m);

            if(pt.getElement(0, 0) <= xMin)
                xMin = pt.getElement(0, 0);
            if(pt.getElement(0, 1) <= yMin)
                yMin = pt.getElement(0, 1);
            if(pt.getElement(0, 0) >= xMax)
                xMax = pt.getElement(0, 0);
            if(pt.getElement(0, 1) >= yMax)
                yMax = pt.getElement(0, 1);
        }

        yMin -= 0.000005;
        yMax += 0.000005;
        xMin -= 0.000005;
        xMax += 0.000005;

        Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax, yMax);
        return limits;
    }

    public HalfEdgeDataStructure getModelFemMesh(){
        return modelFemMesh;
    }

    public void setModelFemMesh(HalfEdgeDataStructure modelFemMesh){
        this.modelFemMesh = modelFemMesh;
    }

    public HalfEdgeDataStructure getModelGaussMesh(){
        return modelDegenerationMesh;
    }

    public void setModelGaussMesh(HalfEdgeDataStructure modelGaussMesh){
        this.modelDegenerationMesh = modelGaussMesh;
    }

    private synchronized void drawGlobalAxis(Graphics2D g){
        Draw draw;
        // Drawing the global axis
        g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if(this.view.getViewState().bgcolor.getRed() == 0 && this.view.getViewState().bgcolor.getGreen() == 0 && this.view.getViewState().bgcolor.getBlue() == 0 || this.view.getViewState().bgcolor == Color.BLACK || this.view.getViewState().bgcolor == Color.black){
            g.setColor(Color.lightGray);
        }else{
            g.setColor(Color.BLACK);
        }
        draw = new AxisDrawGlobal();
        draw.setAngle(0);
        ((AxisDrawGlobal)draw).setLabel1("X");
        ((AxisDrawGlobal)draw).setLabel2("Y");
        ((AxisDrawGlobal)draw).setLabel3("Z");

        draw.setLocation(new Point(25, ((PostpView)this.view).getDrawingArea().getHeight() - 25));
        draw.draw(g);
    }

    private synchronized void drawLocalAxis(Graphics2D g){
        IPoint3d vb = barycenter.getCoords();
        AxisDrawLocal axisDrawLocal = new AxisDrawLocal(vb,this.view,vb);
        axisDrawLocal.draw(g);
    }

    @Override
    public Vertex getBarycenter(){
        return barycenter;
    }

    @Override
    public Vertex computeBarycenter(){
        this.barycenter = ComputationalGeometry.barycentre(this.vertices);
        return this.barycenter;
    }

    @Override
    public void setBarycenter(Vertex baricenter){
        this.barycenter = baricenter;
    }

    public InternalInterfacePostp getIntFrame(){
        return intFrame;
    }

    public void setIntFrame(InternalInterfacePostp intFrame){
        this.intFrame = intFrame;
    }

    @Override
    public void clearComposers(){
        this.composers.clear();
    }

    @Override
    public void addComposer(Composable c){
        this.composers.add(c);
    }

    @Override
    public void removeComposer(String label){
        Iterator<Composable> it = this.composers.iterator();
        while(it.hasNext()){
            Composable c = it.next();
            if(c.getLabel().trim().equals(label)){
                this.composers.remove(c);
                break;
            }
        }
    }

    public LinkedList<Double> getResLimits(){
        return resLimits;
    }

    public void setResLimits(LinkedList<Double> resLimits){
        this.resLimits = resLimits;
    }

    public RestraintsComposer getRestraintsComposer(){
        return restraintsComposer;
    }

    public void setRestraintsComposer(RestraintsComposer restraintsComposer){
        this.restraintsComposer = restraintsComposer;
    }

    public ContoursNodalResultsComposer getContoursNodalResultsComposer(){
        return contoursNodalResultsComposer;
    }

    public void setContoursNodalResultsComposer(ContoursNodalResultsComposer contoursNodalResultsComposer){
        this.contoursNodalResultsComposer = contoursNodalResultsComposer;
    }

    public NodalLoadsComposer getNodalLoadsComposer(){
        return nodalLoadsComposer;
    }

    public void setNodalLoadsComposer(NodalLoadsComposer nodalLoadsComposer){
        this.nodalLoadsComposer = nodalLoadsComposer;
    }

    public VerticesComposer getVerticesComposer(){
        return verticesComposer;
    }

    public void setVerticesComposer(VerticesComposer verticesComposer){
        this.verticesComposer = verticesComposer;
    }

    public ModalAnalysisComposer getModalAnalysisComposer(){
        return modalAnalysisComposer;
    }

    public void setModalAnalysisComposer(ModalAnalysisComposer modalAnalysisComposer){
        this.modalAnalysisComposer = modalAnalysisComposer;
    }

    public FacesComposer getFacesComposer(){
        return facesComposer;
    }

    public void setFacesComposer(FacesComposer facesComposer){
        this.facesComposer = facesComposer;
    }

    public EdgesComposer getEdgesComposer(){
        return edgesComposer;
    }

    public void setEdgesComposer(EdgesComposer edgesComposer){
        this.edgesComposer = edgesComposer;
    }

    public DegenerationComposer getDegenerationComposer() {
        return degenerationComposer;
    }

    public void setDegenerationComposer(DegenerationComposer degenerationComposer) {
        this.degenerationComposer = degenerationComposer;
    }

    public ContoursElementResultsComposer getContoursElementResultsComposer() {
        return contoursElementResultsComposer;
    }

    public void setContoursElementResultsComposer(
            ContoursElementResultsComposer contoursElementResultsComposer) {
        this.contoursElementResultsComposer = contoursElementResultsComposer;
    }

}// end of the controller class
