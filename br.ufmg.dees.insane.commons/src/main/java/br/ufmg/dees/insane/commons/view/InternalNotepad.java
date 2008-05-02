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

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.InsaneConstants;

/**
 * @author Samuel Penna, Flavio Fonseca
 * @since August 2007, last modified April 2008 
 * Adapted from "Bloco de Notas" Felipe Borges Alves - fbafelipe@zipmail.com.br
 */
public class InternalNotepad extends InsaneInternalInterface implements ActionListener {

	private static final long serialVersionUID = 1L;

	private final SimpleView view = new SimpleView(this);
	private static Locale currentLocale;

	private static final JMenu MENU_MAIN = new JMenu();
	private static final CmdMenu MENU_ITEM_EXPORT = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
	private static final CmdMenu MENU_ITEM_SELECT_ALL = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAllText16.gif")));
	private static final CmdMenu MENU_ITEM_FIND = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Find16.gif")));
	private static final CmdMenu MENU_ITEM_FIND_NEXT = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FindNext16.gif")));
	
	private static final JToolBar TB_MAIN = new JToolBar();
	private static final CmdButton TB_EXPORT = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
	private static final CmdButton TB_SELECT_ALL = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAllText16.gif")));
	private static final CmdButton TB_FIND = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Find16.gif")));
	private static final CmdButton TB_FIND_NEXT = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FindNext16.gif")));
	
	private JPanel panelTextArea;
	private JTextArea textArea;
	private JScrollPane scroll;
	private String path;
	private Thread currentThread = new Thread();
	private String parentModelTitle;

	/**
	 * Constructor.
	 */
	public InternalNotepad() {
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}

		Container container = getContentPane();
		init();
		container.add(panelTextArea);
	}

	/**
	 * Inits.
	 */
	private void init() {
		this.setFonts();
		this.setSize(new Dimension(800, 640));
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());
				
		this.setInitialInterface();

		this.panelTextArea = new JPanel(new BorderLayout());
		this.textArea = new JTextArea();
		this.textArea.setEditable(false);
		this.scroll = new JScrollPane(textArea);
		this.panelTextArea.add(scroll, "Center");
	}

	/**
	 * Loads.
	 */
	public void load() {
		int load = 0; 
		int lin = 0;
		int col = 0; 
		int tempPos = 0;
		String txt;
		while (true) {
			if (load != textArea.getSelectionEnd()) {
				txt = textArea.getText().substring(0, textArea.getSelectionEnd());
				while (tempPos != -1) {
					tempPos = txt.indexOf("\n", tempPos + 1);
					lin++;
				}
				if (txt.lastIndexOf("\n") != -1) {
					tempPos = txt.lastIndexOf("\n") + 1;
				} else {
					tempPos = 0;
				}

				col = 1 + txt.substring(tempPos).length();
				this.setCoord(String.valueOf(lin), String.valueOf(col));

				lin = 0;
				tempPos = 0;
				load = textArea.getSelectionEnd();
			}
			try {
				Thread.sleep(100);
			} catch (Exception erro) {
			}
		}
	}

	/**
	 * Export data to a txt file.
	 */
	private void export() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", InternalNotepad.currentLocale);
		JFileChooser fileChooser = new JFileChooser();
		ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "txt" }, bundle.getString("fcTextFiles"));
		fileChooser.setFileFilter(filter);
		boolean validFile = false;
		while (!validFile) {
			fileChooser.setDialogTitle(bundle.getString("fcExport") + " " + bundle.getString("fcTextFiles"));
			int retVal = fileChooser.showDialog(this.getOwner(), bundle.getString("fcExport"));
			if (retVal == JFileChooser.APPROVE_OPTION) {
				// Getting the file name
				String s = fileChooser.getSelectedFile().getName();
				// Getting the file extension
				String ext = new String();
				int i = s.lastIndexOf('.');
				if (i > 0 && i < s.length() - 1) {
					ext = s.substring(i + 1).toLowerCase();
				}
				// Comparing the extension
				if (!ext.equals("txt")) {
					s = s + ".txt";
					File file = fileChooser.getSelectedFile();
					// Changing the file in case of no good extensions
					fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
				}
				// Checks if the file exists
				if (fileChooser.getSelectedFile().exists()) {
					int value = 10;
					value = JOptionPane.showConfirmDialog(this.getOwner(), bundle.getString("fcFileExists01") + " \"" + fileChooser.getSelectedFile().getPath() + "\" " + bundle.getString("fcFileExists02"), bundle.getString("fcWarning"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
					if (value == JOptionPane.YES_OPTION) {
						validFile = true;
					}
				} else {
					validFile = true;
				}
			} else {
				return;
			}
		}
		try {
			BufferedWriter out = new BufferedWriter(new FileWriter(fileChooser.getSelectedFile()));
			out.write(textArea.getText());
			out.close();
		} catch (IOException error) {
			JOptionPane.showMessageDialog(null, bundle.getString("fcErrorOccurred"), bundle.getString("fcError"), JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Finds.
	 */
	private void find() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", InternalNotepad.currentLocale);
		int search = 0;
		String txt = textArea.getText().toLowerCase();
		String path2 = "";
		if (path == null) {
			path2 = "";
		} else {
			path2 = path;
		}

		path = JOptionPane.showInputDialog(null, bundle.getString("notepad03") + ":", path2);

		if (path != null) {
			path = path.toLowerCase();
			search = txt.indexOf(path);
			if (search == -1) {
				JOptionPane.showMessageDialog(null, bundle.getString("notepad05") + " \"" + path + "\"", bundle.getString("notepad01"), JOptionPane.WARNING_MESSAGE);
			} else {
				textArea.select(search, search + path.length());
			}
		}
	}

	/**
	 * Finds next.
	 * @param start start
	 */
	private void findNext(boolean start) {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", InternalNotepad.currentLocale);
		if (path == null) {
			find();
		} else {
			int search = 0;
			int x = textArea.getSelectionEnd();
			String txt = textArea.getText().toLowerCase().substring(x);
			search = txt.indexOf(path);
			if (search == -1) {
				JOptionPane.showMessageDialog(null, bundle.getString("notepad05") + " \"" + path + "\"", bundle.getString("notepad01"), JOptionPane.WARNING_MESSAGE);
			} else {
				textArea.select(x + search, x + search + path.length());
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == MENU_ITEM_EXPORT || e.getSource() == TB_EXPORT) {
			this.export();
		} else if (e.getSource() == MENU_ITEM_SELECT_ALL || e.getSource() == TB_SELECT_ALL) {
			this.textArea.selectAll();
		} else if (e.getSource() == MENU_ITEM_FIND || e.getSource() == TB_FIND) {
			this.find();
		} else if (e.getSource() == MENU_ITEM_FIND_NEXT || e.getSource() == TB_FIND_NEXT) {
			this.findNext(true);
		}
		textArea.requestFocus();
	}

	/**
	 * Returns text area.
	 * @return text area
	 */
	public JTextArea getTextArea() {
		return textArea;
	}

	/**
	 * Sets text area.
	 * @param textArea text area
	 */
	public void setTextArea(JTextArea textArea) {
		this.textArea = textArea;
	}

	/**
	 * Returns current thread.
	 * @return current thread
	 */
	public Thread getCurrentThread() {
		return currentThread;
	}

	/**
	 * Sets current thread.
	 * @param current current thread
	 */
	public void setCurrentThread(Thread current) {
		this.currentThread = current;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JMenu> getMenuList() {
		//Setting Menus
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		
		MENU_MAIN.removeAll();
		
		MENU_ITEM_EXPORT.addActionListener(this);
		MENU_MAIN.add(MENU_ITEM_EXPORT);

		MENU_MAIN.addSeparator();

		MENU_ITEM_SELECT_ALL.addActionListener(this);
		MENU_MAIN.add(MENU_ITEM_SELECT_ALL);

		MENU_MAIN.addSeparator();

		MENU_ITEM_FIND.addActionListener(this);
		MENU_MAIN.add(MENU_ITEM_FIND);

		MENU_ITEM_FIND_NEXT.addActionListener(this);
		MENU_MAIN.add(MENU_ITEM_FIND_NEXT);

		menus.add(MENU_MAIN);

		return menus;
	}

	/** {@inheritDoc} */
	@Override
	public int getModule() {
		return InsaneConstants.MODULE_POSTPROCESSOR;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getEastToolBarList() {
		ArrayList<JToolBar> toolBars = new ArrayList<JToolBar>();
		return toolBars;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getNorthToolBarList() {
		ArrayList<JToolBar> toolBars = new ArrayList<JToolBar>();
		
		TB_MAIN.removeAll();
		TB_MAIN.setFloatable(true);
		
		TB_MAIN.add(TB_EXPORT);
		TB_EXPORT.removeListeners();
		TB_EXPORT.addActionListener(this);
		
		TB_MAIN.addSeparator();
		
		TB_MAIN.add(TB_SELECT_ALL);
		TB_SELECT_ALL.removeListeners();
		TB_SELECT_ALL.addActionListener(this);
		
		TB_MAIN.addSeparator();
		
		TB_MAIN.add(TB_FIND);
		TB_FIND.removeListeners();
		TB_FIND.addActionListener(this);
		
		TB_MAIN.add(TB_FIND_NEXT);
		TB_FIND_NEXT.removeListeners();
		TB_FIND_NEXT.addActionListener(this);
		
		toolBars.add(TB_MAIN);
		
		return toolBars;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getWestToolBarList() {
		ArrayList<JToolBar> toolBars = new ArrayList<JToolBar>();
		return toolBars;
	}

	/** {@inheritDoc} */
	@Override
	public void setInitialInterface() {
		this.getView().getViewState().setSnap(false);
		this.getView().getViewState().setGrid(false);
	}

	/** {@inheritDoc} */
	@Override
	public SimpleView getView() {
		return this.view;
	}

	/** {@inheritDoc} */
	@Override
	public void setStateUndoRedo() {
		// Empty

	}

	/**
	 * Sets the Status Bar coord text.
	 * @param x The first "X" coordinate (the line).
	 * @param y The second "Y" coordinate (the column).
	 */
	public void setCoord(String x, String y) {
		InsaneInterface owner = ((InsaneInterface) this.getOwner());
		owner.setCoord(x, y, " ");
	}

	/** {@inheritDoc} */
	@Override
	public void setAllLabels(Locale currentLocale) {
		InternalNotepad.currentLocale = currentLocale;
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", InternalNotepad.currentLocale);

		this.setTitle(bundle.getString("notepad01") + ": " + this.parentModelTitle);

		MENU_MAIN.setText(bundle.getString("notepad01"));
		MENU_ITEM_EXPORT.setText(bundle.getString("fcExport") + " TXT");
		MENU_ITEM_SELECT_ALL.setText(bundle.getString("notepad02"));
		MENU_ITEM_FIND.setText(bundle.getString("notepad03") + "...");
		MENU_ITEM_FIND_NEXT.setText(bundle.getString("notepad04"));
		
		TB_EXPORT.setToolTipText(bundle.getString("fcExport") + " TXT");
		TB_SELECT_ALL.setToolTipText(bundle.getString("notepad02"));
		TB_FIND.setToolTipText(bundle.getString("notepad03") + "...");
		TB_FIND_NEXT.setToolTipText(bundle.getString("notepad04"));

	}

	/**
	 * @return the parentModelTitle
	 */
	public String getParentModelTitle() {
		return parentModelTitle;
	}

	/**
	 * @param parentModelTitle the parentModelTitle to set
	 */
	public void setParentModelTitle(String parentModelTitle) {
		this.parentModelTitle = parentModelTitle;
	}

}
