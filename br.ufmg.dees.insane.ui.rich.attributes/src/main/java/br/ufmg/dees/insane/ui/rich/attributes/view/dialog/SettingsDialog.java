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

package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.PreDisplacementsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ReleasesVisualizable;
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SelectionVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SpringsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;

import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to manage the settings (attributes).
 * 
 * @author Carlos Belem e Debora Cordeiro
 * @since 14 January 2010
 */
public class SettingsDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  private InternalInterface intFrame;
  private ResourceBundle bundle;
  private ViewState state;

  private int width, height;
  private JTabbedPane tabbedPane;
  private boolean hasFaces;
  private JCheckBox applyToAllViews;

  private VertexVisualizable vertexVisualizable;
  private EdgeVisualizable edgeVisualizable;
  private FaceVisualizable faceVisualizable;
  private SelectionVisualizable selectionVisualizable;

  private RestraintsVisualizable restraintsVisualizable;
  private SpringsVisualizable springsVisualizable;
  private PreDisplacementsVisualizable preDisplacementsVisualizable;
  private NodalLoadVisualizable nodalLoadVisualizable;

  private ReleasesVisualizable releasesVisualizable;
  private ElementLoadVisualizable elementLoadVisualizable;

  private boolean vOn, eOn, fOn, vID, eID, fID, vSel, eSel, fSel;
  private boolean vCoords, eControl, fOpaque;
  private int vMark;
  private float eWidth, fTransparencyValue;
  private int vFontSize, eFontSize, fFontSize;
  private Color vColorUS, vColorS, eColorUS, eColorS, fColorUS, fColorS;
  private boolean showRestraints, showSprings, showPreDisp, showNodalLoads;
  private boolean showReleases, showTemperature, showCrossSectionID, showElementLoads;

  private boolean vOnFINAL, eOnFINAL, fOnFINAL, vIDFINAL, eIDFINAL, fIDFINAL, vSelFINAL, eSelFINAL, fSelFINAL;
  private boolean vCoordsFINAL, eControlFINAL, fOpaqueFINAL;
  private int vMarkFINAL;
  private float eWidthFINAL, fTransparencyValueFINAL;
  private int vFontSizeFINAL, eFontSizeFINAL, fFontSizeFINAL;
  private Color vColorUSFINAL, vColorSFINAL, eColorUSFINAL, eColorSFINAL, fColorUSFINAL, fColorSFINAL;
  private boolean showRestraintsFINAL, showSpringsFINAL, showPreDispFINAL, showNodalLoadsFINAL;
  private boolean showReleasesFINAL, showTemperatureFINAL, showCrossSectionIDFINAL, showElementLoadsFINAL;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public SettingsDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);

    this.intFrame = parent;
    this.state = (ViewState) ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());

    this.vertexVisualizable = state.getVertexVisualizable();
    this.edgeVisualizable = state.getEdgeVisualizable();
    this.faceVisualizable = state.getFaceVisualizable();
    this.selectionVisualizable = state.getSelectionVisualizable();
    this.nodalLoadVisualizable = state.getNodalLoadVisualizable();
    this.elementLoadVisualizable = state.getElementLoadVisualizable();
    this.restraintsVisualizable = state.getRestraintsVisualizable();
    this.releasesVisualizable = state.getReleasesVisualizable();
    this.preDisplacementsVisualizable = state.getPreDisplacementsVisualizable();
    this.springsVisualizable = state.getSpringsVisualizable();

    this.width = 300;
    this.height = 410;
    this.hasFaces = hasFaces;

    getInitialStatus();
    initComponents();
  }

  /**
   * Initializes the components of the dialog.
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.setDimensionComponent(this, new Dimension(width, height));
    this.setResizable(false);
    this.setTitle(bundle.getString("dlgSTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    tabbedPane = new JTabbedPane();
    this.setDimensionComponent(tabbedPane, new Dimension(width, height - 90));
    tabbedPane.add(bundle.getString("dlgCEPanelVertices"), getTabVertices());
    tabbedPane.add(bundle.getString("dlgCEPanelEdges"), getTabEdges());
    if (hasFaces) {
      tabbedPane.add("Faces", getTabFaces());
    }
    tabbedPane.add(bundle.getString("dlgCEPanelAttributes"), getTabAttributes());

    applyToAllViews = new JCheckBox();
    applyToAllViews.setText(bundle.getString("dlgSApply"));
    applyToAllViews.setFont(new Font("Arial", Font.PLAIN, 11));
    applyToAllViews.setBounds(10, 0, width, 25);
    applyToAllViews.setEnabled(false);

    JPanel panelApply = new JPanel();
    panelApply.setLayout(null);
    this.setDimensionComponent(panelApply, new Dimension(width - 20, 25));
    panelApply.add(applyToAllViews);

    getContentPane().add(BorderLayout.NORTH, tabbedPane);
    getContentPane().add(BorderLayout.CENTER, this.getPanelButtons());
    getContentPane().add(BorderLayout.SOUTH, panelApply);
  }

  /**
   * Returns the vertices configurations dialog.
   * 
   * @return verticesPanel
   */
  private JPanel getTabVertices() {

    Dimension dim1 = new Dimension(width - 20, 120);
    Dimension dim2 = new Dimension(width - 20, 80);
    Dimension dim3 = new Dimension(width - 20, 70);

    JPanel verticesPanel = new JPanel();

    JPanel generalPanel = new JPanel();
    final JCheckBox show = new JCheckBox();
    final JCheckBox selectable = new JCheckBox();
    final JLabel markSize = new JLabel();
    final JComboBox<String> markSizeValues = new JComboBox<String>();
    final JCheckBox coords = new JCheckBox();

    JPanel colorsPanel = new JPanel();
    final JLabel unselected = new JLabel();
    final JButton unselectedColor = new JButton();
    final JLabel selected = new JLabel();
    final JButton selectedColor = new JButton();

    JPanel idPanel = new JPanel();
    final JCheckBox idOn = new JCheckBox();
    final JLabel fontSize = new JLabel();
    final JComboBox<String> fontSizeOptions = new JComboBox<String>();

    generalPanel.setLayout(null);
    generalPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSGeneral"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(generalPanel, dim1);

    show.setText(bundle.getString("dlgSShowV"));
    show.setFont(new Font("Arial", Font.PLAIN, 11));
    show.setBounds(10, 15, width - 50, 25);
    show.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (show.isSelected()) {
          vertexVisualizable.setIsOn(true);
          selectable.setEnabled(true);
          markSize.setEnabled(true);
          markSizeValues.setEnabled(true);
          coords.setEnabled(true);
          unselected.setEnabled(true);
          unselectedColor.setEnabled(true);
          selected.setEnabled(true);
          selectedColor.setEnabled(true);
          idOn.setEnabled(true);
          fontSize.setEnabled(true);
          fontSizeOptions.setEnabled(true);
        } else {
          vertexVisualizable.setIsOn(false);
          selectable.setEnabled(false);
          markSize.setEnabled(false);
          markSizeValues.setEnabled(false);
          coords.setEnabled(false);
          unselected.setEnabled(false);
          unselectedColor.setEnabled(false);
          selected.setEnabled(false);
          selectedColor.setEnabled(false);
          idOn.setEnabled(false);
          fontSize.setEnabled(false);
          fontSizeOptions.setEnabled(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vOnFINAL = show.isSelected();
        setVisible(true);
      }
    });
    if (vOn) {
      show.setSelected(true);
    }
    vOnFINAL = show.isSelected();
    generalPanel.add(show);

    selectable.setText(bundle.getString("dlgSSelecV"));
    selectable.setFont(new Font("Arial", Font.PLAIN, 11));
    selectable.setBounds(10, 40, width - 50, 25);
    selectable.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (selectable.isSelected()) {
          vertexVisualizable.setSelectable(true);
        } else {
          vertexVisualizable.setSelectable(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vSelFINAL = selectable.isSelected();
        setVisible(true);
      }
    });
    if (vSel) {
      selectable.setSelected(true);
    }
    if (vOn) {
      selectable.setEnabled(true);
    } else {
      selectable.setEnabled(false);
    }
    vSelFINAL = selectable.isSelected();
    generalPanel.add(selectable);

    markSize.setText(bundle.getString("dlgSMarkSize"));
    markSize.setFont(new Font("Arial", Font.PLAIN, 11));
    markSize.setBounds(15, 65, width - 50, 25);
    if (vOn) {
      markSize.setEnabled(true);
    } else {
      markSize.setEnabled(false);
    }
    generalPanel.add(markSize);

    for (int i = 0; i < 10; i++) {
      markSizeValues.addItem((i + 1) + "");
    }
    markSizeValues.setFont(new Font("Arial", Font.PLAIN, 11));
    markSizeValues.setBounds(105, 65, 105, 25);
    markSizeValues.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        vertexVisualizable.setMarkSize(markSizeValues.getSelectedIndex() + 1);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vMarkFINAL = (markSizeValues.getSelectedIndex() + 1);
        setVisible(true);
      }
    });
    markSizeValues.setSelectedIndex(vMark - 1);
    if (vOn) {
      markSizeValues.setEnabled(true);
    } else {
      markSizeValues.setEnabled(false);
    }
    vMarkFINAL = (markSizeValues.getSelectedIndex() + 1);
    generalPanel.add(markSizeValues);

    coords.setText(bundle.getString("dlgSShowCoords"));
    coords.setFont(new Font("Arial", Font.PLAIN, 11));
    coords.setBounds(10, 90, width - 50, 25);
    coords.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (coords.isSelected()) {
          vertexVisualizable.setCoordsOn(true);
        } else {
          vertexVisualizable.setCoordsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vCoordsFINAL = coords.isSelected();
        setVisible(true);
      }
    });
    if (vCoords) {
      coords.setSelected(true);
    }
    if (vOn) {
      coords.setEnabled(true);
    } else {
      coords.setEnabled(false);
    }
    vCoordsFINAL = coords.isSelected();
    generalPanel.add(coords);

    colorsPanel.setLayout(null);
    colorsPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSColors"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(colorsPanel, dim2);

    unselected.setText(bundle.getString("dlgSUnselected"));
    unselected.setFont(new Font("Arial", Font.PLAIN, 11));
    unselected.setBounds(15, 15, width - 50, 25);
    if (vOn) {
      unselected.setEnabled(true);
    } else {
      unselected.setEnabled(false);
    }
    colorsPanel.add(unselected);

    unselectedColor.setBackground(vColorUS);
    unselectedColor.setBounds(105, 15, 105, 25);
    unselectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        unselectedColor.setBackground(JColorChooser.showDialog(intFrame, "", unselectedColor.getBackground()));
        vertexVisualizable.setColor(unselectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vColorUSFINAL = unselectedColor.getBackground();
        setVisible(true);
      }
    });
    unselectedColor.setBackground(vColorUS);
    if (vOn) {
      unselectedColor.setEnabled(true);
    } else {
      unselectedColor.setEnabled(false);
    }
    vColorUSFINAL = unselectedColor.getBackground();
    colorsPanel.add(unselectedColor);

    selected.setText(bundle.getString("dlgSSelected"));
    selected.setFont(new Font("Arial", Font.PLAIN, 11));
    selected.setBounds(15, 45, width - 50, 25);
    if (vOn) {
      selected.setEnabled(true);
    } else {
      selected.setEnabled(false);
    }
    colorsPanel.add(selected);

    selectedColor.setBackground(vColorS);
    selectedColor.setBounds(105, 45, 105, 25);
    selectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        selectedColor.setBackground(JColorChooser.showDialog(intFrame, "", selectedColor.getBackground()));
        selectionVisualizable.setVertexSelectedColor(selectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vColorSFINAL = selectedColor.getBackground();
        setVisible(true);
      }
    });
    selectedColor.setBackground(vColorS);
    if (vOn) {
      selectedColor.setEnabled(true);
    } else {
      selectedColor.setEnabled(false);
    }
    vColorSFINAL = selectedColor.getBackground();
    colorsPanel.add(selectedColor);

    idPanel.setLayout(null);
    idPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSID"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(idPanel, dim3);

    idOn.setText(bundle.getString("dlgSIDOnOff"));
    idOn.setFont(new Font("Arial", Font.PLAIN, 11));
    idOn.setBounds(10, 15, width - 50, 25);
    idOn.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (idOn.isSelected()) {
          vertexVisualizable.setLabelOn(true);
        } else {
          vertexVisualizable.setLabelOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vIDFINAL = idOn.isSelected();
        setVisible(true);
      }
    });
    if (vID) {
      idOn.setSelected(true);
    }
    if (vOn) {
      idOn.setEnabled(true);
    } else {
      idOn.setEnabled(false);
    }
    vIDFINAL = idOn.isSelected();
    idPanel.add(idOn);

    fontSize.setText(bundle.getString("dlgSFontSize"));
    fontSize.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSize.setBounds(15, 40, width - 50, 25);
    if (vOn) {
      fontSize.setEnabled(true);
    } else {
      fontSize.setEnabled(false);
    }
    idPanel.add(fontSize);

    fontSizeOptions.addItem(bundle.getString("dlgSFontS"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontR"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontL"));
    fontSizeOptions.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSizeOptions.setBounds(105, 40, 105, 25);
    fontSizeOptions.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (fontSizeOptions.getSelectedIndex() == 0) {
          vertexVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_10);
          vFontSizeFINAL = GLUT.BITMAP_HELVETICA_10;
        } else if (fontSizeOptions.getSelectedIndex() == 1) {
          vertexVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_12);
          vFontSizeFINAL = GLUT.BITMAP_HELVETICA_12;
        } else {
          vertexVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_18);
          vFontSizeFINAL = GLUT.BITMAP_HELVETICA_18;
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    if (vFontSize == GLUT.BITMAP_HELVETICA_10) {
      fontSizeOptions.setSelectedIndex(0);
    } else if (vFontSize == GLUT.BITMAP_HELVETICA_12) {
      fontSizeOptions.setSelectedIndex(1);
    } else if (vFontSize == GLUT.BITMAP_HELVETICA_18) {
      fontSizeOptions.setSelectedIndex(2);
    }
    if (vOn) {
      fontSizeOptions.setEnabled(true);
    } else {
      fontSizeOptions.setEnabled(false);
    }
    if (fontSizeOptions.getSelectedIndex() == 0) {
      vFontSizeFINAL = GLUT.BITMAP_HELVETICA_10;
    } else if (fontSizeOptions.getSelectedIndex() == 1) {
      vFontSizeFINAL = GLUT.BITMAP_HELVETICA_12;
    } else {
      vFontSizeFINAL = GLUT.BITMAP_HELVETICA_18;
    }
    idPanel.add(fontSizeOptions);

    verticesPanel.add(BorderLayout.NORTH, generalPanel);
    verticesPanel.add(BorderLayout.CENTER, colorsPanel);
    verticesPanel.add(BorderLayout.SOUTH, idPanel);

    return verticesPanel;
  }

  /**
   * Returns the edges configurations dialog.
   * 
   * @return edgesPanel
   */
  private JPanel getTabEdges() {

    Dimension dim1 = new Dimension(width - 20, 120);
    Dimension dim2 = new Dimension(width - 20, 80);
    Dimension dim3 = new Dimension(width - 20, 70);

    JPanel edgesPanel = new JPanel();

    JPanel generalPanel = new JPanel();
    final JCheckBox show = new JCheckBox();
    final JCheckBox selectable = new JCheckBox();
    final JLabel thickness = new JLabel();
    final JComboBox<String> thicknessValues = new JComboBox<String>();
    final JCheckBox ctrlPts = new JCheckBox();

    JPanel colorsPanel = new JPanel();
    final JLabel unselected = new JLabel();
    final JButton unselectedColor = new JButton();
    final JLabel selected = new JLabel();
    final JButton selectedColor = new JButton();

    JPanel idPanel = new JPanel();
    final JCheckBox idOn = new JCheckBox();
    final JLabel fontSize = new JLabel();
    final JComboBox<String> fontSizeOptions = new JComboBox<String>();

    generalPanel.setLayout(null);
    generalPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSGeneral"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(generalPanel, dim1);

    show.setText(bundle.getString("dlgSShowE"));
    show.setFont(new Font("Arial", Font.PLAIN, 11));
    show.setBounds(10, 15, width - 50, 25);
    show.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (show.isSelected()) {
          edgeVisualizable.setIsOn(true);
          selectable.setEnabled(true);
          thickness.setEnabled(true);
          thicknessValues.setEnabled(true);
          ctrlPts.setEnabled(true);
          unselected.setEnabled(true);
          unselectedColor.setEnabled(true);
          selected.setEnabled(true);
          selectedColor.setEnabled(true);
          idOn.setEnabled(true);
          fontSize.setEnabled(true);
          fontSizeOptions.setEnabled(true);
        } else {
          edgeVisualizable.setIsOn(false);
          selectable.setEnabled(false);
          thickness.setEnabled(false);
          thicknessValues.setEnabled(false);
          ctrlPts.setEnabled(false);
          unselected.setEnabled(false);
          unselectedColor.setEnabled(false);
          selected.setEnabled(false);
          selectedColor.setEnabled(false);
          idOn.setEnabled(false);
          fontSize.setEnabled(false);
          fontSizeOptions.setEnabled(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eOnFINAL = show.isSelected();
        setVisible(true);
      }
    });
    if (eOn) {
      show.setSelected(true);
    }
    eOnFINAL = show.isSelected();
    generalPanel.add(show);

    selectable.setText(bundle.getString("dlgSSelecE"));
    selectable.setFont(new Font("Arial", Font.PLAIN, 11));
    selectable.setBounds(10, 40, width - 50, 25);
    selectable.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (selectable.isSelected()) {
          edgeVisualizable.setSelectable(true);
        } else {
          edgeVisualizable.setSelectable(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eSelFINAL = selectable.isSelected();
        setVisible(true);
      }
    });
    if (eSel) {
      selectable.setSelected(true);
    }
    if (eOn) {
      selectable.setEnabled(true);
    } else {
      selectable.setEnabled(false);
    }
    eSelFINAL = selectable.isSelected();
    generalPanel.add(selectable);

    thickness.setText(bundle.getString("dlgSThickness"));
    thickness.setFont(new Font("Arial", Font.PLAIN, 11));
    thickness.setBounds(15, 65, width - 50, 25);
    if (eOn) {
      thickness.setEnabled(true);
    } else {
      thickness.setEnabled(false);
    }
    generalPanel.add(thickness);

    for (int i = 0; i < 5; i++) {
      thicknessValues.addItem((i + 1) + "");
    }
    thicknessValues.setFont(new Font("Arial", Font.PLAIN, 11));
    thicknessValues.setBounds(105, 65, 105, 25);
    thicknessValues.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        edgeVisualizable.setWidth(thicknessValues.getSelectedIndex() + 1);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eWidthFINAL = (thicknessValues.getSelectedIndex() + 1);
        setVisible(true);
      }
    });
    thicknessValues.setSelectedIndex((int) eWidth - 1);
    if (eOn) {
      thicknessValues.setEnabled(true);
    } else {
      thicknessValues.setEnabled(false);
    }
    eWidthFINAL = (thicknessValues.getSelectedIndex() + 1);
    generalPanel.add(thicknessValues);

    ctrlPts.setText(bundle.getString("dlgSShowCtrl"));
    ctrlPts.setFont(new Font("Arial", Font.PLAIN, 11));
    ctrlPts.setBounds(10, 90, width - 50, 25);
    ctrlPts.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (ctrlPts.isSelected()) {
          vertexVisualizable.setCtrlPtsOn(true);
        } else {
          vertexVisualizable.setCtrlPtsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eControlFINAL = ctrlPts.isSelected();
        setVisible(true);
      }
    });
    if (eControl) {
      ctrlPts.setSelected(true);
    }
    if (eOn) {
      ctrlPts.setEnabled(true);
    } else {
      ctrlPts.setEnabled(false);
    }
    eControlFINAL = ctrlPts.isSelected();
    generalPanel.add(ctrlPts);

    colorsPanel.setLayout(null);
    colorsPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSColors"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(colorsPanel, dim2);

    unselected.setText(bundle.getString("dlgSUnselected"));
    unselected.setFont(new Font("Arial", Font.PLAIN, 11));
    unselected.setBounds(15, 15, width - 50, 25);
    if (eOn) {
      unselected.setEnabled(true);
    } else {
      unselected.setEnabled(false);
    }
    colorsPanel.add(unselected);

    unselectedColor.setBackground(eColorUS);
    unselectedColor.setBounds(105, 15, 105, 25);
    unselectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        unselectedColor.setBackground(JColorChooser.showDialog(intFrame, "", unselectedColor.getBackground()));
        edgeVisualizable.setColor(unselectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eColorUSFINAL = unselectedColor.getBackground();
        setVisible(true);
      }
    });
    unselectedColor.setBackground(eColorUS);
    if (eOn) {
      unselectedColor.setEnabled(true);
    } else {
      unselectedColor.setEnabled(false);
    }
    eColorUSFINAL = unselectedColor.getBackground();
    colorsPanel.add(unselectedColor);

    selected.setText(bundle.getString("dlgSSelected"));
    selected.setFont(new Font("Arial", Font.PLAIN, 11));
    selected.setBounds(15, 45, width - 50, 25);
    if (eOn) {
      selected.setEnabled(true);
    } else {
      selected.setEnabled(false);
    }
    colorsPanel.add(selected);

    selectedColor.setBackground(eColorS);
    selectedColor.setBounds(105, 45, 105, 25);
    selectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        selectedColor.setBackground(JColorChooser.showDialog(intFrame, "", selectedColor.getBackground()));
        selectionVisualizable.setEdgeSelectedColor(selectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eColorSFINAL = selectedColor.getBackground();
        setVisible(true);
      }
    });
    selectedColor.setBackground(eColorS);
    if (eOn) {
      selectedColor.setEnabled(true);
    } else {
      selectedColor.setEnabled(false);
    }
    eColorSFINAL = selectedColor.getBackground();
    colorsPanel.add(selectedColor);

    idPanel.setLayout(null);
    idPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSID"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(idPanel, dim3);

    idOn.setText(bundle.getString("dlgSIDOnOff"));
    idOn.setFont(new Font("Arial", Font.PLAIN, 11));
    idOn.setBounds(10, 15, width - 50, 25);
    idOn.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (idOn.isSelected()) {
          edgeVisualizable.setLabelOn(true);
        } else {
          edgeVisualizable.setLabelOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eIDFINAL = idOn.isSelected();
        setVisible(true);
      }
    });
    if (eID) {
      idOn.setSelected(true);
    }
    if (eOn) {
      idOn.setEnabled(true);
    } else {
      idOn.setEnabled(false);
    }
    eIDFINAL = idOn.isSelected();
    idPanel.add(idOn);

    fontSize.setText(bundle.getString("dlgSFontSize"));
    fontSize.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSize.setBounds(15, 40, width - 50, 25);
    if (eOn) {
      fontSize.setEnabled(true);
    } else {
      fontSize.setEnabled(false);
    }
    idPanel.add(fontSize);

    fontSizeOptions.addItem(bundle.getString("dlgSFontS"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontR"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontL"));
    fontSizeOptions.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSizeOptions.setBounds(105, 40, 105, 25);
    fontSizeOptions.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (fontSizeOptions.getSelectedIndex() == 0) {
          edgeVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_10);
          eFontSizeFINAL = GLUT.BITMAP_HELVETICA_10;
        } else if (fontSizeOptions.getSelectedIndex() == 1) {
          edgeVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_12);
          eFontSizeFINAL = GLUT.BITMAP_HELVETICA_12;
        } else {
          edgeVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_18);
          eFontSizeFINAL = GLUT.BITMAP_HELVETICA_18;
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    if (eFontSize == GLUT.BITMAP_HELVETICA_10) {
      fontSizeOptions.setSelectedIndex(0);
    } else if (eFontSize == GLUT.BITMAP_HELVETICA_12) {
      fontSizeOptions.setSelectedIndex(1);
    } else if (eFontSize == GLUT.BITMAP_HELVETICA_18) {
      fontSizeOptions.setSelectedIndex(2);
    }
    if (eOn) {
      fontSizeOptions.setEnabled(true);
    } else {
      fontSizeOptions.setEnabled(false);
    }
    if (fontSizeOptions.getSelectedIndex() == 0) {
      eFontSizeFINAL = GLUT.BITMAP_HELVETICA_10;
    } else if (fontSizeOptions.getSelectedIndex() == 1) {
      eFontSizeFINAL = GLUT.BITMAP_HELVETICA_12;
    } else {
      eFontSizeFINAL = GLUT.BITMAP_HELVETICA_18;
    }
    idPanel.add(fontSizeOptions);

    edgesPanel.add(BorderLayout.NORTH, generalPanel);
    edgesPanel.add(BorderLayout.CENTER, colorsPanel);
    edgesPanel.add(BorderLayout.SOUTH, idPanel);

    return edgesPanel;
  }

  /**
   * Returns the faces configurations dialog.
   * 
   * @return facesPanel
   */
  private JPanel getTabFaces() {

    Dimension dim1 = new Dimension(width - 20, 120);
    Dimension dim2 = new Dimension(width - 20, 80);
    Dimension dim3 = new Dimension(width - 20, 74);

    JPanel facesPanel = new JPanel();

    JPanel generalPanel = new JPanel();
    final JCheckBox show = new JCheckBox();
    final JCheckBox selectable = new JCheckBox();
    final JCheckBox opaqueColors = new JCheckBox();
    final JLabel transparency = new JLabel();
    final JComboBox<Object> transparencyValues = new JComboBox<Object>();

    JPanel colorsPanel = new JPanel();
    final JLabel unselected = new JLabel();
    final JButton unselectedColor = new JButton();
    final JLabel selected = new JLabel();
    final JButton selectedColor = new JButton();

    JPanel idPanel = new JPanel();
    final JCheckBox idOn = new JCheckBox();
    final JLabel fontSize = new JLabel();
    final JComboBox<Object> fontSizeOptions = new JComboBox<Object>();

    generalPanel.setLayout(null);
    generalPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSGeneral"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(generalPanel, dim1);

    show.setText(bundle.getString("dlgSShowF"));
    show.setFont(new Font("Arial", Font.PLAIN, 11));
    show.setBounds(10, 15, width - 50, 25);
    show.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (show.isSelected()) {
          faceVisualizable.setIsOn(true);
          selectable.setEnabled(true);
          if (opaqueColors.isSelected()) {
            transparency.setEnabled(false);
            transparencyValues.setEnabled(false);
          } else {
            transparency.setEnabled(true);
            transparencyValues.setEnabled(true);
          }
          opaqueColors.setEnabled(true);
          unselected.setEnabled(true);
          unselectedColor.setEnabled(true);
          selected.setEnabled(true);
          selectedColor.setEnabled(true);
          idOn.setEnabled(true);
          fontSize.setEnabled(true);
          fontSizeOptions.setEnabled(true);
        } else {
          faceVisualizable.setIsOn(false);
          selectable.setEnabled(false);
          transparency.setEnabled(false);
          transparencyValues.setEnabled(false);
          opaqueColors.setEnabled(false);
          unselected.setEnabled(false);
          unselectedColor.setEnabled(false);
          selected.setEnabled(false);
          selectedColor.setEnabled(false);
          idOn.setEnabled(false);
          fontSize.setEnabled(false);
          fontSizeOptions.setEnabled(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fOnFINAL = show.isSelected();
        setVisible(true);
      }
    });
    if (fOn) {
      show.setSelected(true);
    }
    fOnFINAL = show.isSelected();
    generalPanel.add(show);

    selectable.setText(bundle.getString("dlgSSelecF"));
    selectable.setFont(new Font("Arial", Font.PLAIN, 11));
    selectable.setBounds(10, 40, width - 50, 25);
    selectable.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (selectable.isSelected()) {
          faceVisualizable.setSelectable(true);
        } else {
          faceVisualizable.setSelectable(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fSelFINAL = selectable.isSelected();
        setVisible(true);
      }
    });
    if (fSel) {
      selectable.setSelected(true);
    }
    if (fOn) {
      selectable.setEnabled(true);
    } else {
      selectable.setEnabled(false);
    }
    fSelFINAL = selectable.isSelected();
    generalPanel.add(selectable);

    opaqueColors.setText(bundle.getString("dlgSOpaqueColors"));
    opaqueColors.setFont(new Font("Arial", Font.PLAIN, 11));
    opaqueColors.setBounds(10, 65, width - 50, 25);
    opaqueColors.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (opaqueColors.isSelected()) {
          transparency.setEnabled(false);
          transparencyValues.setEnabled(false);
          faceVisualizable.setOpaqueColors(true);
        } else {
          transparency.setEnabled(true);
          transparencyValues.setEnabled(true);
          faceVisualizable.setOpaqueColors(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fOpaqueFINAL = opaqueColors.isSelected();
        setVisible(true);
      }
    });
    if (fOpaque) {
      opaqueColors.setSelected(true);
    }
    if (fOn) {
      opaqueColors.setEnabled(true);
    } else {
      opaqueColors.setEnabled(false);
    }
    fOpaqueFINAL = opaqueColors.isSelected();
    generalPanel.add(opaqueColors);

    transparency.setText(bundle.getString("dlgSTransparency"));
    transparency.setFont(new Font("Arial", Font.PLAIN, 11));
    transparency.setBounds(15, 90, width - 50, 25);
    if (fOpaque) {
      transparency.setEnabled(false);
    }
    if (fOn) {
      if (opaqueColors.isSelected()) {
        transparency.setEnabled(false);
      } else {
        transparency.setEnabled(true);
      }
    } else {
      transparency.setEnabled(false);
    }
    generalPanel.add(transparency);

    for (int i = 0; i < 100; i += 10) {
      transparencyValues.addItem((i + 10) + "%");
    }
    transparencyValues.setFont(new Font("Arial", Font.PLAIN, 11));
    transparencyValues.setBounds(105, 90, 105, 25);
    transparencyValues.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        float opacity = (transparencyValues.getSelectedIndex() + 1.0f) / 10.0f;
        faceVisualizable.setIntensity(1.0f - opacity);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fTransparencyValueFINAL = 1.0f - opacity;
        setVisible(true);
      }
    });
    int transp = Math.round((fTransparencyValue - 1.0f) * -10.0f);
    transparencyValues.setSelectedIndex((int) transp - 1);
    if (fOpaque) {
      transparencyValues.setEnabled(false);
    }
    if (fOn) {
      if (opaqueColors.isSelected()) {
        transparencyValues.setEnabled(false);
      } else {
        transparencyValues.setEnabled(true);
      }
    } else {
      transparencyValues.setEnabled(false);
    }
    float opacity = (transparencyValues.getSelectedIndex() + 1.0f) / 10.0f;
    fTransparencyValueFINAL = 1.0f - opacity;
    generalPanel.add(transparencyValues);

    colorsPanel.setLayout(null);
    colorsPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSColors"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(colorsPanel, dim2);

    unselected.setText(bundle.getString("dlgSUnselected"));
    unselected.setFont(new Font("Arial", Font.PLAIN, 11));
    unselected.setBounds(15, 15, width - 50, 25);
    if (fOn) {
      unselected.setEnabled(true);
    } else {
      unselected.setEnabled(false);
    }
    colorsPanel.add(unselected);

    unselectedColor.setBackground(fColorUS);
    unselectedColor.setBounds(105, 15, 105, 25);
    unselectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        unselectedColor.setBackground(JColorChooser.showDialog(intFrame, "", unselectedColor.getBackground()));
        faceVisualizable.setColor(unselectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fColorUSFINAL = unselectedColor.getBackground();
        setVisible(true);
      }
    });
    unselectedColor.setBackground(fColorUS);
    if (fOn) {
      unselectedColor.setEnabled(true);
    } else {
      unselectedColor.setEnabled(false);
    }
    fColorUSFINAL = unselectedColor.getBackground();
    colorsPanel.add(unselectedColor);

    selected.setText(bundle.getString("dlgSSelected"));
    selected.setFont(new Font("Arial", Font.PLAIN, 11));
    selected.setBounds(15, 45, width - 50, 25);
    if (fOn) {
      selected.setEnabled(true);
    } else {
      selected.setEnabled(false);
    }
    colorsPanel.add(selected);

    selectedColor.setBackground(fColorS);
    selectedColor.setBounds(105, 45, 105, 25);
    selectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        selectedColor.setBackground(JColorChooser.showDialog(intFrame, "", selectedColor.getBackground()));
        selectionVisualizable.setFaceSelectedColor(selectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fColorSFINAL = selectedColor.getBackground();
        setVisible(true);
      }
    });
    selectedColor.setBackground(fColorS);
    if (fOn) {
      selectedColor.setEnabled(true);
    } else {
      selectedColor.setEnabled(false);
    }
    fColorSFINAL = selectedColor.getBackground();
    colorsPanel.add(selectedColor);

    idPanel.setLayout(null);
    idPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSID"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(idPanel, dim3);

    idOn.setText(bundle.getString("dlgSIDOnOff"));
    idOn.setFont(new Font("Arial", Font.PLAIN, 11));
    idOn.setBounds(10, 15, width - 50, 25);
    idOn.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (idOn.isSelected()) {
          faceVisualizable.setLabelOn(true);
        } else {
          faceVisualizable.setLabelOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fIDFINAL = idOn.isSelected();
        setVisible(true);
      }
    });
    if (fID) {
      idOn.setSelected(true);
    }
    if (fOn) {
      idOn.setEnabled(true);
    } else {
      idOn.setEnabled(false);
    }
    fIDFINAL = idOn.isSelected();
    idPanel.add(idOn);

    fontSize.setText(bundle.getString("dlgSFontSize"));
    fontSize.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSize.setBounds(15, 40, width - 50, 25);
    if (fOn) {
      fontSize.setEnabled(true);
    } else {
      fontSize.setEnabled(false);
    }
    idPanel.add(fontSize);

    fontSizeOptions.addItem(bundle.getString("dlgSFontS"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontR"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontL"));
    fontSizeOptions.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSizeOptions.setBounds(105, 40, 105, 25);
    fontSizeOptions.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (fontSizeOptions.getSelectedIndex() == 0) {
          faceVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_10);
          fFontSizeFINAL = GLUT.BITMAP_HELVETICA_10;
        } else if (fontSizeOptions.getSelectedIndex() == 1) {
          faceVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_12);
          fFontSizeFINAL = GLUT.BITMAP_HELVETICA_12;
        } else {
          faceVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_18);
          fFontSizeFINAL = GLUT.BITMAP_HELVETICA_18;
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    if (fFontSize == GLUT.BITMAP_HELVETICA_10) {
      fontSizeOptions.setSelectedIndex(0);
    } else if (fFontSize == GLUT.BITMAP_HELVETICA_12) {
      fontSizeOptions.setSelectedIndex(1);
    } else if (fFontSize == GLUT.BITMAP_HELVETICA_18) {
      fontSizeOptions.setSelectedIndex(2);
    }
    if (fOn) {
      fontSizeOptions.setEnabled(true);
    } else {
      fontSizeOptions.setEnabled(false);
    }
    if (fontSizeOptions.getSelectedIndex() == 0) {
      fFontSizeFINAL = GLUT.BITMAP_HELVETICA_10;
    } else if (fontSizeOptions.getSelectedIndex() == 1) {
      fFontSizeFINAL = GLUT.BITMAP_HELVETICA_12;
    } else {
      fFontSizeFINAL = GLUT.BITMAP_HELVETICA_18;
    }
    idPanel.add(fontSizeOptions);

    facesPanel.add(BorderLayout.NORTH, generalPanel);
    facesPanel.add(BorderLayout.CENTER, colorsPanel);
    facesPanel.add(BorderLayout.SOUTH, idPanel);

    return facesPanel;
  }

  /**
   * Returns the attributes settings dialog.
   * 
   * @return attPanel
   */
  private JPanel getTabAttributes() {

    Dimension dim = new Dimension(width - 20, 120);

    JPanel attPanel = new JPanel();

    JPanel nodePanel = new JPanel();
    final JCheckBox showRestraintsCB = new JCheckBox();
    final JCheckBox showSpringsCB = new JCheckBox();
    final JCheckBox showPreDispCB = new JCheckBox();
    final JCheckBox showNodalLoadsCB = new JCheckBox();

    JPanel elementPanel = new JPanel();
    final JCheckBox showReleasesCB = new JCheckBox();
    final JCheckBox showTemperatureCB = new JCheckBox();
    final JCheckBox showCrossSectionCB = new JCheckBox();
    final JCheckBox showElementLoadsCB = new JCheckBox();

    nodePanel.setLayout(null);
    nodePanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCEPanelNode"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(nodePanel, dim);

    showRestraintsCB.setText(bundle.getString("dlgCEShowRestraints"));
    showRestraintsCB.setFont(new Font("Arial", Font.PLAIN, 11));
    showRestraintsCB.setBounds(10, 15, width - 50, 25);
    showRestraintsCB.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showRestraintsCB.isSelected()) {
          restraintsVisualizable.setIsOn(true);
        } else {
          restraintsVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showRestraintsFINAL = showRestraintsCB.isSelected();
        setVisible(true);
      }
    });
    if (showRestraints) {
      showRestraintsCB.setSelected(true);
    }
    showRestraintsFINAL = showRestraintsCB.isSelected();
    nodePanel.add(showRestraintsCB);

    showSpringsCB.setText(bundle.getString("dlgCEShowSprings"));
    showSpringsCB.setFont(new Font("Arial", Font.PLAIN, 11));
    showSpringsCB.setBounds(10, 40, width - 50, 25);
    showSpringsCB.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showSpringsCB.isSelected()) {
          springsVisualizable.setIsOn(true);
        } else {
          springsVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showSpringsFINAL = showSpringsCB.isSelected();
        setVisible(true);
      }
    });
    if (showSprings) {
      showSpringsCB.setSelected(true);
    }
    showSpringsFINAL = showSpringsCB.isSelected();
    nodePanel.add(showSpringsCB);

    showPreDispCB.setText(bundle.getString("dlgCEShowPreDisp"));
    showPreDispCB.setFont(new Font("Arial", Font.PLAIN, 11));
    showPreDispCB.setBounds(10, 65, width - 50, 25);
    showPreDispCB.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showPreDispCB.isSelected()) {
          preDisplacementsVisualizable.setIsOn(true);
        } else {
          preDisplacementsVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showPreDispFINAL = showPreDispCB.isSelected();
        setVisible(true);
      }
    });
    if (showPreDisp) {
      showPreDispCB.setSelected(true);
    }
    showPreDispFINAL = showPreDispCB.isSelected();
    nodePanel.add(showPreDispCB);

    showNodalLoadsCB.setText(bundle.getString("dlgCEShowNodalLoads"));
    showNodalLoadsCB.setFont(new Font("Arial", Font.PLAIN, 11));
    showNodalLoadsCB.setBounds(10, 90, width - 50, 25);
    showNodalLoadsCB.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showNodalLoadsCB.isSelected()) {
          nodalLoadVisualizable.setIsOn(true);
        } else {
          nodalLoadVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showNodalLoadsFINAL = showNodalLoadsCB.isSelected();
        setVisible(true);
      }
    });
    if (showNodalLoads) {
      showNodalLoadsCB.setSelected(true);
    }
    showNodalLoadsFINAL = showNodalLoadsCB.isSelected();
    nodePanel.add(showNodalLoadsCB);

    elementPanel.setLayout(null);
    elementPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCEPanelElement"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(elementPanel, dim);

    showReleasesCB.setText(bundle.getString("dlgCEShowReleases"));
    showReleasesCB.setFont(new Font("Arial", Font.PLAIN, 11));
    showReleasesCB.setBounds(10, 15, width - 50, 25);
    showReleasesCB.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showReleasesCB.isSelected()) {
          releasesVisualizable.setIsOn(true);
        } else {
          releasesVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showReleasesFINAL = showReleasesCB.isSelected();
        setVisible(true);
      }
    });
    if (showReleases) {
      showReleasesCB.setSelected(true);
    }
    showReleasesFINAL = showReleasesCB.isSelected();
    elementPanel.add(showReleasesCB);

    showTemperatureCB.setText(bundle.getString("dlgCEShowTemperature"));
    showTemperatureCB.setFont(new Font("Arial", Font.PLAIN, 11));
    showTemperatureCB.setBounds(10, 40, width - 50, 25);
    showTemperatureCB.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showTemperatureCB.isSelected()) {
          edgeVisualizable.setTemperatureOn(true);
        } else {
          edgeVisualizable.setTemperatureOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showTemperatureFINAL = showTemperatureCB.isSelected();
        setVisible(true);
      }
    });
    if (showTemperature) {
      showTemperatureCB.setSelected(true);
    }
    showTemperatureFINAL = showTemperatureCB.isSelected();
    elementPanel.add(showTemperatureCB);

    showCrossSectionCB.setText(bundle.getString("dlgCEShowCrossSection"));
    showCrossSectionCB.setFont(new Font("Arial", Font.PLAIN, 11));
    showCrossSectionCB.setBounds(10, 65, width - 40, 25);
    showCrossSectionCB.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showCrossSectionCB.isSelected()) {
          edgeVisualizable.setCrossSectionOn(true);
        } else {
          edgeVisualizable.setCrossSectionOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showCrossSectionIDFINAL = showCrossSectionCB.isSelected();
        setVisible(true);
      }
    });
    if (showCrossSectionID) {
      showCrossSectionCB.setSelected(true);
    }
    showCrossSectionIDFINAL = showCrossSectionCB.isSelected();
    elementPanel.add(showCrossSectionCB);

    showElementLoadsCB.setText(bundle.getString("dlgCEShowElementLoads"));
    showElementLoadsCB.setFont(new Font("Arial", Font.PLAIN, 11));
    showElementLoadsCB.setBounds(10, 90, width - 50, 25);
    showElementLoadsCB.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showElementLoadsCB.isSelected()) {
          elementLoadVisualizable.setIsOn(true);
        } else {
          elementLoadVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showElementLoadsFINAL = showElementLoadsCB.isSelected();
        setVisible(true);
      }
    });
    if (showElementLoads) {
      showElementLoadsCB.setSelected(true);
    }
    showElementLoadsFINAL = showElementLoadsCB.isSelected();
    elementPanel.add(showElementLoadsCB);

    attPanel.add(BorderLayout.NORTH, nodePanel);
    attPanel.add(BorderLayout.CENTER, elementPanel);

    return attPanel;

  }

  /**
   * Returns the panel of buttons.
   * 
   * @return panelButtos
   */
  private JPanel getPanelButtons() {
    Dimension dimButtons = new Dimension((width / 2) - 40, 25);

    JButton btnOk = new JButton(bundle.getString("dlgAccept"));
    btnOk.setFont(new Font("Arial", Font.PLAIN, 11));
    btnOk.setBounds(17, 8, (width / 2) - 30, 25);
    btnOk.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (applyToAllViews.isSelected()) {
          JInternalFrame[] desktopViews = ((InsaneInterface) intFrame.getOwner()).getDesktop().getAllFrames();
          int nViewsDtk = desktopViews.length;

          for (int i = 0; i < nViewsDtk; i++) {
            InternalInterface intF = (InternalInterface) desktopViews[i];

            VertexVisualizable vertV = ((IView) intF.getView()).getViewState().getVertexVisualizable();
            EdgeVisualizable edgeV = ((IView) intF.getView()).getViewState().getEdgeVisualizable();
            FaceVisualizable faceV = ((IView) intF.getView()).getViewState().getFaceVisualizable();
            SelectionVisualizable seleV = ((IView) intF.getView()).getViewState().getSelectionVisualizable();
            RestraintsVisualizable restV = ((IView) intF.getView()).getViewState().getRestraintsVisualizable();
            SpringsVisualizable spriV = ((IView) intF.getView()).getViewState().getSpringsVisualizable();
            PreDisplacementsVisualizable predV = ((IView) intF.getView()).getViewState()
                .getPreDisplacementsVisualizable();
            NodalLoadVisualizable nodaV = ((IView) intF.getView()).getViewState().getNodalLoadVisualizable();
            ReleasesVisualizable releV = ((IView) intF.getView()).getViewState().getReleasesVisualizable();
            ElementLoadVisualizable elemV = ((IView) intF.getView()).getViewState().getElementLoadVisualizable();

            vertV.setIsOn(vOnFINAL);
            vertV.setLabelOn(vIDFINAL);
            vertV.setSelectable(vSelFINAL);
            vertV.setMarkSize(vMarkFINAL);
            vertV.setCoordsOn(vCoordsFINAL);
            vertV.setFontOpenGL(vFontSizeFINAL);
            vertV.setColor(vColorUSFINAL);
            seleV.setVertexSelectedColor(vColorSFINAL);

            edgeV.setIsOn(eOnFINAL);
            edgeV.setLabelOn(eIDFINAL);
            edgeV.setSelectable(eSelFINAL);
            edgeV.setWidth(eWidthFINAL);
            vertV.setCtrlPtsOn(eControlFINAL);
            edgeV.setFontOpenGL(eFontSizeFINAL);
            edgeV.setColor(eColorUSFINAL);
            seleV.setEdgeSelectedColor(eColorSFINAL);

            faceV.setIsOn(fOnFINAL);
            faceV.setLabelOn(fIDFINAL);
            faceV.setSelectable(fSelFINAL);
            faceV.setOpaqueColors(fOpaqueFINAL);
            faceV.setIntensity(fTransparencyValueFINAL);
            faceV.setFontOpenGL(fFontSizeFINAL);
            faceV.setColor(fColorUSFINAL);
            seleV.setFaceSelectedColor(fColorSFINAL);

            restV.setIsOn(showRestraintsFINAL);
            spriV.setIsOn(showSpringsFINAL);
            predV.setIsOn(showPreDispFINAL);
            nodaV.setIsOn(showNodalLoadsFINAL);

            releV.setIsOn(showReleasesFINAL);
            edgeV.setTemperatureOn(showTemperatureFINAL);
            edgeV.setCrossSectionOn(showCrossSectionIDFINAL);
            elemV.setIsOn(showElementLoadsFINAL);

            DrawingArea da = ((IView) intF.getView()).getDrawingArea();
            da.recompose();
            da.display();
          }
        } else {
          vertexVisualizable.setIsOn(vOnFINAL);
          vertexVisualizable.setLabelOn(vIDFINAL);
          vertexVisualizable.setSelectable(vSelFINAL);
          vertexVisualizable.setMarkSize(vMarkFINAL);
          vertexVisualizable.setCoordsOn(vCoordsFINAL);
          vertexVisualizable.setFontOpenGL(vFontSizeFINAL);
          vertexVisualizable.setColor(vColorUSFINAL);
          selectionVisualizable.setVertexSelectedColor(vColorSFINAL);

          edgeVisualizable.setIsOn(eOnFINAL);
          edgeVisualizable.setLabelOn(eIDFINAL);
          edgeVisualizable.setSelectable(eSelFINAL);
          edgeVisualizable.setWidth(eWidthFINAL);
          vertexVisualizable.setCtrlPtsOn(eControlFINAL);
          edgeVisualizable.setFontOpenGL(eFontSizeFINAL);
          edgeVisualizable.setColor(eColorUSFINAL);
          selectionVisualizable.setEdgeSelectedColor(eColorSFINAL);

          faceVisualizable.setIsOn(fOnFINAL);
          faceVisualizable.setLabelOn(fIDFINAL);
          faceVisualizable.setSelectable(fSelFINAL);
          faceVisualizable.setOpaqueColors(fOpaqueFINAL);
          faceVisualizable.setIntensity(fTransparencyValueFINAL);
          faceVisualizable.setFontOpenGL(fFontSizeFINAL);
          faceVisualizable.setColor(fColorUSFINAL);
          selectionVisualizable.setFaceSelectedColor(fColorSFINAL);

          restraintsVisualizable.setIsOn(showRestraintsFINAL);
          springsVisualizable.setIsOn(showSpringsFINAL);
          preDisplacementsVisualizable.setIsOn(showPreDispFINAL);
          nodalLoadVisualizable.setIsOn(showNodalLoadsFINAL);

          releasesVisualizable.setIsOn(showReleasesFINAL);
          edgeVisualizable.setTemperatureOn(showTemperatureFINAL);
          edgeVisualizable.setCrossSectionOn(showCrossSectionIDFINAL);
          elementLoadVisualizable.setIsOn(showElementLoadsFINAL);

          DrawingArea da = ((IView) intFrame.getView()).getDrawingArea();
          da.recompose();
          da.display();
        }
        dispose();
      }
    });
    getRootPane().setDefaultButton(btnOk);

    JButton btnCancel = new JButton(bundle.getString("dlgCancel"));
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.setFont(new Font("Arial", Font.PLAIN, 11));
    btnCancel.setBounds((width / 2) + 5, 8, (width / 2) - 30, 25);
    btnCancel.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (applyToAllViews.isSelected()) {
          JInternalFrame[] desktopViews = intFrame.getOwner().getDesktop().getAllFrames();
          int nViewsDtk = desktopViews.length;

          for (int i = 0; i < nViewsDtk; i++) {
            InternalInterface intF = (InternalInterface) desktopViews[i];

            VertexVisualizable vertV = ((IView) intF.getView()).getViewState().getVertexVisualizable();
            EdgeVisualizable edgeV = ((IView) intF.getView()).getViewState().getEdgeVisualizable();
            FaceVisualizable faceV = ((IView) intF.getView()).getViewState().getFaceVisualizable();
            SelectionVisualizable seleV = ((IView) intF.getView()).getViewState().getSelectionVisualizable();
            RestraintsVisualizable restV = ((IView) intF.getView()).getViewState().getRestraintsVisualizable();
            SpringsVisualizable spriV = ((IView) intF.getView()).getViewState().getSpringsVisualizable();
            PreDisplacementsVisualizable predV = ((IView) intF.getView()).getViewState()
                .getPreDisplacementsVisualizable();
            NodalLoadVisualizable nodaV = ((IView) intF.getView()).getViewState().getNodalLoadVisualizable();
            ReleasesVisualizable releV = ((IView) intF.getView()).getViewState().getReleasesVisualizable();
            ElementLoadVisualizable elemV = ((IView) intF.getView()).getViewState().getElementLoadVisualizable();

            vertV.setIsOn(vOn);
            vertV.setLabelOn(vID);
            vertV.setSelectable(vSel);
            vertV.setMarkSize(vMark);
            vertV.setCoordsOn(vCoords);
            vertV.setFontOpenGL(vFontSize);
            vertV.setColor(vColorUS);
            seleV.setVertexSelectedColor(vColorS);

            edgeV.setIsOn(eOn);
            edgeV.setLabelOn(eID);
            edgeV.setSelectable(eSel);
            edgeV.setWidth(eWidth);
            vertV.setCtrlPtsOn(eControl);
            edgeV.setFontOpenGL(eFontSize);
            edgeV.setColor(eColorUS);
            seleV.setEdgeSelectedColor(eColorS);

            faceV.setIsOn(fOn);
            faceV.setLabelOn(fID);
            faceV.setSelectable(fSel);
            faceV.setOpaqueColors(fOpaque);
            faceV.setIntensity(fTransparencyValue);
            faceV.setFontOpenGL(fFontSize);
            faceV.setColor(fColorUS);
            seleV.setFaceSelectedColor(fColorS);

            restV.setIsOn(showRestraints);
            spriV.setIsOn(showSprings);
            predV.setIsOn(showPreDisp);
            nodaV.setIsOn(showNodalLoads);

            releV.setIsOn(showReleases);
            edgeV.setTemperatureOn(showTemperature);
            edgeV.setCrossSectionOn(showCrossSectionID);
            elemV.setIsOn(showElementLoads);

            DrawingArea da = ((IView) intF.getView()).getDrawingArea();
            da.recompose();
            da.display();
          }
        } else {
          vertexVisualizable.setIsOn(vOn);
          vertexVisualizable.setLabelOn(vID);
          vertexVisualizable.setSelectable(vSel);
          vertexVisualizable.setMarkSize(vMark);
          vertexVisualizable.setCoordsOn(vCoords);
          vertexVisualizable.setFontOpenGL(vFontSize);
          vertexVisualizable.setColor(vColorUS);
          selectionVisualizable.setVertexSelectedColor(vColorS);

          edgeVisualizable.setIsOn(eOn);
          edgeVisualizable.setLabelOn(eID);
          edgeVisualizable.setSelectable(eSel);
          edgeVisualizable.setWidth(eWidth);
          vertexVisualizable.setCtrlPtsOn(eControl);
          edgeVisualizable.setFontOpenGL(eFontSize);
          edgeVisualizable.setColor(eColorUS);
          selectionVisualizable.setEdgeSelectedColor(eColorS);

          faceVisualizable.setIsOn(fOn);
          faceVisualizable.setLabelOn(fID);
          faceVisualizable.setSelectable(fSel);
          faceVisualizable.setOpaqueColors(fOpaque);
          faceVisualizable.setIntensity(fTransparencyValue);
          faceVisualizable.setFontOpenGL(fFontSize);
          faceVisualizable.setColor(fColorUS);
          selectionVisualizable.setFaceSelectedColor(fColorS);

          restraintsVisualizable.setIsOn(showRestraints);
          springsVisualizable.setIsOn(showSprings);
          preDisplacementsVisualizable.setIsOn(showPreDisp);
          nodalLoadVisualizable.setIsOn(showNodalLoads);

          releasesVisualizable.setIsOn(showReleases);
          edgeVisualizable.setTemperatureOn(showTemperature);
          edgeVisualizable.setCrossSectionOn(showCrossSectionID);
          elementLoadVisualizable.setIsOn(showElementLoads);

          DrawingArea da = ((IView) intFrame.getView()).getDrawingArea();
          da.recompose();
          da.display();
        }

        dispose();
      }
    });

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(width, 25));
    panelButtons.setLayout(null);

    panelButtons.add(btnOk);
    panelButtons.add(btnCancel);

    return panelButtons;
  }

  /**
   * A method to get the initial status of the variables used in this dialog.
   */
  private void getInitialStatus() {
    vOn = vertexVisualizable.isOn();
    vID = vertexVisualizable.isLabelOn();
    vSel = vertexVisualizable.isSelectable();
    vMark = vertexVisualizable.getMarkSize();
    vCoords = vertexVisualizable.isCoordsOn();
    vFontSize = vertexVisualizable.getFontOpenGL();
    vColorUS = vertexVisualizable.getColor();
    vColorS = selectionVisualizable.getVertexSelectedColor();

    eOn = edgeVisualizable.isOn();
    eID = edgeVisualizable.isLabelOn();
    eSel = edgeVisualizable.isSelectable();
    eWidth = edgeVisualizable.getWidth();
    eControl = vertexVisualizable.isCtrlPtsOn();
    eFontSize = edgeVisualizable.getFontOpenGL();
    eColorUS = edgeVisualizable.getColor();
    eColorS = selectionVisualizable.getEdgeSelectedColor();

    fOn = faceVisualizable.isOn();
    fID = faceVisualizable.isLabelOn();
    fSel = faceVisualizable.isSelectable();
    fOpaque = faceVisualizable.isOpaqueColors();
    fTransparencyValue = faceVisualizable.getIntensity();
    fFontSize = faceVisualizable.getFontOpenGL();
    fColorUS = faceVisualizable.getColor();
    fColorS = selectionVisualizable.getFaceSelectedColor();

    showRestraints = restraintsVisualizable.isOn();
    showSprings = springsVisualizable.isOn();
    showPreDisp = preDisplacementsVisualizable.isOn();
    showNodalLoads = nodalLoadVisualizable.isOn();

    showReleases = releasesVisualizable.isOn();
    showTemperature = edgeVisualizable.isTemperatureOn();
    showCrossSectionID = edgeVisualizable.isCrossSectionOn();
    showElementLoads = elementLoadVisualizable.isOn();
  }

  /**
   * @param e the ActionEvent e.
   */
  public void actionPerformed(ActionEvent e) {
  }

  /**
   * Sets the dimensions for the components.
   * 
   * @param comp The Component
   * @param dim The Dimension
   */
  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMinimumSize(dim);
    comp.setMaximumSize(dim);
  }

}
