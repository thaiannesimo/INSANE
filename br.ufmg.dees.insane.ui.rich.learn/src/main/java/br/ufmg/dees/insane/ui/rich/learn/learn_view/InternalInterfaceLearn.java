package br.ufmg.dees.insane.ui.rich.learn.learn_view;


import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.command.FitCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.SetScaleMouseCommand;
import br.ufmg.dees.insane.commons.command.SetSpinMouseCommand;
import br.ufmg.dees.insane.commons.command.SetWheelMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.ZoomInCommand;
import br.ufmg.dees.insane.commons.command.ZoomOutCommand;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.ElementsComposer;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.NodesComposer;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.RestraintsComposer;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.displacements_command.SetMatricialShapeCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.displacements_command.SetUCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.element_command.SetElementCompleteForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.element_command.SetElementCompleteStiffnessCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.element_command.SetElementEquilibriumCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.element_command.SetElementReducedForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.element_command.SetElementReducedStiffnessCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.equations_command.AutomaticEquationsCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.equations_command.SetNodeByNodeEquationsCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.equations_command.SetShowSelectedEquationsCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.model_command.ModelCompleteForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.model_command.ModelCompleteNodalForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.model_command.ModelCompleteStiffnessCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.model_command.ModelEquilibriumCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.model_command.ModelReducedForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.model_command.ModelReducedNodalForcesCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.model_command.ModelReducedStiffnessCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.strain_command.SetBMatrixCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.strain_command.SetStrainCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.stress_command.SetDMatrixCommand;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.stress_command.SetStressCommand;

// ****************************************************************************
/**
 * This class makes an Intenalframe for a Desktop
 * @author Fern�ndez, Luiz
 * @since june 2007
 */
public class InternalInterfaceLearn extends InsaneInternalInterface {

	private static final long serialVersionUID = 1L;

	private LearnView view = new LearnView(this);
	private InsaneProperties properties = new InsaneProperties();
	private JPanel drawArea = new JPanel();
	private Assembler assembler;
		
	
	private Command automaticEquationsCmd = new AutomaticEquationsCommand(this);
	private Command setShowSelectedEquationsCmd = new SetShowSelectedEquationsCommand(this);
	private Command setNodeByNodeEquationsCmd = new SetNodeByNodeEquationsCommand(this);
	
	private Command setMatricialShapeCmd = new SetMatricialShapeCommand(this);
	private Command setUCmd = new SetUCommand(this);
	
	private Command setBMatrixCmd = new SetBMatrixCommand(this);
	private Command setStrainCmd = new SetStrainCommand(this);
	
	private Command setDMatrixCmd = new SetDMatrixCommand(this);
	private Command setStressCmd = new SetStressCommand(this);
	
	private Command setElementEquilibriumCmd = new SetElementEquilibriumCommand(this);
	private Command setElementCompleteStiffnessCmd = new SetElementCompleteStiffnessCommand(this);
	private Command setElementReducedStiffnessCmd = new SetElementReducedStiffnessCommand(this);
	private Command setElementCompleteForcesCmd = new SetElementCompleteForcesCommand(this);
	private Command setElementReducedForcesCmd = new SetElementReducedForcesCommand(this);
	
	private Command modelEquilibriumCmd = new ModelEquilibriumCommand(this);
	private Command modelCompleteStiffnessCmd = new ModelCompleteStiffnessCommand(this);
	private Command modelReducedStiffnessCmd = new ModelReducedStiffnessCommand(this);
	private Command modelCompleteForcesCmd = new ModelCompleteForcesCommand(this);
	private Command modelReducedForcesCmd = new ModelReducedForcesCommand(this);
	private Command modelCompleteNodalForcesCmd = new ModelCompleteNodalForcesCommand(this);
	private Command modelReducedNodalForcesCmd = new ModelReducedNodalForcesCommand(this);
	
	private Command setScaleMouseCmd = new SetScaleMouseCommand(this);
	private Command setRotationMouseCmd = new SetRotationMouseCommand(this);
	private Command setSpinMouseCmd = new SetSpinMouseCommand(this);
	private Command setMoveMouseCmd = new SetMoveMouseCommand(this);
	private Command fitCmd = new FitCommand(this);
	private Command zoomInCmd = new ZoomInCommand(this);
	private Command zoomOutCmd = new ZoomOutCommand(this);
	
// ****************************************************************************
//  								Menus
// ****************************************************************************	
	
	
	private static JMenu menuEdit = new JMenu();
		private static CmdMenu itemUndo = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
		private static CmdMenu itemRedo = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
		private static CmdMenu itemCut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
		private static CmdMenu itemCopy = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
		private static CmdMenu itemPaste = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
	    private static CmdMenu itemSelectAll = new CmdMenu();
	    private static CmdMenu itemDelete = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));

	    
	private static JMenu menuView = new JMenu();
	    private static CmdMenu itemWindow = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	    private static CmdMenu itemZoomIn = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	    private static CmdMenu itemZoomOut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	    private static CmdMenu itemExtents = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	    private static CmdMenu itemAll = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	    private static CmdMenu itemLastZoom = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	    private static CmdMenu itemRedraw = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	
		
	private static JMenu menuSettings = new JMenu();
	    private static CmdMenu itemSettings = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Settings16.gif")));
	    private static CmdMenu itemGenSettings = new CmdMenu();
	    private static CmdMenu itemLimSettings = new CmdMenu();
	    private static CmdMenu itemGridSettings = new CmdMenu();
	    private static CmdMenu itemScaSettings = new CmdMenu();
		
		
	private static JMenu menuInteractiveProc = new JMenu();
	
	
	private static JMenu menuEquations = new JMenu();
		private static CmdMenu itemAutoEquations = new CmdMenu();
		private static CmdMenu itemShowSelEquations = new CmdMenu();
		private static CmdMenu itemNBNEquations = new CmdMenu();
		private static CmdMenu itemEquationsHelp = new CmdMenu();
	
	
	private static JMenu menuDisplacements = new JMenu();
		private static CmdMenu itemMatricialShape = new CmdMenu();
		private static CmdMenu itemGetU = new CmdMenu();
		private static CmdMenu itemDisplacementsHelp = new CmdMenu();
	
	
	private static JMenu menuStrainXDisplacements = new JMenu();
		private static CmdMenu itemBMatrix = new CmdMenu();
		private static CmdMenu itemGetStrain = new CmdMenu();
		private static CmdMenu itemStrainXDisplacementsHelp = new CmdMenu();
	
	
	private static JMenu menuStressXStrain = new JMenu();
		private static CmdMenu itemCMatrix = new CmdMenu();
		private static CmdMenu itemGetStress = new CmdMenu();
		private static CmdMenu itemStressXStrainHelp = new CmdMenu();
	
	
	private static JMenu menuElementEquilibrium = new JMenu();
		private static CmdMenu itemElementEquilibrium = new CmdMenu();
		private static CmdMenu itemCompleteStiffness = new CmdMenu();
		private static CmdMenu itemReducedStiffness = new CmdMenu();
		private static CmdMenu itemCompleteForces = new CmdMenu();
		private static CmdMenu itemReducedForces = new CmdMenu();
		private static CmdMenu itemElementEquilibriumHelp = new CmdMenu();

		
	private static JMenu menuModelEquilibrium = new JMenu();
		private static CmdMenu itemModelStiffness = new CmdMenu();
		private static CmdMenu itemModelReducedStiffness = new CmdMenu();
		private static CmdMenu itemModelForces = new CmdMenu();
		private static CmdMenu itemModelReducedForces = new CmdMenu();
		private static CmdMenu itemModelNodalForces = new CmdMenu();
		private static CmdMenu itemModelReducedNodalForces = new CmdMenu();
		private static CmdMenu itemModelEquilibrium = new CmdMenu();
		private static CmdMenu itemModelEquilibriumHelp = new CmdMenu();
	
	
	private static JMenu menuModelSolution = new JMenu();
		private static CmdMenu itemGetSolution = new CmdMenu();
		private static CmdMenu itemModelSolutionHelp = new CmdMenu();
	
	
	private static JMenu menuElementSolution = new JMenu();
		private static CmdMenu itemElementStress = new CmdMenu();
		private static CmdMenu itemElementStrain = new CmdMenu();
		private static CmdMenu itemElementDisplacements = new CmdMenu();
		private static CmdMenu itemElementSolutionHelp = new CmdMenu();
	

// ****************************************************************************
//								ToolBars 
// ****************************************************************************	

		
	private static JToolBar toolBarFile = new JToolBar();
		private static CmdButton btnOpen = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
		private static CmdButton btnSave = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
		private static CmdButton btnSaveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
		private static CmdButton btnPrint = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Print16.gif")));
	
		
	private static JToolBar toolBarZoom = new JToolBar();
		private static CmdButton btnRedraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
		private static CmdButton btnFit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
		private static CmdButton btnZoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
		private static CmdButton btnZoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
		private static CmdButton btnZoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
		private static CmdButton btnZoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
		private static CmdButton btnZoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	
		
	private static JToolBar toolBarEdit = new JToolBar();
		private static CmdButton btnUndo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
		private static CmdButton btnRedo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
		private static CmdButton btnCut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
		private static CmdButton btnCopy = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
		private static CmdButton btnPaste = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
		private static CmdButton btnDelete = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
		
		
	private static JToolBar toolBar3DNavigation = new JToolBar();	
		private static CmdButton btnMove = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveIco16.gif")));
		private static CmdButton btnScale = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
		private static CmdButton btnSpin = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
		private static CmdButton btnRotation = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));	
		
	private static JToolBar toolBarEquations = new JToolBar();
		private static CmdButton btnAutoEquations = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Eq11.gif")));
		private static CmdButton btnShowSelEquations = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/EqSel.gif")));
		private static CmdButton btnNBNEquations = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/EqNo.gif")));
		private static CmdButton btnEquationsHelp = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));

	
	private static JToolBar toolBarDisplacements = new JToolBar();
		private static CmdButton btnMatricialShape = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Form.gif")));
		private static CmdButton btnGetU = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FormElement.gif")));
		private static CmdButton btnDisplacementsHelp = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
	
	
	private static JToolBar toolBarStrainXDisplacements = new JToolBar();
		private static CmdButton btnBMatrix = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Deform.gif")));
		private static CmdButton btnGetStrain = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stress.gif")));
		private static CmdButton btnStrainXDisplacementsHelp = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
	
		
	private static JToolBar toolBarStressXStrain = new JToolBar();
		private static CmdButton btnCMatrix = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stress2.gif")));
		private static CmdButton btnGetStress = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stress2.gif")));
		private static CmdButton btnStressXStrainHelp = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
	
	
	private static JToolBar toolBarElementEquilibrium = new JToolBar();
		private static CmdButton btnElementEquilibrium = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Equil.gif")));
		private static CmdButton btnCompleteStiffness = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stifiness.gif")));
		private static CmdButton btnReducedStiffness = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/StifinessRed.gif")));
		private static CmdButton btnCompleteForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Forc.gif")));
		private static CmdButton btnReducedForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ForcRed.gif")));
		private static CmdButton btnElementEquilibriumHelp = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
	

	private static JToolBar toolBarModelEquilibrium = new JToolBar();
		private static CmdButton btnModelEquilibrium = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/EquilM1.gif")));
		private static CmdButton btnModelStiffness = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/StifinessM1.gif")));
		private static CmdButton btnModelReducedStiffness = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/StifinessRedM1.gif")));
		private static CmdButton btnModelForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ForcM1.gif")));
		private static CmdButton btnModelReducedForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ForcRedM1.gif")));
		private static CmdButton btnModelNodalForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodalforcM1.gif")));
		private static CmdButton btnModelReducedNodalForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodalforcredM1.gif")));
		private static CmdButton btnModelEquilibriumHelp = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
	
		
	private static JToolBar toolBarModelSolution = new JToolBar();
		private static CmdButton btnGetSolution = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Solve16.gif")));
		private static CmdButton btnModelSolutionHelp = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
		
		
	private static JToolBar toolBarElementSolution = new JToolBar();
		private static CmdButton btnElementStress = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CheckData16.gif")));
		private static CmdButton btnElementStrain = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CheckData16.gif")));
		private static CmdButton btnElementDisplacements = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CheckData16.gif")));
		private static CmdButton btnElementSolutionHelp = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
		
	
// ****************************************************************************

	/**
	 * The Constructor: construct this internal inteface
	 */
	public InternalInterfaceLearn()	
	{
		try{
			init();
		}catch(Exception e) {
			e.printStackTrace();
		}
	}

// ****************************************************************************

	/**
	 *  It's called by the constructor.
	 *  Sets Panels, components and provides a window listener.
	 */
	private void init() throws Exception 
	{
		this.setTitle("INSANE LEARN " + this.getProperties().getVersion());
		this.setFonts();
		this.setSize(new Dimension(800,640));
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.getView().getDrawingArea().setSize(this.getSize());
		this.getView().getDrawingArea().setPreferredSize(this.getSize());
		this.getView().getDrawingArea().setMaximumSize(this.getSize());
		this.getView().getDrawingArea().setMinimumSize(this.getSize());
		this.getView().getDrawingArea().setSize(this.getSize());

		this.drawArea.setLayout(new BorderLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
		this.drawArea.add(this.view.getDrawingArea(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);
		this.setInitialInterface();
	}

//	 ****************************************************************************

	/** Sets the initial Interface. */
	public void setInitialInterface() 
	{
		((LearnViewState)this.view.getViewState()).setDistort(true);
		(this.view).getDrawingArea().setDistort(true);
		((LearnView)this.view).getDrawingArea().setRepainting(true);
		((LearnView)this.view).getDrawingArea().repaint();
		drawArea.removeAll();
		drawArea.add(((LearnView)this.view).getDrawingArea(), BorderLayout.CENTER);
		((LearnView)this.view).getDrawingArea().removeAllCommands();
		((LearnView)this.view).getDrawingArea().setCursor();
		drawArea.repaint();
		drawArea.updateUI(); 
		this.repaint();
	}

// ****************************************************************************

	@Override
	public int getModule() 
	{
		return InsaneConstants.MODULE_PROCESSOR;
	}

// ****************************************************************************
	
	public void setModel(){
	} 
	
	/** Sets the Model.
	 *  @param mdl The Model to be set.
	 */
	public void setAssembler(Assembler a) 
	{
		this.assembler = a;
		LearnController controller = (LearnController)this.view.getController();
		controller.setAssembler(a);
		controller.setView(this.view);
		
		RestraintsComposer restraintsComposer = new RestraintsComposer(this.view,this.assembler);
		controller.addComposer(restraintsComposer);
		ElementsComposer elementsComposer = new ElementsComposer(this.view,this.assembler);
		controller.addComposer(elementsComposer);
		NodesComposer nodesComposer = new NodesComposer(this.view,this.assembler);
		controller.addComposer(nodesComposer);
		
		((LearnView)this.view).getDrawingArea().setZoom(((LearnViewState)this.view.getViewState()).getLimits());
		((LearnView)this.view).getDrawingArea().setPrecision(((LearnViewState)this.view.getViewState()).getPrecision());
		((LearnView)this.view).getDrawingArea().setSnap(false);
		
		((LearnView)this.view).getDrawingArea().setClickedCommand(new DoesNothingCommand());
		((LearnView)this.view).getDrawingArea().setWheelCommand(new ZoomWheelCommand(this));
		((LearnView)this.view).getDrawingArea().setMouseWheelDraggedCmd(new SetWheelMoveMouseCommand(this));
		
		((LearnView)this.view).getDrawingArea().setGridColor(((LearnViewState)this.view.getViewState()).gridColor);
		((LearnView)this.view).getDrawingArea().setGrid(((ViewState)this.view.getViewState()).isGridOn());
		((LearnView)this.view).getDrawingArea().setGridIncs(((LearnViewState)this.view.getViewState()).getGridXInc(),((LearnViewState)this.view.getViewState()).getGridYInc());
		((LearnView)this.view).getDrawingArea().setBackground(((LearnViewState)this.view.getViewState()).bgcolor);
		this.getView().getViewState().setDistort(false);
		this.getView().getDrawingArea().setDistort(false);
		this.view.getController().compose();
		this.view.getController().fit();
	}

// ****************************************************************************

		public void setAllLabels(Locale currentLocale) 
		{
			ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", currentLocale);
			
			menuEdit.setText(bundle.getString("uiMenuEdit"));
			itemUndo.setText(bundle.getString("uiItemUndo"));
			itemRedo.setText(bundle.getString("uiItemRedo"));
			itemCut.setText(bundle.getString("uiItemCut"));
			itemCopy.setText(bundle.getString("uiItemCopy"));
			itemPaste.setText(bundle.getString("uiItemPaste"));
			itemSelectAll.setText(bundle.getString("uiItemSelectAll"));
			itemDelete.setText(bundle.getString("uiItemDelete"));
			
		    menuView.setText(bundle.getString("uiMenuView"));
		    itemWindow.setText(bundle.getString("uiItemWindow"));
		    itemZoomIn.setText(bundle.getString("uiItemZoomIn"));
		    itemZoomOut.setText(bundle.getString("uiItemZoomOut"));
		    itemExtents.setText(bundle.getString("uiItemExtents"));
		    itemAll.setText(bundle.getString("uiItemAll"));
		    itemLastZoom.setText(bundle.getString("uiItemLastZoom"));
		    itemRedraw.setText(bundle.getString("uiItemRedraw"));
		    
		    menuSettings.setText(bundle.getString("uiMenuSettings"));
		    itemSettings.setText(bundle.getString("uiItemSettings"));
		    itemGenSettings.setText(bundle.getString("uiItemGenSettings"));
		    itemLimSettings.setText(bundle.getString("uiItemLimSettings"));
		    itemGridSettings.setText(bundle.getString("uiItemGridSettings"));
		    itemScaSettings.setText(bundle.getString("uiItemScaSettings"));
			
		    menuInteractiveProc.setText(bundle.getString("uiMenuInteractiveProc"));
		    
		    menuEquations.setText(bundle.getString("uiMenuEquations"));
		    itemAutoEquations.setText(bundle.getString("uiItemAutoEquations"));
		    itemShowSelEquations.setText(bundle.getString("uiItemShowSelEquations"));
		    itemNBNEquations.setText(bundle.getString("uiItemNBNEquations"));
		    itemEquationsHelp.setText(bundle.getString("uiItemEquationsHelp"));
		    
		    menuDisplacements.setText(bundle.getString("uiMenuDisplacements"));
		    itemMatricialShape.setText(bundle.getString("uiItemMatricialShape"));
		    itemGetU.setText(bundle.getString("uiItemGetU"));
		    itemDisplacementsHelp.setText(bundle.getString("uiItemDisplacementsHelp"));
		    
		    menuStrainXDisplacements.setText(bundle.getString("uiMenuStrainXDisplacements"));
		    itemBMatrix.setText(bundle.getString("uiItemBMatrix"));
		    itemGetStrain.setText(bundle.getString("uiItemGetStrain"));
		    itemStrainXDisplacementsHelp.setText(bundle.getString("uiItemStrainXDisplacementsHelp"));
		    
		    menuStressXStrain.setText(bundle.getString("uiMenuStressXStrain"));
		    itemCMatrix.setText(bundle.getString("uiItemCMatrix"));
		    itemGetStress.setText(bundle.getString("uiItemGetStress"));
		    itemStressXStrainHelp.setText(bundle.getString("uiItemStressXStrainHelp"));
		    
		    menuElementEquilibrium.setText(bundle.getString("uiMenuElementEquilibrium"));
		    itemElementEquilibrium.setText(bundle.getString("uiItemElementEquilibrium"));
		    itemCompleteStiffness.setText(bundle.getString("uiItemCompleteStiffness"));
		    itemReducedStiffness.setText(bundle.getString("uiItemReducedStiffness"));
		    itemCompleteForces.setText(bundle.getString("uiItemCompleteForces"));
		    itemReducedForces.setText(bundle.getString("uiItemReducedForces"));
		    itemElementEquilibriumHelp.setText(bundle.getString("uiItemElementEquilibriumHelp"));
		    
		    menuModelEquilibrium.setText(bundle.getString("uiMenuModelEquilibrium"));
		    itemModelEquilibrium.setText(bundle.getString("uiItemModelEquilibrium"));
		    itemModelStiffness.setText(bundle.getString("uiItemModelStiffness"));
		    itemModelReducedStiffness.setText(bundle.getString("uiItemModelReducedStiffness"));
		    itemModelForces.setText(bundle.getString("uiItemModelForces"));
		    itemModelReducedForces.setText(bundle.getString("uiItemModelReducedForces"));
		    itemModelNodalForces.setText(bundle.getString("uiItemModelNodalForces"));
		    itemModelReducedNodalForces.setText(bundle.getString("uiItemModelReducedNodalForces"));
		    itemModelEquilibriumHelp.setText(bundle.getString("uiItemModelEquilibriumHelp"));
		    
		    menuModelSolution.setText(bundle.getString("uiMenuModelSolution"));
		    itemGetSolution.setText(bundle.getString("uiItemGetSolution"));
		    itemModelSolutionHelp.setText(bundle.getString("uiItemModelSolutionHelp"));
		    
		    menuElementSolution.setText(bundle.getString("uiMenuElementSolution"));
		    itemElementStress.setText(bundle.getString("uiItemElementStress"));
		    itemElementStrain.setText(bundle.getString("uiItemElementStrain"));
		    itemElementDisplacements.setText(bundle.getString("uiItemElementDisplacements"));
		    itemElementSolutionHelp.setText(bundle.getString("uiItemElementSolutionHelp"));
		    
		    toolBarFile.setName(bundle.getString("uiFileToolBar"));
		    btnOpen.setToolTipText(bundle.getString("uiBtnOpen"));
		    btnSave.setToolTipText(bundle.getString("uiBtnSave"));
		    btnSaveAs.setToolTipText(bundle.getString("uiBtnSaveAs"));
		    btnPrint.setToolTipText(bundle.getString("uiBtnPrint"));
		    		    
		    toolBarEdit.setName(bundle.getString("uiEditToolBar"));
		    btnUndo.setToolTipText(bundle.getString("uiBtnUndo"));
		    btnRedo.setToolTipText(bundle.getString("uiBtnRedo"));
		    btnCut.setToolTipText(bundle.getString("uiBtnCut"));
		    btnCopy.setToolTipText(bundle.getString("uiBtnCopy"));
		    btnPaste.setToolTipText(bundle.getString("uiBtnPaste"));
		    btnDelete.setToolTipText(bundle.getString("uiBtnDelete"));
		    
		    toolBarZoom.setName(bundle.getString("uiZoomToolBar"));
		    btnZoom.setToolTipText(bundle.getString("uiBtnZoom"));
		    btnZoomIn.setToolTipText(bundle.getString("uiBtnZoomIn"));
		    btnZoomOut.setToolTipText(bundle.getString("uiBtnZoomOut"));
		    btnZoomAll.setToolTipText(bundle.getString("uiBtnZoomAll"));
		    btnFit.setToolTipText(bundle.getString("uiBtnFit"));
		    btnZoomPrevious.setToolTipText(bundle.getString("uiBtnZoomPrevious"));
		    btnRedraw.setToolTipText(bundle.getString("uiBtnRedraw"));
		    
		    toolBarEquations.setName(bundle.getString("uiMenuEquations"));
		    btnAutoEquations.setToolTipText(bundle.getString("uiItemAutoEquations"));
		    btnShowSelEquations.setToolTipText(bundle.getString("uiItemShowSelEquations"));
		    btnNBNEquations.setToolTipText(bundle.getString("uiItemNBNEquations"));
		    btnEquationsHelp.setToolTipText(bundle.getString("uiItemEquationsHelp"));
		    
		    toolBarDisplacements.setName(bundle.getString("uiMenuDisplacements"));
		    btnMatricialShape.setToolTipText(bundle.getString("uiItemMatricialShape"));
		    btnGetU.setToolTipText(bundle.getString("uiItemGetU"));
		    btnDisplacementsHelp.setToolTipText(bundle.getString("uiItemDisplacementsHelp"));
		    
		    toolBarStrainXDisplacements.setName(bundle.getString("uiMenuStrainXDisplacements"));
		    btnBMatrix.setToolTipText(bundle.getString("uiItemBMatrix"));
		    btnGetStrain.setToolTipText(bundle.getString("uiItemGetStrain"));
		    btnStrainXDisplacementsHelp.setToolTipText(bundle.getString("uiItemStrainXDisplacementsHelp"));
		    
		    toolBarStressXStrain.setName(bundle.getString("uiMenuStressXStrain"));
		    btnCMatrix.setToolTipText(bundle.getString("uiItemCMatrix"));
		    btnGetStress.setToolTipText(bundle.getString("uiItemGetStress"));
		    btnStressXStrainHelp.setToolTipText(bundle.getString("uiItemStressXStrainHelp"));
		    
		    toolBarElementEquilibrium.setName(bundle.getString("uiMenuElementEquilibrium"));
		    btnElementEquilibrium.setToolTipText(bundle.getString("uiItemElementEquilibrium"));
		    btnCompleteStiffness.setToolTipText(bundle.getString("uiItemCompleteStiffness"));
		    btnReducedStiffness.setToolTipText(bundle.getString("uiItemReducedStiffness"));
		    btnCompleteForces.setToolTipText(bundle.getString("uiItemCompleteForces"));
		    btnReducedForces.setToolTipText(bundle.getString("uiItemReducedForces"));
		    btnElementEquilibriumHelp.setToolTipText(bundle.getString("uiItemElementEquilibriumHelp"));
		    
		    toolBarModelEquilibrium.setName(bundle.getString("uiMenuModelEquilibrium"));
		    btnModelEquilibrium.setToolTipText(bundle.getString("uiItemModelEquilibrium"));
		    btnModelStiffness.setToolTipText(bundle.getString("uiItemModelStiffness"));
		    btnModelReducedStiffness.setToolTipText(bundle.getString("uiItemModelReducedStiffness"));
		    btnModelForces.setToolTipText(bundle.getString("uiItemModelForces"));
		    btnModelReducedForces.setToolTipText(bundle.getString("uiItemModelReducedForces"));
		    btnModelNodalForces.setToolTipText(bundle.getString("uiItemModelNodalForces"));
		    btnModelReducedNodalForces.setToolTipText(bundle.getString("uiItemModelReducedNodalForces"));
		    btnModelEquilibriumHelp.setToolTipText(bundle.getString("uiItemModelEquilibriumHelp"));
		    
		    toolBarModelSolution.setName(bundle.getString("uiMenuModelSolution"));
		    btnGetSolution.setToolTipText(bundle.getString("uiItemGetSolution"));
		    btnModelSolutionHelp.setToolTipText(bundle.getString("uiItemModelSolutionHelp"));
		
		    toolBarElementSolution.setName(bundle.getString("uiMenuElementSolution"));
		    btnElementStress.setToolTipText(bundle.getString("uiItemElementStress"));
		    btnElementStrain.setToolTipText(bundle.getString("uiItemElementStrain"));
		    btnElementDisplacements.setToolTipText(bundle.getString("uiItemElementDisplacements"));
		    btnElementSolutionHelp.setToolTipText(bundle.getString("uiItemElementSolutionHelp"));
		    
		}
		
// ****************************************************************************

	/** Returns the properties.
	 *@return The properties.
	 */
	public InsaneProperties getProperties() 
	{
		return properties;
	}

// ****************************************************************************

	/** Adds a Command to the undoList.
	 * @param cmd a the desired command
	 **/
	public void addToUndo(Command cmd) 
	{

	}

// ****************************************************************************

	/** Adds a Command to the redoList.
	 * @param cmd a the desired command
	 */
	public void addToRedo(Command cmd) 
	{

	}

// ****************************************************************************

	/** Disables the redo command.*/
	public void nothingToRedo() 
	{

	}

// ****************************************************************************

	/** Disables the undo command.*/
	public void nothingToUndo() 
	{

	}

// ****************************************************************************

	/**
	 * Sets the Status Bar coord text.
	 * @param x The first "X" coordinate.
	 * @param y The second "Y" coordinate.
	 */
	public void setCoord(String x, String y) 
	{
		InsaneInterface owner = ((InsaneInterface)this.getOwner());
		owner.setCoord(x, y, "");
	}

// ****************************************************************************

	/**
	 * Sets the Status Bar message.
	 * @param str The text to be shown
	 */
	public void setMessage(String str) 
	{
		//	this.messageField.setText(str);
	}

// ****************************************************************************

	/** Method which executes the desired action to each command.*
	 * @param evt Action Event
	 */
	public void actionPerformed(ActionEvent evt) 
	{
		CommandHolder obj = (CommandHolder)evt.getSource();
		obj.getCommand().execute();
	}

// ****************************************************************************

	public LearnView getView() 
	{
		return view;
	}

// ****************************************************************************

	public void setView(LearnView view) 
	{
		this.view = view;
	}
	
	
// ****************************************************************************
// 									Menus
// ****************************************************************************
	
	
	/** Adds the Menus on Desktop. 
	 * @return menus All menus to be added
	 */
	public ArrayList<JMenu> getMenuList() 
	{
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		menus.add(getMenuEdit());
		menus.add(getMenuView());	
		menus.add(getMenuSettings());
		menus.add(getMenuInteractiveProc());
		this.setMenuFile();
		this.stateButtons();
		
		return menus;
		
	}

// ****************************************************************************
	
	/** Makes the File menu with its components. */
	private void setMenuFile()
	{

	}

// ****************************************************************************

	/** Makes the Edit menu with its components. 
	 * @return menuEdit Menu Edit
	 */
	private JMenu getMenuEdit() 
	{  
		menuEdit.removeAll();
	    menuEdit.setMnemonic(KeyEvent.VK_E);
	    
	    menuEdit.add(itemUndo);
		    itemUndo.addActionListener(this);
		    itemUndo.setMnemonic(KeyEvent.VK_U);
		    itemUndo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.CTRL_MASK));
	    
	    menuEdit.add(itemRedo);
		    itemRedo.addActionListener(this);
		    itemRedo.setMnemonic(KeyEvent.VK_R);
		    itemRedo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, ActionEvent.CTRL_MASK));
	    
	    menuEdit.addSeparator();
	    
	    menuEdit.add(itemCut);
		    itemCut.addActionListener(this);
		    itemCut.setMnemonic(KeyEvent.VK_C);
		    itemCut.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, ActionEvent.CTRL_MASK));
	    
	    menuEdit.add(itemCopy);
		    itemDelete.addActionListener(this);
		    itemCopy.setMnemonic(KeyEvent.VK_O);
		    itemCopy.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
	    
	    menuEdit.add(itemPaste);
		    itemPaste.addActionListener(this);
		    itemPaste.setMnemonic(KeyEvent.VK_P);
		    itemPaste.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
	    
	    menuEdit.addSeparator();
	    
	    menuEdit.add(itemSelectAll);
		    itemSelectAll.addActionListener(this);
		    itemSelectAll.setMnemonic(KeyEvent.VK_A);
		    itemSelectAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.CTRL_MASK));
	    
	    menuEdit.add(itemDelete);
		    itemDelete.addActionListener(this);
		    itemDelete.setMnemonic(KeyEvent.VK_D);
		    itemDelete.setAccelerator(KeyStroke.getKeyStroke("DELETE"));
		
	return menuEdit;
	
	}
	
// ****************************************************************************

	/** Makes the View menu with its components. 
	 * @return menuView Menu View
	 */
	private JMenu getMenuView() 
	{  
		menuView.removeAll();
	    menuView.setMnemonic(KeyEvent.VK_V);
	    
	    menuView.add(itemWindow);
		    itemWindow.addActionListener(this);
		    itemWindow.setMnemonic(KeyEvent.VK_W);
		    itemWindow.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.SHIFT_MASK));
	    
	    menuView.add(itemZoomIn);
		    itemZoomIn.addActionListener(this);
		    itemZoomIn.setMnemonic(KeyEvent.VK_I);
		    itemZoomIn.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, ActionEvent.SHIFT_MASK));
		
	    menuView.add(itemZoomOut);
		    itemZoomOut.addActionListener(this);
		    itemZoomOut.setMnemonic(KeyEvent.VK_O);
			itemZoomOut.setAccelerator(KeyStroke.getKeyStroke("MINUS"));
	    
		menuView.add(itemAll);
		    itemAll.addActionListener(this);
		    itemAll.setMnemonic(KeyEvent.VK_A);
		    itemAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.SHIFT_MASK));
		
	    menuView.add(itemExtents);
		    itemExtents.addActionListener(this);
		    itemExtents.setMnemonic(KeyEvent.VK_E);
		    itemExtents.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.SHIFT_MASK));
	    
	    menuView.add(itemLastZoom);
		    itemLastZoom.addActionListener(this);
		    itemLastZoom.setMnemonic(KeyEvent.VK_L);
		    itemLastZoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.SHIFT_MASK));
		
		menuView.addSeparator();
		
		menuView.add(itemRedraw);
			itemLastZoom.addActionListener(this);
		    itemRedraw.setMnemonic(KeyEvent.VK_R);
		    itemLastZoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, ActionEvent.SHIFT_MASK));
		
	return menuView;
	
	}
	
// ****************************************************************************

	/** Makes the Settings menu with its components. ]
	 * @return menuSettings Menu Settings
	 */
	private JMenu getMenuSettings() 
	{  
		menuSettings.removeAll();
	    menuSettings.setMnemonic(KeyEvent.VK_S);
		
		menuSettings.add(itemSettings);
			itemSettings.setMnemonic(KeyEvent.VK_S);
		    itemSettings.addActionListener(this);
		
		menuSettings.addSeparator();
		
		menuSettings.add(itemGenSettings);
			itemGenSettings.setMnemonic(KeyEvent.VK_G);
		    itemGenSettings.addActionListener(this);
		
		menuSettings.add(itemLimSettings);
			itemLimSettings.setMnemonic(KeyEvent.VK_L);
		    itemLimSettings.addActionListener(this);
		
		menuSettings.add(itemGridSettings);
			itemGridSettings.setMnemonic(KeyEvent.VK_G);
		    itemGridSettings.addActionListener(this);
		
		menuSettings.add(itemScaSettings);
			itemScaSettings.setMnemonic(KeyEvent.VK_C);
		    itemScaSettings.addActionListener(this);
		
	return menuSettings;
	
	}	
	
// ****************************************************************************
	
	/** Makes the Interactive Processor menu with its components. 
	 * @return menuProcInteractive Menu Interactive Processor
	 */
	private JMenu getMenuInteractiveProc() 
	{  
		menuInteractiveProc.removeAll();
		menuInteractiveProc.setMnemonic(KeyEvent.VK_E);
	    
		menuInteractiveProc.add(getMenuEquations());
	    
		menuInteractiveProc.add(getMenuDisplacements());
	    
		menuInteractiveProc.add(getMenuStrainXDisplacements());
	    
		menuInteractiveProc.add(getMenuStressXStrain());
	    
		menuInteractiveProc.add(getMenuElementEquilibrium());
	    
		menuInteractiveProc.add(getMenuModelEquilibrium());
	    
		menuInteractiveProc.add(getMenuModelSolutionm());
	    
		menuInteractiveProc.add(getMenuElementSolution());

	return menuInteractiveProc;
	
	}	
	
// ****************************************************************************

	/** Makes the Equations menu with its components. 
	 * @return menuEquations Menu Equations
	 */
	private JMenu getMenuEquations() 
	{  
		menuEquations.removeAll();
		
		menuEquations.add(itemAutoEquations);
			itemAutoEquations.setCommand(automaticEquationsCmd);
			itemAutoEquations.removeListeners();
			itemAutoEquations.addActionListener(this);
		

		menuEquations.add(itemShowSelEquations);
			itemShowSelEquations.addActionListener(this);
		
		menuEquations.add(itemNBNEquations);
			itemNBNEquations.addActionListener(this);
				
		menuEquations.addSeparator();
		
		menuEquations.add(itemEquationsHelp);
			itemEquationsHelp.addActionListener(this);
		
	return menuEquations;
	
	}
	
// ****************************************************************************

	/** Makes the Displacements menu with its components. 
	 * @return menuDisplacements Menu Displacements
	 */
	private JMenu getMenuDisplacements() 
	{  
		menuDisplacements.removeAll();
		
		menuDisplacements.add(itemMatricialShape);
			itemMatricialShape.addActionListener(this);
		
		menuDisplacements.add(itemGetU);
			itemGetU.addActionListener(this);
				
		menuDisplacements.addSeparator();
		
		menuDisplacements.add(itemDisplacementsHelp);
			itemDisplacementsHelp.addActionListener(this);
		
	return menuDisplacements;

	}
	
// ****************************************************************************

	/** Makes the Strain X Displacements menu with its components. 
	 * @return menuStrainXDisplacements Menu Strain X Displacements
	 */
	private JMenu getMenuStrainXDisplacements() 
	{  
		menuStrainXDisplacements.removeAll();
		
		menuStrainXDisplacements.add(itemBMatrix);
			itemBMatrix.addActionListener(this);
		
		menuStrainXDisplacements.add(itemGetStrain);
			itemGetStrain.addActionListener(this);
				
		menuStrainXDisplacements.addSeparator();
		
		menuStrainXDisplacements.add(itemStrainXDisplacementsHelp);
			itemStrainXDisplacementsHelp.addActionListener(this);
		
	return menuStrainXDisplacements;

	}
	
// ****************************************************************************

	/** Makes the Stress X Strain menu with its components. 
	 * @return menuStressXStrain Menu Stress X Strain
	 */
	private JMenu getMenuStressXStrain() 
	{  
		menuStressXStrain.removeAll();
		
		menuStressXStrain.add(itemCMatrix);
			itemCMatrix.addActionListener(this);
		
		menuStressXStrain.add(itemGetStress);
			itemGetStress.addActionListener(this);
				
			menuStressXStrain.addSeparator();
		
		menuStressXStrain.add(itemStressXStrainHelp);
			itemStressXStrainHelp.addActionListener(this);
		
	return menuStressXStrain;

	}
	
// ****************************************************************************

	/** Makes the Element Equilibrium menu with its components. 
	 * @return menuElementEquilibrium Menu Element Equilibrium
	 */
	private JMenu getMenuElementEquilibrium() 
	{  
		menuElementEquilibrium.removeAll();
		
		menuElementEquilibrium.add(itemElementEquilibrium);
			itemElementEquilibrium.addActionListener(this);
		
		menuElementEquilibrium.add(itemCompleteStiffness);
			itemCompleteStiffness.addActionListener(this);
		
		menuElementEquilibrium.add(itemReducedStiffness);
			itemReducedStiffness.addActionListener(this);
			
		menuElementEquilibrium.add(itemCompleteForces);
			itemCompleteForces.addActionListener(this);
		
		menuElementEquilibrium.add(itemReducedForces);
			itemReducedForces.addActionListener(this);
				
		menuElementEquilibrium.addSeparator();
		
		menuElementEquilibrium.add(itemElementEquilibriumHelp);
			itemElementEquilibriumHelp.addActionListener(this);
		
	return menuElementEquilibrium;
	
	}	
	
// ****************************************************************************

	/** Makes the Model Equilibrium menu with its components. 
	 * @return menuModelEquilibrium Menu Model Equilibrium
	 */
	private JMenu getMenuModelEquilibrium() 
	{  
		menuModelEquilibrium.removeAll();
		
		menuModelEquilibrium.add(itemModelEquilibrium);
			itemModelEquilibrium.addActionListener(this);
			
		menuModelEquilibrium.add(itemModelStiffness);
			itemModelStiffness.addActionListener(this);
		
		menuModelEquilibrium.add(itemModelReducedStiffness);
			itemModelReducedStiffness.addActionListener(this);
			
		menuModelEquilibrium.add(itemModelForces);
			itemModelForces.addActionListener(this);
			
		menuModelEquilibrium.add(itemModelReducedForces);
			itemModelReducedForces.addActionListener(this);
		
		menuModelEquilibrium.add(itemModelNodalForces);
			itemModelNodalForces.addActionListener(this);
			
		menuModelEquilibrium.add(itemModelReducedNodalForces);
			itemModelReducedNodalForces.addActionListener(this);
				
		menuModelEquilibrium.addSeparator();
		
		menuModelEquilibrium.add(itemModelEquilibriumHelp);
			itemModelEquilibriumHelp.addActionListener(this);
		
	return menuModelEquilibrium;

	}
	
// ****************************************************************************

	/** Makes the Model Solutionm menu with its components. 
	 * @return menuModelSolution Menu Model Solutionm
	 */
	private JMenu getMenuModelSolutionm() 
	{  
		menuModelSolution.removeAll();
		
		menuModelSolution.add(itemGetSolution);
			itemGetSolution.addActionListener(this);
				
		menuModelSolution.addSeparator();
		
		menuModelSolution.add(itemModelSolutionHelp);
			itemModelSolutionHelp.addActionListener(this);
		
	return menuModelSolution;
	
	}
	
// ****************************************************************************

	/** Makes the Element Solutionm menu with its components. 
	 * @return menuElementSolution Menu Element Solutionm
	 */
	private JMenu getMenuElementSolution() 
	{  
		menuElementSolution.removeAll();
		
		menuElementSolution.add(itemElementStress);
			itemElementStress.addActionListener(this);
			
		menuElementSolution.add(itemElementStrain);
			itemElementStrain.addActionListener(this);
			
		menuElementSolution.add(itemElementDisplacements);
			itemElementDisplacements.addActionListener(this);
				
		menuElementSolution.addSeparator();
		
		menuElementSolution.add(itemElementSolutionHelp);
			itemElementSolutionHelp.addActionListener(this);
		
	return menuElementSolution;
	
	}
	
	
// ****************************************************************************
//								ToolBars 
// ****************************************************************************	

	
	/** Sets the StateButtons of this Interface. */
	public void stateButtons() 
	{
		InsaneInterface frame = (InsaneInterface)this.getOwner();
  		frame.getStatusBar().enableStateButtons();
	}

// ****************************************************************************

	/** Sets the Button's Dimension. 
	 * @param btn A Command Button 
	 */
	private void setDimensionButtons(CmdButton btn) 
	{
		Dimension dim = new Dimension(28,28);
		btn.setSize(dim);
		btn.setPreferredSize(dim);
		btn.setMinimumSize(dim);
		btn.setMaximumSize(dim);
	}

//	 ****************************************************************************
	/** Inserts the Northern ToolBars.
	 * @return tbs Northern ToolBars
	 */
	public ArrayList<JToolBar> getNorthToolBarList() 
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarFile());
		tbs.add(getToolBarEdit());
		tbs.add(getToolBarZoom());
		tbs.add(getToolBar3DNavigation());
		tbs.add(getToolBarEquations());
		tbs.add(getToolBarDisplacements());

		return tbs;
	}

// ****************************************************************************

	/** Inserts the Eastern ToolBars.
	 * @return tbs Eastern ToolBars
	 */
	public ArrayList<JToolBar> getEastToolBarList() 
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarModelEquilibrium());
		tbs.add(getToolBarModelSolution());
		tbs.add(getToolBarElementSolution());
		
		return tbs;
		
	}

// ****************************************************************************
	
	/** Inserts the Western ToolBars.
	 * @return tbs Western ToolBars
	 */
	public ArrayList<JToolBar> getWestToolBarList() 
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarStrainXDisplacements());
		tbs.add(getToolBarStressXStrain());
		tbs.add(getToolBarElementEquilibrium());
		
		return tbs;
		
	}
	
// ****************************************************************************
	
  	/** Makes the ToolBar File with its components.
  	 * @return toolBarFile File ToolBar 
  	 */
  	private JToolBar getToolBarFile()
  	{   
  		toolBarFile.removeAll();
  		toolBarFile.setFloatable(true);

  		toolBarFile.add(btnOpen);
  			btnOpen.removeListeners();
	  		btnOpen.addActionListener(this);

	  	toolBarFile.add(btnSave);
  			btnSave.removeListeners();
	  		btnSave.addActionListener(this);

	  	toolBarFile.add(btnSaveAs);
  			btnSaveAs.removeListeners();
	  		btnSaveAs.addActionListener(this);

	  	toolBarFile.add(btnPrint);
  			btnPrint.removeListeners();
  			btnPrint.addActionListener(this); 
  			
  		return toolBarFile;
  	}
	
// ****************************************************************************		
	
  	/** Makes the ToolBar Edit with its components. 
  	 * @return toolBarEdit Edit ToolBar
  	 */
  	private JToolBar getToolBarEdit()
  	{   
  		toolBarEdit.removeAll();
  		toolBarEdit.setFloatable(true);
  		
  		toolBarEdit.add(btnUndo);
	  		btnUndo.removeListeners();
	  		btnUndo.addActionListener(this);
  
	  	toolBarEdit.add(btnRedo);
	  		btnRedo.removeListeners();
	  		btnRedo.addActionListener(this);
  
	  	toolBarEdit.add(btnCut);
		  	btnCut.removeListeners();
		  	btnCut.addActionListener(this);
  
		toolBarEdit.add(btnCopy);
		  	btnCopy.removeListeners();
		  	btnCopy.addActionListener(this);
  
		toolBarEdit.add(btnPaste);
			btnPaste.removeListeners();
			btnPaste.addActionListener(this);
  
		toolBarEdit.add(btnDelete);
			btnDelete.removeListeners();
			btnDelete.addActionListener(this);
	
  		return toolBarEdit;
  		
  	} 	
  	
// ****************************************************************************		
	
  	/** Makes the ToolBar Zoom with its components. 
  	 * @return toolBarZoom Zoom ToolBar 
  	 */
  	private JToolBar getToolBarZoom()
  	{   
  		toolBarZoom.removeAll();
  		toolBarZoom.setFloatable(true);
  		
  		toolBarZoom.add(btnZoom);
  			btnZoom.removeListeners();
  			btnZoom.addActionListener(this);
  
  		toolBarZoom.add(btnZoomIn);
	  		btnZoomIn.removeListeners();
	  		btnZoomIn.setCommand(zoomInCmd);
	  		btnZoomIn.addActionListener(this);
  
	  	toolBarZoom.add(btnZoomOut);
	  		btnZoomOut.removeListeners();
	  		btnZoomOut.setCommand(zoomOutCmd);
	  		btnZoomOut.addActionListener(this);
  
	  	toolBarZoom.add(btnZoomAll);
			btnZoomAll.removeListeners();
			btnZoomAll.addActionListener(this);
  
		toolBarZoom.add(btnFit);
			btnFit.setCommand(fitCmd);
			btnFit.removeListeners();
			btnFit.addActionListener(this);
  
		toolBarZoom.add(btnZoomPrevious);
			btnZoomPrevious.removeListeners();
			btnZoomPrevious.addActionListener(this);
	
		toolBarZoom.add(btnRedraw);
			btnRedraw.removeListeners();
			btnRedraw.addActionListener(this);
			
  		return toolBarZoom;
  		
  	}
  	
// ****************************************************************************		
	
  	/** Makes the ToolBar 3D Navigation with its components. 
  	 * @return toolBar3DNavigation 3D Navigation ToolBar 
  	 */
  	private JToolBar getToolBar3DNavigation()
  	{   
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
  	
// ****************************************************************************		

  	/** Makes the ToolBar Equations with its components. 
  	 * @return toolBarEquations Equations ToolBar 
  	 */
  	private JToolBar getToolBarEquations()
  	{   
  		toolBarEquations.removeAll();
  		toolBarEquations.setFloatable(true);
  		
  		toolBarEquations.add(btnAutoEquations);
  			btnAutoEquations.setCommand(automaticEquationsCmd);
	  		btnAutoEquations.removeListeners();
	  		btnAutoEquations.addActionListener(this);
	  		
  		toolBarEquations.add(btnShowSelEquations);
  			btnShowSelEquations.setCommand(setShowSelectedEquationsCmd);
  			btnShowSelEquations.removeListeners();
  			btnShowSelEquations.addActionListener(this);
  
	  	toolBarEquations.add(btnNBNEquations);
	  		btnNBNEquations.setCommand(setNodeByNodeEquationsCmd);
	  		btnNBNEquations.removeListeners();
	  		btnNBNEquations.addActionListener(this);
  
	  	toolBarEquations.add(btnEquationsHelp);
	  		btnEquationsHelp.setEnabled(false);
	  		btnEquationsHelp.removeListeners();
	  		btnEquationsHelp.addActionListener(this);
  
  		return toolBarEquations;
  		
  	}
  	
// ****************************************************************************		
	
  	/** Makes the ToolBar Displacements with its components. 
  	 * @return toolBarDisplacements Displacements ToolBar 
  	 */
  	private JToolBar getToolBarDisplacements()
  	{   
  		toolBarDisplacements.removeAll();
  		toolBarDisplacements.setFloatable(true);
  		
  		toolBarDisplacements.add(btnMatricialShape);
  			btnMatricialShape.setCommand(setMatricialShapeCmd);
	  		btnMatricialShape.removeListeners();
	  		btnMatricialShape.addActionListener(this);
  
	  	toolBarDisplacements.add(btnGetU);
	  		btnGetU.setCommand(setUCmd);
	  		btnGetU.removeListeners();
	  		btnGetU.addActionListener(this);
  
  		toolBarDisplacements.add(btnDisplacementsHelp);
  			btnDisplacementsHelp.setEnabled(false);
  			btnDisplacementsHelp.removeListeners();
  			btnDisplacementsHelp.addActionListener(this);
  
  		return toolBarDisplacements;
  		
  	} 	
  	
// ****************************************************************************		

  	/** Makes the ToolBar Strain X Displacements with its components. 
  	 * @return toolBarStrainXDisplacements Strain X Displacements ToolBar 
  	 */
  	private JToolBar getToolBarStrainXDisplacements()
  	{   
  		toolBarStrainXDisplacements.removeAll();
  		toolBarStrainXDisplacements.setFloatable(true);
  		
	  	toolBarStrainXDisplacements.add(btnBMatrix);
	  		btnBMatrix.setCommand(setBMatrixCmd);
	  		btnBMatrix.removeListeners();
	  		btnBMatrix.addActionListener(this);
  
  		toolBarStrainXDisplacements.add(btnGetStrain);
  			btnGetStrain.setCommand(setStrainCmd);
  			btnGetStrain.removeListeners();
  			btnGetStrain.addActionListener(this);
  
	  	toolBarStrainXDisplacements.add(btnStrainXDisplacementsHelp);
	  		btnStrainXDisplacementsHelp.setEnabled(false);
	  		btnStrainXDisplacementsHelp.removeListeners();
	  		btnStrainXDisplacementsHelp.addActionListener(this);
  
  		return toolBarStrainXDisplacements;
  		
  	}
  	
// ****************************************************************************		

  	/** Makes the ToolBar Stress X Strain with its components. 
  	 * @return toolBarStressXStrain Stress X Strain ToolBar
  	 */
  	private JToolBar getToolBarStressXStrain()
  	{   
  		toolBarStressXStrain.removeAll();
  		toolBarStressXStrain.setFloatable(true);
  		
  		toolBarStressXStrain.add(btnCMatrix);
  			btnCMatrix.setCommand(setDMatrixCmd);
	  		btnCMatrix.removeListeners();
	  		btnCMatrix.addActionListener(this);
  
	  	toolBarStressXStrain.add(btnGetStress);
	  		btnGetStress.setCommand(setStressCmd);
	  		btnGetStress.removeListeners();
	  		btnGetStress.addActionListener(this);
  
  		toolBarStressXStrain.add(btnStressXStrainHelp);
  			btnStressXStrainHelp.setEnabled(false);
  			btnStressXStrainHelp.removeListeners();
  			btnStressXStrainHelp.addActionListener(this);
  
  		return toolBarStressXStrain;
  		
  	}
  	
// ****************************************************************************		

  	/** Makes the ToolBar Element Equilibrium with its components. 
  	 * @return toolBarElementEquilibrium Element Equilibrium ToolBar 
  	 */
  	private JToolBar getToolBarElementEquilibrium()
  	{   
  		toolBarElementEquilibrium.removeAll();
  		toolBarElementEquilibrium.setFloatable(true);
  		
  		toolBarElementEquilibrium.add(btnElementEquilibrium);
  			btnElementEquilibrium.setCommand(setElementEquilibriumCmd);
	  		btnElementEquilibrium.removeListeners();
	  		btnElementEquilibrium.addActionListener(this);
  
	  	toolBarElementEquilibrium.add(btnCompleteStiffness);
	  		btnCompleteStiffness.setCommand(setElementCompleteStiffnessCmd);
	  		btnCompleteStiffness.removeListeners();
	  		btnCompleteStiffness.addActionListener(this);
  
  		toolBarElementEquilibrium.add(btnReducedStiffness);
  			btnReducedStiffness.setCommand(setElementReducedStiffnessCmd);
  			btnReducedStiffness.removeListeners();
  			btnReducedStiffness.addActionListener(this);
  
	  	toolBarElementEquilibrium.add(btnCompleteForces);
	  		btnCompleteForces.setCommand(setElementCompleteForcesCmd);
	  		btnCompleteForces.removeListeners();
	  		btnCompleteForces.addActionListener(this);
	  	  
	  	toolBarElementEquilibrium.add(btnReducedForces);
	  		btnReducedForces.setCommand(setElementReducedForcesCmd);
	  		btnReducedForces.removeListeners();
	  		btnReducedForces.addActionListener(this);
	  
		toolBarElementEquilibrium.add(btnElementEquilibriumHelp);
			btnElementEquilibriumHelp.setEnabled(false);
	  		btnElementEquilibriumHelp.removeListeners();
	  		btnElementEquilibriumHelp.addActionListener(this);
		  		
  		return toolBarElementEquilibrium;
  		
  	} 	
  	
// ****************************************************************************		
  	
   	/** Makes the ToolBar Model Equilibrium with its components. 
   	 * @return toolBarModelEquilibrium Model Equilibrium ToolBar 
   	 */
   	private JToolBar getToolBarModelEquilibrium()
   	{   
   		
   		toolBarModelEquilibrium.removeAll();
   		toolBarModelEquilibrium.setFloatable(true);
   		
 	  	toolBarModelEquilibrium.add(btnModelEquilibrium);
 	  		btnModelEquilibrium.setCommand(modelEquilibriumCmd);
 	  		btnModelEquilibrium.setEnabled(false);
 	  		btnModelEquilibrium.removeListeners();
 	  		btnModelEquilibrium.addActionListener(this);
   		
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
 	  		btnModelForces.setEnabled(false);
 	  		btnModelForces.removeListeners();
 	  		btnModelForces.addActionListener(this);
   
   		toolBarModelEquilibrium.add(btnModelReducedForces);
   			btnModelReducedForces.setCommand(modelReducedForcesCmd);
   			btnModelReducedForces.setEnabled(false);
   			btnModelReducedForces.removeListeners();
   			btnModelReducedForces.addActionListener(this);
 	  	  
 	  	toolBarModelEquilibrium.add(btnModelNodalForces);
 	  		btnModelNodalForces.setCommand(modelCompleteNodalForcesCmd);
 	  		btnModelNodalForces.setEnabled(false);
 	  		btnModelNodalForces.removeListeners();
 	  		btnModelNodalForces.addActionListener(this);
 	  
 	  	toolBarModelEquilibrium.add(btnModelReducedNodalForces);
 	  		btnModelReducedNodalForces.setCommand(modelReducedNodalForcesCmd);
 	  		btnModelReducedNodalForces.setEnabled(false);
 	  		btnModelReducedNodalForces.removeListeners();
 	  		btnModelReducedNodalForces.addActionListener(this);
 	  
 	  	toolBarModelEquilibrium.add(btnModelEquilibriumHelp);
 	  		btnModelEquilibriumHelp.setEnabled(false);
 	  		btnModelEquilibriumHelp.removeListeners();
 	  		btnModelEquilibriumHelp.addActionListener(this);
 	  		
   		return toolBarModelEquilibrium;
   		
   	} 	
   	
// ****************************************************************************		

  	/** Makes the ToolBar Model Solution with its components. 
  	 * @return toolBarModelSolution Model Solution ToolBar
  	 */
  	private JToolBar getToolBarModelSolution()
  	{   
  		toolBarModelSolution.removeAll();
  		toolBarModelSolution.setFloatable(true);
  		
  		toolBarModelSolution.add(btnGetSolution);
  			btnGetSolution.setEnabled(false);
	  		btnGetSolution.removeListeners();
	  		btnGetSolution.addActionListener(this);
  
	  	toolBarModelSolution.add(btnModelSolutionHelp);
	  		btnModelSolutionHelp.setEnabled(false);
	  		btnModelSolutionHelp.removeListeners();
	  		btnModelSolutionHelp.addActionListener(this);
  
  		return toolBarModelSolution;
  		
  	} 	
  	
// ****************************************************************************		

  	/** Makes the ToolBar Element Solution with its components. 
  	 * @return toolBarElementSolution Element Solution ToolBar
  	 */
  	private JToolBar getToolBarElementSolution()
  	{   
  		toolBarElementSolution.removeAll();
  		toolBarElementSolution.setFloatable(true);
  		
  		toolBarElementSolution.add(btnElementStress);
  			btnElementStress.setEnabled(false);
	  		btnElementStress.removeListeners();
	  		btnElementStress.addActionListener(this);
  
	  	toolBarElementSolution.add(btnElementStrain);
	  		btnElementStrain.setEnabled(false);
	  		btnElementStrain.removeListeners();
	  		btnElementStrain.addActionListener(this);
	  		
	  	toolBarElementSolution.add(btnElementDisplacements);
	  		btnElementDisplacements.setEnabled(false);
	  		btnElementDisplacements.removeListeners();
	  		btnElementDisplacements.addActionListener(this);
  
	  	toolBarElementSolution.add(btnElementSolutionHelp);
	  		btnElementSolutionHelp.setEnabled(false);
	  		btnElementSolutionHelp.removeListeners();
	  		btnElementSolutionHelp.addActionListener(this);
  
  		return toolBarElementSolution;
  		
  	}

	public Assembler getAssembler() {
		return assembler;
	} 	 	
  	
//  ****************************************************************************
  	
  	/** Updates the status for the itemMenu Undo/Redo. */
  	public void setStateUndoRedo() {}

// ****************************************************************************	
}//end of this class
