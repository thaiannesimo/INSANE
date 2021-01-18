package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionGmshToMesh;
import br.ufmg.dees.insane.parser.transcriptor.mesh.EntityBlock;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ChooseConstitutiveModelCommand;

import com.itextpdf.text.pdf.PdfStructTreeController.returnType;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.ResourceBundle;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class SelectionAssistent extends JDialog implements ActionListener, ChangeListener {
  
  private InternalInterfaceAttributes intFrame;
  private TranscriptionGmshToMesh transcriptor;
  private Controller controller;
  private ResourceBundle bundle;
  private Container container;
  
  private JRadioButton rdoNode;
  private JRadioButton rdoEdge;
  private JRadioButton rdoFace;
  private ButtonGroup btnGroupEntity = new ButtonGroup();
  
  private JRadioButton rdoAdd;
  private JRadioButton rdoRemove;
  private ButtonGroup btnAddOrRemove = new ButtonGroup();
  
  private JButton btnSelectFromFile = new JButton("List from File");
  private JButton btnSelectFromGroup = new JButton("Groups");
  private JComboBox<String> comBoxBlocks = new JComboBox<String>();
  private JButton btnSelectInXCoord = new JButton("X = ");
  private JTextField txtXCoord = new JTextField();
  private JButton btnSelectInYCoord = new JButton("Y = ");
  private JTextField txtYCoord = new JTextField();
  //Do that thing which show annotation when the mouse is over the button
  private JButton btnSelectInArea = new JButton("Within area:");    
  private JTextField txtInArea = new JTextField();
  
  Set<Vertex> vertexToSelect;
 
  
  private static final int width = 300;
  
  
  
  /**
   * @param intFrame
   * @param transcriptor
   */
  public SelectionAssistent(InternalInterfaceAttributes intFrame, TranscriptionGmshToMesh transcriptor) {
    this.intFrame = intFrame;
    this.transcriptor = transcriptor;
    this.controller = intFrame.getView().getController();
    this.bundle = ResourceBundle.getBundle("UiRichPrep",
        intFrame.getOwner().getLocale());
    init();
    this.setDimensionComponent(this, new Dimension(width+4, 405));
    this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
    this.setResizable(false);
    this.setModal(true);
    this.validate();
    this.setVisible(false);
    this.setTitle("Selection Assistent");
  }
  
  private void init() {
    
    vertexToSelect = new HashSet<>();
    
    container = getContentPane();
//    private JPanel panelSelection;
//    private JPanel panelAddOrRemoveElement;
//    private JPanel panelSelectionOptions;
//    private JPanel panelSelectionPreview;
//    private JPanel panelButtons;
    container.add(BorderLayout.NORTH, getEntityTypePanel());
    container.add(BorderLayout.CENTER, getSelectionPanel());
//    container.add(BorderLayout.SOUTH, getButtonsPanel());
    
  }
  
  private Component getEntityTypePanel() {
    
    JPanel panelEntityType = new JPanel();
    panelEntityType.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    this.setDimensionComponent(panelEntityType, new Dimension(width+4, 45));
    panelEntityType.setBorder(BorderFactory.createTitledBorder("Type"));
    
    rdoNode = new JRadioButton("Nodes", true);
    rdoEdge = new JRadioButton("Edges");
    rdoFace = new JRadioButton("Faces");
    
    btnGroupEntity.add(rdoNode);
    btnGroupEntity.add(rdoEdge);
    btnGroupEntity.add(rdoFace);

    panelEntityType.add(rdoNode);
    panelEntityType.add(rdoEdge);
    panelEntityType.add(rdoFace);
    
    return panelEntityType;
  }
  
  
  private Component getSelectionPanel() {
    
    JPanel panelSelection = new JPanel();
    panelSelection.setLayout(new BoxLayout(panelSelection, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelSelection, new Dimension(width+4, 245));
    panelSelection.setBorder(BorderFactory.createTitledBorder("Selection Commands"));
    
    panelSelection.add(getAddOrRemovePanel());
    
    panelSelection.add(getSelectFromFile());
    panelSelection.add(getSelectFromGroup());
    panelSelection.add(getInXCoord());
    panelSelection.add(getInYCoord());
    panelSelection.add(getInArea());


    
    return panelSelection;
  }

  private Component getSelectFromGroup() {
    
    JPanel panelSelectFromGroup = new JPanel();
    panelSelectFromGroup.setLayout(new BoxLayout(panelSelectFromGroup, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelSelectFromGroup, new Dimension(width+4, 40));
    
    this.setDimensionComponent(btnSelectFromGroup, new Dimension(width/2-10, 40));
    btnSelectFromFile.setMinimumSize(new Dimension(140, 40));
    btnSelectFromGroup.addActionListener(this);
    
    panelSelectFromGroup.add(btnSelectFromGroup);
    
    comBoxBlocks.setModel(new DefaultComboBoxModel<String>(getCBoxList(0)));
    this.setDimensionComponent(comBoxBlocks, new Dimension(width/2-10, 40));
    comBoxBlocks.setMinimumSize(new Dimension(135, 40));
    
    panelSelectFromGroup.add(comBoxBlocks);

    return panelSelectFromGroup;
  }

  private Component getInXCoord() {
    
    JPanel panelInXCoord = new JPanel();
    panelInXCoord.setLayout(new BoxLayout(panelInXCoord, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelInXCoord, new Dimension(width+4, 40));
    
    this.setDimensionComponent(btnSelectInXCoord, new Dimension(width/2-10, 40));
    btnSelectInXCoord.setMinimumSize(new Dimension(140, 40));
    btnSelectInXCoord.addActionListener(this);
    
    panelInXCoord.add(btnSelectInXCoord);
    
    this.setDimensionComponent(txtXCoord, new Dimension(width/2-10, 40));
    txtXCoord.setMinimumSize(new Dimension(135, 40));
    
    panelInXCoord.add(txtXCoord);
    
    panelInXCoord.setAlignmentX(CENTER_ALIGNMENT);
    
    return panelInXCoord;
  }
  
  private Component getInYCoord() {
    
    JPanel panelInYCoord = new JPanel();
    panelInYCoord.setLayout(new BoxLayout(panelInYCoord, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelInYCoord, new Dimension(width+4, 40));
    
    this.setDimensionComponent(btnSelectInYCoord, new Dimension(width/2-10, 40));
    btnSelectInYCoord.setMinimumSize(new Dimension(140, 40));
    btnSelectInYCoord.addActionListener(this);
    
    panelInYCoord.add(btnSelectInYCoord);
    
    this.setDimensionComponent(txtYCoord, new Dimension(width/2-10, 40));
    txtYCoord.setMinimumSize(new Dimension(135, 40));
    
    panelInYCoord.add(txtYCoord);
    
    panelInYCoord.setAlignmentX(CENTER_ALIGNMENT);
    
    return panelInYCoord;
  }
  
  private Component getInArea() {
    
    JPanel panelInArea = new JPanel();
    panelInArea.setLayout(new BoxLayout(panelInArea, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelInArea, new Dimension(width+4, 40));
    
    this.setDimensionComponent(btnSelectInArea, new Dimension(width/2-10, 40));
    btnSelectInArea.setMinimumSize(new Dimension(140, 40));
    btnSelectInArea.addActionListener(this);
    
    panelInArea.add(btnSelectInArea);

    this.setDimensionComponent(txtInArea, new Dimension(width/2-10, 40));
    txtInArea.setMinimumSize(new Dimension(135, 40));
    
    panelInArea.add(txtInArea);
    
    panelInArea.setAlignmentX(CENTER_ALIGNMENT);
    
    return panelInArea;
  }

  private Component getSelectFromFile() {
    
    btnSelectFromFile.setBorderPainted(true);
    btnSelectFromFile.setFont(new Font("Arial", Font.PLAIN, 12));
    this.setDimensionComponent(btnSelectFromFile, new Dimension(width, 40));
    btnSelectFromFile.setMinimumSize(new Dimension(width/2, 40));
    btnSelectFromFile.addActionListener(this);
    btnSelectFromFile.setAlignmentX(CENTER_ALIGNMENT);
    
    return btnSelectFromFile;
  }

  private Component getAddOrRemovePanel() {
    JPanel panelAddOrRemoveElement = new JPanel();
    panelAddOrRemoveElement.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    this.setDimensionComponent(panelAddOrRemoveElement, new Dimension(width+4, 30));
    
    rdoAdd = new JRadioButton("Add Elements", true);
    rdoRemove = new JRadioButton("Remove Elements");
    
    btnAddOrRemove.add(rdoAdd);
    btnAddOrRemove.add(rdoRemove);
    
    panelAddOrRemoveElement.add(rdoAdd);
    panelAddOrRemoveElement.add(rdoRemove);
    
    panelAddOrRemoveElement.setAlignmentX(CENTER_ALIGNMENT);
    
    return panelAddOrRemoveElement;
  }

  private String[] getCBoxList(int entityDimension) {
    ArrayList<EntityBlock> blocks = transcriptor.getMesh().getBlocks();
    ArrayList<String> blocksDimTags = new ArrayList<>();
    
    if (entityDimension == 0) {
      int counter0D = 0;
      int counter1D = 0;
      int counter2D = 0;
      
      for (int i=0; i < blocks.size(); i++) {
        
        if (blocks.get(i).getDimBlock() == 0) {
          counter0D++;
          String temp = "Point(" + counter0D + "): " + blocks.get(i).getNodeEntity().size() + " nodes";
          blocksDimTags.add(temp);
        } else if (blocks.get(i).getDimBlock() == 1) {
          counter1D++;
          String temp = "Line(" + counter1D + "): " + blocks.get(i).getNodeEntity().size() + " nodes";
          blocksDimTags.add(temp);
        } else {
          counter2D++;
          String temp = "Area(" + counter2D + "): " + blocks.get(i).getNodeEntity().size() + " nodes";
          blocksDimTags.add(temp);
        }
        
      }
      return blocksDimTags.toArray(new String[blocksDimTags.size()]);
    }
    return blocksDimTags.toArray(new String[blocksDimTags.size()]);
//    for (int i=0;i < blocks.size(); i++) {
//      if (blocks.get(i).getDimBlock() == dimBlock) {
//        blocksDimTags.add(Integer.toString(blocks.get(i).getDimTag()));
//      }
//    }
//    
//    return blocksDimTags.toArray(new String[blocksDimTags.size()]);
    
  }
  
  
  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMaximumSize(dim);  
    comp.setMinimumSize(dim);
  }
  @Override
  public void stateChanged(ChangeEvent e) {
    // TODO Auto-generated method stub
    
  }
  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == btnSelectFromGroup) {
      int dim;
      if (rdoNode.isSelected()){
        dim = 0;
      } else if(rdoEdge.isSelected()) {
        dim = 1;
      } else {
        dim = 2;
      }
      String comBoxSelected = (String) comBoxBlocks.getSelectedItem();
      
      int dimBlock;
      
      if (comBoxSelected.startsWith("Point")) {
        dimBlock = 0;
      } else if (comBoxSelected.startsWith("Line")) {
        dimBlock = 1;
      } else {
        dimBlock = 2;
      }
      
      int tag = Integer.parseInt(((String) comBoxBlocks.getSelectedItem()).split("[\\(\\)]")[1]);
      
      ArrayList<Vertex> vertexToConfirm = new ArrayList<>();
      
      ArrayList<EntityBlock> blocks = transcriptor.getMesh().getBlocks();
      for (int i = 0; i<blocks.size(); i++) {
        if (blocks.get(i).getDimTag() == tag && blocks.get(i).getDimBlock() == dim) {
          if (dim ==0) {
            for(Vertex a : blocks.get(i).getNodeEntity()) {
              vertexToConfirm.add(a);
            }

          } else {
            
          }
        }
      }
      
      int option = JOptionPane.showConfirmDialog(intFrame, "Confirm Selection?",
          "Confirm Selection", JOptionPane.YES_NO_OPTION);
      
      if (option == 0) {
        this.addOrRemoveVertex(vertexToConfirm);
      }
    }
    
  }

  private void addOrRemoveVertex(ArrayList<Vertex> vertexToConfirm) {
    if (rdoAdd.isSelected()) {
      vertexToSelect.addAll(vertexToConfirm);
      System.out.println("Added");
      for (Vertex v:vertexToSelect) {
        System.out.println(v.getId());
      }
      return;
    } else {
      vertexToSelect.removeAll(vertexToConfirm);
      System.out.println("Removed");
      for (Vertex v:vertexToSelect) {
        System.out.println(v.getId());
      }
      return;
    }
  }
  
  
  

}
