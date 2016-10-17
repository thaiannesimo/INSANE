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

package br.ufmg.dees.insane.commons.view;

import br.ufmg.dees.insane.commons.CmdToggleButton;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.AtributesCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.GeometryCommand;
import br.ufmg.dees.insane.commons.command.GridCommand;
import br.ufmg.dees.insane.commons.command.KeyboardCommand;
import br.ufmg.dees.insane.commons.command.MeshCommand;
import br.ufmg.dees.insane.commons.command.PostProcessorCommand;
import br.ufmg.dees.insane.commons.command.ProcessorCommand;
import br.ufmg.dees.insane.commons.command.SnapCommand;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Class representing the status bar.
 * 
 * @author Flavio Fonseca
 *
 */
public class StatusBar extends JPanel implements InterfaceComponent {

  private static final long serialVersionUID = 1L;
  private final InsaneInterface parent;
  private final CmdToggleButton grid = new CmdToggleButton();
  private final CmdToggleButton snap = new CmdToggleButton();
  private final CmdToggleButton kbd = new CmdToggleButton();

  private final CmdToggleButton geom = new CmdToggleButton();
  private final CmdToggleButton mesh = new CmdToggleButton();
  private final CmdToggleButton attb = new CmdToggleButton();
  private final CmdToggleButton proc = new CmdToggleButton();
  private final CmdToggleButton post = new CmdToggleButton();

  private final JTextField coordField = new JTextField(1);
  private final TextAreaPanel textArea;

  private final Command gridCmd;
  private final Command snapCmd;
  private final Command kbdCmd;

  private final Command modGeomCmd;
  private final Command modMeshCmd;
  private final Command modAttbCmd;
  private final Command modProcCmd;
  private final Command modPostCmd;

  /**
   * Constructor for the StatusBar.
   * 
   * @param parent This status bar parent
   */
  public StatusBar(InsaneInterface parent) {

    super(new BorderLayout(6, 0));

    this.parent = parent;
    JPanel statusBar = new JPanel();
    JPanel state = new JPanel();
    JPanel modules = new JPanel();

    textArea = new TextAreaPanel(parent);

    statusBar.setLayout(new BoxLayout(statusBar, BoxLayout.X_AXIS));

    coordField.setEditable(false);
    coordField.setBorder(BorderFactory.createEmptyBorder(2, 3, 1, 3));

    state.setLayout(new GridLayout(1, 3, 1, 1));
    modules.setLayout(new GridLayout(1, 4, 1, 1));

    gridCmd = new GridCommand(parent);
    snapCmd = new SnapCommand(parent);
    kbdCmd = new KeyboardCommand(parent);

    modGeomCmd = new GeometryCommand(parent);
    modMeshCmd = new MeshCommand(parent);
    modAttbCmd = new AtributesCommand(parent);
    modProcCmd = new ProcessorCommand(parent);
    modPostCmd = new PostProcessorCommand(parent);

    grid.setMargin(new Insets(0, 1, 0, 1));
    grid.setPreferredSize(new Dimension(65, 22));
    grid.setCommand(gridCmd);
    grid.addActionListener(parent);
    state.add(grid);

    snap.setMargin(new Insets(0, 1, 0, 1));
    snap.setPreferredSize(new Dimension(65, 22));
    snap.setCommand(snapCmd);
    snap.addActionListener(parent);
    state.add(snap);

    kbd.setMargin(new Insets(0, 1, 0, 1));
    kbd.setPreferredSize(new Dimension(65, 22));
    kbd.setCommand(kbdCmd);
    kbd.addActionListener(parent);
    state.add(kbd);

    geom.setMargin(new Insets(0, 1, 0, 1));
    geom.setCommand(modGeomCmd);
    geom.addActionListener(parent);
    modules.add(geom);

    mesh.setMargin(new Insets(0, 1, 0, 1));
    mesh.setCommand(modMeshCmd);
    mesh.addActionListener(parent);
    modules.add(mesh);

    attb.setMargin(new Insets(0, 1, 0, 1));
    attb.setCommand(modAttbCmd);
    attb.addActionListener(parent);
    modules.add(attb);

    proc.setMargin(new Insets(0, 1, 0, 1));
    proc.setCommand(modProcCmd);
    proc.addActionListener(parent);
    modules.add(proc);

    post.setMargin(new Insets(0, 1, 0, 1));
    post.setCommand(modPostCmd);
    post.addActionListener(parent);
    modules.add(post);

    statusBar.add(coordField);
    statusBar.add(state);
    statusBar.add(Box.createRigidArea(new Dimension(100, 0)));
    statusBar.add(modules);
    statusBar.add(Box.createRigidArea(new Dimension(95, 0)));

    this.setAllLabels(parent.getLocale());
    this.setModuleButtons(InsaneConstants.MODULE_NONE);
    this.disableStateButtons();

    this.add(BorderLayout.SOUTH, statusBar);
    // this.add(BorderLayout.NORTH, textArea);
  }

  /*
   * @inheritDoc(non-Javadoc)
   * 
   * @see
   * br.ufmg.dees.insane.commons.view.InterfaceComponent#setAllLabels(java.util.
   * Locale)
   */
  public void setAllLabels(Locale currentLocale) {
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.full.langpack.UiRichFull",
        currentLocale);
    grid.setText(bundle.getString("gGrid"));
    snap.setText(bundle.getString("gSnap"));
    kbd.setText(bundle.getString("gKeyboard"));
    coordField.setText(bundle.getString("gCoords") + " :");

    geom.setText(bundle.getString("modGeometry"));
    mesh.setText(bundle.getString("modMesh"));
    attb.setText("Attributes");
    proc.setText(bundle.getString("modProcessor"));
    post.setText(bundle.getString("modPostProcessor"));

    this.textArea.setAllLabels(currentLocale);
  }

  /**
   * getTextArea().
   * 
   * @return the TextArea;
   */
  public TextAreaPanel getTextArea() {
    return this.textArea;
  }

  /**
   * Appends a text to the TextAreaPanel.
   * 
   * @param str The text to append.
   */
  public void addText(String str) {
    textArea.addText(str);
  }

  /**
   * Sets the text to appear in the TextAreaPanel.
   * 
   * @param str The text to be set.
   */
  public void setText(String str) {
    textArea.setText(str);
  }

  /**
   * Sets the StateButtons of this StatusBar.
   */
  public void setStateButtons() {
    InternalInterface intFrame = parent.getActiveInternalFrame();
    if (intFrame != null) {
      // Grid state
      if (intFrame.getView().getViewState().isGridOn()) {
        grid.setSelected(true);
        grid.setForeground(Color.BLUE);
      } else {
        grid.setSelected(false);
        grid.setForeground(Color.BLACK);
      }

      // Snap state
      if (intFrame.getView().getViewState().isSnapOn()) {
        snap.setSelected(true);
        snap.setForeground(Color.BLUE);
      } else {
        snap.setSelected(false);
        snap.setForeground(Color.BLACK);
      }

      // Keybord state
      if (intFrame.isKeyboardOn()) {
        kbd.setSelected(true);
        kbd.setForeground(Color.BLUE);
      } else {
        kbd.setSelected(false);
        kbd.setForeground(Color.BLACK);
      }
    }

  }

  /**
   * Enables all StateButtons of this StatusBar.
   */
  public void enableStateButtons() {
    grid.setEnabled(true);
    snap.setEnabled(true);
    kbd.setEnabled(true);
  }

  /**
   * Disables all StateButtons of this StatusBar.
   */
  public void disableStateButtons() {
    grid.setEnabled(false);
    grid.setSelected(false);
    snap.setEnabled(false);
    snap.setSelected(false);
    kbd.setEnabled(false);
    kbd.setSelected(false);
  }

  /**
   * Sets the Status Bar coord text.
   * 
   * @param x The first "X" coordinate.
   * @param y The second "Y" coordinate.
   * @param z The third "Z" coordinate.
   */
  public void setCoord(String x, String y, String z) {
    this.coordField.setText("Coordinates:" + " [  " + x + " " + y + " " + z + "  ]");
  }

  /**
   * Sets the ModuleButtons of this StatusBar.
   * 
   * @param module module
   */
  public void setModuleButtons(int module) {

    if (module == InsaneConstants.MODULE_NONE) {
      this.geom.setEnabled(false);
      this.geom.setSelected(false);
      this.mesh.setEnabled(false);
      this.mesh.setSelected(false);
      this.attb.setEnabled(false);
      this.attb.setSelected(false);
      this.proc.setEnabled(false);
      this.proc.setSelected(false);
      this.post.setEnabled(false);
      this.post.setSelected(false);
    } else if (module == InsaneConstants.MODULE_GEOMETRY) {
      this.geom.setEnabled(true);
      this.geom.setSelected(true);
      this.mesh.setEnabled(true);
      this.mesh.setSelected(false);
      this.attb.setEnabled(false);
      this.attb.setSelected(false);
      this.proc.setEnabled(false);
      this.proc.setSelected(false);
      this.post.setEnabled(false);
      this.post.setSelected(false);
    } else if (module == InsaneConstants.MODULE_MESH) {
      this.geom.setEnabled(false);
      this.geom.setSelected(false);
      this.mesh.setEnabled(true);
      this.mesh.setSelected(true);
      this.attb.setEnabled(true);
      this.attb.setSelected(false);
      this.proc.setEnabled(false); // REVISÃO: true --> false
      this.proc.setSelected(false); // REVISÃO: true --> false
      this.post.setEnabled(false);
      this.post.setSelected(false);
    } else if (module == InsaneConstants.MODULE_ATTRIBUTES) {
      this.geom.setEnabled(false);
      this.geom.setSelected(false);
      this.mesh.setEnabled(false);
      this.mesh.setSelected(false);
      this.attb.setEnabled(true);
      this.attb.setSelected(true);
      this.proc.setEnabled(true);
      this.proc.setSelected(false);
      this.post.setEnabled(false);
      this.post.setSelected(false);
    } else if (module == InsaneConstants.MODULE_PROCESSOR) {
      this.geom.setEnabled(false);
      this.geom.setSelected(false);
      this.mesh.setEnabled(false);
      this.mesh.setSelected(false);
      this.attb.setEnabled(false);
      this.attb.setSelected(false);
      this.proc.setEnabled(true);
      this.proc.setSelected(true);
      this.post.setEnabled(true);
      this.post.setSelected(false);
    } else if (module == InsaneConstants.MODULE_POSTPROCESSOR) {
      this.geom.setEnabled(false);
      this.geom.setSelected(false);
      this.mesh.setEnabled(false);
      this.mesh.setSelected(false);
      this.attb.setEnabled(false);
      this.attb.setSelected(false);
      this.proc.setEnabled(false);
      this.proc.setSelected(false);
      this.post.setEnabled(false); // REVISÃO: true --> false
      this.post.setSelected(false); // REVISÃO: true --> false
    }

  }

  /**
   * Returns attributes button.
   * 
   * @return attb button
   */
  public CmdToggleButton getAttributesBtn() {
    return this.attb;
  }

  /**
   * Returns mesh button.
   * 
   * @return mesh button
   */
  public CmdToggleButton getMeshBtn() {
    return this.mesh;
  }

  /**
   * Returns processor button.
   * 
   * @return proc button
   */
  public CmdToggleButton getProcessorBtn() {
    return this.proc;
  }

  /**
   * Returns post-processor button.
   * 
   * @return post button
   */
  public CmdToggleButton getPostBtn() {
    return this.post;
  }

  /**
   * @return the grid
   */
  public CmdToggleButton getGridButton() {
    return grid;
  }

  /**
   * @return the snap
   */
  public CmdToggleButton getSnapButton() {
    return snap;
  }

  /**
   * @return the kbd
   */
  public CmdToggleButton getKeyBoardButton() {
    return kbd;
  }
}
