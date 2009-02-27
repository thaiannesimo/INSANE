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
package br.ufmg.dees.insane.ui.rich.crossSection;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdCheckBoxMenu;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.command.LimitsDialogCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowEdgesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowFacesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowVerticesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomExtendsCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomInJOGLCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomOutJOGLCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.ChoseCrossSectionMaterialCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.ClearSelectionCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DiscreteCrossSectionPropertiesCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.ShowMaterialPointsCoords;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.ShowMaterialPointsLabels;

/**
 * @author Débora Cordeiro
 * @since 2008
 */
public class InternalInterfaceDiscreteCrossSection extends InsaneInternalInterface {

	private static final long serialVersionUID = 1L;
	private Locale currentLocale;
	private ResourceBundle bundle;
	private IView view = new DiscreteCrossSectionView(this);
	private InsaneProperties properties = new InsaneProperties();
	private JPanel drawArea = new JPanel();
	private static JToolBar toolBar = new JToolBar();
	private NumberFormat numberFormat;
	private DiscreteCrossSectionModel model;

	// menus
	// Menu View
	private static JMenu menuView = new JMenu("View");
	private static CmdMenu itemModelsSelection = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MDSelection.gif")));
	private static CmdMenu itemDisplay = new CmdMenu("Display");
	private static JMenu menuZoom = new JMenu("Zoom");
	private static CmdMenu itemWindow = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdMenu itemZoomIn = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdMenu itemZoomOut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdMenu itemExtents = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdMenu itemAll = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdMenu itemLastZoom = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdMenu itemRedraw = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	private static CmdMenu itemMoveDialog = new CmdMenu("Move");
	private static CmdMenu itemShowSelection = new CmdMenu("Show only the selected");
	private static CmdMenu itemHideSelection = new CmdMenu("Hide the selected");
	private static CmdMenu itemShowAll = new CmdMenu("Show all");
	private static CmdMenu itemProjectionXY = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdMenu itemProjectionYZ = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdMenu itemProjectionXZ = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdMenu itemPerpectiveSE = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdMenu itemPerpectiveSW = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdMenu itemPerpective = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Perspective.gif")));
	private static CmdMenu itemRotationX = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdMenu itemRotationY = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdMenu itemRotationZ = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));
	private static CmdCheckBoxMenu itemViewGlobalAxis = new CmdCheckBoxMenu("View Global Axis");
	private final CmdCheckBoxMenu itemViewLocalAxis = new CmdCheckBoxMenu("View Local Axis");

	// Menu Settings
	private static JMenu menuSettings = new JMenu("Settings");
	private static CmdMenu itemGenSettings = new CmdMenu("General Settings");
	private static CmdMenu itemLimitsSettings = new CmdMenu("Limits Settings");
	private static CmdMenu itemScaleColorsSettings = new CmdMenu("Scale Colors Settings");
	private static CmdMenu itemFaceSettings = new CmdMenu("Face Settings");
	private static CmdMenu itemEdgesSettings = new CmdMenu("Edge Settings");
	private static CmdMenu itemVertexSettings = new CmdMenu("Vertex Settings");

	// menu DicreteCrossSection
	private static JMenu menuDiscreteCrossSection = new JMenu("Discrete Cross Section");
	private static CmdMenu discreteCrossSectionPropertiesM = new CmdMenu();
	private static CmdMenu chooseMaterialsM = new CmdMenu();

	// Select ToolBar
	private static JToolBar selectToolBar = new JToolBar();

	private static CmdButton selectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private static CmdButton nodeSelectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdButton elementSelectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdButton degenerationSelectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/GaussPoint.gif")));
	private static CmdButton clearSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

	// ToolBar Show
	private static JToolBar showToolBar = new JToolBar();
	
	
	private static CmdButton showVerticesButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodes.gif")));
	private static CmdButton showEdgesButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
	private static CmdButton showFacesButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElement.gif")));
	
	private static CmdButton showMeshButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowMesh.gif")));
	private static CmdButton showRestraintsButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowRestraint.gif")));
	private static CmdButton showNodalLoadsButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodalLoad.gif")));
	private static CmdButton showElementLoadsButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLoad.gif")));
	private static CmdButton showNodesLabelButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesLabel.gif")));
	private static CmdButton showNodesCoordsButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesCoord.gif")));
	private static CmdButton showElementsLabelsButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLabel.gif")));
	private static CmdButton showAllButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
	private static CmdButton showDefaultButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowDefault.gif")));
	private static CmdButton showSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
	private static CmdButton showRestoreSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAll.gif")));
	private static CmdButton hideSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));
	private static CmdButton distortButton = new CmdButton("Ds");

	// view Tool Bar
	private static JToolBar viewToolBar = new JToolBar();

	private static CmdButton xyPlanButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdButton xzPlanButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdButton yzPlanButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdButton isoSEButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdButton isoSWButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdButton perspectiveButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	private static CmdButton xRotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdButton yRotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdButton zRotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));
	private static DecimalField setAngleStepField = new DecimalField();
	private static DecimalField setMoveStepField = new DecimalField();

	// mouse Tool Bar
	private static JToolBar mouseToolBar = new JToolBar();

	private static CmdButton moveButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private static CmdButton scaleButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
	private static CmdButton spinButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
	private static CmdButton rotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));

	// file tool Bar
	private static JToolBar fileToolBar = new JToolBar();

	private static CmdButton open = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private static CmdButton save = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private static CmdButton saveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
	private static CmdButton modelSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MDSelection.gif")));

	// settings tool Bar
	private static JToolBar settingsToolBar = new JToolBar();

	private static CmdButton genSettingsBtn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/GenSettings.gif")));

	private static JLabel angle = new JLabel("Angle:");
	// private ArrayList<Command> undoList = new ArrayList<Command>();

	private static JToolBar northtoolBar = new JToolBar();

	// zoom Tool bar
	private static JToolBar zoomToolBar = new JToolBar();

	private static CmdButton fit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdButton zoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdButton zoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdButton zoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdButton zoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdButton zoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdButton redraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

	// DiscreteCrossSectionToolBar
	private static CmdButton discreteCrossSectionPropertiesCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	private static CmdButton chooseCrossSectionMaterialCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	private static CmdButton showMaterialPointsLabelButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesLabel.gif")));
	private static CmdButton showMaterialPointsCoordsButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesCoord.gif")));
	
	private static CmdButton limitsTestCommand = new CmdButton(new ImageIcon("Teste"));

	// Commands
	private Command addCmdDisProp = new DiscreteCrossSectionPropertiesCommand(this);
	private Command addCmdCM = new ChoseCrossSectionMaterialCommand(this);
	private Command addCmdSel = new SelectMouseCommandJOGL(this);
	private Command addCmdClearSelection = new ClearSelectionCommand(this);
	private Command addCmdZI = new ZoomInJOGLCommand(this);
	private Command addCmdZO = new ZoomOutJOGLCommand(this);
	private Command addCmdZE = new ZoomExtendsCommandJOGL(this);
	private Command addCmdShowLabels = new ShowMaterialPointsLabels(this);
	private Command cdmShowVerticesCoords = new ShowMaterialPointsCoords(this);	
	private Command zoomCmd = new ZoomCommand(this);

	private Command cdmShowVertices = new ShowVerticesCommand(this);
	private Command cdmShowEdges = new ShowEdgesCommand(this);
	private Command cdmShowFaces = new ShowFacesCommand(this);
	
	// teste
	private Command limitsTest = new LimitsDialogCommand(this);

	/**
	 * The Constructor method for this class.
	 */
	public InternalInterfaceDiscreteCrossSection() {
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * It's called by the constructor. <br>
	 * Sets Panels, components and provides a window listener.
	 */
	private void init() throws Exception {
		setUpFormat();
		this.setTitle("INSANE Discrete Cross Section " + InsaneProperties.getVersion());
		this.setFonts();
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.drawArea.setLayout(new BorderLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		this.drawArea.add(((IViewJOGL) view).getDrawingAreaJOGL(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);

		this.addInternalFrameListener(new IntFrameListner());
		this.setInitialInterface();
		//((IViewJOGL) view).getControllerJOGL().init();
	}

	/**
	 * @param model the model to set
	 */
	public void setModel(DiscreteCrossSectionModel model) {

		this.setTitle("" + InsaneProperties.getVersion());
		this.setFonts();
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.drawArea.setLayout(new BorderLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		this.drawArea.add(((IViewJOGL) view).getDrawingAreaJOGL(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);

		((DiscreteCrossSectionController) ((IViewJOGL) view).getControllerJOGL()).setModel(model);
		((DiscreteCrossSectionController) ((IViewJOGL) view).getControllerJOGL()).init();
		this.addInternalFrameListener(new IntFrameListner());
		this.setInitialInterface();
		(((IViewJOGL) view).getDrawingAreaJOGL()).setLimits(50, 50, 50);

		this.model = model;
	}

	/**
	 * @return the model
	 */
	public DiscreteCrossSectionModel getModel() {
		return model;
	}

	@Override
	public int getModule() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public ArrayList<JToolBar> getEastToolBarList() {
		ArrayList<JToolBar> toolBars = new ArrayList<JToolBar>();
		zoomToolBar.removeAll();
		zoomToolBar.setFloatable(true);

		// Setting Zoom bar
		zoomToolBar.removeAll();
		zoomToolBar.setFloatable(true);

		zoomToolBar.add(redraw);
		setDimensionButtons(redraw);
		redraw.setToolTipText("Redraw");
		// redraw.setCommand(redrawCmd);
		redraw.removeListeners();
		redraw.addActionListener(this);

		zoomToolBar.add(zoom);
		setDimensionButtons(zoom);
		zoom.setToolTipText("Zoom Window");
		zoom.setCommand(zoomCmd);
		zoom.removeListeners();
		zoom.addActionListener(this);

		zoomToolBar.add(zoomIn);
		setDimensionButtons(zoomIn);
		zoomIn.setToolTipText("Zoom In");
		zoomIn.setCommand(addCmdZI);
		zoomIn.removeListeners();
		zoomIn.addActionListener(this);

		zoomToolBar.add(zoomOut);
		setDimensionButtons(zoomOut);
		zoomOut.setToolTipText("Zoom Out");
		zoomOut.setCommand(addCmdZO);
		zoomOut.removeListeners();
		zoomOut.addActionListener(this);

		zoomToolBar.add(zoomAll);
		setDimensionButtons(zoomAll);
		zoomAll.setToolTipText("Zoom All");
		// zoomAll.setCommand(addCmdZE);
		zoomAll.removeListeners();
		zoomAll.addActionListener(this);

		zoomToolBar.add(fit);
		setDimensionButtons(fit);
		fit.setToolTipText("Zoom Extents");
		fit.setCommand(addCmdZE);
		fit.removeListeners();
		fit.addActionListener(this);

		zoomToolBar.add(zoomPrevious);
		setDimensionButtons(zoomPrevious);
		zoomPrevious.setToolTipText("Zoom Last");
		// zoomPrevious.setCommand(lastZoomCmd);
		zoomPrevious.removeListeners();
		zoomPrevious.addActionListener(this);

		// Setting the PlanBar
		viewToolBar.removeAll();
		viewToolBar.setFloatable(true);

		viewToolBar.add(xyPlanButton);
		setDimensionButtons(xyPlanButton);
		xyPlanButton.setToolTipText("XY");
		// xyPlanButton.setCommand(setPlanXYCmd);
		xyPlanButton.removeListeners();
		xyPlanButton.addActionListener(this);

		viewToolBar.add(yzPlanButton);
		setDimensionButtons(yzPlanButton);
		yzPlanButton.setToolTipText("YZ");
		// yzPlanButton.setCommand(setPlanYZCmd);
		yzPlanButton.removeListeners();
		yzPlanButton.addActionListener(this);

		viewToolBar.add(xzPlanButton);
		setDimensionButtons(xzPlanButton);
		xzPlanButton.setToolTipText("XZ");
		// xzPlanButton.setCommand(setPlanXZCmd);
		xzPlanButton.removeListeners();
		xzPlanButton.addActionListener(this);

		viewToolBar.add(isoSEButton);
		setDimensionButtons(isoSEButton);
		isoSEButton.setToolTipText("Perspective SE");
		// isoSEButton.setCommand(setPerspectiveSECmd);
		isoSEButton.removeListeners();
		isoSEButton.addActionListener(this);

		viewToolBar.add(isoSWButton);
		setDimensionButtons(isoSWButton);
		isoSWButton.setToolTipText("Perspective SW");
		// isoSWButton.setCommand(setPerspectiveSWCmd);
		isoSWButton.removeListeners();
		isoSWButton.addActionListener(this);

		viewToolBar.add(perspectiveButton);
		setDimensionButtons(perspectiveButton);
		perspectiveButton.setToolTipText("Perspective");
		// perspectiveButton.setCommand(setPerspectiveCmd);
		perspectiveButton.removeListeners();
		perspectiveButton.addActionListener(this);

		// Angle text field
		angle.setFont(new Font("Arial", Font.PLAIN, 9));
		viewToolBar.add(angle);

		setAngleStepField.setFormat(numberFormat);
		// setAngleStepField.setValue(((PostpViewState)
		// this.view.getViewState()).getAngleStep());
		setAngleStepField.setSize(30, 30);
		setAngleStepField.setMinimumSize(new Dimension(30, 30));
		setAngleStepField.setMaximumSize(new Dimension(30, 30));
		setAngleStepField.setPreferredSize(new Dimension(30, 30));
		setAngleStepField.setEditable(true);
		setAngleStepField.setBackground(Color.WHITE);
		setAngleStepField.setAlignmentX(0.0F);
		setAngleStepField.setAlignmentY(0.0F);
		setAngleStepField.setHorizontalAlignment(JTextField.CENTER);
		viewToolBar.add(setAngleStepField);
		setAngleStepField.setToolTipText("Angle Step");
		setAngleStepField.removeListeners();
		setAngleStepField.addActionListener(this);

		viewToolBar.add(xRotationButton);
		setDimensionButtons(xRotationButton);
		xRotationButton.setToolTipText("Rotation in X");
		// xRotationButton.setCommand(setRotationXCmd);
		xRotationButton.removeListeners();
		xRotationButton.addActionListener(this);

		viewToolBar.add(yRotationButton);
		setDimensionButtons(yRotationButton);
		yRotationButton.setToolTipText("Rotation in Y");
		// yRotationButton.setCommand(setRotationYCmd);
		yRotationButton.removeListeners();
		yRotationButton.addActionListener(this);

		viewToolBar.add(zRotationButton);
		setDimensionButtons(zRotationButton);
		zRotationButton.setToolTipText("Rotation in Z");
		// zRotationButton.setCommand(setRotationZCmd);
		zRotationButton.removeListeners();
		zRotationButton.addActionListener(this);

		// Setting tool bar
		mouseToolBar.removeAll();
		mouseToolBar.setFloatable(true);

		mouseToolBar.add(scaleButton);
		setDimensionButtons(scaleButton);
		scaleButton.setToolTipText("Scale");
		// scaleButton.setCommand(setScaleMouseCmd);
		scaleButton.removeListeners();
		scaleButton.addActionListener(this);

		mouseToolBar.add(spinButton);
		setDimensionButtons(spinButton);
		spinButton.setToolTipText("Spin");
		// spinButton.setCommand(setSpinMouseCmd);
		spinButton.removeListeners();
		spinButton.addActionListener(this);

		mouseToolBar.add(rotationButton);
		setDimensionButtons(rotationButton);
		rotationButton.setToolTipText("Rotate");
		// rotationButton.setCommand(setRotationMouseCmd);
		rotationButton.removeListeners();
		rotationButton.addActionListener(this);

		mouseToolBar.add(moveButton);
		setDimensionButtons(moveButton);
		moveButton.setToolTipText("Move");
		// moveButton.setCommand(setMoveMouseCmd);
		moveButton.removeListeners();
		moveButton.addActionListener(this);

		toolBars.add(zoomToolBar);
		toolBars.add(viewToolBar);
		toolBars.add(mouseToolBar);

		return toolBars;
	}

	@Override
	public ArrayList<JMenu> getMenuList() {
		ArrayList<JMenu> menus = new ArrayList<JMenu>();

		menuDiscreteCrossSection.removeAll();

		menuDiscreteCrossSection.add(discreteCrossSectionPropertiesM);
		discreteCrossSectionPropertiesM.setCommand(addCmdDisProp);
		discreteCrossSectionPropertiesM.setText(bundle.getString("textDiscreteCrossSectionPropertiesM"));
		discreteCrossSectionPropertiesM.removeListeners();
		discreteCrossSectionPropertiesM.addActionListener(this);

		menuDiscreteCrossSection.add(chooseMaterialsM);
		chooseMaterialsM.setCommand(addCmdCM);
		chooseMaterialsM.setText(bundle.getString("textChooseCrossSectionMaterialsM"));
		chooseMaterialsM.removeListeners();
		chooseMaterialsM.addActionListener(this);

		// Setting menu Settings
		menuSettings.removeAll();
		menuSettings.setMnemonic(KeyEvent.VK_S);

		menuSettings.add(itemGenSettings);
		// itemGenSettings.setCommand(genSettingsCmd);
		itemGenSettings.setMnemonic(KeyEvent.VK_G);
		itemGenSettings.removeListeners();
		itemGenSettings.addActionListener(this);

		menuSettings.add(itemLimitsSettings);
		// itemLimitsSettings.setCommand(limitsSettingsCmd);
		itemLimitsSettings.setMnemonic(KeyEvent.VK_S);
		itemLimitsSettings.removeListeners();
		itemLimitsSettings.addActionListener(this);

		menuSettings.add(itemScaleColorsSettings);
		// itemScaleColorsSettings.setCommand(scaleColorsSettingsCmd);
		itemScaleColorsSettings.setMnemonic(KeyEvent.VK_H);
		itemScaleColorsSettings.removeListeners();
		itemScaleColorsSettings.addActionListener(this);

		menuSettings.addSeparator();

		menuSettings.add(itemFaceSettings);
		// itemFaceSettings.setCommand(faceSettingsCmd);
		itemFaceSettings.setMnemonic(KeyEvent.VK_F);
		itemFaceSettings.removeListeners();
		itemFaceSettings.addActionListener(this);

		menuSettings.add(itemEdgesSettings);
		// itemEdgesSettings.setCommand(edgeSettingsCmd);
		itemEdgesSettings.setMnemonic(KeyEvent.VK_G);
		itemEdgesSettings.removeListeners();
		itemEdgesSettings.addActionListener(this);

		menuSettings.add(itemVertexSettings);
		// itemVertexSettings.setCommand(verticesSettingsCmd);
		itemVertexSettings.setMnemonic(KeyEvent.VK_G);
		itemVertexSettings.removeListeners();
		itemVertexSettings.addActionListener(this);

		// Setting menu View
		menuView.removeAll();
		menuView.setMnemonic(KeyEvent.VK_M);

		menuView.add(itemModelsSelection);
		// itemModelsSelection.setCommand(modelSelectionCmd);
		itemModelsSelection.setMnemonic(KeyEvent.VK_S);
		itemModelsSelection.removeListeners();
		itemModelsSelection.addActionListener(this);

		menuView.addSeparator();

		menuView.add(itemDisplay);
		// itemDisplay.setCommand(displayCmd);
		itemDisplay.setMnemonic(KeyEvent.VK_S);
		itemDisplay.removeListeners();
		itemDisplay.addActionListener(this);

		menuView.addSeparator();

		menuView.add(itemRedraw);
		itemRedraw.setToolTipText("Redraw");
		itemRedraw.setText("Redraw");
		// itemRedraw.setCommand(redrawCmd);
		itemRedraw.removeListeners();
		itemRedraw.addActionListener(this);

		menuView.add(itemWindow);
		itemWindow.setToolTipText("Window");
		itemWindow.setText("Window");
		// itemWindow.setCommand(zoomCmd);
		itemWindow.removeListeners();
		itemWindow.addActionListener(this);

		menuView.add(itemZoomIn);
		itemZoomIn.setToolTipText("In");
		itemZoomIn.setText("In");
		// itemZoomIn.setCommand(zoomInCmd);
		itemZoomIn.removeListeners();
		itemZoomIn.addActionListener(this);

		menuView.add(itemZoomOut);
		itemZoomOut.setToolTipText("Out");
		itemZoomOut.setText("Out");
		// itemZoomOut.setCommand(zoomOutCmd);
		itemZoomOut.removeListeners();
		itemZoomOut.addActionListener(this);

		menuView.add(itemAll);
		itemAll.setToolTipText("All");
		itemAll.setText("All");
		// itemAll.setCommand(zoomAllCmd);
		itemAll.removeListeners();
		itemAll.addActionListener(this);

		menuView.add(itemExtents);
		itemExtents.setToolTipText("Extends");
		itemExtents.setText("Extends");
		// itemExtents.setCommand(fitCmd);
		itemExtents.removeListeners();
		itemExtents.addActionListener(this);

		menuView.add(itemLastZoom);
		itemLastZoom.setToolTipText("Last");
		itemLastZoom.setText("Last");
		// itemLastZoom.setCommand(lastZoomCmd);
		itemLastZoom.removeListeners();
		itemLastZoom.addActionListener(this);

		menuView.addSeparator();

		menuView.add(itemShowSelection);
		itemShowSelection.removeListeners();
		// itemShowSelection.setCommand(showSelectionCmd);
		itemShowSelection.addActionListener(this);

		menuView.add(itemHideSelection);
		itemHideSelection.removeListeners();
		// itemHideSelection.setCommand(hideSelectionCmd);
		itemHideSelection.addActionListener(this);

		menuView.add(itemShowAll);
		itemShowAll.removeListeners();
		// itemShowAll.setCommand(showAllCmd);
		itemShowAll.addActionListener(this);

		menuView.addSeparator();

		menuView.add(itemProjectionXY);
		itemProjectionXY.removeListeners();
		// itemProjectionXY.setCommand(setPlanXYCmd);
		itemProjectionXY.addActionListener(this);

		menuView.add(itemProjectionYZ);
		itemProjectionYZ.removeListeners();
		// itemProjectionYZ.setCommand(setPlanYZCmd);
		itemProjectionYZ.addActionListener(this);

		menuView.add(itemProjectionXZ);
		itemProjectionXZ.removeListeners();
		// itemProjectionXZ.setCommand(setPlanXZCmd);
		itemProjectionXZ.addActionListener(this);

		menuView.add(itemPerpectiveSE);
		itemPerpectiveSE.removeListeners();
		// itemPerpectiveSE.setCommand(setPerspectiveSECmd);
		itemPerpectiveSE.addActionListener(this);

		menuView.add(itemPerpectiveSW);
		itemPerpectiveSW.removeListeners();
		// itemPerpectiveSW.setCommand(setPerspectiveSWCmd);
		itemPerpectiveSW.addActionListener(this);

		menuView.add(itemPerpective);
		itemPerpective.removeListeners();
		// itemPerpective.setCommand(setPerspectiveCmd);
		itemPerpective.addActionListener(this);

		menuView.addSeparator();

		menuView.add(itemRotationX);
		itemRotationX.removeListeners();
		// itemRotationX.setCommand(setRotationXCmd);
		itemRotationX.addActionListener(this);

		menuView.add(itemRotationY);
		itemRotationY.removeListeners();
		// itemRotationY.setCommand(setRotationYCmd);
		itemRotationY.addActionListener(this);

		menuView.add(itemRotationZ);
		itemRotationZ.removeListeners();
		// itemRotationZ.setCommand(setRotationZCmd);
		itemRotationZ.addActionListener(this);

		menuView.addSeparator();

		menuView.add(itemMoveDialog);
		// itemMoveDialog.setCommand(moveCmd);
		itemMoveDialog.setMnemonic(KeyEvent.VK_M);
		itemMoveDialog.removeListeners();
		itemMoveDialog.addActionListener(this);

		menuView.addSeparator();

		menuView.add(itemViewLocalAxis);
		// itemViewLocalAxis.setCommand(viewLocalAxisCmd);
		itemViewLocalAxis.setMnemonic(KeyEvent.VK_M);
		itemViewLocalAxis.removeListeners();
		itemViewLocalAxis.addActionListener(this);

		menuView.add(itemViewGlobalAxis);
		// itemViewGlobalAxis.setCommand(viewGlobalAxisCmd);
		itemViewGlobalAxis.setMnemonic(KeyEvent.VK_M);
		itemViewGlobalAxis.removeListeners();
		itemViewGlobalAxis.addActionListener(this);

		menus.add(menuDiscreteCrossSection);
		menus.add(menuSettings);
		menus.add(menuView);
		return menus;
	}

	@Override
	public ArrayList<JToolBar> getNorthToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		northtoolBar.removeAll();
		northtoolBar.setFloatable(false);

		northtoolBar.add(discreteCrossSectionPropertiesCommand);
		setDimensionButtons(discreteCrossSectionPropertiesCommand);
		discreteCrossSectionPropertiesCommand.setToolTipText(bundle.getString("toolTipDiscreteCrossSectionproperties"));
		discreteCrossSectionPropertiesCommand.setCommand(addCmdDisProp);
		discreteCrossSectionPropertiesCommand.removeListeners();
		discreteCrossSectionPropertiesCommand.addActionListener(this);

		northtoolBar.add(chooseCrossSectionMaterialCommand);
		setDimensionButtons(chooseCrossSectionMaterialCommand);
		chooseCrossSectionMaterialCommand.setToolTipText(bundle.getString("textChooseCrossSectionMaterialsM"));
		chooseCrossSectionMaterialCommand.setCommand(addCmdCM);
		chooseCrossSectionMaterialCommand.removeListeners();
		chooseCrossSectionMaterialCommand.addActionListener(this);

		northtoolBar.add(limitsTestCommand);
		setDimensionButtons(limitsTestCommand);
		limitsTestCommand.setToolTipText("teste");
		limitsTestCommand.setCommand(limitsTest);
		limitsTestCommand.removeListeners();
		limitsTestCommand.addActionListener(this);

		// Setting file tool bar
		fileToolBar.removeAll();
		fileToolBar.setFloatable(true);

		fileToolBar.add(open);
		setDimensionButtons(open);
		open.setToolTipText("Open Model");
		// open.setCommand(openCmd);
		open.removeListeners();
		open.addActionListener(this);

		fileToolBar.add(save);
		setDimensionButtons(save);
		save.setToolTipText("Save Model");
		// save.setCommand(saveFileCmd);
		save.removeListeners();
		save.addActionListener(this);

		fileToolBar.add(saveAs);
		setDimensionButtons(saveAs);
		saveAs.setToolTipText("Save Model As");
		// saveAs.setCommand(saveFileAsCmd);
		saveAs.removeListeners();
		saveAs.addActionListener(this);

		fileToolBar.addSeparator();

		fileToolBar.add(modelSelectionButton);
		setDimensionButtons(modelSelectionButton);
		modelSelectionButton.setToolTipText("Model Selection");
		// modelSelectionButton.setCommand(modelSelectionCmd);
		modelSelectionButton.removeListeners();
		modelSelectionButton.addActionListener(this);

		tbs.add(fileToolBar);
		tbs.add(northtoolBar);
		return tbs;
	}

	@Override
	public ArrayList<JToolBar> getWestToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
			
		selectToolBar.removeAll();
		selectToolBar.setFloatable(true);

		selectToolBar.add(selectButton);
		setDimensionButtons(selectButton);
		selectButton.setToolTipText("Select");
		selectButton.setCommand(addCmdSel);
		selectButton.removeListeners();
		selectButton.addActionListener(this);

		selectToolBar.add(nodeSelectButton);
		setDimensionButtons(nodeSelectButton);
		nodeSelectButton.setToolTipText("Select Nodes");
		// nodeSelectButton.setCommand(nodesSelectionCmd);
		nodeSelectButton.removeListeners();
		nodeSelectButton.addActionListener(this);

		selectToolBar.add(elementSelectButton);
		setDimensionButtons(elementSelectButton);
		elementSelectButton.setToolTipText("Select Elements");
		// elementSelectButton.setCommand(elementsSelectionCmd);
		elementSelectButton.removeListeners();
		elementSelectButton.addActionListener(this);

		selectToolBar.add(degenerationSelectButton);
		setDimensionButtons(degenerationSelectButton);
		degenerationSelectButton.setToolTipText("Select Degenerations");
		// degenerationSelectButton.setCommand(gaussSelectionCmd);
		degenerationSelectButton.removeListeners();
		degenerationSelectButton.addActionListener(this);

		selectToolBar.add(clearSelectionButton);
		setDimensionButtons(clearSelectionButton);
		clearSelectionButton.setToolTipText("Clear Selection");
		clearSelectionButton.setCommand(addCmdClearSelection);
		clearSelectionButton.removeListeners();
		clearSelectionButton.addActionListener(this);

		// Setting Show tool bar
		showToolBar.removeAll();
		showToolBar.setFloatable(true);

		showToolBar.add(showVerticesButton);
		setDimensionButtons(showVerticesButton);
		showVerticesButton.setToolTipText("Show Vertices");
		showVerticesButton.setCommand(cdmShowVertices);
		showVerticesButton.removeListeners();
		showVerticesButton.addActionListener(this);
		
		showToolBar.add(showEdgesButton);
		setDimensionButtons(showEdgesButton);
		showEdgesButton.setToolTipText("Show Edges");
		showEdgesButton.setCommand(cdmShowEdges);
		showEdgesButton.removeListeners();
		showEdgesButton.addActionListener(this);

		showToolBar.add(showFacesButton);
		setDimensionButtons(showFacesButton);
		showFacesButton.setToolTipText("Show Faces");
		showFacesButton.setCommand(cdmShowFaces);
		showFacesButton.removeListeners();
		showFacesButton.addActionListener(this);

		showToolBar.add(showMeshButton);
		setDimensionButtons(showMeshButton);
		showMeshButton.setToolTipText("Show Mesh");
		// showMeshButton.setCommand(showMeshCmd);
		showMeshButton.removeListeners();
		showMeshButton.addActionListener(this);

		showToolBar.add(showRestraintsButton);
		setDimensionButtons(showRestraintsButton);
		showRestraintsButton.setToolTipText("Show Restraints");
		// showRestraintsButton.setCommand(showRestraintsCmd);
		showRestraintsButton.removeListeners();
		showRestraintsButton.addActionListener(this);

		showToolBar.add(showNodalLoadsButton);
		setDimensionButtons(showNodalLoadsButton);
		showNodalLoadsButton.setToolTipText("Show Nodal Loads");
		// showNodalLoadsButton.setCommand(showNodalLoadsCmd);
		showNodalLoadsButton.removeListeners();
		showNodalLoadsButton.addActionListener(this);

		showToolBar.add(showElementLoadsButton);
		setDimensionButtons(showElementLoadsButton);
		showElementLoadsButton.setToolTipText("Show Loads");
		// showElementLoadsButton.setCommand(showElementLoadsCmd);
		showElementLoadsButton.removeListeners();
		showElementLoadsButton.addActionListener(this);

		showToolBar.add(showNodesLabelButton);
		setDimensionButtons(showNodesLabelButton);
		showNodesLabelButton.setToolTipText("Show Nodes Label");
		// showNodesLabelButton.setCommand(showNodesLabelsCmd);
		showNodesLabelButton.removeListeners();
		showNodesLabelButton.addActionListener(this);

		showToolBar.add(showNodesCoordsButton);
		setDimensionButtons(showNodesCoordsButton);
		showNodesCoordsButton.setToolTipText("Show Nodes Coords");
		// showNodesCoordsButton.setCommand(showNodesCoordsCmd);
		showNodesCoordsButton.removeListeners();
		showNodesCoordsButton.addActionListener(this);

		showToolBar.add(showElementsLabelsButton);
		setDimensionButtons(showElementsLabelsButton);
		showElementsLabelsButton.setToolTipText("Show Elements Label");
		// showElementsLabelsButton.setCommand(showElementsLabelsCmd);
		showElementsLabelsButton.removeListeners();
		showElementsLabelsButton.addActionListener(this);

		showToolBar.addSeparator();

		showToolBar.add(showAllButton);
		// showAllButton.setBackground(Color.orange);
		setDimensionButtons(showAllButton);
		showAllButton.setToolTipText("Show All");
		// showAllButton.setCommand(showAllCmd);
		showAllButton.removeListeners();
		showAllButton.addActionListener(this);

		showToolBar.add(showDefaultButton);
		// showDefaultButton.setBackground(Color.orange);
		setDimensionButtons(showDefaultButton);
		showDefaultButton.setToolTipText("Show Default");
		// showDefaultButton.setCommand(showDefaultCmd);
		showDefaultButton.removeListeners();
		showDefaultButton.addActionListener(this);

		showToolBar.addSeparator();

		showToolBar.add(showSelectionButton);
		// showSelectionButton.setBackground(new Color(153, 153, 255));
		setDimensionButtons(showSelectionButton);
		showSelectionButton.setToolTipText("Show Selection");
		// showSelectionButton.setCommand(showSelectionCmd);
		showSelectionButton.removeListeners();
		showSelectionButton.addActionListener(this);

		showToolBar.add(showRestoreSelectionButton);
		// showRestoreSelectionButton.setBackground(new Color(153, 153, 255));
		setDimensionButtons(showRestoreSelectionButton);
		showRestoreSelectionButton.setToolTipText("Restore");
		// showRestoreSelectionButton.setCommand(showRestoreSelectionCmd);
		showRestoreSelectionButton.removeListeners();
		showRestoreSelectionButton.addActionListener(this);

		showToolBar.add(hideSelectionButton);
		// hideSelectionButton.setBackground(new Color(153, 153, 255));
		setDimensionButtons(hideSelectionButton);
		hideSelectionButton.setToolTipText("Hide Selection");
		// hideSelectionButton.setCommand(hideSelectionCmd);
		hideSelectionButton.removeListeners();
		hideSelectionButton.addActionListener(this);
				
		toolBar.add(showMaterialPointsLabelButton);
		setDimensionButtons(clearSelectionButton);
		showMaterialPointsLabelButton.setToolTipText("Show Material Points Label");
		showMaterialPointsLabelButton.setCommand(addCmdShowLabels);
		showMaterialPointsLabelButton.removeListeners();
		showMaterialPointsLabelButton.addActionListener(this);
		
		toolBar.add(showMaterialPointsCoordsButton);
		setDimensionButtons(clearSelectionButton);
		showMaterialPointsCoordsButton.setToolTipText("Show Material Points Coordinates");
		showMaterialPointsCoordsButton.setCommand(cdmShowVerticesCoords);
		showMaterialPointsCoordsButton.removeListeners();
		showMaterialPointsCoordsButton.addActionListener(this);

		tbs.add(selectToolBar);
		tbs.add(showToolBar);
		tbs.add(toolBar);

		return tbs;
	}

	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(0);
	}

	class IntFrameListner implements InternalFrameListener {

		public void internalFrameOpened(InternalFrameEvent e) {

		}

		public void internalFrameClosing(InternalFrameEvent e) {

		}

		public void internalFrameClosed(InternalFrameEvent e) {

		}

		public void internalFrameIconified(InternalFrameEvent e) {

		}

		public void internalFrameDeiconified(InternalFrameEvent e) {

		}

		public void internalFrameActivated(InternalFrameEvent e) {

		}

		public void internalFrameDeactivated(InternalFrameEvent e) {

		}

	}

	public IView getView() {
		return view;
	}

	public void setView(IView viewGL) {
		this.view = viewGL;
	}

	@Override
	public void setInitialInterface() {
		// TODO Auto-generated method stub

	}

	@Override
	public void setStateUndoRedo() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public void setAllLabels(Locale currentLoc) {
		this.currentLocale = currentLoc;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", currentLocale);

		this.setTitle(bundle.getString("INSANEDiscreteCrossSectionTitle") + InsaneProperties.getVersion());

		menuDiscreteCrossSection.setText(bundle.getString("menuDiscreteCrossSection"));

		// Menu View
		menuView.setText(bundle.getString("uiMenuView"));
		itemModelsSelection.setText(bundle.getString("uiItemModelSelection"));
		itemDisplay.setText(bundle.getString("uiItemDisplay"));

		menuZoom.setText(bundle.getString("uiMenuZoom"));
		itemWindow.setText(bundle.getString("uiItemWindow"));
		itemZoomIn.setText(bundle.getString("uiItemZoomIn"));
		itemZoomOut.setText(bundle.getString("uiItemZoomOut"));
		itemExtents.setText(bundle.getString("uiItemZoomExtends"));
		itemAll.setText(bundle.getString("uiItemZoomAll"));
		itemLastZoom.setText(bundle.getString("uiItemLastZoom"));
		itemRedraw.setText(bundle.getString("uiItemRedraw"));

		itemShowSelection.setText(bundle.getString("uiItemShowSelection"));
		itemHideSelection.setText(bundle.getString("uiItemHideSelection"));
		itemShowAll.setText(bundle.getString("uiItemShowAll"));
		itemProjectionXY.setText(bundle.getString("uiItemProjectionXY"));
		itemProjectionYZ.setText(bundle.getString("uiItemProjectionYZ"));
		itemProjectionXZ.setText(bundle.getString("uiItemProjectionXZ"));
		itemPerpectiveSE.setText(bundle.getString("uiItemPerspectiveSE"));
		itemPerpectiveSW.setText(bundle.getString("uiItemPerspectiveSW"));
		itemPerpective.setText(bundle.getString("uiItemPerspective"));
		itemRotationX.setText(bundle.getString("uiItemRotationX"));
		itemRotationY.setText(bundle.getString("uiItemRotationY"));
		itemRotationZ.setText(bundle.getString("uiItemRotationZ"));

		itemMoveDialog.setText(bundle.getString("uiItemMove"));
		itemViewGlobalAxis.setText(bundle.getString("uiItemGlobalAxis"));
		itemViewLocalAxis.setText(bundle.getString("uiItemLocalAxis"));

		// Menu Settings
		menuSettings.setText(bundle.getString("uiMenuSettings"));
		itemGenSettings.setText(bundle.getString("uiItemGenSettings"));
		itemLimitsSettings.setText(bundle.getString("uiItemLimitsSettings"));
		itemFaceSettings.setText(bundle.getString("uiItemFaceSettings"));
		itemEdgesSettings.setText(bundle.getString("uiItemEdgeSettings"));
		itemVertexSettings.setText(bundle.getString("uiItemVertexSettings"));
		itemScaleColorsSettings.setText(bundle.getString("uiItemScaleColorsSettings"));

		// Select Tool Bar
		selectToolBar.setName(bundle.getString("selectToolBarName"));
		selectButton.setToolTipText(bundle.getString("toolTipSelect"));
//		vertexSelectButton.setToolTipText(bundle.getString("toolTipSelectVertex"));
//		edgeSelectButton.setToolTipText(bundle.getString("toolTipSelectEdge"));
//		faceSelectButton.setToolTipText(bundle.getString("toolTipSelectFace"));
		clearSelectionButton.setToolTipText(bundle.getString("toolTipClearSelection"));

	//  Show toolbar
		showToolBar.setName(bundle.getString("showToolBarName"));
		showVerticesButton.setToolTipText(bundle.getString("toolTipShowVertices"));
		showEdgesButton.setToolTipText(bundle.getString("toolTipShowEdges"));
		showFacesButton.setToolTipText(bundle.getString("toolTipShowFaces"));

		// Zoom Tool Bar
		// zoomToolBar.setName(bundle.getString("zoomToolBarName"));
		redraw.setToolTipText(bundle.getString("toolTipRedraw"));
		zoom.setToolTipText(bundle.getString("toolTipZoomWindow"));
		zoomIn.setToolTipText(bundle.getString("toolTipZoomIn"));
		zoomOut.setToolTipText(bundle.getString("toolTipZoomOut"));
		zoomAll.setToolTipText(bundle.getString("toolTipZoomAll"));
		fit.setToolTipText(bundle.getString("toolTipFit"));
		zoomPrevious.setToolTipText(bundle.getString("toolTipZoomPrevious"));

		// viewToolBar.setName(bundle.getString("viewToolBarName"));
		xyPlanButton.setToolTipText(bundle.getString("toolTipXYPlane"));
		xzPlanButton.setToolTipText(bundle.getString("toolTipXZPlane"));
		yzPlanButton.setToolTipText(bundle.getString("toolTipYZPlane"));
		isoSEButton.setToolTipText(bundle.getString("toolTipPerspectiveSE"));
		isoSWButton.setToolTipText(bundle.getString("toolTipPerspectiveSW"));
		perspectiveButton.setToolTipText(bundle.getString("toolTipPerspective"));
		xRotationButton.setToolTipText(bundle.getString("toolTipRotationX"));
		yRotationButton.setToolTipText(bundle.getString("toolTipRotationY"));
		zRotationButton.setToolTipText(bundle.getString("toolTipRotationZ"));
		angle.setText(bundle.getString("angleJLabel"));
		setAngleStepField.setToolTipText(bundle.getString("toolTipAngleStep"));

		// Setting tool bar
		// mouseToolBar.setName(bundle.getString("mouseToolBar"));
		scaleButton.setToolTipText(bundle.getString("toolTipScale"));
		spinButton.setToolTipText(bundle.getString("toolTipSpin"));
		rotationButton.setToolTipText(bundle.getString("toolTipRotate"));
		moveButton.setToolTipText(bundle.getString("toolTipMove"));

	}

	/**
	 * Sets the Status Bar message.
	 * @param str The text to be shown
	 */
	public void setMessage(String str) {
		// this.messageField.setText(str);
	}

	/**
	 * Sets the Status Bar coord text.
	 * @param x The first "X" coordinate.
	 * @param y The second "Y" coordinate.
	 */
	public void setCoord(String x, String y) {
		InsaneInterface owner = ((InsaneInterface) this.getOwner());
		owner.setCoord("", "", "");
	}

	/** Sets the StateButtons of this Interface. */
	public void setStateButtons() {
		InsaneInterface frame = (InsaneInterface) this.getOwner();
		frame.getStatusBar().enableStateButtons();
		frame.getStatusBar().setStateButtons();

		frame.getStatusBar().getGridButton().setEnabled(true);
		frame.getStatusBar().getGridButton().setSelected(false);

		frame.getStatusBar().getSnapButton().setEnabled(false);
		frame.getStatusBar().getSnapButton().setSelected(false);

		frame.getStatusBar().getKeyBoardButton().setEnabled(false);
		frame.getStatusBar().getKeyBoardButton().setSelected(false);
	}

	private void setDimensionButtons(CmdButton btn) {
		Dimension dim = new Dimension(40, 30);
		btn.setSize(dim);
		btn.setPreferredSize(dim);
		btn.setMinimumSize(dim);
		btn.setMaximumSize(dim);
	}

}