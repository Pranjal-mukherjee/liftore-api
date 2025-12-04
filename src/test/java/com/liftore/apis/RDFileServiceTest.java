package com.liftore.apis;

import com.liftore.apis.service.IRDFileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.Path;

@SpringBootTest
public class RDFileServiceTest {
    @Value("${file.upload.docs.path}")
    private String documentPath;
    @Autowired
    private IRDFileService fileService;

    @Test
    public void fileCompressionForMultipleSize() {
        Path path = Path.of("/Users/mac/Downloads/Teknum/CB_TKSN_A1GN");
        fileService.saveFilesFromLocation(path);
    }

    @Test
    public void downloadFile() {
        String downloadPath = "https://kr-shipmultichannel-mum.s3.ap-south-1.amazonaws.com/5142316/labels/1732365774_shipping-label-690852468-I471446559a0e2708-e6cb-43c3-8496-b8a1fa66b544.pdf";
        String savePath = documentPath + "invoice/label";
        String shipmentId = "shipment-id-1.pdf";
        String downloadedPath = fileService.downloadSingleFileFromURL(downloadPath, savePath, shipmentId);
        System.out.println(downloadedPath);
    }

    @Test
    void extractFileNameFromUrl() {
        String url = "/files/162bb65a-c984-4a22-9120-9e83f6a8e2cb_390x520.jpg";
        fileService.extractFileInfoFromURL(url);
    }
}
