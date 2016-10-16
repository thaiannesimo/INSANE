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

package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.CmdMenu;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.solution.view.SolutionView;
import br.ufmg.dees.insane.ui.rich.solution.view.command.LoadSolverCommand;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

/**
 * .
 * @author Samuel Penna
 * @since 29/05/2007
 */
public class InternalInterfaceSolution extends InsaneInternalInterface {

  private static final long serialVersionUID = 1L;
  private IView view = new SolutionView(this);
  private Locale currentLocale;

  // Commands
  private final Command loadSolverCmd = new LoadSolverCommand(null);

  // Menu Solution
  private static JMenu menuSolution = new JMenu();
  private static CmdMenu itemOpenLearn = new CmdMenu();
  private static CmdMenu itemLoadSolver = new CmdMenu();

  // Toolbar Solution
  private static JToolBar solverBar = new JToolBar();
  private static CmdButton loadSolverButton = new CmdButton();
  private static CmdButton openLearnButton = new CmdButton();
  private String currentPath;

  /**
   * Constructor method.
   */
  public InternalInterfaceSolution() {
    try {
      init();
      this.setGhost(true);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * It's called by the constructor. <br>
   * Sets Panels, components and provides a window listener.
   * 
   * @throws Exception
   *           An Exception can be thrown
   */
  private void init() throws Exception {
    this.setFonts();
    this.setSize(new Dimension(800, 640));
    this.setMaximizable(true);
    this.setClosable(true);
    this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    this.getContentPane().setLayout(new BorderLayout());
    this.setInitialInterface();
  }

  /**
   * {@inheritDoc}.
   **/
  @Override
  public int getModule() {
    return InsaneConstants.MODULE_PROCESSOR;
  }

  /**
   * {@inheritDoc}.
   **/
  @Override
  public ArrayList<JMenu> getMenuList() {

    // Setting menu Solution
    menuSolution.removeAll();
    menuSolution.setMnemonic(KeyEvent.VK_M);

    menuSolution.addSeparator();

    menuSolution.add(itemLoadSolver);
    itemLoadSolver.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Solve16.gif")));
    itemLoadSolver.setCommand(loadSolverCmd);
    itemLoadSolver.setMnemonic(KeyEvent.VK_S);
    itemLoadSolver.removeListeners();
    itemLoadSolver.addActionListener(this);

    ArrayList<JMenu> menus = new ArrayList<JMenu>();
    menus.add(menuSolution);
    return menus;
  }

  /**
   * {@inheritDoc}.
   **/
  @Override
  public ArrayList<JToolBar> getNorthToolBarList() {

    // Setting settings bar
    solverBar.removeAll();

    solverBar.add(loadSolverButton);
    loadSolverButton.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Solve16.gif")));
    loadSolverButton.setCommand(loadSolverCmd);
    loadSolverButton.removeListeners();
    loadSolverButton.addActionListener(this);

    //  Setting tools
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
    tbs.add(solverBar);

    return tbs;
  }

  /**
   * {@inheritDoc}.
   **/
  @Override
  public ArrayList<JToolBar> getEastToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

    return tbs;
  }

  /**
   * {@inheritDoc}.
   **/
  @Override
  public ArrayList<JToolBar> getWestToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

    return tbs;
  }

  /**
   * {@inheritDoc}.
   **/
  @Override
  public void setInitialInterface() {

  }

  /**
   * Adds a Command to the undoList.
   * 
   * @param cmd a the desired command
   */
  public void addToUndo(Command cmd) {

  }

  /**
   * Adds a Command to the redoList.
   * 
   * @param cmd
   *          a the desired command
   */
  public void addToRedo(Command cmd) {

  }

  /** Disables the redo command. */
  public void nothingToRedo() {

  }

  /** Disables the undo command. */
  public void nothingToUndo() {

  }

  /**
   * Sets the Status Bar coord text.
   * 
   * @param x
   *          The first "X" coordinate.
   * @param y
   *          The second "Y" coordinate.
   */
  public void setCoord(String x, String y) {
    InsaneInterface owner = ((InsaneInterface) this.getOwner());
    owner.setCoord("", "", "");
  }

  /**
   * Sets the Status Bar message.
   * 
   * @param str
   *          The text to be shown
   */
  public void setMessage(String str) {
  }

  /**
   * {@inheritDoc}.
   **/
  @Override
  public void actionPerformed(ActionEvent evt) {
    this.setInterfaceCommands();
    CommandHolder obj = (CommandHolder) evt.getSource();
    obj.getCommand().execute();
  }

  /**
   * The method sets the Interface in use.
   */
  public void setInterfaceCommands() {
    ((LoadSolverCommand) this.loadSolverCmd).setParent((InsaneInterface) this.getOwner());
  }

  /** Sets the StateButtons of this Interface. */
  public void setStateButtons() {

  }

  /** 
   * {@inheritDoc}.
   **/
  @Override
  public IView getView() {
    return view;
  }

  /**
   * {@inheritDoc}.
   **/
  @Override
  public void setView(IView view) {
    this.view = view;
  }

  /**
   * {@inheritDoc}.
   **/
  @Override
  public void setStateUndoRedo() {

  }

  /**
   * {@inheritDoc}.
   **/
  public void setAllLabels(Locale currentLoc) {
    this.currentLocale = currentLoc;
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.solution.langpack.UiRichSolution", currentLocale);

    menuSolution.setText(bundle.getString("uiMenuSolution"));
    itemOpenLearn.setText(bundle.getString("uiOpenLearn"));
    itemLoadSolver.setText(bundle.getString("uiLoadSolver"));

    openLearnButton.setToolTipText(bundle.getString("uiOpenLearn"));
    loadSolverButton.setToolTipText(bundle.getString("uiLoadSolver"));

  }

  /**
   * The method return the getCurrentPath.
   * 
   * @return the currentPath
   */
  public String getCurrentPath() {
    return currentPath;
  }

  /**
   * The method sets the String.
   * 
   * @param currentPath
   *          the currentPath to set
   */
  public void setCurrentPath(String currentPath) {
    this.currentPath = currentPath;
  }

  @Override
  public void setModel(HalfEdgeDataStructure model) {
    // TODO Auto-generated method stub

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.view.InternalInterface#getModel()
   * @return a HalfEdgeDataStructure
   */
  @Override
  public HalfEdgeDataStructure getModel() {
    // TODO Auto-generated method stub
    return null;
  }

}
