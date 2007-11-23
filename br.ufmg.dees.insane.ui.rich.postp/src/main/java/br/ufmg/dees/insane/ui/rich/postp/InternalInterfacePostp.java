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
package br.ufmg.dees.insane.ui.rich.postp;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Observable;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.CloseCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.DistortCommand;
import br.ufmg.dees.insane.commons.command.FitCommand;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.RedrawCommand;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.commons.command.SelectMouseCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXYCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXZCommand;
import br.ufmg.dees.insane.commons.command.SetPlanYZCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.SetScaleMouseCommand;
import br.ufmg.dees.insane.commons.command.SetSpinMouseCommand;
import br.ufmg.dees.insane.commons.command.SetWheelMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.ZoomAllCommand;
import br.ufmg.dees.insane.commons.command.ZoomCommand;
import br.ufmg.dees.insane.commons.command.ZoomInCommand;
import br.ufmg.dees.insane.commons.command.ZoomOutCommand;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdCheckBoxMenu;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.parser.FemModelToPostpModel;
import br.ufmg.dees.insane.parser.ParserHalfEdge;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postp.view.command.AnimationStartStepCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.AnimationStopStepCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.DiscontinuosElementsContourSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.DisplayCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.EdgesSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.EigenvaluesElementsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.EigenvaluesNodalsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ElementsContourSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ElementsSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ExportJPEGCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ExportPNGCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ExportPSCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ExportXMLCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.FaceSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.GaussSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.GeneralSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.GraphicCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.InformationCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ListDataCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.MeshStateListCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ModelSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.MoveCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.MoveDownCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.MoveLeftCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.MoveRightCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.MoveUpCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.NodalContourSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.NodesSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.OpenCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.PopUpCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SaveFileAsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SaveFileCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ScaleColorsSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SetRotationXCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SetRotationYCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SetRotationZCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SetStepCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.StepBackwardCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.StepForwardCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.VectorResultsElementsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.VectorResultsNodalsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.VerticesSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ViewGlobalAxisCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ViewLocalAxisCommand;

/**
 * @author Penna, Samuel & Pitangueira, Roque.
 * @since august 2005
 */
public class InternalInterfacePostp extends InsaneInternalInterface{

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    private PostpView view = new PostpView(this);
    private final InsaneProperties properties = new InsaneProperties();
    private ParserHalfEdge parser;
    private ArrayList<HalfEdgeDataStructure> halfEdgeModelList;
    private PostpModel postpModel;
    private StepPostp stepPostp;
    private final JPanel drawArea = new JPanel();
    private NumberFormat numberFormat;
    private final InternalInterfacePostp intFrame = this;

    // Commands
    private final Command meshStateListCmd = new MeshStateListCommand(this);
    private final Command nodalPlotContoursCmd = new NodalContourSelectionCommand(this);
    private final Command eigevaluesNodalsCmd = new EigenvaluesNodalsCommand(this);
    private final Command vectorsResultsNodalsCmd = new VectorResultsNodalsCommand(this);
    private final Command elementsPlotContoursCmd = new ElementsContourSelectionCommand(this);
    private final Command discontinuosElementsPlotContoursCmd = new DiscontinuosElementsContourSelectionCommand(this);
    private final Command eigevaluesElementsCmd = new EigenvaluesElementsCommand(this);
    private final Command vectorsResultsElementssCmd = new VectorResultsElementsCommand(this);
    private final Command informationCmd = new InformationCommand(this);
//  private Command graphicSettingsCmd = new GraphicSettingsCommand(this);
    private final Command graphicCmd = new GraphicCommand(this);
    private final Command openCmd = new OpenCommand(this);
    private final Command saveFileCmd = new SaveFileCommand(this);
    private final Command saveFileAsCmd = new SaveFileAsCommand(this);
    private final Command closeCmd = new CloseCommand(this);
    private final Command exportXMLCmd = new ExportXMLCommand(this);
    private final Command exportJPEGCmd = new ExportJPEGCommand(this);
    private final Command exportPNGCmd = new ExportPNGCommand(this);
    private final Command exportPSCmd = new ExportPSCommand(this);
    private final Command modelSelectionCmd = new ModelSelectionCommand(this);
    private final Command genSettingsCmd = new GeneralSettingsCommand(this);
    private final Command faceSettingsCmd = new FaceSettingsCommand(this);
    private final Command edgeSettingsCmd = new EdgesSettingsCommand(this);
    private final Command verticesSettingsCmd = new VerticesSettingsCommand(this);
    private final Command scaleColorsSettingsCmd = new ScaleColorsSettingsCommand(this);
    private final Command displayCmd = new DisplayCommand(this);
    private final Command moveCmd = new MoveCommand(this);
    private final Command viewGlobalAxisCmd = new ViewGlobalAxisCommand(this);
    private final Command viewLocalAxisCmd = new ViewLocalAxisCommand(this);
    private final Command setScaleMouseCmd = new SetScaleMouseCommand(this);
    private final Command setRotationMouseCmd = new SetRotationMouseCommand(this);
    private final Command setSpinMouseCmd = new SetSpinMouseCommand(this);
    private final Command setMoveMouseCmd = new SetMoveMouseCommand(this);
    private final Command selectCmd = new SelectMouseCommand(this);
    private final Command elementsSelectionCmd = new ElementsSelectionCommand();
    private final Command nodesSelectionCmd = new NodesSelectionCommand();
    private final Command gaussSelectionCmd = new GaussSelectionCommand();
    private final Command distortCmd = new DistortCommand();
    private final Command zoomCmd = new ZoomCommand();
    private final Command zoomInCmd = new ZoomInCommand();
    private final Command zoomOutCmd = new ZoomOutCommand();
    private final Command fitCmd = new FitCommand();
    private final Command zoomAllCmd = new ZoomAllCommand();
    private final Command lastZoomCmd = new LastZoomCommand();
    private final Command redrawCmd = new RedrawCommand();
    private final Command setPlanXYCmd = new SetPlanXYCommand();
    private final Command setPlanXZCmd = new SetPlanXZCommand();
    private final Command setPlanYZCmd = new SetPlanYZCommand();
    private final Command setPerspectiveCmd = new SetPerspectiveCommand();
    private final Command setRotationXCmd = new SetRotationXCommand(this);
    private final Command setRotationYCmd = new SetRotationYCommand();
    private final Command setRotationZCmd = new SetRotationZCommand();
    private final Command forwardStepCmd = new StepForwardCommand();
    private final Command backwardStepCmd = new StepBackwardCommand();
    private final Command setStepCmd = new SetStepCommand();
    private final Command startAnimationStepCmd = new AnimationStartStepCommand();
    private final Command stopAnimationStepCmd = new AnimationStopStepCommand();
    private final Command moveUpCmd = new MoveUpCommand();
    private final Command moveLeftCmd = new MoveLeftCommand();
    private final Command moveRightCmd = new MoveRightCommand();
    private final Command moveDownCmd = new MoveDownCommand();
    private final Command listDataCmd = new ListDataCommand(this);

    // Menu View
    private static JMenu menuView = new JMenu("View");
    private static CmdMenu itemModelsSelection = new CmdMenu("Model Selection");
    private static CmdMenu itemDisplay = new CmdMenu("Display");
    private static JMenu menuZoom = new JMenu("Zoom");
    private static CmdMenu itemWindow = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
    private static CmdMenu itemZoomIn = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
    private static CmdMenu itemZoomOut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
    private static CmdMenu itemExtents = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
    private static CmdMenu itemAll = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
    private static CmdMenu itemLastZoom = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
    private static CmdMenu itemRedraw = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
    // private static CmdMenu itemProjections = new CmdMenu("Projections");
    // private static CmdMenu itemRotation = new CmdMenu("Rotation");
    private static CmdMenu itemMove = new CmdMenu("Move");
    private static CmdCheckBoxMenu itemViewGlobalAxis = new CmdCheckBoxMenu("View Global Axis");
    private final CmdCheckBoxMenu itemViewLocalAxis = new CmdCheckBoxMenu("View Local Axis");

    // Menu Settings
    private static JMenu menuSettings = new JMenu("Settings");
    private static CmdMenu itemGenSettings = new CmdMenu("General Settings");
    private static CmdMenu itemFaceSettings = new CmdMenu("Face Settings");
    private static CmdMenu itemEdgesSettings = new CmdMenu("Edge Settings");
    private static CmdMenu itemVertexSettings = new CmdMenu("Vertex Settings");
    // private CmdMenu itemViewAttributesSettings = new CmdMenu("View
    // Settings");
    // private CmdMenu itemRestraints = new CmdMenu("Restraints Settings");
    // private CmdMenu itemLoads = new CmdMenu("Loads Settings");
    private static CmdMenu itemScaleColorsSettings = new CmdMenu("Scale Colors Settings");
    // private CmdMenu itemGraphicsSettings = new CmdMenu("Graphics Settings");

    // Menu View Results
    private static JMenu menuResults = new JMenu("Results");
    private static JMenu menuNodalResults = new JMenu("Nodals Results");
    private static CmdMenu itemNodalPlotContours = new CmdMenu("Nodal Contours");
    private static CmdMenu itemNodalEigenvalues = new CmdMenu("Compose Eigenvalues");
    private static CmdMenu itemNodalVector = new CmdMenu("Compose Vectors Results");
    private static JMenu menuElementResults = new JMenu("Elements Results");
    private static CmdMenu itemElementsPlotContours = new CmdMenu("Smootheness Contours");
    private static CmdMenu itemElementEigenvalues = new CmdMenu("Compose Eigenvalues");
    private static CmdMenu itemElementVector = new CmdMenu("Compose Vectors Results");
    private static CmdMenu itemDiscontinuosElementsPlotContours = new CmdMenu("Discontinuos Contours");
    private static CmdMenu itemGraph = new CmdMenu("Graphic");
    private static CmdMenu itemMeshState = new CmdMenu("Mesh State");
    private static CmdMenu itemInformation = new CmdMenu("Information");

    // Menu Report
    private static JMenu menuReport = new JMenu("Report");
    private static CmdMenu itemJPEG = new CmdMenu("JPEG Image", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
    private static CmdMenu itemPNG = new CmdMenu("PNG Image", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
    private static CmdMenu itemPS = new CmdMenu("PostScript", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
    private static CmdMenu itemXML = new CmdMenu("XML File", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
    private static CmdMenu itemListData = new CmdMenu("List Data");
    // private CmdMenu itemNodalReport = new CmdMenu("Nodal Report");
    // private CmdMenu itemElementReport = new CmdMenu("Element Report");
    // private CmdMenu itemModelReport = new CmdMenu("Model Report");

    // Tool bar components
    private static JToolBar modifyToolBar = new JToolBar();
    private static CmdButton selectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
    private static JToolBar zoomToolBar = new JToolBar();
    private static CmdButton fit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
    private static CmdButton zoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
    private static CmdButton zoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
    private static CmdButton zoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
    private static CmdButton zoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
    private static CmdButton zoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
    private static CmdButton redraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
    private static JToolBar planBar = new JToolBar();
    private static CmdButton xyPlanButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PlanXY16.gif")));
    private static CmdButton xzPlanButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PlanXZ16.gif")));
    private static CmdButton yzPlanButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PlanYZ16.gif")));
    private static CmdButton perspectiveButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Perspective.gif")));
    private static CmdButton xRotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rx.gif")));
    private static CmdButton yRotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Ry.gif")));
    private static CmdButton zRotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rz.gif")));
    private static DecimalField setAngleStepField = new DecimalField();
    private static DecimalField setMoveStepField = new DecimalField();
    private static JToolBar stepModeBar = new JToolBar();
    private static CmdButton forwardButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NextStep.gif")));
    private static DecimalField currentStepField = new DecimalField();
    private static CmdButton backwardButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PrevStep.gif")));
    private static CmdButton goToStepButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/GoToStep.gif")));
    private static DecimalField setStepField = new DecimalField();
    private static CmdButton startButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Play.gif")));
    private static CmdButton stopButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stop.gif")));
    private static JToolBar vToolBar = new JToolBar();
    private static CmdButton upButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArrowUp.gif")));
    private static CmdButton leftButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArrowLeft.gif")));
    private static CmdButton rightButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArrowRight.gif")));
    private static CmdButton downButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArrowDown.gif")));
    private static CmdButton nodalResultsButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stress.gif")));
    private static CmdButton elementsResultsButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/StressElement.gif")));
    private static CmdButton meshStateButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Deform.gif")));
    private static CmdButton graphButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/graph.gif")));
    private static CmdButton infoButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Information24.gif")));
    private static CmdButton elementSelectionButton = new CmdButton("E");
    private static CmdButton nodalSelectionButton = new CmdButton("N");
    private static CmdButton gaussSelectionButton = new CmdButton("G");
    private static CmdButton distortButton = new CmdButton("D");
    private static CmdButton moveButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
    private static CmdButton scaleButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
    private static CmdButton spinButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
    private static CmdButton rotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));
    private static JToolBar fileToolBar = new JToolBar();
    private static CmdButton open = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
    private static CmdButton save = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
    private static CmdButton saveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));

    /**
     * The Constructor: construct this internal inteface
     */
    public InternalInterfacePostp(){
        try{
            init();
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    /**
     * It's called by the constructor. <br>
     * Sets Panels, components and provides a window listener.
     */
    private void init() throws Exception{
        setUpFormat();
        this.setTitle("INSANE POSTP " + this.getProperties().getVersion());
        this.setFonts();
        //this.setSize(new Dimension(800, 640));
        this.setMaximizable(true);
        this.setClosable(true);
        this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        this.getContentPane().setLayout(new BorderLayout());

//        this.getView().getDrawingArea().setSize(this.getSize());
//        this.getView().getDrawingArea().setPreferredSize(this.getSize());
//        this.getView().getDrawingArea().setMaximumSize(this.getSize());
//        this.getView().getDrawingArea().setMinimumSize(this.getSize());
//        this.getView().getDrawingArea().setSize(this.getSize());

        this.drawArea.setLayout(new BorderLayout());
        this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        this.drawArea.add(this.view.getDrawingArea(), BorderLayout.CENTER);
        this.getContentPane().add(drawArea, BorderLayout.CENTER);
        this.addInternalFrameListener(new IntFrameListner());
        this.setInitialInterface();
    }

    @Override
    public int getModule(){
        return InsaneConstants.MODULE_POSTPROCESSOR;
    }

    /**
     * Sets the Model.
     * 
     * @param mdl The Model to be set.
     */
    public void setModel(StepPostp stepPostp){
        this.stepPostp = stepPostp;
        parser = new ParserHalfEdge(stepPostp);
        this.halfEdgeModelList = parser.getHalfEdgeList();
        if(this.halfEdgeModelList != null){
            ((PostpController)this.view.getController()).setModel(this.halfEdgeModelList);
        }
        ((PostpController)this.view.getController()).setIntFrame(this);
        ((PostpController)this.view.getController()).setView(this.view);
        ((PostpController)this.view.getController()).init();
        this.setDefault();
        
        (this.view).getDrawingArea().setRightClickedCommand(new PopUpCommand(this));
        (this.view).getDrawingArea().setClickedCommand(new SelectCommand(this));
        (this.view).getDrawingArea().setWheelCommand(new ZoomWheelCommand(this));
        (this.view).getDrawingArea().setMouseWheelDraggedCmd(new SetWheelMoveMouseCommand(this));
        (this.view).getDrawingArea().setZoom(((PostpViewState)this.view.getViewState()).getLimits());
        (this.view).getDrawingArea().setPrecision(((PostpViewState)this.view.getViewState()).getPrecision());
        (this.view).getDrawingArea().setSnap(false);
        (this.view).getDrawingArea().setGridColor(((PostpViewState)this.view.getViewState()).gridColor);
        (this.view).getDrawingArea().setGrid((this.view.getViewState()).isGridOn());
        (this.view).getDrawingArea().setGrid(false);
        (this.view).getDrawingArea().setGridIncs(((PostpViewState)this.view.getViewState()).getGridXInc(), ((PostpViewState)this.view.getViewState()).getGridYInc());
        (this.view).getDrawingArea().setBackground(((PostpViewState)this.view.getViewState()).bgcolor);
        this.getView().getViewState().setDistort(false);
        this.getView().getDrawingArea().setDistort(false);
        this.view.getController().compose();
        this.view.getController().fit();
    }
    
    public void setDefault(){
	
	((PostpViewState)this.view.getViewState()).getMeshVisualizable().setIsOn(false);
	((PostpViewState)this.view.getViewState()).getMeshVisualizable().setMeshOnOff(true);
	((PostpViewState)this.view.getViewState()).getMeshVisualizable().setMeshStateOnOff(false);
	
	((PostpViewState)this.view.getViewState()).getFaceVisualizable().setIsOn(true);
	((PostpViewState)this.view.getViewState()).getFaceVisualizable().setStateOn(false);
	
	((PostpViewState)this.view.getViewState()).getEdgeVisualizable().setIsOn(true);
	((PostpViewState)this.view.getViewState()).getEdgeVisualizable().setStateOn(false);
	
	((PostpViewState)this.view.getViewState()).getVertexVisualizable().setIsOn(true);
	((PostpViewState)this.view.getViewState()).getVertexVisualizable().setStateOn(false);
	
	((PostpViewState)this.view.getViewState()).getRestraintsVisualizable().setIsOn(true);
	((PostpViewState)this.view.getViewState()).getRestraintsVisualizable().setStateOn(false);
	
	((PostpViewState)this.view.getViewState()).getNodalLoadVisualizable().setIsOn(false);
	((PostpViewState)this.view.getViewState()).getNodalLoadVisualizable().setStateOn(false);
	
	((PostpViewState)this.view.getViewState()).getElementLoadVisualizable().setIsOn(false);
	
	((PostpViewState)this.view.getViewState()).getDegenerationVisualizable().setIsOn(false);
	
	((PostpViewState)this.view.getViewState()).getElementsPlotContoursViewState().setIsOn(false);
	
	((PostpViewState)this.view.getViewState()).getNodalsPlotContoursViewState().setIsOn(false);
	((PostpViewState)this.view.getViewState()).getNodalsPlotContoursViewState().setContourMeshStateOnOff(false);
	
    }
    

    public synchronized void setStep(StepPostp stepPostp){
        this.stepPostp = stepPostp;
        parser = new ParserHalfEdge(stepPostp);
        this.halfEdgeModelList = parser.getHalfEdgeList();
        if(this.halfEdgeModelList != null){
            ((PostpController)this.view.getController()).setModel(this.halfEdgeModelList);
        }
        ((PostpController)this.view.getController()).setIntFrame(this);
        ((PostpController)this.view.getController()).setView(this.view);
        ((PostpController)this.view.getController()).init();
        (this.view).getDrawingArea().setClickedCommand(new SelectCommand(this));
        (this.view).getDrawingArea().setRightClickedCommand(new PopUpCommand(this));
        (this.view).getDrawingArea().setWheelCommand(new ZoomWheelCommand(this));
        (this.view).getDrawingArea().setMouseWheelDraggedCmd(new SetWheelMoveMouseCommand(this));
        this.getView().getViewState().setDistort(false);
        this.getView().getDrawingArea().setDistort(false);
        this.view.getController().compose();
        this.view.getDrawingArea().repaint();
    }

    /**
     * Returns the properties.
     * 
     * @return The properties.
     */
    public InsaneProperties getProperties(){
        return properties;
    }

    /** Makes the File menu with its components. */
    private void setMenuFile(){
        InsaneInterface owner = (InsaneInterface)this.getOwner();
        owner.getItemSave().setCommand(saveFileCmd);
        owner.getItemSaveAs().setCommand(saveFileAsCmd);
        owner.getItemClose().setCommand(closeCmd);
    }

    @Override
    public ArrayList<JMenu> getMenuList(){
        // Setting Menus
        ArrayList<JMenu> menus = new ArrayList<JMenu>();
        setMenuFile();
        // Setting menu View
        menuView.removeAll();
        menuView.setMnemonic(KeyEvent.VK_M);

        menuView.add(itemModelsSelection);
        itemModelsSelection.setCommand(modelSelectionCmd);
        itemModelsSelection.setMnemonic(KeyEvent.VK_S);
        itemModelsSelection.removeListeners();
        itemModelsSelection.addActionListener(this);

        menuView.addSeparator();

        menuView.add(itemDisplay);
        itemDisplay.setCommand(displayCmd);
        itemDisplay.setMnemonic(KeyEvent.VK_S);
        itemDisplay.removeListeners();
        itemDisplay.addActionListener(this);

        menuView.addSeparator();

        menuZoom.add(itemWindow);
        itemWindow.setToolTipText("Window");
        itemWindow.setText("Window");
        itemWindow.setCommand(zoomCmd);
        itemWindow.removeListeners();
        itemWindow.addActionListener(this);
        itemWindow.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.SHIFT_MASK));

        menuZoom.add(itemZoomIn);
        itemZoomIn.setToolTipText("In");
        itemZoomIn.setText("In");
        itemZoomIn.setCommand(zoomInCmd);
        itemZoomIn.removeListeners();
        itemZoomIn.addActionListener(this);
        itemZoomIn.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, ActionEvent.SHIFT_MASK));

        menuZoom.add(itemZoomOut);
        itemZoomOut.setToolTipText("Out");
        itemZoomOut.setText("Out");
        itemZoomOut.setCommand(zoomOutCmd);
        itemZoomOut.removeListeners();
        itemZoomOut.addActionListener(this);
        itemZoomOut.setAccelerator(KeyStroke.getKeyStroke("MINUS"));

        menuZoom.add(itemAll);
        itemAll.setToolTipText("All");
        itemAll.setText("All");
        itemAll.setCommand(zoomAllCmd);
        itemAll.removeListeners();
        itemAll.addActionListener(this);
        itemAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.SHIFT_MASK));

        menuZoom.add(itemExtents);
        itemExtents.setToolTipText("Extends");
        itemExtents.setText("Extends");
        itemExtents.setCommand(fitCmd);
        itemExtents.removeListeners();
        itemExtents.addActionListener(this);
        itemExtents.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.SHIFT_MASK));

        menuZoom.add(itemLastZoom);
        itemLastZoom.setToolTipText("Last");
        itemLastZoom.setText("Last");
        itemLastZoom.setCommand(lastZoomCmd);
        itemLastZoom.removeListeners();
        itemLastZoom.addActionListener(this);
        itemLastZoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.SHIFT_MASK));

        menuZoom.add(itemRedraw);
        itemRedraw.setToolTipText("Redraw");
        itemRedraw.setText("Redraw");
        itemRedraw.setCommand(redrawCmd);
        itemRedraw.removeListeners();
        itemRedraw.addActionListener(this);
        itemRedraw.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.SHIFT_MASK));

        menuView.add(menuZoom);

        menuView.addSeparator();

        menuView.add(itemMove);
        itemMove.setCommand(moveCmd);
        itemMove.setMnemonic(KeyEvent.VK_M);
        itemMove.removeListeners();
        itemMove.addActionListener(this);

        menuView.addSeparator();

        menuView.add(itemViewLocalAxis);
        itemViewLocalAxis.setCommand(viewLocalAxisCmd);
        itemViewLocalAxis.setMnemonic(KeyEvent.VK_M);
        itemViewLocalAxis.removeListeners();
        itemViewLocalAxis.addActionListener(this);

        menuView.add(itemViewGlobalAxis);
        itemViewGlobalAxis.setCommand(viewGlobalAxisCmd);
        itemViewGlobalAxis.setMnemonic(KeyEvent.VK_M);
        itemViewGlobalAxis.removeListeners();
        itemViewGlobalAxis.addActionListener(this);

        // Setting menu Settings
        menuSettings.removeAll();
        menuSettings.setMnemonic(KeyEvent.VK_S);

        menuSettings.add(itemGenSettings);
        itemGenSettings.setCommand(genSettingsCmd);
        itemGenSettings.setMnemonic(KeyEvent.VK_G);
        itemGenSettings.removeListeners();
        itemGenSettings.addActionListener(this);

        menuSettings.addSeparator();

        menuSettings.add(itemFaceSettings);
        itemFaceSettings.setCommand(faceSettingsCmd);
        itemFaceSettings.setMnemonic(KeyEvent.VK_F);
        itemFaceSettings.removeListeners();
        itemFaceSettings.addActionListener(this);

        menuSettings.add(itemEdgesSettings);
        itemEdgesSettings.setCommand(edgeSettingsCmd);
        itemEdgesSettings.setMnemonic(KeyEvent.VK_G);
        itemEdgesSettings.removeListeners();
        itemEdgesSettings.addActionListener(this);

        menuSettings.add(itemVertexSettings);
        itemVertexSettings.setCommand(verticesSettingsCmd);
        itemVertexSettings.setMnemonic(KeyEvent.VK_G);
        itemVertexSettings.removeListeners();
        itemVertexSettings.addActionListener(this);

        menuSettings.addSeparator();

//      menuSettings.add(itemViewAttributesSettings);
//      itemViewAttributesSettings.setCommand(viewSettingsCmd);
//      itemViewAttributesSettings.setMnemonic(KeyEvent.VK_G);
//      itemViewAttributesSettings.addActionListener(this);

//      menuSettings.add(itemRestraints);
//      itemRestraints.setCommand(restraintsSettingsCmd);
//      itemRestraints.setMnemonic(KeyEvent.VK_H);
//      itemRestraints.addActionListener(this);

//      menuSettings.add(itemLoads);
//      itemLoads.setCommand(loadsSettingsCmd);
//      itemLoads.setMnemonic(KeyEvent.VK_H);
//      itemLoads.addActionListener(this);

        menuSettings.addSeparator();

        menuSettings.add(itemScaleColorsSettings);
        itemScaleColorsSettings.setCommand(scaleColorsSettingsCmd);
        itemScaleColorsSettings.setMnemonic(KeyEvent.VK_H);
        itemScaleColorsSettings.removeListeners();
        itemScaleColorsSettings.addActionListener(this);

//      menuSettings.add(itemGraphicsSettings);
//      itemGraphicsSettings.setCommand(graphicSettingsCmd);
//      itemGraphicsSettings.setMnemonic(KeyEvent.VK_H);
//      itemGraphicsSettings.addActionListener(this);

        // Setting menu ViewResults
        menuResults.removeAll();
        menuResults.setMnemonic(KeyEvent.VK_T);

        menuNodalResults.add(itemNodalPlotContours);
        itemNodalPlotContours.setMnemonic(KeyEvent.VK_L);
        itemNodalPlotContours.setCommand(nodalPlotContoursCmd);
        itemNodalPlotContours.removeListeners();
        itemNodalPlotContours.addActionListener(this);

        menuNodalResults.add(itemNodalVector);
        itemNodalVector.setCommand(vectorsResultsNodalsCmd);
        itemNodalVector.setMnemonic(KeyEvent.VK_I);
        itemNodalVector.removeListeners();
        itemNodalVector.addActionListener(this);

        menuNodalResults.add(itemNodalEigenvalues);
        itemNodalEigenvalues.setCommand(eigevaluesNodalsCmd);
        itemNodalEigenvalues.setMnemonic(KeyEvent.VK_I);
        itemNodalEigenvalues.removeListeners();
        itemNodalEigenvalues.addActionListener(this);

        menuResults.add(menuNodalResults);

        menuElementResults.add(itemElementsPlotContours);
        itemElementsPlotContours.setCommand(elementsPlotContoursCmd);
        itemElementsPlotContours.setMnemonic(KeyEvent.VK_R);
        itemElementsPlotContours.removeListeners();
        itemElementsPlotContours.addActionListener(this);

        menuElementResults.add(itemDiscontinuosElementsPlotContours);
        itemDiscontinuosElementsPlotContours.setCommand(discontinuosElementsPlotContoursCmd);
        itemDiscontinuosElementsPlotContours.setMnemonic(KeyEvent.VK_R);
        itemDiscontinuosElementsPlotContours.removeListeners();
        itemDiscontinuosElementsPlotContours.addActionListener(this);

        menuElementResults.add(itemElementEigenvalues);
        itemElementEigenvalues.setCommand(eigevaluesElementsCmd);
        itemElementEigenvalues.setMnemonic(KeyEvent.VK_R);
        itemElementEigenvalues.removeListeners();
        itemElementEigenvalues.addActionListener(this);

        menuElementResults.add(itemElementVector);
        itemElementVector.setCommand(vectorsResultsElementssCmd);
        itemElementVector.setMnemonic(KeyEvent.VK_R);
        itemElementVector.removeListeners();
        itemElementVector.addActionListener(this);

        menuResults.add(menuElementResults);

        menuResults.add(itemGraph);
        itemGraph.setCommand(graphicCmd);
        itemGraph.setMnemonic(KeyEvent.VK_G);
        itemGraph.removeListeners();
        itemGraph.addActionListener(this);

        menuResults.add(itemMeshState);
        itemMeshState.setCommand(meshStateListCmd);
        itemMeshState.setMnemonic(KeyEvent.VK_D);
        itemMeshState.removeListeners();
        itemMeshState.addActionListener(this);

        menuResults.add(itemInformation);
        itemInformation.setCommand(informationCmd);
        itemInformation.setMnemonic(KeyEvent.VK_D);
        itemInformation.removeListeners();
        itemInformation.addActionListener(this);

        // Setting menu Report
        menuReport.removeAll();
        menuReport.setMnemonic(KeyEvent.VK_R);

        menuReport.add(itemPNG);
        itemPNG.setCommand(exportPNGCmd);
        itemPNG.setMnemonic(KeyEvent.VK_J);
        itemPNG.removeListeners();
        itemPNG.addActionListener(this);

        menuReport.add(itemJPEG);
        itemJPEG.setCommand(exportJPEGCmd);
        itemJPEG.setMnemonic(KeyEvent.VK_J);
        itemJPEG.removeListeners();
        itemJPEG.addActionListener(this);

        /*
         * menuExport.add(itemPDF); itemPDF.setCommand(exportPDFCmd);
         * itemPDF.setMnemonic(KeyEvent.VK_P); itemPDF.addActionListener(this);
         */
        menuReport.add(itemPS);
        itemPS.setCommand(exportPSCmd);
        itemPS.setMnemonic(KeyEvent.VK_P);
        itemPS.removeListeners();
        itemPS.addActionListener(this);

        menuReport.addSeparator();

        menuReport.add(itemXML);
        itemXML.setCommand(exportXMLCmd);
        itemXML.setMnemonic(KeyEvent.VK_X);
        itemXML.removeListeners();
        itemXML.addActionListener(this);

        menuReport.addSeparator();

        menuReport.add(itemListData);
        itemListData.setCommand(listDataCmd);
        itemListData.setMnemonic(KeyEvent.VK_D);
        itemListData.removeListeners();
        itemListData.addActionListener(this);

        menus.add(menuView);
        menus.add(menuSettings);
        menus.add(menuResults);
        menus.add(menuReport);

        return menus;
    }

    @Override
    public ArrayList<JToolBar> getNorthToolBarList(){
        // Setting tools
        ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

        // Setting file tool bar
        fileToolBar.removeAll();
        fileToolBar.setFloatable(true);
        fileToolBar.setRollover(true);
        fileToolBar.setSize(100, 30);
        fileToolBar.setMinimumSize(new Dimension(100, 30));
        fileToolBar.setMaximumSize(new Dimension(100, 30));
        fileToolBar.setPreferredSize(new Dimension(100, 30));

        fileToolBar.add(open);
        setDimensionButtons(open);
        open.setToolTipText("Open Model");
        open.setCommand(openCmd);
        open.removeListeners();
        open.addActionListener(this);

        fileToolBar.add(save);
        setDimensionButtons(save);
        save.setToolTipText("Save Model");
        save.setCommand(saveFileCmd);
        save.removeListeners();
        save.addActionListener(this);

        fileToolBar.add(saveAs);
        setDimensionButtons(saveAs);
        saveAs.setToolTipText("Save Model As");
        saveAs.setCommand(saveFileAsCmd);
        saveAs.removeListeners();
        saveAs.addActionListener(this);

        // Setting the PlanBar
        planBar.removeAll();
        planBar.setFloatable(true);
        planBar.setRollover(true);
        planBar.setSize(new Dimension(385, 35));
        planBar.setMaximumSize(new Dimension(385, 35));
        planBar.setMinimumSize(new Dimension(385, 35));
        planBar.setPreferredSize(new Dimension(385, 35));

        planBar.add(xyPlanButton);
        setDimensionButtons(xyPlanButton);
        xyPlanButton.setToolTipText("XY");
        xyPlanButton.setCommand(setPlanXYCmd);
        xyPlanButton.removeListeners();
        xyPlanButton.addActionListener(this);

        planBar.add(xzPlanButton);
        setDimensionButtons(xzPlanButton);
        xzPlanButton.setToolTipText("XZ");
        xzPlanButton.setCommand(setPlanXZCmd);
        xzPlanButton.removeListeners();
        xzPlanButton.addActionListener(this);

        planBar.add(yzPlanButton);
        setDimensionButtons(yzPlanButton);
        yzPlanButton.setToolTipText("YZ");
        yzPlanButton.setCommand(setPlanYZCmd);
        yzPlanButton.removeListeners();
        yzPlanButton.addActionListener(this);

        planBar.add(perspectiveButton);
        setDimensionButtons(perspectiveButton);
        perspectiveButton.setToolTipText("Perspective");
        perspectiveButton.setCommand(setPerspectiveCmd);
        perspectiveButton.removeListeners();
        perspectiveButton.addActionListener(this);

        planBar.add(new JLabel(" "));

        planBar.add(xRotationButton);
        setDimensionButtons(xRotationButton);
        xRotationButton.setToolTipText("Rotation in X");
        xRotationButton.setCommand(setRotationXCmd);
        xRotationButton.removeListeners();
        xRotationButton.addActionListener(this);

        planBar.add(yRotationButton);
        setDimensionButtons(yRotationButton);
        yRotationButton.setToolTipText("Rotation in Y");
        yRotationButton.setCommand(setRotationYCmd);
        yRotationButton.removeListeners();
        yRotationButton.addActionListener(this);

        planBar.add(zRotationButton);
        setDimensionButtons(zRotationButton);
        zRotationButton.setToolTipText("Rotation in Z");
        zRotationButton.setCommand(setRotationZCmd);
        zRotationButton.removeListeners();
        zRotationButton.addActionListener(this);

        planBar.add(new JLabel("  "));

        JLabel angle = new JLabel("Angle: ");
        angle.setSize(40, 30);
        angle.setMinimumSize(new Dimension(40, 30));
        angle.setMaximumSize(new Dimension(40, 30));
        angle.setPreferredSize(new Dimension(40, 30));

        planBar.add(angle);
        setAngleStepField.setFormat(numberFormat);
        setAngleStepField.setColumns(10);
        setAngleStepField.setValue(((PostpViewState)this.view.getViewState()).getAngleStep());
        setAngleStepField.setSize(35, 27);
        setAngleStepField.setMinimumSize(new Dimension(35, 27));
        setAngleStepField.setMaximumSize(new Dimension(35, 27));
        setAngleStepField.setPreferredSize(new Dimension(35, 27));
        setAngleStepField.setEditable(true);
        setAngleStepField.setBackground(Color.WHITE);
        setAngleStepField.setHorizontalAlignment(JTextField.CENTER);
        planBar.add(setAngleStepField);
        setAngleStepField.setToolTipText("Angle Step");
        setAngleStepField.removeListeners();
        setAngleStepField.addActionListener(this);

        // Setting stepModeBar tool bar
        stepModeBar.removeAll();
        stepModeBar.setFloatable(true);
        stepModeBar.setSize(new Dimension(525, 35));
        stepModeBar.setMaximumSize(new Dimension(525, 35));
        stepModeBar.setMinimumSize(new Dimension(525, 35));
        stepModeBar.setPreferredSize(new Dimension(525, 35));

        stepModeBar.add(backwardButton);
        setDimensionButtons(backwardButton);
        backwardButton.setToolTipText("Previous Step");
        backwardButton.setCommand(backwardStepCmd);
        backwardButton.setMnemonic(KeyEvent.VK_B);
        backwardButton.removeListeners();
        backwardButton.addActionListener(this);

        // currentStepField.setColumns(10);
        currentStepField.setFormat(numberFormat);
        currentStepField.setValue(((PostpViewState)this.view.getViewState()).currentStep);
        currentStepField.setSize(35, 27);
        currentStepField.setMinimumSize(new Dimension(35, 27));
        currentStepField.setMaximumSize(new Dimension(35, 27));
        currentStepField.setPreferredSize(new Dimension(35, 27));
        currentStepField.setEditable(false);
        currentStepField.setBackground(Color.WHITE);
        currentStepField.setHorizontalAlignment(JTextField.CENTER);
        currentStepField.setToolTipText("Current Step");
        currentStepField.removeListeners();
        currentStepField.addActionListener(this);
        stepModeBar.add(currentStepField);

        stepModeBar.add(forwardButton);
        setDimensionButtons(forwardButton);
        forwardButton.setToolTipText("Next Step");
        forwardButton.setCommand(forwardStepCmd);
        forwardButton.setMnemonic(KeyEvent.VK_F);
        forwardButton.removeListeners();
        forwardButton.addActionListener(this);

        stepModeBar.add(new JLabel("   "));

        stepModeBar.add(goToStepButton);
        setDimensionButtons(goToStepButton);
        goToStepButton.setToolTipText("Set Step");
        goToStepButton.setCommand(setStepCmd);
        goToStepButton.removeListeners();
        goToStepButton.addActionListener(this);

        setStepField.setFormat(numberFormat);
        setStepField.setColumns(10);
        setStepField.setValue(((PostpViewState)this.view.getViewState()).currentStep);
        setStepField.setSize(35, 27);
        setStepField.setMinimumSize(new Dimension(35, 27));
        setStepField.setMaximumSize(new Dimension(35, 27));
        setStepField.setPreferredSize(new Dimension(35, 27));
        setStepField.setEditable(true);
        setStepField.setBackground(Color.WHITE);
        setStepField.setHorizontalAlignment(JTextField.CENTER);
        stepModeBar.add(setStepField);
        setStepField.setToolTipText("Set Step");
        setStepField.removeListeners();
        setStepField.addActionListener(this);

        stepModeBar.add(new JLabel("   "));

        stepModeBar.add(startButton);
        setDimensionButtons(startButton);
        startButton.setToolTipText("Start");
        startButton.setCommand(startAnimationStepCmd);
        startButton.removeListeners();
        startButton.addActionListener(this);

        stepModeBar.add(stopButton);
        setDimensionButtons(stopButton);
        stopButton.setToolTipText("Stop");
        stopButton.setCommand(stopAnimationStepCmd);
        stopButton.removeListeners();
        stopButton.addActionListener(this);

        tbs.add(fileToolBar);
        tbs.add(planBar);
        tbs.add(stepModeBar);

        return tbs;
    }

    @Override
    public ArrayList<JToolBar> getEastToolBarList(){
        ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

        // Setting tool bar
        vToolBar.removeAll();
        vToolBar.setFloatable(false);
        vToolBar.setSize(new Dimension(35, 800));
        vToolBar.setPreferredSize(new Dimension(35, 800));
        vToolBar.setMinimumSize(new Dimension(35, 800));
        vToolBar.setMaximumSize(new Dimension(35, 800));

        vToolBar.addSeparator();

        vToolBar.add(upButton);
        setDimensionButtons(upButton);
        upButton.setToolTipText("Up");
        upButton.setCommand(moveUpCmd);
        upButton.removeListeners();
        upButton.addActionListener(this);

        vToolBar.add(leftButton);
        setDimensionButtons(leftButton);
        leftButton.setToolTipText("Left");
        leftButton.setCommand(moveLeftCmd);
        leftButton.removeListeners();
        leftButton.addActionListener(this);

        vToolBar.add(rightButton);
        setDimensionButtons(rightButton);
        rightButton.setToolTipText("Right");
        rightButton.setCommand(moveRightCmd);
        rightButton.removeListeners();
        rightButton.addActionListener(this);

        vToolBar.add(downButton);
        setDimensionButtons(downButton);
        downButton.setToolTipText("Down");
        downButton.setCommand(moveDownCmd);
        downButton.removeListeners();
        downButton.addActionListener(this);

        JLabel label = new JLabel("Factor");
        label.setFont(new Font("Arial", Font.PLAIN, 8));
        vToolBar.add(label);

        setMoveStepField.setFormat(numberFormat);
        setMoveStepField.setColumns(10);
        setMoveStepField.setValue(1);
        setMoveStepField.setSize(35, 30);
        setMoveStepField.setMinimumSize(new Dimension(35, 30));
        setMoveStepField.setMaximumSize(new Dimension(35, 30));
        setMoveStepField.setPreferredSize(new Dimension(35, 30));
        setMoveStepField.setAlignmentX(0.0F);
        setMoveStepField.setAlignmentY(0.0F);
        setMoveStepField.setEditable(true);
        setMoveStepField.setBackground(Color.WHITE);
        setMoveStepField.setHorizontalAlignment(JTextField.CENTER);
        setMoveStepField.setToolTipText("Translation Factor");
        setMoveStepField.removeListeners();
        setMoveStepField.addActionListener(this);
        vToolBar.add(setMoveStepField);

        vToolBar.addSeparator();

        vToolBar.add(nodalResultsButton);
        setDimensionButtons(nodalResultsButton);
        nodalResultsButton.setToolTipText("Nodal Contours");
        nodalResultsButton.setCommand(nodalPlotContoursCmd);
        nodalResultsButton.removeListeners();
        nodalResultsButton.addActionListener(this);

        vToolBar.addSeparator();

        vToolBar.add(elementsResultsButton);
        setDimensionButtons(elementsResultsButton);
        elementsResultsButton.setToolTipText("Element Contours");
        elementsResultsButton.setCommand(elementsPlotContoursCmd);
        elementsResultsButton.removeListeners();
        elementsResultsButton.addActionListener(this);

        vToolBar.addSeparator();

        vToolBar.add(meshStateButton);
        setDimensionButtons(meshStateButton);
        meshStateButton.setToolTipText("Mesh State");
        meshStateButton.setCommand(meshStateListCmd);
        meshStateButton.removeListeners();
        meshStateButton.addActionListener(this);

        vToolBar.add(graphButton);
        setDimensionButtons(meshStateButton);
        graphButton.setToolTipText("Add Graph");
        graphButton.setCommand(graphicCmd);
        graphButton.removeListeners();
        graphButton.addActionListener(this);

        vToolBar.add(infoButton);
        setDimensionButtons(infoButton);
        infoButton.setToolTipText("Add Graph");
        infoButton.setCommand(informationCmd);
        infoButton.removeListeners();
        infoButton.addActionListener(this);

        vToolBar.addSeparator();

        vToolBar.add(scaleButton);
        setDimensionButtons(scaleButton);
        scaleButton.setToolTipText("Scale");
        scaleButton.setCommand(setScaleMouseCmd);
        scaleButton.removeListeners();
        scaleButton.addActionListener(this);

        vToolBar.add(spinButton);
        setDimensionButtons(spinButton);
        spinButton.setToolTipText("Spin");
        spinButton.setCommand(setSpinMouseCmd);
        spinButton.removeListeners();
        spinButton.addActionListener(this);

        vToolBar.add(rotationButton);
        setDimensionButtons(rotationButton);
        rotationButton.setToolTipText("Rotate");
        rotationButton.setCommand(setRotationMouseCmd);
        rotationButton.removeListeners();
        rotationButton.addActionListener(this);

        vToolBar.add(moveButton);
        setDimensionButtons(moveButton);
        moveButton.setToolTipText("Move");
        moveButton.setCommand(setMoveMouseCmd);
        moveButton.removeListeners();
        moveButton.addActionListener(this);

        vToolBar.addSeparator();

        vToolBar.add(elementSelectionButton);
        setDimensionButtons(elementSelectionButton);
        elementSelectionButton.setToolTipText("Select Elements");
        elementSelectionButton.setCommand(elementsSelectionCmd);
        elementSelectionButton.removeListeners();
        elementSelectionButton.addActionListener(this);

        vToolBar.add(nodalSelectionButton);
        setDimensionButtons(nodalSelectionButton);
        nodalSelectionButton.setToolTipText("Select Nodes");
        nodalSelectionButton.setCommand(nodesSelectionCmd);
        nodalSelectionButton.removeListeners();
        nodalSelectionButton.addActionListener(this);

        vToolBar.add(gaussSelectionButton);
        setDimensionButtons(gaussSelectionButton);
        gaussSelectionButton.setToolTipText("Selecte Gauss Point");
        gaussSelectionButton.setCommand(gaussSelectionCmd);
        gaussSelectionButton.removeListeners();
        gaussSelectionButton.addActionListener(this);

        tbs.add(vToolBar);

        return tbs;
    }

    @Override
    public ArrayList<JToolBar> getWestToolBarList(){
        ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

        modifyToolBar.removeAll();
        modifyToolBar.setFloatable(false);

        modifyToolBar.add(selectButton);
        setDimensionButtons(selectButton);
        selectButton.setToolTipText("Select");
        selectButton.setCommand(selectCmd);
        selectButton.removeListeners();
        selectButton.addActionListener(this);

        // Setting Zoom bar
        zoomToolBar.removeAll();
        zoomToolBar.setFloatable(false);

        zoomToolBar.add(zoom);
        setDimensionButtons(zoom);
        zoom.setToolTipText("Zoom Window");
        zoom.setCommand(zoomCmd);
        zoom.removeListeners();
        zoom.addActionListener(this);

        zoomToolBar.add(zoomIn);
        setDimensionButtons(zoomIn);
        zoomIn.setToolTipText("Zoom In");
        zoomIn.setCommand(zoomInCmd);
        zoomIn.removeListeners();
        zoomIn.addActionListener(this);

        zoomToolBar.add(zoomOut);
        setDimensionButtons(zoomOut);
        zoomOut.setToolTipText("Zoom Out");
        zoomOut.setCommand(zoomOutCmd);
        zoomOut.removeListeners();
        zoomOut.addActionListener(this);

        zoomToolBar.add(zoomAll);
        setDimensionButtons(zoomAll);
        zoomAll.setToolTipText("Zoom All");
        zoomAll.setCommand(zoomAllCmd);
        zoomAll.removeListeners();
        zoomAll.addActionListener(this);

        zoomToolBar.add(fit);
        setDimensionButtons(fit);
        fit.setToolTipText("Zoom Extents");
        fit.setCommand(fitCmd);
        fit.removeListeners();
        fit.addActionListener(this);

        zoomToolBar.add(zoomPrevious);
        setDimensionButtons(zoomPrevious);
        zoomPrevious.setToolTipText("Zoom Last");
        zoomPrevious.setCommand(lastZoomCmd);
        zoomPrevious.removeListeners();
        zoomPrevious.addActionListener(this);

        zoomToolBar.add(redraw);
        setDimensionButtons(redraw);
        redraw.setToolTipText("Redraw");
        redraw.setCommand(redrawCmd);
        redraw.removeListeners();
        redraw.addActionListener(this);

        tbs.add(modifyToolBar);
        tbs.add(zoomToolBar);

        return tbs;
    }

    @Override
    public void setInitialInterface(){
        ((PostpViewState)this.view.getViewState()).setDistort(true);
        (this.view).getDrawingArea().setDistort(true);
        (this.view).getDrawingArea().setRepainting(true);
        (this.view).getDrawingArea().repaint();
        drawArea.removeAll();
        drawArea.add((this.view).getDrawingArea(), BorderLayout.CENTER);
        (this.view).getDrawingArea().removeAllCommands();
        (this.view).getDrawingArea().setCursor();
        (this.view).getDrawingArea().setClickedCommand(new SelectCommand(this));
        drawArea.repaint();
        drawArea.updateUI();
        this.repaint();
    }

    /**
     * The method sets the Interface in use
     */
    public void setInterfaceCommands(){
        // ((SetZoomAutoCommand)this.zoomAutoCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((ZoomCommand)this.zoomCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((ZoomInCommand)this.zoomInCmd).setParent((InternalInterface)this.getOwner().getDesktop().getSelectedFrame());
        ((ZoomOutCommand)this.zoomOutCmd).setParent((InternalInterface)this.getOwner().getDesktop().getSelectedFrame());
        ((FitCommand)this.fitCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((ZoomAllCommand)this.zoomAllCmd).setParent((InternalInterface)this.getOwner().getDesktop().getSelectedFrame());
        ((LastZoomCommand)this.lastZoomCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((RedrawCommand)this.redrawCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());

        ((SetPlanXYCommand)this.setPlanXYCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((SetPlanXZCommand)this.setPlanXZCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((SetPlanYZCommand)this.setPlanYZCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((SetPerspectiveCommand)this.setPerspectiveCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        // ((SetRotationXCommand)this.setRotationXCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((SetRotationYCommand)this.setRotationYCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((SetRotationZCommand)this.setRotationZCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());

        ((StepForwardCommand)this.forwardStepCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((StepBackwardCommand)this.backwardStepCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((SetStepCommand)this.setStepCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((AnimationStartStepCommand)this.startAnimationStepCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((AnimationStopStepCommand)this.stopAnimationStepCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());

        ((MoveUpCommand)this.moveUpCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((MoveLeftCommand)this.moveLeftCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((MoveRightCommand)this.moveRightCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((MoveDownCommand)this.moveDownCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());

        ((ElementsSelectionCommand)this.elementsSelectionCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((NodesSelectionCommand)this.nodesSelectionCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((GaussSelectionCommand)this.gaussSelectionCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());
        ((DistortCommand)this.distortCmd).setParent((InternalInterfacePostp)this.getOwner().getDesktop().getSelectedFrame());

    }

    public void setAllLabels(Locale arg0){
        // TODO Auto-generated method stub
    }

    /**
     * Adds a Command to the undoList.
     * 
     * @param cmd a the desired command
     */
    public void addToUndo(Command cmd){

    }

    /**
     * Adds a Command to the redoList.
     * 
     * @param cmd a the desired command
     */
    public void addToRedo(Command cmd){

    }

    /** Disables the redo command. */
    public void nothingToRedo(){

    }

    /** Disables the undo command. */
    public void nothingToUndo(){

    }

    /**
     * Sets the Status Bar coord text.
     * 
     * @param x The first "X" coordinate.
     * @param y The second "Y" coordinate.
     */
    public void setCoord(String x, String y){
        InsaneInterface owner = ((InsaneInterface)this.getOwner());
        owner.setCoord("", "", "");
    }

    /**
     * Sets the Status Bar message.
     * 
     * @param str The text to be shown
     */
    public void setMessage(String str){
        // this.messageField.setText(str);
    }

    /**
     * Sets the number formater
     */
    private void setUpFormat(){
        numberFormat = NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(0);
    }

    /** Method which executes the desired action to each command. */
    @Override
    public void actionPerformed(ActionEvent evt){
        this.setInterfaceCommands();
        CommandHolder obj = (CommandHolder)evt.getSource();
        obj.getCommand().execute();
    }

    /** Sets the StateButtons of this Interface. */
    public void setStateButtons(){

    }

    /**
     * The method return the model.
     * 
     * @return Returns The model.
     */
    public StepPostp getModel(){
        return this.stepPostp;
    }

    /**
     * The method return the postpModel.
     * 
     * @return Returns The postpModel.
     */
    public PostpModel getPostpModel(){
        return postpModel;
    }

    /**
     * The method set the field postpModel from the parameter postpModel.
     * 
     * @param postpModel The postpModel to set.
     */
    public void setPostpModel(PostpModel postpModel){
        this.postpModel = postpModel;
    }

    /** Sets the AxisCheckBoxes of this Interface. */
    public void setAxisCheckBoxes(){
        itemViewGlobalAxis.setSelected(((PostpViewState)view.getViewState()).isGlobalAxisOn());
        itemViewLocalAxis.setSelected(((PostpViewState)view.getViewState()).isLocalAxisOn());
    }

    private void setDimensionButtons(CmdButton btn){
        Dimension dim = new Dimension(27, 27);
        btn.setSize(dim);
        btn.setPreferredSize(dim);
        btn.setMinimumSize(dim);
        btn.setMaximumSize(dim);
    }

    @Override
    public void update(Observable arg0, Object arg1){
        try{
            StepPostp step = ((FemModelToPostpModel)arg0).getStepPostp();
            this.setStep(step);
            this.postpModel.addStep(step);
            Thread.sleep(100);
        }catch(Exception e){
            System.out.println("InterfacePostp update error thread");
        }
    }

    class IntFrameListner implements InternalFrameListener{

        public void internalFrameOpened(InternalFrameEvent e){

        }

        public void internalFrameClosing(InternalFrameEvent e){

        }

        public void internalFrameClosed(InternalFrameEvent e){

        }

        public void internalFrameIconified(InternalFrameEvent e){

        }

        public void internalFrameDeiconified(InternalFrameEvent e){

        }

        public void internalFrameActivated(InternalFrameEvent e){
            intFrame.setAxisCheckBoxes();
            Color c = new Color(238, 238, 238);
            getOwner().getDesktop().setSelectedFrame(e.getInternalFrame());
            if(((PostpViewState)view.getViewState()).isElementsSelected()){
                InternalInterfacePostp.getElementSelectionButton().setBackground(Color.cyan);
            }else{
                InternalInterfacePostp.getElementSelectionButton().setBackground(c);
            }

            if(((PostpViewState)view.getViewState()).isGaussSelected()){
                InternalInterfacePostp.getGaussSelectionButton().setBackground(Color.cyan);
            }else{
                InternalInterfacePostp.getGaussSelectionButton().setBackground(c);
            }

            if(((PostpViewState)view.getViewState()).isNodesSelected()){
                InternalInterfacePostp.getNodalSelectionButton().setBackground(Color.cyan);
            }else{
                InternalInterfacePostp.getNodalSelectionButton().setBackground(c);
            }

            if(((PostpViewState)view.getViewState()).isDistort()){
                InternalInterfacePostp.getDistortButton().setBackground(Color.cyan);
            }else{
                InternalInterfacePostp.getDistortButton().setBackground(c);
            }

        }

        public void internalFrameDeactivated(InternalFrameEvent e){

        }

    }

    @Override
    public PostpView getView(){
        return view;
    }

    public void setView(PostpView view){
        this.view = view;
    }

    public static DecimalField getSetAngleStepField(){
        return setAngleStepField;
    }

    public static void setSetAngleStepField(DecimalField setAngleStepField){
        InternalInterfacePostp.setAngleStepField = setAngleStepField;
    }

    public static DecimalField getSetMoveStepField(){
        return setMoveStepField;
    }

    public static void setSetMoveStepField(DecimalField setMoveStepField){
        InternalInterfacePostp.setMoveStepField = setMoveStepField;
    }

    public static DecimalField getSetStepField(){
        return setStepField;
    }

    public static void setSetStepField(DecimalField setStepField){
        InternalInterfacePostp.setStepField = setStepField;
    }

    public static DecimalField getCurrentStepField(){
        return currentStepField;
    }

    public static void setCurrentStepField(DecimalField currentStepField){
        InternalInterfacePostp.currentStepField = currentStepField;
    }

    public static CmdButton getElementSelectionButton(){
        return elementSelectionButton;
    }

    public static void setElementSelctionButton(CmdButton elementSelctionButton){
        InternalInterfacePostp.elementSelectionButton = elementSelctionButton;
    }

    public static CmdButton getGaussSelectionButton(){
        return gaussSelectionButton;
    }

    public static void setGaussSelectionButton(CmdButton gaussSelectionButton){
        InternalInterfacePostp.gaussSelectionButton = gaussSelectionButton;
    }

    public static CmdButton getNodalSelectionButton(){
        return nodalSelectionButton;
    }

    public static void setNodalSelectionButton(CmdButton nodalSelectionButton){
        InternalInterfacePostp.nodalSelectionButton = nodalSelectionButton;
    }

    public static CmdButton getDistortButton(){
        return distortButton;
    }

    public static void setDistortButton(CmdButton distortButton){
        InternalInterfacePostp.distortButton = distortButton;
    }

    @Override
    public void setStateUndoRedo(){
        // TODO Auto-generated method stub

    }

}// end of this class
