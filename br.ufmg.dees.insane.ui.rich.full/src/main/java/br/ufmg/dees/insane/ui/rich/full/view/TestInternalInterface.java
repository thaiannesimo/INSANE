/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2007
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.full.view;

import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.JMenu;
import javax.swing.JToolBar;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;

public class TestInternalInterface extends InsaneInternalInterface {
	
	private static final long serialVersionUID = 1L;

	private static JMenu menuTest1a = new JMenu();
	private static JMenu menuTest1b = new JMenu();
	private static CmdMenu itemTest1a = new CmdMenu();
	private static CmdMenu itemTest1b = new CmdMenu();
	
	private static JToolBar testToolBar = new JToolBar();
	private static CmdButton btnTestA = new CmdButton();
	private static CmdButton btnTestB = new CmdButton();
	
	private static JToolBar testToolBarE = new JToolBar();
	private static CmdButton btnTestEA = new CmdButton();
	private static CmdButton btnTestEB = new CmdButton();
	
	private static JToolBar testToolBarW = new JToolBar();
	private static CmdButton btnTestWA = new CmdButton();
	private static CmdButton btnTestWB = new CmdButton();
	
	@Override
	public void setInitialInterface() {
	}

	@Override
	public int getModule() {
		return InsaneConstants.MODULE_MESH;
	}

	@Override
	public ArrayList<JMenu> getMenuList() {
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		menuTest1a.add(itemTest1a);
		menuTest1b.add(itemTest1b);
		menus.add(menuTest1a);
		menus.add(menuTest1b);
		return menus;
	}
	
	@Override
	public ArrayList<JToolBar> getNorthToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		
		testToolBar.add(btnTestA);
		testToolBar.add(btnTestB);
		tbs.add(testToolBar);
		
		return tbs;
	}

	@Override
	public ArrayList<JToolBar> getEastToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		
		testToolBarE.add(btnTestEA);
		testToolBarE.add(btnTestEB);
		tbs.add(testToolBarE);
		
		return tbs;
	}

	@Override
	public ArrayList<JToolBar> getWestToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		
		testToolBarW.add(btnTestWA);
		testToolBarW.add(btnTestWB);
		tbs.add(testToolBarW);
		
		return tbs;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.InterfaceComponent#setAllLabels(java.util.Locale)
	 */
	public void setAllLabels(Locale currentLocale) {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichFull", currentLocale);
		menuTest1a.setText(bundle.getString("uiTest01"));
		menuTest1b.setText(bundle.getString("uiTest02"));
		itemTest1a.setText(bundle.getString("uiTest03"));
		itemTest1b.setText(bundle.getString("uiTest04"));
		btnTestA.setText(bundle.getString("uiTest05"));
		btnTestB.setText(bundle.getString("uiTest06"));
		btnTestEA.setText(bundle.getString("uiTest07"));
		btnTestEB.setText(bundle.getString("uiTest08"));
		btnTestWA.setText(bundle.getString("uiTest09"));
		btnTestWB.setText(bundle.getString("uiTest10"));
	}
	
}
