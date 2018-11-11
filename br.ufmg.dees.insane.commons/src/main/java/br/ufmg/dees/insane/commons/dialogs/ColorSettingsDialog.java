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

package br.ufmg.dees.insane.commons.dialogs;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * This is the dialog box for the ColorSettingsCommand. It allows the user to
 * choose the colors of the elements.
 * 
 * @author Carlos Belem, Debora Cordeiro
 * @since 22 abr 2009
 */
public class ColorSettingsDialog extends JDialog {

  private static final long serialVersionUID = 1L;
  private ResourceBundle bundle;

  // labels
  private JLabel labelColorVertices;
  private JLabel labelColorCtrlPts;
  private JLabel labelColorEdges;
  private JLabel labelColorFaces;
  private JLabel labelColorFacesId;
  private JLabel labelColorDrawingArea;
  private JLabel labelColorGrid;
  private JLabel labelColorSelectionsV;
  private JLabel labelColorSelectionsE;
  private JLabel labelColorSelectionsF;

  // buttons
  private JButton btnColorVertices;
  private JButton btnColorCtrlPts;
  private JButton btnColorEdges;
  private JButton btnColorFaces;
  private JButton btnColorFacesId;
  private JButton btnColorDrawingArea;
  private JButton btnColorGrid;
  private JButton btnColorSelectionsV;
  private JButton btnColorSelectionsE;
  private JButton btnColorSelectionsF;

  private JPanel panel;
  private InternalInterface intFrame;
  private ViewState state;

  /**
   * The constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public ColorSettingsDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.state = (ViewState) ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    if (hasFaces) {
      initComponents();
    } else {
      initComponents2();
    }

  }

  /**
   * The constructor initializes this dialog if the model has faces.
   */
  private void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.setSize(new Dimension(280, 370));
    this.setPreferredSize(new Dimension(280, 370));
    this.setMaximumSize(new Dimension(280, 370));
    this.setMinimumSize(new Dimension(280, 370));

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgCSTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCSElements"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 260, 330);
    getContentPane().add(panel);

    // ------- labels ------- //
    // vertices
    labelColorVertices = new JLabel();
    labelColorVertices.setText(bundle.getString("dlgCSVertices"));
    labelColorVertices.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorVertices);
    labelColorVertices.setBounds(10, 20, 120, 25);

    // control points
    labelColorCtrlPts = new JLabel();
    labelColorCtrlPts.setText(bundle.getString("dlgCSCtrl"));
    labelColorCtrlPts.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorCtrlPts);
    labelColorCtrlPts.setBounds(10, 50, 120, 25);

    // edges
    labelColorEdges = new JLabel();
    labelColorEdges.setText(bundle.getString("dlgCSEdges"));
    labelColorEdges.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorEdges);
    labelColorEdges.setBounds(10, 80, 120, 25);

    // faces
    labelColorFaces = new JLabel();
    labelColorFaces.setText("Faces");
    labelColorFaces.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorFaces);
    labelColorFaces.setBounds(10, 110, 120, 25);

    // faces' ids
    labelColorFacesId = new JLabel();
    labelColorFacesId.setText(bundle.getString("dlgCSFId"));
    labelColorFacesId.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorFacesId);
    labelColorFacesId.setBounds(10, 140, 120, 25);

    // drawing area
    labelColorDrawingArea = new JLabel();
    labelColorDrawingArea.setText(bundle.getString("dlgCSDA"));
    labelColorDrawingArea.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorDrawingArea);
    labelColorDrawingArea.setBounds(10, 170, 120, 25);

    // grid
    labelColorGrid = new JLabel();
    labelColorGrid.setText(bundle.getString("dlgCSGrid"));
    labelColorGrid.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorGrid);
    labelColorGrid.setBounds(10, 200, 120, 25);

    // selections (vertices)
    labelColorSelectionsV = new JLabel();
    labelColorSelectionsV.setText(bundle.getString("dlgCSSelV"));
    labelColorSelectionsV.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorSelectionsV);
    labelColorSelectionsV.setBounds(10, 230, 120, 25);

    // selections (edges)
    labelColorSelectionsE = new JLabel();
    labelColorSelectionsE.setText(bundle.getString("dlgCSSelE"));
    labelColorSelectionsE.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorSelectionsE);
    labelColorSelectionsE.setBounds(10, 260, 120, 25);

    // selections (faces)
    labelColorSelectionsF = new JLabel();
    labelColorSelectionsF.setText(bundle.getString("dlgCSSelF"));
    labelColorSelectionsF.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorSelectionsF);
    labelColorSelectionsF.setBounds(10, 290, 120, 25);

    // ------- buttons ------- //
    // vertices
    btnColorVertices = new JButton();
    btnColorVertices.setBackground(state.getVertexVisualizable().getColor());
    btnColorVertices.setBounds(130, 20, 100, 25);
    btnColorVertices.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorVertices.setBackground(JColorChooser.showDialog(intFrame, "", btnColorVertices.getBackground()));
        state.getVertexVisualizable().setColor(btnColorVertices.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorVertices);

    // control points
    btnColorCtrlPts = new JButton();
    btnColorCtrlPts.setBackground(state.getVertexVisualizable().getCtrlPtsColor());
    btnColorCtrlPts.setBounds(130, 50, 100, 25);
    btnColorCtrlPts.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorCtrlPts.setBackground(JColorChooser.showDialog(intFrame, "", btnColorCtrlPts.getBackground()));
        state.getVertexVisualizable().setCtrlPtsColor(btnColorCtrlPts.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorCtrlPts);

    // edges
    btnColorEdges = new JButton();
    btnColorEdges.setBackground(state.getEdgeVisualizable().getColor());
    btnColorEdges.setBounds(130, 80, 100, 25);
    btnColorEdges.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorEdges.setBackground(JColorChooser.showDialog(intFrame, "", btnColorEdges.getBackground()));
        state.getEdgeVisualizable().setColor(btnColorEdges.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorEdges);

    // faces
    btnColorFaces = new JButton();
    btnColorFaces.setBackground(state.getFaceVisualizable().getColor());
    btnColorFaces.setBounds(130, 110, 100, 25);
    btnColorFaces.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorFaces.setBackground(JColorChooser.showDialog(intFrame, "", btnColorFaces.getBackground()));
        state.getFaceVisualizable().setColor(btnColorFaces.getBackground());
        state.getFaceVisualizable().getColorBodyList().put("colorCrossSection", btnColorFaces.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorFaces);

    // faces' Ids
    btnColorFacesId = new JButton();
    btnColorFacesId.setBackground(state.getFaceVisualizable().getLabelColor());
    btnColorFacesId.setBounds(130, 140, 100, 25);
    btnColorFacesId.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorFacesId.setBackground(JColorChooser.showDialog(intFrame, "", btnColorFacesId.getBackground()));
        state.getFaceVisualizable().setLabelColor(btnColorFacesId.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorFacesId);

    // drawing area
    btnColorDrawingArea = new JButton();
    btnColorDrawingArea.setBackground(state.getBgcolor());
    btnColorDrawingArea.setBounds(130, 170, 100, 25);
    btnColorDrawingArea.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorDrawingArea.setBackground(JColorChooser.showDialog(intFrame, "", btnColorDrawingArea.getBackground()));
        state.setBgcolor(btnColorDrawingArea.getBackground());
        state.setLimitsHasChanged(true);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorDrawingArea);

    // grid
    btnColorGrid = new JButton();
    btnColorGrid.setBackground(state.getGridColor());
    btnColorGrid.setBounds(130, 200, 100, 25);
    btnColorGrid.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorGrid.setBackground(JColorChooser.showDialog(intFrame, "", btnColorGrid.getBackground()));
        state.setGridColor(btnColorGrid.getBackground());
        state.setLimitsHasChanged(true);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorGrid);

    // selections (vertices)
    btnColorSelectionsV = new JButton();
    btnColorSelectionsV.setBackground(state.getSelectionVisualizable().getVertexSelectedColor());
    btnColorSelectionsV.setBounds(130, 230, 100, 25);
    btnColorSelectionsV.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorSelectionsV.setBackground(JColorChooser.showDialog(intFrame, "", btnColorSelectionsV.getBackground()));
        state.getSelectionVisualizable().setVertexSelectedColor(btnColorSelectionsV.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorSelectionsV);

    // selections (edges)
    btnColorSelectionsE = new JButton();
    btnColorSelectionsE.setBackground(state.getSelectionVisualizable().getEdgeSelectedColor());
    btnColorSelectionsE.setBounds(130, 260, 100, 25);
    btnColorSelectionsE.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorSelectionsE.setBackground(JColorChooser.showDialog(intFrame, "", btnColorSelectionsE.getBackground()));
        state.getSelectionVisualizable().setEdgeSelectedColor(btnColorSelectionsE.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorSelectionsE);

    // selections (faces)
    btnColorSelectionsF = new JButton();
    btnColorSelectionsF.setBackground(state.getSelectionVisualizable().getFaceSelectedColor());
    btnColorSelectionsF.setBounds(130, 290, 100, 25);
    btnColorSelectionsF.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorSelectionsF.setBackground(JColorChooser.showDialog(intFrame, "", btnColorSelectionsF.getBackground()));
        state.getSelectionVisualizable().setFaceSelectedColor(btnColorSelectionsF.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorSelectionsF);

  }

  /**
   * The constructor initializes this dialog if the model has not faces.
   */
  private void initComponents2() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.setSize(new Dimension(253, 273));
    this.setPreferredSize(new Dimension(253, 273));
    this.setMaximumSize(new Dimension(253, 273));
    this.setMinimumSize(new Dimension(253, 273));

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgCSTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCSElements"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 240, 235);
    getContentPane().add(panel);

    // ------- labels ------- //
    // vertices
    labelColorVertices = new JLabel();
    labelColorVertices.setText(bundle.getString("dlgCSVertices"));
    labelColorVertices.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorVertices);
    labelColorVertices.setBounds(10, 20, 120, 25);

    // control points
    labelColorCtrlPts = new JLabel();
    labelColorCtrlPts.setText(bundle.getString("dlgCSCtrl"));
    labelColorCtrlPts.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorCtrlPts);
    labelColorCtrlPts.setBounds(10, 50, 120, 25);

    // edges
    labelColorEdges = new JLabel();
    labelColorEdges.setText(bundle.getString("dlgCSEdges"));
    labelColorEdges.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorEdges);
    labelColorEdges.setBounds(10, 80, 120, 25);

    // drawing area
    labelColorDrawingArea = new JLabel();
    labelColorDrawingArea.setText(bundle.getString("dlgCSDA"));
    labelColorDrawingArea.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorDrawingArea);
    labelColorDrawingArea.setBounds(10, 110, 120, 25);

    // grid
    labelColorGrid = new JLabel();
    labelColorGrid.setText(bundle.getString("dlgCSGrid"));
    labelColorGrid.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorGrid);
    labelColorGrid.setBounds(10, 140, 120, 25);

    // selections (vertices)
    labelColorSelectionsV = new JLabel();
    labelColorSelectionsV.setText(bundle.getString("dlgCSSelV"));
    labelColorSelectionsV.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorSelectionsV);
    labelColorSelectionsV.setBounds(10, 170, 120, 25);

    // selections (edges)
    labelColorSelectionsE = new JLabel();
    labelColorSelectionsE.setText(bundle.getString("dlgCSSelE"));
    labelColorSelectionsE.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelColorSelectionsE);
    labelColorSelectionsE.setBounds(10, 200, 120, 25);

    // ------- buttons ------- //
    // vertices
    btnColorVertices = new JButton();
    btnColorVertices.setBackground(state.getVertexVisualizable().getColor());
    btnColorVertices.setBounds(130, 20, 100, 25);
    btnColorVertices.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorVertices.setBackground(JColorChooser.showDialog(intFrame, "", btnColorVertices.getBackground()));
        state.getVertexVisualizable().setColor(btnColorVertices.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorVertices);

    // control points
    btnColorCtrlPts = new JButton();
    btnColorCtrlPts.setBackground(state.getVertexVisualizable().getCtrlPtsColor());
    btnColorCtrlPts.setBounds(130, 50, 100, 25);
    btnColorCtrlPts.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorCtrlPts.setBackground(JColorChooser.showDialog(intFrame, "", btnColorCtrlPts.getBackground()));
        state.getVertexVisualizable().setCtrlPtsColor(btnColorCtrlPts.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorCtrlPts);

    // edges
    btnColorEdges = new JButton();
    btnColorEdges.setBackground(state.getEdgeVisualizable().getColor());
    btnColorEdges.setBounds(130, 80, 100, 25);
    btnColorEdges.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorEdges.setBackground(JColorChooser.showDialog(intFrame, "", btnColorEdges.getBackground()));
        state.getEdgeVisualizable().setColor(btnColorEdges.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorEdges);

    // drawing area
    btnColorDrawingArea = new JButton();
    btnColorDrawingArea.setBackground(state.getBgcolor());
    btnColorDrawingArea.setBounds(130, 110, 100, 25);
    btnColorDrawingArea.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorDrawingArea.setBackground(JColorChooser.showDialog(intFrame, "", btnColorDrawingArea.getBackground()));
        state.setBgcolor(btnColorDrawingArea.getBackground());
        state.setLimitsHasChanged(true);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorDrawingArea);

    // grid
    btnColorGrid = new JButton();
    btnColorGrid.setBackground(state.getGridColor());
    btnColorGrid.setBounds(130, 140, 100, 25);
    btnColorGrid.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorGrid.setBackground(JColorChooser.showDialog(intFrame, "", btnColorGrid.getBackground()));
        state.setGridColor(btnColorGrid.getBackground());
        state.setLimitsHasChanged(true);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorGrid);

    // selections (vertices)
    btnColorSelectionsV = new JButton();
    btnColorSelectionsV.setBackground(state.getSelectionVisualizable().getVertexSelectedColor());
    btnColorSelectionsV.setBounds(130, 170, 100, 25);
    btnColorSelectionsV.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorSelectionsV.setBackground(JColorChooser.showDialog(intFrame, "", btnColorSelectionsV.getBackground()));
        state.getSelectionVisualizable().setVertexSelectedColor(btnColorSelectionsV.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorSelectionsV);

    // selections (edges)
    btnColorSelectionsE = new JButton();
    btnColorSelectionsE.setBackground(state.getSelectionVisualizable().getEdgeSelectedColor());
    btnColorSelectionsE.setBounds(130, 200, 100, 25);
    btnColorSelectionsE.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorSelectionsE.setBackground(JColorChooser.showDialog(intFrame, "", btnColorSelectionsE.getBackground()));
        state.getSelectionVisualizable().setEdgeSelectedColor(btnColorSelectionsE.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    panel.add(btnColorSelectionsE);
  }
  
}