package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionGmshToMesh;
import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshFaceTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshNodeTranscription;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.controller.AttributesController;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ChooseConstitutiveModelCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateCrossSectionCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateDiscontinuityCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateEnrichmentCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateMaterialCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ElementsAreaLoadsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ElementsConcentradedLoadsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ElementsDistributedLoadsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.LoadCaseCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.LoadCombinationsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.NodalLoadsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.NodeAttributesCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.VerifyDataConsistenceCommand;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * A Dialog for setting attributes in Gmsh importation
 * @author Rafael Bayao
 * @since 2020
 */
public class GmshAttributesAssistantDialog extends JFrame implements ActionListener, ChangeListener {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  private CmdButton btnChooseConstitutiveModelCmd = new CmdButton();
  private CmdButton btnCreateMaterialCmd = new CmdButton();
  private CmdButton btnCreateCrossSectionCmd = new CmdButton();
  private CmdButton btnCreateEnrichmentCmd = new CmdButton();
  private CmdButton btnCreateDiscontinuityCmd = new CmdButton();

  private CmdButton btnLoadCombinationsCmd = new CmdButton();
  private CmdButton btnLoadCaseCmd = new CmdButton();
  private CmdButton btnNodalLoadsCmd = new CmdButton();
  private CmdButton btnElementsConcentratedLoadsCmd = new CmdButton();
  private CmdButton btnElementsDistributedLoadsCmd = new CmdButton();
  private CmdButton btnElementsAreaLoadsCmd = new CmdButton();
  private JButton btnSelectElementsLoads = new JButton();
  private JLabel lbSelectElementsLoads = new JLabel();

  private CmdButton btnNodalAttributesCmd = new CmdButton();
  private CmdButton btnNodalRestraintsCmd = new CmdButton();
  private CmdButton btnNodalSpringsCmd = new CmdButton();
  private CmdButton btnNodalDisplacementsCmd = new CmdButton();
  private CmdButton btnNodalGfemEnrichmentCmd = new CmdButton();
  private JButton btnSelectElementsNodes = new JButton();
  private JLabel lbSelectElementsNodes = new JLabel();

  private JButton btnElementsAttributesCmd = new JButton();
  private JButton btnSelectElementsElement = new JButton();
  private CmdButton btnVerifyDataConsistenceCmd = new CmdButton();
  private JCheckBox checkGenerateGraphics = new JCheckBox();

  private JButton btnOk;
  private JButton btnCancel;

  private InternalInterfaceAttributes intFrame;
  private TranscriptionGmshToMesh transcriptor;
  private Combinable combinable;
  private JTabbedPane tabbedPane;
  private Container container;
  private ResourceBundle bundle;

  private static final int width = 300;
  private static final Dimension dimTabPanels = new Dimension(width, 310);
  private static final Dimension dimTabButtons = new Dimension(width, 40);
  private static final Dimension dimButtons = new Dimension(100, 25);

  /**
   * @param intFrame
   * @param transcriptor
   */
  public GmshAttributesAssistantDialog(InternalInterfaceAttributes intFrame, TranscriptionGmshToMesh transcriptor) {
    this.intFrame = intFrame;
    this.transcriptor = transcriptor;
    this.combinable = intFrame.getCombinable();
    this.bundle = ResourceBundle.getBundle("UiRichPrep", intFrame.getOwner().getLocale());
    init();
    this.enableSelectionButtons(false);
    this.setDimensionComponent(this, new Dimension(width, 430));
    Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
    this.setResizable(false);
    this.setTitle("Gmsh Attributs Assistant");
    this.validate();
    this.setVisible(false);
    this.setTitle("Attributes Assistent");

  }

  private void init() {
    // TODO Image ico
    // this.setIconImage(ico);

    tabbedPane = new JTabbedPane();
    this.setDimensionComponent(tabbedPane, new Dimension(dimTabPanels));
    tabbedPane.add("Material", getMaterialTab());
    tabbedPane.add("Load", getLoadsTab());
    tabbedPane.add("Node", getNodalAttributesTab());
    tabbedPane.add("Element", getElementsAttributesTab());

    container = getContentPane();
    container.add(BorderLayout.NORTH, tabbedPane);
    container.add(BorderLayout.CENTER, getAnalysisPanel());

    container.add(BorderLayout.SOUTH, this.getPanelButtons());
  }

  private Component getElementsAttributesTab() {

    JPanel panelElements = new JPanel();
    panelElements.setLayout(new BoxLayout(panelElements, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelElements, new Dimension(dimTabPanels));

    // Button Elements Attributes
    this.btnElementsAttributesCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElmAttributes16.gif")));
    this.btnElementsAttributesCmd.setText("Elements Attributes");
    this.makeTabJBtn(btnElementsAttributesCmd);

    panelElements.add(btnElementsAttributesCmd);

    this.btnSelectElementsElement.setText("Open Selection Assistent");
    this.makeTabJBtn(btnSelectElementsElement);
    panelElements.add(btnSelectElementsElement);

    panelElements.add(Box.createRigidArea(new Dimension(0, dimTabButtons.height)));

    // btnVerifyDataConsistenceCmd
    this.btnVerifyDataConsistenceCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Settings16.gif")));
    this.btnVerifyDataConsistenceCmd.setText("Verify data consistence");
    this.makeTabCmdBtn(btnVerifyDataConsistenceCmd);
    this.btnVerifyDataConsistenceCmd.setCommand(new VerifyDataConsistenceCommand(intFrame));
    panelElements.add(btnVerifyDataConsistenceCmd);

    this.checkGenerateGraphics.setText("Draw model in Insane Interface");
    this.checkGenerateGraphics.setSelected(true);

    panelElements.add(checkGenerateGraphics);

    return panelElements;
  }

  private Component getMaterialTab() {

    JPanel panelMaterial = new JPanel();
    panelMaterial.setLayout(new BoxLayout(panelMaterial, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelMaterial, new Dimension(dimTabPanels));

    // Button Choose Constitutive Model
    this.btnChooseConstitutiveModelCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Db.png")));
    this.btnChooseConstitutiveModelCmd.setText("Choose Constitutive Model");
    this.makeTabCmdBtn(btnChooseConstitutiveModelCmd);
    this.btnChooseConstitutiveModelCmd.setCommand(new ChooseConstitutiveModelCommand(intFrame));
    panelMaterial.add(btnChooseConstitutiveModelCmd);

    // Button Create Materials
    this.btnCreateMaterialCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material.gif")));
    this.btnCreateMaterialCmd.setText("Materials List");
    this.makeTabCmdBtn(btnCreateMaterialCmd);
    this.btnCreateMaterialCmd.setCommand(new CreateMaterialCommand(intFrame));
    panelMaterial.add(btnCreateMaterialCmd);

    // Button Create Cross Section
    this.btnCreateCrossSectionCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material.gif")));
    this.btnCreateCrossSectionCmd.setText("Degenerations List");
    this.makeTabCmdBtn(btnCreateCrossSectionCmd);
    this.btnCreateCrossSectionCmd.setCommand(new CreateCrossSectionCommand(intFrame));
    panelMaterial.add(btnCreateCrossSectionCmd);

    // Button Create Enrichment
    this.btnCreateEnrichmentCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FormElement.gif")));
    this.btnCreateEnrichmentCmd.setText("Enrichment List");
    this.makeTabCmdBtn(btnCreateEnrichmentCmd);
    this.btnCreateEnrichmentCmd.setCommand(new CreateEnrichmentCommand(intFrame));
    panelMaterial.add(btnCreateEnrichmentCmd);

    // Button Create Discontinuity
    this.btnCreateDiscontinuityCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FaceDSelection.gif")));
    this.btnCreateDiscontinuityCmd.setText("Create Discontinuity");
    this.makeTabCmdBtn(btnCreateDiscontinuityCmd);
    this.btnCreateDiscontinuityCmd.setCommand(new CreateDiscontinuityCommand(intFrame));
    panelMaterial.add(btnCreateDiscontinuityCmd);

    return panelMaterial;
  }

  private Component getLoadsTab() {

    JPanel panelLoads = new JPanel();
    panelLoads.setLayout(new BoxLayout(panelLoads, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelLoads, new Dimension(dimTabPanels));

    // Button Loads Combinations
    this.btnLoadCombinationsCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadComb16.gif")));
    this.btnLoadCombinationsCmd.setText("Define Loads Combinations");
    this.makeTabCmdBtn(btnLoadCombinationsCmd);
    this.btnLoadCombinationsCmd.setCommand(new LoadCombinationsCommand(intFrame) {
      @Override
      public void execute() {
        LoadCombinationsDialog dlg = new LoadCombinationsDialog(intFrame);
        dlg.setModal(false);
        dlg.setVisible(true);
      }
    });
    panelLoads.add(btnLoadCombinationsCmd);

    // Button Loads Case
    this.btnLoadCaseCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadCase.gif")));
    this.btnLoadCaseCmd.setText("Set Load Cases");
    this.makeTabCmdBtn(btnLoadCaseCmd);
    this.btnLoadCaseCmd.setCommand(new LoadCaseCommand(intFrame) {
      @Override
      public void execute() {
        LoadCaseIncDialog dlg = new LoadCaseIncDialog(intFrame);
        dlg.setModal(false);
        dlg.setVisible(true);
      }
    });
    panelLoads.add(btnLoadCaseCmd);

    // Button Nodal Load
    this.btnNodalLoadsCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadNC16.gif")));
    this.btnNodalLoadsCmd.setText("Concentrated Loads at Node");
    this.makeTabCmdBtn(btnNodalLoadsCmd);
    this.btnNodalLoadsCmd.setCommand(new NodalLoadsCommand(intFrame));
    panelLoads.add(btnNodalLoadsCmd);

    // Button Elements Concentrated Load
    this.btnElementsConcentratedLoadsCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadEC16.gif")));
    this.btnElementsConcentratedLoadsCmd.setText("Concentrated Loads at Edge Element");
    this.makeTabCmdBtn(btnElementsConcentratedLoadsCmd);
    this.btnElementsConcentratedLoadsCmd.setCommand(new ElementsConcentradedLoadsCommand(intFrame));
    panelLoads.add(btnElementsConcentratedLoadsCmd);

    // Button Elements Distributed Load
    this.btnElementsDistributedLoadsCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadED16.gif")));
    this.btnElementsDistributedLoadsCmd.setText("Distributed Loads at Edge Element");
    this.makeTabCmdBtn(btnElementsDistributedLoadsCmd);
    this.btnElementsDistributedLoadsCmd.setCommand(new ElementsDistributedLoadsCommand(intFrame));
    panelLoads.add(btnElementsDistributedLoadsCmd);

    // Button Area Distributed Load
    this.btnElementsAreaLoadsCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadSup16.gif")));
    this.btnElementsAreaLoadsCmd.setText("Area Loads at Plane Elements");
    this.makeTabCmdBtn(btnElementsAreaLoadsCmd);
    this.btnElementsAreaLoadsCmd.setCommand(new ElementsAreaLoadsCommand(intFrame) {
      @Override
      public void execute() {
        controller = (AttributesController) ((IView) intFrame.getView()).getController();
        this.selected = controller.getSelectedFacesList();
        new LoadingElementsAreaDialog(intFrame, selected) {
          /**
           * Overriding coordinates getter to new geometry data
           */
          private static final long serialVersionUID = 1L;

          @Override
          protected void setLoadsForFacesNodes(DoublePointValues values, ArrayList<Face> faceList2, ArrayList<PointLoad> list, int i) {
            Face face = faceList2.get(i);
            String[] s = ((GmshFaceTranscription) face).getNodes();
            for (String id : s) {
              PointLoad pointLoad = new PointLoad();
              pointLoad.setLoad(values);
              for (GmshNodeTranscription n : transcriptor.getMesh().getNodes()) {
                if ((int) n.getIdGmsh() == Integer.parseInt(id)) {
                  pointLoad.setCoord(n.getCoords());
                  list.add(pointLoad);
                }
              }
            }
          }
        };
      }
    });
    panelLoads.add(btnElementsAreaLoadsCmd);

    // Button Select Nodes
    this.btnSelectElementsLoads.setText("Open Selection Assistent");
    this.makeTabJBtn(btnSelectElementsLoads);
    panelLoads.add(btnSelectElementsLoads);

    this.lbSelectElementsLoads.setText("No instance selected");
    this.lbSelectElementsLoads.setForeground(Color.red);
    panelLoads.add(lbSelectElementsLoads);

    return panelLoads;
  }

  private Component getNodalAttributesTab() {

    JPanel panelNodes = new JPanel();
    panelNodes.setLayout(new BoxLayout(panelNodes, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelNodes, new Dimension(dimTabPanels));

    // Button Nodal Attributes
    this.btnNodalAttributesCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeParameters16.gif")));
    this.btnNodalAttributesCmd.setText("Define Nodal Atributtes");
    this.makeTabCmdBtn(btnNodalAttributesCmd);
    this.btnNodalAttributesCmd.setCommand(new NodeAttributesCommand(intFrame, 0));
    panelNodes.add(btnNodalAttributesCmd);

    // Button Nodal Restraints
    this.btnNodalRestraintsCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Restraint16.gif")));
    this.btnNodalRestraintsCmd.setText("Define Nodal Restraints");
    this.makeTabCmdBtn(btnNodalRestraintsCmd);
    this.btnNodalRestraintsCmd.setCommand(new NodeAttributesCommand(intFrame, 0));
    panelNodes.add(btnNodalRestraintsCmd);

    // Button Springs
    this.btnNodalSpringsCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Spring16.gif")));
    this.btnNodalSpringsCmd.setText("Define Nodal Springs");
    this.makeTabCmdBtn(btnNodalSpringsCmd);
    this.btnNodalSpringsCmd.setCommand(new NodeAttributesCommand(intFrame, 1));
    panelNodes.add(btnNodalSpringsCmd);

    // Button Node Displacements
    this.btnNodalDisplacementsCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Displace16.gif")));
    this.btnNodalDisplacementsCmd.setText("Define Nodal Displacements");
    this.makeTabCmdBtn(btnNodalDisplacementsCmd);
    this.btnNodalDisplacementsCmd.setCommand(new NodeAttributesCommand(intFrame, 2));
    panelNodes.add(btnNodalDisplacementsCmd);

    // Button Nodal Enrichment
    this.btnNodalGfemEnrichmentCmd.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TensorElement.gif")));
    this.btnNodalGfemEnrichmentCmd.setText("Define Nodal Enrichment");
    this.makeTabCmdBtn(btnNodalGfemEnrichmentCmd);
    this.btnNodalGfemEnrichmentCmd.setCommand(new NodeAttributesCommand(intFrame, 3));
    panelNodes.add(btnNodalGfemEnrichmentCmd);

    this.btnSelectElementsNodes.setText("Open Selection Assistent");
    this.makeTabJBtn(btnSelectElementsNodes);
    panelNodes.add(btnSelectElementsNodes);

    this.lbSelectElementsNodes.setText("No instances selected");
    this.lbSelectElementsNodes.setForeground(Color.red);
    panelNodes.add(lbSelectElementsNodes);

    return panelNodes;
  }

  private Component getAnalysisPanel() {
    Dimension dimAnalysisPanel = new Dimension(width, 45);

    JPanel elemAnalysisPanel = new JPanel();
    elemAnalysisPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    elemAnalysisPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg0")));
    this.setDimensionComponent(elemAnalysisPanel, dimAnalysisPanel);

    JLabel label = new JLabel(combinable.getAnalysisModelLabel());
    Dimension dimTxtf = new Dimension(width - 20, 20);
    this.setDimensionComponent(label, dimTxtf);

    elemAnalysisPanel.add(label);

    return elemAnalysisPanel;
  }

  private Component getPanelButtons() {
    btnOk = new JButton(bundle.getString("btnOk"));
    this.setDimensionComponent(btnOk, dimButtons);
    btnOk.addActionListener(this);
    getRootPane().setDefaultButton(btnOk);

    btnCancel = new JButton(bundle.getString("btnCancel"));
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.addActionListener(this);

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(width, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

    panelButtons.add(btnOk);
    panelButtons.add(btnCancel);

    return panelButtons;
  }

  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMinimumSize(dim);
    comp.setMaximumSize(dim);
  }

  private void makeTabJBtn(JButton button) {
    button.addActionListener(this);
    this.makeTabBtn(button);
  }

  private void makeTabBtn(JButton button) {
    this.setDimensionComponent(button, new Dimension(dimTabButtons));
    button.setBorderPainted(true);
    button.setFont(new Font("Arial", Font.PLAIN, 12));

  }

  private void makeTabCmdBtn(CmdButton button) {
    button.removeListeners();
    button.addActionListener(this.intFrame);
    this.makeTabBtn(button);
  }

  private void enableSelectionButtons(boolean b) {
    this.enableNodalButtons(b);
    this.enableEdgeButtons(b);
    this.enableFaceButtons(b);
    if (!b) {
      this.lbSelectElementsLoads.setText("No instances selected");
      this.lbSelectElementsLoads.setForeground(Color.red);
      this.lbSelectElementsNodes.setText("No instances selected");
      this.lbSelectElementsNodes.setForeground(Color.red);
    }

  }

  private void enableFaceButtons(boolean b) {
    this.btnElementsAreaLoadsCmd.setEnabled(b);
    if (b) {
      this.lbSelectElementsLoads.setText("Select Edges/Nodes to enable Commands");
      this.lbSelectElementsLoads.setForeground(Color.blue);
      this.lbSelectElementsNodes.setText("Select Edges/Nodes to enable Commands");
      this.lbSelectElementsNodes.setForeground(Color.blue);
    }
  }

  private void enableEdgeButtons(boolean b) {
    this.btnElementsConcentratedLoadsCmd.setEnabled(b);
    this.btnElementsDistributedLoadsCmd.setEnabled(b);
    if (b) {
      this.lbSelectElementsLoads.setText("Select Faces/Nodes to enable Commands");
      this.lbSelectElementsLoads.setForeground(Color.blue);
      this.lbSelectElementsNodes.setText("Select Faces/Nodes to enable Commands");
      this.lbSelectElementsNodes.setForeground(Color.blue);
    }
  }

  private void enableNodalButtons(boolean b) {
    this.btnNodalLoadsCmd.setEnabled(b);
    this.btnNodalAttributesCmd.setEnabled(b);
    this.btnNodalRestraintsCmd.setEnabled(b);
    this.btnNodalSpringsCmd.setEnabled(b);
    this.btnNodalDisplacementsCmd.setEnabled(b);
    this.btnNodalGfemEnrichmentCmd.setEnabled(b);

    if (b) {
      this.lbSelectElementsLoads.setText("Select Edges/Faces to enable Commands");
      this.lbSelectElementsLoads.setForeground(Color.blue);
      this.lbSelectElementsNodes.setText("Select Edges/Faces to enable Commands");
      this.lbSelectElementsNodes.setForeground(Color.blue);
    }
  }

  @Override
  public void stateChanged(ChangeEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == btnOk) {
      HalfEdgeDataStructure heds = transcriptor.getMesh().getHalfEdgeDataStructure();
      this.intFrame.getOwner().addInternalFrame(intFrame);
      this.intFrame.getOwner().setActiveInternalFrame(intFrame);
      this.intFrame.getView().getViewState().getGeneralVisualizable().setDrawUnit(10);
      if (checkGenerateGraphics.isSelected()) {
        intFrame.setModel(heds);

      } else {
        Controller controller = intFrame.getView().getController();
        controller.setHalfEdgeDataStructure(heds);

      }
    } else if (e.getSource() == btnCancel) {

      dispose();

    } else if (e.getSource() == btnSelectElementsLoads || e.getSource() == btnSelectElementsNodes || e.getSource() == btnSelectElementsElement) {
      SelectionAssistent anDialog = new SelectionAssistent(intFrame, transcriptor);
      anDialog.setVisible(true);
      anDialog.addWindowListener(new WindowAdapter() {

        @Override
        public void windowClosed(WindowEvent e) {

          enableSelectionButtons(false);
          ArrayList<Object> selections = intFrame.getView().getController().getSelections();
          if (selections != null) {
            if (selections.get(2) != null && ((ArrayList<?>) selections.get(2)).size() > 0) {
              enableNodalButtons(true);
            } else if (selections.get(0) != null && ((ArrayList<?>) selections.get(0)).size() > 0) {
              enableEdgeButtons(true);
            } else if (selections.get(1) != null && ((ArrayList<?>) selections.get(1)).size() > 0) {
              enableFaceButtons(true);
            }
          }
        }
      });
    } else if (e.getSource() == btnElementsAttributesCmd) {
      ArrayList<Face> selection = ((IView) intFrame.getView()).getController().getSelectedFacesList();

      if (selection == null || selection.size() == 0) {
        selection = new ArrayList<Face>();
        for (GmshFaceTranscription face : transcriptor.getMesh().getFace()) {
          selection.add((Face) face);
        }
      }

      if (selection.get(0) instanceof Face) {

        LinkedList<Edge> selectedEdge = new LinkedList<Edge>();
        LinkedList<Face> selectedFace = new LinkedList<Face>();

        for (Face face : selection) {
          selectedFace.add(face);
        }

        if (!selectedEdge.isEmpty() || !selectedFace.isEmpty()) {
          ElementAttributesDialog dlg = new ElementAttributesDialog(intFrame, selectedEdge, selectedFace);
          dlg.getTabbedPane().setSelectedIndex(0);
          dlg.setVisible(true);
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdElementAtt"), bundle.getString("warning"), JOptionPane.WARNING_MESSAGE);
        }
      }

    }
  }

}
