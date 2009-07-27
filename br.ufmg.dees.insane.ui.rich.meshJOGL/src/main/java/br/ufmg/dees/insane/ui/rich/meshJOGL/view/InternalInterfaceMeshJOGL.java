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
package br.ufmg.dees.insane.ui.rich.meshJOGL.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Observable;
import java.util.ResourceBundle;

import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.command.BreakEdgeRelativeCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.CancelCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ColorSettingsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ConfigureElementsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DivideEdgesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.HideSelectionCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.LastZoomCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.LimitsSettingsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ListElementsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ObjectsInfoCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.RemoveObjectsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectAllCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectAllFacesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectAllVerticesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectClearCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectLineCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectWindowCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetPerspectiveSECommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetPerspectiveSWCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetPlanXYCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetPlanXZCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetPlanYZCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetRotationMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetRotationXCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetRotationYCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetRotationZCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectEdgeCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectFaceCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowAllCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowDistanceBetweenVerticesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowEdgesLabelCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowSelectionCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowVerticesCoordsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowVerticesLabelCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomAllCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomExtendsCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomInJOGLCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomOutJOGLCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomWheelCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.meshJOGL.controller.MeshJOGLPrepController;

/**
 * This class makes an Intenalframe for a Desktop, adapted for OpenGL.
 * @author Ferreira, Reginaldo, Pitangueira, Roque, Vilela, Carlos
 * @since october 2006
 * @version 18/02/2008
 * @version 24 July 2009 (adapted to OpenGL)
 */
public class InternalInterfaceMeshJOGL extends InsaneInternalInterface {

	private static final long	serialVersionUID		= 1L;

	private static FemModel		femModel 				= null;
	private Locale				currentLocale;
	
	private static DecimalField	dcfAngIncr				= new DecimalField();

	//private Command			cmdInformation			= new NotImplementedCommand(this);

	// File Commands
	private Command				cmdOpenMesh;			//= new OpenMeshCommand(this);
	private Command				cmdSaveFile;			//= new SaveFileCommand(this);
	private Command				cmdSaveFileAs;			//= new SaveFileAsCommand(this);
	private Command				cmdClose;				//= new CloseCommand(this);
	private Command				cmdExit;				//= new ExitCommand(this);

	// Windows Commands
	private Command				cmdTileView;			//= new TileViewCommand(this);
	private Command				cmdCascadeView;			//= new CascadeViewCommand(this);
	private Command				cmdAddView;				//= new NewViewCommand(this);
	private Command				cmdModelsAndViews;		//= new MeshModelListCommand(this);

	// View Commands
	private Command				cmdPan;					//= new SetMoveMouseCommand(this);
	private Command				cmdZoom					= new ZoomCommand(this);
	private Command				cmdZoomIn				= new ZoomInJOGLCommand(this);
	private Command				cmdZoomOut				= new ZoomOutJOGLCommand(this);
	private Command				cmdZoomWheel			= new ZoomWheelCommand(this);
	private Command				cmdZoomFit				= new ZoomExtendsCommandJOGL(this);
	private Command				cmdZoomAll				= new ZoomAllCommand(this);
	private Command				cmdLastZoom				= new LastZoomCommand(this);
	private Command				cmdRedraw				= new CancelCommandJOGL(this);
	private Command				setScaleMouseCmd;		//= new SetScaleMouseCommand(this);
	private Command				setRotationMouseCmd		= new SetRotationMouseCommandJOGL(this);
	private Command				setSpinMouseCmd;		//= new SetSpinMouseCommand(this);

	private Command				cmdSetPlanXY			= new SetPlanXYCommandJOGL(this);
	private Command				cmdSetPlanXZ			= new SetPlanXZCommandJOGL(this);
	private Command				cmdSetPlanYZ			= new SetPlanYZCommandJOGL(this);
	private Command				cmdRotationX			= new SetRotationXCommandJOGL(this);
	private Command				cmdRotationY			= new SetRotationYCommandJOGL(this);
	private Command				cmdRotationZ			= new SetRotationZCommandJOGL(this);
	private Command				cmdPerspectiveSE		= new SetPerspectiveSECommandJOGL(this);
	private Command				cmdPerspectiveSW		= new SetPerspectiveSWCommandJOGL(this);
	private Command				cmdHideSelected			= new HideSelectionCommand(this);
	private Command				cmdShowSelected			= new ShowSelectionCommand(this);
	private Command				cmdShowAll				= new ShowAllCommand(this);

	// Select Commands
	private Command				cmdSelectObj			= new SelectMouseCommandJOGL(this);
	private Command				cmdSelectByLine			= new SelectLineCommand(this);
	private Command				cmdSelectByWindow		= new SelectWindowCommand(this);
	private Command				cmdSelectAllFaces		= new SelectAllFacesCommand(this);
	private Command				cmdSelectAllEdges		= new SelectAllEdgesCommand(this);
	private Command				cmdSelectAllVertex		= new SelectAllVerticesCommand(this);
	private Command				cmdSelectAllBoundaries;	//= new SelectAllBoundariesCommand(this);
	private Command				cmdSelectAll			= new SelectAllCommand(this);
	private Command				cmdSelectClear			= new SelectClearCommand(this);
	private Command				cmdSelectOnlyVertex		= new SetSelectVertexCommand(this);
	private Command				cmdSelectOnlyEdges		= new SetSelectEdgeCommand(this);
	private Command				cmdSelectOnlyFaces		= new SetSelectFaceCommand(this);
	private Command				cmdSelectOnlyBoundary;	//= new SetSelectBoundaryCommand(this);

	// Mesh Command
	private Command				cmdBreakRelative		= new BreakEdgeRelativeCommand(this);
	private Command				cmdDivideOpenFace		= new DivideEdgesCommand(this);
	private Command				cmdDivideFaceBoundary;	//= new DivideFaceBoundaryCommand(this);
	private Command				cmdL2ToL3OrL4;			//= new DivideElemL2Command(this);
	private Command				cmdMappingLofting;		//= new SetMappingLoftingCommand(this);
	private Command				cmdMappingTrilinear;	//= new SetMappingTrilinearCommand(this);
	private Command				cmdMappingBilinear;		//= new SetMappingBilinearCommand(this);
	private Command				cmdMakeBoundary;		//= new MakeBoundaryCommand(this);
	private Command				cmdMakeAllBoundaries;	//= new MakeAutomaticMesh(this);
	private Command				cmdDelBoundary;			//= new RemoveBoundaryCommand(this);
	private Command				cmdDelete				= new RemoveObjectsCommand(this);
	private Command				cmdTriangulate;			//= new TriangulateCommand(this);

	// Node Attribute Commands
	private Command				cmdNodeAttributes;		//= new NodeAttributesCommand(this);
	private Command				cmdNodeForces;			//= new NodalLoadsCommand(this);

	// Element Attribute Commands
	private Command				cmdElPointLoads;		//= new FramedPointLoadsCommand(this);
	private Command				cmdElPlanePointLoads;	//= new ElemPlanePointLoadsCommand(this);
	private Command				cmdFrameElLineLoads;    //= new FramedLineLoadsCommand(this);
	private Command		        cmdPlaneElLineLoads;	//= new ElementLineLoadsCommand(this);
	private Command				cmdElAreaLoads;			//= new ElementAreaLoadsCommand(this);
	private Command				cmdElAttributes;		//= new ElementAttributesCommand(this);

	// Inquiry Commands
	private Command				cmdDistance				= new ShowDistanceBetweenVerticesCommand(this);
	private Command				cmdInquiry				= new ObjectsInfoCommand(this);

	// Settings Commands
	private Command				cmdSettings				= new ConfigureElementsCommand(this);
	private Command 			cmdLimitsSettings 		= new LimitsSettingsCommand(this);
	private Command 			cmdGridSettings; 		//= new GridSettingsCommand(this);
	private Command				cmdAxisSettings;		//= new AxisSettingsCommand(this);
	private Command				cmdColorsSettings		= new ColorSettingsCommand(this);

	// Mesh Commands
	private Command				cmdSetAttributes;		//= new SetGlobalAnalysisModelCommand(this);
	private Command				cmdCrossSectionList;	//= new ModelCrossSectionCommand(this);
	private Command				cmdMaterialList;		//= new ModelMaterialListCommand(this);
	private Command				cmdLoadingList;			//= new ModelLoadinglListCommand(this);

	private Command				cmdListElements			= new ListElementsCommand(this);
	
	private Command				cmdCheckData;			//= new CheckDataCommand(this);
	private Command				cmdBuildFemModel;		//= new MakeFemModelCommand(this);
	private Command             cmdExportFemModel;      //= new ExportXMLCommand(this);
	
	private Command				cmdTempChanges;			//= new FramedElemAttrCommand(this, 0);
	private Command				cmdIniEqNodalForces;	//= new FramedElemAttrCommand(this, 1);
	private Command				cmdEndReleases;			//= new FramedElemAttrCommand(this, 2);
	private Command				cmdPreStrains;			//= new FramedElemAttrCommand(this, 3);
	
	private Command             showNodalLoadsCmd;      //= new ShowNodalLoadsCommand(this);
	private Command             showElementLoadsCmd;    //= new ShowElementLoadsCommand(this);

	private Command 			cmdShowNodesLabels 		= new ShowVerticesLabelCommand(this);
	private Command 			cmdShowNodesCoords 		= new ShowVerticesCoordsCommand(this);
	private Command 			cmdShowElementsLabels 	= new ShowEdgesLabelCommand(this);
	private Command 			cmdShowElementsSection;	//= new ShowElementsSectionsCommand(this);


	
// ****************************************************************************
// Menu Itens
// ****************************************************************************

	// Menu File
	private static JMenu		menuFile				= new JMenu();
	private static CmdMenu		itemOpen				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private static CmdMenu		itemSave				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private static CmdMenu		itemSaveAs				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
	private static CmdMenu		itemClose				= new CmdMenu();
	private static CmdMenu		itemPrint				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Print16.gif")));
	private static CmdMenu		itemExit				= new CmdMenu();

	// Menu Inquiry
	private static JMenu		menuInquiry				= new JMenu();
	private static CmdMenu		itemInquiry				= new CmdMenu();
	private static CmdMenu		itemDist				= new CmdMenu();
	private static CmdMenu		itemListElements		= new CmdMenu();

	// Menu Window
	private static JMenu		menuWindow				= new JMenu();
	private static CmdMenu		itemCascade				= new CmdMenu();
	private static CmdMenu		itemTile				= new CmdMenu();

	// Menu Settings
	private static JMenu		menuSettings			= new JMenu();
	private static CmdMenu		itemToolBars			= new CmdMenu();
	private static CmdMenu		itemShowAxis			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
	private static CmdMenu		itemGrid				= new CmdMenu();
	private static CmdMenu		itemLimits				= new CmdMenu();
	private static CmdMenu		itemVEF					= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
	private static CmdMenu		itemColors				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));


	// Menu Edit
	private static JMenu		menuEdit				= new JMenu();
	private static CmdMenu		itemUndo				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
	private static CmdMenu		itemRedo				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
	private static CmdMenu		itemCut					= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
	private static CmdMenu		itemCopy				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
	private static CmdMenu		itemPaste				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
	private static CmdMenu		itemRemoveElem			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RemoveElem.gif")));

	// Menu Select
	private static JMenu		menuSelect				= new JMenu();
	private static CmdMenu		itemSelect				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private static CmdMenu		itemSelectByLine		= new CmdMenu();
	private static CmdMenu		itemSelectByWindow		= new CmdMenu();
	private static CmdMenu		itemSelAllVertex		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdMenu		itemSelAllEdges			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
	private static CmdMenu		itemSelAllFaces			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdMenu		itemSelAllBoundaries	= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectBoundary.gif")));
	private static CmdMenu		itemSelectAll			= new CmdMenu();
	private static CmdMenu		itemDeSelectAll			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

	// Menu View
	private static JMenu		menuView				= new JMenu();
	private static CmdMenu		itemAddView				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AddView16.gif")));
	private static CmdMenu		itemViews				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MdlView.gif")));
	
	private static CmdMenu		itemShowSelected		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
	private static CmdMenu		itemHideSelected		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));
	private static CmdMenu		itemShowAll				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
	private static CmdMenu		itemWindow				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdMenu		itemZoomIn				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdMenu		itemZoomOut				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdMenu		itemExtents				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdMenu		itemAll					= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdMenu		itemLastZoom			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdMenu		itemRedraw				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	private static CmdMenu		itemPan					= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private static CmdMenu		itemScale				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
	private static CmdMenu		itemSpin				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
	private static CmdMenu		itemRotation			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));
		
	private static CmdMenu		itemXYPlan				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdMenu		itemXZPlan				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdMenu		itemYZPlan				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdMenu		itemPerspectSE			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdMenu		itemPerspectSW			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdMenu		itemRotationX			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdMenu		itemRotationY			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdMenu		itemRotationZ			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));
	
	// Menu Mesh
	private static JMenu		menuMesh				= new JMenu();
	private static CmdMenu		itemBreak				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
	private static CmdMenu		itemDivideFramed		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
	private static CmdMenu		itemDivideBoundary		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DivideFace16.gif")));
	private static CmdMenu		itemL2ToL3OrL4			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElemL3L4.gif")));
	private static CmdMenu		itemSetAttributes		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AnalysisModel.gif")));
	private static CmdMenu		itemMkBoundary			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MakeBoundary.gif")));
	private static CmdMenu		itemDelBoundary			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DelBoundary.gif")));
	private static CmdMenu		itemMkRegion2			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Lofting16.gif")));
	private static CmdMenu		itemMkRegion3			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Trilinear16.gif")));
	private static CmdMenu		itemMkRegion4			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Bilinear16.gif")));
	private static CmdMenu		itemMkMesh			    = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mesh16.gif")));
	private static CmdMenu		itemTriangulate			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Triangulate.gif")));	

	
	// Menu Model
	private static JMenu		menuModel				= new JMenu();	
	private static CmdMenu		itemListData            = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Report16.gif")));
	private static CmdMenu		itemCheckData           = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Settings16.gif")));
	private static CmdMenu		itemBuiltFEM            = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Model16.gif")));
	private static CmdMenu		itemExportFEM           = new CmdMenu();
	
	// Menu Node
	private static JMenu		menuNode				= new JMenu();
	private static CmdMenu		itemNodeAttributes		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeParameters16.gif")));

	// Menu Element
	private static JMenu		menuElement				= new JMenu();
	private static CmdMenu		itemElemAttr			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElmAttributes16.gif")));
	private static CmdMenu		itemModelMatList		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material.gif")));
	private static CmdMenu		itemModelSecList		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Section.gif")));
	private static CmdMenu		itemElemEndReleases		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Liberation16.gif")));
	private static CmdMenu		itemElemTempChanges		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TempChange16.gif")));
	private static CmdMenu		itemElemPreStrains		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PreStrains16.gif")));
	private static CmdMenu		itemElemIniEqNForce		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/IniEqForce16.gif")));

	// Menu Loads
	private static JMenu		menuLoads				= new JMenu();
	private static CmdMenu		itemLoadings			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadComb16.gif")));
	private static CmdMenu		itemNodalLoads			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadNC16.gif")));
	private static CmdMenu		itemElemPtLoads			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadEC16.gif")));
	private static CmdMenu		itemElemLineLoads		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadED16.gif")));	
	private static CmdMenu		itemElemPlaneLineLoads	= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadEPLine16.gif")));
	private static CmdMenu		itemElemPlanePtLoads		    = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadPLEC16.gif")));
	private static CmdMenu		itemElemAreaLoads		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadSup16.gif")));


// ****************************************************************************
// ToolBars Butons
// ****************************************************************************

	// ToolBar File
	private static JToolBar		fileToolBar				= new JToolBar();
	private static CmdButton	btnOpen					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private static CmdButton	btnSave					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private static CmdButton	btnSaveAs				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
	private static CmdButton	btnUndo					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
	private static CmdButton	btnRedo					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));

	// ToolBar Zoom
	private static JToolBar		zoomToolBar				= new JToolBar();
	private static CmdButton	btnZoomExtents			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdButton	btnZoom					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdButton	btnZoomIn				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdButton	btnZoomOut				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdButton	btnZoomAll				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdButton	btnZoomPrevious			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdButton	btnRedraw				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

	// ToolBar Mouse Motion
	private static JToolBar		mouseToolBar			= new JToolBar();
	private static CmdButton	btnPan					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private static CmdButton	btnScale				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
	private static CmdButton	btnSpin					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
	private static CmdButton	btnRotation				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));

	// ToolBar View
	private static JToolBar		viewToolBar				= new JToolBar();
	private static CmdButton	btnAddView				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AddView16.gif")));
	private static CmdButton	btnMdlViews				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MdlView.gif")));
	private static CmdButton	btnXY					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdButton	btnXZ					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdButton	btnYZ					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdButton	btnIsoSE				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdButton	btnIsoSW				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdButton	btnRotationX			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdButton	btnRotationY			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdButton	btnRotationZ			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));

	// ToolBar Select
	private static JToolBar		selectToolBar			= new JToolBar();
	private static CmdButton	btnSelect				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private static CmdButton	btnSelectVertex			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdButton	btnSelectEdge			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
	private static CmdButton	btnSelectFace			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdButton	btnSelectBoundary		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectBoundary.gif")));
	private static CmdButton	btnSelectClear			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

	// ToolBar Modify
	private static JToolBar		modifyToolBar			= new JToolBar();
	private static CmdButton	btnRemoveElem			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RemoveElem.gif")));

	// ToolBar Inquiry
	private static JToolBar		inquiryToolBar			= new JToolBar();
	private static CmdButton	btnDistance				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Distance.gif")));
	private static CmdButton	btnListObject			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Information24.gif")));

	// ToolBar Settings
	private static JToolBar		settingsToolBar			= new JToolBar();
	private static CmdButton	btnAxis					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
	private static CmdButton	btnVEF					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
	private static CmdButton	btnColors				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));

	// ToolBar Mesh
	private static JToolBar		meshToolBar				= new JToolBar();
	private static CmdButton	btnBreak				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
	private static CmdButton	btnDivideFramed			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
	private static CmdButton	btnDivideBoundary		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DivideFace16.gif")));
	private static CmdButton	btnL3L4					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElemL3L4.gif")));
	private static CmdButton	btnMkBoundary			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MakeBoundary.gif")));
	private static CmdButton	btnMkMesh		        = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mesh16.gif")));
	private static CmdButton	btnDelBoundary			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DelBoundary.gif")));
	private static CmdButton	btnMkRegion2			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Lofting16.gif")));
	private static CmdButton	btnMkRegion3			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Trilinear16.gif")));
	private static CmdButton	btnMkRegion4			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Bilinear16.gif")));
	private static CmdButton	btnTriangulate			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Triangulate.gif")));
	private static CmdButton	btnSetAttributes		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AnalysisModel.gif")));
	

	private static JToolBar		nodeToolBar				= new JToolBar();
	private static CmdButton	btnNodeAttributes		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeParameters16.gif")));

	private static JToolBar		elmToolBar				= new JToolBar();
	private static CmdButton	btnElmAttributes		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElmAttributes16.gif")));
	private static CmdButton	btnEndReleases			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Liberation16.gif")));
	private static CmdButton	btnTempChanges			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TempChange16.gif")));
	private static CmdButton	btnPreStrains			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PreStrains16.gif")));
	private static CmdButton	btnIniEqNForce			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/IniEqForce16.gif")));

	private static JToolBar		loadsToolBar			= new JToolBar();
	private static CmdButton	btnLoadings				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadComb16.gif")));
	private static CmdButton	btnNodalLoads			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadNC16.gif")));
	private static CmdButton	btnElemPtLoads			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadEC16.gif")));
	private static CmdButton	btnElemPlanePtLoads		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadPLEC16.gif")));
	private static CmdButton	btnElemLineLoads		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadED16.gif")));	
	private static CmdButton	btnElemPlaneLineLoads	= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadEPLine16.gif")));
	private static CmdButton	btnElemAreaLoads		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadSup16.gif")));

	private static JToolBar		secmatToolBar			= new JToolBar();
	private static CmdButton	btnSectionList			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Section.gif")));
	private static CmdButton	btnMaterialList			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material.gif")));
	
	private static JToolBar		modelToolBar		    = new JToolBar();
	private static CmdButton	btnCheckData            = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Settings16.gif")));
	private static CmdButton	btnBuildFem             = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Model16.gif")));


	private static CmdButton	btnExportXMLFem         = new CmdButton("E");
	
	// ToolBar OnOff
	private static JToolBar		onOffToolBar				= new JToolBar();
	private static CmdButton    showElementLoadsButton 		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLoad.gif")));
	private static CmdButton    showNodalLoadsButton 		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodalLoad.gif")));
	
	// ToolBar Show
	private static JToolBar		showToolBar					= new JToolBar();
	private static CmdButton 	showNodesLabelButton 		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesLabel.gif")));
	private static CmdButton 	showNodesCoordsButton 	 	= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesCoord.gif")));
	private static CmdButton 	showElementsLabelsButton 	= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLabel.gif")));
	private static CmdButton 	showElementsSectionButton 	= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SectionList.gif")));	
	private static CmdButton 	btnShowSelected     		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
	private static CmdButton 	btnShowAll          		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
	private static CmdButton 	btnHideSelected     		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));
		
// *****************************************************************************

	/**
	 * The constructor method. <br>
	 * Calls the setInitialInterface() method throwing an exception.
	 */
	public InternalInterfaceMeshJOGL() {
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

// ****************************************************************************

	/**
	 * Initializes the internal frame.
	 * @throws Exception The txt
	 */
	private void init() throws Exception {
		this.validate();
		this.getContentPane().add(this.getDrawArea(), BorderLayout.CENTER);
		this.setFonts();
		this.setInitialInterface();
	}

// ****************************************************************************

	/** Sets the initial Interface. */
	public void setInitialInterface() {
		this.setView(new MeshJOGLView(this));

		// Makes the panelDraw
		this.getDrawArea().setLayout(new BorderLayout());
		this.getDrawArea().removeAll();
		this.getDrawArea().add(((MeshJOGLView) this.getView()).getDrawingArea(), BorderLayout.CENTER);
		this.getDrawArea().repaint();
		this.getDrawArea().updateUI();

		// Updates the DrawingArea
		DrawingAreaJOGL da = ((MeshJOGLView) this.getView()).getDrawingAreaJOGL();

		da.setBackground(this.getView().getViewState().getBgcolor());
		da.setGridColor(this.getView().getViewState().getGridColor());
		da.removeAllCommands();
		da.setWheelCommand(cmdZoomWheel);
		//da.setMouseWheelDraggedCmd(new SetWheelMoveMouseB2Command(this));
		da.setCursor();
		da.setClickedCommand(null);
		//da.setZoom(((PrepViewState) this.getView().getViewState()).getLimits());
		//da.setRepainting(true);
		//da.setGrid(false);
		//da.setSnap(false);

		this.repaint();
	}

// ****************************************************************************

	/**
	 * Sets the coordinates to the status bar.
	 * @param x The String x
	 * @param y The String y
	 */
	public void setCoord(String x, String y) {
		NumberFormat nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(2);
		nf.setMinimumFractionDigits(2);
		nf.setMaximumIntegerDigits(3);
		nf.setMinimumIntegerDigits(1);

		InsaneInterface owner = ((InsaneInterface) this.getOwner());
		owner.setCoord("X= " + x, " |  Y= " + y, " |  Z= ");
	}

// ****************************************************************************

	/**
	 * Sets the Mesh Model to this Internal Interface.
	 * @param mdl The PrepModel
	 */
	public void setMeshModel(PrepModel mdl) {
		this.getController().setMeshModel(mdl);
		this.getController().init();
		this.getController().compose();
	}

// ****************************************************************************

	/**
	 * Gets the Geometric Model.
	 * @return MeshPrepModel
	 */
	public MeshPrepModel getModel() {
		MeshPrepModel mdl;
		mdl = ((MeshJOGLPrepController) ((MeshJOGLView) this.getView()).getControllerJOGL()).getMeshModel();
		return mdl;
	}

// ****************************************************************************

	/**
	 * Returns the current controller.
	 * @return The current controller.
	 */
	public MeshJOGLPrepController getController() {
		return (MeshJOGLPrepController) ((MeshJOGLView) this.getView()).getControllerJOGL();
	}

// ****************************************************************************
	
	/** {@inheritDoc} */
	public void update(Observable arg0, Object arg1) {
		this.getView().getDrawingArea().recompose();
		this.getModel().setIsModified(true);
		this.setTitle("<+>  " + this.getController().getMeshModel().getName() + " - " + this.getName());
		this.setFemModel(null);
		this.updateMenuAndToolBarModel();
	}

// ****************************************************************************

	/**
	 * Return the name of the internal frame.
	 * @return this.getName()
	 */
	public String getIntFrameName() {
		return this.getName();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public int getModule() {
		return InsaneConstants.MODULE_MESH;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public ArrayList<JMenu> getMenuList() {

		ArrayList<JMenu> menus = new ArrayList<JMenu>();

		if (!this.getController().getMeshModel().hasAttributes()) {
			menus.add(getMenuEdit());
			menus.add(getMenuView());
			menus.add(getMenuSelect());
			menus.add(getMenuSettings());
			menus.add(getMenuMesh());
			menus.add(getMenuWindow());
			if (this.getModel().getCombinedElemType().equalsIgnoreCase("PLANE")) {
				itemDivideFramed.setEnabled(false);
				itemBreak.setEnabled(false);
				itemL2ToL3OrL4.setEnabled(false);
				itemDivideBoundary.setEnabled(true);
			} else if (this.getModel().getCombinedElemType().equalsIgnoreCase("FRAMED")) {
				itemDivideFramed.setEnabled(true);
				itemBreak.setEnabled(true);
				itemL2ToL3OrL4.setEnabled(true);
				itemDivideBoundary.setEnabled(false);
			} else {
				itemDivideFramed.setEnabled(true);
				itemBreak.setEnabled(true);
				itemL2ToL3OrL4.setEnabled(true);
				itemDivideBoundary.setEnabled(true);
			}
		} else {
			menus.add(getMenuEdit());
			menus.add(getMenuView());
			menus.add(getMenuSelect());
			menus.add(getMenuSettings());
			menus.add(getMenuModel());
			menus.add(getMenuNode());
			menus.add(getMenuElement());
			menus.add(getMenuWindow());
			
			ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", currentLocale);
			String anModelTxt = this.getController().getMeshModel().getGlobalAnTypeId();
			if ((anModelTxt.equals(bundle.getString("dlgAnalysis_msg18")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg19")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg20")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg21")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg22")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg23")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg24")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg25")))) {
				this.enableLoadButtons(false);					
			} else {
				this.enableLoadButtons(true);
			}
			
			if ((anModelTxt.equals(bundle.getString("dlgAnalysis_msg1")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg2")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg3")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg4")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg5")))
			 || (anModelTxt.equals(bundle.getString("dlgAnalysis_msg6")))) {
				itemElemTempChanges.setEnabled(true);
				itemElemEndReleases.setEnabled(true);
				itemElemPreStrains.setEnabled(true);
				itemElemIniEqNForce.setEnabled(true);
				btnTempChanges.setEnabled(true);
				btnEndReleases.setEnabled(true);
				btnPreStrains.setEnabled(true);
				btnIniEqNForce.setEnabled(true);
			} else {
				itemElemTempChanges.setEnabled(false);
				itemElemEndReleases.setEnabled(false);
				itemElemPreStrains.setEnabled(false);
				itemElemIniEqNForce.setEnabled(false);
				btnTempChanges.setEnabled(false);
				btnEndReleases.setEnabled(false);
				btnPreStrains.setEnabled(false);
				btnIniEqNForce.setEnabled(false);
			}
		}

		this.getView().getDrawingArea().removeAllCommands();
		this.setMenuFile();
		this.setStateButtons();

		return menus;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public ArrayList<JToolBar> getNorthToolBarList() {

		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		if (!this.getController().getMeshModel().hasAttributes()) {
			tbs.add(getToolBarFile());
			tbs.add(getToolBarSettings());
			tbs.add(getToolBarMesh());
			if (this.getModel().getCombinedElemType().equalsIgnoreCase("PLANE")) {
				btnDivideFramed.setEnabled(false);
				btnBreak.setEnabled(false);
				btnL3L4.setEnabled(false);
				btnDivideBoundary.setEnabled(true);
			} else if (this.getModel().getCombinedElemType().equalsIgnoreCase("FRAMED")) {
				btnDivideFramed.setEnabled(true);
				btnBreak.setEnabled(true);
				btnL3L4.setEnabled(true);
				btnDivideBoundary.setEnabled(false);
			} else {
				btnDivideFramed.setEnabled(true);
				btnBreak.setEnabled(true);
				btnL3L4.setEnabled(true);
				btnDivideBoundary.setEnabled(true);
			}
		} else {
			tbs.add(getToolBarFile());
			tbs.add(getToolBarSettings());
			tbs.add(getToolBarSecMat());
			tbs.add(getToolBarLoads());
			tbs.add(getToolBarNode());
			tbs.add(getToolBarElement());
			tbs.add(getToolBarModel());
		}

		return tbs;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public ArrayList<JToolBar> getEastToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarZoom());
		tbs.add(getToolBarView());
		tbs.add(getToolBarMouse());
		return tbs;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public ArrayList<JToolBar> getWestToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarSelect());
		if (!this.getController().getMeshModel().hasAttributes()) {
			tbs.add(getToolBarModify());
			tbs.add(getToolBarInquiry());
			tbs.add(getToolBarOnOff());
			tbs.add(getToolBarShowHideObjects());
		} else {
			tbs.add(getToolBarInquiry());
			tbs.add(getToolBarOnOff());
			tbs.add(getToolBarShowHideObjects());
		}
		
		return tbs;
	}

// ****************************************************************************

	/** Makes the File menu with its components. */
	private void setMenuFile() {
		InsaneInterface frame = (InsaneInterface) this.getOwner();
		frame.getItemSave().setCommand(cmdSaveFile);
		frame.getItemSaveAs().setCommand(cmdSaveFileAs);
		frame.getItemClose().setCommand(cmdClose);
		frame.getItemExit().setCommand(cmdExit);
		frame.getItemOpenMesh().setCommand(cmdOpenMesh);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void setStateUndoRedo() {
		InsaneInterface frame = ((InsaneInterface) this.getOwner());

		int contUndo = frame.getUndoCmd().getUndoList().size();
		if (contUndo == 0) {
			itemUndo.setEnabled(false);
			btnUndo.setEnabled(false);
		} else {
			itemUndo.setEnabled(true);
			btnUndo.setEnabled(true);
		}

		int contRedo = frame.getRedoCmd().getRedoList().size();
		if (contRedo == 0) {
			itemRedo.setEnabled(false);
			btnRedo.setEnabled(false);
		} else {
			itemRedo.setEnabled(true);
			btnRedo.setEnabled(true);
		}
	}

// ****************************************************************************

	/** Sets the state of the buttons Grid / Snap / Keyboard. */
	private void setStateButtons() {
		InsaneInterface frame = (InsaneInterface) this.getOwner();
		frame.getStatusBar().enableStateButtons();
		frame.getStatusBar().setStateButtons();
		frame.getStatusBar().getKeyBoardButton().setEnabled(false);
		frame.getStatusBar().getKeyBoardButton().setSelected(false);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void setAllLabels(Locale currentLoc) {
		this.currentLocale = currentLoc;
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", currentLocale);

		// Menu File
		menuFile.setText(bundle.getString("uiMnuFile"));
		itemOpen.setText(bundle.getString("uiOpen"));
		itemSave.setText(bundle.getString("uiSave"));
		itemSaveAs.setText(bundle.getString("uiSave As"));
		itemClose.setText(bundle.getString("uiClose"));
		itemPrint.setText(bundle.getString("uiPrint"));
		itemExit.setText(bundle.getString("uiExit"));

		// Menu Inquiry
		menuInquiry.setText(bundle.getString("uiMnuInquiry"));

		itemInquiry.setText(bundle.getString("uiSelectElement"));
		btnListObject.setToolTipText(bundle.getString("uiSelectElement"));

		itemDist.setText(bundle.getString("uiDistance"));
		btnDistance.setToolTipText(bundle.getString("uiDistance"));

		itemListElements.setText(bundle.getString("uiPlanarSubdivision"));

		// Menu Mesh
		menuMesh.setText(bundle.getString("uiMesh"));

		itemDivideFramed.setText(bundle.getString("uiDivideFrame"));
		itemDivideBoundary.setText(bundle.getString("uiDivideBoundary"));
		itemL2ToL3OrL4.setText(bundle.getString("uiMesh_L2ToL3OrL4"));
		itemBreak.setText(bundle.getString("uiBreak"));

		btnDivideFramed.setToolTipText(bundle.getString("uiDivideFrame"));
		btnDivideBoundary.setToolTipText(bundle.getString("uiDivideBoundary"));
		btnL3L4.setToolTipText(bundle.getString("uiMesh_L2ToL3OrL4"));
		btnBreak.setToolTipText(bundle.getString("uiBreak"));

		itemSetAttributes.setText(bundle.getString("uiMesh_SetAttributes"));
		btnSetAttributes.setToolTipText(bundle.getString("uiMesh_SetAttributes"));

		itemMkMesh.setText(bundle.getString("uiMesh_MkMesh"));
		itemMkBoundary.setText(bundle.getString("uiMesh_MkBoundary"));
		itemDelBoundary.setText(bundle.getString("uiMesh_DelBoundary"));
		itemMkRegion2.setText(bundle.getString("uiMesh_MkRegion2"));
		itemMkRegion3.setText(bundle.getString("uiMesh_MkRegion3"));
		itemMkRegion4.setText(bundle.getString("uiMesh_MkRegion4"));
		itemTriangulate.setText(bundle.getString("uiMeshTriangulate"));
		
		btnMkMesh.setToolTipText(bundle.getString("uiMesh_MkMesh"));
		btnMkBoundary.setToolTipText(bundle.getString("uiMesh_MkBoundary"));
		btnDelBoundary.setToolTipText(bundle.getString("uiMesh_DelBoundary"));
		btnMkRegion2.setToolTipText(bundle.getString("uiMesh_MkRegion2"));
		btnMkRegion3.setToolTipText(bundle.getString("uiMesh_MkRegion3"));
		btnMkRegion4.setToolTipText(bundle.getString("uiMesh_MkRegion4"));
		btnTriangulate.setToolTipText(bundle.getString("uiMeshTriangulate"));

		itemRemoveElem.setText(bundle.getString("uiRemoveElem"));
		btnRemoveElem.setToolTipText(bundle.getString("uiRemoveElem"));

		// Menu Node
		menuNode.setText(bundle.getString("uiFem_Node"));
		itemNodeAttributes.setText(bundle.getString("uiFem_NodeAtt"));
		nodeToolBar.setName(bundle.getString("uiFem_Node"));
		btnNodeAttributes.setToolTipText(bundle.getString("uiFem_NodeAtt"));
		
		
		// Menu Model
		menuModel.setText(bundle.getString("uiModel"));
		itemListData.setText(bundle.getString("uiModel_DataStructute"));
		itemCheckData.setText(bundle.getString("uiModel_CheckDate"));
		itemBuiltFEM.setText(bundle.getString("uiModel_BuiltFEM"));
		itemExportFEM.setText(bundle.getString("uiModel_ExportFEM"));
		btnCheckData.setToolTipText(bundle.getString("uiModel_CheckDate"));
		btnBuildFem.setToolTipText(bundle.getString("uiModel_BuiltFEM"));
		btnExportXMLFem.setToolTipText(bundle.getString("uiModel_ExportFEM"));

		
		// Menu Element
		menuElement.setText(bundle.getString("uiFem_Element"));
		itemElemAttr.setText(bundle.getString("uiFem_ElemAtt"));
		itemModelMatList.setText(bundle.getString("uiFem_MaterialList"));
		itemModelSecList.setText(bundle.getString("uiFem_SectionList"));
		itemElemEndReleases.setText(bundle.getString("uiFem_EndReleases"));
		itemElemTempChanges.setText(bundle.getString("uiFem_TempChanges"));
		itemElemPreStrains.setText(bundle.getString("uiFem_PreStrains"));
		itemElemIniEqNForce.setText(bundle.getString("uiFem_IniEquiNodeForces"));

		elmToolBar.setName(bundle.getString("uiFem_Element"));
		btnElmAttributes.setToolTipText(bundle.getString("uiFem_ElemAtt"));
		btnEndReleases.setToolTipText(bundle.getString("uiFem_EndReleases"));
		btnTempChanges.setToolTipText(bundle.getString("uiFem_TempChanges"));
		btnPreStrains.setToolTipText(bundle.getString("uiFem_PreStrains"));
		btnIniEqNForce.setToolTipText(bundle.getString("uiFem_IniEquiNodeForces"));

		// ToolBar Section/Material
		secmatToolBar.setName(bundle.getString("uiSecMatToolBar"));
		btnMaterialList.setToolTipText(bundle.getString("uiFem_MaterialList"));
		btnSectionList.setToolTipText(bundle.getString("uiFem_SectionList"));

		// Menu Loads
		menuLoads.setText(bundle.getString("uiFem_Load"));
		itemLoadings.setText(bundle.getString("uiFem_Combin"));
		itemNodalLoads.setText(bundle.getString("uiFem_NForces"));
		itemElemPtLoads.setText(bundle.getString("uiFem_ECForces"));
		itemElemLineLoads.setText(bundle.getString("uiFem_EDForces"));
		itemElemPlaneLineLoads.setText(bundle.getString("uiFem_EPlnLoad"));
		itemElemPlanePtLoads.setText(bundle.getString("uiFem_EPtForces"));
		itemElemAreaLoads.setText(bundle.getString("uiFem_ESForces"));

		loadsToolBar.setName(bundle.getString("uiFem_Load"));
		btnLoadings.setToolTipText(bundle.getString("uiFem_Combin"));
		btnNodalLoads.setToolTipText(bundle.getString("uiFem_NForces"));
		btnElemPtLoads.setToolTipText(bundle.getString("uiFem_ECForces"));
		btnElemLineLoads.setToolTipText(bundle.getString("uiFem_EDForces"));
		btnElemPlaneLineLoads.setToolTipText(bundle.getString("uiFem_EPlnLoad"));
		btnElemPlanePtLoads.setToolTipText(bundle.getString("uiFem_EPtForces"));
		btnElemAreaLoads.setToolTipText(bundle.getString("uiFem_ESForces"));

		// Menu Window
		menuWindow.setText(bundle.getString("uiMnuWindow"));
		itemCascade.setText(bundle.getString("uiCascade"));
		itemTile.setText(bundle.getString("uiTile"));

		// Menu Settings
		menuSettings.setText(bundle.getString("uiMnuSettings"));

		itemShowAxis.setText(bundle.getString("uiShowAxis"));
		btnAxis.setToolTipText(bundle.getString("uiShowAxis"));

		itemToolBars.setText(bundle.getString("uiToolBars"));
		itemGrid.setText(bundle.getString("uiGridSpacing"));
		itemLimits.setText(bundle.getString("uiDrawingArea"));

		itemVEF.setText(bundle.getString("uiVEF"));
		btnVEF.setToolTipText(bundle.getString("uiVEF"));

		itemColors.setText(bundle.getString("uiColors"));
		btnColors.setToolTipText(bundle.getString("uiColors"));

		// Menu Edit
		menuEdit.setText(bundle.getString("uiMnuEdit"));
		itemUndo.setText(bundle.getString("uiUndo"));
		itemRedo.setText(bundle.getString("uiRedo"));
		itemCut.setText(bundle.getString("uiCut"));
		itemCopy.setText(bundle.getString("uiCopy"));
		itemPaste.setText(bundle.getString("uiPaste"));
		itemUndo.setText(bundle.getString("uiUndo"));
		btnUndo.setToolTipText(bundle.getString("uiUndo"));
		itemRedo.setText(bundle.getString("uiRedo"));
		btnRedo.setToolTipText(bundle.getString("uiRedo"));

		// Menu Select
		menuSelect.setText(bundle.getString("uiMnuSelect"));
		itemSelect.setText(bundle.getString("uiSelect"));
		itemSelectByLine.setText(bundle.getString("uiSelectByLine"));
		itemSelectByWindow.setText(bundle.getString("uiSelectByWindow"));
		itemSelectAll.setText(bundle.getString("uiSelectAll"));
		itemDeSelectAll.setText(bundle.getString("uiUnselectAll"));
		itemSelAllVertex.setText(bundle.getString("uiSelectAllNodes"));
		itemSelAllEdges.setText(bundle.getString("uiSelectAllBarElem"));
		itemSelAllFaces.setText(bundle.getString("uiSelectAllParElem"));
		itemSelAllBoundaries.setText(bundle.getString("uiSelectAllBoundary"));

		selectToolBar.setName(bundle.getString("uiSelectToolBar"));
		btnSelect.setToolTipText(bundle.getString("uiMnuSelect"));
		btnSelectVertex.setToolTipText(bundle.getString("cmdSelect_msg23"));
		btnSelectEdge.setToolTipText(bundle.getString("cmdSelect_msg24"));
		btnSelectFace.setToolTipText(bundle.getString("cmdSelect_msg25"));
		btnSelectBoundary.setToolTipText(bundle.getString("cmdSelect_msg29"));
		btnSelectClear.setToolTipText(bundle.getString("uiUnselectAll"));

		// Menu View
		menuView.setText(bundle.getString("uiMnuView"));
		itemAddView.setText(bundle.getString("uiAddView"));
		btnAddView.setToolTipText(bundle.getString("uiAddView"));

		itemViews.setText(bundle.getString("uiModelsAndViews"));
		btnMdlViews.setToolTipText(bundle.getString("uiModelsAndViews"));

		itemShowSelected.setText(bundle.getString("uiShowSelected"));
		btnShowSelected.setToolTipText(bundle.getString("uiShowSelected"));
		
		itemHideSelected.setText(bundle.getString("uiHideSelected"));
		btnHideSelected.setToolTipText(bundle.getString("uiHideSelected"));
		
		itemShowAll.setText(bundle.getString("uiShowAll"));
		btnShowAll.setToolTipText(bundle.getString("uiShowAll"));

		itemWindow.setText(bundle.getString("uiWindow"));
		btnZoom.setToolTipText(bundle.getString("uiWindow"));

		itemZoomIn.setText(bundle.getString("uiIn"));
		btnZoomIn.setToolTipText(bundle.getString("uiIn"));

		itemZoomOut.setText(bundle.getString("uiOut"));
		btnZoomOut.setToolTipText(bundle.getString("uiOut"));

		itemExtents.setText(bundle.getString("uiExtents"));
		btnZoomExtents.setToolTipText(bundle.getString("uiExtents"));

		itemAll.setText(bundle.getString("uiAll"));
		btnZoomAll.setToolTipText(bundle.getString("uiAll"));

		itemLastZoom.setText(bundle.getString("uiLast"));
		btnZoomPrevious.setToolTipText(bundle.getString("uiLast"));

		itemRedraw.setText(bundle.getString("uiRedraw"));
		btnRedraw.setToolTipText(bundle.getString("uiRedraw"));

		itemPan.setText(bundle.getString("uiPan"));
		btnPan.setToolTipText(bundle.getString("uiPan"));
		
		itemScale.setText(bundle.getString("uiViewScale"));
		btnScale.setToolTipText(bundle.getString("uiViewScale"));
		
		itemSpin.setText(bundle.getString("uiViewSpin"));
		btnSpin.setToolTipText(bundle.getString("uiViewSpin"));
		
		itemRotation.setText(bundle.getString("uiViewRotation"));
		btnRotation.setToolTipText(bundle.getString("uiViewRotation"));
		
		itemXYPlan.setText(bundle.getString("uiProjectionXY"));
		btnXY.setToolTipText(bundle.getString("uiProjectionXY"));

		itemXZPlan.setText(bundle.getString("uiProjectionXZ"));
		btnXZ.setToolTipText(bundle.getString("uiProjectionXZ"));

		itemYZPlan.setText(bundle.getString("uiProjectionYZ"));
		btnYZ.setToolTipText(bundle.getString("uiProjectionYZ"));

		itemPerspectSE.setText(bundle.getString("uiIsometricSEView"));
		itemPerspectSW.setText(bundle.getString("uiIsometricSEView"));
		btnIsoSE.setToolTipText(bundle.getString("uiIsometricSEView"));
		btnIsoSW.setToolTipText(bundle.getString("uiIsometricSWView"));

		itemRotationX.setText(bundle.getString("uiRotateinXaxis"));
		btnRotationX.setToolTipText(bundle.getString("uiRotateinXaxis"));

		itemRotationY.setText(bundle.getString("uiRotateinYaxis"));
		btnRotationY.setToolTipText(bundle.getString("uiRotateinYaxis"));

		itemRotationZ.setText(bundle.getString("uiRotateinZaxis"));
		btnRotationZ.setToolTipText(bundle.getString("uiRotateinZaxis"));
			
		showNodesLabelButton.setToolTipText(bundle.getString("uiShowNodeLabels"));
		showNodesCoordsButton.setToolTipText(bundle.getString("uiShowNodeCoords"));
		showElementsLabelsButton.setToolTipText(bundle.getString("uiShowElementCoords"));
		showElementsSectionButton.setToolTipText(bundle.getString("uiShowSectionId"));
		
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent evt) {
		// ((NewModelMeshCommand)this.cmdNewModel).setFrame((InsaneInterface)this.getOwner());
		CommandHolder obj = (CommandHolder) evt.getSource();
		obj.getCommand().execute();
	}

// ****************************************************************************

	/**
	 * Makes the Window menu with its components.
	 * @return menuWindow
	 */
	private JMenu getMenuWindow() {
		menuWindow.removeAll();
		menuWindow.setMnemonic(KeyEvent.VK_W);

		menuWindow.add(itemCascade);
		itemCascade.setCommand(cmdCascadeView);
		itemCascade.addActionListener(this);
		itemCascade.setMnemonic(KeyEvent.VK_C);
		itemCascade.setEnabled(false);

		menuWindow.add(itemTile);
		itemTile.setCommand(cmdTileView);
		itemTile.addActionListener(this);
		itemTile.setMnemonic(KeyEvent.VK_T);
		itemTile.setEnabled(false);

		return menuWindow;
	}

// ***************************************************************************

	/**
	 * Makes the Settings menu with its components.
	 * @return menuSettings
	 */
	private JMenu getMenuSettings() {
		menuSettings.removeAll();
		menuSettings.setMnemonic(KeyEvent.VK_S);

		menuSettings.add(itemShowAxis);
		itemShowAxis.removeListeners();
		itemShowAxis.setCommand(cmdAxisSettings);
		itemShowAxis.addActionListener(this);
		itemShowAxis.setEnabled(false);
		
		menuSettings.add(itemVEF);
		itemVEF.removeListeners();
		itemVEF.setCommand(cmdSettings);
		itemVEF.addActionListener(this);
		
		menuSettings.add(itemColors);
		itemColors.removeListeners();
		itemColors.setCommand(cmdColorsSettings);
		itemColors.addActionListener(this);
		
		menuSettings.addSeparator();

		menuSettings.add(itemLimits);
		itemLimits.removeListeners();
		itemLimits.setCommand(cmdLimitsSettings);
		itemLimits.addActionListener(this);

		menuSettings.add(itemGrid);
		itemGrid.removeListeners();
		itemGrid.setCommand(cmdGridSettings);
		itemGrid.addActionListener(this);
		itemGrid.setEnabled(false);

		return menuSettings;
	}

// ***************************************************************************
	
	/**
	 * Makes the View menu with its components.
	 * @return menuView
	 */
	private JMenu getMenuView() {
		menuView.removeAll();
		menuView.setMnemonic(KeyEvent.VK_V);

		menuView.add(itemAddView);
		itemAddView.removeListeners();
		itemAddView.setCommand(cmdAddView);
		itemAddView.addActionListener(this);
		itemAddView.setEnabled(false);

		menuView.add(itemViews);
		itemViews.removeListeners();
		itemViews.setToolTipText("Manager Models and Views.");
		itemViews.setCommand(cmdModelsAndViews);
		itemViews.addActionListener(this);
		itemViews.setEnabled(false);

		menuView.addSeparator();

		menuView.add(itemRedraw);
		itemRedraw.removeListeners();
		itemRedraw.setCommand(cmdRedraw);
		itemRedraw.addActionListener(this);
	
		menuView.add(itemPan);
		itemPan.removeListeners();
		itemPan.setCommand(cmdPan);
		itemPan.addActionListener(this);
		itemPan.setEnabled(false);

		menuView.add(itemWindow);
		itemWindow.removeListeners();
		itemWindow.setCommand(cmdZoom);
		itemWindow.addActionListener(this);

		menuView.add(itemZoomIn);
		itemZoomIn.removeListeners();
		itemZoomIn.setCommand(cmdZoomIn);
		itemZoomIn.addActionListener(this);

		menuView.add(itemZoomOut);
		itemZoomOut.removeListeners();
		itemZoomOut.setCommand(cmdZoomOut);
		itemZoomOut.addActionListener(this);

		menuView.add(itemAll);
		itemAll.removeListeners();
		itemAll.setCommand(cmdZoomAll);
		itemAll.addActionListener(this);

		menuView.add(itemExtents);
		itemExtents.removeListeners();
		itemExtents.setCommand(cmdZoomFit);
		itemExtents.addActionListener(this);

		menuView.add(itemLastZoom);
		itemLastZoom.removeListeners();
		itemLastZoom.setCommand(cmdLastZoom);
		itemLastZoom.addActionListener(this);

		menuView.addSeparator();

		menuView.add(itemShowSelected);
		itemShowSelected.removeListeners();
		itemShowSelected.setCommand(cmdShowSelected);
		itemShowSelected.addActionListener(this);

		menuView.add(itemHideSelected);
		itemHideSelected.removeListeners();
		itemHideSelected.setCommand(cmdHideSelected);
		itemHideSelected.addActionListener(this);

		menuView.add(itemShowAll);
		itemShowAll.removeListeners();
		itemShowAll.setCommand(cmdShowAll);
		itemShowAll.addActionListener(this);

		menuView.addSeparator();

		menuView.add(itemXYPlan);
		itemXYPlan.removeListeners();
		itemXYPlan.setCommand(cmdSetPlanXY);
		itemXYPlan.addActionListener(this);

		menuView.add(itemXZPlan);
		itemXZPlan.removeListeners();
		itemXZPlan.setCommand(cmdSetPlanXZ);
		itemXZPlan.addActionListener(this);

		menuView.add(itemYZPlan);
		itemYZPlan.removeListeners();
		itemYZPlan.setCommand(cmdSetPlanYZ);
		itemYZPlan.addActionListener(this);

		menuView.add(itemPerspectSE);
		itemPerspectSE.removeListeners();
		itemPerspectSE.setCommand(cmdPerspectiveSE);
		itemPerspectSE.addActionListener(this);

		menuView.add(itemPerspectSW);
		itemPerspectSW.removeListeners();
		itemPerspectSW.setCommand(cmdPerspectiveSW);
		itemPerspectSW.addActionListener(this);

		menuView.addSeparator();

		menuView.add(itemRotationX);
		itemRotationX.removeListeners();
		itemRotationX.setCommand(cmdRotationX);
		itemRotationX.addActionListener(this);

		menuView.add(itemRotationY);
		itemRotationY.removeListeners();
		itemRotationY.setCommand(cmdRotationY);
		itemRotationY.addActionListener(this);

		menuView.add(itemRotationZ);
		itemRotationZ.removeListeners();
		itemRotationZ.setCommand(cmdRotationZ);
		itemRotationZ.addActionListener(this);
		
		menuView.add(itemScale);
		itemScale.removeListeners();
		itemScale.setCommand(setScaleMouseCmd);
		itemScale.addActionListener(this);
		itemScale.setEnabled(false);
		
		menuView.add(itemSpin);
		itemSpin.removeListeners();
		itemSpin.setCommand(setSpinMouseCmd);
		itemSpin.addActionListener(this);
		itemSpin.setEnabled(false);

		menuView.add(itemRotation);
		itemRotation.removeListeners();
		itemRotation.setCommand(setRotationMouseCmd);
		itemRotation.addActionListener(this);

		return menuView;
	}

// ****************************************************************************

	/** 
	 * Makes the Edit menu with its components.
	 * @return menuEdit
	 */
	private JMenu getMenuEdit() {
		menuEdit.removeAll();
		menuEdit.setMnemonic(KeyEvent.VK_E);

		menuEdit.add(itemUndo);
		itemUndo.removeListeners();
		itemUndo.setEnabled(true);
		itemUndo.setCommand(((InsaneInterface) this.getOwner()).getUndoCmd());
		itemUndo.addActionListener(this);

		menuEdit.add(itemRedo);
		itemRedo.removeListeners();
		itemRedo.setEnabled(true);
		itemRedo.setCommand(((InsaneInterface) this.getOwner()).getRedoCmd());
		itemRedo.addActionListener(this);

		menuEdit.addSeparator();

		menuEdit.add(itemCut);
		itemCut.setEnabled(false);
		itemCut.addActionListener(this);

		menuEdit.add(itemCopy);
		itemCopy.setEnabled(false);
		itemRemoveElem.addActionListener(this);

		menuEdit.add(itemPaste);
		itemPaste.setEnabled(false);
		itemPaste.addActionListener(this);

		return menuEdit;
	}

// ****************************************************************************

	/** 
	 * Makes the Select menu.
	 * @return menuSelectxt
	 */
	private JMenu getMenuSelect() {
		menuSelect.removeAll();
		menuSelect.setMnemonic(KeyEvent.VK_S);

		menuSelect.add(itemSelect);
		itemSelect.removeListeners();
		itemSelect.setCommand(cmdSelectObj);
		itemSelect.addActionListener(this);

		menuSelect.add(itemSelectByLine);
		itemSelectByLine.removeListeners();
		itemSelectByLine.setCommand(cmdSelectByLine);
		itemSelectByLine.addActionListener(this);
		itemSelectByLine.setAccelerator(KeyStroke.getKeyStroke("F3"));

		menuSelect.add(itemSelectByWindow);
		itemSelectByWindow.removeListeners();
		itemSelectByWindow.setCommand(cmdSelectByWindow);
		itemSelectByWindow.addActionListener(this);
		itemSelectByWindow.setAccelerator(KeyStroke.getKeyStroke("F4"));

		menuSelect.addSeparator();

		menuSelect.add(itemSelAllVertex);
		itemSelAllVertex.removeListeners();
		itemSelAllVertex.setCommand(cmdSelectAllVertex);
		itemSelAllVertex.addActionListener(this);
		itemSelAllVertex.setAccelerator(KeyStroke.getKeyStroke("F5"));

		menuSelect.add(itemSelAllEdges);
		itemSelAllEdges.removeListeners();
		itemSelAllEdges.setCommand(cmdSelectAllEdges);
		itemSelAllEdges.addActionListener(this);
		itemSelAllEdges.setAccelerator(KeyStroke.getKeyStroke("F6"));

		menuSelect.add(itemSelAllFaces);
		itemSelAllFaces.removeListeners();
		itemSelAllFaces.setCommand(cmdSelectAllFaces);
		itemSelAllFaces.addActionListener(this);
		itemSelAllFaces.setAccelerator(KeyStroke.getKeyStroke("F7"));
		
		if (!this.getController().getMeshModel().hasAttributes()) {
			menuSelect.add(itemSelAllBoundaries);
			itemSelAllBoundaries.removeListeners();
			itemSelAllBoundaries.setCommand(cmdSelectAllBoundaries);
			itemSelAllBoundaries.addActionListener(this);
			itemSelAllBoundaries.setEnabled(false);
		}

		menuSelect.addSeparator();

		menuSelect.add(itemSelectAll);
		itemSelectAll.removeListeners();
		itemSelectAll.setCommand(cmdSelectAll);
		itemSelectAll.addActionListener(this);
		itemSelectAll.setAccelerator(KeyStroke.getKeyStroke("F8"));

		menuSelect.addSeparator();

		menuSelect.add(itemDeSelectAll);
		itemDeSelectAll.removeListeners();
		itemDeSelectAll.setCommand(cmdSelectClear);
		itemDeSelectAll.addActionListener(this);
		itemDeSelectAll.setAccelerator(KeyStroke.getKeyStroke("F9"));

		return menuSelect;
	}
	
// ****************************************************************************

	/** 
	 * Makes the Mesh menu with its components.
	 * @return menuMesh
	 */
	private JMenu getMenuMesh() {
		menuMesh.removeAll();
		menuMesh.setMnemonic(KeyEvent.VK_N);

		menuMesh.add(itemBreak);
		itemBreak.removeListeners();
		itemBreak.setCommand(cmdBreakRelative);
		itemBreak.addActionListener(this);

		menuMesh.add(itemL2ToL3OrL4);
		itemL2ToL3OrL4.removeListeners();
		itemL2ToL3OrL4.setCommand(cmdL2ToL3OrL4);
		itemL2ToL3OrL4.addActionListener(this);
		itemL2ToL3OrL4.setEnabled(false);

		menuMesh.add(itemDivideFramed);
		itemDivideFramed.removeListeners();
		itemDivideFramed.setCommand(cmdDivideOpenFace);
		itemDivideFramed.addActionListener(this);

		menuMesh.add(itemDivideBoundary);
		itemDivideBoundary.removeListeners();
		itemDivideBoundary.setCommand(cmdDivideFaceBoundary);
		itemDivideBoundary.addActionListener(this);
		itemDivideBoundary.setEnabled(false);

		menuMesh.addSeparator();
		
		menuMesh.add(itemMkMesh);
		itemMkMesh.removeListeners();
		itemMkMesh.setCommand(cmdMakeAllBoundaries);
		itemMkMesh.addActionListener(this);
		itemMkMesh.setEnabled(false);

		menuMesh.add(itemMkBoundary);
		itemMkBoundary.removeListeners();
		itemMkBoundary.setCommand(cmdMakeBoundary);
		itemMkBoundary.addActionListener(this);
		itemMkBoundary.setEnabled(false);
		
		menuMesh.add(itemMkRegion2);
		itemMkRegion2.removeListeners();
		itemMkRegion2.setCommand(cmdMappingLofting);
		itemMkRegion2.addActionListener(this);
		itemMkRegion2.setEnabled(false);

		menuMesh.add(itemMkRegion3);
		itemMkRegion3.removeListeners();
		itemMkRegion3.setCommand(cmdMappingTrilinear);
		itemMkRegion3.addActionListener(this);
		itemMkRegion3.setEnabled(false);

		menuMesh.add(itemMkRegion4);
		itemMkRegion4.removeListeners();
		itemMkRegion4.setCommand(cmdMappingBilinear);
		itemMkRegion4.addActionListener(this);
		itemMkRegion4.setEnabled(false);
		
		menuMesh.add(itemTriangulate);
		itemTriangulate.removeListeners();
		itemTriangulate.setCommand(cmdTriangulate);
		itemTriangulate.addActionListener(this);
		itemTriangulate.setEnabled(false);
		
		menuMesh.addSeparator();
		
		menuMesh.add(itemDelBoundary);
		itemDelBoundary.removeListeners();
		itemDelBoundary.setCommand(cmdDelBoundary);
		itemDelBoundary.addActionListener(this);
		itemDelBoundary.setEnabled(false);

		menuMesh.add(itemRemoveElem);
		itemRemoveElem.removeListeners();
		itemRemoveElem.setCommand(cmdDelete);
		itemRemoveElem.addActionListener(this);

		menuMesh.addSeparator();

		menuMesh.add(itemSetAttributes);
		itemSetAttributes.removeListeners();
		itemSetAttributes.setCommand(cmdSetAttributes);
		itemSetAttributes.addActionListener(this);
		itemSetAttributes.setEnabled(false);

		menuMesh.addSeparator();

		menuMesh.add(itemListElements);
		itemListElements.removeListeners();
		itemListElements.setCommand(cmdListElements);
		itemListElements.addActionListener(this);

		this.updateMapMenuItems();

		return menuMesh;
	}

	// ****************************************************************************

	/** 
	 * Returns the Model menu with its components.
	 * @return menuModel
	 */
	private JMenu getMenuModel() {
		menuModel.removeAll();
		menuModel.setMnemonic(KeyEvent.VK_M);
		
		menuModel.add(itemModelMatList);
		itemModelMatList.setCommand(cmdMaterialList);
		itemModelMatList.addActionListener(this);
		itemModelMatList.setEnabled(false);

		menuModel.add(itemModelSecList);
		itemModelSecList.setCommand(cmdCrossSectionList);
		itemModelSecList.addActionListener(this);
		itemModelSecList.setEnabled(false);

		menuModel.addSeparator();
		   
		menuModel.add(itemLoadings);
		itemListData.removeListeners();
		itemLoadings.setCommand(cmdLoadingList);
		itemLoadings.addActionListener(this);
		itemLoadings.setEnabled(false);
		
		menuModel.addSeparator();
		
		menuModel.add(itemListData);
		itemListData.removeListeners();
		itemListData.setCommand(cmdListElements);
		itemListData.addActionListener(this);
		
		menuModel.addSeparator();
		
		menuModel.add(itemCheckData);
		itemCheckData.removeListeners();
		itemCheckData.setCommand(cmdCheckData);
		itemCheckData.addActionListener(this);
		itemCheckData.setEnabled(false);
		
		menuModel.add(itemBuiltFEM);
		itemBuiltFEM.removeListeners();
		itemBuiltFEM.setCommand(cmdBuildFemModel);
		itemBuiltFEM.addActionListener(this);
		itemBuiltFEM.setEnabled(false);
		
		menuModel.add(itemExportFEM);
		itemExportFEM.removeListeners();
		itemExportFEM.setCommand(cmdExportFemModel);
		itemExportFEM.addActionListener(this);
		itemExportFEM.setEnabled(false);
		
		this.updateMenuAndToolBarModel();

		return menuModel;
	}
			
	
// ****************************************************************************

	/** 
	 * Makes the Node menu with its components.
	 * @return menuNode
	 */
	private JMenu getMenuNode() {
		menuNode.removeAll();
		menuNode.setMnemonic(KeyEvent.VK_N);

		menuNode.add(itemNodeAttributes);
		itemNodeAttributes.setCommand(cmdNodeAttributes);
		itemNodeAttributes.addActionListener(this);
		itemNodeAttributes.setEnabled(false);
		
		menuNode.add(itemNodalLoads);
		itemNodalLoads.setCommand(cmdNodeForces);
		itemNodalLoads.addActionListener(this);
		itemNodalLoads.setEnabled(false);

		return menuNode;
	}

// ****************************************************************************

	/**
	 * Makes the Element menu with its components.
	 * @return MenuElement
	 */
	private JMenu getMenuElement() {
		menuElement.removeAll();
		menuElement.setMnemonic(KeyEvent.VK_N);

		menuElement.add(itemElemAttr);
		itemElemAttr.setCommand(cmdElAttributes);
		itemElemAttr.addActionListener(this);
		itemElemAttr.setMnemonic(KeyEvent.VK_A);
		itemElemAttr.setEnabled(false);
		
		menuElement.add(itemElemPtLoads);
		itemElemPtLoads.setCommand(cmdElPointLoads);
		itemElemPtLoads.addActionListener(this);
		itemElemPtLoads.setEnabled(false);

		menuElement.add(itemElemLineLoads);
		itemElemLineLoads.setCommand(cmdFrameElLineLoads);
		itemElemLineLoads.addActionListener(this);
		itemElemLineLoads.setEnabled(false);
		
		menuElement.add(itemElemPlanePtLoads);
		itemElemPlanePtLoads.setCommand(cmdElPlanePointLoads);
		itemElemPlanePtLoads.addActionListener(this);
		itemElemPlanePtLoads.setEnabled(false);
		itemElemPlanePtLoads.setEnabled(false);
		
		menuElement.add(itemElemPlaneLineLoads);
		itemElemPlaneLineLoads.setCommand(cmdPlaneElLineLoads);
		itemElemPlaneLineLoads.addActionListener(this);

		menuElement.add(itemElemAreaLoads);
		itemElemAreaLoads.setCommand(cmdElAreaLoads);
		itemElemAreaLoads.addActionListener(this);
		itemElemAreaLoads.setEnabled(false);
		
		menuElement.add(itemElemTempChanges);
		itemElemTempChanges.setCommand(cmdTempChanges);
		itemElemTempChanges.addActionListener(this);
		itemElemTempChanges.setEnabled(false);

		menuElement.add(itemElemEndReleases);
		itemElemEndReleases.setCommand(cmdEndReleases);
		itemElemEndReleases.addActionListener(this);
		itemElemEndReleases.setEnabled(false);

		menuElement.add(itemElemPreStrains);
		itemElemPreStrains.setCommand(cmdPreStrains);
		itemElemPreStrains.addActionListener(this);
		itemElemPreStrains.setEnabled(false);

		menuElement.add(itemElemIniEqNForce);
		itemElemIniEqNForce.setCommand(cmdIniEqNodalForces);
		itemElemIniEqNForce.addActionListener(this);
		itemElemIniEqNForce.setEnabled(false);
		
		return menuElement;
	}

// ****************************************************************************
// ToolBars
// ****************************************************************************

	/** 
	 * Makes the ToolBar File with its components.
	 * @return fileToolBar
	 */
	private JToolBar getToolBarFile() {
		fileToolBar.removeAll();
		fileToolBar.setFloatable(true);

		fileToolBar.add(btnOpen);
		setDimensionButtons(btnOpen);
		btnOpen.removeListeners();
		btnOpen.setCommand(cmdOpenMesh);
		btnOpen.addActionListener(this);
		btnOpen.setEnabled(false);

		fileToolBar.add(btnSave);
		setDimensionButtons(btnSave);
		btnSave.removeListeners();
		btnSave.setCommand(cmdSaveFile);
		btnSave.addActionListener(this);
		btnSave.setEnabled(false);

		fileToolBar.add(btnSaveAs);
		setDimensionButtons(btnSaveAs);
		btnSaveAs.removeListeners();
		btnSaveAs.setCommand(cmdSaveFileAs);
		btnSaveAs.addActionListener(this);
		btnSaveAs.setEnabled(false);

		fileToolBar.addSeparator();

		fileToolBar.add(btnUndo);
		setDimensionButtons(btnUndo);
		btnUndo.removeListeners();
		btnUndo.setCommand(((InsaneInterface) this.getOwner()).getUndoCmd());
		btnUndo.addActionListener(this);

		fileToolBar.add(btnRedo);
		setDimensionButtons(btnRedo);
		btnRedo.removeListeners();
		btnRedo.setCommand(((InsaneInterface) this.getOwner()).getRedoCmd());
		btnRedo.addActionListener(this);

		fileToolBar.addSeparator();

		fileToolBar.add(btnMdlViews);
		setDimensionButtons(btnMdlViews);
		btnMdlViews.removeListeners();
		btnMdlViews.setCommand(cmdModelsAndViews);
		btnMdlViews.addActionListener(this);
		btnMdlViews.setEnabled(false);

		fileToolBar.add(btnAddView);
		setDimensionButtons(btnAddView);
		btnAddView.removeListeners();
		btnAddView.setCommand(cmdAddView);
		btnAddView.addActionListener(this);
		btnAddView.setEnabled(false);

		return fileToolBar;
	}
	
// ****************************************************************************

	/** 
	 * Makes the ToolBar Model with its components.
	 * @return modelToolBar
	 */
	private JToolBar getToolBarModel() {
		modelToolBar.removeAll();
		modelToolBar.setFloatable(true);
		
		modelToolBar.add(btnCheckData);
		setDimensionButtons(btnCheckData);
		btnCheckData.removeListeners();
		btnCheckData.setCommand(cmdCheckData);
		btnCheckData.addActionListener(this);
		btnCheckData.setEnabled(false);
		
		modelToolBar.add(btnBuildFem);
		setDimensionButtons(btnBuildFem);
		btnBuildFem.removeListeners();
		btnBuildFem.setCommand(cmdBuildFemModel);
		btnBuildFem.addActionListener(this);
		btnBuildFem.setEnabled(false);
		
		modelToolBar.add(btnExportXMLFem);
		setDimensionButtons(btnExportXMLFem);
		btnExportXMLFem.removeListeners();
		btnExportXMLFem.setCommand(cmdExportFemModel);
		btnExportXMLFem.addActionListener(this);
		btnExportXMLFem.setEnabled(false);
		
		this.updateMenuAndToolBarModel();
		
		return modelToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Mesh with its components.
	 * @return meshToolBar
	 */
	private JToolBar getToolBarMesh() {
		meshToolBar.removeAll();
		meshToolBar.setFloatable(true);

		meshToolBar.add(btnBreak);
		setDimensionButtons(btnBreak);
		btnBreak.removeListeners();
		btnBreak.setCommand(cmdBreakRelative);
		btnBreak.addActionListener(this);

		meshToolBar.add(btnL3L4);
		setDimensionButtons(btnL3L4);
		btnL3L4.removeListeners();
		btnL3L4.setCommand(cmdL2ToL3OrL4);
		btnL3L4.addActionListener(this);
		btnL3L4.setEnabled(false);

		meshToolBar.add(btnDivideFramed);
		setDimensionButtons(btnDivideFramed);
		btnDivideFramed.removeListeners();
		btnDivideFramed.setCommand(cmdDivideOpenFace);
		btnDivideFramed.addActionListener(this);

		meshToolBar.add(btnDivideBoundary);
		setDimensionButtons(btnDivideBoundary);
		btnDivideBoundary.removeListeners();
		btnDivideBoundary.setCommand(cmdDivideFaceBoundary);
		btnDivideBoundary.addActionListener(this);
		btnDivideBoundary.setEnabled(false);
		
		meshToolBar.add(btnMkMesh);
		setDimensionButtons(btnMkMesh);
		btnMkMesh.removeListeners();
		btnMkMesh.setCommand(cmdMakeAllBoundaries);
		btnMkMesh.addActionListener(this);
		btnMkMesh.setEnabled(false);

		meshToolBar.addSeparator();

		meshToolBar.add(btnMkBoundary);
		setDimensionButtons(btnMkBoundary);
		btnMkBoundary.removeListeners();
		btnMkBoundary.setCommand(cmdMakeBoundary);
		btnMkBoundary.addActionListener(this);
		btnMkBoundary.setEnabled(false);
		
		meshToolBar.add(btnMkRegion2);
		setDimensionButtons(btnMkRegion2);
		btnMkRegion2.removeListeners();
		btnMkRegion2.setCommand(cmdMappingLofting);
		btnMkRegion2.addActionListener(this);
		btnMkRegion2.setEnabled(false);

		meshToolBar.add(btnMkRegion3);
		setDimensionButtons(btnMkRegion3);
		btnMkRegion3.removeListeners();
		btnMkRegion3.setCommand(cmdMappingTrilinear);
		btnMkRegion3.addActionListener(this);
		btnMkRegion3.setEnabled(false);

		meshToolBar.add(btnMkRegion4);
		setDimensionButtons(btnMkRegion4);
		btnMkRegion4.removeListeners();
		btnMkRegion4.setCommand(cmdMappingBilinear);
		btnMkRegion4.addActionListener(this);
		btnMkRegion4.setEnabled(false);
				
		meshToolBar.add(btnTriangulate);
		setDimensionButtons(btnTriangulate);
		btnTriangulate.removeListeners();
		btnTriangulate.setCommand(cmdTriangulate);
		btnTriangulate.addActionListener(this);
		btnTriangulate.setEnabled(false);
		
		meshToolBar.addSeparator();
		
		meshToolBar.add(btnSetAttributes);
		setDimensionButtons(btnSetAttributes);
		btnSetAttributes.removeListeners();
		btnSetAttributes.setCommand(cmdSetAttributes);
		btnSetAttributes.addActionListener(this);
		btnSetAttributes.setEnabled(false);

		this.updateMapButtons();

		return meshToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Node with its components.
	 * @return nodeToolBar
	 */
	private JToolBar getToolBarNode() {
		nodeToolBar.removeAll();
		nodeToolBar.setFloatable(true);

		nodeToolBar.add(btnNodeAttributes);
		setDimensionButtons(btnNodeAttributes);
		btnNodeAttributes.removeListeners();
		btnNodeAttributes.setCommand(cmdNodeAttributes);
		btnNodeAttributes.addActionListener(this);
		btnNodeAttributes.setEnabled(false);

		return nodeToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Element with its components.
	 * @return elmToolBar
	 */
	private JToolBar getToolBarElement() {
		elmToolBar.removeAll();
		elmToolBar.setFloatable(true);

		elmToolBar.add(btnElmAttributes);
		setDimensionButtons(btnElmAttributes);
		btnElmAttributes.removeListeners();
		btnElmAttributes.setCommand(cmdElAttributes);
		btnElmAttributes.addActionListener(this);
		btnElmAttributes.setEnabled(false);
		
		elmToolBar.add(btnTempChanges);
		setDimensionButtons(btnTempChanges);
		btnTempChanges.removeListeners();
		btnTempChanges.setCommand(cmdTempChanges);
		btnTempChanges.addActionListener(this);
		btnTempChanges.setEnabled(false);

		elmToolBar.add(btnEndReleases);
		setDimensionButtons(btnEndReleases);
		btnEndReleases.removeListeners();
		btnEndReleases.setCommand(cmdEndReleases);
		btnEndReleases.addActionListener(this);
		btnEndReleases.setEnabled(false);

		elmToolBar.add(btnPreStrains);
		setDimensionButtons(btnPreStrains);
		btnPreStrains.removeListeners();
		btnPreStrains.setCommand(cmdPreStrains);
		btnPreStrains.addActionListener(this);
		btnPreStrains.setEnabled(false);

		elmToolBar.add(btnIniEqNForce);
		setDimensionButtons(btnIniEqNForce);
		btnIniEqNForce.removeListeners();
		btnIniEqNForce.setCommand(cmdIniEqNodalForces); 
		btnIniEqNForce.addActionListener(this);
		btnIniEqNForce.setEnabled(false);
		
		return elmToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Section/Material with its components.
	 * @return secmatToolBar
	 */
	private JToolBar getToolBarSecMat() {
		secmatToolBar.removeAll();
		secmatToolBar.setFloatable(true);

		secmatToolBar.add(btnMaterialList);
		setDimensionButtons(btnMaterialList);
		btnMaterialList.removeListeners();
		btnMaterialList.setCommand(cmdMaterialList);
		btnMaterialList.addActionListener(this);
		btnMaterialList.setEnabled(false);

		secmatToolBar.add(btnSectionList);
		setDimensionButtons(btnSectionList);
		btnSectionList.removeListeners();
		btnSectionList.setCommand(cmdCrossSectionList);
		btnSectionList.addActionListener(this);
		btnSectionList.setEnabled(false);

		return secmatToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Loads with its components.
	 * @return loadsToolBar
	 */
	private JToolBar getToolBarLoads() {
		loadsToolBar.removeAll();
		loadsToolBar.setFloatable(true);

		loadsToolBar.add(btnLoadings);
		setDimensionButtons(btnLoadings);
		btnLoadings.removeListeners();
		btnLoadings.setCommand(cmdLoadingList);
		btnLoadings.addActionListener(this);
		btnLoadings.setEnabled(false);

		loadsToolBar.add(btnNodalLoads);
		setDimensionButtons(btnNodalLoads);
		btnNodalLoads.removeListeners();
		btnNodalLoads.setCommand(cmdNodeForces);
		btnNodalLoads.addActionListener(this);
		btnNodalLoads.setEnabled(false);
		
		loadsToolBar.add(btnElemPtLoads);
		setDimensionButtons(btnElemPtLoads);
		btnElemPtLoads.removeListeners();
		btnElemPtLoads.setCommand(cmdElPointLoads);
		btnElemPtLoads.addActionListener(this);
		btnElemPtLoads.setEnabled(false);
		
		loadsToolBar.add(btnElemLineLoads);
		setDimensionButtons(btnElemLineLoads);
		btnElemLineLoads.removeListeners();
		btnElemLineLoads.setCommand(cmdFrameElLineLoads);
		btnElemLineLoads.addActionListener(this);
		btnElemLineLoads.setEnabled(false);
		
		loadsToolBar.add(btnElemPlanePtLoads);
		setDimensionButtons(btnElemPlanePtLoads);
		btnElemPlanePtLoads.removeListeners();
		btnElemPlanePtLoads.setCommand(cmdElPlanePointLoads);
		btnElemPlanePtLoads.addActionListener(this);
		btnElemPlanePtLoads.setEnabled(false);
		btnElemPlanePtLoads.setEnabled(false);
		
		loadsToolBar.add(btnElemPlaneLineLoads);
		setDimensionButtons(btnElemPlaneLineLoads);
		btnElemPlaneLineLoads.removeListeners();
		btnElemPlaneLineLoads.setCommand(cmdPlaneElLineLoads);
		btnElemPlaneLineLoads.addActionListener(this);
		
		loadsToolBar.add(btnElemAreaLoads);
		setDimensionButtons(btnElemAreaLoads);
		btnElemAreaLoads.removeListeners();
		btnElemAreaLoads.setCommand(cmdElAreaLoads);
		btnElemAreaLoads.addActionListener(this);
		btnElemAreaLoads.setEnabled(false);
		
		return loadsToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Settings with its components.
	 * @return settingsToolBar
	 */
	private JToolBar getToolBarSettings() {
		settingsToolBar.removeAll();
		settingsToolBar.setFloatable(true);

		settingsToolBar.add(btnAxis);
		setDimensionButtons(btnAxis);
		btnAxis.removeListeners();
		btnAxis.setCommand(cmdAxisSettings);
		btnAxis.addActionListener(this);
		btnAxis.setEnabled(false);

		settingsToolBar.add(btnVEF);
		setDimensionButtons(btnVEF);
		btnVEF.removeListeners();
		btnVEF.setCommand(cmdSettings);
		btnVEF.addActionListener(this);

		settingsToolBar.add(btnColors);
		setDimensionButtons(btnColors);
		btnColors.removeListeners();
		btnColors.setCommand(cmdColorsSettings);
		btnColors.addActionListener(this);

		return settingsToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Zoom with its components.
	 * @return zoomToolBar
	 */
	private JToolBar getToolBarZoom() {
		zoomToolBar.removeAll();
		zoomToolBar.setFloatable(true);

		zoomToolBar.add(btnRedraw);
		setDimensionButtons(btnRedraw);
		btnRedraw.removeListeners();
		btnRedraw.setCommand(cmdRedraw);
		btnRedraw.addActionListener(this);

		zoomToolBar.add(btnZoom);
		setDimensionButtons(btnZoom);
		btnZoom.removeListeners();
		btnZoom.setCommand(cmdZoom);
		btnZoom.addActionListener(this);

		zoomToolBar.add(btnZoomIn);
		setDimensionButtons(btnZoomIn);
		btnZoomIn.removeListeners();
		btnZoomIn.setCommand(cmdZoomIn);
		btnZoomIn.addActionListener(this);

		zoomToolBar.add(btnZoomOut);
		setDimensionButtons(btnZoomOut);
		btnZoomOut.removeListeners();
		btnZoomOut.setCommand(cmdZoomOut);
		btnZoomOut.addActionListener(this);

		zoomToolBar.add(btnZoomAll);
		setDimensionButtons(btnZoomAll);
		btnZoomAll.removeListeners();
		btnZoomAll.setCommand(cmdZoomAll);
		btnZoomAll.addActionListener(this);

		zoomToolBar.add(btnZoomExtents);
		setDimensionButtons(btnZoomExtents);
		btnZoomExtents.removeListeners();
		btnZoomExtents.setCommand(cmdZoomFit);
		btnZoomExtents.addActionListener(this);

		zoomToolBar.add(btnZoomPrevious);
		setDimensionButtons(btnZoomPrevious);
		btnZoomPrevious.removeListeners();
		btnZoomPrevious.setCommand(cmdLastZoom);
		btnZoomPrevious.addActionListener(this);

		return zoomToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Mouse with its components.
	 * @return mouseToolBar
	 */
	private JToolBar getToolBarMouse() {
		mouseToolBar.removeAll();
		mouseToolBar.setFloatable(true);

		mouseToolBar.add(btnPan);
		setDimensionButtons(btnPan);
		btnPan.removeListeners();
		btnPan.setCommand(cmdPan);
		btnPan.addActionListener(this);
		btnPan.setEnabled(false);

		mouseToolBar.add(btnScale);
		setDimensionButtons(btnScale);
		btnScale.removeListeners();
		btnScale.setCommand(setScaleMouseCmd);
		btnScale.addActionListener(this);
		btnScale.setEnabled(false);

		mouseToolBar.add(btnSpin);
		setDimensionButtons(btnSpin);
		btnSpin.removeListeners();
		btnSpin.setCommand(setSpinMouseCmd);
		btnSpin.addActionListener(this);
		btnSpin.setEnabled(false);

		mouseToolBar.add(btnRotation);
		setDimensionButtons(btnRotation);
		btnRotation.removeListeners();
		btnRotation.setCommand(setRotationMouseCmd);
		btnRotation.addActionListener(this);

		return mouseToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar View with its components.
	 * @return viewToolBar
	 */
	private JToolBar getToolBarView() {
		viewToolBar.removeAll();
		viewToolBar.setFloatable(true);
		viewToolBar.setRollover(true);

		viewToolBar.add(btnXY);
		setDimensionButtons(btnXY);
		btnXY.removeListeners();
		btnXY.setCommand(cmdSetPlanXY);
		btnXY.addActionListener(this);

		viewToolBar.add(btnYZ);
		setDimensionButtons(btnYZ);
		btnYZ.removeListeners();
		btnYZ.setCommand(cmdSetPlanYZ);
		btnYZ.addActionListener(this);

		viewToolBar.add(btnXZ);
		setDimensionButtons(btnXZ);
		btnXZ.removeListeners();
		btnXZ.setCommand(cmdSetPlanXZ);
		btnXZ.addActionListener(this);

		viewToolBar.add(btnIsoSE);
		setDimensionButtons(btnIsoSE);
		btnIsoSE.removeListeners();
		btnIsoSE.setCommand(cmdPerspectiveSE);
		btnIsoSE.addActionListener(this);

		viewToolBar.add(btnIsoSW);
		setDimensionButtons(btnIsoSW);
		btnIsoSW.removeListeners();
		btnIsoSW.setCommand(cmdPerspectiveSW);
		btnIsoSW.addActionListener(this);

		NumberFormat numberFormat = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(0);
		Dimension dim = new Dimension(30, 30);
		dcfAngIncr.setFormat(numberFormat);
		dcfAngIncr.setColumns(4);
		dcfAngIncr.setValue(10);
		dcfAngIncr.setSize(dim);
		dcfAngIncr.setPreferredSize(dim);
		dcfAngIncr.setMinimumSize(dim);
		dcfAngIncr.setMaximumSize(dim);
		dcfAngIncr.setAlignmentX(0.0F);
		dcfAngIncr.setAlignmentY(0.0F);
		dcfAngIncr.setHorizontalAlignment(JTextField.CENTER);
		viewToolBar.add(dcfAngIncr);
		dcfAngIncr.removeListeners();
		dcfAngIncr.addActionListener(this);

		viewToolBar.add(btnRotationX);
		setDimensionButtons(btnRotationX);
		btnRotationX.removeListeners();
		btnRotationX.setCommand(cmdRotationX);
		btnRotationX.addActionListener(this);

		viewToolBar.add(btnRotationY);
		setDimensionButtons(btnRotationY);
		btnRotationY.removeListeners();
		btnRotationY.setCommand(cmdRotationY);
		btnRotationY.addActionListener(this);

		viewToolBar.add(btnRotationZ);
		setDimensionButtons(btnRotationZ);
		btnRotationZ.removeListeners();
		btnRotationZ.setCommand(cmdRotationZ);
		btnRotationZ.addActionListener(this);

		return viewToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Inquiry with its components.
	 * @return inquiryToolBar
	 */
	private JToolBar getToolBarInquiry() {
		inquiryToolBar.removeAll();

		inquiryToolBar.add(btnDistance);
		setDimensionButtons(btnDistance);
		btnDistance.removeListeners();
		btnDistance.setCommand(cmdDistance);
		btnDistance.addActionListener(this);

		inquiryToolBar.add(btnListObject);
		setDimensionButtons(btnListObject);
		btnListObject.removeListeners();
		btnListObject.setCommand(cmdInquiry);
		btnListObject.addActionListener(this);

		return inquiryToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Modify with its components.
	 * @return modifyToolBar
	 */
	private JToolBar getToolBarModify() {
		modifyToolBar.removeAll();
		modifyToolBar.setFloatable(true);

		modifyToolBar.add(btnRemoveElem);
		setDimensionButtons(btnRemoveElem);
		btnRemoveElem.removeListeners();
		btnRemoveElem.setCommand(cmdDelete);
		btnRemoveElem.addActionListener(this);
		
		modifyToolBar.add(btnDelBoundary);
		setDimensionButtons(btnDelBoundary);
		btnDelBoundary.removeListeners();
		btnDelBoundary.setCommand(cmdDelBoundary);
		btnDelBoundary.addActionListener(this);
		btnDelBoundary.setEnabled(false);

		return modifyToolBar;
	}

// ****************************************************************************

	/** 
	 * Makes the ToolBar Select with its components.
	 * @return selectToolBar
	 */
	private JToolBar getToolBarSelect() {
		selectToolBar.removeAll();
		selectToolBar.setFloatable(true);

		selectToolBar.add(btnSelect);
		setDimensionButtons(btnSelect);
		btnSelect.removeListeners();
		btnSelect.setCommand(cmdSelectObj);
		btnSelect.addActionListener(this);

		selectToolBar.add(btnSelectVertex);
		setDimensionButtons(btnSelectVertex);
		btnSelectVertex.removeListeners();
		btnSelectVertex.setCommand(cmdSelectOnlyVertex);
		btnSelectVertex.addActionListener(this);

		selectToolBar.add(btnSelectEdge);
		setDimensionButtons(btnSelectEdge);
		btnSelectEdge.removeListeners();
		btnSelectEdge.setCommand(cmdSelectOnlyEdges);
		btnSelectEdge.addActionListener(this);

		selectToolBar.add(btnSelectFace);
		setDimensionButtons(btnSelectFace);
		btnSelectFace.removeListeners();
		btnSelectFace.setCommand(cmdSelectOnlyFaces);
		btnSelectFace.addActionListener(this);

		if (!this.getController().getMeshModel().hasAttributes()) {
			selectToolBar.add(btnSelectBoundary);
			setDimensionButtons(btnSelectBoundary);
			btnSelectBoundary.removeListeners();
			btnSelectBoundary.setCommand(cmdSelectOnlyBoundary);
			btnSelectBoundary.addActionListener(this);
			btnSelectBoundary.setEnabled(false);
		}

		selectToolBar.add(btnSelectClear);
		setDimensionButtons(btnSelectClear);
		btnSelectClear.removeListeners();
		btnSelectClear.setCommand(cmdSelectClear);
		btnSelectClear.addActionListener(this);

		return selectToolBar;
	}
	
// ****************************************************************************

	/** 
	 * Makes the Show/Hide ToolBar with its components.
	 * @return loadsToolBar
	 */
	private JToolBar getToolBarOnOff() {
		onOffToolBar.removeAll();
		onOffToolBar.setFloatable(true);

		if (this.getController().getMeshModel().hasAttributes()) {
			onOffToolBar.add(showNodalLoadsButton);
			setDimensionButtons(showNodalLoadsButton);
			showNodalLoadsButton.removeListeners();
			showNodalLoadsButton.setCommand(showNodalLoadsCmd);
			showNodalLoadsButton.addActionListener(this);
			showNodalLoadsButton.setEnabled(false);
			
			onOffToolBar.add(showElementLoadsButton);
			setDimensionButtons(showElementLoadsButton);
			showElementLoadsButton.removeListeners();
			showElementLoadsButton.setCommand(showElementLoadsCmd);
			showElementLoadsButton.addActionListener(this);
			showElementLoadsButton.setEnabled(false);
			
			onOffToolBar.add(showElementsSectionButton);
			setDimensionButtons(showElementsSectionButton);
			showElementsSectionButton.removeListeners();
			showElementsSectionButton.setCommand(cmdShowElementsSection);
			showElementsSectionButton.addActionListener(this);
			showElementsSectionButton.setEnabled(false);
		}
		
		onOffToolBar.add(showNodesLabelButton);
		setDimensionButtons(showNodesLabelButton);
		showNodesLabelButton.removeListeners();
		showNodesLabelButton.setCommand(cmdShowNodesLabels);
		showNodesLabelButton.addActionListener(this);
		
		onOffToolBar.add(showNodesCoordsButton);
		setDimensionButtons(showNodesCoordsButton);
		showNodesCoordsButton.removeListeners();
		showNodesCoordsButton.setCommand(cmdShowNodesCoords);
		showNodesCoordsButton.addActionListener(this);
		
		onOffToolBar.add(showElementsLabelsButton);
		setDimensionButtons(showElementsLabelsButton);
		showElementsLabelsButton.removeListeners();
		showElementsLabelsButton.setCommand(cmdShowElementsLabels);
		showElementsLabelsButton.addActionListener(this);
		
		this.updateShowButtons();
		
		return onOffToolBar;
	}
	
// ****************************************************************************

	/** 
	 * Makes the Show/Hide Element ToolBar with its components.
	 * @return showElemToolBar
	 */
	private JToolBar getToolBarShowHideObjects() {
		showToolBar.removeAll();
		showToolBar.setFloatable(true);
		
		showToolBar.add(btnShowSelected);
		setDimensionButtons(btnShowSelected);
		btnShowSelected.removeListeners();
		btnShowSelected.setCommand(cmdShowSelected);
		btnShowSelected.addActionListener(this);
		
		showToolBar.add(btnShowAll);
		setDimensionButtons(btnShowAll);
		btnShowAll.removeListeners();
		btnShowAll.setCommand(cmdShowAll);
		btnShowAll.addActionListener(this);
		
		showToolBar.add(btnHideSelected);
		setDimensionButtons(btnHideSelected);
		btnHideSelected.removeListeners();
		btnHideSelected.setCommand(cmdHideSelected);
		btnHideSelected.addActionListener(this);
		
		return showToolBar;
	}	
	
// ****************************************************************************

	/** 
	 * Return the angle increment to rotations.
	 * @return dcfAngIncr
	 */
	public double getAngIncr() {
		return Double.valueOf(dcfAngIncr.getText());
	}

// ****************************************************************************

	/** 
	 * Sets the dimension for the buttons.
	 * @param btn The CmdButton
	 */
	private void setDimensionButtons(CmdButton btn) {
		Dimension dim = new Dimension(30, 30);
		btn.setSize(dim);
		btn.setPreferredSize(dim);
		btn.setMinimumSize(dim);
		btn.setMaximumSize(dim);
	}

// ****************************************************************************
	
	/**
	 * Enables the load buttons.
	 * @param op The boolean option
	 */
	public void enableLoadButtons(Boolean op) {
		btnElemPtLoads.setEnabled(op);
		btnElemPlanePtLoads.setEnabled(op);
		btnElemLineLoads.setEnabled(op);
		btnElemPlaneLineLoads.setEnabled(op);
		btnElemAreaLoads.setEnabled(op);
		
		itemElemPtLoads.setEnabled(op);
		itemElemPlanePtLoads.setEnabled(op);
		itemElemLineLoads.setEnabled(op);
		itemElemPlaneLineLoads.setEnabled(op);
		itemElemAreaLoads.setEnabled(op);
	}

	
	

	/**
	 * @return the btnSelect
	 */
	public static CmdButton getBtnSelect() {
		return btnSelect;
	}

	/**
	 * @return the btnSelectEdge
	 */
	public static CmdButton getBtnSelectEdge() {
		return btnSelectEdge;
	}

	/**
	 * @return the btnSelectFace
	 */
	public static CmdButton getBtnSelectFace() {
		return btnSelectFace;
	}

	/**
	 * @return the btnSelectVertex
	 */
	public static CmdButton getBtnSelectVertex() {
		return btnSelectVertex;
	}

	/**
	 * @return the btnSelectBoundary
	 */
	public static CmdButton getBtnSelectBoundary() {
		return btnSelectBoundary;
	}
	
	/**
	 * @return the btnBuildFem
	 */
	public static CmdButton getBtnBuildFem() {
		return btnBuildFem;
	}	

	/**
	 * The method return the getShowNodesButton.
	 * @return the showNodesButton
	 */
	public static CmdButton getShowNodalLoadsButton() {
		return showNodalLoadsButton;
	}	
	
	/**
	 * The method return the getShowLoadsButton.
	 * @return the showElementLoadsButton
	 */
	public static CmdButton getShowElementLoadsButton() {
		return showElementLoadsButton;
	}

	/**
	 * @return the showNodesLabelButton
	 */
	public static CmdButton getShowNodesLabelButton() {
		return showNodesLabelButton;
	}

	/**
	 * @return the showNodesCoordsButton
	 */
	public static CmdButton getShowNodesCoordsButton() {
		return showNodesCoordsButton;
	}

	/**
	 * @return the showElementsLabelsButton
	 */
	public static CmdButton getShowElementsLabelsButton() {
		return showElementsLabelsButton;
	}
	
	/**
	 * @return the showElementsSectionButton
	 */
	public static CmdButton getShowElementsSectionButton() {
		return showElementsSectionButton;
	}

	/**
	 * @return the btnBuildFem
	 */
	public static CmdMenu getItemBuildFem() {
		return itemBuiltFEM;
	}

	/**
	 * @return the itemSelAllVertex
	 */
	public static CmdMenu getItemSelAllVertex() {
		return itemSelAllVertex;
	}

	/**
	 * @return the itemSelAllEdges
	 */
	public static CmdMenu getItemSelAllEdges() {
		return itemSelAllEdges;
	}

	/**
	 * @return the itemSelAllFaces
	 */
	public static CmdMenu getItemSelAllFaces() {
		return itemSelAllFaces;
	}
	
// ****************************************************************************
	
	/**
	 * Updates the state of the show buttons.
	 */
	private void updateShowButtons() {
		
		Color c = new Color(238, 238, 238);
		if (this.getView().getViewState().getNodalLoadVisualizable().isOn()) {
			InternalInterfaceMeshJOGL.getShowNodalLoadsButton().setBackground(Color.cyan);
		} else {
			InternalInterfaceMeshJOGL.getShowNodalLoadsButton().setBackground(c);
		}
		
		if (this.getView().getViewState().getElementLoadVisualizable().isOn()) {
			InternalInterfaceMeshJOGL.getShowElementLoadsButton().setBackground(Color.cyan);
		} else {
			InternalInterfaceMeshJOGL.getShowElementLoadsButton().setBackground(c);
		}
		
		if (this.getView().getViewState().getVertexVisualizable().isLabelOn()) {
			InternalInterfaceMeshJOGL.getShowNodesLabelButton().setBackground(Color.cyan);
		} else {
			InternalInterfaceMeshJOGL.getShowNodesLabelButton().setBackground(c);
		}
		
		if (this.getView().getViewState().getVertexVisualizable().isCoordsOn()) {
			InternalInterfaceMeshJOGL.getShowNodesCoordsButton().setBackground(Color.cyan);
		} else {
			InternalInterfaceMeshJOGL.getShowNodesCoordsButton().setBackground(c);
		}
		
		if (this.getView().getViewState().getFaceVisualizable().isLabelOn()) {
			InternalInterfaceMeshJOGL.getShowElementsLabelsButton().setBackground(Color.cyan);
		} else {
			InternalInterfaceMeshJOGL.getShowElementsLabelsButton().setBackground(c);
		}
		
		if (this.getView().getViewState().getFaceVisualizable().isSectionIdOn()) {
			InternalInterfaceMeshJOGL.getShowElementsSectionButton().setBackground(Color.cyan);
		} else {
			InternalInterfaceMeshJOGL.getShowElementsSectionButton().setBackground(c);
		}
	}

// ****************************************************************************

	/**
	 * This method updates the items and buttons for mapping.
	 */
	public void updateMapMenuAndBar() {
		this.updateMapMenuItems();
		this.updateMapButtons();
	}

// ****************************************************************************

	/**
	 * This method updates the buttons for mapping.
	 */
	private void updateMapButtons() {

		int nb = this.getModel().getBoundaryList().size();

		if (nb == 2) {
			btnMkRegion2.setEnabled(true);
			btnMkRegion3.setEnabled(false);
			btnMkRegion4.setEnabled(false);
			btnMkBoundary.setEnabled(true);
		} else if (nb == 3) {
			btnMkRegion2.setEnabled(false);
			btnMkRegion3.setEnabled(true);
			btnMkRegion4.setEnabled(false);
			btnMkBoundary.setEnabled(true);
		} else if (nb == 4) {
			btnMkRegion2.setEnabled(false);
			btnMkRegion3.setEnabled(false);
			btnMkRegion4.setEnabled(true);
			btnMkBoundary.setEnabled(false);
		} else {
			btnMkRegion2.setEnabled(false);
			btnMkRegion3.setEnabled(false);
			btnMkRegion4.setEnabled(false);
			if (this.getModel().getCombinedElemType().equalsIgnoreCase("FRAMED")) {
				btnMkBoundary.setEnabled(false);
				btnDelBoundary.setEnabled(false);
			} else {
				btnMkBoundary.setEnabled(true);
				btnDelBoundary.setEnabled(true);
			}
		}
	}

// ****************************************************************************

	/**
	 * This method updates the menu items for mapping.
	 */
	private void updateMapMenuItems() {

		int nb = this.getModel().getBoundaryList().size();

		if (nb == 2) {
			itemMkRegion2.setEnabled(true);
			itemMkRegion3.setEnabled(false);
			itemMkRegion4.setEnabled(false);
			itemMkBoundary.setEnabled(true);
		} else if (nb == 3) {
			itemMkRegion2.setEnabled(false);
			itemMkRegion3.setEnabled(true);
			itemMkRegion4.setEnabled(false);
			itemMkBoundary.setEnabled(true);
		} else if (nb == 4) {
			itemMkRegion2.setEnabled(false);
			itemMkRegion3.setEnabled(false);
			itemMkRegion4.setEnabled(true);
			itemMkBoundary.setEnabled(false);
		} else {
			itemMkRegion2.setEnabled(false);
			itemMkRegion3.setEnabled(false);
			itemMkRegion4.setEnabled(false);

			if (this.getModel().getCombinedElemType().equalsIgnoreCase("FRAMED")) {
				itemMkBoundary.setEnabled(false);
				itemDelBoundary.setEnabled(false);
			} else {
				itemMkBoundary.setEnabled(true);
				itemDelBoundary.setEnabled(true);
			}
		}
	}

// ****************************************************************************
	
	/**
	 * @return the femModel
	 */
	public FemModel getFemModel() {
		return femModel;
	}

	/**
	 * @param femModel the femModel to set
	 */
	public void setFemModel(FemModel femModel) {
		InternalInterfaceMeshJOGL.femModel = femModel;
	}
	
	
	/**
	 * Updates the menu model after the model's update.
	 */
	public void updateMenuAndToolBarModel() {
		if (this.getFemModel() == null) {
			itemBuiltFEM.setEnabled(true);
			btnBuildFem.setEnabled(true);
		} else {
			itemBuiltFEM.setEnabled(false);
			btnBuildFem.setEnabled(false);
		}
	}

// ****************************************************************************
} // end of this class
