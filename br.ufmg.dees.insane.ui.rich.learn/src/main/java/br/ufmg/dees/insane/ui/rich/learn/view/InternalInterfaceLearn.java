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

package br.ufmg.dees.insane.ui.rich.learn.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.CascadeViewCommand;
import br.ufmg.dees.insane.commons.command.CloseCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.command.FitCommand;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.RedrawCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSECommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSWCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXYCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXZCommand;
import br.ufmg.dees.insane.commons.command.SetPlanYZCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.SetScaleMouseCommand;
import br.ufmg.dees.insane.commons.command.SetSpinMouseCommand;
import br.ufmg.dees.insane.commons.command.SetWheelMoveMouseB2Command;
import br.ufmg.dees.insane.commons.command.TileViewCommand;
import br.ufmg.dees.insane.commons.command.ZoomAllCommand;
import br.ufmg.dees.insane.commons.command.ZoomCommand;
import br.ufmg.dees.insane.commons.command.ZoomInCommand;
import br.ufmg.dees.insane.commons.command.ZoomOutCommand;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.model.learn.LearnModel;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.command.HelpCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.LoadCombinationCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.OpenLearnCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.RemovePointsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.RemoveSelectionCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.ReportCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SaveFileAsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SaveFileCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SelectAllElementsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SelectAllInternalPointsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SelectAllNodesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SetAddPointsBarCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SetAddPointsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SetNaturalCoordsToolTipCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SetRotationXCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SetRotationYCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SetRotationZCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SetSelectByWindowCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SetSelectElementsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SetSelectPointsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.command.SettingsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.displacements_command.MatricialShapeCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.displacements_command.UCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementCompleteEquivalentNodalForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementCompleteNodalForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementCompleteStiffnessCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementEquilibriumCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementLocalCompleteEquivalentNodalForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementLocalCompleteNodalForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementLocalDisplacementsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementLocalEquibilibriumCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementLocalStiffnessCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementReducedEquivalentNodalForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementReducedNodalForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementReducedStiffnessCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.element_command.ElementTransformationMatrixCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.equations_command.AutomaticEquationsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.equations_command.NodeByNodeEquationsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.learn_command.ElementCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.learn_command.EquationsCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.learn_command.ModelCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.learn_command.SolutionCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.model_command.ModelCompleteForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.model_command.ModelCompleteNodalForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.model_command.ModelCompleteStiffnessCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.model_command.ModelEquilibriumCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.model_command.ModelEquilibriumFullCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.model_command.ModelEquilibriumRedCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.model_command.ModelReducedForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.model_command.ModelReducedNodalForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.model_command.ModelReducedStiffnessCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.strain_command.BMatrixCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.strain_command.StrainCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.stress_command.DMatrixCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.stress_command.StressCommand;

/**
 * This class makes an Intenalframe for a Desktop.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class InternalInterfaceLearn extends InsaneInternalInterface {

	private static final long serialVersionUID = 1L;

	private Solution solution;
	private FemAssembler femAssembler;
	private LearnModel learnModel;
	private LearnView view = new LearnView(this);
	private final InsaneProperties properties = new InsaneProperties();
	private final JPanel drawArea = new JPanel();
	private boolean isSolved = false;
	private boolean isSaved = false;
	private boolean isNaturalCoordsOn = false;

	private final ArrayList<JToolBar> tbsNorth = new ArrayList<JToolBar>();
	private final ArrayList<JToolBar> tbsWest = new ArrayList<JToolBar>();
	private final ArrayList<JToolBar> tbsEast = new ArrayList<JToolBar>();

	//	****************************************************************************
	//									Commands
	//	****************************************************************************	

	private final Command automaticEquationsCmd = new AutomaticEquationsCommand(this);
	private final Command nodeByNodeEquationsCmd = new NodeByNodeEquationsCommand(this);

	private final Command matricialShapeCmd = new MatricialShapeCommand(this);
	private final Command uCmd = new UCommand(this);

	private final Command bMatrixCmd = new BMatrixCommand(this);
	private final Command strainCmd = new StrainCommand(this);

	private final Command dMatrixCmd = new DMatrixCommand(this);
	private final Command stressCmd = new StressCommand(this);

	private final Command elementCompleteStiffnessCmd = new ElementCompleteStiffnessCommand(this);
	private final Command elementReducedStiffnessCmd = new ElementReducedStiffnessCommand(this);
	private final Command elementCompleteNodalForcesCmd = new ElementCompleteNodalForcesCommand(this);
	private final Command elementReducedNodalForcesCmd = new ElementReducedNodalForcesCommand(this);
	private final Command elementCompleteEquivalentNodalForcesCmd = new ElementCompleteEquivalentNodalForcesCommand(this);
	private final Command elementReducedEquivalentNodalForcesCmd = new ElementReducedEquivalentNodalForcesCommand(this);
	private final Command elementEquilibriumCmd = new ElementEquilibriumCommand(this);
	
	private final Command elementLocalCompleteEquivalentNodalForcesCmd = new ElementLocalCompleteEquivalentNodalForcesCommand(this);
	private final Command elementLocalCompleteNodalForcesCmd = new ElementLocalCompleteNodalForcesCommand(this);
	private final Command elementLocalDisplacementsCmd = new ElementLocalDisplacementsCommand(this);
	private final Command elementLocalStiffnessCmd = new ElementLocalStiffnessCommand(this);
	private final Command elementTransformationMatrixCmd = new ElementTransformationMatrixCommand(this);
	private final Command elementLocalEquilibriumCmd = new ElementLocalEquibilibriumCommand(this);
	
	private final Command modelEquilibriumCmd = new ModelEquilibriumCommand(this);
	private final Command modelEquilibriumFullCmd = new ModelEquilibriumFullCommand(this);
	private final Command modelEquilibriumRedCmd = new ModelEquilibriumRedCommand(this);
	private final Command modelCompleteStiffnessCmd = new ModelCompleteStiffnessCommand(this);
	private final Command modelReducedStiffnessCmd = new ModelReducedStiffnessCommand(this);
	private final Command modelCompleteForcesCmd = new ModelCompleteForcesCommand(this);
	private final Command modelReducedForcesCmd = new ModelReducedForcesCommand(this);
	private final Command modelCompleteNodalForcesCmd = new ModelCompleteNodalForcesCommand(this);
	private final Command modelReducedNodalForcesCmd = new ModelReducedNodalForcesCommand(this);

	private final Command equationsCmd = new EquationsCommand(this);
	private final Command elementCmd = new ElementCommand(this);
	private final Command modelCmd = new ModelCommand(this);
	private final Command solutionCmd = new SolutionCommand(this);
	private final Command reportCmd = new ReportCommand(this);
	private final Command helpCmd = new HelpCommand(this);

	private final Command setAddPointsCmd = new SetAddPointsCommand(this);
	private final Command setAddPointsBarCmd = new SetAddPointsBarCommand(this);
	private final Command removePointsCmd = new RemovePointsCommand(this);

	private final Command setSelectetPointsCmd = new SetSelectPointsCommand(this);
	private final Command setSelectetElementsCmd = new SetSelectElementsCommand(this);
	private final Command selectAllNodesCmd = new SelectAllNodesCommand(this);
	private final Command selectByWindowCmd = new SetSelectByWindowCommand(this);
	private final Command selectAllInternalPointsCmd = new SelectAllInternalPointsCommand(this);
	private final Command selectAllElementsCmd = new SelectAllElementsCommand(this);
	private final Command selectAllCmd = new br.ufmg.dees.insane.ui.rich.learn.view.command.SelectAllCommand(this);
	private final Command removeSelectionCmd = new RemoveSelectionCommand(this);

	private final Command redrawCmd = new RedrawCommand(this);
	private final Command zoomCmd = new ZoomCommand(this);
	private final Command zoomInCmd = new ZoomInCommand(this);
	private final Command zoomOutCmd = new ZoomOutCommand(this);
	private final Command zoomAllCmd = new ZoomAllCommand(this);
	private final Command fitCmd = new FitCommand(this);
	private final Command lastZoomCmd = new LastZoomCommand(this);

	private final Command cmdSetPlanXY = new SetPlanXYCommand(this);
	private final Command cmdSetPlanYZ = new SetPlanYZCommand(this);
	private final Command cmdSetPlanXZ = new SetPlanXZCommand(this);
	private final Command cmdPerspectiveSE = new SetPerspectiveSECommand(this);
	private final Command cmdPerspectiveSW = new SetPerspectiveSWCommand(this);
	private final Command cmdRotationX = new SetRotationXCommand(this);
	private final Command cmdRotationY = new SetRotationYCommand(this);
	private final Command cmdRotationZ = new SetRotationZCommand(this);

	private final Command setScaleMouseCmd = new SetScaleMouseCommand(this);
	private final Command setRotationMouseCmd = new SetRotationMouseCommand(this);
	private final Command setSpinMouseCmd = new SetSpinMouseCommand(this);
	private final Command setMoveMouseCmd = new SetMoveMouseCommand(this);

	private final Command settingsCmd = new SettingsCommand(this);
	private final Command loadCombinationCmd = new LoadCombinationCommand(this);

	private final Command openFileCmd = new OpenLearnCommand(this);
	private final Command saveFileCmd = new SaveFileCommand(this);
	private final Command saveFileAsCmd = new SaveFileAsCommand(this);
	private final Command closeCmd = new CloseCommand(this);

	private final Command tileCmd = new TileViewCommand(this);
	private final Command cascadeCmd = new CascadeViewCommand(this);
	
	private final Command naturalCoordsCmd = new SetNaturalCoordsToolTipCommand(this);

	//	****************************************************************************
	//									Menus
	//	****************************************************************************	

	private static JMenu menuView = new JMenu();
	private static CmdMenu itemWindow = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdMenu itemZoomIn = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdMenu itemZoomOut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdMenu itemExtents = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdMenu itemAll = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdMenu itemLastZoom = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdMenu itemRedraw = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	private static CmdMenu itemSettings = new CmdMenu();
	
	private static JMenu menuSelect = new JMenu();
	private static CmdMenu itemSelByWindow = new CmdMenu();
	private static CmdMenu itemSelAllNodes = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdMenu itemSelAllInternalPoints = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdMenu itemSelAllElements = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdMenu itemSelAll = new CmdMenu();
	private static CmdMenu itemRemoveAllSel = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));
	
	private static JMenu menuWindow = new JMenu();
	private static CmdMenu itemCascade = new CmdMenu();
	private static CmdMenu itemTile = new CmdMenu();

	private static JMenu menuInteractiveProc = new JMenu();

	private static JMenu menuEquations = new JMenu();
	private static CmdMenu itemAutoEquations = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Eq11.gif")));
	private static CmdMenu itemNBNEquations = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/EqNo.gif")));

	private static JMenu menuElements = new JMenu();
	private static CmdMenu itemMatricialShape = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/N.png")));
	private static CmdMenu itemGetU = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/u.png")));
	private static CmdMenu itemBMatrix = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/B.png")));
	private static CmdMenu itemGetStrain = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/strain.png")));
	private static CmdMenu itemCMatrix = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/D.png")));
	private static CmdMenu itemGetStress = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/stress.png")));
	private static CmdMenu itemCompleteStiffness = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/elmK.png")));
	private static CmdMenu itemReducedStiffness = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/elmRedK.png")));
	private static CmdMenu itemCompleteNodalForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalElem.png")));
	private static CmdMenu itemReducedNodalForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalRedElem.png")));
	private static CmdMenu itemCompleteEquivalentNodalForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalEq.png")));
	private static CmdMenu itemReducedEquivalentNodalForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalEqRed.png")));
	private static CmdMenu itemElementEquilibrium = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pfekd.gif")));
	
	private static CmdMenu itemTransformationMatrix = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/T.png")));
	private static CmdMenu itemLocalCompleteEquivalentNodalForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/feqLocal.gif")));
	private static CmdMenu itemLocalCompleteNodalForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pLocal.gif")));
	private static CmdMenu itemLocalDisplacements = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/dLocal.gif")));
	private static CmdMenu itemLocalStiffness = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/elmLocalK.png")));
	private static CmdMenu itemLocalEquilibrium = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pfekdElem.gif")));
	
	
	private static JMenu menuModel = new JMenu();
	private static CmdMenu itemModelStiffness = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/modelK.png")));
	private static CmdMenu itemModelReducedStiffness = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/modelRedK.png")));
	private static CmdMenu itemModelCompleteNodalForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalModelo.png")));
	private static CmdMenu itemModelReducedNodalForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalRedModelo.png")));
	private static CmdMenu itemModelCompleteEquivalentNodalForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalEqModelo.png")));
	private static CmdMenu itemModelReducedEquivalentNodalForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalEqModeloRed.png")));
	private static CmdMenu itemModelEquilibriumFull = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/kdpfe.gif")));
	private static CmdMenu itemModelEquilibriumRed = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/kdpfeReduzida.gif")));
	private static CmdMenu itemModelEquilibrium = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pfekd.gif")));
	
	private static CmdMenu itemSolution = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Solve16.gif")));
	private static CmdMenu itemReport = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Report16.gif")));

	//	****************************************************************************
	//									ToolBars 
	//	****************************************************************************	

	private static JToolBar toolBarFile = new JToolBar();
	private static CmdButton btnOpen = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private static CmdButton btnSave = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private static CmdButton btnSaveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
	private static CmdButton btnUndo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
	private static CmdButton btnRedo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
	private static CmdButton btnSettings = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Settings16.gif")));

	private static JToolBar toolBarZoom = new JToolBar();
	private static CmdButton btnRedraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	private static CmdButton btnFit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdButton btnZoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdButton btnZoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdButton btnZoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdButton btnZoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdButton btnZoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));

	private static JToolBar toolBarPoints = new JToolBar();
	private static CmdButton btnAddPoints = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
	private static CmdButton btnAddBarPoints = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/BarPoint.gif")));
	private static CmdButton btnRemovePoints = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));

	private static JToolBar toolBarSelection = new JToolBar();
	private static CmdButton btnSelectPoints = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdButton btnSelectElements = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdButton btnRemoveSelection = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

	private static JToolBar toolBarView = new JToolBar();
	private static CmdButton btnXY = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdButton btnXZ = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdButton btnYZ = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdButton btnIsoSE = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdButton btnIsoSW = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static DecimalField angIncrField = new DecimalField();
	private static CmdButton btnRotationX = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdButton btnRotationY = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdButton btnRotationZ = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));

	private static JToolBar toolBar3DNavigation = new JToolBar();
	private static CmdButton btnMove = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private static CmdButton btnScale = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
	private static CmdButton btnSpin = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
	private static CmdButton btnRotation = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));

	private static JToolBar toolBarLoadCombinations = new JToolBar();
	private static JLabel labelLoadCombination = new JLabel();
	private static JMenuBar menuBarLoadCombination = new JMenuBar();
	private static JMenu menuLoadCombination = new JMenu();
	private static CmdButton btnLoadCombination = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadComb16.gif")));

	private static JToolBar toolBarLearn = new JToolBar();
	private static CmdButton btnEquations = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Eq11.gif")));
	private static CmdButton btnElement = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Elemento16.gif")));
	private static CmdButton btnModel = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Modelo16.gif")));
	private static CmdButton btnSolution = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Solve16.gif")));
	private static CmdButton btnReport = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Report16.gif")));
	private static CmdButton btnHelp = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));

	private static JToolBar toolBarNaturalCoords = new JToolBar();
	private static CmdButton btnNaturalCoords = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NaturalCoords.png")));
	
	private static JToolBar toolBarEquations = new JToolBar();
	private static CmdButton btnAutoEquations = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Eq11.gif")));
	private static CmdButton btnNBNEquations = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/EqNo.gif")));

	private static JToolBar toolBarDisplacements = new JToolBar();
	private static CmdButton btnMatricialShape = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/N.png")));
	private static CmdButton btnGetU = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/u.png")));

	private static JToolBar toolBarStrainXDisplacements = new JToolBar();
	private static CmdButton btnBMatrix = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/B.png")));
	private static CmdButton btnGetStrain = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/strain.png")));

	private static JToolBar toolBarStressXStrain = new JToolBar();
	private static CmdButton btnCMatrix = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/D.png")));
	private static CmdButton btnGetStress = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/stress.png")));

	private static JToolBar toolBarElementEquilibrium = new JToolBar();
	private static CmdButton btnCompleteStiffness = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/elmK.png")));
	private static CmdButton btnReducedStiffness = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/elmRedK.png")));
	private static CmdButton btnCompleteNodalForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalElem.png")));
	private static CmdButton btnReducedNodalForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalRedElem.png")));
	private static CmdButton btnCompleteEquivalentNodalForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalEq.png")));
	private static CmdButton btnReducedEquivalentNodalForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalEqRed.png")));
	private static CmdButton btnElementEquilibrium = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pfekd.gif")));
	
	private static JToolBar toolBarElementLocalEquilibrium = new JToolBar();
	private static CmdButton btnGetTransformationMatrix = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/T.png")));
	private static CmdButton btnLocalCompleteEquivalentNodalForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/feqLocal.gif")));
	private static CmdButton btnLocalCompleteNodalForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pLocal.gif")));
	private static CmdButton btnLocalDisplacements = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/dLocal.gif")));
	private static CmdButton btnLocalStiffness = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/elmLocalK.png")));
	private static CmdButton btnLocalEquilibrium = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pfekdElem.gif")));
	
	private static JToolBar toolBarModelEquilibrium = new JToolBar();
	private static CmdButton btnModelEquilibriumFull = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/kdpfe.gif")));
	private static CmdButton btnModelEquilibriumRed = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/kdpfeReduzida.gif")));
	private static CmdButton btnModelStiffness = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/modelK.png")));
	private static CmdButton btnModelReducedStiffness = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/modelRedK.png")));
	private static CmdButton btnModelForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalEqModelo.png")));
	private static CmdButton btnModelReducedForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalEqModeloRed.png")));
	private static CmdButton btnModelNodalForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalModelo.png")));
	private static CmdButton btnModelReducedNodalForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/carregNodalRedModelo.png")));
	private static CmdButton btnModelEquilibrium = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pfekd.gif")));
	
	private static JToolBar toolBarElementSolution = new JToolBar();

	private static JToolBar toolBarModelSolution = new JToolBar();

	/**
	 * The Constructor method for this class.
	 * @param learnModel The learnModel
	 * @param solution The solution
	 */
	public InternalInterfaceLearn(LearnModel learnModel, Solution solution) {
		this.learnModel = learnModel;
		this.solution = solution;
		this.femAssembler = (FemAssembler) solution.getAssembler();
		LearnController controller = (LearnController) this.view.getController();
		controller.setLearnModel(learnModel);
		controller.setView(this.view);
		controller.init();
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * The Constructor method for this class.
	 * @param viewState The view state
	 * @param learnModel The learnModel
	 * @param solution The solution
	 */
	public InternalInterfaceLearn(LearnViewState viewState, LearnModel learnModel, Solution solution) {
		this.view.setViewState(viewState);
		this.learnModel = learnModel;
		this.solution = solution;
		this.femAssembler = (FemAssembler) solution.getAssembler();
		LearnController controller = (LearnController) this.view.getController();
		controller.setLearnModel(learnModel);
		controller.setView(this.view);
		controller.init();
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * The method that initialize the internal interface.
	 * @throws Exception Throws a exception if something goes wrong 
	 */
	private void init() throws Exception {
		this.setFonts();
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.drawArea.setLayout(new BorderLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		this.drawArea.add(this.view.getDrawingArea(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);
		this.addInternalFrameListener(new IntFrameListner());
		this.setInitialInterface();

		this.view.getDrawingArea().setZoom(((LearnViewState) this.view.getViewState()).getLimits());
		this.view.getDrawingArea().setPrecision(((LearnViewState) this.view.getViewState()).getPrecision());
		this.view.getDrawingArea().setSnap(false);

		this.view.getDrawingArea().setGridColor(((LearnViewState) this.view.getViewState()).getGridColor());
		this.view.getDrawingArea().setGrid((this.view.getViewState()).isGridOn());
		this.view.getDrawingArea().setGridIncs(((LearnViewState) this.view.getViewState()).getGridXInc(), ((LearnViewState) this.view.getViewState()).getGridYInc());
		this.view.getDrawingArea().setBackground(((LearnViewState) this.view.getViewState()).getBgcolor());

		this.view.getViewState().setDistort(false);
		this.view.getDrawingArea().setDistort(false);
		this.view.getController().compose();
		this.view.getController().fit();

		this.setInitialToolBars();
	}

	/** {@inheritDoc} */
	public void setInitialInterface() {
		((LearnViewState) this.view.getViewState()).setDistort(true);
		(this.view).getDrawingArea().setDistort(true);
		(this.view).getDrawingArea().setRepainting(true);
		(this.view).getDrawingArea().repaint();
		drawArea.removeAll();
		drawArea.add((this.view).getDrawingArea(), BorderLayout.CENTER);
		(this.view).getDrawingArea().removeAllCommands();

		(this.view).getDrawingArea().setRightClickedCommand(new DoesNothingCommand());
		(this.view).getDrawingArea().setClickedCommand(new DoesNothingCommand());
		(this.view).getDrawingArea().setWheelCommand(new ZoomWheelCommand(this));
		(this.view).getDrawingArea().setMouseWheelDraggedCmd(new SetWheelMoveMouseB2Command(this));

		drawArea.repaint();
		drawArea.updateUI();
		this.repaint();
	}

	/**
	 * The method initialize the tool bars.
	 */
	public void setInitialToolBars() {
		//North ToolBars
		setNorthToolBarList(getToolBarFile());
		setNorthToolBarList(getToolBarLearn());
		setNorthToolBarList(getToolBarNaturalCoords());
		setNorthToolBarList(getToolBarPoints());
		setNorthToolBarList(getToolBarSelection());
		setNorthToolBarList(getToolBarLoadCombinations());

		//East ToolBars
		setEastToolBarList(getToolBarZoom());
		setEastToolBarList(getToolBarView());
		setEastToolBarList(getToolBar3DNavigation());
	}

	/** {@inheritDoc} */
	public int getModule() {
		return InsaneConstants.MODULE_PROCESSOR;
	}

	/** {@inheritDoc} */
	public void setAllLabels(Locale currentLocale) {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", currentLocale);

		menuView.setText(bundle.getString("uiMenuView"));
		itemWindow.setText(bundle.getString("uiItemWindow"));
		itemZoomIn.setText(bundle.getString("uiItemZoomIn"));
		itemZoomOut.setText(bundle.getString("uiItemZoomOut"));
		itemExtents.setText(bundle.getString("uiItemExtents"));
		itemAll.setText(bundle.getString("uiItemAll"));
		itemLastZoom.setText(bundle.getString("uiItemLastZoom"));
		itemRedraw.setText(bundle.getString("uiItemRedraw"));
		itemSettings.setText(bundle.getString("uiItemSettings"));
		
		menuSelect.setText(bundle.getString("uiMenuSelection"));
		itemSelByWindow.setText(bundle.getString("uiItemSelByWindow"));
		itemSelAllNodes.setText(bundle.getString("uiItemSelAllNodes"));
		itemSelAllInternalPoints.setText(bundle.getString("uiItemSelAllInternalPoints"));
		itemSelAllElements.setText(bundle.getString("uiItemSelAllElements"));
		itemSelAll.setText(bundle.getString("uiItemSelAll"));
		itemRemoveAllSel.setText(bundle.getString("uiItemRemoveSel"));
		
		menuInteractiveProc.setText(bundle.getString("uiMenuInteractiveProc"));
		itemSolution.setText(bundle.getString("uiItemSolution"));
		itemReport.setText(bundle.getString("uiItemReport"));
		
		menuEquations.setText(bundle.getString("uiMenuEquations"));
		itemAutoEquations.setText(bundle.getString("uiItemAutoEquations"));
		itemNBNEquations.setText(bundle.getString("uiItemNBNEquations"));
		
		menuElements.setText(bundle.getString("uiMenuElements"));
		itemMatricialShape.setText(bundle.getString("uiItemMatricialShape"));
		itemGetU.setText(bundle.getString("uiItemGetU"));
		itemBMatrix.setText(bundle.getString("uiItemBMatrix"));
		itemGetStrain.setText(bundle.getString("uiItemGetStrain"));
		itemCMatrix.setText(bundle.getString("uiItemCMatrix"));
		itemGetStress.setText(bundle.getString("uiItemGetStress"));
		itemCompleteStiffness.setText(bundle.getString("uiItemCompleteStiffness"));
		itemReducedStiffness.setText(bundle.getString("uiItemReducedStiffness"));
		itemCompleteNodalForces.setText(bundle.getString("uiItemCompleteNodalForces"));
		itemReducedNodalForces.setText(bundle.getString("uiItemReducedNodalForces"));
		itemCompleteEquivalentNodalForces.setText(bundle.getString("uiItemCompleteEquivalentNodalForces"));
		itemReducedEquivalentNodalForces.setText(bundle.getString("uiItemReducedEquivalentNodalForces"));
		itemElementEquilibrium.setText(bundle.getString("uiItemElementEquilibrium"));
		
		itemTransformationMatrix.setText(bundle.getString("uiItemTransformationMatrix"));
		itemLocalCompleteEquivalentNodalForces.setText(bundle.getString("uiItemLocalCompleteEquivalentNodalForces"));
		itemLocalCompleteNodalForces.setText(bundle.getString("uiItemLocalCompleteNodalForces"));
		itemLocalDisplacements.setText(bundle.getString("uiItemLocalDisplacements"));
		itemLocalStiffness.setText(bundle.getString("uiItemLocalStiffness"));
		itemLocalEquilibrium.setText(bundle.getString("uiItemLocalEquilibrium"));
		
		menuModel.setText(bundle.getString("uiMenuModel"));
		itemModelStiffness.setText(bundle.getString("uiItemModelStiffness"));
		itemModelReducedStiffness.setText(bundle.getString("uiItemModelReducedStiffness"));
		itemModelCompleteNodalForces.setText(bundle.getString("uiItemModelNodalForces"));
		itemModelReducedNodalForces.setText(bundle.getString("uiItemModelReducedNodalForces"));
		itemModelCompleteEquivalentNodalForces.setText(bundle.getString("uiItemModelEquivalentNodalForces"));
		itemModelReducedEquivalentNodalForces.setText(bundle.getString("uiItemModelEquivalentNodalReducedForces"));
		itemModelEquilibriumFull.setText(bundle.getString("uiItemModelEquilibriumFull"));
		itemModelEquilibriumRed.setText(bundle.getString("uiItemModelEquilibriumRed"));
		itemModelEquilibrium.setText(bundle.getString("uiItemElementEquilibrium"));
		
		menuWindow.setText(bundle.getString("uiMenuWindow"));
		itemCascade.setText(bundle.getString("uiItemCascade"));
		itemTile.setText(bundle.getString("uiItemTile"));

		btnOpen.setToolTipText(bundle.getString("uiBtnOpen"));
		btnSave.setToolTipText(bundle.getString("uiBtnSave"));
		btnSaveAs.setToolTipText(bundle.getString("uiBtnSaveAs"));
		btnUndo.setToolTipText(bundle.getString("uiBtnUndo"));
		btnRedo.setToolTipText(bundle.getString("uiBtnRedo"));
		btnSettings.setToolTipText(bundle.getString("uiBtnSetting"));
		
		btnEquations.setToolTipText(bundle.getString("uiMenuEquations"));
		btnElement.setToolTipText(bundle.getString("uiMenuElements"));
		btnModel.setToolTipText(bundle.getString("uiMenuModel"));
		btnSolution.setToolTipText(bundle.getString("uiItemSolution"));
		btnReport.setToolTipText(bundle.getString("uiItemReport"));
		btnHelp.setToolTipText(bundle.getString("uiBtnHelp"));
		
		btnNaturalCoords.setToolTipText(bundle.getString("uiBtnNaturalCoords"));
		
		btnAddPoints.setToolTipText(bundle.getString("uiBtnAddPoint"));
		btnAddBarPoints.setToolTipText(bundle.getString("uiBtnAddBarPoint"));
		btnRemovePoints.setToolTipText(bundle.getString("uiBtnRemovePoint"));
		
		btnSelectPoints.setToolTipText(bundle.getString("uiBtnSelPoints"));
		btnSelectElements.setToolTipText(bundle.getString("uiBtnSelElements"));
		btnRemoveSelection.setToolTipText(bundle.getString("uiItemRemoveSel"));
		
		btnLoadCombination.setToolTipText(bundle.getString("uiBtnLoadCombination"));
		
		btnAutoEquations.setToolTipText(bundle.getString("uiItemAutoEquations"));
		btnNBNEquations.setToolTipText(bundle.getString("uiItemNBNEquations"));
		
		btnMatricialShape.setToolTipText(bundle.getString("uiItemMatricialShape"));
		btnGetU.setToolTipText(bundle.getString("uiItemGetU"));
		btnBMatrix.setToolTipText(bundle.getString("uiItemBMatrix"));
		btnGetStrain.setToolTipText(bundle.getString("uiItemGetStrain"));
		btnCMatrix.setToolTipText(bundle.getString("uiItemCMatrix"));
		btnGetStress.setToolTipText(bundle.getString("uiItemGetStress"));
		btnCompleteStiffness.setToolTipText(bundle.getString("uiItemCompleteStiffness"));
		btnReducedStiffness.setToolTipText(bundle.getString("uiItemReducedStiffness"));
		btnCompleteNodalForces.setToolTipText(bundle.getString("uiItemCompleteNodalForces"));
		btnReducedNodalForces.setToolTipText(bundle.getString("uiItemReducedNodalForces"));
		btnCompleteEquivalentNodalForces.setToolTipText(bundle.getString("uiItemCompleteEquivalentNodalForces"));
		btnReducedEquivalentNodalForces.setToolTipText(bundle.getString("uiItemReducedEquivalentNodalForces"));
		btnElementEquilibrium.setToolTipText(bundle.getString("uiItemElementEquilibrium"));
		
		btnGetTransformationMatrix.setToolTipText(bundle.getString("uiItemTransformationMatrix"));
		btnLocalCompleteEquivalentNodalForces.setToolTipText(bundle.getString("uiItemLocalCompleteEquivalentNodalForces"));
		btnLocalCompleteNodalForces.setToolTipText(bundle.getString("uiItemLocalCompleteNodalForces"));
		btnLocalDisplacements.setToolTipText(bundle.getString("uiItemLocalDisplacements"));
		btnLocalDisplacements.setToolTipText(bundle.getString("uiItemLocalStiffness"));
		btnLocalEquilibrium.setToolTipText(bundle.getString("uiItemLocalEquilibrium"));
		
		btnModelStiffness.setToolTipText(bundle.getString("uiItemModelStiffness"));
		btnModelReducedStiffness.setToolTipText(bundle.getString("uiItemModelReducedStiffness"));
		btnModelNodalForces.setToolTipText(bundle.getString("uiItemModelNodalForces"));
		btnModelReducedNodalForces.setToolTipText(bundle.getString("uiItemModelReducedNodalForces"));
		btnModelForces.setToolTipText(bundle.getString("uiItemModelEquivalentNodalForces"));
		btnModelReducedForces.setToolTipText(bundle.getString("uiItemModelEquivalentNodalReducedForces"));
		btnModelEquilibriumFull.setToolTipText(bundle.getString("uiItemModelEquilibriumFull"));
		btnModelEquilibriumRed.setToolTipText(bundle.getString("uiItemModelEquilibriumRed"));
		btnModelEquilibrium.setToolTipText(bundle.getString("uiItemModelEquilibrium"));
		
		btnRedraw.setToolTipText(bundle.getString("uiBtnRedraw"));
		btnZoom.setToolTipText(bundle.getString("uiBtnZoom"));
		btnZoomIn.setToolTipText(bundle.getString("uiBtnZoomIn"));
		btnZoomOut.setToolTipText(bundle.getString("uiBtnZoomOut"));
		btnZoomAll.setToolTipText(bundle.getString("uiBtnZoomAll"));
		btnFit.setToolTipText(bundle.getString("uiBtnFit"));
		btnZoomPrevious.setToolTipText(bundle.getString("uiBtnZoomPrevious"));
		
		btnXY.setToolTipText(bundle.getString("uiProjectionXY"));
		btnYZ.setToolTipText(bundle.getString("uiProjectionYZ"));
		btnXZ.setToolTipText(bundle.getString("uiProjectionXZ"));
		btnIsoSE.setToolTipText(bundle.getString("uiIsometricSWView"));
		btnIsoSW.setToolTipText(bundle.getString("uiIsometricSWView"));
		angIncrField.setToolTipText(bundle.getString("uiAngIncr"));
		btnRotationX.setToolTipText(bundle.getString("uiRotateinXaxis"));
		btnRotationY.setToolTipText(bundle.getString("uiRotateinYaxis"));
		btnRotationZ.setToolTipText(bundle.getString("uiRotateinZaxis"));

		btnMove.setToolTipText(bundle.getString("uiPan"));
		btnScale.setToolTipText(bundle.getString("uiScale"));
		btnSpin.setToolTipText(bundle.getString("uiRotatePlaneXY"));
		btnRotation.setToolTipText(bundle.getString("uiRotate"));
	}

	/** Returns the properties.
	 *@return The properties.
	 */
	public InsaneProperties getProperties() {
		return properties;
	}

	/** Adds a Command to the undoList.
	 * @param cmd a the desired command
	 **/
	public void addToUndo(Command cmd) {

	}

	/** Adds a Command to the redoList.
	 * @param cmd a the desired command
	 */
	public void addToRedo(Command cmd) {

	}

	/** Disables the redo command.*/
	public void nothingToRedo() {

	}

	/** Disables the undo command.*/
	public void nothingToUndo() {

	}

	/**
	 * Sets the Status Bar coord text.
	 * @param x The first "X" coordinate.
	 * @param y The second "Y" coordinate.
	 */
	public void setCoord(String x, String y) {
		InsaneInterface owner = ((InsaneInterface) this.getOwner());
		owner.setCoord(x, y, "");
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent evt) {
		CommandHolder obj = (CommandHolder) evt.getSource();
		obj.getCommand().execute();
	}

	/** {@inheritDoc} */
	public LearnView getView() {
		return view;
	}

	/**
	 * Set the view.
	 * @param view The view
	 */
	public void setView(LearnView view) {
		this.view = view;
	}

	//	****************************************************************************
	//								Menus
	//	****************************************************************************

	/** {@inheritDoc} */
	public ArrayList<JMenu> getMenuList() {
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		menus.add(getMenuView());
		menus.add(getMenuSelect());
		menus.add(getMenuInteractiveProc());
		menus.add(getMenuWindow());
		this.setMenuFile();
		this.stateButtons();

		return menus;
	}

	/** Makes the File menu with its components. */
	private void setMenuFile() {
		InsaneInterface frame = (InsaneInterface) this.getOwner();
		frame.getItemSave().setCommand(saveFileCmd);
		frame.getItemSaveAs().setCommand(saveFileAsCmd);
		frame.getItemClose().setCommand(closeCmd);
	}

	/** Makes the View menu with its components. 
	 * @return menuView Menu View
	 */
	private JMenu getMenuView() {
		menuView.removeAll();
		menuView.setMnemonic(KeyEvent.VK_V);

		menuView.add(itemWindow);
		itemWindow.removeListeners();
		itemWindow.addActionListener(this);
		itemWindow.setCommand(zoomCmd);
		itemWindow.setMnemonic(KeyEvent.VK_W);
		itemWindow.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.SHIFT_MASK));

		menuView.add(itemZoomIn);
		itemZoomIn.removeListeners();
		itemZoomIn.addActionListener(this);
		itemZoomIn.setCommand(zoomInCmd);
		itemZoomIn.setMnemonic(KeyEvent.VK_I);
		itemZoomIn.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, ActionEvent.SHIFT_MASK));

		menuView.add(itemZoomOut);
		itemZoomOut.removeListeners();
		itemZoomOut.addActionListener(this);
		itemZoomOut.setCommand(zoomOutCmd);
		itemZoomOut.setMnemonic(KeyEvent.VK_O);
		itemZoomOut.setAccelerator(KeyStroke.getKeyStroke("MINUS"));

		menuView.add(itemAll);
		itemAll.removeListeners();
		itemAll.addActionListener(this);
		itemAll.setCommand(zoomAllCmd);
		itemAll.setMnemonic(KeyEvent.VK_A);
		itemAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.SHIFT_MASK));

		menuView.add(itemExtents);
		itemExtents.removeListeners();
		itemExtents.addActionListener(this);
		itemExtents.setCommand(fitCmd);
		itemExtents.setMnemonic(KeyEvent.VK_E);
		itemExtents.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.SHIFT_MASK));

		menuView.add(itemLastZoom);
		itemLastZoom.removeListeners();
		itemLastZoom.addActionListener(this);
		itemLastZoom.setCommand(lastZoomCmd);
		itemLastZoom.setMnemonic(KeyEvent.VK_L);
		itemLastZoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.SHIFT_MASK));

		menuView.add(itemRedraw);
		itemRedraw.removeListeners();
		itemRedraw.addActionListener(this);
		itemRedraw.setCommand(redrawCmd);
		itemRedraw.setMnemonic(KeyEvent.VK_R);
		itemRedraw.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, ActionEvent.SHIFT_MASK));

		menuView.addSeparator();

		menuView.add(itemSettings);
		itemSettings.removeListeners();
		itemSettings.addActionListener(this);
		itemSettings.setCommand(settingsCmd);

		return menuView;
	}
	
	/** Makes the Selection menu with its components. 
	 * @return menuSelect Menu select
	 */
	private JMenu getMenuSelect() {
		menuSelect.removeAll();
		menuSelect.setMnemonic(KeyEvent.VK_S);

		menuSelect.add(itemSelByWindow);
		itemSelByWindow.removeListeners();
		itemSelByWindow.addActionListener(this);
		itemSelByWindow.setCommand(selectByWindowCmd);
		itemSelByWindow.setAccelerator(KeyStroke.getKeyStroke("F4"));

		menuSelect.add(itemSelAllNodes);
		itemSelAllNodes.removeListeners();
		itemSelAllNodes.addActionListener(this);
		itemSelAllNodes.setCommand(selectAllNodesCmd);
		itemSelAllNodes.setAccelerator(KeyStroke.getKeyStroke("F5"));

		menuSelect.add(itemSelAllInternalPoints);
		itemSelAllInternalPoints.removeListeners();
		itemSelAllInternalPoints.addActionListener(this);
		itemSelAllInternalPoints.setCommand(selectAllInternalPointsCmd);
		itemSelAllInternalPoints.setAccelerator(KeyStroke.getKeyStroke("F6"));

		menuSelect.add(itemSelAllElements);
		itemSelAllElements.removeListeners();
		itemSelAllElements.addActionListener(this);
		itemSelAllElements.setCommand(selectAllElementsCmd);
		itemSelAllElements.setAccelerator(KeyStroke.getKeyStroke("F7"));

		menuSelect.add(itemSelAll);
		itemSelAll.removeListeners();
		itemSelAll.addActionListener(this);
		itemSelAll.setCommand(selectAllCmd);
		itemSelAll.setAccelerator(KeyStroke.getKeyStroke("F8"));
		
		menuSelect.add(itemRemoveAllSel);
		itemRemoveAllSel.removeListeners();
		itemRemoveAllSel.addActionListener(this);
		itemRemoveAllSel.setCommand(removeSelectionCmd);
		itemRemoveAllSel.setAccelerator(KeyStroke.getKeyStroke("F9"));

		return menuSelect;
	}
	
	/** Makes the Interactive Processor menu with its components. 
	 * @return menuProcInteractive Menu Interactive Processor
	 */
	private JMenu getMenuInteractiveProc() {
		menuInteractiveProc.removeAll();

		menuInteractiveProc.add(getMenuEquations());

		menuInteractiveProc.add(getMenuElements());

		menuInteractiveProc.add(getMenuModel());
		
		menuInteractiveProc.add(itemSolution);
		itemSolution.setCommand(solutionCmd);
		itemSolution.removeListeners();
		itemSolution.addActionListener(this);

		menuInteractiveProc.add(itemReport);
		itemReport.setCommand(reportCmd);
		itemReport.removeListeners();
		itemReport.addActionListener(this);

		return menuInteractiveProc;
	}

	/** Makes the Window menu with its components. 
	 * @return menuWindow Menu Window
	 */
	private JMenu getMenuWindow() {
		menuWindow.removeAll();

		menuWindow.add(itemCascade);
		itemCascade.removeListeners();
		itemCascade.addActionListener(this);
		itemCascade.setCommand(cascadeCmd);

		menuWindow.add(itemTile);
		itemTile.removeListeners();
		itemTile.addActionListener(this);
		itemTile.setCommand(tileCmd);

		return menuWindow;
	}

	/** Makes the Equations menu with its components. 
	 * @return menuEquations Menu Equations
	 */
	private JMenu getMenuEquations() {
		menuEquations.removeAll();
		menuEquations.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Eq11.gif")));
		
		menuEquations.add(itemAutoEquations);
		itemAutoEquations.setCommand(automaticEquationsCmd);
		itemAutoEquations.removeListeners();
		itemAutoEquations.addActionListener(this);

		menuEquations.add(itemNBNEquations);
		itemNBNEquations.setCommand(nodeByNodeEquationsCmd);
		itemNBNEquations.removeListeners();
		itemNBNEquations.addActionListener(this);

		return menuEquations;
	}

	/** Makes the elements menu with its components. 
	 * @return menuElements Menu elements
	 */
	private JMenu getMenuElements() {
		menuElements.removeAll();
		menuElements.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Elemento16.gif")));
		
		menuElements.add(itemMatricialShape);
		itemMatricialShape.setCommand(matricialShapeCmd);
		itemMatricialShape.removeListeners();
		itemMatricialShape.addActionListener(this);

		menuElements.add(itemGetU);
		itemGetU.setCommand(uCmd);
		itemGetU.removeListeners();
		itemGetU.addActionListener(this);
		
		menuElements.add(itemBMatrix);
		itemBMatrix.setCommand(bMatrixCmd);
		itemBMatrix.removeListeners();
		itemBMatrix.addActionListener(this);

		menuElements.add(itemGetStrain);
		itemGetStrain.setCommand(strainCmd);
		itemGetStrain.removeListeners();
		itemGetStrain.addActionListener(this);
		
		menuElements.add(itemCMatrix);
		itemCMatrix.setCommand(dMatrixCmd);
		itemCMatrix.removeListeners();
		itemCMatrix.addActionListener(this);

		menuElements.add(itemGetStress);
		itemGetStress.setCommand(stressCmd);
		itemGetStress.removeListeners();
		itemGetStress.addActionListener(this);
		
		menuElements.add(itemCompleteStiffness);
		itemCompleteStiffness.setCommand(elementCompleteStiffnessCmd);
		itemCompleteStiffness.removeListeners();
		itemCompleteStiffness.addActionListener(this);

		menuElements.add(itemReducedStiffness);
		itemReducedStiffness.setCommand(elementReducedStiffnessCmd);
		itemReducedStiffness.removeListeners();
		itemReducedStiffness.addActionListener(this);
		
		menuElements.add(itemCompleteEquivalentNodalForces);
		itemCompleteEquivalentNodalForces.setCommand(elementCompleteEquivalentNodalForcesCmd);
		itemCompleteEquivalentNodalForces.removeListeners();
		itemCompleteEquivalentNodalForces.addActionListener(this);

		menuElements.add(itemReducedEquivalentNodalForces);
		itemReducedEquivalentNodalForces.setCommand(elementReducedEquivalentNodalForcesCmd);
		itemReducedEquivalentNodalForces.removeListeners();
		itemReducedEquivalentNodalForces.addActionListener(this);
		
		menuElements.add(itemCompleteNodalForces);
		itemCompleteNodalForces.setCommand(elementCompleteNodalForcesCmd);
		itemCompleteNodalForces.removeListeners();
		itemCompleteNodalForces.addActionListener(this);

		menuElements.add(itemReducedNodalForces);
		itemReducedNodalForces.setCommand(elementReducedNodalForcesCmd);
		itemReducedNodalForces.removeListeners();
		itemReducedNodalForces.addActionListener(this);
		
		menuElements.add(itemElementEquilibrium);
		itemElementEquilibrium.setCommand(elementEquilibriumCmd);
		itemElementEquilibrium.removeListeners();
		itemElementEquilibrium.addActionListener(this);
		
		menuElements.addSeparator();
		
		menuElements.add(itemTransformationMatrix);
		itemTransformationMatrix.setCommand(elementTransformationMatrixCmd);
		itemTransformationMatrix.removeListeners();
		itemTransformationMatrix.addActionListener(this);
		
		menuElements.add(itemLocalCompleteEquivalentNodalForces);
		itemLocalCompleteEquivalentNodalForces.setCommand(elementLocalCompleteEquivalentNodalForcesCmd);
		itemLocalCompleteEquivalentNodalForces.removeListeners();
		itemLocalCompleteEquivalentNodalForces.addActionListener(this);
		
		menuElements.add(itemLocalCompleteNodalForces);
		itemLocalCompleteNodalForces.setCommand(elementLocalCompleteNodalForcesCmd);
		itemLocalCompleteNodalForces.removeListeners();
		itemLocalCompleteNodalForces.addActionListener(this);
		
		menuElements.add(itemLocalDisplacements);
		itemLocalDisplacements.setCommand(elementLocalDisplacementsCmd);
		itemLocalDisplacements.removeListeners();
		itemLocalDisplacements.addActionListener(this);
		
		menuElements.add(itemLocalStiffness);
		itemLocalStiffness.setCommand(elementLocalStiffnessCmd);
		itemLocalStiffness.removeListeners();
		itemLocalStiffness.addActionListener(this);
		
		menuElements.add(itemLocalEquilibrium);
		itemLocalEquilibrium.setCommand(elementLocalEquilibriumCmd);
		itemLocalEquilibrium.removeListeners();
		itemLocalEquilibrium.addActionListener(this);

		return menuElements;
	}

	/** Makes the Model menu with its components. 
	 * @return menuModel Menu Model
	 */
	private JMenu getMenuModel() {
		menuModel.removeAll();
		menuModel.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Modelo16.gif")));
		menuModel.add(itemModelStiffness);
		itemModelStiffness.setCommand(modelCompleteStiffnessCmd);
		itemModelStiffness.removeListeners();
		itemModelStiffness.addActionListener(this);

		menuModel.add(itemModelReducedStiffness);
		itemModelReducedStiffness.setCommand(modelReducedStiffnessCmd);
		itemModelReducedStiffness.removeListeners();
		itemModelReducedStiffness.addActionListener(this);
		
		menuModel.add(itemModelCompleteEquivalentNodalForces);
		itemModelCompleteEquivalentNodalForces.setCommand(modelCompleteNodalForcesCmd);
		itemModelCompleteEquivalentNodalForces.removeListeners();
		itemModelCompleteEquivalentNodalForces.addActionListener(this);

		menuModel.add(itemModelReducedEquivalentNodalForces);
		itemModelReducedEquivalentNodalForces.setCommand(modelReducedNodalForcesCmd);
		itemModelReducedEquivalentNodalForces.removeListeners();
		itemModelReducedEquivalentNodalForces.addActionListener(this);

		menuModel.add(itemModelCompleteNodalForces);
		itemModelCompleteNodalForces.setCommand(modelCompleteForcesCmd);
		itemModelCompleteNodalForces.removeListeners();
		itemModelCompleteNodalForces.addActionListener(this);

		menuModel.add(itemModelReducedNodalForces);
		itemModelReducedNodalForces.setCommand(modelReducedForcesCmd);
		itemModelReducedNodalForces.removeListeners();
		itemModelReducedNodalForces.addActionListener(this);

		menuModel.add(itemModelEquilibriumFull);
		itemModelEquilibriumFull.setCommand(modelEquilibriumFullCmd);
		itemModelEquilibriumFull.removeListeners();
		itemModelEquilibriumFull.addActionListener(this);
		
		menuModel.add(itemModelEquilibriumRed);
		itemModelEquilibriumRed.setCommand(modelEquilibriumRedCmd);
		itemModelEquilibriumRed.removeListeners();
		itemModelEquilibriumRed.addActionListener(this);
		
		menuModel.add(itemModelEquilibrium);
		itemModelEquilibrium.setCommand(modelEquilibriumCmd);
		itemModelEquilibrium.removeListeners();
		itemModelEquilibrium.addActionListener(this);
		
		return menuModel;
	}

	//	****************************************************************************
	//									ToolBars 
	//	****************************************************************************	

	/** Sets the StateButtons of this Interface. */
	public void stateButtons() {
		InsaneInterface frame = (InsaneInterface) this.getOwner();
		frame.getStatusBar().enableStateButtons();
	}

	/** Sets the Button's Dimension. 
	 * @param btn A Command Button 
	 */
	private void setDimensionButtons(JComponent btn) {
		Dimension dim = new Dimension(28, 28);
		btn.setSize(dim);
		btn.setPreferredSize(dim);
		btn.setMinimumSize(dim);
		btn.setMaximumSize(dim);
	}

	/** Inserts the Northern ToolBars.
	 * @return tbs Northern ToolBars
	 */
	public ArrayList<JToolBar> getNorthToolBarList() {
		return tbsNorth;
	}

	/** Inserts the Eastern ToolBars.
	 * @return tbs Eastern ToolBars
	 */
	public ArrayList<JToolBar> getEastToolBarList() {
		return tbsEast;
	}

	/** Inserts the Western ToolBars.
	 * @return tbs Western ToolBars
	 */
	public ArrayList<JToolBar> getWestToolBarList() {
		return tbsWest;
	}

	/** Makes the ToolBar File with its components.
	 * @return toolBarFile File ToolBar 
	 */
	private JToolBar getToolBarFile() {
		toolBarFile.removeAll();
		toolBarFile.setFloatable(true);

		toolBarFile.add(btnOpen);
		btnOpen.removeListeners();
		btnOpen.setCommand(openFileCmd);
		btnOpen.addActionListener(this);

		toolBarFile.add(btnSave);
		btnSave.removeListeners();
		btnSave.setCommand(saveFileCmd);
		btnSave.addActionListener(this);

		toolBarFile.add(btnSaveAs);
		btnSaveAs.removeListeners();
		btnSaveAs.setCommand(saveFileAsCmd);
		btnSaveAs.addActionListener(this);

		toolBarFile.addSeparator();

		toolBarFile.add(btnUndo);
		btnUndo.removeListeners();
		btnUndo.addActionListener(this);

		toolBarFile.add(btnRedo);
		btnRedo.removeListeners();
		btnRedo.addActionListener(this);

		toolBarFile.addSeparator();

		toolBarFile.add(btnSettings);
		btnSettings.setCommand(settingsCmd);
		btnSettings.removeListeners();
		btnSettings.addActionListener(this);

		return toolBarFile;
	}
	
	/** Makes the ToolBar Natural Coords with its components.
	 * @return toolBarNaturalCoords Natural Coords ToolBar 
	 */
	private JToolBar getToolBarNaturalCoords() {
		toolBarNaturalCoords.removeAll();
		toolBarNaturalCoords.setFloatable(true);

		toolBarNaturalCoords.add(btnNaturalCoords);
		btnNaturalCoords.removeListeners();
		btnNaturalCoords.setCommand(naturalCoordsCmd);
		btnNaturalCoords.addActionListener(this);

		return toolBarNaturalCoords;
	}

	/** Makes the ToolBar Zoom with its components. 
	 * @return toolBarZoom Zoom ToolBar 
	 */
	private JToolBar getToolBarZoom() {
		toolBarZoom.removeAll();
		toolBarZoom.setFloatable(true);

		toolBarZoom.add(btnRedraw);
		btnRedraw.setCommand(redrawCmd);
		btnRedraw.removeListeners();
		btnRedraw.addActionListener(this);

		toolBarZoom.add(btnZoom);
		btnZoom.setCommand(zoomCmd);
		btnZoom.removeListeners();
		btnZoom.addActionListener(this);

		toolBarZoom.add(btnZoomIn);
		btnZoomIn.setCommand(zoomInCmd);
		btnZoomIn.removeListeners();
		btnZoomIn.addActionListener(this);

		toolBarZoom.add(btnZoomOut);
		btnZoomOut.setCommand(zoomOutCmd);
		btnZoomOut.removeListeners();
		btnZoomOut.addActionListener(this);

		toolBarZoom.add(btnZoomAll);
		btnZoomAll.setCommand(zoomAllCmd);
		btnZoomAll.removeListeners();
		btnZoomAll.addActionListener(this);

		toolBarZoom.add(btnFit);
		btnFit.setCommand(fitCmd);
		btnFit.removeListeners();
		btnFit.addActionListener(this);

		toolBarZoom.add(btnZoomPrevious);
		btnZoomPrevious.setCommand(lastZoomCmd);
		btnZoomPrevious.removeListeners();
		btnZoomPrevious.addActionListener(this);

		return toolBarZoom;
	}

	/** Makes the ToolBar Point with its components. 
	 * @return toolBarPoints Point ToolBar 
	 */
	private JToolBar getToolBarPoints() {
		toolBarPoints.removeAll();
		toolBarPoints.setFloatable(true);

		toolBarPoints.add(btnAddPoints);
		btnAddPoints.setCommand(setAddPointsCmd);
		btnAddPoints.removeListeners();
		btnAddPoints.addActionListener(this);
		
		toolBarPoints.add(btnAddBarPoints);
		btnAddBarPoints.setCommand(setAddPointsBarCmd);
		btnAddBarPoints.removeListeners();
		btnAddBarPoints.addActionListener(this);
		
		toolBarPoints.add(btnRemovePoints);
		btnRemovePoints.setCommand(removePointsCmd);
		btnRemovePoints.removeListeners();
		btnRemovePoints.addActionListener(this);
		
		return toolBarPoints;
	}

	/** Makes the ToolBar Selection with its components. 
	 * @return toolBarSelection Selection ToolBar 
	 */
	private JToolBar getToolBarSelection() {
		toolBarSelection.removeAll();
		toolBarSelection.setFloatable(true);

		toolBarSelection.add(btnSelectPoints);
		btnSelectPoints.setCommand(setSelectetPointsCmd);
		btnSelectPoints.removeListeners();
		btnSelectPoints.addActionListener(this);

		toolBarSelection.add(btnSelectElements);
		btnSelectElements.setCommand(setSelectetElementsCmd);
		btnSelectElements.removeListeners();
		btnSelectElements.addActionListener(this);

		toolBarSelection.add(btnRemoveSelection);
		btnRemoveSelection.setCommand(removeSelectionCmd);
		btnRemoveSelection.removeListeners();
		btnRemoveSelection.addActionListener(this);

		return toolBarSelection;
	}

	/** Makes the ToolBar View with its components. 
	 * @return toolBarView View ToolBar 
	 */
	private JToolBar getToolBarView() {
		toolBarView.removeAll();
		toolBarView.setFloatable(true);

		toolBarView.add(btnXY);
		btnXY.setCommand(cmdSetPlanXY);
		btnXY.removeListeners();
		btnXY.addActionListener(this);

		toolBarView.add(btnYZ);
		btnYZ.setCommand(cmdSetPlanYZ);
		btnYZ.removeListeners();
		btnYZ.addActionListener(this);

		toolBarView.add(btnXZ);
		btnXZ.setCommand(cmdSetPlanXZ);
		btnXZ.removeListeners();
		btnXZ.addActionListener(this);

		toolBarView.add(btnIsoSE);
		btnIsoSE.setCommand(cmdPerspectiveSE);
		btnIsoSE.removeListeners();
		btnIsoSE.addActionListener(this);

		toolBarView.add(btnIsoSW);
		btnIsoSW.setCommand(cmdPerspectiveSW);
		btnIsoSW.removeListeners();
		btnIsoSW.addActionListener(this);

		toolBarView.add(angIncrField);
		NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(0);
		angIncrField.setFormat(numberFormat);
		angIncrField.setColumns(4);
		angIncrField.setValue(10);
		setDimensionButtons(angIncrField);
		angIncrField.setAlignmentX(0.0F);
		angIncrField.setAlignmentY(0.0F);
		angIncrField.setHorizontalAlignment(JTextField.CENTER);

		toolBarView.add(btnRotationX);
		btnRotationX.setCommand(cmdRotationX);
		btnRotationX.removeListeners();
		btnRotationX.addActionListener(this);

		toolBarView.add(btnRotationY);
		btnRotationY.setCommand(cmdRotationY);
		btnRotationY.removeListeners();
		btnRotationY.addActionListener(this);

		toolBarView.add(btnRotationZ);
		btnRotationZ.setCommand(cmdRotationZ);
		btnRotationZ.removeListeners();
		btnRotationZ.addActionListener(this);

		return toolBarView;
	}

	/** Makes the ToolBar 3D Navigation with its components. 
	 * @return toolBar3DNavigation 3D Navigation ToolBar 
	 */
	private JToolBar getToolBar3DNavigation() {
		toolBar3DNavigation.removeAll();
		toolBar3DNavigation.setFloatable(true);

		toolBar3DNavigation.add(btnMove);
		setDimensionButtons(btnMove);
		btnMove.setCommand(setMoveMouseCmd);
		btnMove.removeListeners();
		btnMove.addActionListener(this);

		toolBar3DNavigation.add(btnScale);
		setDimensionButtons(btnScale);
		btnScale.setCommand(setScaleMouseCmd);
		btnScale.removeListeners();
		btnScale.addActionListener(this);

		toolBar3DNavigation.add(btnSpin);
		setDimensionButtons(btnSpin);
		btnSpin.setCommand(setSpinMouseCmd);
		btnSpin.removeListeners();
		btnSpin.addActionListener(this);

		toolBar3DNavigation.add(btnRotation);
		setDimensionButtons(btnRotation);
		btnRotation.setCommand(setRotationMouseCmd);
		btnRotation.removeListeners();
		btnRotation.addActionListener(this);

		return toolBar3DNavigation;
	}

	/** Makes the ToolBar Load Combination with its components. 
	 * @return toolBarLoadCombinations Load Combination ToolBar 
	 */
	private JToolBar getToolBarLoadCombinations() {

		toolBarLoadCombinations.removeAll();
		toolBarLoadCombinations.setFloatable(true);

		toolBarLoadCombinations.add(labelLoadCombination);
		labelLoadCombination.setText("Load Combination: ");

		toolBarLoadCombinations.add(menuBarLoadCombination);
		menuBarLoadCombination.add(menuLoadCombination);
		initMenuLoadCombination();
		menuLoadCombination.setMinimumSize(new Dimension(84, 30));
		menuLoadCombination.setText(learnModel.getFemModel().getLoadCombinationsList().get(0).getLabel());
		this.solution.setLoadCombination(learnModel.getFemModel().getLoadCombination(learnModel.getFemModel().getLoadCombinationsList().get(0).getLabel()));
		femAssembler.addLoading(learnModel.getFemModel().getLoadCombination(femAssembler.getModel().getLoadCombinationsList().get(0).getLabel()));

		toolBarLoadCombinations.add(btnLoadCombination);
		btnLoadCombination.setCommand(loadCombinationCmd);
		btnLoadCombination.removeListeners();
		btnLoadCombination.addActionListener(this);

		return toolBarLoadCombinations;
	}

	/** Makes the ToolBar Equations with its components. 
	 * @return toolBarEquations Equations ToolBar 
	 */
	private JToolBar getToolBarLearn() {
		toolBarLearn.removeAll();
		toolBarLearn.setFloatable(true);

		toolBarLearn.add(btnEquations);
		btnEquations.setCommand(equationsCmd);
		btnEquations.removeListeners();
		btnEquations.addActionListener(this);

		toolBarLearn.add(btnElement);
		btnElement.setCommand(elementCmd);
		btnElement.removeListeners();
		btnElement.addActionListener(this);

		toolBarLearn.add(btnModel);
		btnModel.setCommand(modelCmd);
		btnModel.removeListeners();
		btnModel.addActionListener(this);

		toolBarLearn.add(btnSolution);
		btnSolution.setCommand(solutionCmd);
		btnSolution.removeListeners();
		btnSolution.addActionListener(this);

		toolBarLearn.add(btnReport);
		btnReport.setCommand(reportCmd);
		btnReport.removeListeners();
		btnReport.addActionListener(this);

		toolBarLearn.add(btnHelp);
		btnHelp.setCommand(helpCmd);
		btnHelp.removeListeners();
		btnHelp.addActionListener(this);

		return toolBarLearn;

	}

	/** Makes the ToolBar Equations with its components. 
	 * @return toolBarEquations Equations ToolBar 
	 */
	public JToolBar getToolBarEquations() {
		toolBarEquations.removeAll();
		toolBarEquations.setFloatable(true);

		toolBarEquations.add(btnAutoEquations);
		btnAutoEquations.setCommand(automaticEquationsCmd);
		btnAutoEquations.removeListeners();
		btnAutoEquations.addActionListener(this);

		toolBarEquations.add(btnNBNEquations);
		btnNBNEquations.setCommand(nodeByNodeEquationsCmd);
		btnNBNEquations.removeListeners();
		btnNBNEquations.addActionListener(this);

		return toolBarEquations;
	}

	/** Makes the ToolBar Displacements with its components. 
	 * @return toolBarDisplacements Displacements ToolBar 
	 */
	public JToolBar getToolBarDisplacements() {
		toolBarDisplacements.removeAll();
		toolBarDisplacements.setFloatable(true);

		toolBarDisplacements.add(btnMatricialShape);
		btnMatricialShape.setCommand(matricialShapeCmd);
		btnMatricialShape.removeListeners();
		btnMatricialShape.addActionListener(this);

		toolBarDisplacements.add(btnGetU);
		btnGetU.setCommand(uCmd);
		btnGetU.removeListeners();
		btnGetU.addActionListener(this);

		return toolBarDisplacements;
	}

	/** Makes the ToolBar Strain X Displacements with its components. 
	 * @return toolBarStrainXDisplacements Strain X Displacements ToolBar 
	 */
	public JToolBar getToolBarStrainXDisplacements() {
		toolBarStrainXDisplacements.removeAll();
		toolBarStrainXDisplacements.setFloatable(true);

		toolBarStrainXDisplacements.add(btnBMatrix);
		btnBMatrix.setCommand(bMatrixCmd);
		btnBMatrix.removeListeners();
		btnBMatrix.addActionListener(this);

		toolBarStrainXDisplacements.add(btnGetStrain);
		btnGetStrain.setCommand(strainCmd);
		btnGetStrain.removeListeners();
		btnGetStrain.addActionListener(this);

		return toolBarStrainXDisplacements;
	}

	/** Makes the ToolBar Stress X Strain with its components. 
	 * @return toolBarStressXStrain Stress X Strain ToolBar
	 */
	public JToolBar getToolBarStressXStrain() {
		toolBarStressXStrain.removeAll();
		toolBarStressXStrain.setFloatable(true);

		toolBarStressXStrain.add(btnCMatrix);
		btnCMatrix.setCommand(dMatrixCmd);
		btnCMatrix.removeListeners();
		btnCMatrix.addActionListener(this);

		toolBarStressXStrain.add(btnGetStress);
		btnGetStress.setCommand(stressCmd);
		btnGetStress.removeListeners();
		btnGetStress.addActionListener(this);

		return toolBarStressXStrain;
	}

	/** Makes the ToolBar Element Equilibrium with its components. 
	 * @return toolBarElementEquilibrium Element Equilibrium ToolBar 
	 */
	public JToolBar getToolBarElementEquilibrium() {
		toolBarElementEquilibrium.removeAll();
		toolBarElementEquilibrium.setFloatable(true);

		toolBarElementEquilibrium.add(btnCompleteStiffness);
		btnCompleteStiffness.setCommand(elementCompleteStiffnessCmd);
		btnCompleteStiffness.removeListeners();
		btnCompleteStiffness.addActionListener(this);

		toolBarElementEquilibrium.add(btnReducedStiffness);
		btnReducedStiffness.setCommand(elementReducedStiffnessCmd);
		btnReducedStiffness.removeListeners();
		btnReducedStiffness.addActionListener(this);

		toolBarElementEquilibrium.add(btnCompleteEquivalentNodalForces);
		btnCompleteEquivalentNodalForces.setCommand(elementCompleteEquivalentNodalForcesCmd);
		btnCompleteEquivalentNodalForces.removeListeners();
		btnCompleteEquivalentNodalForces.addActionListener(this);

		toolBarElementEquilibrium.add(btnReducedEquivalentNodalForces);
		btnReducedEquivalentNodalForces.setCommand(elementReducedEquivalentNodalForcesCmd);
		btnReducedEquivalentNodalForces.removeListeners();
		btnReducedEquivalentNodalForces.addActionListener(this);

		toolBarElementEquilibrium.add(btnCompleteNodalForces);
		btnCompleteNodalForces.setCommand(elementCompleteNodalForcesCmd);
		btnCompleteNodalForces.removeListeners();
		btnCompleteNodalForces.addActionListener(this);

		toolBarElementEquilibrium.add(btnReducedNodalForces);
		btnReducedNodalForces.setCommand(elementReducedNodalForcesCmd);
		btnReducedNodalForces.removeListeners();
		btnReducedNodalForces.addActionListener(this);
		
		toolBarElementEquilibrium.add(btnElementEquilibrium);
		btnElementEquilibrium.setCommand(elementEquilibriumCmd);
		btnElementEquilibrium.removeListeners();
		btnElementEquilibrium.addActionListener(this);

		return toolBarElementEquilibrium;
	}
	
	/** Makes the ToolBar Element Local Equilibrium with its components. 
	 * @return toolBarElementLocalEquilibrium Element Local Equilibrium ToolBar 
	 */
	public JToolBar getToolBarElementLocalEquilibrium() {
		toolBarElementLocalEquilibrium.removeAll();
		toolBarElementLocalEquilibrium.setFloatable(true);
		
		toolBarElementLocalEquilibrium.add(btnGetTransformationMatrix);
		btnGetTransformationMatrix.setCommand(elementTransformationMatrixCmd);
		btnGetTransformationMatrix.removeListeners();
		btnGetTransformationMatrix.addActionListener(this);
		
		toolBarElementLocalEquilibrium.add(btnLocalCompleteEquivalentNodalForces);
		btnLocalCompleteEquivalentNodalForces.setCommand(elementLocalCompleteEquivalentNodalForcesCmd);
		btnLocalCompleteEquivalentNodalForces.removeListeners();
		btnLocalCompleteEquivalentNodalForces.addActionListener(this);
		
		toolBarElementLocalEquilibrium.add(btnLocalCompleteNodalForces);
		btnLocalCompleteNodalForces.setCommand(elementLocalCompleteNodalForcesCmd);
		btnLocalCompleteNodalForces.removeListeners();
		btnLocalCompleteNodalForces.addActionListener(this);
		
		toolBarElementLocalEquilibrium.add(btnLocalDisplacements);
		btnLocalDisplacements.setCommand(elementLocalDisplacementsCmd);
		btnLocalDisplacements.removeListeners();
		btnLocalDisplacements.addActionListener(this);
		
		toolBarElementLocalEquilibrium.add(btnLocalStiffness);
		btnLocalStiffness.setCommand(elementLocalStiffnessCmd);
		btnLocalStiffness.removeListeners();
		btnLocalStiffness.addActionListener(this);
		
		toolBarElementLocalEquilibrium.add(btnLocalEquilibrium);
		btnLocalEquilibrium.setCommand(elementLocalEquilibriumCmd);
		btnLocalEquilibrium.removeListeners();
		btnLocalEquilibrium.addActionListener(this);

		return toolBarElementLocalEquilibrium;
	}

	/** Makes the ToolBar Model Equilibrium with its components. 
	 * @return toolBarModelEquilibrium Model Equilibrium ToolBar 
	 */
	public JToolBar getToolBarModelEquilibrium() {
		toolBarModelEquilibrium.removeAll();
		toolBarModelEquilibrium.setFloatable(true);

		toolBarModelEquilibrium.add(btnModelStiffness);
		btnModelStiffness.setCommand(modelCompleteStiffnessCmd);
		btnModelStiffness.removeListeners();
		btnModelStiffness.addActionListener(this);

		toolBarModelEquilibrium.add(btnModelReducedStiffness);
		btnModelReducedStiffness.setCommand(modelReducedStiffnessCmd);
		btnModelReducedStiffness.removeListeners();
		btnModelReducedStiffness.addActionListener(this);

		toolBarModelEquilibrium.add(btnModelForces);
		btnModelForces.setCommand(modelCompleteForcesCmd);
		btnModelForces.removeListeners();
		btnModelForces.addActionListener(this);

		toolBarModelEquilibrium.add(btnModelReducedForces);
		btnModelReducedForces.setCommand(modelReducedForcesCmd);
		btnModelReducedForces.removeListeners();
		btnModelReducedForces.addActionListener(this);

		toolBarModelEquilibrium.add(btnModelNodalForces);
		btnModelNodalForces.setCommand(modelCompleteNodalForcesCmd);
		btnModelNodalForces.removeListeners();
		btnModelNodalForces.addActionListener(this);

		toolBarModelEquilibrium.add(btnModelReducedNodalForces);
		btnModelReducedNodalForces.setCommand(modelReducedNodalForcesCmd);
		btnModelReducedNodalForces.removeListeners();
		btnModelReducedNodalForces.addActionListener(this);

		toolBarModelEquilibrium.add(btnModelEquilibriumFull);
		btnModelEquilibriumFull.setCommand(modelEquilibriumFullCmd);
		btnModelEquilibriumFull.removeListeners();
		btnModelEquilibriumFull.addActionListener(this);
		
		toolBarModelEquilibrium.add(btnModelEquilibriumRed);
		btnModelEquilibriumRed.setCommand(modelEquilibriumRedCmd);
		btnModelEquilibriumRed.removeListeners();
		btnModelEquilibriumRed.addActionListener(this);
		
		toolBarModelEquilibrium.add(btnModelEquilibrium);
		btnModelEquilibrium.setCommand(modelEquilibriumCmd);
		btnModelEquilibrium.removeListeners();
		btnModelEquilibrium.addActionListener(this);
		
		return toolBarModelEquilibrium;
	}

	/** Makes the ToolBar Element Solution with its components. 
	 * @return toolBarElementSolution Element Solution ToolBar 
	 */
	public JToolBar getToolBarElementSolution() {
		toolBarElementSolution.removeAll();
		toolBarModelEquilibrium.setFloatable(true);

		toolBarElementSolution.add(btnGetU);
		btnGetU.setCommand(uCmd);
		btnGetU.removeListeners();
		btnGetU.addActionListener(this);

		toolBarElementSolution.add(btnGetStrain);
		btnGetStrain.setCommand(strainCmd);
		btnGetStrain.removeListeners();
		btnGetStrain.addActionListener(this);

		toolBarElementSolution.add(btnGetStress);
		btnGetStress.setCommand(stressCmd);
		btnGetStress.removeListeners();
		btnGetStress.addActionListener(this);

		toolBarElementSolution.add(btnElementEquilibrium);
		btnElementEquilibrium.setCommand(elementEquilibriumCmd);
		btnElementEquilibrium.removeListeners();
		btnElementEquilibrium.addActionListener(this);

		return toolBarElementSolution;
	}

	/** Makes the ToolBar Model Solution with its components. 
	 * @return toolBarModelSolution Model Solution ToolBar 
	 */
	public JToolBar getToolBarModelSolution() {
		toolBarModelSolution.removeAll();
		toolBarModelSolution.setFloatable(true);

		toolBarModelSolution.add(btnModelEquilibrium);
		btnModelEquilibrium.setCommand(modelEquilibriumCmd);
		btnModelEquilibrium.removeListeners();
		btnModelEquilibrium.addActionListener(this);

		return toolBarModelSolution;
	}

	/**
	 * The method initialize the menu load combination.
	 */
	private void initMenuLoadCombination() {
		menuLoadCombination.removeAll();
		for (int i = 0; i < learnModel.getFemModel().getLoadCombinationsList().size(); i++) {
			JMenuItem menuItemLoadCombination = new JMenuItem(learnModel.getFemModel().getLoadCombinationsList().get(i).getLabel());
			menuItemLoadCombination.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					solution.setLoadCombination(learnModel.getFemModel().getLoadCombination(((JMenuItem) e.getSource()).getText()));
					femAssembler.addLoading(learnModel.getFemModel().getLoadCombination(((JMenuItem) e.getSource()).getText()));
					menuLoadCombination.setText(((JMenuItem) e.getSource()).getText());
					setSolved(false);
					view.getController().compose();
					view.getDrawingArea().repaint();
				}
			});
			menuLoadCombination.add(menuItemLoadCombination);
		}
	}

	/**
	 * Return the angle increment.
	 * @return angIncrField.getValue() The angle increment
	 */
	public double getAngIncr() {
		return angIncrField.getValue();
	}
	
	/**
	 * Return the solution.
	 * @return solution The solution
	 */
	public Solution getSolution() {
		return solution;
	}

	/** Updates the status for the itemMenu Undo/Redo. */
	public void setStateUndoRedo() {

	}

	/**
	 * Set the list of north tool bars.
	 * @param tbs The list of north tool bars.
	 */
	public void setNorthToolBarList(JToolBar tbs) {
		this.tbsNorth.add(tbs);
	}

	/**
	 * Set the list of west tool bars.
	 * @param tbs The list of west tool bars.
	 */
	public void setWestToolBarList(JToolBar tbs) {
		this.tbsWest.add(tbs);
	}

	/**
	 * Set the list of east tool bars.
	 * @param tbs The list of east tool bars.
	 */
	public void setEastToolBarList(JToolBar tbs) {
		this.tbsEast.add(tbs);
	}

	/**
	 * The method removes all north tool bars.
	 */
	public void clearNorthToolBarList() {
		this.tbsNorth.clear();
	}

	/**
	 * The method removes all west tool bars.
	 */
	public void clearWestToolBarList() {
		this.tbsWest.clear();
	}

	/**
	 * The method removes all east tool bars.
	 */
	public void clearEastToolBarList() {
		this.tbsEast.clear();
	}

	/**
	 * Return if the model is saved.
	 * @return isSaved 
	 */
	public boolean isSaved() {
		return isSaved;
	}

	/**
	 * Set if the model is saved.
	 * @param isSaved The variable if the model is saved
	 */
	public void setSaved(boolean isSaved) {
		this.isSaved = isSaved;
	}

	/**
	 * Return if the model is solved.
	 * @return isSolved
	 */
	public boolean isSolved() {
		return isSolved;
	}

	/**
	 * Set if the model is solved.
	 * @param isSolved The variable if the model is solved
	 */
	public void setSolved(boolean isSolved) {
		if (isSolved) {
			btnSolution.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Solved.gif")));
		} else {
			btnSolution.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Solve16.gif")));
		}
		this.isSolved = isSolved;
	}

	/**
	 * The method solves the problem.
	 */
	public void solveProblem() {
		this.solutionCmd.execute();
	}

	/**
	 * Return the learnModel.
	 * @return learnModel
	 */
	public LearnModel getLearnModel() {
		return learnModel;
	}

	/**
	 * Set the LearnModel.
	 * @param learnModel The learnModel
	 */
	public void setLearnModel(LearnModel learnModel) {
		this.learnModel = learnModel;
	}
	
	/**
	 * Return the femAssembler.
	 * @return femAssembler
	 */
	public FemAssembler getFemAssembler() {
		return femAssembler;
	}
	
	/**
	 * Return the btnEquations.
	 * @return btnEquations
	 */
	public static CmdButton getBtnEquations() {
		return btnEquations;
	}
	
	/**
	 * Return the btnElement.
	 * @return btnElement
	 */
	public static CmdButton getBtnElement() {
		return btnElement;
	}
	
	/**
	 * Return the btnModel.
	 * @return btnModel
	 */
	public static CmdButton getBtnModel() {
		return btnModel;
	}
	
	/**
	 * Return the btnSolution.
	 * @return btnSolution
	 */
	public static CmdButton getBtnSolution() {
		return btnSolution;
	}
	
	/**
	 * Return the btnAddPoints.
	 * @return btnAddPoints
	 */
	public static CmdButton getBtnAddPoints() {
		return btnAddPoints;
	}
	
	/**
	 * Return the btnAddBarPoints.
	 * @return btnAddBarPoints
	 */
	public static CmdButton getBtnAddBarPoints() {
		return btnAddBarPoints;
	}
	
	/**
	 * Return the btnSelectPoints.
	 * @return btnSelectPoints
	 */
	public static CmdButton getBtnSelectPoints() {
		return btnSelectPoints;
	}
	
	/**
	 * Return the btnSelectElements.
	 * @return btnSelectElements
	 */
	public static CmdButton getBtnSelectElements() {
		return btnSelectElements;
	}
	
	/**
	 * Return the btnNaturalCoords.
	 * @return btnNaturalCoords
	 */
	public static CmdButton getBtnNaturalCoords() {
		return btnNaturalCoords;
	}
	
	/**
	 * Return the isNaturalCoordsOn.
	 * @return isNaturalCoordsOn
	 */
	public boolean isNaturalCoordsOn() {
		return isNaturalCoordsOn;
	}

	/**
	 * Set the isNaturalCoordsOn.
	 * @param isNaturalCoordsOn The isNaturalCoordsOn
	 */
	public void setNaturalCoordsOn(boolean isNaturalCoordsOn) {
		this.isNaturalCoordsOn = isNaturalCoordsOn;
	}
	
	/**
	 * Set the btnSolution.
	 * @return btnSolution
	 */
	public static CmdButton getbtnSolution() {
		return btnSolution;
	}
	
	/**
	 * This class sets the necessary things to change between one or more Intenalframe.
	 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
	 * @since January 2008
	 */	
	class IntFrameListner implements InternalFrameListener {

		private boolean firstTime = true;
		private double angIncrFieldLst;
		private boolean isSolvedLst;
		private String loadSelected;

		/** {@inheritDoc} */
		public void internalFrameActivated(InternalFrameEvent e) {
			getOwner().getDesktop().setSelectedFrame(e.getInternalFrame());
			if (firstTime) {
				firstTime = false;
			} else {
				angIncrField.setValue(angIncrFieldLst);
				setSolved(isSolvedLst);
				initMenuLoadCombination();
				menuLoadCombination.setText(loadSelected);
			}
		}

		/** {@inheritDoc} */
		public void internalFrameClosed(InternalFrameEvent e) {
		}

		/** {@inheritDoc} */
		public void internalFrameClosing(InternalFrameEvent e) {
		}

		/** {@inheritDoc} */
		public void internalFrameDeactivated(InternalFrameEvent e) {
			angIncrFieldLst = angIncrField.getValue();
			isSolvedLst = isSolved;
			loadSelected = menuLoadCombination.getText();
		}

		/** {@inheritDoc} */
		public void internalFrameDeiconified(InternalFrameEvent e) {
		}

		/** {@inheritDoc} */
		public void internalFrameIconified(InternalFrameEvent e) {
		}

		/** {@inheritDoc} */
		public void internalFrameOpened(InternalFrameEvent e) {
		}
	}
}
