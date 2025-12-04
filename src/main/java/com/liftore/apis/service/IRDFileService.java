package com.liftore.apis.service;

import com.liftore.apis.dto.file.RDFileInfo;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.enums.RDFileType;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.nio.file.Path;
import java.util.List;

public interface IRDFileService {
    RDFile save(MultipartFile file);

    RDFile save(MultipartFile file, boolean compress);

    RDFile save(String fileName);

    public List<RDFile> saveAll(String fileNames);

    public List<RDFile> saveAll(List<MultipartFile> files);

    public List<RDFile> saveAll(List<MultipartFile> files, boolean compress);

    public Page<RDFile> findAll(Integer pageNo, Integer size, RDFileType type);

    RDFile getFileObjectFromUrl(String url);

    RDFile findByUrl(String uri);

    List<RDFile> checkAndUpdateFileList(List<RDFile> files, String fileNames);

    ResponseEntity<?> handleImageProcessing(String requestURL);

    List<RDFile> saveFilesFromLocation(Path filePath);

    List<RDFile> saveFilesFromLocation(Path filePath, String... excludeFileExtensions);

    RDFileInfo extractFileInfoFromURL(String requestURL);

    String downloadSingleFileFromURL(String downloadPath, String saveDir, String fileName);

    String mergeTwoPDF(String firstPDFPath, String secondPDFPath, String saveDir, String fileName);

    BufferedInputStream getMergedFiles(String basePath, String fileName);

    List<String> updateExistingPathFile(Path directoryPath, List<RDFile> files, String... excludeFileExtensions);

    String delete(String name);
}
