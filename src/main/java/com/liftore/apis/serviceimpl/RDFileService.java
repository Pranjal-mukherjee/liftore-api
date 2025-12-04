package com.liftore.apis.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.file.RDFileInfo;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.enums.RDClause;
import com.liftore.apis.enums.RDFileType;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDFileRepository;
import com.liftore.apis.service.IRDFileService;
import com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi;
import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.tika.Tika;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.spi.IIORegistry;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@Service
public class RDFileService implements IRDFileService {
    private final RDFileRepository fileRepository;

    private Logger logger = LoggerFactory.getLogger(RDFileService.class);
    @Value("${file.upload.path}")
    private String UPLOAD_PATH;
    @Value("${file.load.path}")
    private String LOAD_PATH;
    private static final long MAX_FILE_SIZE_FOR_IMAGE_AND_CSS = 20 * 1024 * 1024;
    private static final long MAX_FILE_SIZE_FOR_XLS = 10 * 1024 * 1024;

    public RDFileService(RDFileRepository fileRepository) {
        this.fileRepository = fileRepository;
    }

    @Override
    public RDFile save(MultipartFile file) {
        return save(file, false);
    }

    public RDFile save(MultipartFile file, boolean compress) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            RDFile rdFile = new RDFile();
            String extension = new Tika().detect(file.getInputStream());
            String extractedExtension = FilenameUtils.getExtension(file.getOriginalFilename());
            extension = getProperExtension(extension, extractedExtension);
            setFileType(file.getSize(), extension, rdFile);
            IIORegistry.getDefaultInstance().registerServiceProvider(new WebPImageReaderSpi());
            String originalFilename = file.getOriginalFilename();
            String displayName = null;
            if (CommonUtils.isValidString(originalFilename)) {
                displayName = originalFilename.substring(0, originalFilename.lastIndexOf("."));
            }
            String uniqueFileName = UUID.randomUUID().toString();
            String uniqueFileNameExt = uniqueFileName + "." + extension;

            Path serverLocation = Paths.get(UPLOAD_PATH, uniqueFileNameExt);
            Path url = Paths.get(LOAD_PATH, uniqueFileNameExt);
            Files.createDirectories(serverLocation.getParent());
            Files.write(serverLocation, file.getBytes());


            if (CommonUtils.isImage(extension)) {
                BufferedImage bufferedImage = ImageIO.read(file.getInputStream());

                if (bufferedImage == null) {
                    throw new RDBaseException("Unsupported image format", HttpStatus.UNSUPPORTED_MEDIA_TYPE.value());
                }

                rdFile.setWidth(String.valueOf(bufferedImage.getWidth()));
                rdFile.setHeight(String.valueOf(bufferedImage.getHeight()));
            }


            rdFile.setName(uniqueFileName);
            rdFile.setExt(extension);
            rdFile.setServerLocation(serverLocation.toString());
            rdFile.setUrl(url.toString());
            rdFile.setPrefix(LOAD_PATH);
            rdFile.setDisplayName(displayName);
            return fileRepository.save(rdFile);
        } catch (Exception e) {
            logger.error("Error in fileSaveAll ", e);
        }
        return null;
    }

    @NotNull
    private static String getProperExtension(String mainExtension, String extractedExtension) {
        String subException = mainExtension.substring(mainExtension.lastIndexOf("/") + 1);
        if ("plain".equals(subException)) {
            if(CommonUtils.TEXT_EXTENSIONS.contains(extractedExtension)) {
                return extractedExtension;
            }
            else{
                return subException;
            }
        }
        else if("x-tika-msoffice".equals(subException) && "xls".equals(extractedExtension)) {
            return extractedExtension;
        }
        else if(CommonUtils.ZIP_EXTENSIONS.contains(subException) && "xlsx".equals(extractedExtension)) {
            return extractedExtension;
        }
        return subException;
    }

    private static void setFileType(Long fileSize, String extension, RDFile rdFile) {
        if (CommonUtils.isImage(extension)) {
            if (fileSize < MAX_FILE_SIZE_FOR_IMAGE_AND_CSS) {
                rdFile.setFileType(RDFileType.IMAGE);
            } else {
                throw new RDBaseException("Image Size Should Be Less Than 20MB", HttpStatus.BAD_REQUEST.value());
            }

        } else if ("xls".equals(extension) || "xlsx".equals(extension)) {
            if (fileSize < MAX_FILE_SIZE_FOR_XLS) {
                rdFile.setFileType(RDFileType.XLS);
            } else {
                throw new RDBaseException("XLS File Size Should Be Less Than 10MB", HttpStatus.BAD_REQUEST.value());
            }

        } else if ("css".equals(extension)) {
            if (fileSize < MAX_FILE_SIZE_FOR_IMAGE_AND_CSS) {
                rdFile.setFileType(RDFileType.CSS);
            } else {
                throw new RDBaseException("CSS File Size Should Be Less Than 2MB", HttpStatus.BAD_REQUEST.value());
            }

        }
    }

    public List<RDFile> saveFilesFromLocation(Path directoryPath) {
        return saveFilesFromLocation(directoryPath, null);
    }

    public List<RDFile> saveFilesFromLocation(Path directoryPath, String... excludeFileExtensions) {
        List<RDFile> savedFiles = new ArrayList<>();

        if (directoryPath == null || !Files.exists(directoryPath) || !Files.isDirectory(directoryPath)) {
            return savedFiles;
        }

        try (Stream<Path> paths = Files.walk(directoryPath)) {
            List<Path> sortedFiles = paths.filter(Files::isRegularFile)  // Only regular files
                    .filter(filePath -> {
                        String extension = FilenameUtils.getExtension(filePath.getFileName().toString());
                        if (excludeFileExtensions != null && excludeFileExtensions.length > 0) {
                            return Arrays.stream(excludeFileExtensions)
                                    .noneMatch(excluded -> excluded.equalsIgnoreCase(extension));
                        }
                        return true;
                    })
                    .sorted(Comparator.comparingInt(filePath -> {
                        String filename = filePath.getFileName().toString();
                        String numericPart = filename.replaceAll("[^\\d]", ""); // Extract numeric part

                        if (numericPart.isEmpty()) {
                            numericPart = "001"; // Default value if no numbers are found
                        }

                        try {
                            return Integer.parseInt(numericPart);
                        } catch (NumberFormatException e) {
                            return 1; // Fallback, though this case should not occur
                        }
                    })).toList();
            sortedFiles.forEach(filePath -> {
                try {
                    String originalFilename = filePath.getFileName().toString();
                    String extension = setExtension(filePath);
                    RDFile rdFile = new RDFile();
                    setFileType(Files.size(filePath), extension, rdFile);
                    String displayName = originalFilename.substring(0, originalFilename.length() - extension.length());
                    String uniqueFileName = UUID.randomUUID().toString();
                    String uniqueFileNameExt = uniqueFileName + "." + extension;

                    // Assuming UPLOAD_PATH and LOAD_PATH are directories for storage
                    Path serverLocation = Paths.get(UPLOAD_PATH, uniqueFileNameExt);
                    Path url = Paths.get(LOAD_PATH, uniqueFileNameExt);

                    // Ensure the target directory exists
                    Files.createDirectories(serverLocation.getParent());

                    // Copy file bytes from the source file to the destination location
                    Files.copy(filePath, serverLocation, StandardCopyOption.REPLACE_EXISTING);


                    if (CommonUtils.isImage(extension)) {
                        BufferedImage bufferedImage = ImageIO.read(filePath.toFile());

                        if (bufferedImage == null) {
                            throw new RDBaseException("Unsupported image format", HttpStatus.UNSUPPORTED_MEDIA_TYPE.value());
                        }

                        rdFile.setWidth(String.valueOf(bufferedImage.getWidth()));
                        rdFile.setHeight(String.valueOf(bufferedImage.getHeight()));

                        // Optimize and save compressed image
                        try {
                            optimizeImage(bufferedImage, extension, serverLocation);
                        } catch (Exception e) {
                            logger.error("Error optimizeImage: " + filePath.getFileName(), e);
                        }
                    }

                    // Set other RDFile properties

                    rdFile.setName(uniqueFileName);
                    rdFile.setExt(extension);
                    rdFile.setServerLocation(serverLocation.toString());
                    rdFile.setUrl(url.toString());
                    rdFile.setDisplayName(displayName);
                    rdFile.setPrefix(LOAD_PATH);

                    // Save RDFile record to the database
                    RDFile savedFile = fileRepository.save(rdFile);
                    savedFiles.add(savedFile);

                } catch (Exception e) {
                    logger.error("Error processing file: " + filePath.getFileName(), e);
                }
            });
        } catch (IOException e) {
            logger.error("Error reading files from directory: " + directoryPath, e);
        }
        return savedFiles;
    }

    private String setExtension(Path filePath) throws IOException {
        InputStream inputStream = Files.newInputStream(filePath);
        String extension = new Tika().detect(inputStream);
        String extractedExtension = FilenameUtils.getExtension(filePath.getFileName().toString());
        return getProperExtension(extension,extractedExtension);
    }

    // Method to optimize and compress images
    private void optimizeImage(BufferedImage image, String extension, Path destination) throws IOException {
        try (OutputStream os = Files.newOutputStream(destination, StandardOpenOption.CREATE)) {
            ImageWriter writer = ImageIO.getImageWritersByFormatName(extension).next();
            ImageOutputStream ios = ImageIO.createImageOutputStream(os);
            writer.setOutput(ios);

            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(0.70f); // Adjust compression (1.0 = max quality, 0.0 = max compression)
            }

            writer.write(null, new IIOImage(image, null, null), param);
            writer.dispose();
        }
    }


    @Override
    public RDFile save(String fileName) {
        if (CommonUtils.isValidString(fileName)) {
            RDFile file = fileRepository.findByName(fileName);
            if (file != null) {
                return file;
            }
        }
        return null;
    }

    @Override
    public List<RDFile> saveAll(String fileNames) {
        if (CommonUtils.isValidString(fileNames)) {
            List<RDFile> files = new ArrayList<>();
            String[] names = fileNames.split(",");
            for (String name : names) {
                RDFile file = save(name);
                if (file != null) {
                    files.add(file);
                }
            }
            return files;
        }
        return null;
    }


    @Override
    public List<RDFile> saveAll(List<MultipartFile> files) {
        return saveAll(files, false);
    }

    @Override
    public Page<RDFile> findAll(Integer pageNo, Integer size, RDFileType type) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size, 25, "id", "desc");
        if (type == null) {
            return fileRepository.findAll(pageable);
        }
        return fileRepository.findAllByFileType(type, pageable);


    }

    public List<RDFile> saveAll(List<MultipartFile> files, boolean compress) {
        List<RDFile> rdFiles = new ArrayList<>();
        if (files == null || files.isEmpty()) {
            return null;
        }
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            try {
                RDFile rdFile = save(file, compress);
                rdFiles.add(rdFile);
            } catch (Exception e) {
                logger.error("Error in fileSaveAll ", e);
            }
        }
        return rdFiles;
    }

    @Override
    public RDFile getFileObjectFromUrl(String url) {
        try {
            URI uriObj = new URI(url);
            String uri = uriObj.getPath();
            return findByUrl(uri);

        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public RDFile findByUrl(String uri) {
        return fileRepository.findByUrl(uri);
    }

    @Override
    public List<RDFile> checkAndUpdateFileList(List<RDFile> files, String fileNames) {
        if (!CommonUtils.isValidString(fileNames)) {
            return null;
        }
        List<String> fileNameList = Arrays.asList(fileNames.split(","));
        List<RDFile> existingFiles = fileRepository.findByNameIn(fileNameList);
        if (existingFiles == null) {
            return files;
        }
        files = existingFiles;
        return files;
    }

    @Override
    public ResponseEntity<?> handleImageProcessing(String requestURL) {
        try {
            RDFileInfo fileInfo = extractFileInfoFromURL(requestURL);
            if (fileInfo == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing image");
            }
            String filename = fileInfo.getName();
            String extension = fileInfo.getExtension();
            Float compressionQuality = fileInfo.getCompressionQuality();

            // Load the original image from the database or original location
            RDFile rdFile = fileRepository.findByName(filename);
            if (rdFile == null) {
                logger.debug("File not found: " + filename);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Original image not found");
            }

            Path originalImagePath = Paths.get(rdFile.getServerLocation());
            if (!Files.exists(originalImagePath)) {
                logger.debug("Original ImagePath not found: " + originalImagePath);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Original image file not found");
            }

            // Register WebP plugin if WebP is detected (via TwelveMonkeys)
            if ("webp".equals(extension)) {
                IIORegistry.getDefaultInstance().registerServiceProvider(new WebPImageReaderSpi());
            }

            // Process the image (crop/compress)
            BufferedImage originalImage = ImageIO.read(originalImagePath.toFile());
            if (originalImage == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error reading image");
            }

            if (CommonUtils.isValidString(fileInfo.getWidth()) && CommonUtils.isValidString(fileInfo.getHeight())) {
                BufferedImage croppedImage = resizeImageWithRatio(originalImage, Integer.parseInt(fileInfo.getWidth()), Integer.parseInt(fileInfo.getHeight()));

                // Save the cropped image to disk for future direct serving
                Path croppedImagePath = Paths.get(UPLOAD_PATH, fileInfo.getFullName());
                Files.createDirectories(croppedImagePath.getParent());

                byte[] croppedImageBytes = null;
                if (!"webp".equals(fileInfo.getExtension())) {
                    croppedImageBytes = compressToFormat(croppedImage, extension, compressionQuality);
                } else {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(croppedImage, "jpg", baos);
                    croppedImageBytes = baos.toByteArray();
                }
                Files.write(croppedImagePath, croppedImageBytes);
                return ResponseEntity.ok()
                        .contentType(getMediaTypeFromExtension(extension))
                        .body(croppedImageBytes);
            } else {
                byte[] originalImageBytes;
                if (!"webp".equals(extension)) {
                    originalImageBytes = compressToFormat(originalImage, extension, compressionQuality);
                } else {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(originalImage, "jpg", baos);
                    originalImageBytes = baos.toByteArray();
                }
                return ResponseEntity.ok()
                        .contentType(getMediaTypeFromExtension(extension))
                        .body(originalImageBytes);
            }


        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing image");
        }
    }


    public RDFileInfo extractFileInfoFromURL2(String requestURL) {
        // Extract the filename from the URL
        String filename = extractFilenameFromURL(requestURL);

        // Extract the extension from the filename
        String extension = extractExtensionFromURL(requestURL);
        if (!CommonUtils.isValidString(extension)) {
            extension = "jpg";
        }

        // Extract width and height if present (assuming the format is _WIDTHxHEIGHT)
        String width = extractWidthFromURL(requestURL);
        String height = extractHeightFromURL(requestURL);
        String fullName = requestURL.substring(requestURL.lastIndexOf("/") + 1);
        String compressionQualityString = extractCompressionQualityFromURL(requestURL);
        Float compressionQuality = 1.0f;
        if (CommonUtils.isValidString(compressionQualityString)) {
            compressionQuality = (Float.valueOf(compressionQualityString) / 100);
        }
        // Create the RDFileInfo object with the extracted values
        return new RDFileInfo(fullName, filename, extension, width, height, compressionQuality);
    }

    @Override
    public RDFileInfo extractFileInfoFromURL(String requestURL) {

        String filename = null;
        String compressionQualityString;
        Float compressionQuality = 1.0f;
        String width = null;
        String height = null;


        String urlWithoutExtension = requestURL.substring(requestURL.lastIndexOf("/") + 1).split("\\.")[0];
        String extension = requestURL.split("\\.")[1];
        if (!CommonUtils.isValidString(extension)) {
            extension = "jpg";
        }

        String fullName = requestURL.substring(requestURL.lastIndexOf("/") + 1);

        int underscoreIndex = CommonUtils.countOccurredValue(urlWithoutExtension, "_");
        if (underscoreIndex == 3) {
            String[] parts = urlWithoutExtension.split("_");
            filename = parts[0];
            String sizeString = parts[1];
            width = sizeString.split("x")[0];
            height = sizeString.split("x")[1];
            compressionQualityString = parts[3];
            if (CommonUtils.isValidString(compressionQualityString)) {
                compressionQuality = (Float.valueOf(compressionQualityString) / 100);
            }
        } else if (underscoreIndex == 2) {
            String[] parts = urlWithoutExtension.split("_");
            filename = parts[0];
            compressionQualityString = parts[2];
            if (CommonUtils.isValidString(compressionQualityString)) {
                compressionQuality = (Float.valueOf(compressionQualityString) / 100);
            }
        } else if (underscoreIndex == 1) {
            String[] parts = urlWithoutExtension.split("_");
            filename = parts[0];

            String[] sizeArray = parts[1].split("x");
            width = sizeArray[0];
            height = sizeArray[1];
        } else if (underscoreIndex <= 0) {
            filename = urlWithoutExtension;
        }
        return new RDFileInfo(fullName, filename, extension, width, height, compressionQuality);
    }

    private String extractFilenameFromURL(String url) {
        // Extract the part after "/images/"
        String[] parts = url.split("/");
        if (parts.length > 2) {
            String filePart = parts[2];
            // Remove any query parameters if present
            return filePart.split("_")[0];
        }
        throw new IllegalArgumentException("Invalid URL format");
    }

    private String extractExtensionFromURL(String url) {
        int dotIndex = url.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < url.length() - 1) {
            return url.substring(dotIndex + 1).toLowerCase(); // Return extension in lowercase
        }
        throw new IllegalArgumentException("No file extension found");
    }

    private String extractWidthFromURL(String url) {
        String[] parts = url.split("_");
        if (parts.length > 1) {
            String dimensionPart = parts[1]; // e.g., "500x500.webp"
            String[] dimensions = dimensionPart.split("x");
            if (dimensions.length > 0) {
                try {
                    return dimensions[0]; // Return width
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid width format");
                }
            }
        }
        throw new IllegalArgumentException("Width not specified in the filename");
    }

    private String extractCompressionQualityFromURL(String url) {
        String[] parts = url.split("_");
        if (parts.length > 2) {
            String dimensionPart = parts[3]; // e.g., "500x500.webp"
            String[] dimensions = dimensionPart.split("\\.");
            if (dimensions.length > 0) {
                try {
                    return dimensions[0]; // Return width
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid width format");
                }
            }
        }
        return null;
    }

    private String extractHeightFromURL(String url) {
        String[] parts = url.split("_");
        if (parts.length > 1) {
            String dimensionPart = parts[1]; // e.g., "500x500.webp"
            String[] dimensions = dimensionPart.split("x");
            if (dimensions.length > 1) {
                try {
                    return dimensions[1].split("\\.")[0]; // Return height, stripping the extension
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid height format");
                }
            }
        }
        throw new IllegalArgumentException("Height not specified in the filename");
    }

    public BufferedImage cropCenter(BufferedImage originalImage, int width, int height) {
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        // Calculate crop dimensions
        int x = Math.max(0, (originalWidth - width) / 2);
        int y = Math.max(0, (originalHeight - height) / 2);

        // Crop the image
        return originalImage.getSubimage(x, y, Math.min(width, originalWidth - x), Math.min(height, originalHeight - y));
    }

    public byte[] compressToFormat(BufferedImage image, String format, Float compressionQuality) throws IOException {
        if (compressionQuality == null) {
            compressionQuality = 1.0f;
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageWriter writer = ImageIO.getImageWritersByFormatName(format).next();
        ImageOutputStream ios = ImageIO.createImageOutputStream(baos);
        writer.setOutput(ios);

        ImageWriteParam param = writer.getDefaultWriteParam();

        // Set compression if applicable (e.g., for JPEG and WebP)
        if (format.equalsIgnoreCase("jpeg") || format.equalsIgnoreCase("jpg") || format.equalsIgnoreCase("png")) {
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(compressionQuality); // Compression quality (0 to 1)
        }

        // Write the image to output stream
        writer.write(null, new IIOImage(image, null, null), param);
        ios.close();
        writer.dispose();

        return baos.toByteArray();
    }


    private MediaType getMediaTypeFromExtension(String extension) {
        switch (extension.toLowerCase()) {
            case "jpg":
            case "jpeg":
                return MediaType.IMAGE_JPEG;
            case "png":
                return MediaType.IMAGE_PNG;
            case "gif":
                return MediaType.IMAGE_GIF;
            case "webp":
                return MediaType.valueOf("image/webp"); // WEBP is not in MediaType by default
            default:
                throw new IllegalArgumentException("Unsupported image format: " + extension);
        }
    }

    public static BufferedImage resizeImageWithRatio(BufferedImage originalImage, int maxWidth, int maxHeight) {
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        // Calculate the scaling factor to maintain the aspect ratio
        float widthRatio = (float) maxWidth / originalWidth;
        float heightRatio = (float) maxHeight / originalHeight;
        float scalingFactor = Math.min(widthRatio, heightRatio);

        // Calculate the new dimensions
        int newWidth = Math.round(originalWidth * scalingFactor);
        int newHeight = Math.round(originalHeight * scalingFactor);

        // Create a resized image with the new dimensions
        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, originalImage.getType());
        Graphics2D g = resizedImage.createGraphics();
        g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g.dispose();  // Release resources
        return resizedImage;
    }


    public List<File> downloadMultipleFilesFromURL(List<String> downloadPaths, String saveDir) {
        try {
            if (downloadPaths == null || downloadPaths.isEmpty()) {
                return null;
            }
            List<File> savedFiles = new ArrayList<>();
            Path path = Paths.get(saveDir);
            for (String downloadPath : downloadPaths) {
                URI uri = new URI(downloadPath);
                URL url = uri.toURL();
                InputStream inputStream = url.openStream();
                Files.copy(inputStream, path, StandardCopyOption.REPLACE_EXISTING);
                savedFiles.add(path.toFile());
            }
            return savedFiles;
        } catch (Exception e) {
            logger.error("Error in downloading file", e);
        }
        return null;
    }

    @Override
    public String downloadSingleFileFromURL(String downloadPath, String saveDir, String fileName) {
        try {
            if (!CommonUtils.isValidString(downloadPath) && !CommonUtils.isValidString(saveDir)) {
                return null;
            }

            Path path = Paths.get(saveDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            path = path.resolve(fileName);

            URI uri = new URI(downloadPath);
            URL url = uri.toURL();
            InputStream inputStream = url.openStream();
            Files.copy(inputStream, path, StandardCopyOption.REPLACE_EXISTING);
            return path.toString();
        } catch (Exception e) {
            logger.error("Error in downloading file", e);
        }
        return null;
    }

    @Override
    public String mergeTwoPDF(String firstPDFPathString, String secondPDFPathString, String saveDir, String fileName) {
        try {
            if (!CommonUtils.isValidMultipleStrings(RDClause.AND, firstPDFPathString, saveDir, saveDir, secondPDFPathString)) {
                throw new NullPointerException("Required values are missing");
            }

            Path path = Paths.get(saveDir);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            PDFMergerUtility pdfMergerUtility = new PDFMergerUtility();
            pdfMergerUtility.addSource(firstPDFPathString);
            pdfMergerUtility.addSource(secondPDFPathString);
            pdfMergerUtility.setDestinationFileName(path.resolve(fileName).toString());
            pdfMergerUtility.setDocumentMergeMode(null);

            /*Why Pass null?
                Passing null is shorthand for saying:
                    •   “I don’t care about how memory is managed; use the default settings.”

                The default behavior:
                    •   Uses the available system memory for the merge operation.
                    •   May create temporary files if needed to avoid memory overflow.
            */
        } catch (Exception e) {
            logger.error("Error in mergeTwoPDF ", e);
        }
        return null;
    }

    @Override
    public BufferedInputStream getMergedFiles(String basePath, String fileName) {
        try {
            Path path = Paths.get(basePath);
            PDFMergerUtility pdfMergerUtility = new PDFMergerUtility();

            // List all PDF files in the directory
            try (Stream<Path> files = Files.list(path)) {
                files.filter(p -> {
                            boolean isRegularFile = Files.isRegularFile(p);
                            String storedFileName = p.getFileName().toString();
                            boolean startsWithShipment = storedFileName.startsWith("shipment-");
                            boolean endsWithPdf = storedFileName.endsWith(".pdf");

                            // Print details to verify the condition
                            if (isRegularFile && startsWithShipment && endsWithPdf) {
                                System.out.println("Matching file: " + p.toString());
                            } else {
                                // Optional: log or print non-matching files if needed
                                // System.out.println("Non-matching file: " + p.toString());
                            }

                            return isRegularFile && startsWithShipment && endsWithPdf;
                        })
                        .forEach(p -> {
                            try {
                                pdfMergerUtility.addSource(p.toFile());
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });
            }

            // Prepare temporary file for merged PDF
            Path mergedFilePath = Paths.get(path.toString()).resolve(fileName);
            pdfMergerUtility.setDestinationFileName(mergedFilePath.toString());

            // Merge PDFs
            pdfMergerUtility.mergeDocuments(null);
            // Return a BufferedInputStream from the merged PDF
            return new BufferedInputStream(Files.newInputStream(mergedFilePath));
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("Error in merge ", e);
        }
        return null;
    }


    @Override
    public List<String> updateExistingPathFile(Path directoryPath, List<RDFile> files, String... excludeFileExtensions) {
        List<String> fileString = new ArrayList<>();
        if (directoryPath != null && Files.exists(directoryPath) && Files.isDirectory(directoryPath)) {
            try {
                IIORegistry.getDefaultInstance().registerServiceProvider(new WebPImageReaderSpi());
                AtomicInteger i = new AtomicInteger();
                // Stream through all files in the directory
                try (Stream<Path> paths = Files.walk(directoryPath)) {
                    List<Path> sortedFiles = paths.filter(Files::isRegularFile)  // Only regular files
                            .filter(filePath -> {
                                String originalFilename = filePath.getFileName().toString();
                                String extension = CommonUtils.getFileExtension(originalFilename);
                                // Exclude files with specific extensions
                                if (excludeFileExtensions != null && excludeFileExtensions.length > 0) {
                                    return Arrays.stream(excludeFileExtensions)
                                            .noneMatch(excluded -> excluded.equalsIgnoreCase(extension));
                                }
                                return true;
                            })
                            .sorted(Comparator.comparingInt(filePath -> {
                                String filename = filePath.getFileName().toString();
                                String numericPart = filename.replaceAll("[^\\d]", ""); // Extract numeric part

                                if (numericPart.isEmpty()) {
                                    numericPart = "001"; // Default value if no numbers are found
                                }

                                try {
                                    return Integer.parseInt(numericPart);
                                } catch (NumberFormatException e) {
                                    return 1; // Fallback, though this case should not occur
                                }
                            })).toList();
                    sortedFiles.forEach(filePath -> {
                        try {
                            RDFile file = files.get(i.get());
                            String extension = file.getExt();
                            String uniqueFileName = file.getName();
                            String uniqueFileNameExt = uniqueFileName + "." + extension;

                            // Assuming UPLOAD_PATH and LOAD_PATH are directories for storage
                            Path serverLocation = Paths.get(UPLOAD_PATH, uniqueFileNameExt);
                            Path url = Paths.get(LOAD_PATH, uniqueFileNameExt);

                            // Ensure the target directory exists
                            Files.createDirectories(serverLocation.getParent());

                            // Copy file bytes from the source file to the destination location
                            Files.copy(filePath, serverLocation, StandardCopyOption.REPLACE_EXISTING);

                            // Handle images (optional compression logic can be added here)
                            if (CommonUtils.isImage(extension)) {
                                BufferedImage bufferedImage = ImageIO.read(filePath.toFile());

                                if (bufferedImage == null) {
                                    throw new RDBaseException("Unsupported image format", HttpStatus.UNSUPPORTED_MEDIA_TYPE.value());
                                }

                                System.out.println("Server location -" + serverLocation);
                                // Optimize and save compressed image
                                optimizeImage(bufferedImage, extension, serverLocation);
                            }
                            fileString.add(uniqueFileName);
                        } catch (Exception e) {
                            logger.error("Error processing file: " + filePath.getFileName(), e);
                        }
                        i.getAndIncrement();
                    });
                }

            } catch (IOException e) {
                logger.error("Error reading files from directory: " + directoryPath, e);
            }
        }
        return fileString;
    }

    @Override
    public String delete(String name) {
        RDFile file = fileRepository.findByName(name);
        if (file != null) {
            file.setVisibility(false);
            fileRepository.save(file);
            return "File Deleted Successfully";
        } else {
            throw new RDBaseException("File not found", HttpStatus.NOT_FOUND.value());
        }

    }
}