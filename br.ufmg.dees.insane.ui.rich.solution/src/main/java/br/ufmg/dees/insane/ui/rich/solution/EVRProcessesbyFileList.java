package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.geometry.particlegenerator.ParticleGenerator;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.Wu2017LinearEnergeticFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.WuXiCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.parser.gmeshToXml.ModelManager;
import br.ufmg.dees.insane.parser.gmeshToXml.SetUpXMLFile;
import br.ufmg.dees.insane.parser.gmeshfilegenerator.GmeshFileGenerator;
import br.ufmg.dees.insane.parser.parserRVE.RVE;
import br.ufmg.dees.insane.persistence.PersistenceAsCsv;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.persistence.SQLiteManager;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Optional;
import java.util.Random;

import antlr.collections.List;

public class EVRProcessesbyFileList {
	
		public static void main(String[] args) {
			
			// caminho dos arquivos a serem executados
			String path;
			
			if (args.length>0) {
				path = args[0];
			} else {
				path = "C:\\Users\\Saulo\\OneDrive\\UFMG\\DOC\\scientific_initiation_students\\adalberto\\experiments_mef\\evr_study\\xml\\";
			}
			
			String DB_URL = "jdbc:sqlite:" + path +"processing_log.db";
			ArrayList<String> filesXml = listFilesWithExtension(path, ".xml");
			
			
		try (Connection conn = DriverManager.getConnection(DB_URL)) {
			createTableIfNotExists(conn);
			for (String file : filesXml) {
				
				System.out.println("=============================================================");
				System.out.println("Processamento do modelo: " + file);
                LocalDate startDate = LocalDate.now();
                LocalTime startTime = LocalTime.now();
                long startNano = System.nanoTime();
                long heapBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

				String name = file + ".xml";
				runAsCsv(path, name);

                long endNano = System.nanoTime();
                long heapAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
                LocalDate endDate = LocalDate.now();
                LocalTime endTime = LocalTime.now();

                Duration duration = Duration.ofNanos(endNano - startNano);
                String formattedDuration = formatDuration(duration);

                logProcessing(conn, file, startDate, startTime, endDate, endTime, formattedDuration, heapBefore, heapAfter);
                System.out.println("Total time: " + formattedDuration);  
			}
			System.exit(0);
		} catch (SQLException e) {
            e.printStackTrace();
        }
	};
	

	
    public static String formatarTempo(long tempoEmMs) {
        long horas = tempoEmMs / 3_600_000;
        long minutos = (tempoEmMs % 3_600_000) / 60_000;
        long milissegundosRestantes = tempoEmMs % 60_000;

        double segundosComDecimais = milissegundosRestantes / 1000.0;

        return String.format("%02d:%02d:%06.4f", horas, minutos, segundosComDecimais);
    }
    
	public static void runAsCsv(String parentPath, String name) {

		String path = parentPath + name;

		final long startTimeAnalysis = System.currentTimeMillis();

		PersistenceAsXml persistance = new PersistenceAsCsv();
		int i = name.lastIndexOf('.');
		name = name.substring(0, i);

		try {
			persistance.setPath(parentPath);
			persistance.setFileName(name);
			persistance.fillInsaneFromFile(path);

		} catch (Exception e) {
			e.printStackTrace();
		}

		Assembler a = Assembler.AssemblerFactory.createInstance(persistance.getModel(),
				persistance.getSolution().getSolverType(), persistance.getSolution().getClass().getSimpleName());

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

	}

	public static ArrayList<String> listFilesWithExtension(String directoryPath, String extension) {
		ArrayList<String> matchingFiles = new ArrayList<>();

		File directory = new File(directoryPath);

		if (!directory.isDirectory()) {
			throw new IllegalArgumentException("O caminho fornecido não é um diretório válido: " + directoryPath);
		}

		File[] files = directory.listFiles();

		if (files == null) {
			return matchingFiles;
		}

		for (File file : files) {
			if (file.isFile() && file.getName().toLowerCase().endsWith(extension.toLowerCase())) {
				String filename = file.getName();
				// Remove a extensão
				String filenameWithoutExtension = filename.substring(0, filename.length() - extension.length());
				matchingFiles.add(filenameWithoutExtension);
			}
		}

		return matchingFiles;
	}
	
    private static void createTableIfNotExists(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(""
            		+ "CREATE TABLE IF NOT EXISTS processing ("
            		+ "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "model TEXT,"
                    + "start_date TEXT,"
                    + "start_time TEXT,"
                    + "end_date TEXT,"
                    + "end_time TEXT,"
                    + "duration TEXT,"
                    + "cpu_name TEXT,"
                    + "total_memory_mb INTEGER,"
                    + "processors INTEGER,"
                    + "cpu_arch TEXT,"
                    + "cpu_cores INTEGER,"
                    + "heap_before_mb INTEGER,"
                    + "heap_after_mb INTEGER)");
        }
    }

    private static void logProcessing(Connection conn, String file, LocalDate startDate, LocalTime startTime,
                                      LocalDate endDate, LocalTime endTime, String formattedDuration,
                                      long heapBefore, long heapAfter) throws SQLException {

        String cpuName = Optional.ofNullable(System.getenv("PROCESSOR_IDENTIFIER")).orElse(System.getProperty("os.arch"));
        String cpuArch = System.getProperty("os.arch");
        int processors = Runtime.getRuntime().availableProcessors();
        int cpuCores = getPhysicalCoreCount();
        long totalMemoryMb = Runtime.getRuntime().maxMemory() / (1024 * 1024);
        int heapBeforeMb = (int) (heapBefore / (1024 * 1024));
        int heapAfterMb = (int) (heapAfter / (1024 * 1024));

        String formattedStartTime = startTime.format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        String formattedEndTime = endTime.format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));

        try (PreparedStatement ps = conn.prepareStatement(""
        		+ "INSERT INTO processing ("
        		+ "model, start_date, start_time, end_date, end_time, duration,"
                + "cpu_name, total_memory_mb, processors, cpu_arch, cpu_cores,"
                + "heap_before_mb, heap_after_mb"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, file);
            ps.setString(2, startDate.toString());
            ps.setString(3, formattedStartTime);
            ps.setString(4, endDate.toString());
            ps.setString(5, formattedEndTime);
            ps.setString(6, formattedDuration);
            ps.setString(7, cpuName);
            ps.setLong(8, totalMemoryMb);
            ps.setInt(9, processors);
            ps.setString(10, cpuArch);
            ps.setInt(11, cpuCores);
            ps.setInt(12, heapBeforeMb);
            ps.setInt(13, heapAfterMb);
            ps.executeUpdate();
        }
    }

    private static void exportToCSV(Connection conn, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename));
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM processing")) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            for (int i = 1; i <= columnCount; i++) {
                writer.print(meta.getColumnName(i));
                if (i < columnCount) writer.print(",");
            }
            writer.println();

            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    writer.print(rs.getString(i));
                    if (i < columnCount) writer.print(",");
                }
                writer.println();
            }

            System.out.println("Exported processing data to: " + filename);

        } catch (Exception e) {
            System.err.println("Failed to export data: " + e.getMessage());
        }
    }

    private static int getPhysicalCoreCount() {
        try {
            com.sun.management.OperatingSystemMXBean osBean =
                    (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
            return osBean.getAvailableProcessors();
        } catch (Exception e) {
            return Runtime.getRuntime().availableProcessors();
        }
    }

    private static String formatDuration(Duration duration) {
        long millis = duration.toMillis();
        long hours = millis / 3600000;
        long minutes = (millis % 3600000) / 60000;
        long seconds = (millis % 60000) / 1000;
        long milliseconds = millis % 1000;
        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, milliseconds);
    }
}