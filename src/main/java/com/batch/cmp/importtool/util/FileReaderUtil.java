package com.iqvia.cmp.importtool.util;

import com.iqvia.cmp.importtool.exception.OtcsServiceException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class FileReaderUtil {
	public static final Logger log = LoggerFactory.getLogger(FileReaderUtil.class);

	public static boolean getReadEmptyFolders() {
		return false;
	}

	public static List<String> getSubFolders(String rootFolderPath, boolean getEmptyFolders) {
		log.info("FolderBasesConnector -> getSubFolders Fetching sub folders {}",rootFolderPath);
		Path path = Paths.get(rootFolderPath);
		List<String> subDirectoryPaths = new ArrayList<>();
		if (StringUtils.isNotBlank(path.toString())
				&& Files.exists(path) && Files.isDirectory(path)) {
			subDirectoryPaths = (getEmptyFolders) ? getStreamOfPaths(rootFolderPath)
					: getSubFoldersWithFiles(rootFolderPath);
			log.info("Count Sub Directories {}", subDirectoryPaths.size());
		}
		return subDirectoryPaths;
	}

	private static List<String> getStreamOfPaths(String rootFolderPath) {
		try (Stream<Path> paths = Files.walk(Paths.get(rootFolderPath))) {
			return paths.sorted().filter(Files::isDirectory).map(Object::toString).toList();
		} catch (IOException e) {
			log.error("Failed to getSubFolders from the local file system", e);
		}
		return new ArrayList<>();
	}
	
	private static List<String> getSubFoldersWithFiles(String rootFolderPath) {
		log.info("FolderBasesConnector -> getSubFoldersWithFiles Fetching sub folders with files");
		List<String> subDirectoriesWithFiles = getStreamOfPaths(rootFolderPath).stream().filter(dir -> {
			try (Stream<Path> files = Files.list(Paths.get(dir))) {
				return files.anyMatch(Files::isRegularFile);
			} catch (Exception e) {
				log.error("Error reading files in directory Partition");
			}
			return false;
		}).sorted().map(Object::toString).toList();

		log.info("Count Sub Directory With Files {}", subDirectoriesWithFiles.size());
		return subDirectoriesWithFiles;
	}
	
	public static List<String> getFilesList(String folderPath) {
		try (Stream<Path> paths = Files.list(Paths.get(folderPath))) {
			List<String> filesList = paths.sorted().filter(Files::isRegularFile).map(Objects::toString).toList();
			log.info("Files count in the directory {} = {}",folderPath, filesList.size());
			return filesList;
		} catch (IOException e) {
			log.error("Failed to getSubFolders from the path {}",folderPath, e);
		}
		return new ArrayList<>();
	}

	public static File getFile(String filePath) {
		Path path = Paths.get(filePath);
		if(Files.exists(path)) {
			return path.toFile();
		}else{
			log.error("File Not Present {}",filePath);
			throw new OtcsServiceException("File Not Present "+filePath);
		}
    }

	public static boolean checkFileExistOrThrowException(String filePath) {
		if (!Files.exists(Paths.get(filePath))) {
			throw new OtcsServiceException("CSV file Not found at location " + filePath);
		}
		return true;
	}

}
