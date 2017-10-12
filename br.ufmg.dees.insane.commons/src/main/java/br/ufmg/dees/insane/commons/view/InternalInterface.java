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

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.combinations.Combinable;

import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JInternalFrame;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 * A class representing an Internal Interface shown in an Interface.
 * 
 * @author Samuel Penna, Flavio Fonseca
 * @since September 2006 - Modified April 2007
 */
public abstract class InternalInterface extends JInternalFrame implements ActionListener, Observer, InterfaceComponent {

  private static final long serialVersionUID = 1L;

  private Interface owner;
  private IView view;
  private JPanel drawArea = new JPanel();
  private boolean keyboardState = false;
  private boolean isGhost = false;

  private Combinable combinable;

  /**
   * Returns the internal interface label.
   * @return the internal interface label
   */
  public String getLabel() {
    return "InternalInterface";
  }

  /**
   * Returns the isGhost.
   * @return the isGhost
   */
  public boolean isGhost() {
    return isGhost;
  }

  /**
   * Sets the isGhost.
   * @param isGhost the isGhost to set
   */
  public void setGhost(boolean isGhost) {
    this.isGhost = isGhost;
  }

  /**
   * The constructor method. <br>
   * Calls the init() method throwing an exception.
   */
  public InternalInterface() {
  }

  /**
   * Sets the fonts used by this InternalInterface.
   */
  public void setFonts() {

    try {
      UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());

      Font fontCurrent = UIManager.getFont("Button.font");
      String name = fontCurrent.getName();

      // Creates similar font with the specified style and size
      FontUIResource fontResourceNew = new FontUIResource(name, Font.PLAIN, 12);

      // Sets all items fonts
      UIManager.put("Button.font", fontResourceNew);
      UIManager.put("CheckBox.font", fontResourceNew);
      UIManager.put("CheckBoxMenuItem.font", fontResourceNew);
      UIManager.put("ColorChooser.font", fontResourceNew);
      UIManager.put("ComboBox.font", fontResourceNew);
      UIManager.put("DesktopIcon.font", fontResourceNew);
      UIManager.put("EditorPane.font", fontResourceNew);
      UIManager.put("InternalFrame.font", fontResourceNew);
      UIManager.put("Label.font", fontResourceNew);
      UIManager.put("List.font", fontResourceNew);
      UIManager.put("MenuBar.font", fontResourceNew);
      UIManager.put("Menu.font", fontResourceNew);
      UIManager.put("MenuItem.font", fontResourceNew);
      UIManager.put("OptionPane.font", fontResourceNew);
      UIManager.put("PasswordField.font", fontResourceNew);
      UIManager.put("PopupMenu.font", fontResourceNew);
      UIManager.put("ProgressBar.font", fontResourceNew);
      UIManager.put("RadioButton.font", fontResourceNew);
      UIManager.put("RadioButtonMenuItem.font", fontResourceNew);
      UIManager.put("ScrollPane.font", fontResourceNew);
      UIManager.put("TabbedPane.font", fontResourceNew);
      UIManager.put("TableHeader.font", fontResourceNew);
      UIManager.put("TextArea.font", fontResourceNew);
      UIManager.put("TextField.font", fontResourceNew);
      UIManager.put("TextPane.font", fontResourceNew);
      UIManager.put("TitledBorder.font", fontResourceNew);
      UIManager.put("ToggleButton.font", fontResourceNew);
      UIManager.put("ToolBar.font", fontResourceNew);
      UIManager.put("ToolTip.font", fontResourceNew);
      UIManager.put("Tree.font", fontResourceNew);
      UIManager.put("Viewport.font", fontResourceNew);

    } catch (Exception e) {
      //does nothing
    }
  }

  /**
   * Returns the current view.
   * @return The current view.
   */
  public IView getView() {
    return this.view;
  }

  /**
   * Sets the initial Interface.
   */
  public abstract void setInitialInterface();

  @Override
  public void actionPerformed(ActionEvent evt) {
    CommandHolder obj = (CommandHolder) evt.getSource();
    obj.getCommand().execute();
  }

  @Override
  public void update(Observable arg0, Object arg1) {
  }

  /**
   * Returns this InternalInterface's parent.
   * @return This InternalInterface's parent
   */
  public Interface getOwner() {
    return owner;
  }

  /**
   * Set this InternalInterface's owner.
   * @param owner This InternalInterface's owner
   */
  public void setOwner(Interface owner) {
    this.owner = owner;
  }

  /**
   * Set this InternalInterface's keyboardState.
   * @param state This InternalInterface's keyboardState
   */
  public void setKeyboardState(boolean state) {
    this.keyboardState = state;
  }

  /**
   * Returns this InternalInterface's keyboardState.
   * @return This InternalInterface's keyboardState
   */
  public boolean isKeyboardOn() {
    return this.keyboardState;
  }

  /**
   * Updates this InternalInterface's owner. <br>
   * This method is called by the event handler when a internalFrameActivated
   * event happens.
   */
  public void updateOwner() {
    owner.addMenu(this.getMenuList());
    owner.addToolbar(this.getNorthToolBarList(), InsaneConstants.TOOLBAR_NORTH);
    owner.addToolbar(this.getEastToolBarList(), InsaneConstants.TOOLBAR_EAST);
    owner.addToolbar(this.getWestToolBarList(), InsaneConstants.TOOLBAR_WEST);
    owner.repaint();
  }

  /**
   * Returns the JMenus to be added to its owner.
   * @return The JMenus to be added to its owner
   */
  public abstract HalfEdgeDataStructure getModel();

  /**
   * Returns the JMenus to be added to its owner.
   * @return The JMenus to be added to its owner
   */
  public abstract ArrayList<JMenu> getMenuList();

  /**
   * Return the JToolBars to be added to its owner in North ToolBar.
   * @return The JToolBars to be added to its owner in North ToolBar
   */
  public abstract ArrayList<JToolBar> getNorthToolBarList();

  /**
   * Return the JToolBars to be added to its owner in East ToolBar.
   * @return The JToolBars to be added to its owner in East ToolBar
   */
  public abstract ArrayList<JToolBar> getEastToolBarList();

  /**
   * Return the JToolBars to be added to its owner in West ToolBar.
   * @return The JToolBars to be added to its owner in West ToolBar
   */
  public abstract ArrayList<JToolBar> getWestToolBarList();

  /**
   * Return the ImageIcon to be shown in the title bar.
   * @return The ImageIcon to be shown in the title bar
   */
  public Image getInternalFrameIcon() {
    Image ico = this.getOwner().getIconImage();
    return ico;
  }

  /**
   * Sets state undo and redo.
   */
  public abstract void setStateUndoRedo();

  /**
   * Returns the drawArea.
   * @return the drawArea
   */
  public JPanel getDrawArea() {
    return drawArea;
  }

  /**
   * Sets the drawArea.
   * @param drawArea the drawArea to set
   */
  public void setDrawArea(JPanel drawArea) {
    this.drawArea = drawArea;
  }

  /**
   * Returns the keyboardState.
   * @return the keyboardState
   */
  public boolean isKeyboardState() {
    return keyboardState;
  }

  /**
   * Sets View.
   * @param view the view to set
   */
  public void setView(IView view) {
    this.view = view;
  }

  /**
   * Returns the combinable.
   * @return the combinable
   */
  public Combinable getCombinable() {
    return combinable;
  }

  /**
   * Sets the combinable.
   * @param combinable the combinable to set
   */
  public void setCombinable(Combinable combinable) {
    this.combinable = combinable;
  }

}