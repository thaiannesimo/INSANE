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

package br.ufmg.dees.insane.ui.rich.postp.view.dialog;

import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

/**
 * A class representing creation dialog on screen.<br>
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since april 2005
 */
public class InformationDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  private final ResourceBundle bundle;
  private GeneralInternalInterfacePostp intFrame;
  private ArrayList<Object> selection;
  private JTabbedPane jTabbedPane;
  private JScrollPane scroll;
  private JPanel mainPane;
  private JTextArea textArea;
  private JScrollPane scrollTextArea;
  private JPanel panel;
  private JButton closeButton;

  /**
   * The constructor of this class.
   * 
   * @param parent The parent interface.
   * @param selection The objects selected.
   */
  public InformationDialog(GeneralInternalInterfacePostp parent, ArrayList<Object> selection) {
    this.intFrame = parent;
    this.selection = selection;
    this.bundle = ResourceBundle.getBundle("UiRichPostp",
        parent.getLocale());
    this.setTitle(bundle.getString("dlgInformationTitle"));
    init();
    this.setVisible(true);
  }

  /**
   * Initialize the dialogs.
   */
  @SuppressWarnings("unchecked")
  public void init() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    jTabbedPane = new JTabbedPane();
    scroll = new JScrollPane();
    mainPane = (JPanel) this.getContentPane();

    scroll.setViewportView(jTabbedPane);
    mainPane.setLayout(null);

    for (int i = 0; i < selection.size(); i++) {
      this.initializeComponent((ArrayList<Object>)selection.get(i));
    }

    if (selection.size() == 0) {

      textArea = new JTextArea();
      textArea.setBackground(Color.black);
      textArea.setForeground(Color.GREEN);
      textArea.setCaretColor(Color.GREEN);
      textArea.setSelectedTextColor(Color.YELLOW);
      textArea.setSelectionColor(Color.LIGHT_GRAY);
      textArea.setEditable(false);
      scrollTextArea = new JScrollPane();
      scrollTextArea.setAutoscrolls(true);

      panel = new JPanel();

      String text = bundle.getString("dlgInformationText");

      textArea.setText(text);
      scrollTextArea.setViewportView(textArea);
      panel.setLayout(new BorderLayout(0, 0));
      panel.add(scrollTextArea, BorderLayout.CENTER);
      jTabbedPane.addTab(bundle.getString("dlgInformationWarning"), panel);
    }

    closeButton = new JButton(bundle.getString("dlgInformationClose"));

    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    addComponent(mainPane, scroll, 5, 5, 380, 270);
    addComponent(mainPane, closeButton, 160, 285, 80, 25);

    this.setTitle("Information");
    this.setAlwaysOnTop(true);
    this.setResizable(false);
    this.setSize(new Dimension(400, 350));
    this.setLocationRelativeTo(this.intFrame.getOwner());

  }

  /**
   * initializeComponent.
   * @param obj The object to be initialized.
   */
  private void initializeComponent(ArrayList<Object> selectedList) {

    
    for (int cont = 0; cont < selectedList.size(); cont++) {
      Object obj = selectedList.get(cont);
      
      if (obj instanceof Vertex) {
        textArea = new JTextArea();
        textArea.setBackground(Color.black);
        textArea.setForeground(Color.GREEN);
        textArea.setCaretColor(Color.GREEN);
        textArea.setSelectedTextColor(Color.YELLOW);
        textArea.setSelectionColor(Color.LIGHT_GRAY);
        textArea.setEditable(false);
        scrollTextArea = new JScrollPane();
        scrollTextArea.getVerticalScrollBar().setUnitIncrement(16);
        scrollTextArea.setAutoscrolls(true);

        panel = new JPanel();
        Vertex vertex = (Vertex) obj;

        String text = "";
        text += "  " + "Node: " + vertex.getId() + "\n";
        text += "\n";
        text += "  " + "Coords: \n";
        text += "  " + "X: " + vertex.getCoords().getX() + "\n" + "  " + "Y: " + vertex.getCoords().getY() + "\n" + "  "
            + "Z: " + vertex.getCoords().getZ() + "\n";
        text += "\n";
        text += "  " + "Values:\n";
        text += "  " + "Number of Values: " + (vertex.getKeys().size()) + "\n";

        for (int i = 0; i < vertex.getKeys().size(); i++) {
          text += "  " + vertex.getKeys().get(i) + ": " + vertex.getValue(vertex.getKeys().get(i)) + "\n";
        }

        textArea.setText(text);
        scrollTextArea.setViewportView(textArea);
        panel.setLayout(new BorderLayout(0, 0));
        panel.add(scrollTextArea, BorderLayout.CENTER);
        jTabbedPane.addTab("Node " + vertex.getId(), panel);
      }

      if (obj instanceof Face) {
        textArea = new JTextArea();
        textArea.setBackground(Color.black);
        textArea.setForeground(Color.GREEN);
        textArea.setCaretColor(Color.GREEN);
        textArea.setSelectedTextColor(Color.YELLOW);
        textArea.setSelectionColor(Color.LIGHT_GRAY);
        textArea.setEditable(false);
        scrollTextArea = new JScrollPane();
        scrollTextArea.setAutoscrolls(true);

        Face face = (Face) obj;
        panel = new JPanel();

        String text = "";
        text += "  " + "Element: " + face.getId() + "\n";
        text += "\n";
        text += "  " + "Incidence: \n";
        text += "  " + "Nodes: ";
        Loop loop;
        for (int i = 0; i < face.getLoopList().size(); i++) {
          loop = face.getLoopList().get(i);
          for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
            HalfEdge he = loop.getHalfEdgeList().get(j);
            Vertex v = he.getVertex();
            text += v.getId() + " ";
          }
        }
        text += "\n\n";
        for (int i = 0; i < face.getLoopList().size(); i++) {
          loop = face.getLoopList().get(i);
          for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
            HalfEdge he = loop.getHalfEdgeList().get(j);
            Vertex v = he.getVertex();
            text += "  " + "************************************\n";
            text += "  " + "Node " + v.getId() + "\n";
            text += "  " + "Coords: ";
            text += "X: " + v.getCoords().getX() + "  ";
            text += "Y: " + v.getCoords().getY() + "  ";
            text += "Z: " + v.getCoords().getZ() + "  ";
            text += "  " + "\n";
            for (int k = 0; k < v.getKeys().size(); k++) {
              text += "  " + v.getKeys().get(k) + ": " + v.getValue(v.getKeys().get(k)) + "\n";
            }
          }
          /*
           * for(int j=0;j<face.getInternalVertex().size();j++){ Vertex iV =
           * (Vertex)face.getInternalVertex().get(j); text+=" "+"\n";
           * text+=" "+"Node "+iV.getId()+"\n"; text+=" "+"Coords: "; text+="X:
           * "+iV.getCoords().x+" "; text+="Y: "+iV.getCoords().y+" "; text+="Z:
           * "+iV.getCoords().z+" "; text+=" "+"\n"; for(int
           * k=0;k<iV.getKeys().size()-1;k++){ text+=" "+iV.getKeys().get(k)+":
           * "+iV.getValue((String)iV.getKeys().get(k))+"\n"; } }
           */
        }

        textArea.setText(text);
        scrollTextArea.setViewportView(textArea);
        panel.setLayout(new BorderLayout(0, 0));
        panel.add(scrollTextArea, BorderLayout.CENTER);
        jTabbedPane.addTab("Element " + face.getId(), panel);

      }
      if (obj instanceof Edge) {

        textArea = new JTextArea();
        textArea.setBackground(Color.black);
        textArea.setForeground(Color.GREEN);
        textArea.setCaretColor(Color.GREEN);
        textArea.setSelectedTextColor(Color.YELLOW);
        textArea.setSelectionColor(Color.LIGHT_GRAY);
        textArea.setEditable(false);
        scrollTextArea = new JScrollPane();
        scrollTextArea.setAutoscrolls(true);

        Edge edge = (Edge) obj;
        panel = new JPanel();

        String text = "";
        text += "  " + "Element: " + edge.getId() + "\n";
        text += "\n";
        text += "  " + "Incidence: \n";
        text += "  " + "Nodes: ";

        HalfEdge heL = edge.getLeftHalfEdge();
        Vertex vL = heL.getVertex();
        HalfEdge heR = edge.getRightHalfEdge();
        Vertex vR = heR.getVertex();

        text += vL.getId() + " " + vR.getId();
        text += "\n\n";

        text += "  " + "************************************\n";
        text += "  " + "Node " + vL.getId() + "\n";
        text += "  " + "Coords: ";
        text += "X: " + vL.getCoords().getX() + "  ";
        text += "Y: " + vL.getCoords().getY() + "  ";
        text += "Z: " + vL.getCoords().getZ() + "  ";
        text += "  " + "\n";
        for (int k = 0; k < vL.getKeys().size(); k++) {
          text += "  " + vL.getKeys().get(k) + ": " + vL.getValue(vL.getKeys().get(k)) + "\n";
        }

        text += "  " + "************************************\n";
        text += "  " + "Node " + vR.getId() + "\n";
        text += "  " + "Coords: ";
        text += "X: " + vR.getCoords().getX() + "  ";
        text += "Y: " + vR.getCoords().getY() + "  ";
        text += "Z: " + vR.getCoords().getZ() + "  ";
        text += "  " + "\n";
        for (int k = 0; k < vR.getKeys().size(); k++) {
          text += "  " + vR.getKeys().get(k) + ": " + vR.getValue(vR.getKeys().get(k)) + "\n";
        }

        textArea.setText(text);
        scrollTextArea.setViewportView(textArea);
        panel.setLayout(new BorderLayout(0, 0));
        panel.add(scrollTextArea, BorderLayout.CENTER);
        jTabbedPane.addTab("Element " + edge.getId(), panel);

      }
      
      
      
    }
    


  }

  /**
   * Add Component Without a Layout Manager (Absolute Positioning).
   * 
   * @param container The frame container.
   * @param c The component to be added.
   * @param x The x position.
   * @param y The y position.
   * @param width The width of the component
   * @param height The height of the component
   */
  private void addComponent(Container container, Component c, int x, int y, int width, int height) {
    c.setBounds(x, y, width, height);
    container.add(c);
  }

  /**
   * Closes the dialog.
   */
  public void close() {
    selection = new ArrayList<>();
    ((IView) this.intFrame.getView()).getController().setSelections(new ArrayList<Object>());
    ((IView) this.intFrame.getView()).getController().setSelectedVerticesList(new ArrayList<Vertex>());
    ((IView) this.intFrame.getView()).getController().setSelectedEdgesList(new ArrayList<Edge>());
    ((IView) this.intFrame.getView()).getController().setSelectedFacesList(new ArrayList<Face>());
    ((IView) this.intFrame.getView()).getDrawingArea().recompose();
    this.dispose();
  }

  /**
   * The method returns the intFrame.
   * 
   * @return the intFrame
   */
  public GeneralInternalInterfacePostp getIntFrame() {
    return intFrame;
  }

  /**
   * Set InternalInterfacePostp to intFrame.
   * 
   * @param intFrame the intFrame to set
   */
  public void setIntFrame(GeneralInternalInterfacePostp intFrame) {
    this.intFrame = intFrame;
  }

  /**
   * The method returns the selection.
   * 
   * @return the selection
   */
  public ArrayList<Object> getSelection() {
    return selection;
  }

  /**
   * Set ArrayList to selection.
   * 
   * @param selection the selection to set
   */
  public void setSelection(ArrayList<Object> selection) {
    this.selection = selection;
  }

}
