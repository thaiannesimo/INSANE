package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionGmshToMesh;
import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshEntityBlock;
import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshEdgeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshFaceTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshNodeTranscription;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * A class to help selection in Gmsh Attibutes Assistent
 * 
 * @author Rafael Bayao
 * @since 2020
 */
public class SelectionAssistent extends JDialog implements ActionListener, ChangeListener {

  private static final long serialVersionUID = 1L;
  private InternalInterfaceAttributes intFrame;
  private TranscriptionGmshToMesh transcriptor;
  private Controller controller;
  private Container container;

  private JRadioButton rdoNode;
  private JRadioButton rdoEdge;
  private JRadioButton rdoFace;
  private ButtonGroup btnGroupEntity = new ButtonGroup();

  private JRadioButton rdoAdd;
  private JRadioButton rdoRemove;
  private ButtonGroup btnAddOrRemove = new ButtonGroup();

  private JButton btnSelectFromFile = new JButton("Add list from file");
  
  private JLabel lbSelectFromGroup = new JLabel("Select Group:");
  private JButton btnSelectFromGroup = new JButton();
  private JComboBox<String> comBoxBlocks = new JComboBox<String>();
  
  private JLabel lbSelectInXCoord = new JLabel("Select X = ");
  private JButton btnSelectInXCoord = new JButton();
  private JTextField txtXCoord = new JTextField();
  
  private JLabel lbSelectInYCoord = new JLabel("Select Y = ");
  private JButton btnSelectInYCoord = new JButton();
  private JTextField txtYCoord = new JTextField();
  
  // TODO: that thing which show annotation when the mouse is over the button
  private JLabel lbSelectInArea = new JLabel("Select within area:");
  private JButton btnSelectInArea = new JButton();
  private JTextField txtInArea = new JTextField();
  
  private JButton btnSelectAll = new JButton();

  private JButton btnOk = new JButton("Confirm");
  private JButton btnCancel = new JButton("Cancel");

  private JFileChooser fileChooser = new JFileChooser();
  private ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "txt" }, "TXT file");

  Set<Vertex> vertexToSelect;
  Set<Edge> edgeToSelect;
  Set<Face> faceToSelect;

  private static final int width = 350;
  
  private static final int LABEL_WIDTH = 110;
  
  private static final int ADD_BUTTON_WIDTH = 80;

  private static final int BTN_HEIGHT = 30;

  /**
   * @param intFrame
   * @param transcriptor
   */
  public SelectionAssistent(InternalInterfaceAttributes intFrame, TranscriptionGmshToMesh transcriptor) {
    this.intFrame = intFrame;
    this.transcriptor = transcriptor;
    this.controller = intFrame.getView().getController();
    init();
    this.setDimensionComponent(this, new Dimension(width + 4, 355));
    this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
    this.setResizable(false);
    this.setModal(true);
    this.validate();
    this.setVisible(false);
    this.setTitle("Selection Assistent");
  }

  private void init() {

    vertexToSelect = new HashSet<>();
    edgeToSelect = new HashSet<>();
    faceToSelect = new HashSet<>();

    controller.setSelectedVerticesList(new ArrayList<Vertex>());
    controller.setSelectedEdgesList(new ArrayList<Edge>());
    controller.setSelectedFacesList(new ArrayList<Face>());
    controller.setSelections(new ArrayList<Object>());

    container = getContentPane();
    // private JPanel panelSelection;
    // private JPanel panelAddOrRemoveElement;
    // private JPanel panelSelectionOptions;
    // private JPanel panelSelectionPreview;
    // private JPanel panelButtons;
    container.add(BorderLayout.NORTH, getEntityTypePanel());
    container.add(BorderLayout.CENTER, getSelectionPanel());
    container.add(BorderLayout.SOUTH, getButtonsPanel());

    fileChooser.setFileFilter(filter);

  }

  private Component getButtonsPanel() {
    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(width + 4, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

    this.setDimensionComponent(btnOk, new Dimension(100, 25));
    btnOk.addActionListener(this);

    panelButtons.add(btnOk);

    this.setDimensionComponent(btnCancel, new Dimension(100, 25));
    btnCancel.addActionListener(this);

    panelButtons.add(btnCancel);

    return panelButtons;
  }

  private Component getEntityTypePanel() {

    JPanel panelEntityType = new JPanel();
    panelEntityType.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    this.setDimensionComponent(panelEntityType, new Dimension(width + 4, 45));
    panelEntityType.setBorder(BorderFactory.createTitledBorder("Type"));

    rdoNode = new JRadioButton("Nodes", true);
    rdoNode.addActionListener(this);

    rdoEdge = new JRadioButton("Edges");
    rdoEdge.addActionListener(this);

    rdoFace = new JRadioButton("Faces");
    rdoFace.addActionListener(this);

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
    this.setDimensionComponent(panelSelection, new Dimension(width + 4, 195));
    panelSelection.setBorder(BorderFactory.createTitledBorder("Selection Commands"));

    panelSelection.add(getAddOrRemovePanel());

    panelSelection.add(getSelectFromFile());
    panelSelection.add(getSelectFromGroup());
    panelSelection.add(getInXCoord());
    panelSelection.add(getInYCoord());
    panelSelection.add(getInArea());
    panelSelection.add(getAllSelected());
    
    this.changeToAddButtons();

    return panelSelection;
  }

  private Component getAllSelected() {
    btnSelectAll.setBorderPainted(true);
    btnSelectAll.setFont(new Font("Arial", Font.PLAIN, 12));
    this.setDimensionComponent(btnSelectAll, new Dimension(width, BTN_HEIGHT));
    btnSelectAll.setMinimumSize(new Dimension(width / 2, BTN_HEIGHT));
    btnSelectAll.addActionListener(this);
    btnSelectAll.setAlignmentX(CENTER_ALIGNMENT);

    return btnSelectAll;
  }

  private Component getAddOrRemovePanel() {
    JPanel panelAddOrRemoveElement = new JPanel();
    panelAddOrRemoveElement.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    this.setDimensionComponent(panelAddOrRemoveElement, new Dimension(width + 4, 30));

    rdoAdd = new JRadioButton("Add Elements", true);
    rdoAdd.addActionListener(this);
    rdoRemove = new JRadioButton("Remove Elements");
    rdoRemove.addActionListener(this);

    btnAddOrRemove.add(rdoAdd);
    btnAddOrRemove.add(rdoRemove);

    panelAddOrRemoveElement.add(rdoAdd);
    panelAddOrRemoveElement.add(rdoRemove);

    panelAddOrRemoveElement.setAlignmentX(CENTER_ALIGNMENT);

    return panelAddOrRemoveElement;
  }

  private Component getSelectFromFile() {

    btnSelectFromFile.setBorderPainted(true);
    btnSelectFromFile.setFont(new Font("Arial", Font.PLAIN, 12));
    this.setDimensionComponent(btnSelectFromFile, new Dimension(width, BTN_HEIGHT));
    btnSelectFromFile.setMinimumSize(new Dimension(width / 2, BTN_HEIGHT));
    btnSelectFromFile.addActionListener(this);
    btnSelectFromFile.setAlignmentX(CENTER_ALIGNMENT);

    return btnSelectFromFile;
  }

  private Component getSelectFromGroup() {

    JPanel panelSelectFromGroup = new JPanel();
    panelSelectFromGroup.setLayout(new BoxLayout(panelSelectFromGroup, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelSelectFromGroup, new Dimension(width + 4, BTN_HEIGHT));

    this.setDimensionComponent(lbSelectFromGroup, new Dimension(LABEL_WIDTH, BTN_HEIGHT));
    panelSelectFromGroup.add(lbSelectFromGroup);
    
    comBoxBlocks.setModel(new DefaultComboBoxModel<String>(getCBoxList(0)));
    this.setDimensionComponent(comBoxBlocks, new Dimension(width, BTN_HEIGHT));
    comBoxBlocks.setMinimumSize(new Dimension(width / 3 - 10, BTN_HEIGHT));

    panelSelectFromGroup.add(comBoxBlocks);
    
    this.setDimensionComponent(btnSelectFromGroup, new Dimension(ADD_BUTTON_WIDTH, BTN_HEIGHT));
    btnSelectFromGroup.addActionListener(this);

    panelSelectFromGroup.add(btnSelectFromGroup);

    return panelSelectFromGroup;
  }

  private Component getInXCoord() {

    JPanel panelInXCoord = new JPanel();
    panelInXCoord.setLayout(new BoxLayout(panelInXCoord, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelInXCoord, new Dimension(width + 4, BTN_HEIGHT));

    this.setDimensionComponent(lbSelectInXCoord, new Dimension(LABEL_WIDTH, BTN_HEIGHT));
    panelInXCoord.add(lbSelectInXCoord);

    this.setDimensionComponent(txtXCoord, new Dimension(width, BTN_HEIGHT));
    txtXCoord.setMinimumSize(new Dimension(width / 3 - 10, BTN_HEIGHT));

    panelInXCoord.add(txtXCoord);
    
    this.setDimensionComponent(btnSelectInXCoord, new Dimension(ADD_BUTTON_WIDTH, BTN_HEIGHT));
    btnSelectInXCoord.addActionListener(this);

    panelInXCoord.add(btnSelectInXCoord);

    panelInXCoord.setAlignmentX(CENTER_ALIGNMENT);
    
    return panelInXCoord;
  }

  private Component getInYCoord() {

    JPanel panelInYCoord = new JPanel();
    panelInYCoord.setLayout(new BoxLayout(panelInYCoord, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelInYCoord, new Dimension(width + 4, BTN_HEIGHT));
    
    this.setDimensionComponent(lbSelectInYCoord, new Dimension(LABEL_WIDTH, BTN_HEIGHT));
    panelInYCoord.add(lbSelectInYCoord);

    this.setDimensionComponent(txtYCoord, new Dimension(width, BTN_HEIGHT));
    txtYCoord.setMinimumSize(new Dimension(width / 3 - 10, 40));

    panelInYCoord.add(txtYCoord);
    
    this.setDimensionComponent(btnSelectInYCoord, new Dimension(ADD_BUTTON_WIDTH, BTN_HEIGHT));
    btnSelectInYCoord.addActionListener(this);
    
    panelInYCoord.add(btnSelectInYCoord);

    panelInYCoord.setAlignmentX(CENTER_ALIGNMENT);

    return panelInYCoord;
  }

  private Component getInArea() {

    JPanel panelInArea = new JPanel();
    panelInArea.setLayout(new BoxLayout(panelInArea, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelInArea, new Dimension(width + 4, BTN_HEIGHT));
    
    this.setDimensionComponent(lbSelectInArea, new Dimension(LABEL_WIDTH, BTN_HEIGHT));
    panelInArea.add(lbSelectInArea);

    this.setDimensionComponent(txtInArea, new Dimension(width, BTN_HEIGHT));
    txtInArea.setMinimumSize(new Dimension(width / 3 - 10, BTN_HEIGHT));

    panelInArea.add(txtInArea);
    
    this.setDimensionComponent(btnSelectInArea, new Dimension(ADD_BUTTON_WIDTH, BTN_HEIGHT));
    btnSelectInArea.addActionListener(this);

    panelInArea.add(btnSelectInArea);

    panelInArea.setAlignmentX(CENTER_ALIGNMENT);

    return panelInArea;
  }

  private String[] getCBoxList(int entityDimension) {
    ArrayList<GmshEntityBlock> blocks = transcriptor.getMesh().getBlocks();
    ArrayList<String> blocksDimTags = new ArrayList<>();

    if (entityDimension == 0) {

      for (int i = 0; i < blocks.size(); i++) {

        if (blocks.get(i).getDimBlock() == 0) {
          String temp = "Point(" + blocks.get(i).getDimTag() + "): " + blocks.get(i).getNodeEntity().size() + " nodes";
          blocksDimTags.add(temp);
        } else if (blocks.get(i).getDimBlock() == 1) {
          String temp = "Line(" + blocks.get(i).getDimTag() + "): " + blocks.get(i).getNodeEntity().size() + " nodes";
          blocksDimTags.add(temp);
        } else {
          String temp = "Area(" + blocks.get(i).getDimTag() + "): " + blocks.get(i).getNodeEntity().size() + " nodes";
          blocksDimTags.add(temp);
        }

      }
      return blocksDimTags.toArray(new String[blocksDimTags.size()]);
    } else if (entityDimension == 1) {

      for (int i = 0; i < blocks.size(); i++) {
        if (blocks.get(i).getDimBlock() == 1) {
          String temp = "Line(" + blocks.get(i).getDimTag() + "): " + blocks.get(i).getElementEntity().size() + " Edges";
          blocksDimTags.add(temp);
        }
      }
      return blocksDimTags.toArray(new String[blocksDimTags.size()]);

    } else {

      for (int i = 0; i < blocks.size(); i++) {
        if (blocks.get(i).getDimBlock() == 2) {
          String temp = "Area(" + blocks.get(i).getDimTag() + "): " + blocks.get(i).getElementEntity().size() + " Faces";
          blocksDimTags.add(temp);
        }
      }
      return blocksDimTags.toArray(new String[blocksDimTags.size()]);
    }
  }

  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMaximumSize(dim);
    comp.setMinimumSize(dim);
  }

  private void enableAllSelectionButtons(Boolean b) {
    btnSelectFromFile.setEnabled(false);
    btnSelectFromGroup.setEnabled(false);
    comBoxBlocks.setEnabled(false);
    btnSelectInXCoord.setEnabled(false);
    txtXCoord.setEnabled(false);
    btnSelectInYCoord.setEnabled(false);
    txtYCoord.setEnabled(false);
    btnSelectInArea.setEnabled(false);
    txtInArea.setEnabled(false);
    btnSelectAll.setEnabled(false);
  }

  private void enableNodalSelectionButtons(Boolean b) {
    btnSelectFromFile.setEnabled(true);
    btnSelectFromGroup.setEnabled(true);
    comBoxBlocks.setEnabled(true);
    btnSelectInXCoord.setEnabled(true);
    txtXCoord.setEnabled(true);
    btnSelectInYCoord.setEnabled(true);
    txtYCoord.setEnabled(true);
    btnSelectInArea.setEnabled(true);
    txtInArea.setEnabled(true);
    btnSelectAll.setEnabled(true);
  }

  private void enableEdgeSelectionButtons(Boolean b) {
    btnSelectFromGroup.setEnabled(true);
    comBoxBlocks.setEnabled(true);
    btnSelectInXCoord.setEnabled(true);
    txtXCoord.setEnabled(true);
    btnSelectInYCoord.setEnabled(true);
    txtYCoord.setEnabled(true);
    btnSelectAll.setEnabled(true);
  }

  private void enableFaceSelectionButtons(Boolean b) {
    btnSelectFromFile.setEnabled(true);
    btnSelectFromGroup.setEnabled(true);
    comBoxBlocks.setEnabled(true);
    btnSelectAll.setEnabled(true);
  }

  private void confirmElement(int dim, ArrayList<Object> elementToConfirm) {
    int option = confirmationOpPane(dim, elementToConfirm.size());

    if (option == 0) {
      this.addOrRemoveElement(elementToConfirm);
    }
  }

  private void confirmVertex(ArrayList<Vertex> vertexToConfirm) {

    int option = confirmationOpPane(0, vertexToConfirm.size());

    if (option == 0) {
      this.addOrRemoveVertex(vertexToConfirm);
    }

  }

  private int confirmationOpPane(int type, int size) {

    String element = null;
    switch (type) {
      case 0:
        element = "Nodes";
        break;
      case 1:
        element = "Edges";
        break;
      case 2:
        element = "Faces";
        break;
    }

    int option = JOptionPane.showConfirmDialog(intFrame, "Confirm Selection of " + size + " " + element + "?", "Confirm Selection", JOptionPane.YES_NO_OPTION);

    return option;
  }

  private void addOrRemoveElement(ArrayList<Object> elementToConfirm) {
    if (rdoAdd.isSelected()) {
      if (rdoEdge.isSelected()) {
        for (Object element : elementToConfirm) {
          edgeToSelect.add((Edge) element);
        }
      } else {
        for (Object element : elementToConfirm) {
          faceToSelect.add((Face) element);
        }
      }
      return;
    } else {
      if (rdoEdge.isSelected()) {
        edgeToSelect.removeAll(elementToConfirm);
      } else {
        faceToSelect.removeAll(elementToConfirm);
      }
    }
  }

  private void addOrRemoveVertex(ArrayList<Vertex> vertexToConfirm) {
    if (rdoAdd.isSelected()) {
      vertexToSelect.addAll(vertexToConfirm);
      return;
    } else {
      vertexToSelect.removeAll(vertexToConfirm);
      return;
    }
  }

  @Override
  public void stateChanged(ChangeEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == btnSelectFromFile) {
      int option = fileChooser.showOpenDialog(intFrame.getOwner());
      Boolean readed = true;
      Set<Integer> elementTags = null;
      if (option == 0) {
        try {
          elementTags = readFileContent(fileChooser.getSelectedFile());
        } catch (IllegalArgumentException e1) {
          readed = false;
        } catch (FileNotFoundException e1) {
          JOptionPane.showMessageDialog(this, "File not found", "Error", JOptionPane.ERROR_MESSAGE);
          e1.printStackTrace();
          readed = false;
        } catch (IOException e1) {
          JOptionPane.showMessageDialog(this, "Error in file reading", "Invalid File", JOptionPane.ERROR_MESSAGE);
          e1.printStackTrace();
          readed = false;
        }

        if (readed) {
          if (elementTags != null) {
            if (rdoNode.isSelected()) {
              ArrayList<Vertex> vertexToConfirm = new ArrayList<>();
              for (GmshNodeTranscription node : transcriptor.getMesh().getNodes()) {
                if (elementTags.contains(node.getIdGmsh())) {
                  vertexToConfirm.add(node);
                }
              }
              confirmVertex(vertexToConfirm);
            } else if (rdoFace.isSelected()) {
              ArrayList<Object> elementToConfirm = new ArrayList<>();
              for (GmshFaceTranscription face : transcriptor.getMesh().getFace()) {
                if (elementTags.contains(face.getIdGmsh())) {
                  elementToConfirm.add((Face) face);
                }
              }
              confirmElement(2, elementToConfirm);
            }
          }

        }
      }

    }
    if (e.getSource() == btnSelectFromGroup) {
      int dim;
      if (rdoNode.isSelected()) {
        dim = 0;
      } else if (rdoFace.isSelected()) {
        dim = 2;
      } else {
        dim = 1;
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

      ArrayList<GmshEntityBlock> blocks = transcriptor.getMesh().getBlocks();
      for (int i = 0; i < blocks.size(); i++) {
        if (blocks.get(i).getDimTag() == tag && blocks.get(i).getDimBlock() == dimBlock) {
          if (dim == 0) {
            ArrayList<Vertex> vertexToConfirm = new ArrayList<>();
            for (Vertex a : blocks.get(i).getNodeEntity()) {
              vertexToConfirm.add(a);
            }

            confirmVertex(vertexToConfirm);
            break;

          } else {
            ArrayList<Object> elementToConfirm = new ArrayList<>();
            for (Object a : blocks.get(i).getElementEntity()) {
              elementToConfirm.add(a);
            }

            confirmElement(dim, elementToConfirm);
            break;

          }
        }
      }
    } else if (e.getSource() == btnSelectInXCoord) {

      double xCoord = 0;
      Boolean numberOk;
      try {
        xCoord = Double.parseDouble(txtXCoord.getText());
        numberOk = true;
      } catch (NumberFormatException e1) {
        e1.printStackTrace();
        numberOk = false;
        JOptionPane.showMessageDialog(this, "Invalid number.\nPlease use the following format: 123.456", "Invalid Entry", JOptionPane.ERROR_MESSAGE);
      }
      if (numberOk) {
        if (rdoNode.isSelected()) {
          ArrayList<Vertex> vertexToConfirm = new ArrayList<>();
          for (GmshNodeTranscription node : transcriptor.getMesh().getNodes()) {
            if (node.getX() == xCoord) {
              vertexToConfirm.add(node);
            }
          }
          confirmVertex(vertexToConfirm);
        } else if (rdoEdge.isSelected()) {
          ArrayList<Object> elementToConfirm = new ArrayList<>();
          for (GmshEdgeTranscription edge : transcriptor.getMesh().getEdges()) {
            if (edge.getCoord1().getX() == xCoord && edge.getCoord2().getX() == xCoord) {
              elementToConfirm.add(edge);
            }
          }
          confirmElement(1, elementToConfirm);
        }
        txtXCoord.setText("");
      }
    } else if (e.getSource() == btnSelectInYCoord) {

      double yCoord = 0;
      Boolean numberOk;
      try {
        yCoord = Double.parseDouble(txtYCoord.getText());
        numberOk = true;
      } catch (NumberFormatException e1) {
        e1.printStackTrace();
        numberOk = false;
        JOptionPane.showConfirmDialog(this, "Invalid number.\nPlease use the following format: 123.456", "Invalid Entry", JOptionPane.OK_OPTION);
      }
      if (numberOk) {
        if (rdoNode.isSelected()) {
          ArrayList<Vertex> vertexToConfirm = new ArrayList<>();
          for (GmshNodeTranscription node : transcriptor.getMesh().getNodes()) {
            if (node.getY() == yCoord) {
              vertexToConfirm.add(node);
            }
          }
          confirmVertex(vertexToConfirm);

        } else if (rdoEdge.isSelected()) {
          ArrayList<Object> elementToConfirm = new ArrayList<>();
          for (GmshEdgeTranscription edge : transcriptor.getMesh().getEdges()) {
            if (edge.getCoord1().getY() == yCoord && edge.getCoord2().getY() == yCoord) {
              elementToConfirm.add(edge);
            }
          }
          confirmElement(1, elementToConfirm);
        }
        txtYCoord.setText("");
      }
      
    } else if (e.getSource() == btnSelectInArea) {
      ArrayList<Vertex> vertexToConfirm = new ArrayList<>();

      double[] areaCoord = { 0, 0, 0, 0 };
      Boolean numberOk;
      try {
        String[] area = txtInArea.getText().split(",");
        for (int i = 0; i < area.length; i++) {
          areaCoord[i] = Double.parseDouble(area[i]);
        }
        numberOk = true;
      } catch (IllegalArgumentException | NullPointerException e1) {
        e1.printStackTrace();
        numberOk = false;
        JOptionPane.showConfirmDialog(this, "Invalid number.\nPlease use the following format: \"x0,y0,x1,y1\" ", "Invalid Entry", JOptionPane.OK_OPTION);
      }
      if (numberOk) {
        for (GmshNodeTranscription node : transcriptor.getMesh().getNodes()) {
          double nodeX = node.getX();
          if (nodeX >= Math.min(areaCoord[0], areaCoord[2]) && nodeX <= Math.max(areaCoord[0], areaCoord[2])) {
            double nodeY = node.getY();
            if (nodeY >= Math.min(areaCoord[1], areaCoord[3]) && nodeY <= Math.max(areaCoord[1], areaCoord[3])) {
              vertexToConfirm.add(node);
            }
          }
        }
        confirmVertex(vertexToConfirm);
        txtInArea.setText("");
      }
    } else if (e.getSource() == btnSelectAll) {

      if (rdoNode.isSelected()) {

        ArrayList<Vertex> vertexToConfirm = new ArrayList<>();
        for (GmshNodeTranscription vertex : transcriptor.getMesh().getNodes()) {
          vertexToConfirm.add((Vertex) vertex);
        }

        confirmVertex(vertexToConfirm);

      } else if (rdoFace.isSelected()) {

        ArrayList<Object> elementToConfirm = new ArrayList<>();
        for (GmshFaceTranscription face : transcriptor.getMesh().getFace()) {
          elementToConfirm.add((Face) face);
        }

        confirmElement(2, elementToConfirm);

      } else {

        ArrayList<Object> elementToConfirm = new ArrayList<>();
        for (GmshEdgeTranscription edge : transcriptor.getMesh().getEdges()) {
          elementToConfirm.add((Edge) edge);
        }

        confirmElement(1, elementToConfirm);

      }

    } else if (e.getSource() == rdoNode) {
      this.enableAllSelectionButtons(false);
      this.enableNodalSelectionButtons(true);
      comBoxBlocks.setModel(new DefaultComboBoxModel<String>(getCBoxList(0)));
    } else if (e.getSource() == rdoEdge) {
      this.enableAllSelectionButtons(false);
      this.enableEdgeSelectionButtons(true);
      comBoxBlocks.setModel(new DefaultComboBoxModel<String>(getCBoxList(1)));
    } else if (e.getSource() == rdoFace) {
      this.enableAllSelectionButtons(false);
      this.enableFaceSelectionButtons(true);
      comBoxBlocks.setModel(new DefaultComboBoxModel<String>(getCBoxList(2)));

    } else if (e.getSource() == rdoAdd) {
      this.changeToAddButtons();
    } else if (e.getSource() == rdoRemove) {
      this.changeToRemoveButtons();

    } else if (e.getSource() == btnCancel) {
      dispose();
    } else if (e.getSource() == btnOk) {

      if (rdoNode.isSelected()) {
        controller.getSelectedVerticesList().addAll(vertexToSelect);
        dispose();
      } else if (rdoEdge.isSelected()) {
        controller.getSelectedEdgesList().addAll(edgeToSelect);
        dispose();
      } else {
        controller.getSelectedFacesList().addAll(faceToSelect);
        dispose();
      }

    }

  }
  
  private void changeToAddButtons() {
    btnSelectFromFile.setText("Add from file");
    btnSelectFromGroup.setText("Add");
    btnSelectInXCoord.setText("Add");
    btnSelectInYCoord.setText("Add");
    btnSelectInArea.setText("Add");
    btnSelectAll.setText("Add all");
    
  }

  private void changeToRemoveButtons() {
    btnSelectFromFile.setText("Remove list from file");
    btnSelectFromGroup.setText("Remove");
    btnSelectInXCoord.setText("Remove");
    btnSelectInYCoord.setText("Remove");
    btnSelectInArea.setText("Remove");
    btnSelectAll.setText("Remove all");
    
  }

  private Set<Integer> readFileContent(File selectedFile) throws FileNotFoundException, IOException, IllegalArgumentException {
    Set<Integer> fileElements = new HashSet<>();
    try (BufferedReader fileReader = new BufferedReader(new FileReader(selectedFile))) {
      String line = fileReader.readLine();
      Boolean noBreak = true;
      while (line != null) {
        try {
          fileElements.add(Integer.parseInt(line));
        } catch (Exception e) {
          JOptionPane.showMessageDialog(this, "Invalid file.\n Format:\n" + "- It must contain only the elements tag\n" + "- It must have only one tag in each line", "Invalid File",
              JOptionPane.ERROR_MESSAGE);
          noBreak = false;
          throw new IllegalArgumentException();
        }
        line = fileReader.readLine();
      }

      if (noBreak) {
        return fileElements;
      } else {
        return null;
      }

    }

  }

}
