/*
 *  INSANE - Interactive Structural Analysis Environment
 *
 *  Copyright (C) 2003-2006
 *  Universidade Federal de Minas Gerais
 *  Escola de Engenharia
 *  Departamento de Engenharia de Estruturas
 *
 *  Author's email :    insane@dees.ufmg.br
 *  Author's website :  http://insane.dees.ufmg.br
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package br.ufmg.dees.insane.ui.web;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;

public class FilesUtils {
		
	public FilesUtils() {
	}

	/** A method that saves a byte[] into a file. 
	 * @param fileName The name of the file
	 * @param binData a byte[]
	 * @param filesFolder The folder name into which the file will be saved
	 */
	public static void saveFile(String fileName, String filesFolder, InputStream is, int size) throws Exception{
		File newdir = new File(filesFolder);
		// if the folder does not exist, create it!
		if (newdir.mkdir()) {;}
		// defining the new file name
		File newFile = new File(filesFolder, fileName);
		byte binData[] = new byte[size];
		try {
			is.read(binData);
			FileOutputStream output = new FileOutputStream(newFile);
			try {
				output.write(binData);
			} finally {
				output.close();
			}
		} catch (Exception e) {
			throw new Exception(e.getLocalizedMessage());
		}
	}// end of saveFile
	
	protected static void cleanFilesFolder(String filesFolder){
		File newdir = new File(filesFolder);
		// if the folder does not exist, create it!
		if (newdir.mkdir()) {;}
		File[] listFiles = newdir.listFiles();
		for (int i=0;i<listFiles.length;i++){
			listFiles[i].delete();
		}
	}

	/** 
	 * 
	 * @param fileName the full path to the file, with the name included.
	 * @return the file in binary data
	 */
	public static byte[] loadBin(String fileName) {
		try {
			FileInputStream input = new FileInputStream(new File(fileName));
			ByteArrayOutputStream output = new ByteArrayOutputStream();
			byte buf[] = new byte[1024];
			for (;;) {
				int noBytesRead = input.read(buf);
				if (noBytesRead == -1) {
					return output.toByteArray();
				}
				output.write(buf, 0, noBytesRead);
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}// end of loadImage
	
	/** reads an inputstream as a byte[]
	 * 
	 * @param fileName the full path to the file, with the name included.
	 * @return the file in binary data
	 */
	public static byte[] loadInpStream(InputStream isName) {
		try {
			ByteArrayOutputStream output = new ByteArrayOutputStream();
			byte buf[] = new byte[1024];
			for (;;) {
				int noBytesRead = isName.read(buf);
				if (noBytesRead == -1) {
					return output.toByteArray();
				}
				output.write(buf, 0, noBytesRead);
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}// end of loadInpStream
	
	public static String readTxtFile(String fileName, String filesFolder){
		String result="";
		try {
			String fullFileName="";
			if (filesFolder.equals("")) fullFileName=fileName;
			else fullFileName=filesFolder+ File.separator+fileName;
			BufferedReader in = new BufferedReader(new FileReader(fullFileName));
			String texto;  
			while( ( texto = in.readLine()) != null )
			{
				result+=texto;
				result+="\n";
			}
			in.close(); 
		} catch (Exception e) {
			return "Could not read the file!";
		}
		return result;
	}
	
//	 returns the file name sufix
	protected static String getFileSufix(String fileName){
		return fileName.substring(fileName.lastIndexOf(".")+1, fileName.length()).toLowerCase();
	}
	
//	 returns the file short name = modelName
	protected static String getShortName(String fileName){
		String modelName="";
		int index =fileName.lastIndexOf(File.separator);
		
		int index2 =fileName.lastIndexOf("\\");		
		if (index>0) modelName = fileName.substring(index+1, fileName.length());
		else if (index2>0) {
			// the IE sends the file separator of the user, not of the server one!!!!
			modelName = fileName.substring(index2+1, fileName.length());
			}
		else modelName=fileName;
		modelName=modelName.substring(0,modelName.lastIndexOf('.'));
		index = modelName.indexOf("-STEP");
		if (index>0) modelName = modelName.substring(0, index);
		index = modelName.indexOf("-Load");
		if (index>0) modelName = modelName.substring(0, index);
		return modelName;
	}
	
//	 returns the file short name to download window (name.ext without path)
	protected static String getDownName(String fileName){
		String modelName="";
		int index =fileName.lastIndexOf(File.separator);
		int index2 =fileName.lastIndexOf("\\");
		if (index>0) {
			modelName = fileName.substring(index+1, fileName.length());
		}
		else if (index2>0) {
			// the IE sends the file separator of the user, not of the server one!!!!
			modelName = fileName.substring(index2+1, fileName.length());
			}		
		else modelName=fileName;
		return modelName;
	}

	//	 replaces the file name sufix
	protected static String replaceFileSufix(String fileName, String sufix){		
		return fileName.substring(0, fileName.lastIndexOf(".")+1)+sufix;
	}
}
