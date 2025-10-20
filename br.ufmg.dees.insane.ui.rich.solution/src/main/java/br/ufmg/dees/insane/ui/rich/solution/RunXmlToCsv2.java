package br.ufmg.dees.insane.ui.rich.solution;

import java.awt.Font;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;

import javax.swing.JFileChooser;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.persistence.PersistenceAsCsv;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.util.loads.LoadCombination;

public class RunXmlToCsv2 {

  private static JFileChooser fileChooser = new JFileChooser();
  private static String path;
  private static String parentPath;
  private static String name;
  private static String saveToPathTextField;

  public static void main(String[] args) {

    final long startTimeAnalysis = System.currentTimeMillis();

    // --- NOVO: obter diretório (por argumento ou por diálogo) ---
    String directoryPath = null;
    if (args != null && args.length > 0 && args[0] != null && !args[0].isEmpty()) {
      directoryPath = args[0];
    } else {
      // Abre JFileChooser para selecionar diretório
      fileChooser = new JFileChooser();
      fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
      fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
      int retVal = fileChooser.showDialog(null, "Escolha o diretório com os XMLs");
      if (retVal == JFileChooser.APPROVE_OPTION && fileChooser.getSelectedFile() != null) {
        directoryPath = fileChooser.getSelectedFile().getAbsolutePath();
      }
    }

    if (directoryPath == null) {
      System.out.println("Nenhum diretório selecionado. Encerrando.");
      System.exit(0);
    }

    File dir = new File(directoryPath);
    if (!dir.exists() || !dir.isDirectory()) {
      System.out.println("Caminho informado não é um diretório válido: " + directoryPath);
      System.exit(0);
    }

    // Lista todos os arquivos .xml no diretório (não recursivo)
    File[] files = dir.listFiles((d, filename) -> {
      String lower = filename.toLowerCase();
      return lower.endsWith(".xml");
    });

    if (files == null || files.length == 0) {
      System.out.println("Nenhum arquivo .xml encontrado em: " + directoryPath);
      System.exit(0);
    }

    // Para cada arquivo XML encontrado, roda exatamente a mesma lógica que existia antes,
    // apenas garantindo que fileChooser.getSelectedFile() aponte para o arquivo atual.
    for (File file : files) {
      /*
       * Mantive aqui a criação do objeto persistance exatamente como no código original,
       * e todas as chamadas subsequentes (setPath, setFileName, fillInsaneFromFile, etc.)
       * sem alterações de lógica.
       */
      PersistenceAsXml persistance = new PersistenceAsCsv();

      // simulando comportamento original que usava fileChooser.getSelectedFile()
      fileChooser.setSelectedFile(file);

      path = file.getAbsolutePath();
      parentPath = file.getParent();
      name = file.getName();
      int i = name.lastIndexOf('.');
      if (i > 0) {
        name = name.substring(0, i);
      }

      try {
        persistance.setPath(parentPath);
        persistance.setFileName(name);
        persistance.fillInsaneFromFile(path);
        //((PersistenceAsCsv) persistance).fillInsaneFromCsvFile(path);
      } catch (Exception e) {
        e.printStackTrace();
        // continua para o próximo arquivo em caso de erro
        continue;
      }

      Assembler a = Assembler.AssemblerFactory.createInstance(
          persistance.getModel(),
          persistance.getSolution().getSolverType(),
          persistance.getSolution().getClass().getSimpleName());

      ArrayList<Assembler> al = new ArrayList<Assembler>();

      persistance.setId("Main");
      persistance.init();
      a.setModel(persistance.getModel());
      persistance.getModel().addObserver(persistance);
      persistance.getSolution().setAssembler(a);

      Iterator<LoadCombination> it = persistance.getModel().getLoadCombinationsList().iterator();
      ((PersistenceAsCsv) persistance).initVtkWriter();
      while (it.hasNext()) {
        LoadCombination loadCombination = it.next();
        persistance.getSolution().setLoadCombination(loadCombination);
        try {
          persistance.getSolution().execute();

          long endTimeAnalysis = System.currentTimeMillis();
          System.out.println("Total time of the analysis:");
          System.out.println(endTimeAnalysis - startTimeAnalysis + " ms");
        } catch (Exception e) {
          e.printStackTrace();
        }
      }

      // fim do processamento do arquivo atual
    }

    System.exit(0);
  }

  // Mantive o método readFile caso queira voltar ao comportamento anterior; não é usado na nova
  // lógica de processamento em lote por diretório, mas deixei aqui intacto.
  public static String readFile() {
    fileChooser = new JFileChooser();
    fileChooser.requestFocus();
    fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
    String path = System.getProperty("user.home");
    String s = "";
    int retVal = fileChooser.showDialog(null, "Choose File");
    if (retVal == JFileChooser.APPROVE_OPTION) {
      // Getting the file name
      s = fileChooser.getSelectedFile().getName();

      // Getting the file extension
      String ext = new String();
      int i = s.lastIndexOf('.');
      if (i > 0 && i < s.length() - 1) {
        ext = s.substring(i + 1).toLowerCase();
      }
      // Comparing the extension
      if (!ext.equals("xml")) {
        s = s + ".xml";
        File file = fileChooser.getSelectedFile();
        // Changing the file in case of no good extensions
        fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
      }
    }
    if (fileChooser.getSelectedFile() != null) {
      path = fileChooser.getSelectedFile().getAbsolutePath();
    }
    fileChooser.setVisible(false);
    return path;
  }

}

