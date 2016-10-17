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
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.view.jogl.IView;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyVetoException;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JToolBar;
import javax.swing.UIManager;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;
import javax.swing.plaf.FontUIResource;

/**
 * A class representing the main window on the screen and the manager of the
 * program.<br>
 * All users' processes come through this class.<br>
 * It's used to manage the whole program in order to have an efficient kind of
 * consistence.
 * 
 * @author Fonseca, Flavio & Vilela, Carlos Henrique Belem & Pitangueira, Roque
 *         & Penna, Samuel.
 * @version 22/05/2007
 * @since November 2003
 */
public abstract class Interface extends JFrame implements ActionListener, InternalFrameListener {

  private static final long serialVersionUID = 1L;

  private InsaneProperties properties = new InsaneProperties();

  private JDesktopPane desktop;
  private JMenuBar jMenuBar = new JMenuBar();
  private JPanel toolPanelN = new JPanel();
  private JPanel toolPanelE = new JPanel();
  private JPanel toolPanelW = new JPanel();

  private ArrayList<IView> views = new ArrayList<IView>();
  private int internalFramesCount = 0;
  private InternalInterface activeFrame;
  private ArrayList<InterfaceComponent> interfaceComponents = new ArrayList<InterfaceComponent>();

  // For internationalization
  private Locale currentLocale;

  /**
   * The constructor method.
   */
  public Interface() {
    currentLocale = getLocale();
  }

  /**
   * The constructor method.
   * 
   * @param locale locale
   */
  public Interface(Locale locale) {
    currentLocale = locale;
  }

  /**
   * Sets fonts.
   */
  protected void setFonts() {
    try {
      UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
      Font fontCurrent = UIManager.getFont("Courier");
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
    }
  }

  /**
   * Returns the properties.
   * 
   * @return The properties.
   */
  public InsaneProperties getProperties() {
    return properties;
  }

  /**
   * Returns the ToolPanel North.
   * 
   * @return toolPanelN.
   */
  public JPanel getToolPaneN() {
    return this.toolPanelN;
  }

  /**
   * Returns the ToolPanel West.
   * 
   * @return toolPanelW.
   */
  public JPanel getToolPaneW() {
    return this.toolPanelW;
  }

  /**
   * Returns the ToolPanel East.
   * 
   * @return toolPanelE.
   */
  public JPanel getToolPaneE() {
    return this.toolPanelE;
  }

  /**
   * Sets the initial Interface.
   */
  public abstract void setInitialInterface();

  /**
   * Adds a Command to the undoList.
   * 
   * @param cmd command
   */
  public abstract void addToUndo(Command cmd);

  /**
   * Adds a Command to the redoList.
   * 
   * @param cmd command
   */
  public abstract void addToRedo(Command cmd);

  /**
   * Disables the redo command.
   */
  public abstract void nothingToRedo();

  /**
   * Disables the undo command.
   */
  public abstract void nothingToUndo();

  /**
   * Updates all labels to current locale ones.
   */
  public abstract void setAllLabels();

  /**
   * Appends a message to the output panel.
   * 
   * @param str The message to be appended.
   */
  public abstract void addOutputText(String str);

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent evt) {
    CommandHolder obj = (CommandHolder) evt.getSource();
    obj.getCommand().execute();
  }

  /** {@inheritDoc} */
  @Override
  public void setLocale(Locale loc) {
    currentLocale = loc;
  }

  /** {@inheritDoc} */
  @Override
  public Locale getLocale() {
    return currentLocale;
  }

  /**
   * Returns the JDesktopPane of this Interface.
   * 
   * @return The JDesktopPane of this Interface.
   */
  public JDesktopPane getDesktop() {
    return desktop;
  }

  /**
   * Returns the views array.
   * 
   * @return Returns the views.
   */
  public ArrayList<IView> getViews() {
    return views;
  }

  /**
   * Sets the views array.
   * 
   * @param views The views to set.
   */
  public void setViews(ArrayList<IView> views) {
    this.views = views;
  }

  /**
   * Adds an IView to the views array.
   * 
   * @param view The views to set.
   */
  public void addView(IView view) {
    this.views.add(view);
  }

  /**
   * Returns the interface components.
   * 
   * @return Returns interface components.
   */
  public ArrayList<InterfaceComponent> getInterfaceComponents() {
    return interfaceComponents;
  }

  /**
   * Sets the interface components.
   * 
   * @param interfaceComponents interface components.
   */
  public void setInterfaceComponents(ArrayList<InterfaceComponent> interfaceComponents) {
    this.interfaceComponents = interfaceComponents;
  }

  /**
   * Adds an interface component to the interface components array.
   * 
   * @param interfaceComponent interface component.
   */
  public void addInterfaceComponent(InterfaceComponent interfaceComponent) {
    this.interfaceComponents.add(interfaceComponent);
  }

  /**
   * Adds an JInternalFrame to the desktop.
   * 
   * @param intFrame the JInternalFrame to be added.
   */
  public void addInternalFrame(JInternalFrame intFrame) {
    this.repaint();
    intFrame.setVisible(true);
    intFrame.setIconifiable(true);
    intFrame.setResizable(true);
    intFrame.setMaximizable(true);
    intFrame.setClosable(true);
    intFrame.pack();
    intFrame.setSize(this.getWidth() / 2, this.getHeight() / 2);
    intFrame.addInternalFrameListener(this);

    desktop.add(intFrame);
    if (intFrame instanceof InternalInterface) {
      ((InternalInterface) intFrame).setOwner(this);
      this.addInterfaceComponent((InternalInterface) intFrame);
      ((InternalInterface) intFrame).setAllLabels(currentLocale);
    }
    desktop.setVisible(true);
    desktop.repaint();
    desktop.updateUI();

    try {
      // this two methods should be called after the addition (see
      // "desktop.add(intFrame);") of the internal frame on desktop
      intFrame.setMaximum(true);
      intFrame.setSelected(true);
    } catch (PropertyVetoException e) {
      e.printStackTrace();
    }

    intFrame.toFront();
  }

  /**
   * Returns the tool panel related to the specified position.
   * 
   * @param position The position desired. Options: Inteface.NORTH,
   *          Inteface.EAST and Inteface.WEST
   * @return The tool panel related to the specified position.
   */
  protected JPanel getToolPane(int position) {
    if (position == InsaneConstants.TOOLBAR_NORTH) {
      return this.toolPanelN;
    } else if (position == InsaneConstants.TOOLBAR_EAST) {
      return this.toolPanelE;
    } else if (position == InsaneConstants.TOOLBAR_WEST) {
      return this.toolPanelW;
    }
    return null;
  }

  /**
   * Returns the active InternalFrame.
   * 
   * @return The active InternalFrame
   */
  public InternalInterface getActiveInternalFrame() {
    return this.activeFrame;
  }

  /**
   * Sets the active InternalFrame.
   * 
   * @param activeFrame The new activeInternalFrame
   */
  public void setActiveInternalFrame(InternalInterface activeFrame) {
    this.activeFrame = activeFrame;
  }

  /**
   * Adds the menus in the specified ArrayList to the menu bar.<br>
   * They will be placed with the menus defined by the interface.
   * 
   * @param menus the menus to be added
   */
  public abstract void addMenu(ArrayList<JMenu> menus);

  /**
   * Adds the specified menu to the menu bar.<br>
   * It will be placed after the already existing menus.
   * 
   * @param menu the menu to be added
   */
  public abstract void addMenu(JMenu menu);

  /**
   * Adds the toolbars in the specified ArrayList to the north toolbar bar. <br>
   * They will be placed with the toolbars defined by the interface.
   * 
   * @param toolbars the toolbars to be added
   */
  public abstract void addToolbar(ArrayList<JToolBar> toolbars);

  /**
   * Adds the specified toolbar to the north toolbar bar.<br>
   * It will be placed after already existing toolbars.
   * 
   * @param toolbar the toolbar to be added
   */
  public abstract void addToolbar(JToolBar toolbar);

  /**
   * Adds the toolbars in the specified ArrayList to the specified toolbar bar
   * panel.<br>
   * They will be placed with the toolbars defined by the interface.
   * 
   * @param toolbars the toolbars to be added
   * @param position a flag indicating to which toolbar panel they must be added
   */
  public abstract void addToolbar(ArrayList<JToolBar> toolbars, int position);

  /**
   * Adds the specified toolbar to the specified toolbar bar panel.<br>
   * It will be placed after the already existing toolbars.
   * 
   * @param toolbars the toolbar to be added
   * @param position a flag indicating to which toolbar panel they must be added
   */
  public abstract void addToolbar(JToolBar toolbars, int position);

  /** {@inheritDoc} */
  public void internalFrameActivated(InternalFrameEvent e) {
    InternalInterface f = (InternalInterface) e.getInternalFrame();
    f.getOwner().setActiveInternalFrame(f);
    f.updateOwner();
  }

  /** {@inheritDoc} */
  @Override
  public JMenuBar getJMenuBar() {
    JPopupMenu.setDefaultLightWeightPopupEnabled(false);
    return jMenuBar;
  }

  /**
   * @param menuBar the menuBar to set
   */
  public void setMenuBar(JMenuBar menuBar) {
    this.jMenuBar = menuBar;
  }

  /**
   * @return the toolPanelN
   */
  public JPanel getToolPanelN() {
    return toolPanelN;
  }

  /**
   * @param toolPanelN the toolPanelN to set
   */
  public void setToolPanelN(JPanel toolPanelN) {
    this.toolPanelN = toolPanelN;
  }

  /**
   * @return the toolPanelE
   */
  public JPanel getToolPanelE() {
    return toolPanelE;
  }

  /**
   * @param toolPanelE the toolPanelE to set
   */
  public void setToolPanelE(JPanel toolPanelE) {
    this.toolPanelE = toolPanelE;
  }

  /**
   * @return the toolPanelW
   */
  public JPanel getToolPanelW() {
    return toolPanelW;
  }

  /**
   * @param toolPanelW the toolPanelW to set
   */
  public void setToolPanelW(JPanel toolPanelW) {
    this.toolPanelW = toolPanelW;
  }

  /**
   * @return the internalFramesCount
   */
  public int getInternalFramesCount() {
    return internalFramesCount;
  }

  /**
   * @param internalFramesCount the internalFramesCount to set
   */
  public void setInternalFramesCount(int internalFramesCount) {
    this.internalFramesCount = internalFramesCount;
  }

  /**
   * @return the activeFrame
   */
  public InternalInterface getActiveFrame() {
    return activeFrame;
  }

  /**
   * @param activeFrame the activeFrame to set
   */
  public void setActiveFrame(InternalInterface activeFrame) {
    this.activeFrame = activeFrame;
  }

  /**
   * @return the currentLocale
   */
  public Locale getCurrentLocale() {
    return currentLocale;
  }

  /**
   * @param currentLocale the currentLocale to set
   */
  public void setCurrentLocale(Locale currentLocale) {
    this.currentLocale = currentLocale;
  }

  /**
   * @param properties the properties to set
   */
  public void setProperties(InsaneProperties properties) {
    this.properties = properties;
  }

  /**
   * @param desktop the desktop to set
   */
  public void setDesktop(JDesktopPane desktop) {
    this.desktop = desktop;
  }

  /**
   * Inits the desktop.
   */
  public abstract void initDesktopPane();

  /**
   * Return the number of visible internal frames. It is computed as the number
   * of internal frames minus the number of ghost internal frames.
   * 
   * @return The number of visible internal frames
   */
  public int getNumVisibleInternalFrames() {
    int numGhostFrames = 0;
    JInternalFrame[] intFrames = desktop.getAllFrames();
    for (int i = 0; i < intFrames.length; i++) {
      if (intFrames[i] instanceof InternalInterface) {
        if (((InternalInterface) intFrames[i]).isGhost()) {
          numGhostFrames++;
        }
      }
    }
    return (desktop.getAllFrames().length - numGhostFrames);
  }

  /**
   * Returns an array containing only the visible (non-ghost) internal
   * interfaces.
   * 
   * @return An array containing only the visible (non-ghost) internal
   *         interfaces
   */
  public InternalInterface[] getVisibleInternalInterfaces() {
    JInternalFrame[] intFrames = desktop.getAllFrames();
    InternalInterface[] visIntFrames = new InternalInterface[this.getNumVisibleInternalFrames()];
    int j = 0;
    for (int i = 0; i < intFrames.length; i++) {
      if (intFrames[i] instanceof InternalInterface) {
        if (!((InternalInterface) intFrames[i]).isGhost()) {
          visIntFrames[j] = (InternalInterface) intFrames[i];
          j++;
        }
      }
    }
    return visIntFrames;
  }

  /**
   * (non-Javadoc).
   * 
   * @param e event.
   */
  public void internalFrameOpened(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /**
   * (non-Javadoc).
   * 
   * @param e event.
   */
  public void internalFrameClosing(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /**
   * (non-Javadoc).
   * 
   * @param e event.
   */
  public void internalFrameClosed(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /**
   * (non-Javadoc).
   * 
   * @param e event.
   */
  public void internalFrameIconified(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /**
   * (non-Javadoc).
   * 
   * @param e event.
   */
  public void internalFrameDeiconified(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /**
   * (non-Javadoc).
   * 
   * @param e event.
   */
  public void internalFrameDeactivated(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

}
