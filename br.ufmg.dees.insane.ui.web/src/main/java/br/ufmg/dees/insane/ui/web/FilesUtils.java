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

	public static byte[] loadImage(String imageName, String filesFolder) {
		try {
			FileInputStream input = new FileInputStream(new File(filesFolder, imageName));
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
	
	public static String readTxtFile(String fileName, String filesFolder){
		String result="";
		try {
			BufferedReader in = new BufferedReader(new FileReader(filesFolder+ File.separator+fileName));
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
		if (index>0) modelName = fileName.substring(index+1, fileName.length());
		modelName=fileName.substring(0,fileName.lastIndexOf('.'));
		index = modelName.indexOf("-STEP");
		if (index>0) modelName = modelName.substring(0, index);
		index = modelName.indexOf("-Load");
		if (index>0) modelName = modelName.substring(0, index);
		return modelName;
	}
	
//	 returns the file short name to download window
	protected static String getDownName(String fileName){
		String modelName="";
		int index =fileName.lastIndexOf(File.separator);
		if (index>0) modelName = fileName.substring(index+1, fileName.length());
		return modelName;
	}


}
